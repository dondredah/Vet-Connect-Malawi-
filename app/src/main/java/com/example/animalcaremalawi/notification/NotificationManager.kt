package com.example.animalcaremalawi.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.animalcaremalawi.MainActivity
import com.example.animalcaremalawi.R

open class NotificationManager(private val context: Context? = null) {

    companion object {
        const val CHANNEL_BOOKINGS = "bookings_channel"
        const val CHANNEL_PAYMENTS = "payments_channel"
        const val CHANNEL_REPORTS = "reports_channel"
        const val CHANNEL_REMINDERS = "reminders_channel"
        const val CHANNEL_ACCOUNT = "account_channel"
    }

    private val notificationManager: NotificationManager? = try {
        context?.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
    } catch (_: Exception) { null }

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && context != null && notificationManager != null) {
            val bookingsChannel = NotificationChannel(
                CHANNEL_BOOKINGS,
                "Bookings",
                NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "Booking status updates" }

            val paymentsChannel = NotificationChannel(
                CHANNEL_PAYMENTS,
                "Payments",
                NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "Payment confirmations" }

            val reportsChannel = NotificationChannel(
                CHANNEL_REPORTS,
                "Reports",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Medical reports" }

            val remindersChannel = NotificationChannel(
                CHANNEL_REMINDERS,
                "Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Appointment reminders" }

            val accountChannel = NotificationChannel(
                CHANNEL_ACCOUNT,
                "Account",
                NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "Account & Security OTP" }

            notificationManager.createNotificationChannels(
                listOf(
                    bookingsChannel,
                    paymentsChannel,
                    reportsChannel,
                    remindersChannel,
                    accountChannel
                )
            )
        }
    }

    fun showBookingNotification(title: String, message: String, notificationId: Int) {
        val ctx = context ?: return
        val nm = notificationManager ?: return
        val intent = Intent(ctx, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            ctx,
            notificationId,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(ctx, CHANNEL_BOOKINGS)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        nm.notify(notificationId, notification)
    }

    fun showPaymentNotification(title: String, message: String, notificationId: Int) {
        val ctx = context ?: return
        val nm = notificationManager ?: return
        val intent = Intent(ctx, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            ctx,
            notificationId,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(ctx, CHANNEL_PAYMENTS)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        nm.notify(notificationId, notification)
    }

    fun showReportNotification(title: String, message: String, notificationId: Int) {
        val ctx = context ?: return
        val nm = notificationManager ?: return
        val intent = Intent(ctx, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            ctx,
            notificationId,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(ctx, CHANNEL_REPORTS)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        nm.notify(notificationId, notification)
    }

    fun showReminderNotification(title: String, message: String, notificationId: Int) {
        val ctx = context ?: return
        val nm = notificationManager ?: return
        val intent = Intent(ctx, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            ctx,
            notificationId,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(ctx, CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        nm.notify(notificationId, notification)
    }

    open fun showRegistrationNotification(title: String, message: String) {
        val ctx = context ?: return
        val nm = notificationManager ?: return
        try {
            val intent = Intent(ctx, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }

            val pendingIntent = PendingIntent.getActivity(
                ctx,
                1001,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )

            val notification = NotificationCompat.Builder(ctx, CHANNEL_ACCOUNT)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()

            nm.notify(1001, notification)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
