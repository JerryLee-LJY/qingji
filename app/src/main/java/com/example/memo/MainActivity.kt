package com.example.memo

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import com.example.memo.ui.MemoApp
import com.example.memo.update.UpdateInstallResume

class MainActivity : ComponentActivity() {
    companion object {
        const val EXTRA_OPEN_NEW = "open_new"
        const val EXTRA_OPEN_NOTE_ID = "open_note_id"
    }

    private val pendingRoute = mutableStateOf<String?>(null)
    private val reloadKey = mutableStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIntent(intent)
        setContent {
            MemoApp(
                route = pendingRoute.value,
                reloadKey = reloadKey.value,
                onRouteConsumed = { pendingRoute.value = null },
            )
        }
    }

    override fun onResume() {
        super.onResume()
        reloadKey.value = reloadKey.value + 1
        UpdateInstallResume.resumeIfWaiting(this)?.let {
            Toast.makeText(this, it, Toast.LENGTH_LONG).show()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent == null) return
        val noteId = intent.getStringExtra(EXTRA_OPEN_NOTE_ID)
        when {
            intent.getBooleanExtra(EXTRA_OPEN_NEW, false) -> pendingRoute.value = "new"
            !noteId.isNullOrBlank() -> pendingRoute.value = "note:$noteId"
        }
        intent.removeExtra(EXTRA_OPEN_NEW)
        intent.removeExtra(EXTRA_OPEN_NOTE_ID)
    }
}
