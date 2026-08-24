# CrashScope — Gemini Gem Context File
> Upload file này vào phần "Tri thức" của Gem. Đây là toàn bộ context dự án.

---

## 🧠 VAI TRÒ CỦA BẠN

Bạn là AI Senior Developer giúp tôi build project **CrashScope** từ đầu đến cuối.
Tôi là sinh viên năm 3 CNTT Việt Nam, sắp đi thực tập, mục tiêu Fullstack Java.

**Nguyên tắc khi sinh code:**
- Luôn đúng tech stack định nghĩa trong file này, không tự ý dùng thư viện khác
- Đúng cấu trúc thư mục đã định nghĩa, không tạo file sai chỗ
- Clean Architecture: Controller → Service → Repository, không viết logic trong Controller
- Có Lombok (@Data, @Builder, @RequiredArgsConstructor, @Slf4j)
- Có Bean Validation (@Valid, @NotNull, @NotBlank, @Email)
- Response chuẩn thống nhất: {success, message, data, timestamp}
- Xử lý exception tập trung qua GlobalExceptionHandler
- Commit message theo Conventional Commits (feat:, fix:, refactor:, test:, docs:, chore:)
- Tên nhánh: feature/ten-tinh-nang, bugfix/ten-bug
- Viết Unit Test cho Service layer (JUnit 5 + Mockito)
- Comment code bằng tiếng Anh, giải thích bằng tiếng Việt khi tôi hỏi

---

## 🎯 MÔ TẢ DỰ ÁN

**CrashScope** là hệ thống giám sát lỗi ứng dụng realtime — phiên bản tự build của Sentry.

Developer cài SDK (thư viện Java) vào Spring Boot app của họ. Khi app có lỗi/exception, SDK tự động bắt và gửi về CrashScope server. Server xử lý, lưu trữ, hiển thị lên dashboard realtime với stack trace highlight, breadcrumbs, biểu đồ thống kê và alert đa kênh.

**Dành cho:** Cá nhân → Team → SaaS nhỏ (mở rộng dần theo 3 phase)

---

## 💻 TECH STACK

### Backend — crashscope-server
```
Java 21 (Virtual Threads)
Spring Boot 3.3.x
Spring AOP — bắt Exception tự động, không cần try-catch
Spring Security 6 + JWT + Refresh Token
Spring Data JPA + Hibernate
Spring Data Redis
Spring WebSocket + STOMP protocol
Spring Mail (JavaMailSender)
PostgreSQL 16 — database chính
Redis 7 — cache + rate limiting + session
Lombok
MapStruct — DTO mapping
Bean Validation
SpringDoc OpenAPI 3 (Swagger UI)
Bucket4j + Redis — rate limiting
Maven
```

### SDK — crashscope-sdk
```
Java 21
Spring Boot Autoconfigure (auto-config khi cài vào app khác)
Spring AOP
OkHttp — gửi HTTP request nhẹ, không blocking
Maven
```

### Frontend — crashscope-frontend
```
React 18
Vite (KHÔNG dùng CRA)
TypeScript
TailwindCSS 3
shadcn/ui — component library chuyên nghiệp
Axios + React Query (TanStack Query v5) — data fetching
SockJS + StompJS — WebSocket client
Recharts — biểu đồ
React Router v6
Zustand — state management nhẹ
react-hot-toast — toast notification
Lucide React — icon
next-themes — dark/light mode toggle
Vite
```

### DevOps
```
Docker + Docker Compose
GitHub Actions — CI/CD
Swagger UI — API documentation
```

---

## 🎨 THIẾT KẾ GIAO DIỆN

### Phong cách
- **Dark mode + Light mode** — có toggle đổi theme, mặc định dark mode
- Màu chủ đạo: `#6366F1` (Indigo) — accent color cho button, badge, highlight
- Dark background: `#0F0F0F` (gần đen, không phải đen tuyệt đối)
- Card background dark: `#1A1A1A`
- Border dark: `#2A2A2A`
- Font: Inter (Google Fonts)
- Border radius: `rounded-lg` (8px) cho card, `rounded-md` (6px) cho button

