package com.kogdazhedomoi;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.util.Calendar;

public class HomeworkReminderReceiver extends BroadcastReceiver {
    private static final String CHANNEL_ID = "homework_reminders";
    private static final int REQUEST_CODE = 7103;

    @Override public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            WidgetBaseProvider.ensureUpdates(context);
            if (context.getSharedPreferences("MainActivity", Context.MODE_PRIVATE)
                    .getBoolean("homework_reminder", false)) schedule(context);
            return;
        }

        if (!context.getSharedPreferences("MainActivity", Context.MODE_PRIVATE)
                .getBoolean("homework_reminder", false)) return;

        showNotification(context);
        schedule(context);
    }

    static void schedule(Context context) {
        AlarmManager manager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (manager == null) return;

        Calendar next = Calendar.getInstance();
        next.set(Calendar.HOUR_OF_DAY, 18);
        next.set(Calendar.MINUTE, 0);
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);
        if (next.getTimeInMillis() <= System.currentTimeMillis()) {
            next.add(Calendar.DAY_OF_YEAR, 1);
        }

        Intent intent = new Intent(context, HomeworkReminderReceiver.class);
        PendingIntent pending = PendingIntent.getBroadcast(context, REQUEST_CODE, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        manager.setInexactRepeating(AlarmManager.RTC_WAKEUP, next.getTimeInMillis(),
                AlarmManager.INTERVAL_DAY, pending);
    }

    static void cancel(Context context) {
        Intent intent = new Intent(context, HomeworkReminderReceiver.class);
        PendingIntent pending = PendingIntent.getBroadcast(context, REQUEST_CODE, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager manager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (manager != null) manager.cancel(pending);
    }

    private void showNotification(Context context) {
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) return;

        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                    "Напоминания о домашней работе", NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("Ежедневный вопрос о домашнем задании");
            manager.createNotificationChannel(channel);
        }

        String nickname = context.getSharedPreferences("MainActivity", Context.MODE_PRIVATE)
                .getString("nickname", "").trim();
        String title = nickname.isEmpty() ? "А ты сделал домашку?" : nickname + ", ты сделал домашку?";
        Intent open = new Intent(context, MainActivity.class);
        PendingIntent content = PendingIntent.getActivity(context, REQUEST_CODE, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(context, CHANNEL_ID)
                : new Notification.Builder(context);
        builder.setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText("Проверь задания на завтра. Ты всё успел? 📚")
                .setStyle(new Notification.BigTextStyle()
                        .bigText("Проверь задания на завтра. Ты всё успел? Если нет — ещё есть время! 📚"))
                .setContentIntent(content)
                .setAutoCancel(true);
        manager.notify(REQUEST_CODE, builder.build());
    }
}
