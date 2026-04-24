package ru.yandex.buggyweatherapp.model

import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    val name: String,
    val main: MainInfo,
    val weather: List<WeatherInfo>,
    val sys: SysInfo,
    val wind: WindInfo,
    val clouds: CloudsInfo,
    val timezone: Int,
    val dt: Long,
    val rain: RainInfo?,
    val snow: SnowInfo?
)

data class MainInfo(
    val temp: Double,
    @SerializedName("feels_like")
    val feelsLike: Double,
    @SerializedName("temp_min")
    val tempMin: Double,
    @SerializedName("temp_max")
    val tempMax: Double,
    val pressure: Int,
    val humidity: Int
)

data class WeatherInfo(
    val description: String,
    val icon: String
)

data class SysInfo(
    val country: String,
    val sunrise: Long,
    val sunset: Long
)

data class WindInfo(
    val speed: Double,
    val deg: Int?
)

data class CloudsInfo(
    val all: Int
)

data class RainInfo(
    @SerializedName("1h")
    val oneHour: Double?
)

data class SnowInfo(
    @SerializedName("1h")
    val oneHour: Double?
)