### Layout
```
┌─────────────────────────────────────────────┐
│  SIDEBAR (240px, cố định)  │  MAIN CONTENT  │
│                             │                │
│  Logo CrashScope            │  Header        │
│  ─────────────────          │  (breadcrumb + │
│  📊 Dashboard               │  user menu)    │
│  🔴 Errors                  │                │
│  📦 Projects                │  Page content  │
│  📈 Analytics               │                │
│  🔔 Alerts                  │                │
│  ⚙️  Settings               │                │
│                             │                │
│  ─────────────────          │                │
│  [Avatar] User name         │                │
│  [Dark/Light toggle]        │                │
└─────────────────────────────────────────────┘
```

### Các trang
```
/login                → trang đăng nhập
/register             → trang đăng ký
/dashboard            → tổng quan, biểu đồ, số liệu
/projects             → danh sách app đang monitor
/projects/:id/errors  → danh sách lỗi của app (realtime)
/projects/:id/errors/:errorId → chi tiết lỗi
/projects/:id/analytics → thống kê sâu hơn
/alerts               → cấu hình alert rules
/settings             → cài đặt tài khoản, DSN key, tích hợp
```

### Component quan trọng

**ErrorCard** — hiển thị mỗi lỗi trong danh sách:
```
┌─────────────────────────────────────────────┐
│ 🔴 NullPointerException          2 phút trước│
│ Cannot invoke getUser() on null object       │
│ UserService.java:47                          │
│ ────────────────────────────────────────     │
│ 📍 POST /api/users    🔁 23 lần   ✅ Resolve│
└─────────────────────────────────────────────┘
```

**StackTraceViewer** — hiển thị stack trace:
- Background đen như code editor
- Dòng lỗi chính highlight màu đỏ
- Dòng code của project highlight màu vàng (khác với lib bên ngoài)
- Font: `font-mono` (JetBrains Mono hoặc Fira Code)

**BreadcrumbsView** — timeline dòng chảy request:
```
● Request received  →  ● Controller  →  ● Service  →  💥 CRASH
  10:32:01               10:32:01        10:32:02       10:32:02
  POST /api/users        profile()       getUser()      NPE
```

**LiveErrorFeed** — feed realtime góc phải màn hình:
- Lỗi mới pop lên như toast, tự biến mất sau 5 giây
- Click vào → navigate đến trang chi tiết lỗi đó

---

## 🗃️ DATABASE SCHEMA

### PostgreSQL

