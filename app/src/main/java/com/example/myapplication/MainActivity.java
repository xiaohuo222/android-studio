package com.example.myapplication;


import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.adapter.TransactionAdapter;
import com.example.myapplication.broadcast.BroadcastConstants;
import com.example.myapplication.broadcast.ExpenseUpdateReceiver;
import com.example.myapplication.database.TransactionDao;
import com.example.myapplication.model.Transaction;
import com.example.myapplication.service.ExpenseMonitorService;
import com.example.myapplication.viewmodel.ExpenseViewModel;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private ExpenseViewModel viewModel;
    private TransactionAdapter adapter;
    private TextView tvTotalAmount;

    // 输入框声明
    private EditText etAmount;
    private EditText etCategory;
    private EditText etNote;

    // 数据库相关
    private TransactionDao transactionDao;

    // 广播相关
    private ExpenseUpdateReceiver expenseUpdateReceiver;
    private Button btnSendBroadcast;

    // Service相关
    private Button btnStartService;
    private Button btnStopService;
    private TextView tvServiceStatus;

    // ContentProvider测试相关
    private Button btnTestProvider;

    // Hacker News 相关
    private Button btnOpenHackerNews;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 初始化 ViewModel
        viewModel = new ViewModelProvider(this).get(ExpenseViewModel.class);

        // 初始化 UI 组件
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        Button btnAddExpense = findViewById(R.id.btnAddExpense);
        RecyclerView recyclerView = findViewById(R.id.rvExpenseList);

        // 初始化输入框
        etAmount = findViewById(R.id.etAmount);
        etCategory = findViewById(R.id.etCategory);
        etNote = findViewById(R.id.etNote);

        // 初始化 RecyclerView 适配器
        adapter = new TransactionAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // 设置适配器的点击监听器（用于删除操作）
        adapter.setOnItemClickListener(new TransactionAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                // 点击项目时的操作（可选）
            }

            @Override
            public void onDeleteClick(int position) {
                // 删除按钮点击
                viewModel.deleteTransactionAt(position);
            }
        });

        // 观察数据变化
        viewModel.getTransactionList().observe(this, transactions -> {
            adapter.setTransactions(transactions);
        });

        viewModel.getTotalAmount().observe(this, total -> {
            tvTotalAmount.setText(String.format("总金额: ¥ %.2f", total));
        });

        // 设置添加按钮点击事件
        btnAddExpense.setOnClickListener(v -> {
            addExpenseFromInput();
        });

        // 初始化文件存储功能组件
        Button btnSave = findViewById(R.id.btnSave);
        Button btnRead = findViewById(R.id.btnRead);
        Button btnSendNotification = findViewById(R.id.btnSendNotification);

        // 设置文件存储功能按钮的点击事件
        btnSave.setOnClickListener(v -> {
            saveDataToFile();
        });

        btnRead.setOnClickListener(v -> {
            readDataFromFile();
        });

        // 设置通知功能按钮的点击事件
        btnSendNotification.setOnClickListener(v -> {
            // 创建NotificationHelper实例并发送通知
            NotificationHelper notificationHelper = new NotificationHelper(this);
            notificationHelper.sendExpenseReminderNotification();
            Toast.makeText(this, "记账提醒通知已发送", Toast.LENGTH_SHORT).show();
        });

        // 初始化数据库DAO
        transactionDao = new TransactionDao(this);

        // 初始化广播功能按钮
        btnSendBroadcast = findViewById(R.id.btnSendBroadcast);
        btnSendBroadcast.setOnClickListener(v -> {
            sendExpenseUpdateBroadcast();
        });

        // 初始化Service功能组件
        btnStartService = findViewById(R.id.btnStartService);
        btnStopService = findViewById(R.id.btnStopService);
        tvServiceStatus = findViewById(R.id.tvServiceStatus);

        // 设置Service功能按钮的点击事件
        btnStartService.setOnClickListener(v -> {
            startExpenseMonitorService();
        });

        btnStopService.setOnClickListener(v -> {
            stopExpenseMonitorService();
        });

        // 初始化ContentProvider测试按钮
        btnTestProvider = findViewById(R.id.btnTestProvider);
        btnTestProvider.setOnClickListener(v -> {
            testContentProvider();
        });

        // 初始化Hacker News按钮
        btnOpenHackerNews = findViewById(R.id.btn_open_hacker_news);
        btnOpenHackerNews.setOnClickListener(v -> {
            openHackerNewsActivity();
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        // 注册广播接收器
        registerExpenseUpdateReceiver();
    }

    @Override
    protected void onStop() {
        super.onStop();
        // 注销广播接收器
        unregisterExpenseUpdateReceiver();
    }

    /**
     * 注册广播接收器
     */
    private void registerExpenseUpdateReceiver() {
        if (expenseUpdateReceiver == null) {
            expenseUpdateReceiver = new ExpenseUpdateReceiver();
            // 创建IntentFilter
            android.content.IntentFilter filter = new android.content.IntentFilter();
            filter.addAction(BroadcastConstants.ACTION_EXPENSE_UPDATED);
            // 注册广播接收器
            registerReceiver(expenseUpdateReceiver, filter);
        }
    }

    /**
     * 注销广播接收器
     */
    private void unregisterExpenseUpdateReceiver() {
        if (expenseUpdateReceiver != null) {
            unregisterReceiver(expenseUpdateReceiver);
            expenseUpdateReceiver = null;
        }
    }

    /**
     * 发送账目更新广播
     */
    private void sendExpenseUpdateBroadcast() {
        // 获取当前的交易记录列表
        List<Transaction> transactions = viewModel.getTransactionList().getValue();
        int expenseCount = (transactions != null) ? transactions.size() : 0;
        double totalAmount = viewModel.getTotalAmount().getValue() != null ? viewModel.getTotalAmount().getValue()
                : 0.0;

        // 创建Intent
        android.content.Intent intent = new android.content.Intent(BroadcastConstants.ACTION_EXPENSE_UPDATED);
        // 添加额外数据
        intent.putExtra(BroadcastConstants.EXTRA_EXPENSE_COUNT, expenseCount);
        intent.putExtra(BroadcastConstants.EXTRA_TOTAL_AMOUNT, totalAmount);
        // 发送广播
        sendBroadcast(intent);

        // 显示发送成功的提示
        Toast.makeText(this, "账目更新广播已发送", Toast.LENGTH_SHORT).show();
    }

    /**
     * 启动记账监控服务
     */
    private void startExpenseMonitorService() {
        // 创建Intent
        android.content.Intent intent = new android.content.Intent(this, ExpenseMonitorService.class);
        // 启动服务
        startService(intent);
        // 更新状态显示
        tvServiceStatus.setText("后台任务状态：已启动");
        // 显示提示
        Toast.makeText(this, "后台任务已启动", Toast.LENGTH_SHORT).show();
    }

    /**
     * 停止记账监控服务
     */
    private void stopExpenseMonitorService() {
        // 创建Intent
        android.content.Intent intent = new android.content.Intent(this, ExpenseMonitorService.class);
        // 停止服务
        stopService(intent);
        // 更新状态显示
        tvServiceStatus.setText("后台任务状态：已停止");
        // 显示提示
        Toast.makeText(this, "后台任务已停止", Toast.LENGTH_SHORT).show();
    }

    /**
     * 测试ContentProvider
     */
    private void testContentProvider() {
        // 测试查询操作
        android.database.Cursor cursor = getContentResolver().query(
                com.example.myapplication.provider.ExpenseContract.ExpenseEntry.CONTENT_URI,
                null, // 所有列
                null, // 无选择条件
                null, // 无选择参数
                com.example.myapplication.provider.ExpenseContract.ExpenseEntry.COLUMN_DATE + " DESC" // 按日期降序
        );

        if (cursor != null) {
            StringBuilder result = new StringBuilder();
            result.append("ContentProvider查询结果：\n\n");

            int count = 0;
            while (cursor.moveToNext() && count < 5) { // 只显示前5条
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(
                        com.example.myapplication.provider.ExpenseContract.ExpenseEntry.COLUMN_ID));
                double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(
                        com.example.myapplication.provider.ExpenseContract.ExpenseEntry.COLUMN_AMOUNT));
                String category = cursor.getString(cursor.getColumnIndexOrThrow(
                        com.example.myapplication.provider.ExpenseContract.ExpenseEntry.COLUMN_CATEGORY));
                String note = cursor.getString(cursor.getColumnIndexOrThrow(
                        com.example.myapplication.provider.ExpenseContract.ExpenseEntry.COLUMN_NOTE));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(
                        com.example.myapplication.provider.ExpenseContract.ExpenseEntry.COLUMN_DATE));

                result.append("ID: " + id + "\n");
                result.append("金额: ¥" + amount + "\n");
                result.append("分类: " + category + "\n");
                result.append("备注: " + note + "\n");
                result.append("日期: " + date + "\n");
                result.append("------------------\n");
                count++;
            }

            if (count == 0) {
                result.append("暂无记录");
            }

            cursor.close();

            // 显示查询结果
            Toast.makeText(this, result.toString(), Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "查询失败", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 从输入框获取数据并添加消费记录
     */
    private void addExpenseFromInput() {
        // 获取输入内容
        String amountStr = etAmount.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        String note = etNote.getText().toString().trim();

        // 输入验证
        if (!validateInput(amountStr, category)) {
            return; // 验证失败，不继续执行
        }

        try {
            // 解析金额
            double amount = Double.parseDouble(amountStr);

            // 验证金额必须大于0
            if (amount <= 0) {
                Toast.makeText(this, "金额必须大于0", Toast.LENGTH_SHORT).show();
                return;
            }

            // 获取当前日期时间
            String currentDate = getCurrentDateTime();

            // 添加消费记录到 ViewModel
            viewModel.addTransaction(amount, category, note, currentDate);

            // 清空输入框
            clearInputFields();

            // 显示成功提示
            Toast.makeText(this, "消费记录添加成功", Toast.LENGTH_SHORT).show();

        } catch (NumberFormatException e) {
            // 金额格式错误
            Toast.makeText(this, "金额格式不正确，请输入有效的数字", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 验证输入数据
     * 
     * @param amountStr 金额字符串
     * @param category  分类
     * @return 验证是否通过
     */
    private boolean validateInput(String amountStr, String category) {
        // 验证金额不能为空
        if (TextUtils.isEmpty(amountStr)) {
            Toast.makeText(this, "请输入金额", Toast.LENGTH_SHORT).show();
            etAmount.requestFocus();
            return false;
        }

        // 验证分类不能为空
        if (TextUtils.isEmpty(category)) {
            Toast.makeText(this, "请输入消费分类", Toast.LENGTH_SHORT).show();
            etCategory.requestFocus();
            return false;
        }

        return true;
    }

    /**
     * 清空输入框
     */
    private void clearInputFields() {
        etAmount.setText("");
        etCategory.setText("");
        etNote.setText("");

        // 将焦点设置回金额输入框，方便用户继续输入
        etAmount.requestFocus();
    }

    /**
     * 获取当前日期时间
     * 
     * @return 格式化的日期时间字符串
     */
    private String getCurrentDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }

    /**
     * 获取当前日期（仅日期部分）
     * 
     * @return 格式化的日期字符串
     */
    private String getCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return sdf.format(new Date());
    }

    /**
     * 保存数据到SQLite数据库
     */
    private void saveDataToFile() {
        // 获取当前的交易记录列表
        List<Transaction> transactions = viewModel.getTransactionList().getValue();

        if (transactions == null || transactions.isEmpty()) {
            Toast.makeText(this, "没有记录可保存", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // 保存到数据库
            transactionDao.saveTransactions(transactions);

            // 显示保存成功的提示
            Toast.makeText(this, "数据保存到数据库成功", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            // 处理异常
            e.printStackTrace();
            Toast.makeText(this, "保存失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 从SQLite数据库读取数据
     */
    private void readDataFromFile() {
        try {
            // 从数据库读取所有记录
            List<Transaction> transactions = transactionDao.getAllTransactions();

            if (transactions.isEmpty()) {
                Toast.makeText(this, "数据库中没有记录", Toast.LENGTH_SHORT).show();
                return;
            }

            // 更新ViewModel中的数据
            viewModel.setTransactions(transactions);

            // 显示读取成功的提示
            Toast.makeText(this, "从数据库读取成功，共 " + transactions.size() + " 条记录", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            // 处理异常
            e.printStackTrace();
            Toast.makeText(this, "读取失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 打开 Hacker News 页面
     */
    private void openHackerNewsActivity() {
        Intent intent = new Intent(this, com.example.myapplication.hackernews.HackerNewsActivity.class);
        startActivity(intent);
    }

}