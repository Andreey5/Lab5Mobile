package com.trefilov.lab5mobile.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FlightDao {

    @Query(
        "SELECT * FROM airport " +
            "WHERE iata_code LIKE :query || '%' OR name LIKE '%' || :query || '%' " +
            "ORDER BY passengers DESC"
    )
    fun searchAirports(query: String): Flow<List<Airport>>

    @Query("SELECT * FROM airport WHERE iata_code = :code LIMIT 1")
    suspend fun getAirportByCode(code: String): Airport?

    @Query("SELECT * FROM airport WHERE iata_code != :code ORDER BY passengers DESC")
    fun getAirportsExcept(code: String): Flow<List<Airport>>

    @Query("SELECT * FROM favorite ORDER BY id")
    fun getFavorites(): Flow<List<Favorite>>

    @Query(
        "SELECT COUNT(*) FROM favorite " +
            "WHERE departure_code = :departure AND destination_code = :destination"
    )
    suspend fun countFavorite(departure: String, destination: String): Int

    @Insert
    suspend fun insertFavorite(favorite: Favorite)

    @Query(
        "DELETE FROM favorite " +
            "WHERE departure_code = :departure AND destination_code = :destination"
    )
    suspend fun deleteFavorite(departure: String, destination: String)
}