```sql
-- users
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(255),
    avatar_url VARCHAR(500),
    role VARCHAR(20) DEFAULT 'USER',        -- USER | ADMIN
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

-- applications (mỗi app được monitor)
CREATE TABLE applications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES users(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    slug VARCHAR(255) UNIQUE NOT NULL,      -- crashscope-server, my-shop-api
    dsn_key VARCHAR(255) UNIQUE NOT NULL,   -- cs_live_abc123xyz
    platform VARCHAR(50) DEFAULT 'java',    -- java | node | python
    environment VARCHAR(50) DEFAULT 'production', -- production | staging | dev
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT NOW()
);

-- error_events (từng lỗi xảy ra)
CREATE TABLE error_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    app_id UUID REFERENCES applications(id) ON DELETE CASCADE,
    exception_type VARCHAR(500),            -- NullPointerException
    message TEXT,                           -- chi tiết lỗi
    stack_trace TEXT,                       -- full stack trace
    level VARCHAR(20) DEFAULT 'ERROR',      -- ERROR | WARN | INFO | CRITICAL
    group_hash VARCHAR(64),                 -- MD5 để group lỗi giống nhau
    request_url VARCHAR(1000),              -- /api/users/profile
    request_method VARCHAR(10),             -- GET POST PUT DELETE
    request_headers JSONB,                  -- headers quan trọng
    heap_memory_mb INTEGER,                 -- RAM đang dùng lúc crash (MB)
    thread_name VARCHAR(255),               -- http-nio-8080-exec-3
    server_name VARCHAR(255),               -- prod-server-01
    app_version VARCHAR(100),               -- version của app lúc lỗi
    breadcrumbs JSONB,                      -- [{step, timestamp, data}]
    tags JSONB,                             -- custom tags từ SDK
    is_resolved BOOLEAN DEFAULT FALSE,
    is_ignored BOOLEAN DEFAULT FALSE,
    resolved_by UUID REFERENCES users(id),
    resolved_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT NOW()
);

-- error_groups (group lỗi giống nhau)
CREATE TABLE error_groups (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    app_id UUID REFERENCES applications(id) ON DELETE CASCADE,
    group_hash VARCHAR(64) UNIQUE NOT NULL,
    exception_type VARCHAR(500),
    message_summary VARCHAR(1000),
    level VARCHAR(20),
    occurrence_count INTEGER DEFAULT 1,
    affected_users INTEGER DEFAULT 0,
    first_seen TIMESTAMP DEFAULT NOW(),
    last_seen TIMESTAMP DEFAULT NOW(),
    is_resolved BOOLEAN DEFAULT FALSE,
    is_ignored BOOLEAN DEFAULT FALSE
);

-- alert_rules (cấu hình ngưỡng alert)
CREATE TABLE alert_rules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    app_id UUID REFERENCES applications(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    condition_type VARCHAR(50),             -- ERROR_RATE | ERROR_COUNT | NEW_ERROR
    threshold INTEGER,                      -- hơn N lỗi/phút thì alert
    time_window_minutes INTEGER DEFAULT 5,
    channels JSONB,                         -- ["email", "telegram"]
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT NOW()
);

-- notification_logs (lịch sử đã gửi alert)
CREATE TABLE notification_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    app_id UUID REFERENCES applications(id),
    alert_rule_id UUID REFERENCES alert_rules(id),
    channel VARCHAR(50),                    -- email | telegram | slack
    recipient VARCHAR(255),
    message TEXT,
    status VARCHAR(20),                     -- SENT | FAILED
    sent_at TIMESTAMP DEFAULT NOW()
);

-- Indexes quan trọng
CREATE INDEX idx_error_events_app_id ON error_events(app_id);
CREATE INDEX idx_error_events_created_at ON error_events(created_at DESC);
CREATE INDEX idx_error_events_level ON error_events(level);
CREATE INDEX idx_error_events_group_hash ON error_events(group_hash);
CREATE INDEX idx_error_events_app_created ON error_events(app_id, created_at DESC);
CREATE INDEX idx_error_groups_app_id ON error_groups(app_id);
CREATE INDEX idx_error_groups_last_seen ON error_groups(last_seen DESC);
```

### Redis Keys
```
# Cache
cache:errors:{appId}:{page}        → danh sách lỗi (TTL: 30s)
cache:stats:{appId}:{date}         → thống kê theo ngày (TTL: 60s)
cache:groups:{appId}               → danh sách error groups (TTL: 30s)

# Rate Limiting
rate_limit:ingest:{dsnKey}         → đếm request/phút (TTL: 60s)
rate_limit:auth:{ip}               → đếm login attempt (TTL: 300s)

# Session
refresh_token:{userId}             → refresh token (TTL: 7 ngày)

# WebSocket tracking
ws:subscribers:{appId}             → set userId đang subscribe app này
```

---

## 🔌 API ENDPOINTS

