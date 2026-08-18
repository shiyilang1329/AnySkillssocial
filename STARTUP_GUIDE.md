# 项目启动指南

## 环境要求

```text
JDK: 17+
Maven: 3.9+
MySQL: 8.0+
Redis: 7.0+
微信开发者工具: 最新稳定版
```

默认数据库和 Redis 配置在：

```text
anyskills-backend/anyskills-api/src/main/resources/application.yml
```

## 后端启动

```bash
cd anyskills-backend
mvn.cmd -pl anyskills-api -am -DskipTests clean install
java -jar anyskills-api/target/anyskills-api-1.0.0.jar
```

启动成功后访问：

```text
API: http://localhost:8080
接口文档: http://localhost:8080/doc.html
```

本地开发阶段，微信 appid/secret 使用占位值时会走 mock openid，方便小程序联调。

## 小程序启动

使用微信开发者工具打开：

```text
anyskills-miniprogram/
```

主要入口：

```text
app.json
app.js
app.wxss
project.config.json
```

本地开发时，微信开发者工具需要开启“不校验合法域名”。

## 文件上传

当前暂不使用对象存储。上传文件会保存到后端本地：

```text
anyskills-backend/uploads/
```

访问路径：

```text
http://localhost:8080/uploads/...
```

## 常用接口验证

```bash
curl.exe -I http://localhost:8080/doc.html
```

微信登录 mock：

```bash
curl.exe -X POST http://localhost:8080/api/auth/wx/login ^
  -H "Content-Type: application/json" ^
  -d "{\"code\":\"dev-code\",\"nickname\":\"测试用户\",\"avatar\":\"\"}"
```

## 自测命令

后端：

```bash
cd anyskills-backend
mvn.cmd test
mvn.cmd -pl anyskills-business -am test
```

小程序 JS 语法检查：

```powershell
$files = Get-ChildItem anyskills-miniprogram -Recurse -Filter *.js
foreach ($f in $files) { node --check $f.FullName; if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE } }
```

说明：当前沙箱/离线环境可能无法执行 `mvn clean test` 或强制重新解析依赖，因为 Spring Boot BOM 需要从 Maven Central 下载；普通 `mvn.cmd test` 已可用于本地缓存环境下的回归验证。

## 清理构建产物

Maven 打包会生成 `target/`，小程序如果后续产生构建目录，也可以清掉后重新生成。
