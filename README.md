# 📈 CryptoTracker Pro

**CryptoTracker Pro** è un'applicazione Android nativa avanzata per il monitoraggio in tempo reale delle criptovalute, arricchita da un backend in Python che fornisce **predizioni di mercato basate sull'Intelligenza Artificiale**.
Nella relazione e doucmentazione ci sono tutte le informazioni si puo consultare da li.
Il progetto dimostra l'integrazione completa tra un client mobile moderno (Kotlin/MVVM) e un server RESTful custom (Flask/Scikit-Learn).

---

## 🚀 Funzionalità Principali

### 🤖 Lato Android (Client)
* **Architettura MVVM (Model-View-ViewModel):** Separazione netta tra logica di business, gestione dati e interfaccia utente.
* **Offline-First:** Grazie a **Room Database**, l'app mostra i dati anche in assenza di connessione internet (caching locale).
* **Background Monitoring:** Utilizzo di **WorkManager** per eseguire task periodici (ogni 15 min) che controllano i prezzi e inviano notifiche anche ad app chiusa.
* **Sicurezza:** Autenticazione tramite **JWT (JSON Web Token)** gestita con `SharedPreferences` protette.
* **Interazione Fisica:** Funzionalità **"Shake to Refresh"** che sfrutta l'accelerometro del dispositivo.
* **Networking Efficiente:** Gestione delle chiamate API con **Retrofit** e **Coroutines** per non bloccare il Main Thread.

### 🧠 Lato Backend (Server Python)
* **API RESTful:** Sviluppata con **Flask** per gestire autenticazione e dati.
* **Machine Learning:** Implementazione di un modello **Random Forest Classifier** (Scikit-Learn).
    * Analizza lo storico prezzi (SMA, Volatilità).
    * Fornisce predizioni ("UP"/"DOWN") con percentuale di confidenza.
* **Database Utenti:** Gestione registrazione e login sicura con hashing delle password (Bcrypt) e SQLAlchemy.

---

## 🛠️ Tech Stack

### Android (Kotlin)
* **Language:** Kotlin
* **Concurrency:** Coroutines & Flow
* **Architecture:** MVVM, Clean Architecture concepts
* **Network:** Retrofit2, OkHttp3, Gson
* **Database:** Room (SQLite abstraction)
* **Background:** WorkManager
* **UI:** XML Layouts, RecyclerView, Material Design
* **Hardware:** SensorManager (Accelerometro)

### Backend (Python)
* **Framework:** Flask
* **AI/ML:** Scikit-learn (RandomForest), Pandas, NumPy
* **Auth:** PyJWT (JSON Web Tokens)
* **Database:** SQLAlchemy (SQLite)
* **Security:** Bcrypt

---

## 🏗️ Architettura del Progetto

Il progetto segue il pattern **Single Activity** con navigazione via Fragment.

```mermaid
graph TD
    UI[Activity/Fragments] --> VM[ViewModel]
    VM --> Rep[Repository]
    Rep --> Local[Room Database]
    Rep --> Remote[Retrofit Client]
    Remote <--> API[Python Flask API]
    API <--> ML[ML Model]'''

