package ru.yandex.buggyweatherapp.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import ru.yandex.buggyweatherapp.model.Location
import ru.yandex.buggyweatherapp.model.WeatherData
import ru.yandex.buggyweatherapp.repository.LocationRepository
import ru.yandex.buggyweatherapp.repository.WeatherRepository

class WeatherViewModel(
    private val weatherRepository: WeatherRepository,
    private val locationRepository: LocationRepository
) : ViewModel() {

    /**
     ViewModel больше не хранит Activity Context.
     Хранение Context внутри ViewModel может привести к memory leak.
     Repository должен получать applicationContext через DI.
    */

    val weatherData = MutableLiveData<WeatherData>()
    val currentLocation = MutableLiveData<Location?>()
    val isLoading = MutableLiveData<Boolean>(false)
    val error = MutableLiveData<String?>()
    val cityName = MutableLiveData<String>()

    private var autoRefreshJob: Job? = null

    fun loadInitialWeather() {
        fetchCurrentLocationWeather()
        startAutoRefresh()
    }

    fun fetchCurrentLocationWeather() {
        viewModelScope.launch {
            isLoading.value = true
            error.value = null

            locationRepository.getCurrentLocation { location ->
                if (location != null) {
                    currentLocation.value = location

                    /**
                     getCityNameFromLocation должен выполняться не на Main Thread,
                     потому что Geocoder может быть тяжёлой операцией.
                    */
                    viewModelScope.launch {
                        cityName.value =
                            locationRepository.getCityNameFromLocation(location)

                        getWeatherForLocation(location)
                    }
                } else {
                    isLoading.value = false
                    error.value = "Unable to get current location"
                }
            }
        }
    }

    fun getWeatherForLocation(location: Location) {
        viewModelScope.launch {
            isLoading.value = true
            error.value = null

            /**
             Убран Handler(Looper.getMainLooper()).
             viewModelScope.launch уже выполняется на Main dispatcher по умолчанию.
            */
            val result = weatherRepository.getWeatherData(location)

            isLoading.value = false

            result
                .onSuccess { data ->
                    weatherData.value = data
                }
                .onFailure { exception ->
                    error.value = exception.message ?: "Unknown error"
                }
        }
    }

    fun searchWeatherByCity(city: String) {
        val cityQuery = city.trim()

        if (cityQuery.isBlank()) {
            error.value = "City name cannot be empty"
            return
        }

        viewModelScope.launch {
            isLoading.value = true
            error.value = null

            val result = weatherRepository.getWeatherByCity(cityQuery)

            isLoading.value = false

            result
                .onSuccess { data ->
                    weatherData.value = data
                    cityName.value = data.cityName
                    currentLocation.value = Location(
                        latitude = data.latitude,
                        longitude = data.longitude,
                        name = data.cityName
                    )
                }
                .onFailure { exception ->
                    error.value = exception.message ?: "Unknown error"
                }
        }
    }

    fun formatTemperature(temp: Double): String {
        return "${temp.toInt()}°C"
    }

    private fun startAutoRefresh() {
        /*
         PR comment:
         Защитил startAutoRefresh от повторного запуска.
         Раньше initialize() мог создать несколько Timer одновременно.
        */
        if (autoRefreshJob?.isActive == true) return

        /*
         PR comment:
         Timer заменён на coroutine Job.
         Job автоматически связан с ViewModel lifecycle
         и отменяется в onCleared().
        */
        autoRefreshJob = viewModelScope.launch {
            while (isActive) {
                delay(60_000)

                currentLocation.value?.let { location ->
                    getWeatherForLocation(location)
                }
            }
        }
    }

    fun toggleFavorite() {
        val current = weatherData.value ?: return

        /*
         PR comment:
         Раньше объект WeatherData мутировался напрямую:
         it.isFavorite = !it.isFavorite.
         Лучше создавать копию, чтобы state обновлялся предсказуемо.
        */
        weatherData.value = current.copy(
            isFavorite = !current.isFavorite
        )
    }

    override fun onCleared() {
        /*
         PR comment:
         Теперь autoRefreshJob явно отменяется.
         Раньше Timer продолжал работать после очистки ViewModel.
        */
        autoRefreshJob?.cancel()
        locationRepository.stopLocationTracking()
        super.onCleared()
    }

    fun showError(message: String) {
        error.value = message
    }
}