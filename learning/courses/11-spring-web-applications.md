# 模块 11：Spring Boot 与 Web 应用

**前置知识**：模块 08～10；本模块示例需要 Maven 或 Gradle 获取 Spring 依赖。

**模块目标**：理解现代 Java Web 应用的分层、依赖注入、接口约定、数据访问与基本安全边界。

## 第 41 课：Spring Boot 应用与依赖注入

**目标**：建立可启动、可配置、可测试的分层 Web 应用。

- Spring Boot 通过约定和自动配置简化应用启动，但依赖、自动装配和配置仍需显式理解。
- 使用 Maven 或 Gradle 选择受支持且相互兼容的 Spring Boot 与 Java 版本，并固定依赖版本。
- 控制器处理 HTTP 边界，服务实现业务规则，仓库负责持久化；分层不是把每个方法机械转发三次。
- Bean 通常由容器管理；通过构造器注入必要依赖，避免字段注入、静态服务定位与循环依赖。

```java
@Service
public class LoanService {
    private final BookRepository books;

    public LoanService(BookRepository books) {
        this.books = books;
    }

    public Loan borrow(String copyId, String memberId) {
        BookCopy copy = books.find(copyId).orElseThrow(BookNotFoundException::new);
        return copy.lendTo(memberId);
    }
}
```

```bash
mvn spring-boot:run
curl -i http://localhost:8080/books
```

**练习**：创建 `/books/{copyId}` 查询接口，将 BookRepository 替换为内存 fake 做服务测试；指出每层负责什么。

**常见误区**：将业务规则写在 `@RestController`，为新请求不断 `new` 依赖，或默认所有 `static` 工具类都是无状态且线程安全的。

## 第 42 课：REST API、Binding 与统一错误响应

**目标**：设计资源清晰、输入受约束、失败语义稳定的 HTTP API。

- URI 表示资源，HTTP 方法表达操作语义；POST 创建通常返回 201，GET 返回 200，无内容删除可返回 204。
- 使用 DTO 映射边界输入，不直接把数据库实体或 Hibernate 关系图暴露给客户端。
- `@Valid` 与约束注解验证格式、必填和范围，服务层仍须检查业务状态、存在性与权限。
- `@RestControllerAdvice` 统一错误结构；区分 400、404、409、422、429 和 500，不把全部失败返回 200。

```java
public record BorrowRequest(@NotBlank String memberId) {}

@PostMapping("/copies/{copyId}/loans")
@ResponseStatus(HttpStatus.CREATED)
public LoanResponse borrow(@PathVariable String copyId,
        @Valid @RequestBody BorrowRequest request) {
    return LoanResponse.from(service.borrow(copyId, request.memberId()));
}
```

错误响应可包含稳定的 `code`、用户可理解的 `message` 和关联 ID，不返回堆栈、SQL、机器路径或凭据。

**练习**：为非法会员编号、未知馆藏、重复借阅分别定义状态和错误码；写集成测试验证 Content-Type 与响应字段。

**常见误区**：仅靠前端校验、接受任意 JSON 字段后当作合法对象，或为了不要 null 而统一返回空数据。

## 第 43 课：Spring Data、事务与集成测试

**目标**：在 Web 服务中可靠保存领域状态，验证数据库而非只验证假仓库。

- Spring Data 的 Repository 简化持久化，但查询语义、索引、空结果和异常仍需明确约定。
- `@Transactional` 让同一业务边界内的写入共享事务；自调用、非 public 方法和非代理调用存在限制。
- 检查再写入并不自动保证并发正确；结合唯一约束、乐观锁版本或悲观锁及重试策略。
- 单元测试快速验证服务，使用 Testcontainers 等进行真实数据库集成测试，避免内存库与生产方言差异被忽略。

```java
@Transactional
public Loan borrow(String copyId, String memberId) {
    BookCopy copy = repository.findByIdForUpdate(copyId)
            .orElseThrow(BookNotFoundException::new);
    Loan loan = copy.lendTo(memberId);
    return loans.save(loan);
}
```

**练习**：用并发请求证明重复借阅会被拒绝；测试异常后回滚、连接关闭、重启后数据仍存在。

**常见误区**：认为加 `@Transactional` 就可以随意混合多个服务的外部 HTTP 写操作，或让异常被捕获后仍正常提交。

## 第 44 课：Spring Security、密钥与 Web 防护

**目标**：为 API 建立认证、授权、攻击防护和安全配置的最小闭环。

- 认证确认身份，授权检查能做什么；登录成功或持有 token 不代表可以访问所有资源。
- 优先使用成熟的身份提供方与 Spring Security 过滤器链，不自建密码散列、会话或 JWT 验证器。
- 浏览器 Cookie 场景需评估 CSRF；Bearer API 与 Cookie 的威胁模型不同，不能复制一套关闭配置。
- 限制 CORS 来源、凭据与方法；密码使用 BCrypt、Argon2 等自适应散列，不入库或输出明文。

```java
@Bean
SecurityFilterChain api(HttpSecurity http) throws Exception {
    return http
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers(HttpMethod.GET, "/books/**").permitAll()
                    .requestMatchers("/loans/**").authenticated()
                    .anyRequest().denyAll())
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
            .build();
}
```

**练习**：写一个匿名图书查询用例、一个未登录借书 401 用例、一个无权限管理操作 403 用例，使用正式安全配置测试。

**常见误区**：为方便联调长期 `permitAll` 或全局关闭 CSRF，信任客户端传入的 memberId 替代已认证身份，或在 URL/JWT 中放敏感数据。

## 模块练习

把图书馆核心逻辑接入 Spring Boot：提供查询图书和借书 API，统一参数校验与错误响应，使用数据库仓库保存数据，并为一个成功流程和一个冲突流程编写集成测试。

## 自测清单

- [ ] 控制器不包含核心业务规则。
- [ ] Bean 的依赖通过构造器明确声明。
- [ ] API 错误不泄露堆栈和敏感信息。
- [ ] 鉴权、授权、输入校验和数据保护分别处理。
