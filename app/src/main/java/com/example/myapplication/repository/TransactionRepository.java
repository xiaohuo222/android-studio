package com.example.myapplication.repository;

import com.example.myapplication.model.Transaction;

import java.util.ArrayList;
import java.util.List;

/**
 * 消费记录仓库类
 * 负责统一管理消费记录数据
 */
public class TransactionRepository {

    // 内存中的消费记录列表
    private List<Transaction> transactionList;

    // ID计数器（模拟数据库自增ID）
    private int nextId = 1;

    // 单例模式实例
    private static TransactionRepository instance;

    /**
     * 私有构造方法（单例模式）
     */
    private TransactionRepository() {
        transactionList = new ArrayList<>();
        // 可以在这里添加一些测试数据
        initializeSampleData();
    }

    /**
     * 获取单例实例
     * @return TransactionRepository 实例
     */
    public static synchronized TransactionRepository getInstance() {
        if (instance == null) {
            instance = new TransactionRepository();
        }
        return instance;
    }

    /**
     * 添加消费记录
     * @param amount 消费金额
     * @param category 消费类别
     * @param note 备注
     * @param date 日期
     * @return 添加成功的消费记录对象
     */
    public Transaction addTransaction(double amount, String category, String note, String date) {
        Transaction transaction = new Transaction(nextId++, amount, category, note, date);
        transactionList.add(0, transaction); // 添加到开头，最新的记录显示在最前面
        return transaction;
    }

    /**
     * 添加消费记录（使用对象）
     * @param transaction 消费记录对象
     * @return 添加成功的消费记录对象
     */
    public Transaction addTransaction(Transaction transaction) {
        // 如果 transaction 没有ID，则分配一个
        if (transaction.getId() == 0) {
            transaction.setId(nextId++);
        }
        transactionList.add(0, transaction); // 添加到开头
        return transaction;
    }

    /**
     * 删除消费记录
     * @param transactionId 要删除的记录ID
     * @return 是否删除成功
     */
    public boolean deleteTransaction(int transactionId) {
        for (int i = 0; i < transactionList.size(); i++) {
            if (transactionList.get(i).getId() == transactionId) {
                transactionList.remove(i);
                return true;
            }
        }
        return false;
    }

    /**
     * 删除消费记录（根据位置）
     * @param position 要删除的记录位置
     * @return 是否删除成功
     */
    public boolean deleteTransactionAt(int position) {
        if (position >= 0 && position < transactionList.size()) {
            transactionList.remove(position);
            return true;
        }
        return false;
    }

    /**
     * 获取所有消费记录
     * @return 所有消费记录的列表
     */
    public List<Transaction> getAllTransactions() {
        return new ArrayList<>(transactionList); // 返回副本，防止外部修改
    }

    /**
     * 获取总消费金额
     * @return 总消费金额
     */
    public double getTotalExpense() {
        double total = 0.0;
        for (Transaction transaction : transactionList) {
            total += transaction.getAmount();
        }
        return total;
    }

    /**
     * 获取指定月份的消费记录
     * @param month 月份（格式：yyyy-MM）
     * @return 该月份的消费记录列表
     */
    public List<Transaction> getTransactionsByMonth(String month) {
        List<Transaction> filteredList = new ArrayList<>();
        for (Transaction transaction : transactionList) {
            if (transaction.getDate().startsWith(month)) {
                filteredList.add(transaction);
            }
        }
        return filteredList;
    }

    /**
     * 获取指定类别的消费记录
     * @param category 消费类别
     * @return 该类别的消费记录列表
     */
    public List<Transaction> getTransactionsByCategory(String category) {
        List<Transaction> filteredList = new ArrayList<>();
        for (Transaction transaction : transactionList) {
            if (category.equals(transaction.getCategory())) {
                filteredList.add(transaction);
            }
        }
        return filteredList;
    }

    /**
     * 获取指定类别的总消费金额
     * @param category 消费类别
     * @return 该类别的总消费金额
     */
    public double getTotalExpenseByCategory(String category) {
        double total = 0.0;
        for (Transaction transaction : transactionList) {
            if (category.equals(transaction.getCategory())) {
                total += transaction.getAmount();
            }
        }
        return total;
    }

    /**
     * 获取消费记录数量
     * @return 消费记录数量
     */
    public int getTransactionCount() {
        return transactionList.size();
    }

    /**
     * 获取指定位置的消费记录
     * @param position 位置
     * @return 消费记录对象，如果位置无效则返回null
     */
    public Transaction getTransactionAt(int position) {
        if (position >= 0 && position < transactionList.size()) {
            return transactionList.get(position);
        }
        return null;
    }

    /**
     * 根据ID获取消费记录
     * @param id 记录ID
     * @return 消费记录对象，如果不存在则返回null
     */
    public Transaction getTransactionById(int id) {
        for (Transaction transaction : transactionList) {
            if (transaction.getId() == id) {
                return transaction;
            }
        }
        return null;
    }

    /**
     * 清空所有消费记录
     */
    public void clearAllTransactions() {
        transactionList.clear();
        nextId = 1; // 重置ID计数器
    }

    /**
     * 更新消费记录
     * @param updatedTransaction 更新后的消费记录对象
     * @return 是否更新成功
     */
    public boolean updateTransaction(Transaction updatedTransaction) {
        for (int i = 0; i < transactionList.size(); i++) {
            if (transactionList.get(i).getId() == updatedTransaction.getId()) {
                transactionList.set(i, updatedTransaction);
                return true;
            }
        }
        return false;
    }

    /**
     * 初始化示例数据（用于测试）
     */
    private void initializeSampleData() {
        addTransaction(25.50, "餐饮", "午餐", "2024-01-15 12:30:00");
        addTransaction(8.00, "交通", "地铁", "2024-01-15 08:15:00");
        addTransaction(45.00, "学习", "购买书籍", "2024-01-14 16:20:00");
        addTransaction(15.00, "餐饮", "晚餐", "2024-01-14 19:45:00");
        addTransaction(30.00, "娱乐", "电影票", "2024-01-13 20:00:00");
    }

    /**
     * 获取所有消费类别（去重）
     * @return 所有消费类别的列表
     */
    public List<String> getAllCategories() {
        List<String> categories = new ArrayList<>();
        for (Transaction transaction : transactionList) {
            String category = transaction.getCategory();
            if (!categories.contains(category)) {
                categories.add(category);
            }
        }
        return categories;
    }

    /**
     * 设置交易记录列表（用于从数据库读取数据后更新）
     * @param transactions 交易记录列表
     */
    public void setTransactions(List<Transaction> transactions) {
        transactionList.clear();
        transactionList.addAll(transactions);
        
        // 更新nextId，确保新添加的记录ID不会重复
        int maxId = 0;
        for (Transaction transaction : transactions) {
            if (transaction.getId() > maxId) {
                maxId = transaction.getId();
            }
        }
        nextId = maxId + 1;
    }
}