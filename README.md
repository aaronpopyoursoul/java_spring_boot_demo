# Financial Life Insurance Policy Application Service

這是一個以金融壽險為情境的 Spring Boot 專案，採用 Java 17、Spring Boot 3、MyBatis XML、MySQL、Flyway、JSP 工作台、JWT 認證與 DDD 四層架構。

## 功能範圍

目前已完成四個核心功能、一個 JSP 工作台，以及 JWT / 角色控管：

1. `POL_APP_CMD`：投保申請建檔
2. `POL_APP_QRY`：投保申請查詢
3. `POL_APP_APRV`：投保申請審核
4. `POL_APP_UPD`：投保申請修改
5. `JSP Workbench`：新增 / 查詢 / 修改 / 審核單頁工作台
6. `JWT Auth`：登入、目前使用者查詢、APPLICANT / REVIEWER 權限控管

## 技術棧

1. Java 17
2. Spring Boot 3.3.2
3. Maven
4. MyBatis XML Mapper
5. MySQL 8.4
6. Flyway
7. Swagger / SpringDoc
8. Spring Security + JWT
9. JSP / JSTL
10. JUnit 5 + Testcontainers

## 架構

專案採用 DDD 四層：

1. `interfaces`
2. `application`
3. `domain`
4. `infrastructure`

## 專案啟動

### 1. 以 Docker Compose 啟動全部服務

```bash
docker compose up --build -d
```

### 2. JSP 工作台

啟動後可使用：

```text
http://localhost:8080/insurance/workbench
```

展示帳號：

1. `applicant01 / Applicant123!`
2. `reviewer01 / Reviewer123!`

### 3. Swagger UI

啟動後可使用：

```text
http://localhost:8080/swagger-ui.html
```

若要直接在 Swagger UI 測試受保護 API，建議依照以下順序操作：

1. 展開 `Authentication` 區塊，先執行 `POST /api/v1/auth/login`
2. 使用 `applicant01 / Applicant123!` 或 `reviewer01 / Reviewer123!` 取得 `ACCESS_TOKEN`
3. 點右上角 `Authorize`
4. 只貼入 JWT token 本體，或貼入 `Bearer <token>`
5. 成功授權後，再執行 create/query/update/review 等受保護 API

建議測試流程：

1. 用 `applicant01` 測 `create`、`query`、`update`
2. 用 `reviewer01` 測 `query`、`review`
3. 用 `GET /api/v1/auth/me` 確認目前 token 對應的帳號與角色

## 文件索引

1. [docs/workbench-user-guide.md](docs/workbench-user-guide.md) - JSP 工作台操作手冊與 Playwright 驗收方式
2. [docs/architecture-overview.md](docs/architecture-overview.md) - 從 Controller、Service、Repository 到資料庫的分層說明
3. [docs/authentication-and-authorization.md](docs/authentication-and-authorization.md) - JWT login、角色矩陣與權限邊界
4. [docs/database-schema.md](docs/database-schema.md) - 資料表關係、主要欄位與 SQL 範例
5. [docs/database-connection.md](docs/database-connection.md) - 本機資料庫工具可直接使用的連線資訊

## HTTP 範例

可直接用 VS Code REST Client 或 IntelliJ HTTP Client 執行：

1. [http/policy-application-api.http](http/policy-application-api.http) - 總覽入口與使用說明
2. [http/applicant-workflow.http](http/applicant-workflow.http) - APPLICANT 的 login / me / create / query / update
3. [http/reviewer-workflow.http](http/reviewer-workflow.http) - REVIEWER 的 login / me / query / review

## Flyway Migration

Migration 檔案位置：

1. `src/main/resources/db/migration/V1__init_policy_application.sql`
2. `src/main/resources/db/migration/V2__add_application_review_columns.sql`
3. `src/main/resources/db/migration/V3__add_auth_tables.sql`

內容包含：

1. `product` 產品主檔
2. `policy_application` 投保申請主檔
3. `insured_person` 被保險人資料
4. 初始壽險產品 seed data
5. 投保申請審核欄位 migration
6. 使用者與角色資料

## 認證與權限

業務 API 採 Bearer token 保護。

1. 先呼叫 `POST /api/v1/auth/login` 取得 JWT
2. 後續請求帶 `Authorization: Bearer <token>`
3. `APPLICANT` 可新增、查詢、修改
4. `REVIEWER` 可查詢、審核

建立與審核的作業人員欄位由登入 token 決定，不再信任前端直接指定。

若你要重建本機資料庫，可執行：

```bash
docker compose down -v
docker compose up -d
```

## API 一覽

### 1. 建立投保申請

路徑：

