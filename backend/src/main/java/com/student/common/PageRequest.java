package com.student.common;

/**
 * 分页请求参数
 */
public class PageRequest {
    private int page = 1;
    private int size = 10;
    private String keyword;

    public int getPage() { return page; }
    public void setPage(int page) { this.page = Math.max(1, page); }
    public int getSize() { return size; }
    public void setSize(int size) { this.size = Math.min(100, Math.max(1, size)); }
    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public int getOffset() { return (page - 1) * size; }
}
