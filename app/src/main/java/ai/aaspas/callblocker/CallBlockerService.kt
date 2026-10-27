package ai.aaspas.callblocker

//package com.example.callblocker

import android.content.Context
import android.net.Uri
import android.provider.CallLog
import android.provider.ContactsContract
import android.telecom.Call
import android.telecom.CallScreeningService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class CallBlockerService : CallScreeningService() {

    override fun onScreenCall(callDetails: Call.Details) {
        if (callDetails.callDirection != Call.Details.DIRECTION_INCOMING) {
            // Outgoing calls ko allow karein
            respondToCall(callDetails, CallResponse.Builder().build())
            return
        }

        val phoneNumber = callDetails.handle?.schemeSpecificPart

        // DataStore se settings read karne ke liye Coroutine launch karein
        CoroutineScope(Dispatchers.IO).launch {
            val settingsManager = SettingsManager(applicationContext)
            val blockUnknown = settingsManager.blockUnknownFlow.first()
            val showInLogs = settingsManager.showInLogsFlow.first()

            var shouldBlock = false

            if (blockUnknown) {
                if (phoneNumber.isNullOrEmpty()) {
                    shouldBlock = true // Private ya hidden number
                } else {
                    // Check karein ki number contacts mein hai ya nahi
                    shouldBlock = !contactExists(applicationContext, phoneNumber)
                }
            }

            if (shouldBlock) {
                val response = CallResponse.Builder()
                    .setDisallowCall(true)      // Call cut karein
                    .setRejectCall(true)        // Reject karein
                    .setSkipCallLog(!showInLogs) // Agar "Show in logs" false hai, toh log skip karein
                    .setSkipNotification(!showInLogs)  // Notification hide karein
                    .build()

                respondToCall(callDetails, response)
                ///////////////////////////////////
                // OnePlus aur custom OEMs ke liye manual Call Log deletion
                if (!showInLogs && !phoneNumber.isNullOrEmpty()) {
                    // Thoda wait karein (1.5 sec) taaki system pehle log me add kar le
                    delay(1500.milliseconds)
                    deleteCallLog(applicationContext, phoneNumber)
                }
                ///////////////////////////////////
            } else {
                // Call allow karein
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

    ////////////////////////////////////////////////////////////
    // Call log manually delete karne ka function
    private fun deleteCallLog(context: Context, number: String) {
        try {
            val uri = CallLog.Calls.CONTENT_URI
            // Number match karke last entry delete karein
            val selection = "${CallLog.Calls.NUMBER} = ?"
            val selectionArgs = arrayOf(number)
            context.contentResolver.delete(uri, selection, selectionArgs)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    ////////////////////////////////////////////////////////////
}