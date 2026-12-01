package dev.javacourse;

import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/** 第 25～28 课：虚拟线程、原子复合操作、超时与结构化并发。 */
public final class M07ConcurrencyDemo {
    private M07ConcurrencyDemo() {
    }

    static String dependableFetch(String resource) {
        return switch (resource) {
            case "profile" -> "Ada";
            case "permissions" -> "reader";
            default -> throw new IllegalArgumentException("未知资源");
        };
    }

    public static void main(String[] args) throws Exception {
        var counts = new ConcurrentHashMap<String, Integer>();
        int tasks = 20;
        var ready = new CountDownLatch(tasks);
        var start = new CountDownLatch(1);
        try (var executor = java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < tasks; i++) {
                executor.submit(() -> {
                    ready.countDown();
                    start.await();
                    counts.merge("visits", 1, Integer::sum);
                    return null;
                });
            }
            if (!ready.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("任务未及时就绪");
            }
            start.countDown();
            executor.shutdown();
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
                throw new TimeoutException("任务未在期限内结束");
            }
        }
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            Callable<String> profileTask = () -> dependableFetch("profile");
            Future<String> profile = executor.submit(profileTask);
            Future<String> permissions = executor.submit(() -> dependableFetch("permissions"));
            try {
                System.out.println("profile=" + profile.get(5, TimeUnit.SECONDS)
                        + ", permission=" + permissions.get(5, TimeUnit.SECONDS));
            } catch (ExecutionException error) {
                throw new IllegalStateException("并发任务失败", error.getCause());
            } catch (TimeoutException error) {
                profile.cancel(true);
                permissions.cancel(true);
                throw error;
            }
        }
        System.out.println("visits=" + counts);
    }
}
