package com.example.famigo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModel
import com.example.famigo.model.AppState
import com.example.famigo.platform.AndroidContext

/** Keeps the prototype state across rotations. */
class FamigoViewModel : ViewModel() {
    val state = AppState()
}

class MainActivity : ComponentActivity() {
    private val vm: FamigoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        AndroidContext.app = applicationContext
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // During an experiment session, the system back button never closes the app.
                if (!vm.state.back() && vm.state.experiment == null) finish()
            }
        })

        setContent { App(vm.state) }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
