# 模块 07：并发与异步编程

**前置知识**：模块 03～06。

**模块目标**：理解可见性、原子性和任务生命周期，用虚拟线程和执行器编写可取消、可限制并发的程序。

## 第 25 课：任务、执行器与虚拟线程

**目标**：通过任务而不是手工线程数量组织并发，并管理返回结果和生命周期。

- 并发处理任务重叠，并行强调同时执行，异步强调调用后不等待结果，这三个概念相关但不同。
- `ExecutorService` 管理任务提交和执行；`Callable<T>` 返回值并可抛异常，`Future<T>` 表示未来结果。
- Java 21 虚拟线程适合大量阻塞式 I/O 任务，不会把 CPU 密集型计算自动变快，也不是无限资源。
- 执行器、HTTP 客户端、数据库连接以及下游服务都可能成为真正的容量边界。

```java
try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
    Future<String> result = executor.submit(() -> loadProfile(42L));
    String profile = result.get();
}
```

配套示例：[`M07ConcurrencyDemo.java`](../examples/src/main/java/dev/javacourse/M07ConcurrencyDemo.java)。

**练习**：提交两个独立任务并组合结果，再增加超时；解释为何虚拟线程不应被用来无限请求同一外部服务。

**常见误区**：忘记关闭执行器，或忽略 `Future.get()` 抛出的 `ExecutionException` 根因。

## 第 26 课：共享状态、同步与死锁

**目标**：保护复合状态的一致性，并识别竞争与死锁。

- 线程安全不仅要求单项操作原子，还可能要求多个字段之间的不变量始终成立。
- `synchronized` 同时提供互斥和内存可见性；锁应按对象设计，而不是随机加在方法或局部变量上。
- `ReentrantLock` 提供可中断、可超时等能力，必须在 `finally` 中解锁；简单场景优先 `synchronized`。
- `AtomicInteger` 等适合简单原子变量，不能自动保护多个字段组成的业务事务。

```java
private int stock;

public synchronized void decrease() {
    if (stock <= 0) throw new IllegalStateException("库存不足");
    stock--;
}
```

**练习**：写一段两个锁以相反顺序获取的死锁示例，再用全局锁顺序修复并记录不变量。

**常见误区**：公开内部锁对象、在持锁时调用未知外部逻辑，或把 `volatile` 当作复合操作锁。

## 第 27 课：并发集合与 CompletableFuture

**目标**：选择并发数据结构，组合异步流程并传播失败。

- `ConcurrentHashMap` 支持并发访问和复合原子操作，如 `compute`、`merge`；遍历时反映弱一致性而非全局快照。
- 生产者消费者模型可考虑 `BlockingQueue`；有界队列是控制内存和背压的重要工具。
- `thenApply` 转换结果，`thenCompose` 串联异步步骤，`thenCombine` 合并独立结果。
- `exceptionally` 和 `handle` 处理异常时要保留失败语义；异步任务可能吞噬异常，必须有终点观测。

```java
CompletableFuture<String> page = fetchUser(id)
        .thenCombine(fetchPermissions(id), this::render)
        .exceptionally(error -> fallbackPage());
```

**练习**：实现库存的 `merge` 扣减方案并分析条件检查位置；为两段异步流程加入明确的超时与失败处理。

**常见误区**：在异步回调中使用普通 `HashMap` 累加，或为了“完成所有任务”而忽略逐项失败。

## 第 28 课：取消、超时、背压与并发测试

**目标**：让并发系统能在异常、负载与关闭时仍可预测。

- 中断是协作式取消信号；阻塞 API 可能抛出 `InterruptedException`，恢复中断状态或按层传播，不能无条件吞掉。
- 超时要区分连接、请求、读取和整体任务；重试应考虑幂等性、指数退避和重试预算。
- 背压通过有界队列、许可、并发上限和排队时间约束避免系统被无限任务淹没。
- 并发测试应重复执行、覆盖竞争时序并设定超时；成功一次不能证明线程安全。

```java
try {
    return future.get(2, TimeUnit.SECONDS);
} catch (TimeoutException error) {
    future.cancel(true);
    throw new UncheckedIOException(new IOException("下游调用超时", error));
}
```

**练习**：用 `CountDownLatch` 让多个任务同时开始，验证计数不丢失；再测试取消后内部循环会响应中断。

**常见误区**：只测吞吐，不测最长等待、积压与关闭；或直接 `Thread.stop()` 强制结束任务。

## 模块练习

模拟并发库存系统：多个任务同时扣减同一商品库存。分别用错误示例展示超卖，再用锁或原子状态修复；设置任务超时，并验证取消后不再继续处理。

## 自测清单

- [ ] 能区分并行、并发和异步。
- [ ] 能说清线程安全不只是“变量加上了锁”。
- [ ] 能识别并避免经典死锁条件。
- [ ] 能正确处理中断、超时和任务失败。