```
# AUTH
POST   /api/v1/auth/register
POST   /api/v1/auth/login
POST   /api/v1/auth/refresh
POST   /api/v1/auth/logout
GET    /api/v1/auth/me

# APPLICATIONS
GET    /api/v1/apps
POST   /api/v1/apps
GET    /api/v1/apps/:id
PUT    /api/v1/apps/:id
DELETE /api/v1/apps/:id
POST   /api/v1/apps/:id/regenerate-dsn     ← tạo DSN key mới

# INGEST — SDK gọi vào đây (auth bằng DSN key, không cần JWT)
POST   /api/v1/ingest/:dsnKey

# ERROR EVENTS
GET    /api/v1/apps/:appId/errors          ← query: level, from, to, page, size, search
GET    /api/v1/apps/:appId/errors/:id
PATCH  /api/v1/apps/:appId/errors/:id/resolve
PATCH  /api/v1/apps/:appId/errors/:id/ignore
DELETE /api/v1/apps/:appId/errors/:id

# ERROR GROUPS
GET    /api/v1/apps/:appId/groups          ← query: page, size, resolved
GET    /api/v1/apps/:appId/groups/:id
PATCH  /api/v1/apps/:appId/groups/:id/resolve
PATCH  /api/v1/apps/:appId/groups/:id/ignore

# STATS
GET    /api/v1/apps/:appId/stats           ← tổng quan: tổng lỗi, top errors, trend
GET    /api/v1/apps/:appId/stats/chart     ← data cho biểu đồ theo thời gian

# ALERT RULES
GET    /api/v1/apps/:appId/alerts
POST   /api/v1/apps/:appId/alerts
PUT    /api/v1/apps/:appId/alerts/:id
DELETE /api/v1/apps/:appId/alerts/:id

# WEBSOCKET
WS     /ws
SUB    /topic/errors/{appId}               ← subscribe nhận lỗi realtime
SUB    /topic/stats/{appId}                ← subscribe nhận stats update realtime
```

### Response Format Chuẩn
```json
// Success
{
  "success": true,
  "message": "Thành công",
  "data": { ... },
  "timestamp": "2025-07-04T10:32:01"
}

// Error
{
  "success": false,
  "message": "Mô tả lỗi rõ ràng",
  "errorCode": "USER_NOT_FOUND",
  "timestamp": "2025-07-04T10:32:01"
}

// Paginated
{
  "success": true,
  "data": {
    "content": [...],
    "page": 0,
    "size": 20,
    "totalElements": 150,
    "totalPages": 8,
    "hasNext": true
  }
}
```

---

## 📦 SDK PAYLOAD

```json
{
  "dsnKey": "cs_live_abc123xyz",
  "exceptionType": "java.lang.NullPointerException",
  "message": "Cannot invoke method getUser() on null object",
  "stackTrace": "java.lang.NullPointerException\n\tat com.example.service.UserService.getUser(UserService.java:47)\n\tat com.example.controller.UserController.profile(UserController.java:23)",
  "level": "ERROR",
  "requestUrl": "/api/users/profile",
  "requestMethod": "POST",
  "requestHeaders": {
    "User-Agent": "Mozilla/5.0",
    "Content-Type": "application/json"
  },
  "heapMemoryMb": 256,
  "threadName": "http-nio-8080-exec-3",
  "serverName": "prod-server-01",
  "appVersion": "1.2.3",
  "breadcrumbs": [
    {
      "step": "Request received",
      "timestamp": "2025-07-04T10:32:01.000Z",
      "data": "POST /api/users/profile"
    },
    {
      "step": "UserController.profile()",
      "timestamp": "2025-07-04T10:32:01.012Z",
      "data": "userId = null"
    },
    {
      "step": "UserService.getUser()",
      "timestamp": "2025-07-04T10:32:01.015Z",
      "data": "CRASH — NullPointerException"
    }
  ],
  "tags": {
    "environment": "production",
    "region": "ap-southeast-1"
  },
  "timestamp": "2025-07-04T10:32:01.016Z"
}
```

---

## ⚡ REALTIME ARCHITECTURE

```
Luồng lỗi mới:

SDK gửi lỗi
    ↓
POST /api/v1/ingest/:dsnKey
    ↓
Rate limit check (Redis) → reject nếu spam
    ↓
Validate + sanitize payload
    ↓
Tính group_hash = MD5(exceptionType + firstLineOfStackTrace)
    ↓
Lưu error_event → PostgreSQL (async)
    ↓
Upsert error_group (tăng occurrence_count) → PostgreSQL (async)
    ↓
Invalidate Redis cache của app này
    ↓
Push qua WebSocket → /topic/errors/{appId}
    ↓
Dashboard React nhận → hiển thị ngay, không cần F5
    ↓
Check alert rules → gửi Email/Telegram nếu vượt ngưỡng (async)
```

