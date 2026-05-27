# 資料庫結構說明

本專案目前由三個業務資料表與兩個認證授權資料表組成，schema 透過 Flyway migration 管理。

## 1. Migration 一覽

1. [src/main/resources/db/migration/V1__init_policy_application.sql](../src/main/resources/db/migration/V1__init_policy_application.sql)
2. [src/main/resources/db/migration/V2__add_application_review_columns.sql](../src/main/resources/db/migration/V2__add_application_review_columns.sql)
3. [src/main/resources/db/migration/V3__add_auth_tables.sql](../src/main/resources/db/migration/V3__add_auth_tables.sql)

## 2. ER 關係

```text
product (1) ─────< policy_application (1) ───── (1) insured_person
app_user (1) ───< user_role
```

說明：

1. 一個商品可被多筆投保申請引用
2. 一筆投保申請對應一筆被保險人資料
3. 一個使用者可對應多個角色

## 3. 資料表摘要

### 3.1 product

商品主檔，保存前端下拉選單與商規判斷所需資訊。

主要欄位：

1. `product_code`
2. `product_name`
3. `min_age`
4. `max_age`
5. `min_sum_insured`
6. `max_sum_insured`

### 3.2 policy_application

投保申請主檔，保存投保人、商品、保額、狀態與審核資訊。

主要欄位：

1. `application_id`
2. `applicant_id_no`
3. `applicant_name`
4. `applicant_gender`
5. `applicant_birthdate`
6. `relationship_to_insured`
7. `product_code`
8. `sum_insured`
9. `annual_premium`
10. `contact_phone`
11. `application_status`
12. `submission_time`
13. `created_by`
14. `review_time`
15. `reviewed_by`
16. `rejection_reason`

### 3.3 insured_person

被保險人資料表，與投保申請一對一。

主要欄位：

1. `application_id`
2. `insured_id_no`
3. `insured_name`
4. `insured_gender`
5. `insured_birthdate`

### 3.4 app_user

登入使用者主檔。

主要欄位：

1. `id`
2. `username`
3. `password_hash`
4. `display_name`
5. `enabled`
6. `created_at`

### 3.5 user_role

使用者角色對照表。

主要欄位：

1. `user_id`
2. `role_name`
3. `created_at`

目前角色代碼：

1. `APPLICANT`
2. `REVIEWER`

## 4. 關鍵約束

1. `policy_application.application_id` 為主鍵
2. `insured_person.application_id` 連到 `policy_application.application_id`
3. `policy_application.product_code` 連到 `product.product_code`
4. `app_user.username` 為唯一鍵
5. `user_role` 以 `user_id + role_name` 形成角色唯一性

## 5. 常用查詢範例

### 5.1 查詢含商品與被保險人的投保申請

```sql
SELECT pa.application_id,
       pa.applicant_name,
       pa.application_status,
       pa.created_by,
       ip.insured_name,
       p.product_name
FROM policy_application pa
JOIN insured_person ip ON ip.application_id = pa.application_id
JOIN product p ON p.product_code = pa.product_code
ORDER BY pa.submission_time DESC;
```

### 5.2 查詢使用者角色

```sql
SELECT u.username,
       u.display_name,
    r.role_name
FROM app_user u
JOIN user_role r ON r.user_id = u.id
ORDER BY u.username, r.role_name;
```

### 5.3 查詢待審案件與審核人員

```sql
SELECT application_id,
       applicant_name,
       application_status,
       reviewed_by,
       review_time
FROM policy_application
WHERE application_status = 'PENDING'
ORDER BY submission_time DESC;
```

## 6. 設計備註

1. `created_by` 與 `reviewed_by` 目前存放登入使用者名稱，來源為 JWT principal
2. 修改流程的「先查詢再帶入修改」是前端操作限制，不是額外資料表或 proof token 設計
3. 整合測試使用 Testcontainers MySQL，會自動套用所有 migration