package ru.yandex.buggyweatherapp.repository

import android.util.Log
import ru.yandex.buggyweatherapp.api.RetrofitInstance
import ru.yandex.buggyweatherapp.model.Location
import ru.yandex.buggyweatherapp.model.WeatherData
import ru.yandex.buggyweatherapp.model.WeatherResponse

class WeatherRepository {

    private val weatherApi = RetrofitInstance.weatherApi

    /*
     PR comment:
     cachedWeatherData раньше был объявлен, но почти не использовался.
     Оставила cache и добавила getter, чтобы последнее успешное значение
     можно было переиспользовать.
    */
    private var cachedWeatherData: WeatherData? = null

    suspend fun getWeatherData(
        location: Location
    ): Result<WeatherData> {
        return try {
            /*
             PR comment:
             Убрала callback/enqueue и перешла на suspend + Result.
             Теперь сетевой запрос выполняется через coroutines,
             а ViewModel может обрабатывать success/error через onSuccess/onFailure.
            */
            val response = weatherApi.getCurrentWeather(
                latitude = location.latitude,
                longitude = location.longitude
            )

            val weatherData = parseWeatherData(response)

            cachedWeatherData = weatherData

            Result.success(weatherData)

        } catch (e: Exception) {
            Log.e("WeatherRepository", "Error fetching weather", e)
            Result.failure(e)
        }
    }

    suspend fun getWeatherByCity(
        cityName: String
    ): Result<WeatherData> {
        return try {
            /*
             PR comment:
             getWeatherByCity тоже переведён на suspend + Result.
             Раньше в одном Repository смешивались два подхода:
             callback/enqueue и suspend. Это усложняло код и обработку ошибок.
            */
            val response = weatherApi.getWeatherByCity(cityName)

            val weatherData = parseWeatherData(response)

            cachedWeatherData = weatherData

            Result.success(weatherData)

        } catch (e: Exception) {
            Log.e("WeatherRepository", "Error fetching weather by city", e)
            Result.failure(e)
        }
    }

    /*
     PR comment:
     Заменён ручной парсинг JsonObject на typed model WeatherResponse.
     Это безопаснее и проще поддерживать: поля описаны в data class,
     а не достаются вручную через json.get(...).
    */
    private fun parseWeatherData(
        response: WeatherResponse
    ): WeatherData {
        val weatherInfo = response.weather.firstOrNull()

        return WeatherData(
            cityName = response.name,
            country = response.sys.country,
            temperature = response.main.temp,
            feelsLike = response.main.feelsLike,
            minTemp = response.main.tempMin,
            maxTemp = response.main.tempMax,
            humidity = response.main.humidity,
            pressure = response.main.pressure,
            windSpeed = response.wind.speed,
            windDirection = response.wind.deg ?: 0,
            description = weatherInfo?.description.orEmpty(),
            icon = weatherInfo?.icon.orEmpty(),
            cloudiness = response.clouds.all,
            sunriseTime = response.sys.sunrise,
            sunsetTime = response.sys.sunset,
            timezone = response.timezone,
            timestamp = response.dt,
            rawApiData = response.toString(),
            rain = response.rain?.oneHour,
            snow = response.snow?.oneHour,
            latitude = 0.0,
            longitude = 0.0

        )
    }

    fun getCachedWeatherData(): WeatherData? {
        return cachedWeatherData
    }
}