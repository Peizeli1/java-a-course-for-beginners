# 综合项目：图书馆核心服务

这是一个无第三方运行时依赖的 Java 21 项目，目标是练习领域建模、封装、业务规则和自动验收，而不是替代真实图书馆系统。

## 用户故事

1. 管理员按 ISBN、书名和作者登记图书，每本馆藏有唯一编号。
2. 会员可以借阅在架图书，同一册不能在归还前再次借出。
3. 会员只能归还自己借出的馆藏，归还后馆藏恢复可借。
4. 查询结果按书名、作者、馆藏编号稳定排序。

## 验收场景

- 正常登记、借出、归还。
- 重复馆藏编号、借出同一册两次、非借用人归还均被拒绝。
- 空字段、未知馆藏编号有明确异常。
- 测试结束不依赖网络、数据库、当前时间或执行顺序。

## 运行

在 `learning/` 课程目录执行（也可以从 fork 仓库根目录执行，脚本路径不变）：

```bash
./scripts/verify.sh
```

也可以手动编译：

```bash
javac --release 21 -d capstone/target/classes $(find capstone/src/main/java -name '*.java')
javac --release 21 -cp capstone/target/classes -d capstone/target/test-classes $(find capstone/src/test/java -name '*.java')
java -cp capstone/target/classes:capstone/target/test-classes dev.javacourse.library.LibraryTest
```

## 扩展任务

- 加入还书期限与逾期规则，并注入 `Clock` 使时间可测试。
- 用 JDBC 替换内存存储，明确事务边界。
- 接入 Spring Boot REST API、统一错误响应和集成测试。
- 增加结构化日志、健康检查、容器构建及回滚说明。
