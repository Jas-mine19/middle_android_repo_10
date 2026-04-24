package ru.yandex.buggyweatherapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import ru.yandex.buggyweatherapp.model.WeatherData
import ru.yandex.buggyweatherapp.utils.WeatherIconMapper

@Composable
fun DetailedWeatherCard(
    weather: WeatherData,
    onFavoriteClick: (WeatherData) -> Unit
) {
    /**
     Удалили ImageView + AndroidView.
     В Compose лучше использовать Compose-compatible image loader,
     например Coil AsyncImage.
     Это упрощает lifecycle и уменьшает риск memory leak.
    */

    /**
     Удалил ImageLoader.loadImageSync() из DisposableEffect.
     Синхронная загрузка изображения может блокировать UI thread.
    */

    /**
     Картинка раньше загружалась два раза:
     1. внутри AndroidView через ImageLoader.loadInto()
     2. внутри DisposableEffect через loadImageSync()
     Оставлена одна загрузка через AsyncImage.
    */

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = weather.cityName,
                    style = MaterialTheme.typography.headlineMedium
                )

                /**
                 Favorite button раньше был No-op.
                 Теперь клик передаётся наверх через callback,
                 а ViewModel уже должна обработать изменение избранного.
                */
                IconButton(
                    onClick = { onFavoriteClick(weather) }
                ) {
                    Icon(
                        imageVector = if (weather.isFavorite) {
                            Icons.Default.Favorite
                        } else {
                            Icons.Default.FavoriteBorder
                        },
                        contentDescription = if (weather.isFavorite) {
                            "Remove from favorites"
                        } else {
                            "Add to favorites"
                        }
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                AsyncImage(
                    model = "https://openweathermap.org/img/wn/${weather.icon}@2x.png",
                    contentDescription = weather.description,
                    modifier = Modifier.size(50.dp)
                )

                Text(
                    text = "${weather.temperature}°C",
                    style = MaterialTheme.typography.headlineLarge
                )
            }

            Text(
                text = weather.description.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(16.dp))

            /**
             LazyColumn внутри небольшой карточки здесь не нужен.
             Данных мало, поэтому заменил на обычную Column.
             Так проще избежать проблем с nested scroll/height constraints.
            */
            Column {
                WeatherDataRow("Feels like", "${weather.feelsLike}°C")
                WeatherDataRow("Min/Max", "${weather.minTemp}°C / ${weather.maxTemp}°C")
                WeatherDataRow("Humidity", "${weather.humidity}%")
                WeatherDataRow("Pressure", "${weather.pressure} hPa")
                WeatherDataRow("Wind", "${weather.windSpeed} m/s")
                WeatherDataRow("Sunrise", WeatherIconMapper.formatTimestamp(weather.sunriseTime))
                WeatherDataRow("Sunset", WeatherIconMapper.formatTimestamp(weather.sunsetTime))
            }
        }
    }
}

@Composable
private fun WeatherDataRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}