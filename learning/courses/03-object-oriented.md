# 模块 03：面向对象编程

**前置知识**：模块 01～02。

**模块目标**：使用类表达领域概念，通过封装、继承和多态组织代码，并优先选择简单、可维护的对象设计。

## 第 09 课：类、对象与构造器

**目标**：用对象保存相关状态和行为，并在创建时建立合法状态。

- 类描述字段与行为，对象是运行时的实例；不同对象可拥有不同状态。
- 构造器与类同名且没有返回类型；一个类可定义多个构造器，`this(...)` 可复用同类构造逻辑。
- `this` 指向当前对象，常用于区分同名字段和参数。
- 引用变量保存对象引用。两个变量可能指向同一对象，修改共享对象会影响双方。

```java
public final class Book {
    private final String isbn;
    private final String title;

    public Book(String isbn, String title) {
        if (isbn.isBlank() || title.isBlank()) {
            throw new IllegalArgumentException("书目信息不能为空");
        }
        this.isbn = isbn;
        this.title = title;
    }
}
```

**练习**：为 `Member` 添加不可为空的编号和姓名；拒绝创建非法对象，而不是允许后续修补。

**常见误区**：提供大量无意义 setter，使对象可以绕过业务规则进入非法状态。

## 第 10 课：封装、访问控制、static 与 final

**目标**：以最小可见性保护类的不变量。

- 访问级别从宽到严为 `public`、`protected`、包私有、`private`；默认优先包私有或 `private`。
- `private` 字段配合有意义的方法，使所有状态变化集中经过类自身的规则。
- `static` 成员属于类而非单个对象；共享可变静态状态会增加耦合和并发风险。
- `final` 引用不能重新指向其他对象，但其指向的对象仍可能可变；不可变对象需要完整设计。

```java
private int stock;

public void decrease() {
    if (stock == 0) {
        throw new IllegalStateException("库存不足");
    }
    stock--;
}
```

**练习**：把银行账户余额设为私有，提供存款和查询方法；禁止负数金额并保留清晰异常消息。

**常见误区**：用 `public static final List` 声明“常量”，却忽略列表内容仍可修改。

## 第 11 课：继承、抽象类与多态

**目标**：基于真实的“是一种”关系复用契约，并通过父类型调用子类行为。

- 子类构造器可通过 `super(...)` 调用父类构造器；Java 类只支持单继承。
- 重写保持兼容的方法声明，可用 `@Override` 让编译器帮助检查；字段不存在多态重写。
- 父类引用可以指向子类对象，普通实例方法根据实际对象分派。
- 抽象类适合共享状态和部分实现。若父类不是稳定的抽象，应优先使用组合。

```java
abstract class Payment {
    abstract Money pay(Money amount);
}

final class CardPayment extends Payment {
    @Override
    Money pay(Money amount) {
        return amount;
    }
}
```

**练习**：实现两种折扣策略，先使用接口和组合实现，再讨论是否有必要引入抽象父类。

**常见误区**：为了复用几行代码构造深层继承树，或在父类构造器中调用可被子类重写的方法。

## 第 12 课：接口、记录类与密封类型

**目标**：按数据与行为语义选择现代 Java 类型。

- 接口定义能力契约，可含抽象方法、`default` 与 `static` 方法；一个类能实现多个接口。
- `record` 适合透明、不可变的数据载体，自动生成访问器、`equals`、`hashCode` 和 `toString`；紧凑构造器可做校验。
- `sealed` 限制允许的直接子类型，配合表达式 `switch` 能表达封闭的领域状态。
- 记录类中的可变集合字段仍需防御性复制，不能仅凭 `record` 就认定深度不可变。

```java
record Money(long cents) {
    Money {
        if (cents < 0) throw new IllegalArgumentException("金额不能为负");
    }
}

sealed interface Result permits Success, Failure {}
record Success(String value) implements Result {}
record Failure(String message) implements Result {}
```

配套示例：[`M03ObjectsDemo.java`](../examples/src/main/java/dev/javacourse/M03ObjectsDemo.java)。

**练习**：把订单状态建模为 `Created`、`Paid`、`Cancelled` 三种密封类型，并让不允许的转换在编译期更明显。

**常见误区**：把所有类都改成记录类；需要可变生命周期行为的实体通常仍适合普通类。

## 模块练习

设计图书馆中的 `Book`、`Member`、`Loan`：每本书有馆藏编号和可借状态，会员借书时生成借阅记录。禁止外部直接修改内部状态，非法操作应给出明确反馈。

## 自测清单

- [ ] 能解释对象身份、对象状态和基本类型的区别。
- [ ] 能使用构造器建立合法对象。
- [ ] 能正确选择组合、继承、抽象类和接口。
- [ ] 知道 `record`、`sealed` 适合表达什么。
