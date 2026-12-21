package com.trefilov.lab5mobile.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class FlightRepository(private val flightDao: FlightDao) {

    fun searchAirports(query: String): Flow<List<Airport>> = flightDao.searchAirports(query)

    suspend fun getAirportByCode(code: String): Airport? = flightDao.getAirportByCode(code)

    fun getFavorites(): Flow<List<Favorite>> = flightDao.getFavorites()

    fun getFlightsFrom(departure: Airport): Flow<List<Flight>> =
        combine(
            flightDao.getAirportsExcept(departure.iataCode),
            flightDao.getFavorites()
        ) { airports, favorites ->
            airports.map { destination ->
                Flight(
                    departure = departure,
                    destination = destination,
                    isFavorite = favorites.any {
                        it.departureCode == departure.iataCode &&
                            it.destinationCode == destination.iataCode
                    }
                )
            }
        }

    suspend fun toggleFavorite(departureCode: String, destinationCode: String) {
        if (flightDao.countFavorite(departureCode, destinationCode) > 0) {
            flightDao.deleteFavorite(departureCode, destinationCode)
        } else {
            flightDao.insertFavorite(
                Favorite(departureCode = departureCode, destinationCode = destinationCode)
            )
        }
    }
}
