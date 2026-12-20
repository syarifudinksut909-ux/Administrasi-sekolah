package id.or.ciko.muhammadiyah.muh1bahagia

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.fragment.app.FragmentActivity
import id.or.ciko.muhammadiyah.muh1bahagia.ui.navigation.Muh1AppRoot
import id.or.ciko.muhammadiyah.muh1bahagia.ui.theme.Muh1BahagiaTheme
import id.or.ciko.muhammadiyah.muh1bahagia.ui.viewmodel.Muh1ViewModel

class MainActivity : FragmentActivity() {

    private val viewModel: Muh1ViewModel by viewModels {
        val container = (application as Muh1Application).container
        Muh1ViewModel.Factory(
            repository = container.repository,
            quranRepository = container.quranRepository,
            locationHelper = container.locationHelper
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Muh1BahagiaTheme {
                Muh1AppRoot(viewModel = viewModel)
            }
        }
    }
}
