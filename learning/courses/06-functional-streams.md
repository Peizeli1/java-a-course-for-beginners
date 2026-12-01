# 模块 06：Lambda、函数式接口与 Stream

**前置知识**：模块 03～05。

**模块目标**：把行为作为参数传递，用声明式管道转换集合，同时识别过度函数式带来的可读性和性能问题。

## 第 21 课：Lambda 与方法引用

**目标**：把行为作为参数传递，理解函数式接口的单一抽象方法。

- lambda 的类型来自目标函数式接口，例如 `Comparator<T>`、`Function<T, R>`、`Predicate<T>`、`Consumer<T>` 和 `Supplier<T>`。
- `(a, b) -> Integer.compare(a, b)` 可写成表达式主体；需要多条语句时使用代码块并显式返回。
- 方法引用 `String::length`、构造器引用 `ArrayList::new` 只有语义更清楚时才替代 lambda。
- lambda 捕获的局部变量必须是 final 或 effective final，避免闭包引用持续变化的局部状态。

```java
List<String> names = List.of("Java", "Go", "Rust");
names.stream()
        .filter(name -> name.length() > 2)
        .map(String::toUpperCase)
        .forEach(System.out::println);
```

**练习**：自定义 `StringRule` 函数式接口，传入长度检查和非空检查两个 lambda，并组合成“同时满足”。

**常见误区**：把多行业务代码塞入一个 lambda，导致方法名称、流程和测试都消失。

## 第 22 课：Optional 与函数组合

**目标**：显式表达“可能没有值”，避免把 Optional 变成另一套空指针陷阱。

- `Optional` 适合作为查询方法的返回类型；通常不作为实体字段、方法参数或集合元素类型。
- `map` 转换存在的值，`flatMap` 展平另一个返回 Optional 的计算，`filter` 保留满足条件的值。
- `orElse` 总会先求值参数，`orElseGet` 只在缺值时调用；昂贵或带副作用的默认值应使用后者。
- `orElseThrow` 能表达缺值即错误；不要在未检查时直接 `get()`。

```java
String displayName = findUser(id)
        .map(User::name)
        .filter(name -> !name.isBlank())
        .orElse("匿名用户");
```

**练习**：设计 `findBook(String isbn)` 返回 `Optional<Book>`，分别实现默认值和抛出领域异常两种调用方式。

**常见误区**：在外层判空后又 `get()`，或用 Optional 包装每一条集合数据。

## 第 23 课：Stream 管道与惰性求值

**目标**：明确数据来源、中间操作和终端操作，编写无副作用的转换。

- 流不是集合，不保存元素，通常只能消费一次；中间操作在终端操作触发前通常不执行。
- 常用操作包括 `filter`、`map`、`flatMap`、`distinct`、`sorted`、`limit` 和 `collect`。
- `map` 做一对一转换，`flatMap` 将每个元素产生的多个结果展平。
- 尽量保持无状态、不修改源集合和外部变量；排序和去重等操作可能需要缓存较多数据。

```java
List<String> titles = orders.stream()
        .filter(Order::paid)
        .flatMap(order -> order.items().stream())
        .map(Item::title)
        .distinct()
        .sorted()
        .toList();
```

配套示例：[`M06StreamsDemo.java`](../examples/src/main/java/dev/javacourse/M06StreamsDemo.java)。

**练习**：给只有中间操作的流添加终端操作，观察输出时机；实现嵌套订单项的 flatMap 转换。

**常见误区**：用 `forEach` 修改外部集合替代 `collect`，或在流中执行慢速远程请求却不评估并发策略。

## 第 24 课：Collectors、规约与并行流

**目标**：汇总、分组、分区并选择安全的并行策略。

- `toList`、`toSet`、`toMap` 用于基本收集；`toMap` 必须定义键冲突策略，键或值也不能随意为 null。
- `groupingBy`、`partitioningBy` 与 `counting`、`summingInt`、`mapping`、`averagingDouble` 可组合。
- `reduce` 需要符合结合律的累加器和正确单位元；金额求和通常先使用明确类型再规约。
- 并行流只针对合适的 CPU 密集、足够大数据且无副作用的任务；公共 ForkJoinPool 和同步操作可能带来风险。

```java
Map<String, Long> countByCategory = items.stream().collect(
        Collectors.groupingBy(Item::category, Collectors.counting()));
Map<Boolean, List<Item>> partitions = items.stream()
        .collect(Collectors.partitioningBy(Item::available));
```

**练习**：按客户和类别生成两层订单数量统计；给 `toMap` 制造重复键并设计确定性的合并函数。

**常见误区**：看到集合就加 `parallel()`，或把并行流异常和顺序的不确定性误认为随机 bug。

## 模块练习

对订单流完成三个版本：筛选有效订单、按客户汇总金额、找出每个分类金额最高的订单。先写清晰的循环，再改写为 Stream，并比较两种实现的可读性。

## 自测清单

- [ ] 能识别函数式接口并编写 lambda。
- [ ] 能区分中间操作和终端操作。
- [ ] 不把 `Optional.get()` 当作默认取值方式。
- [ ] 不在并行流中修改共享的非线程安全状态。
