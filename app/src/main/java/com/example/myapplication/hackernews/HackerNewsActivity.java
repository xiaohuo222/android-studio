package com.example.myapplication.hackernews;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 网络异步请求机制演示版本（第四节课）
 * 使用 ExecutorService + Handler + Message 实现完整的异步网络请求闭环
 */
public class HackerNewsActivity extends AppCompatActivity {

    private static final String TAG = "HackerNewsActivity";
    
    private TextView tvStatus;
    private Button btnLoad;
    private Button btnClear;
    
    // 单线程线程池，用于执行后台任务
    private ExecutorService executorService;
    
    // 与主线程 Looper 绑定的 Handler，用于接收后台线程发送的消息
    private Handler mainHandler;
    
    // 消息类型常量
    private static final int MSG_LOADING = 1;      // 加载中消息
    private static final int MSG_SUCCESS = 2;       // 请求成功消息
    private static final int MSG_ERROR = 3;         // 请求失败消息

    // API 基础路径
    private static final String BASE_URL = "https://hacker-news.firebaseio.com/v0/";
    // 热门新闻 ID 列表接口
    private static final String TOP_STORIES_URL = BASE_URL + "topstories.json";
    // 单条新闻详情接口
    private static final String ITEM_URL = BASE_URL + "item/%d.json";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hacker_news);

        // 初始化 UI 组件
        tvStatus = findViewById(R.id.tv_status);
        btnLoad = findViewById(R.id.btn_load);
        btnClear = findViewById(R.id.btn_clear);
        
        // 初始化单线程线程池
        // 单线程线程池可以保证任务按顺序执行，便于课堂观察执行顺序
        executorService = Executors.newSingleThreadExecutor();
        
        // 初始化 Handler，与主线程的 Looper 绑定
        // 为什么要使用 Looper.getMainLooper()：
        // 1. 确保 Handler 在主线程中运行
        // 2. 这样 handleMessage 方法就会在主线程中被调用，可以安全地更新 UI
        mainHandler = new Handler(Looper.getMainLooper()) {
            @Override
            public void handleMessage(Message msg) {
                // 主线程 UI 更新逻辑：处理从后台线程发送的消息
                Log.d(TAG, "主线程收到消息，what = " + msg.what + "，线程名: " + Thread.currentThread().getName());
                
                switch (msg.what) {
                    case MSG_LOADING:
                        // 处理加载中消息
                        String loadingMessage = (String) msg.obj;
                        Log.d(TAG, "主线程开始更新 TextView 显示加载状态");
                        tvStatus.setText(loadingMessage);
                        btnLoad.setEnabled(false);
                        break;
                    case MSG_SUCCESS:
                        // 处理成功消息
                        List<String> newsTitles = (List<String>) msg.obj;
                        Log.d(TAG, "主线程开始更新 TextView 显示新闻列表");
                        
                        StringBuilder sb = new StringBuilder();
                        sb.append("获取到 ").append(newsTitles.size()).append(" 条热门新闻：\n\n");
                        for (int i = 0; i < newsTitles.size(); i++) {
                            sb.append(i + 1).append(". ").append(newsTitles.get(i)).append("\n\n");
                        }
                        
                        tvStatus.setText(sb.toString());
                        btnLoad.setEnabled(true);
                        break;
                    case MSG_ERROR:
                        // 处理错误消息
                        String errorMessage = (String) msg.obj;
                        Log.d(TAG, "主线程开始更新 TextView 显示错误信息");
                        tvStatus.setText("请求失败：" + errorMessage);
                        btnLoad.setEnabled(true);
                        break;
                }
            }
        };

        // 设置加载按钮点击事件
        btnLoad.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 主线程按钮点击逻辑：处理用户点击事件
                Log.d(TAG, "点击了开始网络请求按钮，当前在主线程: " + Thread.currentThread().getName());
                
                // 加载中消息发送逻辑：先显示加载中状态
                Log.d(TAG, "主线程发送加载中消息");
                Message loadingMessage = Message.obtain();
                loadingMessage.what = MSG_LOADING; // 设置消息类型
                loadingMessage.obj = "正在请求新闻列表，请稍候..."; // 携带加载中提示文字
                mainHandler.sendMessage(loadingMessage);
                
                // 主线程：将后台任务提交给 ExecutorService
                Log.d(TAG, "主线程已提交后台任务");
                executorService.execute(new Runnable() {
                    @Override
                    public void run() {
                        // ExecutorService 后台执行逻辑：执行网络请求
                        Log.d(TAG, "ExecutorService 正在后台线程中执行任务，线程名: " + Thread.currentThread().getName());
                        
                        try {
                            // 第一步：获取新闻ID列表
                            Log.d(TAG, "后台线程开始获取新闻ID列表: " + TOP_STORIES_URL);
                            String topStoriesResponse = fetchData(TOP_STORIES_URL);
                            
                            // 解析JSON数组，获取新闻ID
                            JSONArray topStoriesArray = new JSONArray(topStoriesResponse);
                            Log.d(TAG, "获取到 " + topStoriesArray.length() + " 条新闻ID");
                            
                            // 取前10条新闻ID
                            List<Integer> storyIds = new ArrayList<>();
                            int limit = Math.min(10, topStoriesArray.length());
                            for (int i = 0; i < limit; i++) {
                                storyIds.add(topStoriesArray.getInt(i));
                            }
                            
                            // 第二步：根据ID获取每条新闻详情
                            List<String> newsTitles = new ArrayList<>();
                            for (int storyId : storyIds) {
                                String itemUrl = String.format(ITEM_URL, storyId);
                                Log.d(TAG, "正在获取新闻详情: " + itemUrl);
                                String itemResponse = fetchData(itemUrl);
                                
                                JSONObject itemObject = new JSONObject(itemResponse);
                                String title = itemObject.optString("title", "无标题");
                                newsTitles.add(title);
                                Log.d(TAG, "获取到新闻: " + title);
                            }
                            
                            // 后台线程：创建成功消息并发送给主线程
                            Log.d(TAG, "后台线程准备发送成功消息");
                            Message successMessage = Message.obtain();
                            successMessage.what = MSG_SUCCESS; // 设置消息类型
                            successMessage.obj = newsTitles; // 携带新闻标题列表
                            
                            // Handler.sendMessage 逻辑：将消息发送到主线程的消息队列
                            Log.d(TAG, "后台线程发送成功消息");
                            mainHandler.sendMessage(successMessage);
                            
                        } catch (final Exception e) {
                            // 处理异常
                            Log.e(TAG, "网络请求失败", e);
                            
                            // 后台线程：创建错误消息并发送给主线程
                            Log.d(TAG, "后台线程准备发送错误消息");
                            Message errorMessage = Message.obtain();
                            errorMessage.what = MSG_ERROR; // 设置消息类型
                            errorMessage.obj = e.getMessage(); // 携带错误信息
                            
                            // Handler.sendMessage 逻辑：将错误消息发送到主线程的消息队列
                            Log.d(TAG, "后台线程发送错误消息");
                            mainHandler.sendMessage(errorMessage);
                        }
                    }
                });
                
                // 主线程继续执行，不会等待后台任务完成
                Log.d(TAG, "主线程提交任务后继续执行，不会傻等后台任务完成");
            }
        });
        
        // 设置清空按钮点击事件
        btnClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 清空按钮直接更新 UI 的逻辑：在主线程直接修改 TextView
                Log.d(TAG, "点击了清空按钮，当前仍在主线程: " + Thread.currentThread().getName());
                tvStatus.setText("等待操作");
                btnLoad.setEnabled(true);
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        
        // 释放资源：关闭 ExecutorService
        // 为什么要这样做：
        // 1. 防止线程池中的线程一直运行，导致内存泄漏
        // 2. 确保应用退出时，后台任务能够正确终止
        // 3. 遵循资源管理的最佳实践
        if (executorService != null && !executorService.isShutdown()) {
            Log.d(TAG, "在 onDestroy 中关闭 ExecutorService");
            executorService.shutdown();
        }
        
        // 清理 Handler，避免内存泄漏
        if (mainHandler != null) {
            mainHandler.removeCallbacksAndMessages(null);
        }
    }

    /**
     * 发送 HTTP 请求获取数据
     * @param urlString 请求地址
     * @return 响应字符串
     * @throws IOException 网络请求异常
     */
    private String fetchData(String urlString) throws IOException {
        // 创建 URL 对象
        URL url = new URL(urlString);
        // 打开 HTTP 连接
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        
        try {
            // 设置请求方法为 GET
            connection.setRequestMethod("GET");
            // 设置连接超时时间为 10 秒
            connection.setConnectTimeout(10000);
            // 设置读取超时时间为 10 秒
            connection.setReadTimeout(10000);
            // 设置 User-Agent
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36");
            
            // 获取响应码
            int responseCode = connection.getResponseCode();
            Log.d(TAG, "收到响应码: " + responseCode);

            // 获取输入流
            InputStream inputStream = connection.getInputStream();
            // 使用 BufferedReader 读取响应内容
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
            StringBuilder response = new StringBuilder();
            String line;

            // 读取每一行响应
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }

            // 关闭流
            reader.close();
            inputStream.close();

            // 返回响应内容
            return response.toString();
        } finally {
            // 无论如何都要关闭连接
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}
