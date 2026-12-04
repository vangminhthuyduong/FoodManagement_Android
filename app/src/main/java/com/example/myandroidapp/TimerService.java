package com.example.myandroidapp;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.CountDownTimer;
import android.os.IBinder;
import android.os.VibrationEffect;
import android.os.Vibrator;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

public class TimerService extends Service {
    private CountDownTimer countDownTimer;
    private Vibrator vibrator;
    private Ringtone ringtone;
    public static final String CHANNEL_ID = "AlarmServiceChannel";

    @Override
    public void onCreate() {
        super.onCreate();
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        int seconds = 30;
        if (intent != null && intent.hasExtra("EXTRA_SECONDS")) {
            seconds = intent.getIntExtra("EXTRA_SECONDS", 30);
        }

        // 1. Phải tạo Notification Channel trước (bắt buộc từ Android 8+)
        createNotificationChannel();

        // 2. Phải gọi startForeground NGAY LẬP TỨC để tránh bị Android 12 kill app
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Hẹn giờ đang chạy")
                .setContentText("Đang đếm ngược " + seconds + " giây...")
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .build();

        startForeground(1, notification);

        // 3. Sau đó mới chạy CountDownTimer đếm ngược
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        countDownTimer = new CountDownTimer(seconds * 1000L, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {}

            @Override
            public void onFinish() {
                // Rung + Chuông
                if (vibrator != null) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        vibrator.vibrate(VibrationEffect.createWaveform(new long[]{0, 1000, 500, 1000}, -1));
                    } else {
                        vibrator.vibrate(new long[]{0, 1000, 500, 1000}, -1);
                    }
                }
                try {
                    Uri alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
                    if (alarmUri == null) alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
                    ringtone = RingtoneManager.getRingtone(getApplicationContext(), alarmUri);
                    if (ringtone != null) ringtone.play();
                } catch (Exception e) {
                    e.printStackTrace();
                }

                // Đẩy Notification khi hết giờ
                NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                Notification finishNotif = new NotificationCompat.Builder(TimerService.this, CHANNEL_ID)
                        .setContentTitle("Hết giờ! ⏰")
                        .setContentText("Đã hoàn thành thời gian đếm ngược.")
                        .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                        .setAutoCancel(true)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .build();
                if (manager != null) manager.notify(2, finishNotif);

                stopSelf();
            }
        }.start();

        return START_NOT_STICKY;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    CHANNEL_ID, "Alarm Service Channel", NotificationManager.IMPORTANCE_DEFAULT);
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(serviceChannel);
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) { return null; }
}