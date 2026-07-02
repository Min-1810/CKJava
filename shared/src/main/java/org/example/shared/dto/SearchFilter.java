package org.example.shared.dto;

import java.io.Serializable;

public class SearchFilter implements Serializable {
    private static final long serialVersionUID = 1L;

    private String keyword;
    private String category;
    private String status;
    private String sortBy;
    private String sortDir; // "ASC" or "DESC"
    private int page;
    private int pageSize;
    private String role;

    public SearchFilter() {
        this.page = 1;
        this.pageSize = 20;
        this.sortDir = "ASC";
    }

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getSortBy() { return sortBy; }
    public void setSortBy(String sortBy) { this.sortBy = sortBy; }

    public String getSortDir() { return sortDir; }
    public void setSortDir(String sortDir) { this.sortDir = sortDir; }

    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }

    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
