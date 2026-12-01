# Java 全栈系统课程

一套以 **Java 21 LTS** 为基线、面向零基础到工程实践的中文课程。全课程共 **12 个模块、48 课**，配套可运行示例、练习与一个综合项目。

## 学习方式

1. 按模块顺序阅读，先运行示例，再完成练习。
2. 每课坚持“理解概念 → 修改代码 → 验证结果”。
3. 不使用 AI 直接完成练习；把它用于提问、评审和排错。
4. 综合项目必须先通过验收测试，再添加可选功能。

## 环境要求

- JDK 21（推荐 Temurin、Microsoft OpenJDK 或 Oracle JDK）
- 任意文本编辑器或 IntelliJ IDEA / VS Code
- Git；Maven、Docker 仅在对应进阶课程中使用

<!-- CURRICULUM -->
## 课程目录

| 模块 | 课次 | 主题 | 学习成果 |
| --- | --- | --- | --- |
| [01：入门与基本语法](courses/01-getting-started.md) | 01～04 | JDK、类、变量、类型、运算符 | 编译并运行第一个 Java 程序 |
| [02：流程控制、数组与方法](courses/02-control-flow-methods.md) | 05～08 | 分支、循环、数组、参数、作用域 | 把小问题拆为可复用方法 |
| [03：面向对象编程](courses/03-object-oriented.md) | 09～12 | 封装、继承、接口、record、sealed | 建立合法的领域对象 |
| [04：常用类型、集合与泛型](courses/04-core-types-collections.md) | 13～16 | 字符串、数值、时间、集合、泛型 | 正确建模数据和集合 |
| [05：异常、文件与数据](courses/05-exceptions-files-data.md) | 17～20 | 异常、资源、NIO.2、输入校验 | 编写边界清晰的健壮程序 |
| [06：Lambda 与 Stream](courses/06-functional-streams.md) | 21～24 | 函数式接口、Optional、Stream、Collectors | 用声明式管道处理数据 |
| [07：并发与异步编程](courses/07-concurrency.md) | 25～28 | 虚拟线程、锁、异步、取消、超时 | 构建可控的任务执行流程 |
| [08：网络、HTTP 与数据库](courses/08-network-database.md) | 29～32 | HTTP、Socket、JDBC、事务 | 安全连接外部服务与数据库 |
| [09：构建、测试与工程质量](courses/09-engineering-quality.md) | 33～36 | Maven、JUnit 5、日志、静态分析 | 建立可重复的工程验证闭环 |
| [10：高级语言特性与 JVM](courses/10-advanced-java-jvm.md) | 37～40 | 反射、模块、内存、JFR、JMH | 分析 JVM 行为与性能证据 |
| [11：Spring Boot 与 Web 应用](courses/11-spring-web-applications.md) | 41～44 | REST、DI、校验、数据访问、安全 | 交付可测试的分层 Web API |
| [12：综合项目与生产发布](courses/12-capstone-production.md) | 45～48 | 需求、架构、配置、容器、发布、运维 | 完成并交付一个完整 Java 项目 |

### 从零开始的学习顺序

- **语法入门（第 01～12 课）**：先亲手输入代码，不复制粘贴；为每课练习保存自己的修改版本。
- **核心进阶（第 13～32 课）**：重点理解对象集合、边界、失败与并发；不只追求写出能运行的代码。
- **工程实践（第 33～44 课）**：安装 Maven，并选择一个稳定受支持的 Spring Boot 版本完成 Web 练习。第三方示例须先锁定依赖再运行。
- **项目交付（第 45～48 课）**：完成 [图书馆核心服务项目](capstone/README.md)，再扩展 JDBC、Web 或部署功能。

每个模块先完成课内练习，再做模块练习和自测清单；不要以阅读进度代替编程实践。

## 仓库结构

- `courses/`：12 个模块、48 课的中文讲解和练习。
- `examples/`：按模块编号命名的 JDK 21 示例，默认离线、确定性运行。
- `capstone/`：无第三方运行时依赖的图书馆核心项目和自动验收测试。
- `scripts/verify.sh`：课程结构检查、示例编译运行及项目验收。

## 开始第一课

1. 安装 JDK 21，确认 `java -version` 与 `javac -version` 均为 21.x。
2. 阅读 [第 01 课](courses/01-getting-started.md#第-01-课java-平台与开发环境)，在终端编译、运行自己的 `Hello.java`。
3. 完成变量、类型转换和控制台输入练习，再进入流程控制。
4. 在**本目录或 fork 仓库根目录**执行 `./scripts/verify.sh` 或 `./learning/scripts/verify.sh`，检查课程和已有源码。脚本始终按自身所在目录定位源码，不受终端当前目录影响。
5. 在 [学习档案](../learning-notes/progress.md) 中记录实际练习和验证结果；代码归档在 `learning-notes/` 下。

本机尚未安装 JDK 21 时，验证脚本会明确提示；这是环境前置条件，不是课程源码的运行结果。`java` 仅运行程序，`javac` 负责编译源码，两者都应为 21.x。

## 许可与用途

本课程可自由用于个人学习与内部培训。示例故意保持短小而聚焦，不应直接视为生产级模板。
