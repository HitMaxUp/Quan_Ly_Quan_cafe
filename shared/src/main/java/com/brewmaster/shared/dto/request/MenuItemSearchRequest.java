package com.brewmaster.shared.dto.request;

import java.io.Serializable;

public class MenuItemSearchRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private String keyword;

    public MenuItemSearchRequest() {
    }

    public MenuItemSearchRequest(String keyword) {
        this.keyword = keyword;
    }

    public String getKeyword() {
        return keyword;
    }
}
