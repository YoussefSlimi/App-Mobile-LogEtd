package isimm.ing12.logetdmobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import isimm.ing12.logetdmobile.navigation.AppNavigation
import isimm.ing12.logetdmobile.ui.theme.LogEtdMobileTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LogEtdMobileTheme {
                AppNavigation()
            }
        }
    }
}