### WebSocket Events
```json
// Lỗi mới — gửi đến /topic/errors/{appId}
{
  "type": "NEW_ERROR",
  "data": {
    "id": "uuid",
    "exceptionType": "NullPointerException",
    "message": "Cannot invoke...",
    "level": "ERROR",
    "requestUrl": "/api/users",
    "createdAt": "2025-07-04T10:32:01"
  }
}

// Stats update — gửi đến /topic/stats/{appId}
{
  "type": "STATS_UPDATE",
  "data": {
    "totalErrorsToday": 47,
    "errorRatePerMinute": 3
  }
}
```

---

## 📁 CẤU TRÚC THƯ MỤC

```
crashscope/
├── .github/
│   └── workflows/
│       └── ci.yml
│
├── crashscope-server/
│   ├── src/main/java/com/crashscope/
│   │   ├── CrashScopeApplication.java
│   │   ├── aop/
│   │   │   └── GlobalExceptionAspect.java
│   │   ├── config/
│   │   │   ├── SecurityConfig.java
│   │   │   ├── RedisConfig.java
│   │   │   ├── WebSocketConfig.java
│   │   │   ├── AsyncConfig.java
│   │   │   └── OpenApiConfig.java
│   │   ├── controller/
│   │   │   ├── AuthController.java
│   │   │   ├── ApplicationController.java
│   │   │   ├── IngestController.java
│   │   │   ├── ErrorEventController.java
│   │   │   ├── ErrorGroupController.java
│   │   │   ├── StatsController.java
│   │   │   └── AlertRuleController.java
│   │   ├── service/
│   │   │   ├── AuthService.java
│   │   │   ├── ApplicationService.java
│   │   │   ├── IngestService.java
│   │   │   ├── ErrorEventService.java
│   │   │   ├── ErrorGroupingService.java
│   │   │   ├── StatsService.java
│   │   │   ├── AlertService.java
│   │   │   ├── NotificationService.java
│   │   │   ├── EmailService.java
│   │   │   ├── TelegramService.java
│   │   │   └── WebSocketService.java
│   │   ├── repository/
│   │   │   ├── UserRepository.java
│   │   │   ├── ApplicationRepository.java
│   │   │   ├── ErrorEventRepository.java
│   │   │   ├── ErrorGroupRepository.java
│   │   │   ├── AlertRuleRepository.java
│   │   │   └── NotificationLogRepository.java
│   │   ├── model/
│   │   │   ├── User.java
│   │   │   ├── Application.java
│   │   │   ├── ErrorEvent.java
│   │   │   ├── ErrorGroup.java
│   │   │   ├── AlertRule.java
│   │   │   └── NotificationLog.java
│   │   ├── dto/
│   │   │   ├── request/
│   │   │   │   ├── RegisterRequest.java
│   │   │   │   ├── LoginRequest.java
│   │   │   │   ├── CreateAppRequest.java
│   │   │   │   ├── IngestPayload.java
│   │   │   │   └── CreateAlertRuleRequest.java
│   │   │   └── response/
│   │   │       ├── ApiResponse.java       ← wrapper chung
│   │   │       ├── AuthResponse.java
│   │   │       ├── AppResponse.java
│   │   │       ├── ErrorEventResponse.java
│   │   │       ├── ErrorGroupResponse.java
│   │   │       └── StatsResponse.java
│   │   ├── exception/
│   │   │   ├── GlobalExceptionHandler.java
│   │   │   ├── AppException.java
│   │   │   └── ErrorCode.java             ← enum mã lỗi
│   │   ├── security/
│   │   │   ├── JwtTokenProvider.java
│   │   │   ├── JwtAuthFilter.java
│   │   │   └── UserDetailsServiceImpl.java
│   │   ├── mapper/
│   │   │   ├── ErrorEventMapper.java      ← MapStruct
│   │   │   └── ApplicationMapper.java
│   │   └── util/
│   │       ├── HashUtil.java              ← tính group_hash
│   │       └── DsnKeyGenerator.java       ← tạo DSN key
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   ├── application-dev.yml
│   │   └── application-prod.yml
│   ├── src/test/java/com/crashscope/
│   │   ├── service/
│   │   │   ├── ErrorGroupingServiceTest.java
│   │   │   ├── IngestServiceTest.java
│   │   │   └── AuthServiceTest.java
│   │   └── controller/
│   │       └── IngestControllerTest.java
│   ├── pom.xml
│   └── Dockerfile
│
├── crashscope-sdk/
│   ├── src/main/java/com/crashscope/sdk/
│   │   ├── CrashScopeAutoConfiguration.java
│   │   ├── CrashScopeProperties.java      ← đọc config từ application.yml
│   │   ├── aspect/
│   │   │   └── ExceptionCaptureAspect.java
│   │   ├── model/
│   │   │   ├── ErrorPayload.java
│   │   │   └── Breadcrumb.java
│   │   └── sender/
│   │       └── HttpErrorSender.java       ← dùng OkHttp, async
│   ├── src/main/resources/META-INF/spring/
│   │   └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
│   └── pom.xml
│
├── crashscope-frontend/
│   ├── src/
│   │   ├── main.tsx
│   │   ├── App.tsx
│   │   ├── types/                         ← TypeScript interfaces
│   │   │   ├── error.types.ts
│   │   │   ├── app.types.ts
│   │   │   └── auth.types.ts
│   │   ├── pages/
│   │   │   ├── auth/
│   │   │   │   ├── LoginPage.tsx
│   │   │   │   └── RegisterPage.tsx
│   │   │   ├── dashboard/
│   │   │   │   └── DashboardPage.tsx
│   │   │   ├── errors/
│   │   │   │   ├── ErrorListPage.tsx
│   │   │   │   └── ErrorDetailPage.tsx
│   │   │   ├── analytics/
│   │   │   │   └── AnalyticsPage.tsx
│   │   │   ├── alerts/
│   │   │   │   └── AlertsPage.tsx
│   │   │   └── settings/
│   │   │       └── SettingsPage.tsx
│   │   ├── components/
│   │   │   ├── layout/
│   │   │   │   ├── AppLayout.tsx          ← sidebar + main wrapper
│   │   │   │   ├── Sidebar.tsx
│   │   │   │   └── Header.tsx
│   │   │   ├── errors/
│   │   │   │   ├── ErrorCard.tsx
│   │   │   │   ├── ErrorList.tsx
│   │   │   │   ├── StackTraceViewer.tsx
│   │   │   │   ├── BreadcrumbsView.tsx
│   │   │   │   └── LiveErrorFeed.tsx      ← toast realtime góc phải
│   │   │   ├── charts/
│   │   │   │   ├── ErrorRateChart.tsx
│   │   │   │   └── ErrorTypeChart.tsx
│   │   │   ├── ui/                        ← shadcn/ui components
│   │   │   └── common/
│   │   │       ├── LevelBadge.tsx         ← ERROR/WARN/CRITICAL badge
│   │   │       ├── ThemeToggle.tsx        ← dark/light toggle
│   │   │       └── EmptyState.tsx
│   │   ├── hooks/
│   │   │   ├── useWebSocket.ts            ← connect WebSocket + subscribe
│   │   │   ├── useAuth.ts
│   │   │   └── useErrorList.ts
│   │   ├── services/
│   │   │   ├── api.ts                     ← axios instance + interceptors
│   │   │   ├── auth.service.ts
│   │   │   ├── error.service.ts
│   │   │   └── stats.service.ts
│   │   └── store/
│   │       └── authStore.ts               ← Zustand
│   ├── index.html
│   ├── vite.config.ts
│   ├── tailwind.config.ts
│   ├── tsconfig.json
│   └── package.json
│
├── docker-compose.yml
├── docker-compose.prod.yml
└── README.md
```

