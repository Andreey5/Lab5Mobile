package com.trefilov.lab5mobile.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.trefilov.lab5mobile.R
import com.trefilov.lab5mobile.data.Airport

class AirportAdapter(
    private val onAirportClick: (Airport) -> Unit
) : ListAdapter<Airport, AirportAdapter.AirportViewHolder>(DiffCallback) {

    class AirportViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val code: TextView = itemView.findViewById(R.id.airport_code)
        private val name: TextView = itemView.findViewById(R.id.airport_name)

        fun bind(airport: Airport, onClick: (Airport) -> Unit) {
            code.text = airport.iataCode
            name.text = airport.name
            itemView.setOnClickListener { onClick(airport) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AirportViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_airport, parent, false)
        return AirportViewHolder(view)
    }

    override fun onBindViewHolder(holder: AirportViewHolder, position: Int) {
        holder.bind(getItem(position), onAirportClick)
    }

    private object DiffCallback : DiffUtil.ItemCallback<Airport>() {
        override fun areItemsTheSame(oldItem: Airport, newItem: Airport) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Airport, newItem: Airport) = oldItem == newItem
    }
}
