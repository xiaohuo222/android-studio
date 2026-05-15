package com.example.myapplication.provider;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;

import com.example.myapplication.database.TransactionDatabaseHelper;

/**
 * 记账数据的ContentProvider
 * 作为数据访问的接口层
 */
public class ExpenseProvider extends ContentProvider {

    private TransactionDatabaseHelper dbHelper;

    @Override
    public boolean onCreate() {
        // 初始化数据库Helper
        dbHelper = new TransactionDatabaseHelper(getContext());
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        // 获取可读数据库
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        
        // 执行查询
        Cursor cursor = db.query(
                ExpenseContract.ExpenseEntry.TABLE_NAME,
                projection,
                selection,
                selectionArgs,
                null,
                null,
                sortOrder
        );
        
        // 设置通知URI，当数据变化时通知ContentResolver
        cursor.setNotificationUri(getContext().getContentResolver(), uri);
        
        return cursor;
    }

    @Override
    public String getType(Uri uri) {
        // 返回MIME类型
        return ExpenseContract.ExpenseEntry.CONTENT_TYPE;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        // 获取可写数据库
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        
        // 插入数据
        long id = db.insert(ExpenseContract.ExpenseEntry.TABLE_NAME, null, values);
        
        // 通知数据变化
        getContext().getContentResolver().notifyChange(uri, null);
        
        // 构建并返回新插入数据的URI
        return Uri.withAppendedPath(ExpenseContract.ExpenseEntry.CONTENT_URI, String.valueOf(id));
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        // 获取可写数据库
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        
        // 执行删除
        int count = db.delete(ExpenseContract.ExpenseEntry.TABLE_NAME, selection, selectionArgs);
        
        // 通知数据变化
        getContext().getContentResolver().notifyChange(uri, null);
        
        return count;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        // 获取可写数据库
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        
        // 执行更新
        int count = db.update(ExpenseContract.ExpenseEntry.TABLE_NAME, values, selection, selectionArgs);
        
        // 通知数据变化
        getContext().getContentResolver().notifyChange(uri, null);
        
        return count;
    }
}
