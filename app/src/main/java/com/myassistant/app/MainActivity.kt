package com.myassistant.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.myassistant.app.ui.AssistantScreen
import com.myassistant.app.ui.theme.MyAssistantTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyAssistantTheme {
                AssistantScreen()
            }
        }
    }
}
