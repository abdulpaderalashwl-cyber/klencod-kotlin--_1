package com.wealthacademy.app
import android.app.*
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.util.Calendar

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        val nm = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(NotificationChannel("daily", "التذكير اليومي", NotificationManager.IMPORTANCE_DEFAULT))
        val b = Notification.Builder(c, "daily").setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("تعلّم الاستثمار").setContentText("حان وقت درس الاستثمار اليومي، حافظ على سلسلة أيامك").setAutoCancel(true)
        c.packageManager.getLaunchIntentForPackage(c.packageName)?.let {
            b.setContentIntent(PendingIntent.getActivity(c, 0, it, PendingIntent.FLAG_IMMUTABLE))
        }
        nm.notify(1, b.build())
    }
}

object Reminder {
    private fun pi(c: Context) = PendingIntent.getBroadcast(c, 7, Intent(c, ReminderReceiver::class.java),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    fun schedule(c: Context, hour: Int) {
        val am = c.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        am.setInexactRepeating(AlarmManager.RTC_WAKEUP, cal.timeInMillis, AlarmManager.INTERVAL_DAY, pi(c))
    }
    fun cancel(c: Context) { (c.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pi(c)) }
}
