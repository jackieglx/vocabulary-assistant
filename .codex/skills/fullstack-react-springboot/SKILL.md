---
name: fullstack-react-springboot
summary: 用于创建、扩展、重构、审查、调试、测试和部署 React + TypeScript 前端与 Java Spring Boot 后端组成的全栈项目，并支持可选的 MCP Server 集成。
description: 当 Codex 需要处理 React + TypeScript 与 Java Spring Boot 组成的全栈项目时使用。覆盖 Vite、React Router、TanStack Query、表单、认证、Spring MVC、Spring Security、JPA、数据库迁移、MCP Server、Docker Compose、CI/CD、测试和前后端联调。不要用于 React Native、Angular、Next.js 全栈项目或非 Java 后端，除非用户明确要求迁移到本技术栈。
---

# React + Spring Boot 全栈工程 Skill

## 目标

构建一个真实可运行、可验证、可维护的全栈系统，而不是只有静态页面、Mock 数据、空壳接口或看起来完成的 UI。

最终系统应尽量具备：

- React + TypeScript 前端；
- Spring Boot REST 后端；
- 明确且稳定的 API 契约；
- 合理的数据库持久化方案；
- 不提交 secret 的多环境配置；
- 前后端双重校验；
- 统一错误处理；
- 分层测试与真实联调；
- 可复现的本地启动方式；
- 实际执行过的 build、test 和 smoke test；
- 如项目需要 AI 工具调用，则提供结构化、可测试的 MCP Server。

优先保证正确性、可维护性、安全性和可验证性，不要为了快速生成大量代码而牺牲工程质量。

---

## 1. 总体执行规则

### 1.1 修改前先检查仓库

在创建或修改代码之前，必须：

1. 查看仓库目录结构；
2. 阅读根目录 `README.md`、相关 `AGENTS.md`、构建文件和配置文件；
3. 检查现有 Java、Spring Boot、Node、包管理器、React、TypeScript 和数据库版本；
4. 检查现有 Controller、DTO、Entity、Service、Repository、MCP Tool 和测试；
5. 检查启动脚本、Docker Compose、环境变量和 CI；
6. 识别项目已有的命名、异常、认证、日志和测试规范；
7. 优先复用现有架构，除非它明显错误或用户明确要求重构。

不要因为熟悉某个模板，就擅自用模板覆盖现有架构。

### 1.2 不要虚构事实

禁止：

- 虚构不存在的 API endpoint；
- 根据类名猜测端口；
- 根据前端需要擅自改变后端业务状态；
- 假设 Gateway 已经实现；
- 假设认证方式是 JWT；
- 假设 MCP transport、Tool 名称或 Schema；
- 声称测试通过却没有实际运行；
- 用 Mock 数据冒充真实联调。

必须以真实 Controller、DTO、配置、日志、脚本和测试结果为准。

### 1.3 按垂直业务切片实现

优先一次完成一个完整用户流程：

```text
用户操作
  -> React 页面或表单
  -> 类型安全的 API Client
  -> Spring Controller 或 MCP Tool
  -> Application Service
  -> Repository / Database
  -> Response 或 Error
  -> UI 成功、加载或失败状态
  -> 自动化测试
  -> 真实 smoke test
```

不要先生成所有页面、所有 Entity 或所有接口，然后留下大量未连接按钮、空实现和 Mock API。

### 1.4 控制改动范围

除非需求明确需要，不要擅自添加：

- Redux Toolkit；
- 微服务；
- Kafka；
- Redis；
- Kubernetes；
- GraphQL；
- WebSocket；
- 大型 UI 组件库；
- 复杂设计系统；
- 通用但暂时无用的抽象层；
- 外部 LLM 调用；
- 向量数据库。

优先使用最简单、能够满足当前需求的方案，并保留合理扩展点。

### 1.5 必须实际验证

完成任务后至少执行适用的命令：

```bash
# 前端
npm run lint
npm run typecheck
npm test
npm run build

# 后端
./mvnw test
./mvnw package
```

如果项目使用 Gradle，则运行对应的 Gradle Wrapper 命令。

涉及前后端联调时，还必须验证至少一条真实用户流程。

