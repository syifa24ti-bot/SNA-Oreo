package com.example.snaoreo.golaundry.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.snaoreo.R
import com.example.snaoreo.golaundry.model.PromoLaundryModel

class PromoRecyclerAdapter(
    private val promoList: List<PromoLaundryModel>
) : RecyclerView.Adapter<PromoRecyclerAdapter.PromoViewHolder>() {

    class PromoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivIcon: ImageView = itemView.findViewById(R.id.ivPromoIcon)
        val tvTitle: TextView = itemView.findViewById(R.id.tvPromoTitle)
        val tvDesc: TextView = itemView.findViewById(R.id.tvPromoDesc)
        val tvPrice: TextView = itemView.findViewById(R.id.tvPromoPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PromoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_promo_recycler, parent, false)
        return PromoViewHolder(view)
    }

    override fun onBindViewHolder(holder: PromoViewHolder, position: Int) {
        val item = promoList[position]
        holder.ivIcon.setImageResource(item.iconRes)
        holder.tvTitle.text = item.title
        holder.tvDesc.text = item.description
        holder.tvPrice.text = item.price

        holder.itemView.setOnClickListener {
            Toast.makeText(
                holder.itemView.context,
                "Memilih ${item.title} (${item.price})",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun getItemCount(): Int = promoList.size
}