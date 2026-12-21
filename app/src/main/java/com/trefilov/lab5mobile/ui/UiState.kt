package com.trefilov.lab5mobile.ui

import com.trefilov.lab5mobile.data.Airport
import com.trefilov.lab5mobile.data.Favorite
import com.trefilov.lab5mobile.data.Flight

sealed interface UiState {
    data object Loading : UiState
    data object NothingFound : UiState
    data object Error : UiState
    data class Favorites(val items: List<Favorite>) : UiState
    data class Suggestions(val items: List<Airport>) : UiState
    data class Flights(val airport: Airport, val items: List<Flight>) : UiState
}
