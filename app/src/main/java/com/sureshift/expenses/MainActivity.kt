package com.sureshift.expenses

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.sureshift.expenses.ui.KharchaNavGraph
import com.sureshift.expenses.ui.theme.KharchaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KharchaTheme {
                KharchaNavGraph()
            }
        }
    }
}
