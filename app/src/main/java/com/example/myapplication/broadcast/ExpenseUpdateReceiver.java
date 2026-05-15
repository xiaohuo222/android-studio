package com.example.myapplication.broadcast;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

/**
 * 账目更新广播接收器
 * 用于接收账目更新的广播并做出响应
 */
public class ExpenseUpdateReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        // 检查广播Action
        if (BroadcastConstants.ACTION_EXPENSE_UPDATED.equals(intent.getAction())) {
            // 获取广播中的额外数据
            int expenseCount = intent.getIntExtra(BroadcastConstants.EXTRA_EXPENSE_COUNT, 0);
            double totalAmount = intent.getDoubleExtra(BroadcastConstants.EXTRA_TOTAL_AMOUNT, 0.0);
            
            // 显示Toast提示
            String message = "已收到账目更新广播\n" +
                    "账目数量: " + expenseCount + "条\n" +
                    "总金额: ¥" + totalAmount;
            Toast.makeText(context, message, Toast.LENGTH_LONG).show();
        }
    }
}
