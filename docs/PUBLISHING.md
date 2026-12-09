# 发布到 Maven Central

本文档说明如何把 log-mask 发布到 Maven Central。**只需读一遍，照着做一次即可完成。

---

## 0. 前置清单

| 事项 | 说明 |
| --- | --- |
| Sonatype 账号 | 在 https://central.sonatype.com 注册（可用 GitHub 登录） |
| 命名空间 | 推荐 `io.github.<你的GitHub用户名>`，通过 GitHub 验证所有权 |
| GPG 密钥 | 用于给构件签名，Central 强制要求 |
| GitHub Secrets | 供 `release.yml` 使用 |

---

## 1. 替换 POM 占位符

全局搜索 `YOUR_`，逐个替换：

```xml
<groupId>io.github.logmask</groupId>          <!-- 改成 io.github.你的用户名 -->
<url>https://github.com/thegirlfarawaytown/log-mask</url>
<scm>...</scm>
<developers>...</developers>
```

同时替换 `README.md`、`CHANGELOG.md`、`CONTRIBUTING.md` 里的 `thegirlfarawaytown`。

> 注意：`groupId` 改了之后，各子模块 `<parent>` 里的 `groupId` 也要同步改：
> ```bash
> # Linux / macOS
> grep -rl 'io.github.logmask' . | xargs sed -i 's/io\.github\.logmask/io.github.你的用户名/g'
> ```
> Windows 下建议用 IDE 的"全局替换"。

---

## 2. 认领命名空间

1. 登录 https://central.sonatype.com
2. 进入 **Namespaces** → **Verify Namespace**
3. 输入 `io.github.你的用户名`
4. 按提示在 GitHub 创建同名公开仓库，或添加 DNS TXT 记录
5. 验证通过后状态变为 `Verified`

---

## 3. 生成 GPG 密钥

```bash
# 生成（RSA 4096，永不过期；也可加 --expire 设定有效期）
gpg --full-generate-key

# 查看密钥 ID
gpg --list-secret-keys --keyid-format LONG

# 公钥必须上传到公钥服务器，否则 Central 校验签名会失败
gpg --keyserver keyserver.ubuntu.com --send-keys <KEY_ID>
gpg --keyserver keys.openpgp.org      --send-keys <KEY_ID>

# 导出私钥（贴进 GitHub Secret）
gpg --armor --export-secret-keys <KEY_ID>
```

---

## 4. 配置凭据

### 本机发布：`~/.m2/settings.xml`

```xml
<settings>
  <servers>
    <server>
      <id>central</id>
      <username>你的 Sonatype 用户名</username>
      <password>你的 User Token 密码</password>
    </server>
  </servers>
</settings>
```

> 密码不是登录密码，而是 Central 后台 **Account → Generate User Token** 生成的 token。

### GitHub Actions：仓库 Secrets

| Secret | 内容 |
| --- | --- |
| `CENTRAL_USERNAME` | Sonatype 用户名 |
| `CENTRAL_PASSWORD` | User Token |
| `GPG_PRIVATE_KEY` | 上一步导出的 ASCII 私钥（含 BEGIN/END 行） |
| `GPG_PASSPHRASE` | 密钥口令 |

---

## 5. 本地演练（不上传）

先确认 sources/javadoc 都能生成，且签名链路通畅：

```bash
# 只打包 + 签名，不上传
mvn -P release -DskipTests clean verify

# 检查产物齐全（每个模块应有 3 个 jar + 3 个 .asc）
ls log-mask-core/target/*.jar log-mask-core/target/*.asc
```

预期每个发布模块都包含：

```
xxx.jar
xxx-sources.jar
xxx-javadoc.jar
xxx.jar.asc
xxx-sources.jar.asc
xxx-javadoc.jar.asc
xxx.pom
xxx.pom.asc
```

---

## 6. 正式发布

### 方式 A：命令行

```bash
# 1) 改版本号为正式版（去掉 -SNAPSHOT）
mvn versions:set -DnewVersion=0.1.0
mvn versions:commit

# 2) 提交
git commit -am "chore: release v0.1.0"
git tag v0.1.0

# 3) 部署到 Central staging
mvn -P release clean deploy -DskipTests

# 4) 到 https://central.sonatype.com/publishing/deployments 检查并点击 Publish
```

因为 `autoPublish=false`，构件会先进入 staging，确认无误后**手动点 Publish**。

### 方式 B：GitHub Actions（推荐）

```bash
git tag v0.1.0
git push origin v0.1.0
```

`release.yml` 会自动构建、签名、上传到 staging。之后同样需要去 Central 后台点 Publish。

---

## 7. 发布后验证

通常 10~30 分钟后可在 Central 搜到：

- https://central.sonatype.com/artifact/io.github.你的用户名/log-mask-core
- https://repo1.maven.org/maven2/io/github/你的用户名/

验证真实可用：

```bash
mvn dependency:get -Dartifact=io.github.你的用户名:log-mask-core:0.1.0
```

---

## 8. 常见失败原因

| 现象 | 原因与修复 |
| --- | --- |
| `Invalid signature` | 公钥没上传到 `keys.openpgp.org` / `keyserver.ubuntu.com` |
| `Namespace not found` | 命名空间未验证，或 `groupId` 与验证的命名空间不一致 |
| `Missing sources/javadoc` | 没用 `-P release`，缺 `-sources.jar` / `-javadoc.jar` |
| `401 Unauthorized` | `settings.xml` 的 `server id` 与 `publishingServerId` 不一致（须都是 `central`） |
| javadoc 阶段失败 | 已配置 `doclint=none`；若仍失败，检查注释里的非法 HTML |
| Windows 上 GPG 报找不到 `gpg` | 安装 Gpg4win 并把 `gpg.exe` 加入 PATH |

---

## 9. 发布 SNAPSHOT（可选）

快照不走 Central，可发布到 Sonatype Snapshots：

```xml
<distributionManagement>
  <snapshotRepository>
    <id>central</id>
    <url>https://central.sonatype.com/repository/maven-snapshots/</url>
  </snapshotRepository>
</distributionManagement>
```

本项目的 `release.yml` 已主动拦截 `SNAPSHOT` 版本发布到正式仓库。