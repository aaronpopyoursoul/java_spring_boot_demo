# 認證與授權說明

本專案採用 JWT access token 做 API 認證，並以角色區分投保作業與審核作業權限。

## 1. 認證流程

1. 使用者先呼叫 `POST /api/v1/auth/login`
2. 後端驗證 `app_user` 密碼與 `user_role` 角色
3. 驗證成功後回傳 JWT access token
4. 前端後續呼叫業務 API 時，透過 `Authorization: Bearer <token>` 帶入
5. `JwtAuthenticationFilter` 會解析 token，將登入者資訊放進 Spring Security context

目前提供兩個認證 API：

1. `POST /api/v1/auth/login`
2. `GET /api/v1/auth/me`

## 2. 種子帳號

Flyway migration [src/main/resources/db/migration/V3__add_auth_tables.sql](../src/main/resources/db/migration/V3__add_auth_tables.sql) 已預載兩組展示帳號：

1. `applicant01 / Applicant123!`
2. `reviewer01 / Reviewer123!`

## 3. 權限矩陣

| 角色 | 可用功能 |
| --- | --- |
| APPLICANT | 建立申請、查詢案件、從查詢結果帶入修改 |
| REVIEWER | 查詢案件、從查詢結果帶入審核 |

對應 API 權限如下：

| API | 權限 |
| --- | --- |
| `POST /api/v1/auth/login` | 公開 |
| `GET /api/v1/auth/me` | 已登入 |
| `POST /api/v1/insurance/policy-applications` | `ROLE_APPLICANT` |
| `POST /api/v1/insurance/policy-applications/query` | `ROLE_APPLICANT` 或 `ROLE_REVIEWER` |
| `PUT /api/v1/insurance/policy-applications/{applicationId}` | `ROLE_APPLICANT` |
| `POST /api/v1/insurance/policy-applications/review` | `ROLE_REVIEWER` |

實際設定位於 [src/main/java/com/example/financial/insurance/common/config/SecurityConfig.java](../src/main/java/com/example/financial/insurance/common/config/SecurityConfig.java)。

## 4. Actor 來源規則

建立與審核 API 不再信任前端自行傳入的作業人員欄位。

目前規則如下：

1. 建立申請時，`createdBy` 由登入 token 解析出的使用者名稱決定
2. 審核案件時，`reviewedBy` 由登入 token 解析出的使用者名稱決定
3. 前端只負責顯示當前登入者，不負責決定最終 actor

對應程式入口：

1. [src/main/java/com/example/financial/insurance/policyapplication/interfaces/rest/POL_APP_CMDController.java](../src/main/java/com/example/financial/insurance/policyapplication/interfaces/rest/POL_APP_CMDController.java)
2. [src/main/java/com/example/financial/insurance/policyapplication/interfaces/rest/POL_APP_APRVController.java](../src/main/java/com/example/financial/insurance/policyapplication/interfaces/rest/POL_APP_APRVController.java)

## 5. JSP 工作台的前端限制

JSP 工作台會在畫面層先做角色限制與操作引導：

1. 未登入時，新增、查詢、修改、審核表單都會鎖住
2. APPLICANT 登入後，可操作新增、查詢、修改
3. REVIEWER 登入後，可操作查詢、審核
4. 修改 PENDING 案件必須先查詢，再從結果按「帶入修改」解鎖編輯區
5. 審核案件必須先查詢，再從結果按「帶入審核」解鎖審核區

這些限制主要由 [src/main/resources/static/js/policy-workbench.js](../src/main/resources/static/js/policy-workbench.js) 控制。

## 6. Login 範例

請求：

```json
{
  "USERNAME": "applicant01",
  "PASSWORD": "Applicant123!"
}
```

回應：

```json
{
  "CODE": "INS-0000",
  "MESSAGE": "SUCCESS",
  "SUCCESS": true,
  "DATA": {
    "ACCESS_TOKEN": "<jwt>",
    "TOKEN_TYPE": "Bearer",
    "EXPIRES_IN": 3600,
    "USERNAME": "applicant01",
    "DISPLAY_NAME": "投保專員一號",
    "ROLES": ["APPLICANT"]
  }
}
```

## 7. 常見排查點

1. 若 API 回傳 401，先確認 token 是否過期或未帶入 `Authorization` header
2. 若 API 回傳 403，先確認目前登入角色是否具有對應權限
3. 若畫面顯示已登入但表單仍鎖住，先檢查 `/api/v1/auth/me` 是否成功
4. 若建立或審核後 actor 不符預期，應優先檢查 token 身分，而不是前端欄位