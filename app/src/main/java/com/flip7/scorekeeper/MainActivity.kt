package com.flip7.scorekeeper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.flip7.scorekeeper.ui.navigation.Flip7NavGraph
import com.flip7.scorekeeper.ui.theme.Flip7Theme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Flip7Theme {
                Flip7NavGraph()
            }
        }
    }
}
