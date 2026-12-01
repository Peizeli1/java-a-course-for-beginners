# 模块 10：高级语言特性与 JVM

**前置知识**：模块 03～09。

**模块目标**：理解反射、模块系统、类加载和内存管理，基于测量而非猜测诊断 Java 应用性能。

## 第 37 课：注解、反射与服务发现

**目标**：理解元数据与运行时类型检查，能使用反射但不过度隐藏依赖。

- 注解提供元数据，通过保留策略和适用目标限制用途；注解本身不会自动执行逻辑。
- `Class`、`Method`、`Field` 等反射 API 支持运行时检查与调用，现代模块封装和强封装可能限制访问。
- 不要为了动态性开放 `setAccessible(true)`；优先构造器注入、接口或 ServiceLoader。
- 编译期注解处理适合重复代码生成，但生成代码仍需可读、可测试和可重复构建。

```java
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@interface CourseComponent {}

Class<?> type = Class.forName("dev.javacourse.M09QualityDemo");
Object instance = type.getDeclaredConstructor().newInstance();
```

配套示例：[`M10JvmDemo.java`](../examples/src/main/java/dev/javacourse/M10JvmDemo.java)。

**练习**：定义 `@Range` 并反射读取约束；再分析为何构造器校验往往比事后反射扫描更可靠。

**常见误区**：反射扫描整个类路径、吞掉被调用方法的 `InvocationTargetException`，或任意破坏模块封装。

## 第 38 课：类加载与 Java 模块系统

**目标**：理解类如何定位和初始化，并学会声明模块边界。

- 类加载经历加载、链接、初始化；类名相同的类若由不同类加载器加载，也可能是不同的运行时类型。
- 父委托模型有助于避免核心类重复加载，但插件和容器可能需要自定义类加载策略。
- JPMS 的 `module-info.java` 使用 `requires`、`exports`、`opens` 等声明依赖和可见边界。
- 模块不等同于 Maven 依赖；前者管理 Java 模块访问与解析，后者管理构件下载和构建。

```java
module dev.javacourse.library {
    exports dev.javacourse.library;
}
```

**练习**：把综合项目声明为模块并只导出 API 包；尝试访问内部包，观察编译与运行错误。

**常见误区**：把所有包都导出或 `opens` 给所有模块，模块图存在但封装已经失去意义。

## 第 39 课：JVM 内存、垃圾回收与引用

**目标**：建立正确的内存模型，能分析泄漏而不是盲目调节堆大小。

- 局部基本类型和引用通常位于栈帧，对象通常位于堆；JIT、逃逸分析等可能优化具体分配。
- 元空间保存类元数据；直接内存不由普通 Java 堆字段完整表达，排查时要一并观测。
- GC 自动回收不可达对象，但不能阻止长生命周期容器、监听器或缓存持续引用业务对象形成泄漏。
- `WeakReference` 等引用类型不是通用缓存方案；缓存还需容量、过期、并发和业务一致性策略。

```java
Map<String, byte[]> cache = new ConcurrentHashMap<>();
// 如果键和值无限增长，GC 不会替你决定业务上哪些数据可以淘汰。
```

**练习**：构造一个有界与无界缓存对比，观察堆使用并解释稳定后的保留对象，而不是仅看总分配量。

**常见误区**：手动频繁调用 `System.gc()`，或看到内存上升就直接认定泄漏。

## 第 40 课：性能测量、JFR 与 JMH

**目标**：在实际场景下测量延迟、吞吐、分配与资源瓶颈。

- 先明确负载、数据规模、成功标准，再测量 P50/P95/P99 延迟、吞吐和错误率，不能只报告平均值。
- JFR、JMC、异步分析器和 JVM 日志可定位 CPU、锁、I/O、分配和 GC；不同工具的开销需评估。
- JMH 通过预热、分组和统计降低 JIT、死代码消除等微基准陷阱；基准也要维护有效性。
- 优化应有前后对照和工作负载边界；本地一次运行的时间差不足以证明收益。

```java
@Benchmark
public BigDecimal calculateTotal() {
    return orders.stream().map(Order::amount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
}
```

**练习**：记录优化前的基线并固定输入，比较循环与 Stream；分析差异来自实现还是测量噪声。

**常见误区**：用 `System.currentTimeMillis()` 的单次差值做微基准，或没有生产画像就调整 GC 参数。

## 模块练习

为一个可维护的命令行应用添加 JPMS 模块描述，使用 JFR 记录一次负载，分析热点分配与 GC；随后用 JMH 或受控基准验证一次优化是否真的有效。

## 自测清单

- [ ] 能解释反射的能力、成本与封装破坏风险。
- [ ] 知道堆、栈、元空间分别保存什么。
- [ ] 能区分类加载、链接和初始化。
- [ ] 优化前后都有可比较的测量数据。