涉及 MCP 时，必须验证至少一次真实 MCP Client 到 MCP Server 的 Tool 调用。

---

## 2. 默认技术选择

优先遵循仓库已有技术栈。新项目默认可采用以下方案。

### 2.1 前端

- React；
- TypeScript；
- Vite；
- React Router；
- 原生 `fetch` 或项目已有 HTTP Client；
- TanStack Query：管理 server state；
- React Hook Form：处理中等或复杂表单；
- Zod：前端 schema validation；
- Vitest；
- React Testing Library；
- Playwright：关键端到端流程。

### 2.2 后端

- 与 Spring Boot 版本兼容的 Java LTS；
- Spring Boot；
- Maven Wrapper 或 Gradle Wrapper；
- Spring Web MVC；
- Bean Validation；
- Spring Data JPA；
- Flyway 或 Liquibase；
- Spring Security：仅在项目需要认证授权时；
- JUnit 5；
- Mockito；
- Spring Boot Test；
- Testcontainers。

### 2.3 MCP

仅当项目需要让 AI 客户端以工具方式调用后端能力时引入：

- Spring AI MCP Server；
- stdio：适合本地工具集成；
- Streamable HTTP：适合远程部署；
- 明确的 Tool 输入输出 DTO；
- 独立于 transport 的业务服务；
- MCP Client smoke test。

MCP Server 不等于 LLM 服务。若调用方已经是 ChatGPT、Codex、Claude 或其他 AI 客户端，服务端通常不需要再调用 LLM。

### 2.4 基础设施

- 小团队、个人项目、面试项目：一个仓库，`frontend/` 与 `backend/` 分开；
- Docker Compose 优先只管理本地依赖；
- 前端和后端生产环境分别构建；
- 生产环境优先通过 Gateway、BFF 或反向代理提供统一入口。

不要写死 `latest` 版本。优先使用仓库版本管理或当前官方兼容版本。

---

## 3. 推荐仓库结构

```text
project-root/
├── AGENTS.md
├── README.md
├── frontend/
├── backend/
├── docs/
│   ├── architecture.md
│   ├── api-contract.md
│   └── mcp-tools.md
├── compose.yaml
├── .env.example
├── .gitignore
└── .github/workflows/
```

开发阶段不要把 React 源码放进 Spring Boot 的 `src/main/resources/static`。

开发时通常分别运行：

```text
Vite dev server
Spring Boot application
Docker Compose dependencies
```

后端推荐按 feature 或 domain 组织：

```text
src/main/java/com/example/app/
├── Application.java
├── common/
│   ├── config/
│   ├── error/
│   └── security/
├── vocabulary/
├── review/
└── mcp/
```

不要默认按全局 layer 创建巨大的：

```text
controller/
service/
repository/
entity/
```

---

## 4. 开始编码前的分析流程

### 4.1 记录现有系统事实

至少确认：

- 用户可见业务流程；
- 前端已有页面；
- 后端真实 endpoint；
- Request 和 Response DTO；
- 错误响应格式；
- 认证方式；
- 用户角色；
- 数据库；
- 服务端口；
- Gateway 是否可用；
- MCP 是否存在；
- MCP transport；
- Tool 名称和 Schema；
- 本地启动命令；
- 环境变量；
- 测试命令；
- 当前已知失败项。

### 4.2 为每个业务切片定义契约

```text
用户目标：
前端 route：
前端页面或组件：
HTTP method：
API path：
MCP Tool：
Request body / Tool input：
Success response：
Error response：
Authorization rule：
Persistence change：
Frontend test：
Backend test：
MCP test：
Smoke test：
```

### 4.3 推荐实现顺序

1. 数据库 migration 或领域模型；
2. Repository；
3. Application Service 与业务规则；
4. DTO 与 Mapper；
5. Controller 与异常映射；
6. MCP Tool Adapter；
7. 后端测试；
8. 前端 TypeScript 类型；
9. API Client；
10. Query / Mutation hooks；
11. 页面、表单和组件；
12. 前端测试；
13. 真实联调；
14. README 与 `.env.example`。

---

## 5. React 项目结构

