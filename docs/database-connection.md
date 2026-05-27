# 本機資料庫連線資訊

以下資訊是提供你用本機資料庫工具直接連到 docker compose 啟動的 MySQL。

## 1. 連線參數

1. Host：127.0.0.1
2. Port：3306
3. Database：insurance_demo
4. Username：insurance_user
5. Password：insurance_pass

Root 帳號：

1. Username：root
2. Password：root1234

## 2. JDBC 連線字串

本機直連：

```text
jdbc:mysql://localhost:3306/insurance_demo?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Taipei
```

Compose 內部服務互連：

```text
jdbc:mysql://mysql:3306/insurance_demo?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Taipei
```

## 3. 連線來源

上述參數來自：

1. [docker-compose.yml](../docker-compose.yml)
2. [src/main/resources/application.yml](../src/main/resources/application.yml)

## 4. 可先確認的資料表

連進去後可先檢查：

```sql
SHOW DATABASES;
USE insurance_demo;
SHOW TABLES;
SELECT * FROM product;
SELECT application_id, applicant_id_no, insured_id_no, product_code, application_status, submission_time
FROM policy_application
ORDER BY submission_time DESC
LIMIT 20;
```

## 5. 說明

1. 這組帳密是本機開發用途，不適合直接沿用到正式環境
2. 若你執行 `docker compose down -v`，資料 volume 會一起被移除
3. 專案啟動時會由 Flyway 自動建表與補 seed data