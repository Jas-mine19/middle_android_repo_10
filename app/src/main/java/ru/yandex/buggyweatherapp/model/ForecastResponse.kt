package ru.yandex.buggyweatherapp.model


data class ForecastResponse(
    val list: List<ForecastItem>,
    val city: City
)

data class ForecastItem(
    val dt: Long,
    val main: MainInfo,
    val weather: List<WeatherInfo>,
    val dt_txt: String
)

data class City(
    val name: String,
    val country: String
)

