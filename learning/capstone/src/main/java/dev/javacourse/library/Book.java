package dev.javacourse.library;

import java.util.Objects;

public record Book(Isbn isbn, String title, String author) {
    public Book {
        Objects.requireNonNull(isbn, "ISBN");
        title = requireText(title, "书名");
        author = requireText(author, "作者");
    }

    static String requireText(String value, String label) {
        Objects.requireNonNull(value, label);
        String normalized = value.strip();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException(label + "不能为空");
        }
        return normalized;
    }
}
