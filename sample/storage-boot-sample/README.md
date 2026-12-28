# storage-boot-sample

## 演示什么

`storage-spring-boot-starter` 的接入方式：七牛云上传凭证、服务端上传、下载链接与文件记录表。使用独立 MySQL 8 示例库，端口 8080；七牛密钥是占位值，上传前必须替换。

## 快速启动

在仓库根目录执行：

```bash
mvn -q -DskipTests package
bash scripts/sample-run.sh --sample storage                 # 幂等初始化 kf_sample_storage 并启动
bash scripts/sample-run.sh --sample storage --reset --yes   # 清空重建后启动
bash scripts/sample-stop.sh --sample storage                # 停止
# Windows: scripts\sample-run.cmd --sample storage
```

数据库默认 `127.0.0.1:3306/root/root`、库名 `kf_sample_storage`（配置在 `sample/config.properties`）。初始化只执行 [relation/basic-support/basic-support.sql](../../relation/basic-support/basic-support.sql)（`CREATE TABLE IF NOT EXISTS`，建好 `file_detail`、`file_part_detail`、`sys_storage_file`、`sys_request_log`），应用启动期不执行任何 SQL。

## 打开什么

示例没有自己的 Controller，能力来自 starter 的端点：

| 请求 | 用途 |
| --- | --- |
| `POST /storage/genUploadToken` | 生成七牛上传凭证 |
| `POST /storage/upload` | 服务端流式上传 |
| `GET /storage/getDownloadUrl?fileId=...` | 单文件下载链接 |
| `GET /storage/listDownloadUrl` | 批量下载链接 |
| `GET /storage/getFileById?fileId=...` | 按文件 ID 查下载信息 |
| `POST /storage/upload/callback` | 七牛上传回调 |

## 验证清单

1. 启动后访问 `/storage/getFileById?id=1`，确认端点可达；没有对应文件时返回统一业务结果属于预期。
2. 把 `application.yml` 里的 `access-key` / `secret-key` / `bucket` / `download-domain` 换成真实值，再走一次上传 → 回调 → 下载。
3. 用 MySQL 客户端查看 `kf_sample_storage` 的 `file_detail` / `sys_storage_file`，确认记录落库。

## 不覆盖什么

- 不提供前端上传页面；上传由调用方用凭证直传七牛或调用服务端上传端点。
- 不演示其他云存储；`cu.storage.type` 当前未接线，固定七牛。
- 不覆盖七牛回调的公网可达性、签名校验与生产域名配置；这些需要在真实环境中验证。
- SQL 初始化幂等由 `scripts/check-sql-mysql.sh` 在本机 MySQL 上校验。

## 相关文档

- [storage-spring-boot-starter](../../boot/storage-spring-boot-starter/README.md)
- [SQL 脚本](../../relation/README.md)
- [项目根 README](../../README.md)
