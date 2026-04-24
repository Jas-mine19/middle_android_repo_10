package ru.yandex.buggyweatherapp.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

@Composable
fun LocationSearch(
    onCitySearch: (String) -> Unit,
    onLocationRequest: () -> Unit
) {
    //remember заменён на rememberSaveable.Так текст поиска не теряется при пересоздании Activity,например при повороте экрана.
    var searchText by rememberSaveable { mutableStateOf("") }

    fun searchCity() {
        val city = searchText.trim()

        if (city.isNotBlank()) {
            onCitySearch(city)
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            label = {
                Text("Search city")
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            leadingIcon = {
                IconButton(
                    onClick = onLocationRequest
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Get current location"
                    )
                }
            },
            trailingIcon = {
                IconButton(
                    onClick = { searchCity() }
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search"
                    )
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Search
            ),
            keyboardActions = KeyboardActions(
                onSearch = { searchCity() }
            )
        )
    }
}

/**
 Удалён LocationSearchWithDirectApiCall.

 Причины:
 1. Composable напрямую создавал WeatherRepository и LocationRepository.
 2. API-запрос выполнялся прямо из UI.
 3. Repository создавались заново при recomposition.
 4. locationRepository вообще не использовался.
 5. Результат и ошибка запроса игнорировались.

 По MVVM Composable должен только отображать UI
 и передавать события во ViewModel через callback.
*/