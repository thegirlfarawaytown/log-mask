# log-mask · Java 日志脱敏组件

> 零侵入、支持多日志框架、兼顾文本与 JSON 的日志脱敏（Log Desensitization）解决方案。

<!-- 发布到 Maven Central 后，可补上徽章： -->
<!-- [![Maven Central](https://img.shields.io/maven-central/v/io.github.thegirlfarawaytown/log-mask-core.svg)](https://central.sonatype.com/artifact/io.github.thegirlfarawaytown/log-mask-core) -->
[![License](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](./LICENSE)
[![Java](https://img.shields.io/badge/Java-8%2B-orange.svg)]()
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.x-brightgreen.svg)]()
[![CI](https://github.com/thegirlfarawaytown/log-mask/actions/workflows/ci.yml/badge.svg)](https://github.com/thegirlfarawaytown/log-mask/actions/workflows/ci.yml)


---

## 为什么需要 log-mask

《个人信息保护法》《数据安全法》施行后，「日志里出现明文手机号 / 身份证 / 密码」已经是
**合规红线**，而不只是代码洁癖问题。但现实中的日志脱敏方案总有遗憾：

| 现有做法 | 问题 |
| --- | --- |
| 在业务代码里手写 `DesensitizedUtil.mobile(phone)` | 侵入业务、容易漏、改一处动全身 |
| 日志框架自带的 mask 能力 | 通常只支持单一框架，且只做固定字段 |
| 写正则替换 | 性能差、易误伤、无统一管理 |
| 各团队各写一套 | 无法复用，审计困难 |

log-mask 的思路是：**把脱敏下沉到日志框架的输出层**——业务代码照常 `log.info(...)`，
脱敏在消息真正落盘前发生，业务零感知。

---

## ✨ 特性

- **零侵入**：Spring Boot 引入 Starter 即可，**不需要改 `logback.xml`**
- **多框架**：Logback、Log4j2、logstash-logback-encoder（JSON 结构化日志）
- **多策略**：保留头尾、全掩码、等长掩码、**稳定哈希**（可做日志关联且不可逆）
- **多规则**：字段名关键词、正则、注解、**SPI 自定义规则**
- **可细粒度**：支持按 logger 名限定规则生效范围
- **Java 8 起步**：老项目也能直接用

---

## 📦 模块结构

| 模块 | 说明 |
| --- | --- |
| `log-mask-core` | 规则引擎 + 脱敏算法，**零日志框架依赖**，可单独使用 |
| `log-mask-logback` | Logback `%msg` 转换器实现 |
| `log-mask-log4j2` | Log4j2 `RewritePolicy` 实现 |
| `log-mask-json` | logstash-logback-encoder 的 `ValueMasker` |
| `log-mask-annotation` | `@Mask` 注解 + Jackson 序列化器 |
| `log-mask-spring-boot-starter` | 自动装配，读取 `application.yml` |
| `log-mask-samples` | 可运行 Demo |
| `log-mask-benchmark` | JMH 性能基准 |

---

## 🚀 快速开始

### Spring Boot（推荐，零配置）

```xml
<dependency>
    <groupId>io.github.thegirlfarawaytown</groupId>
    <artifactId>log-mask-spring-boot-starter</artifactId>
    <version>0.1.0</version>
</dependency>
```

什么都不用改，直接写日志：

```java
log.info("用户登录 phone={} password={}", "13812345678", "123456");
```

输出：

```
用户登录 phone=138****5678 password=******
```

### 非 Spring Boot：手动注册转换器

```xml
<configuration>
    <conversionRule conversionWord="msg"     converterClass="io.github.logmask.logback.MaskingMessageConverter"/>
    <conversionRule conversionWord="m"       converterClass="io.github.logmask.logback.MaskingMessageConverter"/>
    <conversionRule conversionWord="message" converterClass="io.github.logmask.logback.MaskingMessageConverter"/>

    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{HH:mm:ss} %-5level %logger - %msg%n</pattern>
        </encoder>
    </appender>
    <root level="INFO"><appender-ref ref="CONSOLE"/></root>
</configuration>
```

> ⚠️ Spring Boot 默认的 `%m` 也必须覆盖，否则脱敏不生效——Starter 会自动处理这一点。

### 本地运行 Demo

```bash
mvn -pl log-mask-samples -am spring-boot:run
```

---

## ⚙️ 配置项

```yaml
log-mask:
  enabled: true                 # 总开关
  default-strategy: common      # 默认算法
  keep-head: 3                  # common 保留头部字符数
  keep-tail: 4                  # common 保留尾部字符数
  rules:
    - keyword: password         # 字段名关键词
      strategy: full
    - regex: "1[3-9]\\d{9}"     # 正则
      strategy: common
    - keyword: phone
      logger: com.example.order # 只对指定 logger 生效
      strategy: hash
```

| 配置 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `log-mask.enabled` | boolean | `true` | 总开关，`false` 时完全不注册转换器 |
| `log-mask.default-strategy` | string | `common` | `common` / `full` / `keep-length` / `hash` |
| `log-mask.keep-head` | int | `3` | `common` 保留头部字符数 |
| `log-mask.keep-tail` | int | `4` | `common` 保留尾部字符数 |
| `log-mask.rules[].keyword` | string | - | 匹配 `keyword=value` 形式 |
| `log-mask.rules[].regex` | string | - | 正则规则，捕获组 1 被脱敏 |
| `log-mask.rules[].logger` | string | - | 仅对包含该子串的 logger 生效 |
| `log-mask.rules[].strategy` | string | - | 该规则使用的算法 |

### 内置开箱规则

无需任何配置，以下内容会被自动识别：

- **字段名关键词**：`password` / `passwd` / `pwd` / `token` / `secret` / `authorization` / `cookie`
- **手机号**：`1[3-9]` 开头的 11 位数字
- **身份证**：15 位或 18 位（末位可为 X）
- **银行卡**：16~19 位数字

---

## 🎯 脱敏算法

| 算法 | 输入 | 输出 | 适用场景 |
| --- | --- | --- | --- |
| `common` | `13812345678` | `138****5678` | 需要人工排查（保留头尾可读） |
| `full` | `123456` | `******` | 密码、token 等绝不能留痕的字段 |
| `keep-length` | `123456` | `******` | 需要保持原长度的场景 |
| `hash` | `13812345678` | `a3f9c2d1e8b74f60` | **需要跨日志关联同一用户**，但原文不可逆 |

`hash` 是 log-mask 相对其他方案的一个差异点：同一手机号在 N 条日志里永远得到同一个哈希，
可以据此做链路聚合与问题追踪，但拿到日志的人无法还原原文。

```yaml
log-mask:
  rules:
    - keyword: phone
      strategy: hash    # 输出稳定哈希
```

---

## 🧩 进阶用法

### 注解脱敏（字段级）

`@Mask` 不作用于 `toString()`，请配合 `MaskUtil` 或 JSON 序列化使用：

```java
public class User {
    @Mask(strategy = "common", keepHead = 3, keepTail = 4)
    private String phone;      // 138****5678

    @Mask(strategy = "full")
    private String password;   // ******
}

// 对象打印：用 MaskUtil 代替 toString
log.info("user={}", MaskUtil.toMaskedString(user));
```

Spring Boot 引入 Starter 后，`MaskModule` 会自动注册到 Jackson，接口返回体同样生效。

### JSON 结构化日志

```xml
<encoder class="net.logstash.logback.encoder.LogstashEncoder">
    <jsonGeneratorDecorator class="net.logstash.logback.mask.MaskingJsonGeneratorDecorator">
        <valueMasker class="io.github.logmask.json.SensitiveValueMasker"/>
    </jsonGeneratorDecorator>
</encoder>
```

### Log4j2

```xml
<Appenders>
    <Rewrite name="mask" ignoreExceptions="true">
        <MaskingRewritePolicy/>
        <AppenderRef ref="console"/>
    </Rewrite>
</Appenders>
```

### SPI 自定义规则

在 classpath 下创建 `META-INF/services/io.github.logmask.core.MaskingRule`，
每行一个实现类全名，即可被自动发现：

```
io.github.logmask.samples.SsnMaskingRule
```

```java
public class SsnMaskingRule extends RegexMaskingRule {
    public SsnMaskingRule() {
        super(Pattern.compile("(?i)ssn\\s*=\\s*(\\S+)"), 1, new FullMaskingStrategy());
    }
}
```

### 纯 core 使用（任意场景）

```java
MaskEngine engine = MaskEngine.defaults();
String masked = engine.mask("phone=13812345678 password=123456");
// phone=138****5678 password=******
```

---

## 🏗️ 架构

```mermaid
flowchart LR
    A["业务代码 log.info(...)"] --> B["Logback / Log4j2 / JSON Encoder"]
    B --> C["MaskEngine 规则引擎"]
    C --> D["MaskingRule 规则链"]
    D --> D1["关键词规则"]
    D --> D2["正则规则"]
    D --> D3["@Mask 注解"]
    D --> D4["SPI 自定义"]
    D1 & D2 & D3 & D4 --> E["MaskingStrategy 算法"]
    E --> E1["common"]
    E --> E2["full"]
    E --> E3["hash"]
    E1 & E2 & E3 --> F["Console / File / JSON"]
```

设计约束：`log-mask-core` 不依赖任何日志框架，所有框架特定代码只存在于适配模块，
因此新增一个日志框架支持不会影响已有功能。

---

## 📊 性能

性能基准位于 `log-mask-benchmark`（JMH 1.37），对比三组场景：

```bash
# 编译（含基准模块）
mvn -B -pl log-mask-core,log-mask-benchmark -am package -DskipTests

# 方式一：在 IDE 中运行 io.github.logmask.benchmark.BenchmarkRunner
# 方式二：命令行（先安装依赖，再 cd log-mask-benchmark 后执行）
#   java -cp "target/classes;<依赖 classpath>" io.github.logmask.benchmark.BenchmarkRunner
```

实测环境：JDK 8（Azul Zulu 8.98），单 fork，warmup 3×1s + 测量 5×1s，`Mode.Throughput`。

| 场景 | 吞吐 (ops/s) | 单次耗时 |
| --- | --- | --- |
| 基线（纯返回，JIT 极限对照） | 5.18 亿 | ~1.9 ns |
| 脱敏普通日志（无敏感字段，走快速拒绝） | 76.6 万 | ~1.3 μs |
| 脱敏含敏感信息日志（实际掩码替换） | 29.0 万 | ~3.4 μs |

关键优化：正则**全部预编译**并复用 `Pattern`；无敏感字段命中时走快速拒绝路径。
单次脱敏开销在**微秒级**（约 1–3 μs），明显低于日志框架本身字符串格式化 + 落盘的成本，实际占比可忽略。

---

## 🔧 兼容性

| 项目 | 支持范围 |
| --- | --- |
| JDK | 8 / 11 / 17（CI 全量验证） |
| Logback | 1.2.x |
| Log4j2 | 2.x |
| Spring Boot | 2.7.x |
| logstash-logback-encoder | 7.x |

> Spring Boot 3 / Jakarta 命名空间适配在规划中（见路线图）。

---

## 🗺️ 路线图

- [x] **M1** core 规则引擎 + Logback 转换器 + Starter 零配置
- [x] **M2** `@Mask` 注解 + JSON 结构化日志 + Log4j2 + 按 logger 过滤
- [x] **M3** 稳定哈希 + SPI 自定义规则 + `MaskUtil` 对象安全打印 + JMH 基准
- [x] **M4** Maven Central 发布配置 + GitHub Actions CI/CD + 文档与贡献指南
- [ ] **M5** Spring Boot 3 / Jakarta 适配
- [ ] **M6** `hash` 盐可配置化、脱敏规则热更新
- [ ] **M7** 真·AOP 自动拦截 `toString()`（探索中）

---

## ❓ FAQ

**Q：脱敏会不会影响日志排查？**
A：`common` 策略保留头尾，`hash` 策略保证同值同哈希，两者都能支撑排查。真正不可逆的
只有 `full`，建议只用于密码、token 这类本来就不该出现在日志里的字段。

**Q：对象 `log.info("user={}", user)` 为什么不脱敏？**
A：这种写法走的是 `user.toString()`，脱敏层拿到的已经是拼好的字符串，看不到字段名。
请改用 `MaskUtil.toMaskedString(user)`，或让对象走 Jackson 序列化。

**Q：会不会误伤正常数字？**
A：内置正则都带边界断言（如 `(?<!\d)`），避免从更长的数字串中截取片段。但也建议
上线前用真实日志抽样回归一次，必要时用 `logger` 限定规则范围。

**Q：能完全替代代码里的手动脱敏吗？**
A：不能。日志脱敏是**最后一道防线**，接口响应、数据库存储、消息队列仍需各自的脱敏措施。

---

## 🤝 贡献

欢迎 Issue 与 PR，详见 [CONTRIBUTING.md](./CONTRIBUTING.md)。

```bash
mvn clean verify                              # 编译 + 全部测试
mvn -pl log-mask-samples -am spring-boot:run  # 运行 Demo
```

## 🔗 相关项目

同一系列的小而美 Java 组件（都是 Java 8 起步、Maven 多模块、单 jar 可用）：

| 项目 | 说明 |
| --- | --- |
| **log-mask**（本项目） | 日志脱敏：零侵入拦截日志输出，多框架 / 多策略 / SPI 扩展 |
| [idempotent](https://github.com/thegirlfarawaytown/idempotent) | 注解式幂等：`@Idempotent` 一行注解防重复提交，内存 / Redis 双实现 |
| [slowq](https://github.com/thegirlfarawaytown/slowq) | 离线 SQL 慢查询分析：慢日志归一化成指纹，输出 TopN 报告 |

## 📄 License

[Apache License 2.0](./LICENSE) © 2026 thegirlfarawaytown