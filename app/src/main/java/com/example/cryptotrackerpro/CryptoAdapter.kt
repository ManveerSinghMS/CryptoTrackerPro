package com.example.cryptotrackerpro

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cryptotrackerpro.data.db.CryptoEntity


class CryptoAdapter(
    private val onItemClick: (CryptoEntity) -> Unit // Funzione che accetta una CryptoEntity
) : RecyclerView.Adapter<CryptoAdapter.CryptoViewHolder>() {

    private var cryptoList: List<CryptoEntity> = emptyList()

    class CryptoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val icon: ImageView = itemView.findViewById(R.id.imgIcon)
        val name: TextView = itemView.findViewById(R.id.tvName)
        val symbol: TextView = itemView.findViewById(R.id.tvSymbol)
        val price: TextView = itemView.findViewById(R.id.tvPrice)
        val change: TextView = itemView.findViewById(R.id.tvChange)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CryptoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_crypto, parent, false)
        return CryptoViewHolder(view)
    }

    override fun onBindViewHolder(holder: CryptoViewHolder, position: Int) {
        val crypto = cryptoList[position]

        holder.name.text = crypto.name
        holder.symbol.text = crypto.symbol
        holder.price.text = "$${"%.2f".format(crypto.price)}"
        holder.change.text = "${"%.2f".format(crypto.change24h)}%"

        // codice per il colore rosso/verde
        if (crypto.change24h < 0) {
            holder.change.setTextColor(holder.itemView.context.getColor(android.R.color.holo_red_dark))
        } else {
            holder.change.setTextColor(holder.itemView.context.getColor(android.R.color.holo_green_dark))
        }

        //
        holder.itemView.setOnClickListener {
            onItemClick(crypto)
        }

        val imageResId = when (crypto.symbol) {
            "BTC" -> R.drawable.btc // Cerca il file btc.png in drawable
            "ETH" -> R.drawable.eth
            "SOL" -> R.drawable.sol
            "ADA" -> R.drawable.ada
            "DOGE" -> R.drawable.doge
            "XRP" -> R.drawable.xrp
            "BNB" -> R.drawable.bnb
            "PEPE" -> R.drawable.pepe
            else -> android.R.drawable.ic_menu_gallery // Icona di default se non la trovi
        }

        holder.icon.setImageResource(imageResId)
    }

    override fun getItemCount(): Int {
        return cryptoList.size
    }

    fun updateList(newList: List<CryptoEntity>) {
        cryptoList = newList
        notifyDataSetChanged()
    }
}