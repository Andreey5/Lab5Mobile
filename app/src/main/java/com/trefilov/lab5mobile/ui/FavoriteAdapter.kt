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
import com.trefilov.lab5mobile.data.Favorite

class FavoriteAdapter(
    private val onFavoriteClick: (Favorite) -> Unit
) : ListAdapter<Favorite, FavoriteAdapter.FavoriteViewHolder>(DiffCallback) {

    class FavoriteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val departure: TextView = itemView.findViewById(R.id.departure_text)
        private val destination: TextView = itemView.findViewById(R.id.destination_text)
        private val favoriteButton: ImageButton = itemView.findViewById(R.id.favorite_button)

        fun bind(favorite: Favorite, onClick: (Favorite) -> Unit) {
            departure.text = favorite.departureCode
            destination.text = favorite.destinationCode
            favoriteButton.setImageResource(R.drawable.ic_star_filled)
            favoriteButton.contentDescription =
                itemView.context.getString(R.string.remove_favorite)
            favoriteButton.setOnClickListener { onClick(favorite) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavoriteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_flight, parent, false)
        return FavoriteViewHolder(view)
    }

    override fun onBindViewHolder(holder: FavoriteViewHolder, position: Int) {
        holder.bind(getItem(position), onFavoriteClick)
    }

    private object DiffCallback : DiffUtil.ItemCallback<Favorite>() {
        override fun areItemsTheSame(oldItem: Favorite, newItem: Favorite) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Favorite, newItem: Favorite) = oldItem == newItem
    }
}