优先按 feature 组织：

```text
frontend/src/
├── app/
│   ├── router.tsx
│   ├── providers.tsx
│   └── App.tsx
├── features/
│   ├── auth/
│   ├── vocabulary/
│   └── review/
├── shared/
│   ├── api/
│   ├── components/
│   ├── hooks/
│   ├── lib/
│   └── types/
├── styles/
└── main.tsx
```

### 5.1 Page 与 Component

- Page 对应 route 或主要页面；
- Feature component 负责某个业务功能；
- Shared component 必须是跨业务、可复用的；
- 数据编排通常放在 page 或 feature 边界；
- 展示组件专注渲染和用户交互。

避免一个组件同时负责：

- routing；
- API fetching；
- 大型表单；
- Modal；
- 权限判断；
- 全部 UI；
- 复杂数据转换。

---

## 6. React 状态管理原则

### 6.1 Local UI State

例如：

- Modal 是否打开；
- 当前 tab；
- 临时输入；
- 展开或折叠；
- hover 状态。

优先使用：

```text
useState
useReducer
```

### 6.2 URL State

例如：

- 搜索关键词；
- 类型筛选；
- 排序；
- 页码；
- 当前资源 ID。

优先使用 route params 和 search params。

### 6.3 Server State

例如：

- 资源列表；
- 资源详情；
- 用户资料；
- 最近查询；
- 复习记录。

优先使用 TanStack Query 或项目已有 server-state 工具。

不要把 API 返回的数据重复复制到 Redux、Context 和多个 `useState` 中。

### 6.4 Form State

简单表单可以使用受控组件。

中等或复杂表单优先使用：

```text
React Hook Form
Zod
```

### 6.5 Cross-cutting Client State

例如：

- 当前登录用户的少量 UI 会话信息；
- theme；
- locale；
- 多步骤表单的本地进度。

根据复杂度使用 Context、`useReducer` 或 Redux Toolkit。

---

## 7. Redux Toolkit 使用规则

### 7.1 不作为默认依赖

不要在新 React 项目中默认安装 Redux Toolkit。

先判断是否真的存在复杂的全局 client state。

### 7.2 适合使用 Redux Toolkit 的情况

- 大量相互关联的跨页面 client state；
- 多个远距离组件频繁读写同一份本地状态；
- 多步骤流程跨 route 保存复杂草稿；
- 离线编辑与同步队列；
- 撤销 / 重做；
- 项目已有 Redux Toolkit 并形成统一规范。

### 7.3 不应该使用 Redux Toolkit 的情况

不要仅因为以下需求引入 Redux Toolkit：

- 获取资源列表；
- 获取详情；
- 缓存 API 数据；
- 一个 Modal；
- 一个表单；
- 一个页面的筛选条件。

这些分别应由 TanStack Query、局部 state、URL state 或表单库负责。

即使使用 Redux Toolkit，也不要把所有 server state 放进 Redux slice。

---

## 8. useEffect 使用原则

`useEffect` 用于 React 与外部系统同步，例如：

- 浏览器 API；
- subscription；
- timer；
- 第三方 imperative widget；
- 没有 query layer 时手动请求网络；
- 与 localStorage 同步。

不要用 `useEffect` 做以下事情：

- 根据 props 或 state 计算 derived value；
- 响应按钮点击；
- 把一个 state 复制到另一个 state；
- 在多个 effect 之间传递业务流程；
- 实现本应由 TanStack Query 管理的请求生命周期。

用户点击触发的逻辑应放在 event handler 中。

可在 render 中计算的数据，不要放进 effect。

---

## 9. React Router

多页面应用应：

- 集中或按 feature 定义 route；
- 包含 404 页面；
- 需要时使用 route-level lazy loading；
- 把可分享的筛选和分页放进 URL；
- 前端 route guard 只改善 UX；
- 后端必须再次执行 authorization；
- 生产 Web Server 必须支持 SPA fallback。

---

## 10. 异步页面的完整状态

每个异步页面必须明确处理：

- initial loading；
- empty state；
- validation error；
- network error；
- 401；
- 403；
- 404；
- 409 或业务冲突；
- 500；
- retry；
- submitting；
- success feedback。