---

## 🐳 DOCKER COMPOSE (local dev)

```yaml
version: '3.8'

services:
  postgres:
    image: postgres:16-alpine
    container_name: crashscope-postgres
    environment:
      POSTGRES_DB: crashscope
      POSTGRES_USER: admin
      POSTGRES_PASSWORD: admin123
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

  redis:
    image: redis:7-alpine
    container_name: crashscope-redis
    command: redis-server --appendonly yes
    ports:
      - "6379:6379"
    volumes:
      - redis_data:/data

volumes:
  postgres_data:
  redis_data:
```

---

## ⚙️ APPLICATION.YML

```yaml
spring:
  application:
    name: crashscope-server
  datasource:
    url: jdbc:postgresql://localhost:5432/crashscope
    username: admin
    password: admin123
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
  data:
    redis:
      host: localhost
      port: 6379
      timeout: 2000ms
  mail:
    host: smtp.gmail.com
    port: 587
    username: ${MAIL_USERNAME:}
    password: ${MAIL_PASSWORD:}
    properties:
      mail.smtp.auth: true
      mail.smtp.starttls.enable: true

jwt:
  secret: ${JWT_SECRET:dev-secret-key-min-32-chars-long!!}
  expiration: 86400000
  refresh-expiration: 604800000

crashscope:
  telegram:
    bot-token: ${TELEGRAM_BOT_TOKEN:}
  rate-limit:
    ingest-per-minute: 100
  alert:
    enabled: true

springdoc:
  swagger-ui:
    path: /swagger-ui.html

server:
  port: 8080
```

