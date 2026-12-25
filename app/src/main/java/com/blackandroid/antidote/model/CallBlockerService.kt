package com.blackandroid.antidote.model

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.CallLog
import android.provider.ContactsContract
import android.telecom.Call
import android.telecom.CallScreeningService
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class CallBlockerService : CallScreeningService() {

    override fun onScreenCall(callDetails: Call.Details) {
        if (callDetails.callDirection != Call.Details.DIRECTION_INCOMING) {
            respondToCall(callDetails, CallResponse.Builder().build())
            return
        }

        val phoneNumber = callDetails.handle?.schemeSpecificPart

        CoroutineScope(Dispatchers.IO).launch {
            val settingsManager = SettingsManager(applicationContext)
            val antidoteServiceEnabled = settingsManager.antidoteServiceFlow.first()

            // Agar Master Service OFF hai, toh call allow karein
            if (!antidoteServiceEnabled) {
                respondToCall(callDetails, CallResponse.Builder().build())
                return@launch
            }

            val blockUnknown = settingsManager.blockUnknownFlow.first()
            val blockSavedSeries = settingsManager.blockSavedSeriesFlow.first()
            val savedSeriesList = settingsManager.savedSeriesListFlow.first()
            val showInLogs = settingsManager.showInLogsFlow.first()
            val hangupCall = settingsManager.hangupCallFlow.first()

            var shouldBlock = false

            // 1. Check Block Saved Series
            if (blockSavedSeries && !phoneNumber.isNullOrEmpty()) {
                for (series in savedSeriesList) {
                    if (series.isNotBlank() && phoneNumber.startsWith(series.trim())) {
                        shouldBlock = true
                        break
                    }
                }
            }

            // 2. Check Block Unknown Numbers
            if (!shouldBlock && blockUnknown) {
                if (phoneNumber.isNullOrEmpty()) {
                    shouldBlock = true
                } else {
                    shouldBlock = !contactExists(applicationContext, phoneNumber)
                }
            }

            if (shouldBlock) {
                val callNum = phoneNumber ?: "Private / Unknown"
                settingsManager.recordBlockedCall(callNum)

                if (showInLogs) {
                    showBlockedNotification(applicationContext, callNum)
                }

                val response = CallResponse.Builder()
                    .setDisallowCall(true)
                    .setRejectCall(hangupCall)
                    .setSkipCallLog(!showInLogs)
                    .setSkipNotification(!showInLogs)
                    .build()

                respondToCall(callDetails, response)

                if (!showInLogs && !phoneNumber.isNullOrEmpty()) {
                    delay(1500.milliseconds)
                    deleteCallLog(applicationContext, phoneNumber)
                    delay(1500.milliseconds)
                    deleteCallLog(applicationContext, phoneNumber)
                }
            } else {
                val response = CallResponse.Builder().build()
                respondToCall(callDetails, response)
            }
        }
    }

    private fun contactExists(context: Context, number: String): Boolean {
        val uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(number))
        val projection = arrayOf(ContactsContract.PhoneLookup._ID)

        context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            return cursor.count > 0
        }
        return false
    }

    private fun deleteCallLog(context: Context, number: String) {
        try {
            val uri = CallLog.Calls.CONTENT_URI
            // 1. Exact match deletion
            context.contentResolver.delete(uri, "${CallLog.Calls.NUMBER} = ?", arrayOf(number))

            // 2. Normalized / End-with match (handling country code prefixes like +91)
            val cleanNumber = number.filter { it.isDigit() }
            if (cleanNumber.length >= 10) {
                val last10 = cleanNumber.takeLast(10)
                context.contentResolver.delete(uri, "${CallLog.Calls.NUMBER} LIKE ?", arrayOf("%$last10"))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun showBlockedNotification(context: Context, number: String) {
        val channelId = "call_blocker_channel"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Blocked Calls",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications for calls blocked by Call Blocker"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentTitle("Call Blocked 🚫")
            .setContentText("Blocked spam/unknown call from: $number")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        try {
            notificationManager.notify(System.currentTimeMillis().toInt(), notification)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
