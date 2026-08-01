package com.aiquiz.common;

import lombok.Data;
import java.util.List;

@Data
public class PageResult<T> {
    private List<T> records;
    private long total;
    private int size;
    private int current;

    public static <T> PageResult<T> of(List<T> records, long total, int size, int current) {
        PageResult<T> page = new PageResult<>();
        page.setRecords(records);
        page.setTotal(total);
        page.setSize(size);
        page.setCurrent(current);
        return page;
    }
}
