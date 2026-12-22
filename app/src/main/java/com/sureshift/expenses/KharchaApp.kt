package com.sureshift.expenses

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.sureshift.expenses.data.AppDatabase
import com.sureshift.expenses.data.Repository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class KharchaApp : Application() {

    lateinit var repository: Repository
        private set

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        repository = Repository(this, AppDatabase.build(this))
        scope.launch { repository.ensureSeed() }
    }
}

@Composable
fun rememberRepository(): Repository {
    val context = LocalContext.current
    return (context.applicationContext as KharchaApp).repository
}
