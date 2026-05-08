# 社群媒體平台

玉山銀行 [新進Java] 後端工程師實作題

---

## 技術架構

| 層級 | 技術 |
|------|------|
| 前端 | Vue 3 + Vue Router + Axios + Vite |
| 後端 | Spring Boot 3 + Spring Session + JavaMailSender |
| 資料庫 | MySQL 8（全部透過 Stored Procedure 存取） |
| 建置工具 | Gradle |
| 密碼加密 | BCrypt (salt + hash) |

---

## 功能

- 註冊：手機號碼 + Email + 密碼（BCrypt 加密儲存）
- 登入：手機號碼 + 密碼 → 寄送 OTP 至 Email → 驗證後建立 Session
- 發文：新增、列出所有發文、編輯、刪除（僅限本人）
- 留言：對發文新增留言
- 安全防護：SQL Injection（Stored Procedure 參數化）、XSS（Filter + 內容 Sanitize）

---

## 專案結構

```
bank_exam/
├── demo/                   # Spring Boot 後端
│   ├── src/main/java/bank_exam/demo/
│   │   ├── controller/     # 展示層
│   │   ├── service/        # 業務層
│   │   ├── dao/            # 資料層
│   │   └── constants/      # 共用層
│   ├── DB/
│   │   ├── DDL.sql         # 建表語法
│   │   ├── DML.sql         # 測試資料
│   │   └── StoredProcedures.sql
│   └── src/main/resources/
│       └── application.properties
└── frontend/               # Vue 3 前端
    └── src/
        ├── views/
        ├── router/
        └── api/
```

---

## 環境需求

- Java 17+
- Node.js 18+
- MySQL 8

---

## 啟動步驟

### 1. 資料庫

在 MySQL 依序執行：

```sql
-- 建立資料表
source demo/DB/DDL.sql

-- 建立 Stored Procedures
source demo/DB/StoredProcedures.sql

-- 匯入測試資料（選用）
source demo/DB/DML.sql
```

### 2. 後端設定

編輯 `demo/src/main/resources/application.properties`，填入以下設定：

```properties
spring.datasource.username=你的MySQL帳號
spring.datasource.password=你的MySQL密碼

spring.mail.username=你的Gmail帳號
spring.mail.password=Gmail應用程式密碼（16位數）
```

> Gmail 應用程式密碼申請：https://myaccount.google.com/apppasswords（需先開啟兩步驟驗證）

### 3. 啟動後端

```bash
cd demo
./gradlew bootRun
```

後端運行於 `http://localhost:8080`

### 4. 啟動前端

```bash
cd frontend
npm install
npm run dev
```

前端運行於 `http://localhost:5173`

---

## 主要 API

| 方法 | 路徑 | 說明 | 需登入 |
|------|------|------|--------|
| POST | /api/users/register | 註冊 | ✗ |
| POST | /api/users/login | 登入（取得OTP） | ✗ |
| POST | /api/users/verify-otp | OTP 驗證 | ✗ |
| POST | /api/users/logout | 登出 | ✓ |
| GET  | /api/posts | 取得所有發文 | ✗ |
| POST | /api/posts | 新增發文 | ✓ |
| PUT  | /api/posts/{id} | 編輯發文 | ✓ |
| DELETE | /api/posts/{id} | 刪除發文 | ✓ |
| GET  | /api/posts/{id}/comments | 取得留言 | ✗ |
| POST | /api/posts/{id}/comments | 新增留言 | ✓ |

---

## 測試帳號

DML.sql 已內建兩組測試帳號，密碼皆為 `Password123`：

| 手機號碼 | Email |
|---------|-------|
| 0912345678 | alice@example.com |
| 0923456789 | bob@example.com |

| 0987654321 | aass7788000@gmail.com | 密碼:12345678 |
