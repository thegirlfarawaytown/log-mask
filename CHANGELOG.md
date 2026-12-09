# Changelog

本项目遵循 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.1.0/) 规范，
版本号遵循 [语义化版本](https://semver.org/lang/zh-CN/)。

## [Unreleased]

### 变更

- **Maven `groupId`**：由 `io.github.logmask` 改为 `io.github.thegirlfarawaytown`，
  与原 GitHub 用户对齐，满足 `io.github.*` 命名空间验证要求（Java 包名 `io.github.logmask.*` 保持不变）
- **README 性能基准**：填入 JMH 实测数据（JDK 8 / Azul Zulu 8.98，单 fork）——
  基线 5.18 亿 ops/s、普通日志 76.6 万 ops/s、含敏感信息日志 29.0 万 ops/s（单次约 1–3 μs）

## [0.1.0] - 2026-12-XX

首个可用版本，覆盖 Logback 文本日志的完整脱敏链路。

### 新增

- **log-mask-core**：规则引擎 `MaskEngine`、正则规则 `RegexMaskingRule`、
  按 logger 过滤的 `LoggerScopedMaskingRule`
- **内置规则**：字段名关键词（password/passwd/pwd/token/secret/authorization/cookie）、
  手机号、身份证、银行卡
- **脱敏算法**：`common`（保留头尾）、`full`（全掩码）、`keep-length`、
  `hash`（SHA-256 加盐稳定哈希，可做日志关联）
- **log-mask-logback**：`%msg` / `%m` / `%message` 转换器，支持零配置接入
- **log-mask-log4j2**：`MaskingRewritePolicy`（Log4j2 `@Plugin`）
- **log-mask-json**：`SensitiveValueMasker`，适配 logstash-logback-encoder
- **log-mask-annotation**：`@Mask` 注解 + Jackson 序列化器 + `MaskUtil.toMaskedString()`
- **log-mask-spring-boot-starter**：`EnvironmentPostProcessor` 零配置注册，
  支持 `log-mask.*` 配置项
- **SPI 扩展**：通过 `META-INF/services/io.github.logmask.core.MaskingRule`
  自动发现自定义规则
- **log-mask-benchmark**：JMH 性能基准
- **log-mask-samples**：可直接运行的 Demo

### 已知限制

- `@Mask` 不作用于 `log.info("user={}", user)` 这类走 `toString()` 的输出，
  请改用 `MaskUtil.toMaskedString(user)`
- `hash` 算法的盐暂为代码默认值，尚未通过配置项注入
- 未支持 Log4j2 的 `PatternLayout` 转换器方式（仅 RewritePolicy）

[Unreleased]: https://github.com/thegirlfarawaytown/log-mask/compare/v0.1.0...HEAD
[0.1.0]: https://github.com/thegirlfarawaytown/log-mask/releases/tag/v0.1.0