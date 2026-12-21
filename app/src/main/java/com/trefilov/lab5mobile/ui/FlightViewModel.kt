package com.trefilov.lab5mobile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trefilov.lab5mobile.data.Airport
import com.trefilov.lab5mobile.data.Favorite
import com.trefilov.lab5mobile.data.Flight
import com.trefilov.lab5mobile.data.FlightRepository
import com.trefilov.lab5mobile.data.UserPreferencesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FlightViewModel(
    private val flightRepository: FlightRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val selectedAirport = MutableStateFlow<Airport?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<UiState> = combine(_query, selectedAirport) { query, airport ->
        query to airport
    }
        .flatMapLatest { (query, airport) ->
            when {
                airport != null -> flightRepository.getFlightsFrom(airport)
                    .map<List<Flight>, UiState> { UiState.Flights(airport, it) }

                query.isBlank() -> flightRepository.getFavorites()
                    .map<List<Favorite>, UiState> { UiState.Favorites(it) }

                else -> flightRepository.searchAirports(query.trim())
                    .map<List<Airport>, UiState> {
                        if (it.isEmpty()) UiState.NothingFound else UiState.Suggestions(it)
                    }
            }
        }
        .catch { emit(UiState.Error) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    init {
        restoreLastSearch()
    }

    fun onQueryChanged(text: String) {
        _query.value = text
        val selected = selectedAirport.value
        if (selected != null && selected.iataCode != text) {
            selectedAirport.value = null
        }
        if (text.isBlank()) {
            viewModelScope.launch { preferencesRepository.saveSearch("") }
        }
    }

    fun onAirportSelected(airport: Airport) {
        selectedAirport.value = airport
        _query.value = airport.iataCode
        viewModelScope.launch { preferencesRepository.saveSearch(airport.iataCode) }
    }

    fun onFavoriteClicked(departureCode: String, destinationCode: String) {
        viewModelScope.launch {
            flightRepository.toggleFavorite(departureCode, destinationCode)
        }
    }

    private fun restoreLastSearch() {
        viewModelScope.launch {
            val code = preferencesRepository.lastSearch.first()
            if (code.isNotBlank()) {
                val airport = flightRepository.getAirportByCode(code)
                if (airport != null) {
                    selectedAirport.value = airport
                    _query.value = airport.iataCode
                }
            }
        }
    }
}
