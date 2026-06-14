package com.brewmaster.shared.dto.request;

import java.io.Serializable;

public class IngredientDeleteRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private long id;

    public IngredientDeleteRequest() {
    }

    public IngredientDeleteRequest(long id) {
        this.id = id;
    }

    public long getId() {
        return id;
    }
}
