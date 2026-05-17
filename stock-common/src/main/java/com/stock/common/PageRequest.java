package com.stock.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageRequest implements Serializable {
    private int page;
    private int size;
    private String sortBy;
    private String sortDirection;

    public PageRequest(int page, int size) {
        this.page = page;
        this.size = size;
    }

    public int getOffset() {
        return page * size;
    }

    public int getLimit() {
        return size;
    }
}