```text
POST /api/v1/insurance/policy-applications
```

範例請求：

```json
{
  "APPLICANT_ID_NO": "A123456789",
  "APPLICANT_NAME": "王大明",
  "APPLICANT_GENDER": "MALE",
  "APPLICANT_BIRTHDATE": "1985-06-15",
  "RELATIONSHIP_TO_INSURED": "SELF",
  "INSURED_ID_NO": "A123456789",
  "INSURED_NAME": "王大明",
  "INSURED_GENDER": "MALE",
  "INSURED_BIRTHDATE": "1985-06-15",
  "PRODUCT_CODE": "LIFE001",
  "SUM_INSURED": 500000.00,
  "ANNUAL_PREMIUM": 20000.00,
  "CONTACT_PHONE": "0912345678"
}
```

範例回應：

```json
{
  "CODE": "INS-0000",
  "MESSAGE": "SUCCESS",
  "SUCCESS": true,
  "DATA": {
    "APPLICATION_ID": "APPXXXXXXXXXXXX",
    "APPLICATION_STATUS": "PENDING",
    "SUBMISSION_TIME": "2026-05-26T11:00:00",
    "APPLICANT_ID_NO": "A123456789",
    "INSURED_ID_NO": "A123456789",
    "PRODUCT_CODE": "LIFE001",
    "SUM_INSURED": 500000.00,
    "ANNUAL_PREMIUM": 20000.00
  }
}
```

### 2. 查詢投保申請

路徑：

```text
POST /api/v1/insurance/policy-applications/query
```

查詢條件至少需要一個欄位，並支援：

1. 分頁 `PAGE_NO` / `PAGE_SIZE`
2. 日期區間 `SUBMISSION_START_TIME` / `SUBMISSION_END_TIME`
3. 排序方向 `SORT_DIRECTION`

範例請求：

```json
{
  "APPLICANT_ID_NO": "A123456789",
  "SUBMISSION_START_TIME": "2026-05-01T00:00:00",
  "SUBMISSION_END_TIME": "2026-05-31T23:59:59",
  "PAGE_NO": 1,
  "PAGE_SIZE": 10,
  "SORT_DIRECTION": "DESC"
}
```

範例回應：

```json
{
  "CODE": "INS-0000",
  "MESSAGE": "SUCCESS",
  "SUCCESS": true,
  "DATA": {
    "PAGE_NO": 1,
    "PAGE_SIZE": 10,
    "TOTAL_COUNT": 1,
    "TOTAL_PAGES": 1,
    "RECORDS": [
      {
        "APPLICATION_ID": "APPXXXXXXXXXXXX",
        "APPLICANT_ID_NO": "A123456789",
        "APPLICANT_NAME": "王大明",
        "APPLICANT_GENDER": "MALE",
        "APPLICANT_BIRTHDATE": "1985-06-15",
        "INSURED_ID_NO": "A123456789",
        "INSURED_NAME": "王大明",
        "INSURED_GENDER": "MALE",
        "INSURED_BIRTHDATE": "1985-06-15",
        "CONTACT_PHONE": "0912345678",
        "PRODUCT_CODE": "LIFE001",
        "PRODUCT_NAME": "樂活終身壽險",
        "APPLICATION_STATUS": "PENDING",
        "RELATIONSHIP_TO_INSURED": "SELF",
        "SUM_INSURED": 500000.00,
        "ANNUAL_PREMIUM": 20000.00,
        "PREMIUM_RATIO": 0.0400,
        "RISK_LEVEL": "MEDIUM",
        "SUBMISSION_TIME": "2026-05-26T11:00:00",
        "REVIEW_TIME": null,
        "REVIEWED_BY": null,
        "REJECTION_REASON": null,
        "CREATED_BY": "applicant01"
      }
    ]
  }
}
```

### 3. 修改投保申請

路徑：

```text
PUT /api/v1/insurance/policy-applications/{applicationId}
```

僅允許修改 `PENDING` 申請。

範例請求：

```json
{
  "APPLICANT_ID_NO": "A123456789",
  "APPLICANT_NAME": "王大明",
  "APPLICANT_GENDER": "MALE",
  "APPLICANT_BIRTHDATE": "1985-06-15",
  "RELATIONSHIP_TO_INSURED": "SPOUSE",
  "INSURED_ID_NO": "B223456789",
  "INSURED_NAME": "王小美",
  "INSURED_GENDER": "FEMALE",
  "INSURED_BIRTHDATE": "1978-04-08",
  "PRODUCT_CODE": "LIFE002",
  "SUM_INSURED": 1800000.00,
  "ANNUAL_PREMIUM": 70000.00,
  "CONTACT_PHONE": "0933555777"
}
```

