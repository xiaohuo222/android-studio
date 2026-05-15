package com.example.myapplication.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.myapplication.model.Transaction;

import java.util.ArrayList;
import java.util.List;

/**
 * 交易记录数据访问对象，用于处理数据库操作
 */
public class TransactionDao {

    private TransactionDatabaseHelper dbHelper;

    /**
     * 构造方法
     * @param context 上下文
     */
    public TransactionDao(Context context) {
        dbHelper = new TransactionDatabaseHelper(context);
    }

    /**
     * 保存交易记录列表到数据库
     * @param transactions 交易记录列表
     */
    public void saveTransactions(List<Transaction> transactions) {
        SQLiteDatabase db = null;
        try {
            // 获取可写的数据库
            db = dbHelper.getWritableDatabase();
            
            // 开始事务
            db.beginTransaction();
            
            // 先清空表中的所有数据
            db.delete(TransactionDatabaseHelper.TABLE_NAME, null, null);
            
            // 遍历列表，插入每条记录
            for (Transaction transaction : transactions) {
                ContentValues values = new ContentValues();
                values.put(TransactionDatabaseHelper.COLUMN_AMOUNT, transaction.getAmount());
                values.put(TransactionDatabaseHelper.COLUMN_CATEGORY, transaction.getCategory());
                values.put(TransactionDatabaseHelper.COLUMN_NOTE, transaction.getNote());
                values.put(TransactionDatabaseHelper.COLUMN_DATE, transaction.getDate());
                
                // 插入数据
                db.insert(TransactionDatabaseHelper.TABLE_NAME, null, values);
            }
            
            // 标记事务成功
            db.setTransactionSuccessful();
        } finally {
            // 结束事务
            if (db != null) {
                db.endTransaction();
                db.close();
            }
        }
    }

    /**
     * 从数据库读取所有交易记录
     * @return 交易记录列表
     */
    public List<Transaction> getAllTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            // 获取可读的数据库
            db = dbHelper.getReadableDatabase();
            
            // 定义要查询的列
            String[] projection = {
                    TransactionDatabaseHelper.COLUMN_ID,
                    TransactionDatabaseHelper.COLUMN_AMOUNT,
                    TransactionDatabaseHelper.COLUMN_CATEGORY,
                    TransactionDatabaseHelper.COLUMN_NOTE,
                    TransactionDatabaseHelper.COLUMN_DATE
            };
            
            // 执行查询
            cursor = db.query(
                    TransactionDatabaseHelper.TABLE_NAME,  // 表名
                    projection,                     // 要查询的列
                    null,                          // WHERE子句
                    null,                          // WHERE参数
                    null,                          // GROUP BY
                    null,                          // HAVING
                    TransactionDatabaseHelper.COLUMN_DATE + " DESC"  // ORDER BY，按日期降序
            );
            
            // 遍历结果
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(TransactionDatabaseHelper.COLUMN_ID));
                double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(TransactionDatabaseHelper.COLUMN_AMOUNT));
                String category = cursor.getString(cursor.getColumnIndexOrThrow(TransactionDatabaseHelper.COLUMN_CATEGORY));
                String note = cursor.getString(cursor.getColumnIndexOrThrow(TransactionDatabaseHelper.COLUMN_NOTE));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(TransactionDatabaseHelper.COLUMN_DATE));
                
                // 创建Transaction对象并添加到列表
                Transaction transaction = new Transaction(id, amount, category, note, date);
                transactions.add(transaction);
            }
        } finally {
            // 关闭Cursor和数据库
            if (cursor != null) {
                cursor.close();
            }
            if (db != null) {
                db.close();
            }
        }
        
        return transactions;
    }

    /**
     * 关闭数据库连接
     */
    public void close() {
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}