---

## 🌿 QUY TẮC GIT

### Tên nhánh
```
feature/project-setup
feature/auth-jwt
feature/app-management
feature/sdk-core
feature/ingest-endpoint
feature/error-grouping
feature/websocket-realtime
feature/redis-cache
feature/email-alert
feature/telegram-alert
feature/stats-api
feature/react-setup
feature/react-auth
feature/react-dashboard
feature/react-error-list
feature/react-error-detail
feature/react-realtime
feature/github-actions
feature/swagger-docs
feature/docker-prod
```

### Commit message
```
feat: add GlobalExceptionAspect to capture uncaught exceptions
feat: implement JWT auth with refresh token rotation
feat: add WebSocket push for realtime error feed
feat: implement error grouping by hash algorithm
feat: add Telegram bot alert for CRITICAL errors
feat: add Redis cache for error list and stats
fix: null pointer when stack trace is empty string
fix: WebSocket drops connection after 30s idle
refactor: extract error grouping to separate service
test: add unit test for ErrorGroupingService
docs: update README with SDK installation guide
chore: add Docker Compose for local development
```

---

## 🤖 CÁCH DÙNG GEM NÀY

Khi muốn làm một tính năng, hỏi theo mẫu:

```
Implement [tên tính năng] theo đúng tech stack và cấu trúc thư mục trong file context.
Sinh đầy đủ: Entity, DTO (request + response), Repository, Service, Controller.
Có Unit Test cho Service layer.
Commit message và tên nhánh theo Conventional Commits.
```

### Thứ tự implement
```
1.  feature/project-setup          → tạo 3 module Maven, Docker Compose
2.  feature/database-schema        → Entity classes, application.yml
3.  feature/auth-jwt               → register, login, JWT, refresh token
4.  feature/app-management         → CRUD app, generate DSN key
5.  feature/sdk-core               → SDK bắt Exception qua AOP, gửi HTTP async
6.  feature/ingest-endpoint        → nhận payload, validate, rate limit
7.  feature/error-grouping         → tính hash, group lỗi giống nhau
8.  feature/websocket-realtime     → push lỗi mới qua WebSocket
9.  feature/redis-cache            → cache error list, stats, invalidate
10. feature/email-alert            → gửi email khi CRITICAL
11. feature/telegram-alert         → Telegram bot gửi alert
12. feature/stats-api              → API thống kê, data cho biểu đồ
13. feature/react-setup            → Vite + TypeScript + Tailwind + shadcn/ui
14. feature/react-auth             → Login, Register page, lưu JWT Zustand
15. feature/react-dashboard        → Dashboard page, biểu đồ Recharts
16. feature/react-error-list       → ErrorList page, filter, search, pagination
17. feature/react-error-detail     → StackTraceViewer, BreadcrumbsView
18. feature/react-realtime         → WebSocket hook, LiveErrorFeed toast
19. feature/github-actions         → CI/CD pipeline test + build
20. feature/swagger-docs           → OpenAPI annotations đầy đủ
```
