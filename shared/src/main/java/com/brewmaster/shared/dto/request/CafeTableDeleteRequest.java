package com.brewmaster.shared.dto.request;

import java.io.Serializable;

public class CafeTableDeleteRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private long id;

    public CafeTableDeleteRequest() {
    }

    public CafeTableDeleteRequest(long id) {
        this.id = id;
    }

    public long getId() {
        return id;
    }
}
