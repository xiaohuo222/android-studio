package com.example.myapplication.hackernews;

/**
 * 新闻项实体类
 * 对应 Hacker News API 单条新闻详情的 JSON 结构
 */
public class NewsItem {
    // 新闻编号
    private int id;
    // 数据类型（如 story、comment 等）
    private String type;
    // 作者
    private String by;
    // 发布时间（Unix 时间戳）
    private long time;
    // 原始链接
    private String url;
    // 分数/热度
    private int score;
    // 新闻标题
    private String title;
    // 评论数量
    private int descendants;

    /**
     * 构造方法
     * @param id 新闻编号
     * @param type 数据类型
     * @param by 作者
     * @param time 发布时间
     * @param url 原始链接
     * @param score 分数
     * @param title 新闻标题
     * @param descendants 评论数量
     */
    public NewsItem(int id, String type, String by, long time, String url, int score, String title, int descendants) {
        this.id = id;
        this.type = type;
        this.by = by;
        this.time = time;
        this.url = url;
        this.score = score;
        this.title = title;
        this.descendants = descendants;
    }

    // Getter 方法

    public int getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getBy() {
        return by;
    }

    public long getTime() {
        return time;
    }

    public String getUrl() {
        return url;
    }

    public int getScore() {
        return score;
    }

    public String getTitle() {
        return title;
    }

    public int getDescendants() {
        return descendants;
    }
}
