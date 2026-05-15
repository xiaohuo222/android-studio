package com.example.myapplication.service;

import android.app.Service;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * 记账监控服务
 * 用于在后台执行记账相关的任务
 */
public class ExpenseMonitorService extends Service {

    private static final String TAG = "ExpenseMonitorService";
    private Handler handler;
    private Runnable taskRunnable;
    private boolean isRunning = false;
    private int taskCount = 0;

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "服务创建");
        handler = new Handler();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (!isRunning) {
            startBackgroundTask();
            isRunning = true;
            Log.d(TAG, "服务启动");
        }
        // 返回START_STICKY，当系统内存不足时，服务被杀死后会重新启动
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        stopBackgroundTask();
        isRunning = false;
        Log.d(TAG, "服务停止");
    }

    @Override
    public IBinder onBind(Intent intent) {
        // 不提供绑定服务
        return null;
    }

    /**
     * 启动后台任务
     */
    private void startBackgroundTask() {
        taskRunnable = new Runnable() {
            @Override
            public void run() {
                if (isRunning) {
                    taskCount++;
                    executeTask();
                    // 每3秒执行一次任务
                    handler.postDelayed(this, 3000);
                }
            }
        };
        handler.post(taskRunnable);
    }

    /**
     * 停止后台任务
     */
    private void stopBackgroundTask() {
        if (taskRunnable != null) {
            handler.removeCallbacks(taskRunnable);
        }
    }

    /**
     * 执行后台任务
     */
    private void executeTask() {
        String currentTime = getCurrentDateTime();
        taskCount++;
        Log.d(TAG, "执行后台任务 #" + taskCount + " - " + currentTime);
        
        // 模拟整理当天账目数据
        simulateExpenseDataProcessing();
        
        // 模拟检查是否需要提醒记账
        checkExpenseReminder();
    }

    /**
     * 模拟整理当天账目数据
     */
    private void simulateExpenseDataProcessing() {
        Log.d(TAG, "模拟整理当天账目数据...");
        // 这里可以添加实际的账目整理逻辑
        // 例如：读取数据库中的当天记录，计算总支出等
    }

    /**
     * 模拟检查是否需要提醒记账
     */
    private void checkExpenseReminder() {
        Log.d(TAG, "模拟检查是否需要提醒记账...");
        // 这里可以添加实际的提醒检查逻辑
        // 例如：检查当天是否有记账记录，是否超过预算等
    }

    /**
     * 获取当前日期时间
     * @return 格式化的日期时间字符串
     */
    private String getCurrentDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }
}