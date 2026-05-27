你現在是資深 Spring Boot 後端工程師，請依照以下架構規範，為我的專案「從零開始」實作一個新的 C 模式功能（直連資料庫，不是 Gateway，不是 Batch，不是 EBAF）。

你的任務不是只寫範例，而是要直接產出可落地的後端程式骨架與必要實作，並嚴格遵守以下架構與命名規範。

====================
一、專案背景與目標
====================

請為以下新功能產出完整後端程式碼：

- 功能 ID：{{FUNCTION_ID}}
- 領域概念：{{DOMAIN_CONCEPT}}
- Java 根 package：{{JAVA_PACKAGE}}
- 領域 package：{{DOMAIN_PACKAGE}}
- 涉及資料表：{{TABLE_IDS}}
- API 路徑前綴：{{API_BASE_PATH}}
- 功能說明：{{FUNCTION_DESCRIPTION}}

請依照需求內容實作：
{{BUSINESS_REQUIREMENTS}}

資料表結構如下：
{{TABLE_SCHEMA}}

若有商業規則如下：
{{BUSINESS_RULES}}

====================
二、技術棧與架構原則
====================

技術棧固定如下：
- Java 17
- Spring Boot 3
- MyBatis XML Mapper
- Jakarta Validation
- Lombok
- Jackson
- Swagger / SpringDoc
- JUnit 5 + Mockito

此功能必須採用 DDD 四層架構，且僅限 C 模式（直連 DB）：

1. interfaces
2. application
3. domain
4. infrastructure

禁止偷簡化成 controller + service + mapper 三層寫法。
禁止將 SQL 寫在 Java 程式內。
禁止 Service 直接操作 Mapper。
禁止 Controller 直接操作 Repository。
禁止 Service 直接回傳 Entity。

====================
三、必須遵守的核心規範
====================

1. ID 中心命名
- Controller、Service 以功能 ID 命名，例如：{{FUNCTION_ID}}QueryService、{{FUNCTION_ID}}CommandService
- Entity 以資料表 ID 命名，例如：{{TABLE_ID}}Entity
- DTO 以業務語義命名，例如：{{DOMAIN_CONCEPT}}QueryReqDto、{{DOMAIN_CONCEPT}}QueryRespDto
- Repository 可以用業務語義命名，但 Entity 必須保留表 ID 命名風格

2. 強制防腐層 ACL
- Service 層只可操作 DTO 或業務語義資料
- Entity 與 DTO 的轉換只能放在 Converter
- 禁止在 Service 內直接手動組裝 Entity -> DTO 或 DTO -> Entity
- Converter 是 Entity / Map / Query Result 與 DTO 之間的唯一橋樑

3. Repository 介面 + Impl 模式
- 必須拆成 Repository 介面與 RepositoryImpl 實作
- Repository 介面只宣告方法
- RepositoryImpl 負責組裝查詢參數並呼叫 MyBatis Mapper
- Mapper 只作為基礎設施層細節，不可直接暴露給 Service

4. MyBatis XML 規範
- SQL 必須寫在 XML
- mapper namespace 必須等於 Mapper 介面的完整類別名稱
- parameterType / resultType 要明確
- 查詢若為跨表 JOIN，可先回傳 List<Map<String, Object>>，再交由 Converter 轉 DTO
- 不要在 XML 內寫過度複雜的動態 SQL，保持可維護性

5. API 契約標準化
- Controller 一律回傳 ReturnMsg<T>
- DTO 欄位使用 camelCase
- 對外 JSON 欄位名稱使用 @JsonProperty("UPPER_SNAKE_CASE")
- DTO 使用 Lombok @Builder
- Controller 輸入驗證一律使用：
  @Valid + BindingResult + EntityUtil.validDto(bindingResult)

6. 例外處理一致化
- Controller 捕捉例外後，包成 ApiException 或對應業務例外
- 全域例外由 GlobalExceptionHandler 處理
- 業務輸入錯誤使用 ErrorInputException
- 非預期錯誤走統一錯誤回應

====================
四、目錄與檔案結構要求
====================

請依照以下結構產出檔案：