提交过程中应禁用重复操作。

不要只实现 happy path。

---

## 11. Vite 环境变量

前端环境变量属于公开构建配置，而不是 secret storage。

示例：

```env
VITE_API_BASE_URL=http://localhost:8080/api
```

禁止放入：

- 数据库密码；
- JWT signing secret；
- OAuth client secret；
- AWS secret key；
- 私有 API key；
- MCP authentication secret。

只提交 `.env.example`，不要提交真实 `.env`。

---

## 12. 前端 API Client

禁止在组件中到处拼接 URL。

推荐：

```text
shared/api/apiClient.ts
features/vocabulary/api/vocabularyApi.ts
features/review/api/reviewApi.ts
```

低层 API Client 应统一处理：

- base URL；
- headers；
- credentials；
- JSON parsing；
- 204 response；
- error mapping；
- request ID；
- timeout 或 cancellation。

multipart request 不要强制设置 JSON `Content-Type`。

前端不能依赖解析任意错误字符串判断业务状态，优先使用后端稳定的 `code` 字段。

---

## 13. TanStack Query 使用原则

适合管理：

- 列表；
- 详情；
- 最近记录；
- mutation；
- pagination；
- cache invalidation；
- polling。

要求：

- query key 集中管理；
- mutation 成功后只更新或失效相关 cache；
- retry 策略必须考虑业务语义；
- 4xx 业务错误通常不应无限 retry；
- 写操作不要自动无脑重试；
- polling 只在需要时运行；
- terminal state 后立即停止 polling；
- 页面卸载后停止不必要请求。

---

## 14. 表单与 Validation

前端 validation 改善用户体验，后端 validation 才是最终权威。

前端负责：

- required；
- 格式；
- 长度；
- 即时错误提示；
- submitting 状态。

后端负责：

- Bean Validation；
- 业务规则；
- 权限；
- 数据库唯一性；
- 最终完整性。

禁止把 disabled button、隐藏字段或前端 route guard 当作安全边界。

后端字段错误应映射到对应输入框；非字段业务错误应单独展示。

---

## 15. Spring Boot 项目结构

中大型项目优先按 feature 或 domain 组织：

```text
src/main/java/com/example/app/
├── Application.java
├── common/
│   ├── config/
│   ├── error/
│   └── security/
├── auth/
├── vocabulary/
├── review/
└── mcp/
```

每个 feature 可以包含：

```text
Controller
ApplicationService
DomainService
Repository
Entity
DTO
Mapper
Exception
```

小型教学项目可以按 layer 分包，但项目扩大后优先迁移到 package-by-feature。

---

## 16. Spring Boot 分层职责

### Controller

负责：

- 接收 HTTP 输入；
- 参数解析；
- `@Valid`；
- 调用 Application Service；
- 返回 status code 和 response。

禁止写大量业务逻辑。

### MCP Tool Adapter

负责：

- 定义稳定 Tool 名称和 description；
- 接收结构化 Tool input；
- 参数校验；
- 调用 Application Service；
- 返回结构化 Tool result；
- 映射安全、稳定的错误结果。

禁止直接访问 Repository 或复制 Service 逻辑。

### Application Service

负责：

- 业务用例；
- transaction boundary；
- Repository 编排；
- 权限检查；
- domain exception；
- 状态转换。

### Repository

负责：

- 数据访问；
- query；
- persistence。

禁止决定业务策略。

### DTO 与 Mapper

负责：

- API 和 Tool 契约；
- Entity 与输入输出解耦；
- 控制 nullability；
- 避免 lazy-loading JSON 问题；
- 避免暴露内部字段。

禁止直接从公开 Controller 或 MCP Tool 返回 JPA Entity。

---

## 17. Dependency Injection 与 Transaction

使用 constructor injection。

禁止 field injection。

Transaction 应放在需要原子性的 Application Service 操作上。

注意：

- 不要在数据库 transaction 中等待很慢的远程调用，除非一致性模型明确要求；
- 不要依赖 Open Session in View 掩盖 DTO mapping 问题；
- read-only query 可以合理使用 `@Transactional(readOnly = true)`；
- 跨服务操作不能依赖单数据库 transaction 假装完成分布式一致性。

