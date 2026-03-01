package iti.mad.atmosense.app

import android.app.Application
import com.microsoft.clarity.Clarity
import com.microsoft.clarity.ClarityConfig
import com.microsoft.clarity.models.LogLevel
import io.github.cdimascio.dotenv.dotenv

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