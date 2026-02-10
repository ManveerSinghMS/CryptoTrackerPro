from flask import Flask, jsonify, request
import requests
from flask_sqlalchemy import SQLAlchemy
from flask_bcrypt import Bcrypt
import jwt
import datetime
import os
import pandas as pd
import numpy as np
from sklearn.ensemble import RandomForestClassifier

app = Flask(__name__)

# --- CONFIGURAZIONE DATABASE (SQLite locale) ---
# Crea un file 'site.db' nella stessa cartella
app.config['SQLALCHEMY_DATABASE_URI'] = 'sqlite:///site.db'
app.config['SECRET_KEY'] = 'la_tua_chiave_segreta_super_sicura' # Serve per i token JWT

db = SQLAlchemy(app)
bcrypt = Bcrypt(app)

# --- MODELLO UTENTE (Tabella nel DB) ---
class User(db.Model):
    id = db.Column(db.Integer, primary_key=True)
    username = db.Column(db.String(20), unique=True, nullable=False)
    password = db.Column(db.String(60), nullable=False) # Password cifrata

# --- URL COINGECKO ---
COINGECKO_URL = "https://api.coingecko.com/api/v3/coins/markets"
COINGECKO_HISTORY_URL = "https://api.coingecko.com/api/v3/coins/{id}/market_chart"
SYMBOL_TO_ID_MAP = {
    "BTC": "bitcoin",
    "ETH": "ethereum",
    "SOL": "solana",
    "ADA": "cardano",
    "DOGE": "dogecoin",
    "XRP": "ripple",
    "BNB": "binancecoin",
    "PEPE": "pepe"
}

# --- ENDPOINT 1: REGISTRAZIONE ---
@app.route('/register', methods=['POST'])
def register():
    data = request.get_json()
    # Cifra la password prima di salvarla! (Requisito sicurezza)
    hashed_password = bcrypt.generate_password_hash(data['password']).decode('utf-8')
    user = User(username=data['username'], password=hashed_password)
    try:
        db.session.add(user)
        db.session.commit()
        return jsonify({'message': 'User created successfully'}), 201
    except:
        return jsonify({'message': 'Username already exists'}), 400

# --- ENDPOINT 2: LOGIN ---
@app.route('/login', methods=['POST'])
def login():
    data = request.get_json()
    user = User.query.filter_by(username=data['username']).first()
    # Controlla se l'utente esiste e la password combacia
    if user and bcrypt.check_password_hash(user.password, data['password']):
        # Genera il Token JWT (scade tra 30 minuti)
        token = jwt.encode({
            'user_id': user.id,
            'exp': datetime.datetime.utcnow() + datetime.timedelta(minutes=30)
        }, app.config['SECRET_KEY'], algorithm="HS256")
        return jsonify({'token': token})
    else:
        return jsonify({'message': 'Login Unsuccessful'}), 401

# --- GLI ALTRI ENDPOINT (PREZZI E STORICO) ---
@app.route('/prices')
def get_prices():
    
  
    params = {
        'vs_currency': 'usd',
        'ids': 'bitcoin,ethereum,solana,cardano,dogecoin,ripple,binancecoin,pepe',
        'order': 'market_cap_desc',
        'per_page': 20, 
        'page': 1,
        'sparkline': 'false'
    }
    try:
        response = requests.get(COINGECKO_URL, params=params)
        data = response.json()
        cleaned_data = []
        for item in data:
            cleaned_data.append({
                'symbol': item.get('symbol', '').upper(),
                'name': item.get('name', 'N/A'),
                'price': item.get('current_price', 0.0),
                'change24h': item.get('price_change_percentage_24h', 0.0)
            })
        return jsonify(cleaned_data)
    except Exception as e:
        return jsonify({"error": str(e)}), 500

@app.route('/history/<symbol>')
def get_history(symbol):
    coin_id = SYMBOL_TO_ID_MAP.get(symbol.upper())
    if not coin_id: return jsonify({"error": "Symbol not found"}), 404
    url = COINGECKO_HISTORY_URL.format(id=coin_id)
    params = {'vs_currency': 'usd', 'days': '7'}
    try:
        response = requests.get(url, params=params)
        data = response.json()
        return jsonify(data.get('prices', []))
    except Exception as e:
        return jsonify({"error": str(e)}), 500
    
@app.route('/predict/<symbol>')
def predict(symbol):
    # 1. Scarica lo storico (ultimi 30 giorni per avere abbastanza dati)
    coin_id = SYMBOL_TO_ID_MAP.get(symbol.upper())
    if not coin_id: return jsonify({"error": "Symbol not found"}), 404
    
    url = COINGECKO_HISTORY_URL.format(id=coin_id)
    # Scarichiamo 90 giorni per avere un buon training set
    params = {'vs_currency': 'usd', 'days': '90'} 
    
    try:
        response = requests.get(url, params=params)
        data = response.json()
        prices = data.get('prices', []) # Lista di [timestamp, price]
        
        if len(prices) < 30:
            return jsonify({"error": "Not enough data"}), 400

        # 2. Prepara i dati per il Machine Learning (Pandas DataFrame)
        df = pd.DataFrame(prices, columns=['timestamp', 'price'])
        
        # Creiamo le "Features" (Indicatori Tecnici)
        # Target: 1 se il prezzo sale domani, 0 se scende
        df['Target'] = (df['price'].shift(-1) > df['price']).astype(int)
        
        # Feature 1: Media Mobile a 3 giorni
        df['SMA_3'] = df['price'].rolling(window=3).mean()
        # Feature 2: Media Mobile a 7 giorni
        df['SMA_7'] = df['price'].rolling(window=7).mean()
        # Feature 3: Volatilità
        df['Volatility'] = df['price'].rolling(window=7).std()
        
        # Rimuoviamo i valori nulli creati dalle medie mobili
        df = df.dropna()
        
        # 3. Addestriamo il Modello (Random Forest)
        # Usiamo le Features per predire il Target
        features = ['price', 'SMA_3', 'SMA_7', 'Volatility']
        X = df[features]
        y = df['Target']
        
        # Addestriamo su tutto lo storico tranne l'ultimo punto (che è oggi)
        model = RandomForestClassifier(n_estimators=100, min_samples_split=10, random_state=1)
        model.fit(X.iloc[:-1], y.iloc[:-1])
        
        # 4. Facciamo la Previsione per Domani (usando i dati di oggi)
        last_data = X.iloc[[-1]]
        prediction = model.predict(last_data) # 0 o 1
        probability = model.predict_proba(last_data) # Probabilità (es. 0.65 sicuri che sale)
        
        # Risultato
        will_go_up = bool(prediction[0] == 1)
        confidence = float(probability[0][1] if will_go_up else probability[0][0])
        
        return jsonify({
            "symbol": symbol,
            "prediction": "UP" if will_go_up else "DOWN",
            "will_go_up": will_go_up,
            "confidence": round(confidence * 100, 2) # Percentuale es. 75.5%
        })

    except Exception as e:
        return jsonify({"error": str(e)}), 500

if __name__ == '__main__':
    with app.app_context():
        db.create_all() # Crea il file del database se non esiste
    app.run(host='0.0.0.0', port=5000, debug=True)