---

## 18. 数据库迁移

使用 Flyway 或 Liquibase。

禁止把：

```yaml
spring.jpa.hibernate.ddl-auto: update
```

当作生产迁移方案。

要求：

- migration 可追踪；
- 已共享的 migration 不随意修改；
- 添加合理 constraint；
- 根据访问模式添加 index；
- destructive change 分阶段执行；
- 使用真实数据库或 Testcontainers 验证 migration。

唯一性和关键业务约束必须尽量由数据库再次保证。

---

## 19. REST API 设计

推荐：

```text
GET    /api/resources
GET    /api/resources/{id}
POST   /api/resources
PATCH  /api/resources/{id}
DELETE /api/resources/{id}
```

原则：

- URL 优先使用名词；
- HTTP method 表示动作；
- 使用正确 status code；
- 列表接口支持合理分页；
- 过滤、搜索、排序通常使用 query params；
- 不把内部服务拓扑暴露给浏览器；
- API contract 变化必须同步更新前端类型和测试。

Request 与 Response DTO 应按意图拆分：

```text
CreateResourceRequest
UpdateResourceRequest
ResourceResponse
ResourceListItemResponse
```

---

## 20. 统一错误格式

使用 `@RestControllerAdvice`。

推荐错误结构：

```json
{
  "timestamp": "2026-07-15T12:00:00Z",
  "status": 409,
  "code": "RESOURCE_ALREADY_EXISTS",
  "message": "Resource already exists",
  "path": "/api/resources",
  "requestId": "...",
  "fieldErrors": []
}
```

前端不要依赖解析任意错误字符串判断业务状态。

优先使用稳定的 `code` 字段。

不要把 stack trace 返回给客户端或 MCP 调用方。

---

## 21. Authentication、Authorization、CORS 与 CSRF

### 21.1 先确认现有认证模型

不要未经检查就决定使用：

- JWT；
- HttpOnly Cookie；
- Session；
- OAuth2；
- API Gateway auth；
- MCP 自定义 token。

### 21.2 前端权限不是安全边界

前端可以隐藏按钮和保护 route，但后端必须执行真正的 authorization。

### 21.3 Token Storage

敏感 token 不应随意放进 `localStorage`。

如果使用 cookie：

- 考虑 HttpOnly；
- Secure；
- SameSite；
- CSRF。

如果使用 bearer token：

- 明确 refresh 策略；
- 明确过期处理；
- 不记录 token；
- 防止 XSS 泄漏。

### 21.4 CORS

开发阶段优先使用 Vite proxy 减少跨域差异。

后端 CORS 必须使用明确 origin。

禁止生产环境无条件：

```text
allowedOrigins("*")
allowCredentials(true)
```

不要为了让前端先跑起来而关闭所有安全控制。

---

## 22. MCP Server 设计规则

### 22.1 MCP 是适配层，不是业务层

推荐架构：

```text
REST Controller ─┐
                 ├─> Application Service ─> Repository
MCP Tool ────────┘
```

禁止：

```text
MCP Tool -> Repository
```

MCP 与 REST 必须复用相同业务规则。

### 22.2 Tool 设计

每个 Tool 必须：

- 名称稳定；
- 使用小写 snake_case 或项目既有统一命名；
- description 明确说明何时使用；
- 输入字段明确、有限、可校验；
- 输出结构化 DTO；
- 返回稳定错误码；
- 不返回长篇自由文本作为唯一结果；
- 不泄露 Entity、secret、stack trace；
- 不把 transport 细节混入领域逻辑。

### 22.3 Tool 数量

优先少量高价值 Tool。

不要把每个 Repository 方法都暴露成 Tool。

一个 Tool 应对应清晰的用户意图或业务用例。

### 22.4 写操作

写 Tool 必须考虑：

- validation；
- authorization；
- 幂等或明确的重复语义；
- transaction；
- audit logging；
- 稳定错误结果。

### 22.5 Transport

