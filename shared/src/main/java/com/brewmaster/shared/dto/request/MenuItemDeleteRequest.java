package com.brewmaster.shared.dto.request;

import java.io.Serializable;

public class MenuItemDeleteRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private long id;

    public MenuItemDeleteRequest() {
    }

    public MenuItemDeleteRequest(long id) {
        this.id = id;
    }

    public long getId() {
        return id;
    }
}