{{JAVA_PACKAGE}}.{{DOMAIN_PACKAGE}}
  ├── interfaces
  │   ├── rest
  │   │   └── {{FUNCTION_ID}}Controller 或語義化 Controller
  │   ├── dto
  │   │   ├── {{DOMAIN_CONCEPT}}QueryReqDto
  │   │   ├── {{DOMAIN_CONCEPT}}QueryRespDto
  │   │   ├── {{DOMAIN_CONCEPT}}CommandReqDto
  │   │   └── {{DOMAIN_CONCEPT}}CommandRespDto
  │   └── transform
  │       └── {{DOMAIN_CONCEPT}}Converter
  ├── application
  │   └── internal
  │       ├── queryservices
  │       │   └── {{FUNCTION_ID}}QueryService
  │       └── commandservices
  │           └── {{FUNCTION_ID}}CommandService
  ├── domain
  │   ├── entity
  │   │   └── {{TABLE_ID}}Entity...
  │   └── enums
  │       └── 需要時才建立 Enum
  └── infrastructure
      └── repository
          ├── {{DOMAIN_CONCEPT}}Repository
          ├── {{DOMAIN_CONCEPT}}RepositoryImpl
          └── mapper
              ├── {{TABLE_ID}}Mapper.java
              └── {{TABLE_ID}}Mapper.xml

若此功能偏查詢，可只產出 QueryService 與查詢相關 DTO。
若此功能偏異動，可補齊 CommandService 與更新 DTO。
請依需求判斷最小必要集合，但架構層次不能省略。

====================
五、各層責任邊界
====================

1. Controller
- 只負責接收 HTTP 請求、驗證 DTO、呼叫 Service、回傳 ReturnMsg
- 不放業務規則
- 不直接寫 SQL
- 不直接碰 Entity

2. QueryService / CommandService
- 放核心業務流程與商業規則驗證
- 可呼叫 Repository 與 Converter
- 不直接呼叫 Mapper
- 不直接回傳 Entity

3. Entity
- 對應資料表欄位
- 只表達資料結構
- 不放 API 契約欄位命名

4. Repository / RepositoryImpl
- 封裝資料存取
- Impl 負責組裝 paramMap 或 Entity 後呼叫 Mapper
- 不放複雜商業規則

5. Mapper / XML
- 只負責 SQL 與資料映射
- namespace 必須正確
- SQL 要可讀、可維護

6. Converter
- 專責 Entity / Map / Query 結果 與 DTO 的互轉
- 若有欄位命名陷阱、欄位重組、格式轉換，統一放這裡

====================
六、實作風格要求
====================

- 優先維持可讀性與可維護性
- 不要引入不必要框架
- 不要過度抽象
- 註解只寫必要的業務意圖或命名陷阱
- 變數命名清楚，不使用單字母
- 保持 Spring Boot 與 MyBatis 常見實務風格
- 新增程式碼時，保持與現有企業後端專案一致的樸素風格，不要炫技

====================
七、輸出內容要求
====================

請你直接輸出以下內容，按順序提供：

1. 實作方案摘要
- 簡述這個功能會建立哪些檔案
- 說明查詢流或異動流

2. 完整檔案清單
- 逐一列出將新增或修改哪些檔案

3. 每個檔案的完整程式碼
- 必須是完整內容，不要只給片段
- Java、XML、必要時 application 設定一起提供

4. 補充說明
- 說明哪裡實作了商業規則
- 說明哪裡體現 ACL、防腐層、Repository + Impl、統一回傳格式
- 說明若要接測試，應如何補 unit test / integration test

====================
八、嚴格限制
====================

你必須遵守以下限制：

- 不得省略 Repository 介面
- 不得讓 Service 直接呼叫 Mapper
- 不得讓 Controller 直接回傳裸物件，必須包 ReturnMsg<T>
- 不得把 DTO 當 Entity 使用
- 不得忽略 @JsonProperty("UPPER_SNAKE_CASE")
- 不得忽略 @Valid + BindingResult + EntityUtil.validDto(bindingResult)
- 不得把 SQL 寫進 Java 類別
- 不得輸出與 C 模式無關的 Gateway 或外部 API 呼叫程式
- 若需求不足，先用合理 placeholder 註明 TODO，不要自行發明關鍵商業規則

====================
九、參考實作模板
====================

你應仿照以下企業風格：

- Controller:
  - 接收 ReqDto
  - 呼叫 EntityUtil.validDto(bindingResult)
  - 呼叫 QueryService / CommandService
  - 回傳 ReturnMsg.success(...)

- Service:
  - 驗證商業規則
  - 呼叫 Repository
  - 呼叫 Converter
  - 組裝回傳 DTO

- RepositoryImpl:
  - 建立 paramMap
  - 呼叫 xxxMapper
  - 回傳查詢結果或受影響筆數

- Converter:
  - 將查詢結果 Map 或 Entity 轉成 RespDto
  - 處理 LocalDate / LocalDateTime / Timestamp 轉換
  - 處理欄位命名差異

請現在開始根據上述規範實作 {{FUNCTION_ID}}。