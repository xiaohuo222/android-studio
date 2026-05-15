package com.example.myapplication.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.ImageButton; // 需要引入ImageButton以使用删除按钮
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplication.R;
import com.example.myapplication.model.Transaction;
import java.util.ArrayList;
import java.util.List;

/**
 * 消费记录列表适配器
 * 负责将 Transaction 数据绑定到 RecyclerView 的每一项
 */
public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    // 数据源
    private List<Transaction> transactionList = new ArrayList<>();

    // --- 新增部分：定义接口 ---
    public interface OnItemClickListener {
        void onItemClick(int position);
        void onDeleteClick(int position);
    }

    private OnItemClickListener listener;

    // --- 新增部分：提供设置监听器的方法 ---
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    /**
     * 设置新的数据列表并刷新视图
     * @param newTransactions 新的数据列表
     */
    public void setTransactions(List<Transaction> newTransactions) {
        this.transactionList = newTransactions;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        Transaction transaction = transactionList.get(position);
        holder.tvCategory.setText(transaction.getCategory());
        holder.tvAmount.setText(String.format("¥ %.2f", transaction.getAmount()));
        holder.tvDate.setText(transaction.getDate());

        // --- 新增部分：设置删除按钮点击事件 ---
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(position);
            }
        });

        // 如果你还需要整行点击事件，可以在这里添加
        // holder.itemView.setOnClickListener(v -> {
        //     if (listener != null) {
        //         listener.onItemClick(position);
        //     }
        // });
    }

    @Override
    public int getItemCount() {
        return transactionList.size();
    }

    // ViewHolder 模式，用于缓存视图
    static class TransactionViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategory;
        TextView tvAmount;
        TextView tvDate;
        ImageButton btnDelete; // --- 新增部分：声明删除按钮 ---

        public TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvDate = itemView.findViewById(R.id.tvDate);

            // --- 新增部分：绑定删除按钮 ---
            // 注意：这要求你的 item_transaction.xml 布局中必须有一个 ID 为 btnDelete 的按钮
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}