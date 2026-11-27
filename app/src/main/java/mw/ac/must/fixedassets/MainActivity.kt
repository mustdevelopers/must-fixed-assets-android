package mw.ac.must.fixedassets

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import mw.ac.must.fixedassets.data.AppServices
import mw.ac.must.fixedassets.ui.FixedAssetApp
import mw.ac.must.fixedassets.ui.theme.FixedAssetTheme

class MainActivity : ComponentActivity() {

    private val viewModel: AppViewModel by viewModels {
        AppViewModel.factory(AppServices.create(applicationContext))
    }

    /** Whole-app foreground/background, so permission dialogs and the camera don't count as "away". */
    private val appLifecycle = object : DefaultLifecycleObserver {
        override fun onStop(owner: LifecycleOwner) = viewModel.onAppBackgrounded()
        override fun onStart(owner: LifecycleOwner) = viewModel.onAppForegrounded()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ProcessLifecycleOwner.get().lifecycle.addObserver(appLifecycle)
        setContent {
            FixedAssetTheme {
                FixedAssetApp(viewModel)
            }
        }
    }

    override fun onDestroy() {
        ProcessLifecycleOwner.get().lifecycle.removeObserver(appLifecycle)
        super.onDestroy()
    }
}