### 4. 審核投保申請

路徑：

```text
POST /api/v1/insurance/policy-applications/review
```

範例請求：

```json
{
  "APPLICATION_ID": "APPXXXXXXXXXXXX",
  "TARGET_STATUS": "APPROVED",
  "DOCUMENTS_CONFIRMED": true
}
```

拒絕時需帶上：

```json
{
  "APPLICATION_ID": "APPXXXXXXXXXXXX",
  "TARGET_STATUS": "REJECTED",
  "REVIEWED_BY": "underwriter01",
  "REJECTION_REASON": "身分驗證未通過",
  "DOCUMENTS_CONFIRMED": true
}
```

範例回應：

```json
{
  "CODE": "INS-0000",
  "MESSAGE": "SUCCESS",
  "SUCCESS": true,
  "DATA": {
    "APPLICATION_ID": "APPXXXXXXXXXXXX",
    "PREVIOUS_STATUS": "PENDING",
    "CURRENT_STATUS": "APPROVED",
    "REVIEWED_BY": "underwriter01",
    "REJECTION_REASON": null,
    "REVIEW_TIME": "2026-05-27T09:00:00",
    "DOCUMENTS_CONFIRMED": true
  }
}
```

## JSP 工作台

頁面位置：

```text
GET /insurance/workbench
```

工作台功能：

1. 新增案件
2. 查詢與列表切換
3. 帶入修改
4. 帶入審核
5. 保費比例即時提示
6. 核保風險等級提示
7. 重複投保預警
8. 文件完整性檢核

## Quasar 評估

可以在 JSP 內以 CDN 方式局部嵌入 Quasar，但不建議作為正式主框架，原因如下：

1. JSP 屬於 server-rendered 模式，Quasar 更適合 Vue SPA
2. 導入 Quasar 會增加前端生命週期與打包複雜度
3. 本專案正式工作台採 JSP + 原生 JavaScript，降低 docker compose 與部署風險

## 測試

### 執行單元測試

```bash
mvn test
```

### 執行完整驗證

```bash
mvn verify
```

### Docker Compose 驗證

```bash
docker compose up --build -d
```

### HTTP 測試檔

可直接使用：

1. [http/policy-application-api.http](http/policy-application-api.http)

## 測試資料

Migration 已預載以下產品：

1. `LIFE001` 樂活終身壽險
2. `LIFE002` 安心定期壽險
3. `LIFE003` 富裕增額壽險

## 目前商業規則

### 建檔規則

1. 投保人需年滿 18 歲
2. 被保險人需符合產品承保年齡
3. 同一人投保必須為 `SELF`
4. 保額需落在產品允收範圍
5. 年繳保費不得超過保額 5%
6. 年繳保費不得超過 1000000
7. 相同投保人、被保險人、產品不得存在重複 `PENDING` 申請

### 查詢規則

1. 至少需帶一個查詢條件
2. 查詢結果依 `SUBMISSION_TIME DESC` 排序
3. 支援分頁與日期區間查詢

### 審核規則

1. 只有 `PENDING` 申請可審核
2. 審核結果只允許 `APPROVED` 或 `REJECTED`
3. 若為 `REJECTED`，必須填寫 `REJECTION_REASON`
4. 送審前必須確認文件完整 `DOCUMENTS_CONFIRMED = true`

### 修改規則

1. 只有 `PENDING` 申請可修改
2. 修改後仍需重新驗證年齡、關係、保額與保費規則
3. 修改時也會檢查是否形成重複 `PENDING` 申請

### JSP 工作台規則

1. 表單會即時計算保費比例
2. 表單會依年齡、關係、保額推估 `LOW / MEDIUM / HIGH` 風險等級
3. 工作台可在送出前先做重複投保預警檢查
4. 文件未勾齊時，畫面與後端都會阻止審核送出

## 錯誤碼風格

已先採用企業化錯誤碼格式：

1. `INS-0000` 成功
2. `INS-COM-*` 共用輸入驗證錯誤
3. `INS-POL-*` 壽險投保功能錯誤
4. `INS-SYS-*` 系統錯誤

錯誤碼定義集中於：

1. [src/main/java/com/example/financial/insurance/common/code/ApiCode.java](src/main/java/com/example/financial/insurance/common/code/ApiCode.java)

若要切到你公司正式錯誤碼規範與 package 命名，請參考：

1. [docs/company-convention-todo.md](docs/company-convention-todo.md)

## 後續建議

1. 補保單核保審核細節與多階段簽核
2. 補查詢條件索引與效能優化
3. 補 Flyway 後續版本 migration
4. 接入企業實際 package、error code 與共用 framework