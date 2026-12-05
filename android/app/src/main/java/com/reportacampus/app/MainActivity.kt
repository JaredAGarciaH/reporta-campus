package com.reportacampus.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.reportacampus.app.navigation.AppNavHost
import com.reportacampus.app.ui.theme.ReportaCampusTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as ReportaCampusApp
        setContent {
            ReportaCampusTheme {
                AppNavHost(app.tokenStore)
            }
        }
    }
}
