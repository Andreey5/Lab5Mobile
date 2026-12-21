package com.trefilov.lab5mobile.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.trefilov.lab5mobile.R
import com.trefilov.lab5mobile.data.Flight

class FlightAdapter(
    private val onFavoriteClick: (Flight) -> Unit
) : ListAdapter<Flight, FlightAdapter.FlightViewHolder>(DiffCallback) {

    class FlightViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val departure: TextView = itemView.findViewById(R.id.departure_text)
        private val destination: TextView = itemView.findViewById(R.id.destination_text)
        private val favoriteButton: ImageButton = itemView.findViewById(R.id.favorite_button)

        fun bind(flight: Flight, onClick: (Flight) -> Unit) {
            departure.text = "${flight.departure.iataCode}  ${flight.departure.name}"
            destination.text = "${flight.destination.iataCode}  ${flight.destination.name}"
            favoriteButton.setImageResource(
                if (flight.isFavorite) R.drawable.ic_star_filled else R.drawable.ic_star_outline
            )
            favoriteButton.contentDescription = itemView.context.getString(
                if (flight.isFavorite) R.string.remove_favorite else R.string.add_favorite
            )
            favoriteButton.setOnClickListener { onClick(flight) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FlightViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_flight, parent, false)
        return FlightViewHolder(view)
    }

    override fun onBindViewHolder(holder: FlightViewHolder, position: Int) {
        holder.bind(getItem(position), onFavoriteClick)
    }

    private object DiffCallback : DiffUtil.ItemCallback<Flight>() {
        override fun areItemsTheSame(oldItem: Flight, newItem: Flight) =
            oldItem.departure.iataCode == newItem.departure.iataCode &&
                oldItem.destination.iataCode == newItem.destination.iataCode

        override fun areContentsTheSame(oldItem: Flight, newItem: Flight) = oldItem == newItem
    }
}
