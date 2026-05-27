專案架構說明核心可以分成五段來看。

JSP / MVC 畫面入口

InsuranceWorkbenchController.java
這個 Controller 只負責回傳工作台頁面，並把商品主檔與 Quasar 評估文字放進 model
JSP 主畫面在 workbench.jsp
前端互動邏輯在 policy-workbench.js
REST Controller 層

建立申請入口在 POL_APP_CMDController.java
修改申請入口在 POL_APP_UPDController.java
查詢與審核入口也在同一個 interfaces/rest 套件
Controller 的責任很單純：收 DTO、做參數驗證、呼叫 application service、包成統一回應格式
Application Service 層

建立流程在 POL_APP_CMDCommandService.java
修改流程在 POL_APP_UPDCommandService.java
審核流程在 POL_APP_APRVCommandService.java
查詢流程在 POL_APP_QRYQueryService.java
這一層負責真正的商業流程協調，例如：
檢查是否為 PENDING 才能修改或審核
驗證商品、年齡、關係、保額、保費比例
驗證重複投保
驗證審核文件是否已確認
Rule / Converter / Repository

共用商規集中在 PolicyApplicationRuleService
DTO 與 Entity 轉換集中在 InsuranceApplicationConverter
Repository 介面抽象在 InsuranceApplicationRepository
實作在 InsuranceApplicationRepositoryImpl.java
這樣的好處是 Controller 不碰 SQL，Service 不直接寫 MyBatis，分層清楚
MyBatis 與資料庫

Repository 最後會委派給 ProductMapper、PolicyApplicationMapper、InsuredPersonMapper
SQL 定義在 policyapplication 下面的 XML
資料表由 Flyway 建立，migration 在：
V1__init_policy_application.sql
V2__add_application_review_columns.sql
目前主要資料表：
product
policy_application
insured_person
一條完整資料流
以「JSP 新增投保申請」為例：

使用者在 JSP 填表
policy-workbench.js 先做前端驗證與即時提示
前端用 fetch 呼叫 POST /api/v1/insurance/policy-applications
POL_APP_CMDController 收到請求後交給 CommandService
POL_APP_CMDCommandService 執行商規驗證
Service 經過 Converter 組成 Entity
Repository 寫入 MyBatis Mapper
MyBatis 寫入 MySQL 的 policy_application 與 insured_person
回傳統一 JSON 給 JSP
JSP 顯示成功訊息與申請編號
資料庫連線資訊
你可直接用本機資料庫工具連 compose 的 MySQL：

Host：127.0.0.1
Port：3306
Database：insurance_demo
Username：insurance_user
Password：insurance_pass
Root 帳號：

Username：root
Password：root1234
JDBC 字串：

已編輯
workbench.spec.js+1-1
詳細版可直接看 database-connection.md

你現在可以直接用的命令

啟動系統：docker compose up --build -d
安裝 UI 測試依賴：npm install
安裝 Playwright 瀏覽器：npx playwright install chromium
執行 UI 驗收：npm run test:ui