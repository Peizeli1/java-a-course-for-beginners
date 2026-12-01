# 模块 09：构建、测试与工程质量

**前置知识**：模块 01～08。

**模块目标**：建立可重复构建、自动化测试、日志诊断和静态检查的基本工程闭环。

## 第 33 课：Maven、Gradle 与依赖管理

**目标**：建立标准项目结构并理解可重复构建。

- 标准目录为 `src/main/java`、`src/main/resources`、`src/test/java`、`src/test/resources`，资源与源码职责分离。
- Maven `groupId:artifactId:version` 唯一定位构件，scope 决定编译、测试或运行是否可见。
- 直接依赖与传递依赖可能冲突，应使用依赖树和锁定策略排查，不随意排除到“刚好能启动”。
- 本课程 `examples/pom.xml` 只声明 Java 21 编译配置；框架示例需要明确添加对应依赖，而不是依赖本机偶然安装。

```bash
mvn -f examples/pom.xml clean compile
mvn -f capstone/pom.xml clean package
```

**练习**：为一个 JUnit 项目添加 test scope 依赖，查看依赖树并解释为什么测试库不应进入生产运行类路径。

**常见误区**：提交 IDE 的绝对路径配置和本地 jar；构建应由声明文件和受控仓库恢复。

## 第 34 课：JUnit 5、测试替身与测试分层

**目标**：把业务规则转化为稳定、可读、独立的自动测试。

- 每个测试采用 Arrange-Act-Assert，验证一个行为；名称描述场景和预期，而不是简单照抄方法名。
- 正常、边界和错误路径都要覆盖；参数化测试适合同规则多数据组，但不要组合成不可读的大矩阵。
- 单元测试关注快速核心规则，集成测试验证数据库/HTTP 边界，端到端测试验证用户关键路径。
- 手工 stub、fake 和 Mockito 等 mock 各有适用边界；过度 mock 实现细节会让重构困难。

```java
@Test
void rejectsBorrowingUnavailableCopy() {
    var library = new Library();
    library.addBook(new BookCopy("C-1", new Book("978...", "Java", "Author")));
    library.borrow("C-1", "M-1");
    assertThrows(IllegalStateException.class, () -> library.borrow("C-1", "M-2"));
}
```

**练习**：为分数计算写等价类和边界测试；再添加一次外部时钟的 fake，使逾期规则无需真实等待。

**常见误区**：共用可变测试状态、依赖执行顺序，或用覆盖率百分比替代行为评审。

## 第 35 课：日志、诊断与调试

**目标**：构建可用于定位和审计的证据，同时控制噪音与隐私。

- 常用级别为 TRACE、DEBUG、INFO、WARN、ERROR；级别应依据事件意义，而不是随意选择颜色醒目程度。
- SLF4J 提供 API，Logback 等是后端；参数占位符避免不必要的字符串拼接。
- 错误日志应发生在能处理或定义失败边界的位置，避免每层重复打印同一堆栈。
- 关联 ID、操作名、结果和耗时有助于排错；密码、token、完整身份证号与个人内容应脱敏或不记录。

```java
logger.info("Loan completed: loanId={}, memberId={}, durationMs={}",
        loanId, memberId, durationMs);
logger.error("Loan failed: loanId={}", loanId, error);
```

**练习**：把“发生错误”改成能定位问题的结构化字段，同时确认日志没有 ISBN 之外的敏感借阅人信息。

**常见误区**：在循环中输出大量 DEBUG 生产日志，或同一个异常逐层 `printStackTrace`。

## 第 36 课：代码风格、静态分析与评审

**目标**：把部分质量约束交给工具，把设计讨论留给人工评审。

- Checkstyle、Spotless、google-java-format 可统一风格和格式，应先固定配置再自动应用。
- SpotBugs、Error Prone 等能发现空指针、资源泄漏和错误 API 使用，但误报需要有理由地审查。
- 提交应保持主题聚焦、构建可验证；CI 至少执行编译、测试和课程结构检查。
- 评审关注正确性、可维护性、契约与安全，不用工具能自动发现的空格问题淹没讨论。

配套示例：[`M09QualityDemo.java`](../examples/src/main/java/dev/javacourse/M09QualityDemo.java) 内置无依赖断言，可在没有测试框架的环境中运行。

**练习**：为仓库设计一份最小 CI：JDK 21、缓存 Maven 依赖、运行测试、保存测试报告；对失败构建禁止合并。

**常见误区**：为了“全绿”删除失败测试、全局关闭检查或在不了解原因时添加广泛 `@SuppressWarnings`。

## 模块练习

为成绩分析器建立 Maven 标准目录，添加单元测试覆盖正常、空输入、非法输入三组场景；让日志包含操作上下文但不记录隐私，并配置一个持续集成构建任务。

## 自测清单

- [ ] 能从干净环境复现依赖和构建。
- [ ] 测试断言行为，而不只是追求覆盖率。
- [ ] 日志能回答何时、何处、发生了什么。
- [ ] 格式化、编译和测试可以在本地与 CI 重复执行。
