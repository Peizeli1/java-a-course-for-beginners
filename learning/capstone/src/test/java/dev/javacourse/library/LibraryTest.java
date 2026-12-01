package dev.javacourse.library;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/** 可独立运行的自动验收；无第三方依赖，结果显式逐项报告。 */
public final class LibraryTest {
    private static int passed;

    @FunctionalInterface
    interface CheckedAction {
        void run() throws Exception;
    }

    private static void check(String name, CheckedAction test) throws Exception {
        test.run();
        passed++;
        System.out.println("PASS " + name);
    }

    private static void assertEquals(Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("expected=" + expected + ", actual=" + actual);
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertThrows(Class<? extends Throwable> type, Runnable action) {
        try {
            action.run();
        } catch (Throwable error) {
            if (type.isInstance(error)) {
                return;
            }
            throw new AssertionError("异常类型不符：" + error);
        }
        throw new AssertionError("应抛出 " + type.getSimpleName());
    }

    private static Book book(String title) {
        return new Book(new Isbn("978-0-13-468599-1"), title, "Joshua Bloch");
    }

    public static void main(String[] args) throws Exception {
        check("登记、借出、查询、归还", () -> {
            var library = new Library();
            library.register(new BookCopy("C-1", book("Effective Java")));
            var loan = library.borrow("C-1", "M-1");
            assertEquals("C-1", loan.copyId());
            assertEquals("M-1", loan.memberId());
            assertTrue(!library.findCopy("C-1").orElseThrow().available(), "借出后仍在架");
            library.returnBook("C-1", "M-1");
            assertTrue(library.findCopy("C-1").orElseThrow().available(), "归还后不可借");
            assertTrue(library.findActiveLoan("C-1").isEmpty(), "归还后仍有借阅");
        });
        check("重复馆藏编号被拒绝", () -> {
            var library = new Library();
            library.register(new BookCopy("C-1", book("Java")));
            assertThrows(IllegalArgumentException.class, () -> library.register(new BookCopy("C-1", book("Other"))));
        });
        check("同一馆藏不能同时借给两位会员", () -> {
            var library = new Library();
            library.register(new BookCopy("C-1", book("Java")));
            library.borrow("C-1", "M-1");
            assertThrows(IllegalStateException.class, () -> library.borrow("C-1", "M-2"));
            assertEquals("M-1", library.activeLoan("C-1").memberId());
        });
        check("非借用人归还失败且原借阅未被删除", () -> {
            var library = new Library();
            library.register(new BookCopy("C-1", book("Java")));
            library.borrow("C-1", "M-1");
            assertThrows(IllegalStateException.class, () -> library.returnBook("C-1", "M-2"));
            assertEquals("M-1", library.activeLoan("C-1").memberId());
        });
        check("未借出馆藏不能归还", () -> {
            var library = new Library();
            library.register(new BookCopy("C-1", book("Java")));
            assertThrows(IllegalStateException.class, () -> library.returnBook("C-1", "M-1"));
        });
        check("非法字段与未知馆藏被拒绝", () -> {
            var library = new Library();
            assertThrows(IllegalArgumentException.class, () -> library.register(new BookCopy(" ", book("Java"))));
            assertThrows(NullPointerException.class, () -> new BookCopy("C-1", null));
            assertThrows(IllegalArgumentException.class, () -> library.borrow("unknown", "M-1"));
            assertThrows(IllegalArgumentException.class, () -> new Isbn("9780134685992"));
        });
        check("查询按标题、作者、馆藏稳定排序且不暴露内部集合", () -> {
            var library = new Library();
            library.register(new BookCopy("C-2", book("Java 核心")));
            library.register(new BookCopy("C-1", book("Java 核心")));
            List<BookCopy> copies = library.search("Java");
            assertEquals(List.of("C-1", "C-2"), copies.stream().map(BookCopy::id).toList());
            assertEquals(List.of(), library.search("不存在"));
            assertThrows(UnsupportedOperationException.class, () -> library.listCopies().clear());
        });
        check("所有测试状态隔离，不依赖执行顺序和网络", () -> {
            assertTrue(new Library().listCopies().isEmpty(), "新图书馆包含测试残留");
        });
        check("并发抢占同一馆藏只有一个成功者", () -> {
            var library = new Library();
            library.register(new BookCopy("C-1", book("Java")));
            int contenders = 2;
            var ready = new CountDownLatch(contenders);
            var start = new CountDownLatch(1);
            var successes = Collections.synchronizedList(new ArrayList<String>());
            var failures = Collections.synchronizedList(new ArrayList<Throwable>());
            try (var executor = Executors.newThreadPerTaskExecutor(Thread.ofVirtual().name("borrow-", 0).factory())) {
                for (int i = 1; i <= contenders; i++) {
                    String memberId = "M-" + i;
                    executor.submit(() -> {
                        ready.countDown();
                        start.await();
                        try {
                            library.borrow("C-1", memberId);
                            successes.add(memberId);
                        } catch (IllegalStateException expected) {
                            failures.add(expected);
                        }
                        return null;
                    });
                }
                assertTrue(ready.await(5, TimeUnit.SECONDS), "竞争任务未及时就绪");
                start.countDown();
                executor.shutdown();
                assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "竞争任务超时");
            }
            assertEquals(1, successes.size());
            assertEquals(1, failures.size());
            assertEquals(successes.getFirst(), library.activeLoan("C-1").memberId());
            assertEquals(1, library.activeLoans().size());
        });
        System.out.println("LibraryTest: " + passed + " scenarios passed.");
    }
}
