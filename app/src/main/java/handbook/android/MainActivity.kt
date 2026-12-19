package handbook.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import handbook.android.di.ApplicationContainer
import handbook.android.launcher.HandbookApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = ApplicationContainer.get(applicationContext)
        setContent { MaterialTheme { HandbookApp(container) } }
    }
}
