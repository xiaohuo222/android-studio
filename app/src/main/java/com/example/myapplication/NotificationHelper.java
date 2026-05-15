package com.example.myapplication;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

/**
 * 通知帮助类，用于封装通知相关的逻辑
 */
public class NotificationHelper {

    // 通知渠道ID
    private static final String CHANNEL_ID = "expense_notification_channel";
    // 通知渠道名称
    private static final String CHANNEL_NAME = "记账提醒";
    // 通知渠道描述
    private static final String CHANNEL_DESCRIPTION = "用于发送记账提醒通知";
    // 通知ID
    private static final int NOTIFICATION_ID = 1001;

    private final Context context;
    private final NotificationManager notificationManager;

    /**
     * 构造方法
     * @param context 上下文
     */
    public NotificationHelper(Context context) {
        this.context = context;
        this.notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        
        // 创建通知渠道（Android 8.0+需要）
        createNotificationChannel();
    }

    /**
     * 创建通知渠道
     */
    private void createNotificationChannel() {
        // 仅在Android 8.0及以上版本创建通知渠道
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // 创建通知渠道
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription(CHANNEL_DESCRIPTION);
            // 注册通知渠道
            notificationManager.createNotificationChannel(channel);
        }
    }

    /**
     * 发送记账提醒通知
     */
    public void sendExpenseReminderNotification() {
        // 创建跳转到MainActivity的Intent
        Intent intent = new Intent(context, MainActivity.class);
        // 创建PendingIntent，点击通知时会执行这个Intent
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // 构建通知
        Notification notification = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_alert) // 设置通知小图标
                .setContentTitle("记账提醒") // 设置通知标题
                .setContentText("今天还没有记录支出，点击立即记账") // 设置通知内容
                .setContentIntent(pendingIntent) // 设置点击通知后的跳转
                .setAutoCancel(true) // 设置点击通知后自动取消
                .build();

        // 发送通知
        notificationManager.notify(NOTIFICATION_ID, notification);
    }
}
