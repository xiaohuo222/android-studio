package com.example.myapplication.provider;

import android.net.Uri;
import android.provider.BaseColumns;

/**
 * 记账数据的Contract类
 * 定义ContentProvider的URI和列名
 */
public class ExpenseContract {
    
    // 授权者名称，通常使用应用包名
    public static final String AUTHORITY = "com.example.myapplication.provider";
    
    // 基础URI
    public static final Uri BASE_CONTENT_URI = Uri.parse("content://" + AUTHORITY);
    
    // 路径部分
    public static final String PATH_EXPENSES = "expenses";
    
    /**
     * 记账记录表的列定义
     */
    public static final class ExpenseEntry implements BaseColumns {
        // 完整URI
        public static final Uri CONTENT_URI = BASE_CONTENT_URI.buildUpon().appendPath(PATH_EXPENSES).build();
        
        // 表名
        public static final String TABLE_NAME = "expenses";
        
        // 列名
        public static final String COLUMN_ID = _ID; // 继承自BaseColumns
        public static final String COLUMN_AMOUNT = "amount";
        public static final String COLUMN_CATEGORY = "category";
        public static final String COLUMN_NOTE = "note";
        public static final String COLUMN_DATE = "date";
        
        // MIME类型
        public static final String CONTENT_TYPE = "vnd.android.cursor.dir/vnd.com.example.myapplication.expense";
        public static final String CONTENT_ITEM_TYPE = "vnd.android.cursor.item/vnd.com.example.myapplication.expense";
    }
}
