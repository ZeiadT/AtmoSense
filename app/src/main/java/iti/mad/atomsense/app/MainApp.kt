package iti.mad.atomsense.app

import android.app.Application
import com.microsoft.clarity.Clarity
import com.microsoft.clarity.ClarityConfig
import com.microsoft.clarity.models.LogLevel
import dagger.hilt.android.HiltAndroidApp
import io.github.cdimascio.dotenv.dotenv

@HiltAndroidApp
class MainApp : Application() {
    override fun onCreate() {
        super.onCreate()

        val dotenv = dotenv {
            directory = "/assets"
            filename = "env"
        }

        val config = ClarityConfig(
            projectId = dotenv["CLARITY_ID"],
            logLevel = LogLevel.Debug
        )
        Clarity.initialize(applicationContext, config)
    }
}