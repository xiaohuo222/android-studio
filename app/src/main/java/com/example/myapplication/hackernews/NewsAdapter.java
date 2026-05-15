package com.example.myapplication.hackernews;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;

import java.util.List;

/**
 * 新闻列表适配器
 * 负责将新闻数据绑定到列表项视图
 */
public class NewsAdapter extends RecyclerView.Adapter<NewsAdapter.NewsViewHolder> {

    // 新闻数据列表
    private List<NewsItem> newsList;

    /**
     * 构造方法
     * @param newsList 新闻数据列表
     */
    public NewsAdapter(List<NewsItem> newsList) {
        this.newsList = newsList;
    }

    /**
     * 更新数据列表
     * @param newsList 新的新闻数据列表
     */
    public void updateData(List<NewsItem> newsList) {
        this.newsList = newsList;
        notifyDataSetChanged();
    }

    /**
     * 创建 ViewHolder
     */
    @NonNull
    @Override
    public NewsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // 加载列表项布局
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_news, parent, false);
        return new NewsViewHolder(itemView);
    }

    /**
     * 绑定数据到 ViewHolder
     */
    @Override
    public void onBindViewHolder(@NonNull NewsViewHolder holder, int position) {
        // 获取当前位置的新闻项
        NewsItem newsItem = newsList.get(position);
        
        // 绑定数据到视图
        holder.tvTitle.setText(newsItem.getTitle());
        holder.tvBy.setText("作者: " + newsItem.getBy());
        holder.tvScore.setText("分数: " + newsItem.getScore());
        holder.tvTime.setText("时间: " + newsItem.getTime());
        holder.tvDescendants.setText("评论: " + newsItem.getDescendants());
    }

    /**
     * 获取数据项数量
     */
    @Override
    public int getItemCount() {
        return newsList != null ? newsList.size() : 0;
    }

    /**
     * 新闻列表项的 ViewHolder
     */
    public static class NewsViewHolder extends RecyclerView.ViewHolder {
        // 视图组件
        TextView tvTitle;
        TextView tvBy;
        TextView tvScore;
        TextView tvTime;
        TextView tvDescendants;

        /**
         * 构造方法
         * @param itemView 列表项视图
         */
        public NewsViewHolder(@NonNull View itemView) {
            super(itemView);
            // 初始化视图组件
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvBy = itemView.findViewById(R.id.tv_by);
            tvScore = itemView.findViewById(R.id.tv_score);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvDescendants = itemView.findViewById(R.id.tv_descendants);
        }
    }
}
