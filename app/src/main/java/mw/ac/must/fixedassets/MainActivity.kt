package mw.ac.must.fixedassets

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import mw.ac.must.fixedassets.ui.FixedAssetApp
import mw.ac.must.fixedassets.ui.theme.FixedAssetTheme

class MainActivity : ComponentActivity() {

    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FixedAssetTheme {
                FixedAssetApp(viewModel)
            }
        }
    }
}
