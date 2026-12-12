
package com.myassistant.app.commands

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.BatteryManager
import com.myassistant.app.AppSettings
import com.myassistant.app.ConfirmationMode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CommandResult(
    val message: String,
    val requiresConfirmation: Boolean = false,
    val pendingAction: (() -> Unit)? = null
)

object CommandProcessor {

    fun process(context: Context, rawInput: String): CommandResult {
        val input = rawInput.trim().lowercase(Locale.ROOT)

        if (input.isBlank()) {
            return CommandResult("मुझे कोई आदेश सुनाई नहीं दिया।")
        }

        val mode = AppSettings.getConfirmationMode(context)

        val sensitive = input.contains("sms") ||
                input.contains("मैसेज") ||
                input.contains("message") ||
                input.contains("कॉल काट") ||
                input.contains("disconnect")

        val result = when {

            input.contains("बैटरी") ||
                    input.contains("battery") -> {

                val batteryManager = context.getSystemService(
                    Context.BATTERY_SERVICE
                ) as BatteryManager

                val batteryLevel = batteryManager.getIntProperty(
                    BatteryManager.BATTERY_PROPERTY_CAPACITY
                )

                if (batteryLevel in 0..100) {
                    CommandResult("आपके फोन की बैटरी $batteryLevel प्रतिशत है।")
                } else {
                    CommandResult("माफ कीजिए, बैटरी की जानकारी नहीं मिल सकी।")
                }
            }

            input.contains("तारीख") ||
                    input.contains("दिनांक") ||
                    input.contains("date") -> {

                val date = SimpleDateFormat(
                    "dd MMMM yyyy",
                    Locale("hi", "IN")
                ).format(Date())

                CommandResult("आज की तारीख $date है।")
            }

            input.contains("समय") ||
                    input.contains("time") -> {

                val time = SimpleDateFormat(
                    "hh:mm a",
                    Locale.getDefault()
                ).format(Date())

                CommandResult("अभी समय $time है।")
            }

            input.contains("youtube") -> CommandResult(
                "YouTube खोल रहा हूँ।",
                pendingAction = {
                    val launch = context.packageManager
                        .getLaunchIntentForPackage("com.google.android.youtube")

                    if (launch != null) {
                        context.startActivity(
                            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    } else {
                        context.startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://www.youtube.com")
                            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                }
            )

            input.contains("कॉल") ||
                    input.contains("call") -> CommandResult(
                "फोन का Dialer खोल रहा हूँ। नंबर चुनकर कॉल कर सकते हैं।",
                pendingAction = {
                    context.startActivity(
                        Intent(
                            Intent.ACTION_DIAL,
                            Uri.parse("tel:")
                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            )

            input.contains("नमस्ते") ||
                    input.contains("hello") ||
                    input.contains("हेलो") -> CommandResult(
                "नमस्ते! मैं My Assistant हूँ। बताइए, क्या करना है?"
            )

            else -> CommandResult(
                "यह कमांड अभी Phase 1 में उपलब्ध नहीं है।"
            )
        }

        val needsConfirmation = result.pendingAction != null &&
                (mode == ConfirmationMode.ALWAYS ||
                (mode == ConfirmationMode.SENSITIVE_ONLY && sensitive))

        return if (needsConfirmation) {
            result.copy(
                message = "मैंने आपका आदेश सुना: \"$rawInput\"। क्या मैं इसे पूरा करूँ?",
                requiresConfirmation = true
            )
        } else {
            result
        }
    }
}
