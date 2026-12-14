package com.kharcha.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.kharcha.app.ui.theme.KharchaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { KharchaTheme { KharchaApp(onOpenReader = readerAction(this), readerActive = readerIsActive(this)) } }
    }
}
