package com.jansetu.util;

import java.util.List;
import java.util.stream.Collectors;

/* Generic class: one page of any type of list. */
public class Page<T> {

    private final List<T> items;

    private Page(List<T> items) {
        this.items = items;
    }

    // Generic method with an upper-bounded wildcard. Page numbers start from 0.
    public static <E> Page<E> of(List<? extends E> all, int number, int size) {
        List<E> items = all.stream()
                .skip((long) number * size)
                .limit(size)
                .collect(Collectors.<E>toList());
        return new Page<>(items);
    }

    public List<T> getItems() {
        return items;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }
}
