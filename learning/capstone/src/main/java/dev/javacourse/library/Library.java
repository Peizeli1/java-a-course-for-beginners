package dev.javacourse.library;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 无外部副作用的内存图书馆。单个实例的公开操作同步，以保持馆藏与活动借阅的复合不变量。
 * 多实例、多进程和数据库幂等不属于本项目的并发与持久化承诺。
 */
public final class Library {
    private final Map<String, BookCopy> copies = new LinkedHashMap<>();
    private final Map<String, Loan> activeLoans = new LinkedHashMap<>();

    public synchronized BookCopy register(BookCopy copy) {
        if (copies.containsKey(copy.id())) {
            throw new IllegalArgumentException("馆藏编号已存在：" + copy.id());
        }
        copies.put(copy.id(), copy);
        return copy;
    }

    public synchronized Optional<BookCopy> findCopy(String copyId) {
        return Optional.ofNullable(copies.get(Book.requireText(copyId, "馆藏编号")));
    }

    public synchronized Loan borrow(String copyId, String memberId) {
        BookCopy copy = findCopy(copyId).orElseThrow(() -> unknownCopy(copyId));
        Loan loan = copy.lendTo(memberId);
        activeLoans.put(copyId, loan);
        return loan;
    }

    public synchronized void returnBook(String copyId, String memberId) {
        BookCopy copy = findCopy(copyId).orElseThrow(() -> unknownCopy(copyId));
        copy.returnBy(memberId);
        activeLoans.remove(copyId);
    }

    public synchronized Optional<Loan> findActiveLoan(String copyId) {
        return Optional.ofNullable(activeLoans.get(Book.requireText(copyId, "馆藏编号")));
    }

    public synchronized Loan activeLoan(String copyId) {
        return findActiveLoan(copyId).orElseThrow(() -> new IllegalStateException("馆藏没有活动借阅：" + copyId));
    }

    public synchronized List<BookCopy> search(String query) {
        String normalized = Book.requireText(query, "查询词").toLowerCase(java.util.Locale.ROOT);
        return copies.values().stream()
                .filter(copy -> matches(copy, normalized))
                .sorted(displayOrder())
                .toList();
    }

    public synchronized List<BookCopy> listCopies() {
        return copies.values().stream().sorted(displayOrder()).toList();
    }

    public synchronized Collection<Loan> activeLoans() {
        return List.copyOf(activeLoans.values());
    }

    private static Comparator<BookCopy> displayOrder() {
        return Comparator.comparing((BookCopy copy) -> copy.book().title())
                .thenComparing(copy -> copy.book().author())
                .thenComparing(BookCopy::id);
    }

    private static boolean matches(BookCopy copy, String query) {
        return copy.id().toLowerCase(java.util.Locale.ROOT).contains(query)
                || copy.book().title().toLowerCase(java.util.Locale.ROOT).contains(query)
                || copy.book().author().toLowerCase(java.util.Locale.ROOT).contains(query)
                || copy.book().isbn().value().equals(query.replace("-", ""));
    }

    private static IllegalArgumentException unknownCopy(String copyId) {
        return new IllegalArgumentException("未知馆藏编号：" + copyId);
    }
}
