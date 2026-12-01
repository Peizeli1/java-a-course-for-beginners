# 模块 05：异常、文件与数据

**前置知识**：模块 01～04。

**模块目标**：让失败可诊断、资源可释放、文件操作有边界，并能安全地解析和转换常见数据。

## 第 17 课：异常模型与资源管理

**目标**：让异常表达真实失败，保留诊断上下文并可靠释放资源。

- 受检异常必须声明或捕获；运行时异常常表示编程错误或无法恢复的非法状态，选择取决于调用契约。
- `try-with-resources` 按相反声明顺序关闭资源，并保留关闭失败时的抑制异常。
- 低层异常可在保留 `cause` 的前提下转换为本层业务异常，避免丢失根因。
- 不要空捕获，不要为了隐藏错误而直接返回空集合；日志记录和重新抛出应在同一层有明确分工。

```java
static int parsePort(String value) {
    try {
        int port = Integer.parseInt(value);
        if (port < 1 || port > 65535) throw new IllegalArgumentException("端口越界");
        return port;
    } catch (NumberFormatException error) {
        throw new IllegalArgumentException("端口必须是整数", error);
    }
}
```

**练习**：设计 `InvalidIsbnException`，说明受检或非受检的选择理由，并验证异常链没有丢失。

**常见误区**：在最底层“记录后继续”，让上层误以为操作成功。

## 第 18 课：Path、Files 与文本 I/O

**目标**：使用 NIO.2 和明确的字符编码可靠读写文件。

- `Path` 表示路径，不保证文件存在；`Files` 提供创建、读取、复制和遍历等操作。
- 文本读写显式指定 `StandardCharsets.UTF_8`；大文件使用流式或缓冲处理，不一次读入全部内容。
- `resolve` 拼接路径，`normalize` 消除普通路径段；限制上传目录时还要防范绝对路径、`..` 和符号链接。
- 文件系统中同名、权限和原子性由平台决定，跨目录移动不能默认原子。

```java
Path output = Path.of("out", "scores.txt");
Files.createDirectories(output.getParent());
try (BufferedWriter writer = Files.newBufferedWriter(output, UTF_8)) {
    writer.write("score=95");
    writer.newLine();
}
```

配套示例：[`M05FilesDemo.java`](../examples/src/main/java/dev/javacourse/M05FilesDemo.java)。

**练习**：逐行统计日志中的错误级别，并确保打开失败、格式错误和写入失败有不同错误信息。

**常见误区**：拼接用户提供的文件名而不校验目标边界，或依赖平台默认编码。

## 第 19 课：流式处理、属性与结构化数据

**目标**：按数据规模选择流式 API，并正确理解对象复制与序列化边界。

- 字节流处理任意二进制，字符流处理文本；显式编码的 `Reader` / `Writer` 更适合可控文本转换。
- `Properties` 适合简单键值配置，不适合复杂嵌套结构；配置与 secret 的管理在第 47 课继续讨论。
- JDK 没有内置通用 JSON 对象模型；实际项目可使用 Jackson 等成熟库，避免手写 JSON 解析器。
- Java 原生序列化有兼容性和安全风险，不应读取不可信数据；跨系统数据优先使用定义明确的 JSON、数据库或协议格式。

```java
Properties properties = new Properties();
try (Reader reader = Files.newBufferedReader(config, UTF_8)) {
    properties.load(reader);
}
String appName = properties.getProperty("app.name", "java-course");
```

**练习**：比较逐字节复制与缓冲复制的设计，不只用耗时判断；为大文件设计固定内存的校验和计算方案。

**常见误区**：用 `ObjectInputStream` 读取网络上传内容，或把 Java 对象字节流当作稳定的数据交换协议。

## 第 20 课：输入校验与健壮性设计

**目标**：在边界拒绝非法输入，在核心保持清晰不变量。

- 区分格式错误、状态冲突、权限不足和基础设施故障，它们对调用者的语义不同。
- 对外输入要检查长度、字符集、数值范围和业务合法组合；`null` 和空白都需明确约定。
- 用“快速失败”公开编程契约，但对可恢复外部失败使用重试、降级或错误响应。
- 错误消息同时照顾排错与安全：包含必要上下文，不返回凭据、隐私和内部堆栈。

```java
static String requireIsbn(String value) {
    Objects.requireNonNull(value, "isbn");
    String normalized = value.strip();
    if (!normalized.matches("[0-9Xx-]{10,17}")) {
        throw new IllegalArgumentException("ISBN 格式不合法");
    }
    return normalized;
}
```

**练习**：为 CSV 导入器设计一份错误模型，让一行失败不会被误报为整批成功，也不会遮蔽其他行错误。

**常见误区**：只做前端校验或服务端只做类型转换，业务状态却没有再次验证。

## 模块练习

编写 CSV 成绩导入器：逐行读取 UTF-8 文件，跳过空行，拒绝字段不足或分数非法的行；最后输出成功记录数及每条错误的行号和原因，不泄露文件系统敏感信息。

## 自测清单

- [ ] 不用异常代替正常分支流程。
- [ ] 所有可关闭资源都使用合适的作用域管理。
- [ ] 文件读写显式使用 UTF-8，并处理路径边界。
- [ ] 不反序列化不可信的原生 Java 对象数据。
