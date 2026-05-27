# 專案架構說明

這個專案採用 DDD 四層結構，並把 JSP 工作台、JWT 認證與 REST API 放在同一個 Spring Boot 應用中。

## 1. 分層總覽

主要分層如下：

1. interfaces：對外入口，包含 REST Controller、MVC Controller、DTO 與資料轉換
2. application：應用服務層，協調商業流程與交易邊界
3. domain：核心領域模型，包含 Entity 與 Enum
4. infrastructure：資料存取與 MyBatis Mapper 實作

另外還有一條安全邊界：

1. `JwtAuthenticationFilter` 解析 Bearer token
2. `SecurityConfig` 決定 API 的角色權限
3. auth 模組透過 `app_user` / `user_role` 提供登入與目前使用者查詢

## 2. 從 Controller 到資料庫的請求流

### 2.1 新增投保申請

流程：

1. [src/main/java/com/example/financial/insurance/policyapplication/interfaces/rest/POL_APP_CMDController.java](../src/main/java/com/example/financial/insurance/policyapplication/interfaces/rest/POL_APP_CMDController.java) 接收 `POST /api/v1/insurance/policy-applications`
2. Controller 會先從 Spring Security context 取得目前登入者，再呼叫 [src/main/java/com/example/financial/insurance/policyapplication/application/internal/commandservices/POL_APP_CMDCommandService.java](../src/main/java/com/example/financial/insurance/policyapplication/application/internal/commandservices/POL_APP_CMDCommandService.java)
3. CommandService 會透過 `PolicyApplicationRuleService` 驗證年齡、關係、保額、保費比例與重複投保
4. Service 呼叫 `InsuranceApplicationConverter` 組出 `PolicyApplicationEntity` 與 `InsuredPersonEntity`，其中 `createdBy` 取自登入者
5. Service 再透過 `InsuranceApplicationRepository` 寫入資料
6. Repository 實作位於 [src/main/java/com/example/financial/insurance/policyapplication/infrastructure/repository/InsuranceApplicationRepositoryImpl.java](../src/main/java/com/example/financial/insurance/policyapplication/infrastructure/repository/InsuranceApplicationRepositoryImpl.java)
7. Repository 最後委派給 MyBatis Mapper 與 XML SQL，寫入 `policy_application` 和 `insured_person`

### 2.2 查詢投保申請

流程：

1. REST 入口接收查詢條件
2. [src/main/java/com/example/financial/insurance/policyapplication/application/internal/queryservices/POL_APP_QRYQueryService.java](../src/main/java/com/example/financial/insurance/policyapplication/application/internal/queryservices/POL_APP_QRYQueryService.java) 驗證至少一個條件與時間區間合法性
3. QueryService 呼叫 Repository 進行 count 與 select
4. Repository 以 MyBatis Mapper 查詢主檔、被保險人與商品資料
5. `InsuranceApplicationConverter` 將查詢結果轉成畫面或 API 回應 DTO，並補上 `PREMIUM_RATIO`、`RISK_LEVEL`

### 2.3 修改投保申請

流程：

1. [src/main/java/com/example/financial/insurance/policyapplication/interfaces/rest/POL_APP_UPDController.java](../src/main/java/com/example/financial/insurance/policyapplication/interfaces/rest/POL_APP_UPDController.java) 接收 `PUT /api/v1/insurance/policy-applications/{applicationId}`
2. [src/main/java/com/example/financial/insurance/policyapplication/application/internal/commandservices/POL_APP_UPDCommandService.java](../src/main/java/com/example/financial/insurance/policyapplication/application/internal/commandservices/POL_APP_UPDCommandService.java) 先讀出既有申請與被保險人資料
3. Service 檢查申請是否仍為 PENDING
4. Service 重新執行商品、年齡、關係、保額、保費與重複投保驗證
5. Repository 執行 `updatePendingApplication` 與 `updateByApplicationId`

### 2.4 審核投保申請

流程：

1. REST 入口接收審核命令
2. Controller 會先從 Spring Security context 取得目前登入 reviewer，再呼叫 [src/main/java/com/example/financial/insurance/policyapplication/application/internal/commandservices/POL_APP_APRVCommandService.java](../src/main/java/com/example/financial/insurance/policyapplication/application/internal/commandservices/POL_APP_APRVCommandService.java)
3. Service 先查詢申請是否存在
4. 驗證目標狀態只能是 `APPROVED` 或 `REJECTED`
5. 驗證案件必須仍為 `PENDING`
6. 驗證 `DOCUMENTS_CONFIRMED` 必須為 `true`
7. Repository 更新 `review_time`、`reviewed_by`、`rejection_reason` 與 `application_status`