- stdio 适合本地 MCP Client；
- Streamable HTTP 适合远程调用；
- transport 配置与 Application Service 解耦；
- 不让业务代码依赖 stdin、stdout 或 HTTP session；
- 日志不得污染 stdio 协议输出。

### 22.6 MCP 与 LLM

不要因为项目有 MCP 就默认接入 OpenAI API。

如果 AI 客户端已经生成了 Tool 参数，MCP Server 应负责：

- validation；
- normalization；
- authorization；
- persistence；
- business result。

只有当业务明确要求服务端生成、总结、分类或 embedding 时，才考虑外部模型。

### 22.7 MCP 测试

至少覆盖：

- Tool Schema；
- 正常调用；
- validation failure；
- business conflict；
- not found；
- 重复调用；
- REST 与 MCP 业务结果一致；
- 真实 MCP Client smoke test。

---

## 23. 测试策略

### 23.1 前端

至少覆盖：

- 关键组件；
- Loading / Empty / Error；
- 表单 validation；
- mutation success；
- mutation failure；
- 搜索和筛选；
- 防止重复提交。

工具：

```text
Vitest
React Testing Library
MSW
Playwright
```

Mock 只用于测试隔离，不等于真实联调。

### 23.2 后端

至少考虑：

- Application Service unit test；
- Controller test；
- Repository integration test；
- Testcontainers；
- Security authorization test；
- migration test；
- duplicate request；
- concurrency；
- error contract；
- MCP Tool test。

### 23.3 End-to-End

关键流程应验证：

```text
用户操作
-> 前端调用真实 REST API
-> 后端执行业务规则
-> 数据写入真实测试数据库
-> 前端显示真实结果
```

如包含 MCP，还应验证：

```text
MCP Client
-> Tool Call
-> MCP Server
-> Application Service
-> Database
-> Structured Tool Result
```

不要用纯 Mock E2E 冒充后端真实联调。

---

## 24. 日志与可观测性

后端使用结构化日志和 SLF4J。

禁止使用大量：

```java
System.out.println()
```

日志可包含：

- request ID；
- trace ID；
- user ID；
- resource ID；
- tool name；
- business operation；
- state transition；
- error stack trace。

禁止打印：

- password；
- token；
- secret；
- 数据库连接密码；
- 完整敏感个人数据；
- MCP 原始认证凭证。

前端错误 UI 应提供对用户有意义的信息，但不要暴露内部 stack trace。

---

## 25. Docker 与本地开发

Docker Compose 优先管理：

- PostgreSQL / MySQL；
- Redis；
- Kafka；
- 其他基础设施。

不要未经项目要求擅自把所有 Java 服务和前端都塞进 Compose。

README 必须明确：

- 启动依赖；
- 启动后端；
- 启动前端；
- 启动 MCP Server；
- MCP Client 配置；
- 环境变量；
- 停止命令；
- 测试命令；
- smoke test。

示例：

```bash
docker compose up -d

cd backend
./mvnw spring-boot:run

cd frontend
npm ci
npm run dev
```

---

## 26. CI/CD

CI 至少执行：

### Frontend

```bash
npm ci
npm run lint
npm run typecheck
npm test
npm run build
```

### Backend

```bash
./mvnw test
./mvnw package
```

需要时增加：

- Testcontainers；
- integration test；
- MCP integration test；
- Docker image build；
- dependency scanning；
- Playwright smoke test。

不要在 CI 中硬编码 secret。

---

## 27. 常见反模式

禁止或避免：

1. 所有 React 逻辑写进 `App.tsx`；
2. 所有数据都放 Redux；
3. 把 TanStack Query 数据复制到 Redux；
4. 用 `useEffect` 编排所有业务流程；
5. 在 Component 中硬编码服务 URL；
6. 前端保存 secret；
7. Controller 写大量业务逻辑；
8. MCP Tool 写大量业务逻辑；
9. MCP Tool 直接访问 Repository；
10. REST 与 MCP 各写一套规则；
11. 直接返回 JPA Entity；
12. 没有统一错误格式；
13. 使用 Mock 数据却声称完成联调；
14. 为解决 CORS 直接开放所有 origin；
15. 修改无关业务逻辑；
16. 没运行测试就声称完成；
17. 一次改动大量无关文件；
18. 只实现 happy path；
19. 在前端进行权威业务判断；
20. 引入 Redux Toolkit 却没有明确用途；
21. 因为使用 MCP 就默认调用 LLM；
22. MCP Tool 返回无法机器解析的长篇文本；
23. 在 stdio transport 中把普通日志写入协议输出；
24. 未经用户要求自动 commit。

