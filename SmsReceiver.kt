package com.example.smsforwarder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.telephony.SmsManager

class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val prefs = context.getSharedPreferences("cfg", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("enabled", false)) return
        val target = prefs.getString("target", "")?.trim().orEmpty()
        if (target.isEmpty()) return

        val parts = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return
        if (parts.isEmpty()) return

        // Long messages arrive in several PDUs; merge them per sender
        val sender = parts[0].originatingAddress ?: "Unknown"
        val body = parts.joinToString("") { it.messageBody ?: "" }

        // Don't forward messages that come from the target itself (avoids loops)
        if (sender.filter { it.isDigit() }.takeLast(10) ==
            target.filter { it.isDigit() }.takeLast(10)) return

        val text = "From $sender:\n$body"
        try {
            val sms = if (android.os.Build.VERSION.SDK_INT >= 31)
                context.getSystemService(SmsManager::class.java)
            else @Suppress("DEPRECATION") SmsManager.getDefault()
            sms.sendMultipartTextMessage(target, null, sms.divideMessage(text), null, null)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
