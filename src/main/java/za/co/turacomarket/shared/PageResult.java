package za.co.turacomarket.shared;

import java.util.List;

/** One page of a list. Pages are numbered from 1. */
public record PageResult<T>(List<T> items, int page, int pageCount, long total) {

    public static final int DEFAULT_SIZE = 12;

    public static final int MAX_SIZE = 48;

    /** The zero-based page index to query for. */
    public static int index(int page) {
        return Math.min(Math.max(page, 1), 10_000) - 1;
    }

    public static int size(int requested) {
        return Math.min(Math.max(requested, 1), MAX_SIZE);
    }
}
