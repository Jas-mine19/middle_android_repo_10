package ru.yandex.buggyweatherapp

import android.app.Application

class WeatherApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        /*
         PR comment:
         Удалён глобальный appContext.
         Глобический Context через companion object
         ухудшает архитектуру и обычно не нужен.
        */

        /*
         PR comment:
         Удалена ручная инициализация ImageLoader.
         После перехода на Coil отдельная initialize()
         больше не требуется.
        */

        /*
         PR comment:
         Убрана ранняя инициализация LocationTracker.
         Singleton должен создаваться только при первом использовании.
        */
    }
}