## 3. 認證與授權流程

流程：

1. [src/main/java/com/example/financial/insurance/auth/interfaces/rest/AuthController.java](../src/main/java/com/example/financial/insurance/auth/interfaces/rest/AuthController.java) 提供 `/api/v1/auth/login` 與 `/api/v1/auth/me`
2. [src/main/java/com/example/financial/insurance/auth/application/AuthService.java](../src/main/java/com/example/financial/insurance/auth/application/AuthService.java) 驗證使用者與密碼
3. [src/main/java/com/example/financial/insurance/auth/infrastructure/repository/AppUserRepository.java](../src/main/java/com/example/financial/insurance/auth/infrastructure/repository/AppUserRepository.java) 查詢 `app_user` 與 `user_role`
4. [src/main/java/com/example/financial/insurance/auth/security/JwtTokenProvider.java](../src/main/java/com/example/financial/insurance/auth/security/JwtTokenProvider.java) 產生與解析 JWT
5. [src/main/java/com/example/financial/insurance/common/config/SecurityConfig.java](../src/main/java/com/example/financial/insurance/common/config/SecurityConfig.java) 定義公開路徑與角色權限

## 4. JSP 工作台如何串到後端

JSP 畫面不是直接操作資料庫，而是透過前端 JavaScript 呼叫既有 API。

流程：

1. [src/main/java/com/example/financial/insurance/policyapplication/interfaces/rest/InsuranceWorkbenchController.java](../src/main/java/com/example/financial/insurance/policyapplication/interfaces/rest/InsuranceWorkbenchController.java) 提供 `/insurance/workbench`
2. Controller 先讀出商品主檔，放入 JSP model
3. [src/main/webapp/WEB-INF/jsp/insurance/workbench.jsp](../src/main/webapp/WEB-INF/jsp/insurance/workbench.jsp) 載入畫面骨架
4. [src/main/resources/static/js/policy-workbench.js](../src/main/resources/static/js/policy-workbench.js) 會先登入取得 JWT，再用 `fetch` 呼叫新增、查詢、修改、審核 API
5. 修改區與審核區不會一開始就開放，必須先從查詢結果點選「帶入修改」或「帶入審核」
6. 畫面右側規則提示區則依輸入內容即時計算保費比例、風險等級與文件狀態

這樣的好處是：

1. JSP 只負責畫面與資料輸入
2. 商業邏輯仍集中在 application service
3. 同一套 REST API 可以被 JSP、Swagger、HTTP client 共用

## 5. infrastructure 與資料表對應

MyBatis 這一層主要由三個 Mapper 組成：

1. ProductMapper：查產品主檔
2. PolicyApplicationMapper：查與寫投保申請主檔
3. InsuredPersonMapper：查與寫被保險人資料

資料表如下：

1. `product`：商品主檔
2. `policy_application`：投保申請主檔
3. `insured_person`：被保險人資料
4. `app_user`：登入使用者主檔
5. `user_role`：使用者角色對照表

Migration 來源：

1. [src/main/resources/db/migration/V1__init_policy_application.sql](../src/main/resources/db/migration/V1__init_policy_application.sql)
2. [src/main/resources/db/migration/V2__add_application_review_columns.sql](../src/main/resources/db/migration/V2__add_application_review_columns.sql)
3. [src/main/resources/db/migration/V3__add_auth_tables.sql](../src/main/resources/db/migration/V3__add_auth_tables.sql)

## 6. 部署與執行

### 5.1 應用程式

1. Spring Boot 3.3.2
2. Java 17
3. WAR packaging
4. Embedded Tomcat + JSP + JSTL + Jakarta EL

### 6.2 資料庫

1. MySQL 8.4
2. 由 docker compose 啟動
3. 應用透過環境變數注入 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD`

### 6.3 容器組態

1. [docker-compose.yml](../docker-compose.yml) 定義 `mysql` 與 `app`
2. [src/main/resources/application.yml](../src/main/resources/application.yml) 定義 datasource、JSP view resolver、swagger 路徑

## 7. 典型排查順序

如果發生錯誤，建議從這個順序排查：

1. JSP 是否載入成功
2. 瀏覽器 console 與 network 是否拿到 API 錯誤碼
3. `/api/v1/auth/me` 是否能正確還原登入狀態
4. Controller 是否收到了正確 DTO 與 Security context
5. Service 商規是否擋下請求
6. Repository / MyBatis SQL 是否回傳 0 筆或更新 0 筆
7. MySQL 表結構與 Flyway migration 是否完成