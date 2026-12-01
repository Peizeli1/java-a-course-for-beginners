# 模块 04：常用类型、集合与泛型

**前置知识**：模块 01～03。

**模块目标**：正确工作于文本、时间、数值和对象集合，能够根据语义选择集合类型并编写类型安全的泛型代码。

## 第 13 课：字符串、文本块与正则基础

**目标**：安全处理不可变文本，理解常见文本操作的代价与边界。

- `String` 不可变；内容比较使用 `equals` 或 `equalsIgnoreCase`，而不是 `==`。
- `substring`、`split`、`replace` 都产生结果，原字符串保持不变；处理用户输入前明确是否需要 `trim` 或 `strip`。
- 频繁拼接大量内容可使用 `StringBuilder`；它不是线程安全的，不应随意共享。
- 文本块 `"""` 适合 SQL、JSON 和多行提示；字符串形式的正则反斜杠需要再次转义，如 `"\\d+"`。

```java
String name = "  Java  ";
String normalized = name.strip();
boolean digits = "12345".matches("\\d+");
String json = """
        {"course":"Java","level":"beginner"}
        """;
```

**练习**：把空格分隔的英文名规范化，并测试空串、全空白和连续空格；不要用简单 split 直接处理任意 CSV。

**常见误区**：用正则解析任意嵌套 JSON/HTML，或假设一个 `char` 总等于用户看到的一个字符。

## 第 14 课：数值、日期与时间

**目标**：避免二进制浮点和旧日期 API 带来的误差与歧义。

- `BigDecimal` 适合精确小数计算，常用字符串构造器；`new BigDecimal(0.1)` 会把已有浮点误差带入。
- 金额常使用最小货币单位整数或带精度的 `BigDecimal`，除法必须明确精度和舍入模式。
- `LocalDate`、`LocalTime`、`LocalDateTime`、`ZonedDateTime`、`Instant` 表达不同时间语义，不能随意互换。
- 用 `Period` 表达日期周期，用 `Duration` 表达基于时间的时长；格式化优先使用 `DateTimeFormatter`。

```java
BigDecimal price = new BigDecimal("19.90");
BigDecimal total = price.multiply(BigDecimal.valueOf(3));
LocalDate examDate = LocalDate.of(2027, 1, 15);
Instant now = Instant.now();
```

**练习**：计算三笔订单的分摊金额，确保各份之和等于总额；为同一瞬间生成两个时区的显示文本。

**常见误区**：没有时区和 locale 就保存“全球统一时间”，或依赖默认时区编写跨地区测试。

## 第 15 课：对象相等性、哈希与排序

**目标**：让值对象在集合和排序中的一致行为符合约定。

- `equals` 应满足自反、对称、传递、一致和非空比较约定；相等对象必须有相同 `hashCode`。
- 记录类按组件自动生成相等性实现，普通类可使用 IDE 生成后要审查业务语义。
- 对象放进 `HashSet` 或作为 `HashMap` 键后，不要修改参与哈希的字段。
- `Comparable` 表示自然顺序，`Comparator` 表示比较场景；排序规则应与相等领域模型有意地区分或保持一致。

```java
Comparator<Book> byTitle = Comparator
        .comparing(Book::title)
        .thenComparing(Book::isbn);
```

**练习**：实现带姓名、邮箱的不可变 `Customer` 值对象，验证放入 `HashSet` 后修改可变组件造成的问题。

**常见误区**：只重写 `equals` 不重写 `hashCode`，或在比较器中直接做可能溢出的整数减法。

## 第 16 课：集合框架与泛型

**目标**：按数据语义选择集合，并用泛型在编译期表达约束。

- `List` 有序可重复，`Set` 强调唯一，`Map` 保存键值映射，`Deque` 同时支持两端操作。
- `ArrayList` 适合常见顺序访问，`HashMap` 提供平均常数时间散列操作；性能结论始终要结合数据特征和测量。
- 遍历中不要直接通过原集合增删元素；可使用迭代器的合法操作或先筛选再批量处理。
- 泛型不变性意味着 `List<Integer>` 不是 `List<Number>`；PECS 原则是生产者用 `extends`、消费者用 `super`。

```java
static <T> List<T> firstTwo(List<? extends T> input) {
    return List.copyOf(input.subList(0, Math.min(2, input.size())));
}
```

这里可以从 `? extends T` 安全读取元素，不需要强制转换；`List.copyOf` 返回独立且不可修改的结果列表。

配套示例：[`M04CollectionsDemo.java`](../examples/src/main/java/dev/javacourse/M04CollectionsDemo.java)。

**练习**：实现泛型 `Repository<T, ID>` 接口及内存版本；为 `Map` 的缺席键选择明确返回值，不把 `null` 当作通用信号。

**常见误区**：使用原始类型绕过泛型检查，或默认把所有方法都返回 `ArrayList` 而非合适的接口类型。

## 模块练习

实现订单统计：每笔订单包含编号、客户、本地日期和 `BigDecimal` 金额。按客户汇总金额，按日期升序输出，并验证相同订单编号不会被重复统计。

## 自测清单

- [ ] 不再使用浮点数表示精确金额。
- [ ] 能正确处理对象相等性和哈希约定。
- [ ] 能解释 `List`、`Set`、`Map`、`Queue` 的语义差异。
- [ ] 能读懂 `? extends T` 与 `? super T`。
