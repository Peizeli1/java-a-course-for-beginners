package dev.javacourse.library;

import java.util.Objects;

public final class BookCopy {
    private final String id;
    private final Book book;
    private Loan activeLoan;

    public BookCopy(String id, Book book) {
        this.id = Book.requireText(id, "馆藏编号");
        this.book = Objects.requireNonNull(book, "图书");
    }

    public String id() {
        return id;
    }

    public Book book() {
        return book;
    }

    public boolean available() {
        return activeLoan == null;
    }

    Loan lendTo(String memberId) {
        if (!available()) {
            throw new IllegalStateException("馆藏已借出：" + id);
        }
        activeLoan = new Loan(id, memberId);
        return activeLoan;
    }

    void returnBy(String memberId) {
        if (activeLoan == null) {
            throw new IllegalStateException("馆藏未借出：" + id);
        }
        if (!activeLoan.memberId().equals(memberId)) {
            throw new IllegalStateException("只能由借用人归还当前馆藏");
        }
        activeLoan = null;
    }
}
