package com.example.unplashapi.presentation

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

class DownLoadReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        when (intent?.action) {
            ACTION_DOWNLOAD -> {
                Toast.makeText(context, "Photo Downloaded", Toast.LENGTH_SHORT).show()
            }
        }
    }
    companion object {
        const val ACTION_DOWNLOAD = DownloadManager.ACTION_DOWNLOAD_COMPLETE
    }
}
