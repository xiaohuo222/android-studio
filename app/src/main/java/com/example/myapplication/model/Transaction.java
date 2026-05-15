package com.example.myapplication.model;

import java.io.Serializable;

/**
 * 消费记录实体类
 * 用于存储单笔消费的详细信息
 */
public class Transaction implements Serializable {

    // 消费金额
    private double amount;

    // 消费类别（如：餐饮、交通、学习等）
    private String category;

    // 备注信息
    private String note;

    // 消费日期（格式建议：yyyy-MM-dd HH:mm:ss）
    private String date;

    // 可选的唯一标识符，用于数据库操作
    private int id;

    /**
     * 默认构造方法
     */
    public Transaction() {
        this.amount = 0.0;
        this.category = "";
        this.note = "";
        this.date = "";
    }

    /**
     * 带参数的构造方法
     * @param amount 消费金额
     * @param category 消费类别
     * @param note 备注
     * @param date 日期
     */
    public Transaction(double amount, String category, String note, String date) {
        this.amount = amount;
        this.category = category;
        this.note = note;
        this.date = date;
    }

    /**
     * 完整参数的构造方法（包含ID）
     * @param id 记录ID
     * @param amount 消费金额
     * @param category 消费类别
     * @param note 备注
     * @param date 日期
     */
    public Transaction(int id, double amount, String category, String note, String date) {
        this.id = id;
        this.amount = amount;
        this.category = category;
        this.note = note;
        this.date = date;
    }

    // Getter 和 Setter 方法

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    /**
     * 重写 toString 方法，便于调试和日志输出
     * @return 对象的字符串表示
     */
    @Override
    public String toString() {
        return "Transaction{" +
                "id=" + id +
                ", amount=" + amount +
                ", category='" + category + '\'' +
                ", note='" + note + '\'' +
                ", date='" + date + '\'' +
                '}';
    }

    /**
     * 获取格式化的金额字符串（带人民币符号）
     * @return 格式化后的金额字符串
     */
    public String getFormattedAmount() {
        return String.format("¥ %.2f", amount);
    }

    /**
     * 获取简短的备注信息（如果备注过长则截断）
     * @param maxLength 最大长度
     * @return 截断后的备注
     */
    public String getShortNote(int maxLength) {
        if (note == null || note.length() <= maxLength) {
            return note;
        }
        return note.substring(0, maxLength) + "...";
    }
}
