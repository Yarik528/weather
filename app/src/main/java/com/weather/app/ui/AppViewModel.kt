package com.weather.app.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.weather.app.data.WeatherRepository
import com.weather.app.data.api.RetrofitClient
import com.weather.app.data.model.City
import com.weather.app.data.model.WeatherUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WeatherRepository(RetrofitClient.geoApi, RetrofitClient.forecastApi)
    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _city = MutableStateFlow(loadSavedCity())
    val city: StateFlow<City> = _city.asStateFlow()

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private val _searchResults = MutableStateFlow<List<City>>(emptyList())
    val searchResults: StateFlow<List<City>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    init {
        refresh()
    }

    /** Выбор города: сохраняется в SharedPreferences и сразу обновляет погоду. */
    fun selectCity(city: City) {
        if (city == _city.value) return
        saveCity(city)
        _city.value = city
        refresh()
    }

    fun refresh() {
        val current = _city.value
        viewModelScope.launch {
            _uiState.value = WeatherUiState.Loading
            _uiState.value = try {
                WeatherUiState.Success(repository.getWeather(current.latitude, current.longitude))
            } catch (e: Exception) {
                WeatherUiState.Error(e.message ?: "Не удалось загрузить данные")
            }
        }
    }

    fun search(query: String) {
        if (query.trim().length < 2) {
            _searchResults.value = emptyList()
            return
        }
        viewModelScope.launch {
            _isSearching.value = true
            _searchResults.value = try {
                repository.searchCities(query.trim())
            } catch (e: Exception) {
                emptyList()
            }
            _isSearching.value = false
        }
    }

    fun clearSearchResults() {
        _searchResults.value = emptyList()
    }

    private fun loadSavedCity(): City {
        val name = prefs.getString(KEY_NAME, null) ?: return City(
            name = "Москва",
            country = "Россия",
            admin1 = null,
            latitude = 55.7522,
            longitude = 37.6156
        )
        return City(
            name = name,
            country = prefs.getString(KEY_COUNTRY, null),
            admin1 = prefs.getString(KEY_ADMIN1, null),
            latitude = prefs.getFloat(KEY_LAT, 55.7522f).toDouble(),
            longitude = prefs.getFloat(KEY_LON, 37.6156f).toDouble()
        )
    }

    private fun saveCity(city: City) {
        prefs.edit()
            .putString(KEY_NAME, city.name)
            .putString(KEY_COUNTRY, city.country)
            .putString(KEY_ADMIN1, city.admin1)
            .putFloat(KEY_LAT, city.latitude.toFloat())
            .putFloat(KEY_LON, city.longitude.toFloat())
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "weather_prefs"
        const val KEY_NAME = "city_name"
        const val KEY_COUNTRY = "city_country"
        const val KEY_ADMIN1 = "city_admin1"
        const val KEY_LAT = "city_lat"
        const val KEY_LON = "city_lon"
    }
}
