package ru.yandex.buggyweatherapp.api

import com.google.gson.JsonObject
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query
import ru.yandex.buggyweatherapp.model.ForecastResponse
import ru.yandex.buggyweatherapp.model.WeatherResponse

interface WeatherApiService {
    
    
    companion object {
        //хранить ключи здесь небезопасно
        const val API_KEY = "8fd9a0f2216e2bc16a09102e2af8ab1d"

        //Заменила http на https.http небезопасен, так как данные могут быть перехвачены.
        const val BASE_URL = "https://api.openweathermap.org/data/2.5/"
    }
    
    
    @GET("weather")
    suspend fun getCurrentWeather(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("appid") apiKey: String = API_KEY,
        @Query("units") units: String = "metric"
    ): WeatherResponse
    
    @GET("weather")
    suspend fun getWeatherByCity(
        @Query("q") cityName: String,
        @Query("appid") apiKey: String = API_KEY,
        @Query("units") units: String = "metric"
    ): WeatherResponse
    
    @GET("forecast")
    fun getForecast(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("appid") apiKey: String = API_KEY,
        @Query("units") units: String = "metric"
    ): ForecastResponse
}