package com.example.myapplication.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.myapplication.model.Transaction;
import com.example.myapplication.repository.TransactionRepository;

import java.util.List;

/**
 * 消费记录 ViewModel
 * 负责管理消费记录数据和业务逻辑
 */
public class ExpenseViewModel extends ViewModel {

    // 使用 Repository 管理数据
    private TransactionRepository repository;

    // 消费记录列表（使用 LiveData 以便观察数据变化）
    private MutableLiveData<List<Transaction>> transactionList;

    // 总消费金额（使用 LiveData 以便观察数据变化）
    private MutableLiveData<Double> totalAmount;

    /**
     * 构造方法
     */
    public ExpenseViewModel() {
        repository = TransactionRepository.getInstance();
        transactionList = new MutableLiveData<>();
        totalAmount = new MutableLiveData<>();

        // 初始化数据
        refreshData();
    }

    /**
     * 刷新数据（从 Repository 获取最新数据）
     */
    private void refreshData() {
        // 获取所有消费记录
        List<Transaction> transactions = repository.getAllTransactions();
        transactionList.setValue(transactions);

        // 计算总金额
        double total = repository.getTotalExpense();
        totalAmount.setValue(total);
    }

    /**
     * 获取消费记录列表（可观察）
     * @return 消费记录列表的 LiveData
     */
    public LiveData<List<Transaction>> getTransactionList() {
        return transactionList;
    }

    /**
     * 获取总消费金额（可观察）
     * @return 总消费金额的 LiveData
     */
    public LiveData<Double> getTotalAmount() {
        return totalAmount;
    }

    /**
     * 添加消费记录
     * @param amount 消费金额
     * @param category 消费类别
     * @param note 备注
     * @param date 日期
     */
    public void addTransaction(double amount, String category, String note, String date) {
        // 调用 Repository 添加记录
        repository.addTransaction(amount, category, note, date);

        // 刷新数据
        refreshData();
    }

    /**
     * 添加消费记录（使用 Transaction 对象）
     * @param transaction 消费记录对象
     */
    public void addTransaction(Transaction transaction) {
        // 调用 Repository 添加记录
        repository.addTransaction(transaction);

        // 刷新数据
        refreshData();
    }

    /**
     * 删除消费记录
     * @param transactionId 要删除的记录ID
     * @return 是否删除成功
     */
    public boolean deleteTransaction(int transactionId) {
        boolean result = repository.deleteTransaction(transactionId);
        if (result) {
            refreshData();
        }
        return result;
    }

    /**
     * 删除消费记录（根据位置）
     * @param position 要删除的记录位置
     * @return 是否删除成功
     */
    public boolean deleteTransactionAt(int position) {
        boolean result = repository.deleteTransactionAt(position);
        if (result) {
            refreshData();
        }
        return result;
    }

    /**
     * 获取所有消费记录（直接列表）
     * @return 所有消费记录列表
     */
    public List<Transaction> getAllTransactionsDirect() {
        return repository.getAllTransactions();
    }

    /**
     * 获取总消费金额（直接值）
     * @return 总消费金额
     */
    public double getTotalExpenseDirect() {
        return repository.getTotalExpense();
    }

    /**
     * 清空所有消费记录
     */
    public void clearAllTransactions() {
        repository.clearAllTransactions();
        refreshData();
    }

    /**
     * 获取消费记录数量
     * @return 消费记录数量
     */
    public int getTransactionCount() {
        return repository.getTransactionCount();
    }

    /**
     * 获取指定位置的消费记录
     * @param position 位置
     * @return 消费记录对象，如果位置无效则返回null
     */
    public Transaction getTransactionAt(int position) {
        return repository.getTransactionAt(position);
    }

    /**
     * 设置交易记录列表（用于从数据库读取数据后更新）
     * @param transactions 交易记录列表
     */
    public void setTransactions(List<Transaction> transactions) {
        repository.setTransactions(transactions);
        refreshData();
    }
}