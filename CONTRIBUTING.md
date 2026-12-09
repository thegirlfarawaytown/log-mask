# 贡献指南

感谢你愿意为 log-mask 做贡献！无论是报 Bug、提需求、改文档还是提交代码，都非常欢迎。

## 开发环境

| 依赖 | 版本要求 |
| --- | --- |
| JDK | 8 及以上（CI 会验证 8 / 11 / 17） |
| Maven | 3.6+ |

```bash
git clone https://github.com/thegirlfarawaytown/log-mask.git
cd log-mask
mvn clean verify
```

国内网络较慢时，可配置阿里云镜像加速依赖下载（见 `docs/PUBLISHING.md` 中的 `settings.xml` 示例）。

## 目录结构

```
log-mask-core                  规则引擎与脱敏算法（零日志框架依赖，改动需谨慎）
log-mask-logback               Logback %msg 转换器
log-mask-log4j2                Log4j2 RewritePolicy
log-mask-json                  logstash-logback-encoder 值脱敏器
log-mask-annotation            @Mask 注解 + Jackson 序列化
log-mask-spring-boot-starter   自动装配
log-mask-samples               可运行 Demo（新功能请在这里补演示）
log-mask-benchmark             JMH 基准
```

设计原则：`log-mask-core` **不允许**依赖任何日志框架，框架适配全部放在独立模块。

## 提交代码

1. Fork 本仓库并从 `main` 拉分支：`git checkout -b feat/your-feature`
2. 编码，遵守下列约定
3. 补单元测试，确保 `mvn clean verify` 通过
4. 提交，遵循 [Conventional Commits](https://www.conventionalcommits.org/zh-hans/)：
   ```
   feat(core): 支持按字段名精确匹配
   fix(logback): 修复 logger 过滤在 null 时失效
   docs: 补充 SPI 扩展说明
   ```
5. 发起 Pull Request，描述里说明动机与验证方式

## 编码约定

- **Java 8 语法上限**：不使用 `var`、`List.of`、`record`、文本块等更高版本特性
- **不要引入新依赖**到 `log-mask-core`；框架适配模块的新依赖必须标 `<optional>true</optional>`
- **正则必须预编译**并复用 `Pattern` 实例，避免每次调用重新编译
- 新增脱敏规则时，务必在 `MaskEngineTest` 里补充正向与**误伤**两类用例
- 公开 API 需要完整的 Javadoc（会打包进 javadoc jar）

## 测试要求

```bash
mvn clean verify                      # 全量
mvn -pl log-mask-core test            # 只跑 core
mvn -pl log-mask-samples -am spring-boot:run   # 手动看效果
```

新增功能的 PR 若没有测试，会被要求补上后再合并。

## 报告问题

请使用仓库的 Issue 模板，并尽量提供：

- log-mask 版本、日志框架及其版本（Logback / Log4j2 / logstash encoder）
- 复现用的最小日志语句
- **期望输出** 与 **实际输出**（注意脱敏掉真实敏感数据后再贴！）

## 安全问题

如果发现**脱敏绕过**（例如某种写法能打印出明文敏感信息），请勿公开提 Issue，
直接通过邮件联系维护者，我们会优先修复并致谢。

## 许可证

贡献的代码将以 [Apache License 2.0](./LICENSE) 授权发布。