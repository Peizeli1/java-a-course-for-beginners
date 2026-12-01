# 模块 01：Java 入门与基本语法

**前置知识**：会使用终端和文本编辑器。

**模块目标**：理解 Java 程序如何从源码运行，能够编写、编译并运行使用基本类型和运算符的程序。

## 第 01 课：Java 平台与开发环境

**目标**：区分 Java 语言、JDK、JRE 和 JVM，并验证工具链。

- **JDK** 提供编译器 `javac`、运行工具和标准库；**JVM** 执行字节码；**JRE** 是运行 Java 程序所需的运行环境概念。
- 源码 `.java` 经编译生成 `.class` 字节码，JVM 负责加载、校验和执行；同一份字节码可运行在兼容的不同平台 JVM 上。
- Java 21 是本课程统一基线。构建工具或框架的版本要求可能不同，应以实际项目文档为准。

```bash
java -version
javac -version
```

两个命令都应报告 21.x。只安装浏览器插件或旧版 JRE 不能完成本课程。

**练习**：记录操作系统、JDK 发行版和版本；解释为何 `java` 可用而 `javac` 不可用仍不足以开发。

**常见误区**：把“一次编写，到处运行”理解为所有原生依赖、编码和系统路径也自动可移植。

## 第 02 课：第一个 Java 程序

**目标**：理解类、入口方法、包名、编译输出与类路径。

```java
package dev.javacourse;

public class Hello {
    public static void main(String[] args) {
        System.out.println("Hello, Java!");
    }
}
```

- `main` 是 JVM 启动应用的入口约定；`public` 类名应与文件名一致。
- `package` 是类的命名空间，目录结构通常与包名对应；命名使用小写反向域名是一种通用约定。
- 在源码根目录执行 `javac -d out dev/javacourse/Hello.java`，再执行 `java -cp out dev.javacourse.Hello`。
- 编译期检查语法和类型；运行期才处理输入、文件、网络及多数业务失败。

配套示例：[`M01BasicsDemo.java`](../examples/src/main/java/dev/javacourse/M01BasicsDemo.java)。

**练习**：建立包 `dev.javacourse.hello`，让入口方法输出自己的学习目标，再用不同的输出目录重复编译运行。

**常见误区**：直接运行源码目录中的类名却忽略包名和 `-cp`，导致 `ClassNotFoundException`。

## 第 03 课：变量、基本类型与类型转换

**目标**：依据数据语义选择类型，理解声明、初始化、赋值和转换。

- 八种基本类型是 `byte`、`short`、`int`、`long`、`float`、`double`、`char`、`boolean`；它们不是对象，也没有 `null` 值。
- 整数默认推断为 `int`，长整数字面量用 `L`；浮点默认是 `double`，`float` 字面量用 `f`。
- `var` 只省略局部变量的显式类型，编译器仍会静态推断类型；不能用 `var total;` 跳过初始化。
- 小范围整数可以自动拓宽；反向收窄需要强制转换，并可能丢失信息。整数溢出不会自动抛出异常。

```java
int visitCount = 3;
long population = 8_100_000_000L;
double ratio = (double) visitCount / 10;
char grade = 'A';
boolean active = true;
```

**练习**：预测 `int maximum = Integer.MAX_VALUE + 1;` 的结果，使用 `Math.addExact` 比较行为；测试整数除法和浮点除法。

**常见误区**：为了少写类型而滥用 `var`，或把 `double` 当作精确的货币类型。

## 第 04 课：运算符、表达式与控制台交互

**目标**：组合表达式并编写可读的输入输出程序。

- 算术运算符包括 `+ - * / %`，比较产生 `boolean`；`&&`、`||` 会短路，右侧表达式不一定执行。
- 赋值运算符 `=` 与相等比较 `==` 不同；引用类型的内容比较将在对象课程中介绍。
- 条件运算符 `条件 ? 值一 : 值二` 适合简短的二选一表达式，不适合嵌套复杂业务逻辑。
- `Scanner` 可读取控制台基本类型；混合调用 `nextInt()` 与 `nextLine()` 时要注意换行符仍可能留在输入中。

```java
int score = 86;
boolean passed = score >= 60;
String label = passed ? "及格" : "待改进";
System.out.printf("结果：%s，分数：%d%n", label, score);
```

**练习**：实现两位数计算器的加、减、乘、除；对除数为零和整数溢出分别给出处理策略。

**常见误区**：依赖记忆书写超长优先级表达式。应拆出中间变量，必要时加括号，而不是让阅读者猜测。

## 模块练习

编写个人消费计算器：保存三笔消费的名称和金额，输出总金额、平均金额及最贵的一笔。要求变量命名清晰，金额计算指出浮点误差风险。

## 自测清单

- [ ] 能解释 JDK、JRE、JVM 的区别。
- [ ] 能从终端完成编译和运行。
- [ ] 能选择合适的变量类型并处理类型转换。
- [ ] 能阅读运算符优先级并使用括号消除歧义。