---

## 28. Codex 执行流程

### Phase 1：分析

- 检查仓库；
- 阅读 `AGENTS.md`、README 和 docs；
- 确认真实 API；
- 确认端口；
- 确认认证方式；
- 确认数据库和 migration；
- 确认 MCP transport 和 Tool；
- 输出 blocker；
- 此阶段原则上不修改代码。

### Phase 2：领域模型与持久化

- 定义领域对象；
- 创建 migration；
- Repository；
- 唯一约束和索引；
- Repository integration test。

### Phase 3：后端业务切片

- Application Service；
- DTO 与 Mapper；
- REST Controller；
- Validation；
- Error mapping；
- 后端测试。

### Phase 4：MCP Tools

- Tool contract；
- Tool Adapter；
- 复用 Application Service；
- MCP integration test；
- 真实 MCP Client smoke test。

### Phase 5：React 前端

- Router；
- Providers；
- API Client；
- Query Client；
- 页面和表单；
- loading、empty、error；
- 前端测试。

### Phase 6：联调与工程化

- 真实前后端联调；
- Playwright；
- Docker；
- CI；
- README；
- `.env.example`；
- 完整 smoke test。

---

## 29. 完成定义 Definition of Done

只有满足适用项后，才能声称任务完成。

### 功能

- [ ] 页面连接真实 API；
- [ ] 没有无说明的 Mock 数据；
- [ ] 关键按钮实际可用；
- [ ] loading、empty、error、success 完整；
- [ ] API contract 与后端一致；
- [ ] 防止重复提交；
- [ ] 关键业务规则由后端执行。

### 前端

- [ ] `npm run lint` 通过；
- [ ] `npm run typecheck` 通过；
- [ ] `npm test` 通过；
- [ ] `npm run build` 通过；
- [ ] 无 secret；
- [ ] 无散落硬编码 URL；
- [ ] 状态工具选择合理。

### 后端

- [ ] 编译通过；
- [ ] 测试通过；
- [ ] validation 完整；
- [ ] 统一异常处理；
- [ ] DTO 与 Entity 分离；
- [ ] 权限在后端执行；
- [ ] migration 可运行。

### MCP

- [ ] Tool 名称和 description 明确；
- [ ] Tool 输入输出结构化；
- [ ] Tool 复用 Application Service；
- [ ] Tool 不直接访问 Repository；
- [ ] MCP integration test 通过；
- [ ] 真实 MCP Client smoke test 通过；
- [ ] transport 配置有文档；
- [ ] 不泄露 secret 或 stack trace。

### 联调

- [ ] 前端可访问真实后端；
- [ ] 至少一条核心流程通过；
- [ ] 数据真实写入测试数据库；
- [ ] smoke test 实际执行；
- [ ] README 启动步骤可复现。

### 报告

最终报告必须包含：

1. 修改的文件；
2. 关键设计决定；
3. 实际执行的命令；
4. 每个命令的真实结果；
5. REST API 变化；
6. MCP Tool 变化；
7. 未完成项和 blocker；
8. 不得隐瞒失败；
9. 未经用户要求不要自动 commit。

---

## 30. 面向 Codex 的最终行为要求

执行任务时：

- 先读仓库，再写代码；
- 先读 `AGENTS.md` 和 docs，再决定架构；
- 先读 API，再写前端调用；
- 优先完成小而完整的垂直切片；
- 不发明 endpoint、Tool 或业务状态；
- 不引入无必要依赖；
- Redux Toolkit 按需使用；
- TanStack Query 管理 server state；
- MCP 与 REST 复用 Application Service；
- Tool 输入输出保持结构化；
- 修改后实际运行测试和构建；
- 用证据报告结果；
- 未经用户明确要求，不自动 commit。
