package com.example.myapplication.broadcast;

/**
 * 广播常量类，用于统一管理广播Action字符串
 */
public class BroadcastConstants {
    // 账目更新广播Action
    public static final String ACTION_EXPENSE_UPDATED = "com.example.myapplication.ACTION_EXPENSE_UPDATED";
    
    // 账目更新广播的额外数据键
    public static final String EXTRA_EXPENSE_COUNT = "expense_count";
    public static final String EXTRA_TOTAL_AMOUNT = "total_amount";
}
