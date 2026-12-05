package com.ayush.birthdaysurprise

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ayush.birthdaysurprise.ui.BirthdaySurpriseApp
import com.ayush.birthdaysurprise.ui.BirthdayViewModel
import com.ayush.birthdaysurprise.ui.BirthdayViewModelFactory
import com.ayush.birthdaysurprise.ui.theme.BirthdaySurpriseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BirthdaySurpriseTheme {
                val viewModel: BirthdayViewModel = viewModel(
                    factory = BirthdayViewModelFactory(applicationContext)
                )
                BirthdaySurpriseApp(
                    viewModel = viewModel,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
