package com.trefilov.lab5mobile.ui

import android.os.Bundle
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.textfield.TextInputEditText
import com.trefilov.lab5mobile.FlightApplication
import com.trefilov.lab5mobile.R
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: FlightViewModel by viewModels {
        val app = application as FlightApplication
        FlightViewModelFactory(app.flightRepository, app.preferencesRepository)
    }

    private val airportAdapter = AirportAdapter { airport -> viewModel.onAirportSelected(airport) }
    private val flightAdapter = FlightAdapter { flight ->
        viewModel.onFavoriteClicked(flight.departure.iataCode, flight.destination.iataCode)
    }
    private val favoriteAdapter = FavoriteAdapter { favorite ->
        viewModel.onFavoriteClicked(favorite.departureCode, favorite.destinationCode)
    }

    private lateinit var searchInput: TextInputEditText
    private lateinit var sectionTitle: TextView
    private lateinit var messageText: TextView
    private lateinit var resultsList: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        setSupportActionBar(findViewById<MaterialToolbar>(R.id.toolbar))

        searchInput = findViewById(R.id.search_input)
        sectionTitle = findViewById(R.id.section_title)
        messageText = findViewById(R.id.message)
        resultsList = findViewById(R.id.results_list)

        searchInput.doAfterTextChanged { text ->
            viewModel.onQueryChanged(text?.toString().orEmpty())
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.query.collect(::showQuery) }
                launch { viewModel.uiState.collect(::render) }
            }
        }
    }

    private fun showQuery(query: String) {
        if (searchInput.text?.toString() != query) {
            searchInput.setText(query)
            searchInput.setSelection(query.length)
        }
    }

    private fun render(state: UiState) {
        messageText.isVisible = false
        when (state) {
            UiState.Loading -> Unit
            is UiState.Favorites -> {
                sectionTitle.setText(R.string.favorites_title)
                showAdapter(favoriteAdapter)
                favoriteAdapter.submitList(state.items)
                if (state.items.isEmpty()) showMessage(R.string.no_favorites)
            }
            is UiState.Suggestions -> {
                sectionTitle.setText(R.string.suggestions_title)
                showAdapter(airportAdapter)
                airportAdapter.submitList(state.items)
            }
            is UiState.Flights -> {
                sectionTitle.text = getString(R.string.flights_from, state.airport.iataCode)
                showAdapter(flightAdapter)
                flightAdapter.submitList(state.items)
            }
            UiState.NothingFound -> {
                sectionTitle.setText(R.string.suggestions_title)
                showAdapter(airportAdapter)
                airportAdapter.submitList(emptyList())
                showMessage(R.string.nothing_found)
            }
            UiState.Error -> {
                showMessage(R.string.error_message)
            }
        }
    }

    private fun showAdapter(adapter: RecyclerView.Adapter<*>) {
        if (resultsList.adapter !== adapter) {
            resultsList.adapter = adapter
        }
    }

    private fun showMessage(textRes: Int) {
        messageText.setText(textRes)
        messageText.isVisible = true
    }
}
