# 模块 08：网络、HTTP 与数据库

**前置知识**：模块 04～07。

**模块目标**：使用标准 HTTP 客户端和 JDBC 编写有超时、有参数绑定、有事务边界的数据访问程序。

## 第 29 课：URI、HTTP 与 java.net.http

**目标**：构建标准 HTTP 请求，理解方法、状态码、请求体、响应体和超时。

- `HttpClient` 可复用连接配置，`HttpRequest` 描述 URI、方法、头和超时，`BodyHandlers` 决定响应体处理方式。
- HTTP 方法语义不同：GET 应安全且可预期幂等；POST 是否幂等由接口约定，重试前必须核查。
- 2xx 之外要制定明确策略，400、401、403、404、409、429 和 5xx 的处理可能完全不同。
- 生产代码应配置连接超时、请求超时、并发上限，并限制响应体大小，不能无限等待和读入。

```java
HttpRequest request = HttpRequest.newBuilder(URI.create("https://example.test/books"))
        .timeout(Duration.ofSeconds(3))
        .header("Accept", "application/json")
        .GET()
        .build();
```

配套示例：[`M08HttpDemo.java`](../examples/src/main/java/dev/javacourse/M08HttpDemo.java)，默认只构建请求，不访问网络。

**练习**：用本地可控服务测试 200、超时、429 和非法 JSON；验证失败不会误写成“空列表”。

**常见误区**：示例地址换成真实外部服务后未获授权就压测，或在日志中输出 Authorization 头。

## 第 30 课：Socket、TLS 与网络编程边界

**目标**：理解标准 HTTP 抽象下面的连接、字节流和安全通道。

- TCP 提供可靠有序字节流，不保留应用消息边界；应用通常需要长度前缀、分隔符或协议帧。
- Socket 需要读、写、连接等超时，以及对端关闭和半关闭的处理；线程或虚拟线程模型要匹配连接规模。
- UDP 不保证顺序、到达和唯一性，适合对实时性有特殊要求且能自行处理可靠性的场景。
- HTTPS 依赖 TLS 验证服务身份和加密传输；不要在生产代码关闭证书或主机名验证。

```java
try (Socket socket = new Socket()) {
    socket.connect(new InetSocketAddress(host, 443), 2_000);
    socket.setSoTimeout(2_000);
    // TLS 握手与协议帧应使用成熟客户端或 SSLSocket 配置，不能直接按 HTTP 明文处理。
}
```

**练习**：写一个仅限回环地址的行协议实验，发送不带换行和带换行的请求，观察何时按行读取返回。

**常见误区**：假设一次 `read` 就是一条完整消息，或认为虚拟线程能修复协议缺少超时的问题。

## 第 31 课：JDBC、PreparedStatement 与结果映射

**目标**：用参数化 SQL 查询数据库并正确关闭 JDBC 资源。

- `java.sql` / `javax.sql` 定义 JDBC API，具体驱动由数据库提供；`DataSource` 比每次手工 `DriverManager` 连接更适合应用接入。
- `PreparedStatement` 的参数绑定避免把用户输入拼成 SQL，同时处理类型和转义。
- `ResultSet`、语句、连接都有资源生命周期；使用 try-with-resources，映射后优先在边界完成数据转换。
- 查询必须考虑结果规模、索引、分页稳定性和 `NULL` 三值逻辑，不能只看 SQL 在样例数据上能运行。

```java
String sql = "SELECT id, title FROM book WHERE isbn = ?";
try (Connection connection = dataSource.getConnection();
     PreparedStatement statement = connection.prepareStatement(sql)) {
    statement.setString(1, isbn);
    try (ResultSet rows = statement.executeQuery()) {
        if (rows.next()) return Optional.of(mapBook(rows));
        return Optional.empty();
    }
}
```

**练习**：写出一个恶意输入，对比拼接 SQL 和预处理语句；实现“不存在返回 Optional、存在多条则失败”的单条查询。

**常见误区**：把占位符用于表名或排序列名；这些结构性 SQL 元素只能通过受控白名单选择。

## 第 32 课：事务、DAO 与数据库变更管理

**目标**：把多步写操作放入明确事务，并让数据库结构可追踪演进。

- 关闭自动提交后，所有相关写操作成功才 `commit`，失败时 `rollback`；必须清楚每个连接的边界。
- ACID 的隔离级别决定并发异常形态；数据库唯一约束与业务锁通常不能由 if 检查替代。
- DAO / Repository 封装持久化，不应把所有业务规则都泄漏成 SQL 细节；返回领域模型时处理 ORM 与领域差异。
- Flyway 或 Liquibase 等迁移工具记录结构变化；已部署迁移不能悄悄修改，应新建可验证的后续迁移。

```java
connection.setAutoCommit(false);
try {
    reserveCopy(connection, copyId);
    insertLoan(connection, loan);
    connection.commit();
} catch (SQLException | RuntimeException error) {
    connection.rollback();
    throw error;
} finally {
    connection.setAutoCommit(true);
}
```

**练习**：模拟第二步插入唯一键冲突，确认第一步也回滚；解释借书幂等键和数据库唯一键如何共同工作。

**常见误区**：捕获异常后仅记录就提交，或把同一请求拆成多个独立连接后还期待同一事务。

## 模块练习

设计一个书籍服务的数据访问层：用 `PreparedStatement` 完成查询和新增，借书与库存扣减放在同一事务中。为外部 HTTP 调用配置连接和请求超时，并保护凭据。

## 自测清单

- [ ] 从不拼接用户输入生成 SQL。
- [ ] 能解释自动提交关闭后的事务边界。
- [ ] 能说明超时、重试、幂等之间的关系。
- [ ] 密码和令牌不进入源码、日志或提交历史。
