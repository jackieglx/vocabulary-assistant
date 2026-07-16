# Vocabulary Assistant Architecture

## 1. 文档目的

本文档描述个人英语词汇学习系统的整体架构、核心模块、数据流、边界、技术选型和关键设计决策。

系统的核心目标是：

1. 用户可以通过 React Web 应用管理单词和词组；
2. 支持 MCP 的 AI 客户端可以直接查询、创建和更新词汇；
3. REST API 与 MCP Tools 复用同一套业务逻辑；
4. 单词和词组统一建模；
5. 系统自动记录查询次数和最近一次查询时间；
6. 保证数据持久化、去重、可测试和可扩展；
7. 第一版保持简单，不引入不必要的微服务、消息队列或缓存。

---

## 2. 系统范围

### 2.1 第一版包含

- 单词和词组的新增、查询、编辑和删除；
- 音标、词性、中文释义和例句；
- 查询次数统计；
- 首次查询时间；
- 最近一次查询时间；
- 单词和词组自动去重；
- 按关键词搜索；
- 按单词或词组类型筛选；
- 最近查询词汇列表；
- React Web 管理界面；
- REST API；
- MCP Server；
- PostgreSQL 持久化；
- Flyway 数据库迁移；
- 后端和前端自动化测试；
- MCP Client 到数据库的真实 smoke test。

### 2.2 第一版不包含

除非后续需求明确要求，第一版不实现：

- 多用户注册和复杂权限系统；
- OAuth2；
- 社交登录；
- Redis；
- Kafka；
- 微服务；
- Kubernetes；
- 向量数据库；
- RAG；
- 自动调用外部 LLM；
- 自动生成音标或释义；
- 语音识别；
- 发音评分；
- 完整间隔重复算法；
- 多端同步；
- 离线模式。

第一版优先验证最核心流程：

```text
用户询问英语词汇
-> AI 客户端理解用户意图
-> 调用 MCP Tool
-> Spring Boot 进行校验和 upsert
-> PostgreSQL 保存数据
-> React 页面可以查看结果
```

---

## 3. 技术架构

### 3.1 总体架构

```text
┌──────────────────────────────┐
│       AI Client              │
│ ChatGPT / Claude / Codex     │
└──────────────┬───────────────┘
               │ MCP
               ▼
┌──────────────────────────────┐
│      Spring Boot Backend     │
│                              │
│  ┌────────────────────────┐  │
│  │ MCP Tool Adapter       │  │
│  └────────────┬───────────┘  │
│               │              │
│  ┌────────────▼───────────┐  │
│  │ Application Service    │  │
│  └────────────┬───────────┘  │
│               │              │
│  ┌────────────▼───────────┐  │
│  │ Repository / JPA       │  │
│  └────────────┬───────────┘  │
└───────────────┼──────────────┘
                │
                ▼
┌──────────────────────────────┐
│         PostgreSQL           │
└──────────────────────────────┘

┌──────────────────────────────┐
│      React Web Frontend      │
│                              │
│ React Router                 │
│ TanStack Query               │
│ React Hook Form + Zod        │
└──────────────┬───────────────┘
               │ REST API
               ▼
┌──────────────────────────────┐
│      Spring Boot Backend     │
│                              │
│ REST Controller              │
│ Application Service          │
│ Repository / JPA             │
└──────────────────────────────┘
```

### 3.2 架构风格

系统采用：

- 模块化单体；
- 前后端分离；
- Hexagonal Architecture 的轻量化思想；
- REST 与 MCP 作为输入适配器；
- Application Service 作为统一业务入口；
- Repository 作为持久化适配器；
- PostgreSQL 作为唯一事实来源。

不采用微服务。

原因：

1. 当前业务规模较小；
2. 领域边界简单；
3. 单体更容易开发、测试和部署；
4. REST 与 MCP 需要复用相同业务逻辑；
5. 不需要承担分布式事务和服务治理复杂度。

---

## 4. 推荐仓库结构

```text
vocabulary-assistant/
├── AGENTS.md
├── README.md
├── compose.yaml
├── .env.example
├── docs/
│   ├── architecture.md
│   ├── domain-model.md
│   ├── api-contract.md
│   └── mcp-tools.md
├── backend/
│   ├── pom.xml
│   ├── mvnw
│   ├── mvnw.cmd
│   └── src/
│       ├── main/
│       │   ├── java/com/example/vocabulary/
│       │   │   ├── VocabularyApplication.java
│       │   │   ├── common/
│       │   │   ├── vocabulary/
│       │   │   └── mcp/
│       │   └── resources/
│       │       ├── application.yml
│       │       ├── application-local.yml
│       │       └── db/migration/
│       └── test/
└── frontend/
    ├── package.json
    ├── vite.config.ts
    └── src/
        ├── app/
        ├── features/
        │   └── vocabulary/
        ├── shared/
        └── main.tsx
```

---

## 5. 后端模块设计

后端使用 package-by-feature，而不是把所有 Controller、Service 和 Repository 放进全局目录。

推荐结构：

```text
com.example.vocabulary
├── common
│   ├── config
│   ├── error
│   └── time
├── vocabulary
│   ├── api
│   │   ├── VocabularyController
│   │   └── dto
│   ├── application
│   │   └── VocabularyApplicationService
│   ├── domain
│   │   ├── VocabularyItem
│   │   ├── TermType
│   │   └── VocabularyNormalizer
│   └── infrastructure
│       ├── VocabularyRepository
│       └── JpaVocabularyRepository
└── mcp
    ├── VocabularyMcpTools
    └── dto
```

### 5.1 REST Adapter

REST Controller 负责：

- HTTP 请求解析；
- 参数校验；
- 调用 Application Service；
- HTTP status code；
- Response DTO；
- 错误映射。

REST Controller 不负责：

- 去重逻辑；
- 查询次数累加；
- 数据归一化；
- Repository 调用；
- 事务控制；
- MCP 逻辑。

### 5.2 MCP Adapter

MCP Tool 负责：

- 暴露 AI 可调用的工具；
- 接收结构化参数；
- 参数校验；
- 调用 Application Service；
- 返回结构化结果。

MCP Tool 不负责：

- 直接操作数据库；
- 调用 Repository；
- 自己维护业务规则；
- 自动调用第三方 LLM；
- 自动推断数据库状态；
- 返回只适合人类阅读的长文本。

### 5.3 Application Service

Application Service 是 REST 和 MCP 共用的业务入口。

负责：

- 创建词汇；
- 更新词汇；
- 查询词汇；
- 删除词汇；
- upsert；
- 查询次数累加；
- 最近查询时间更新；
- 事务控制；
- Domain 与 DTO 转换协调。

推荐核心方法：

```java
VocabularyItemResult upsertVocabularyItem(
    UpsertVocabularyItemCommand command
);

VocabularyItemResult getVocabularyItem(
    Long id
);

VocabularyItemResult getVocabularyItemByTerm(
    String term
);

PageResult<VocabularyItemSummary> searchVocabularyItems(
    SearchVocabularyItemsQuery query
);

void deleteVocabularyItem(
    Long id
);
```

### 5.4 Domain

Domain 层负责：

- 词汇实体；
- 词汇类型；
- 归一化规则；
- 查询统计规则；
- 基础领域约束。

第一版不需要引入复杂 DDD 框架。

### 5.5 Repository

Repository 负责：

- 数据持久化；
- 按 ID 查询；
- 按 normalizedTerm 查询；
- 分页搜索；
- 删除；
- 数据库唯一约束配合。

Repository 不决定：

- 是否增加 queryCount；
- 是否更新 lastQueriedAt；
- 是否允许覆盖旧释义；
- MCP 或 REST 返回格式。

---

## 6. 核心领域模型

### 6.1 VocabularyItem

```text
VocabularyItem
├── id
├── userId
├── term
├── normalizedTerm
├── termType
├── phonetic
├── partOfSpeech
├── meaningZh
├── exampleEn
├── exampleZh
├── queryCount
├── firstQueriedAt
├── lastQueriedAt
├── createdAt
└── updatedAt
```

### 6.2 字段说明

#### id

数据库主键。

#### userId

第一版虽然可以只支持单用户，数据库仍保留 `userId`，避免未来改成多用户时进行破坏性迁移。

第一版可以使用固定用户：

```text
userId = 1
```

必须在 README 中明确说明这是单用户开发模式，不得声称已经完成多用户认证。

#### term

用户看到的原始词汇。

示例：

```text
unwind
be a doobie
take something for granted
```

#### normalizedTerm

用于去重和查询的标准化词汇。

示例：

```text
term = "  Be   A Doobie "
normalizedTerm = "be a doobie"
```

#### termType

允许值：

```text
WORD
PHRASE
```

判断规则：

- 单独单词保存为 `WORD`；
- 固定搭配保存为 `PHRASE`；
- 短语动词保存为 `PHRASE`；
- 俚语表达保存为 `PHRASE`；
- 用户通过完整句子询问某个单词时，仍保存目标单词为 `WORD`；
- 完整句子可以保存到 `exampleEn`。

#### phonetic

保存 IPA 音标。

示例：

```text
/ˌʌnˈwaɪnd/
```

第一版不强制后端自动生成音标。

#### partOfSpeech

示例：

```text
verb
noun
adjective
phrasal verb
informal expression
```

第一版使用字符串，而不是复杂枚举。

原因：

- 一个词可能有多个词性；
- 词组可能不是标准单一词性；
- AI 客户端传入的数据格式可能更灵活。

#### meaningZh

中文释义。

第一版允许一个字段保存多个常见含义，例如：

```text
放松；解开；撤销复杂安排
```

后续如果需要结构化多义项，再拆分为独立 `VocabularyMeaning` 表。

#### queryCount

用户查询该词汇的总次数。

首次创建：

```text
queryCount = 1
```

重复查询：

```text
queryCount = queryCount + 1
```

#### firstQueriedAt

第一次查询时间。

创建后不再修改。

#### lastQueriedAt

最近一次查询时间。

每次通过“查询并记录”或 upsert 操作时更新。

#### createdAt / updatedAt

系统审计字段。

---

## 7. 单词与词组保存规则

### 7.1 用户询问单词

用户输入：

```text
unwind 是什么意思？
```

保存：

```text
term = unwind
termType = WORD
```

### 7.2 用户询问词组

用户输入：

```text
be a doobie 是什么意思？
```

保存：

```text
term = be a doobie
termType = PHRASE
```

### 7.3 用户通过句子询问单词

用户输入：

```text
I need some time to unwind 里的 unwind 是什么意思？
```

保存：

```text
term = unwind
termType = WORD
exampleEn = I need some time to unwind.
```

不保存整个句子作为 term。

### 7.4 用户询问固定搭配

用户输入：

```text
take something for granted 是什么意思？
```

保存：

```text
term = take something for granted
termType = PHRASE
```

### 7.5 不自动拆词

第一版保存词组时，不自动创建其中每个单词。

例如保存：

```text
take something for granted
```

不会自动额外创建：

```text
take
something
granted
```

原因：

- 会产生大量用户没有明确查询过的记录；
- 词组语义不等于单词语义之和；
- queryCount 会失真；
- 第一版应保持数据语义清晰。

---

## 8. 归一化策略

推荐第一版归一化规则：

1. 去除首尾空格；
2. 连续空格合并为一个空格；
3. 转换为小写；
4. 使用 Unicode 规范化；
5. 保留 apostrophe；
6. 保留会影响词义的连字符；
7. 移除无意义的句末问号；
8. 不进行 stemming；
9. 不进行 lemmatization；
10. 不自动修改拼写。

示例：

```text
"  Take   It   Easy?  "
-> "take it easy"
```

```text
"mother-in-law"
-> "mother-in-law"
```

```text
"don't"
-> "don't"
```

不应该把：

```text
running
```

自动归一化为：

```text
run
```

因为这会改变用户查询记录的真实语义。

---

## 9. Upsert 语义

系统最核心的操作是：

```text
upsertVocabularyItem
```

### 9.1 新词汇

数据库中不存在相同的：

```text
userId + normalizedTerm
```

则：

1. 创建新记录；
2. `queryCount = 1`；
3. `firstQueriedAt = now`；
4. `lastQueriedAt = now`；
5. 保存非空字段。

### 9.2 已有词汇

数据库中已存在相同 normalizedTerm，则：

1. 不创建重复记录；
2. `queryCount += 1`；
3. 更新 `lastQueriedAt`；
4. `firstQueriedAt` 保持不变；
5. 输入中的非空字段可以更新现有字段；
6. 输入中的 null 不覆盖已有值；
7. termType 不应在 WORD 与 PHRASE 之间随意变化；
8. 返回更新后的完整记录。

### 9.3 并发安全

仅依赖“先查再插入”可能发生并发重复。

必须同时使用：

- Service 层查重；
- 数据库唯一约束；
- 捕获唯一约束冲突；
- 必要时重新查询并执行更新。

唯一约束：

```text
UNIQUE (user_id, normalized_term)
```

---

## 10. 数据库设计

### 10.1 vocabulary_items

建议第一版表结构：

```sql
CREATE TABLE vocabulary_items (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    term VARCHAR(255) NOT NULL,
    normalized_term VARCHAR(255) NOT NULL,
    term_type VARCHAR(20) NOT NULL,
    phonetic VARCHAR(255),
    part_of_speech VARCHAR(100),
    meaning_zh TEXT NOT NULL,
    example_en TEXT,
    example_zh TEXT,
    query_count INTEGER NOT NULL DEFAULT 1,
    first_queried_at TIMESTAMPTZ NOT NULL,
    last_queried_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT ck_vocabulary_term_type
        CHECK (term_type IN ('WORD', 'PHRASE')),

    CONSTRAINT ck_vocabulary_query_count
        CHECK (query_count >= 1),

    CONSTRAINT uk_vocabulary_user_normalized_term
        UNIQUE (user_id, normalized_term)
);
```

### 10.2 索引

第一版建议：

```sql
CREATE INDEX idx_vocabulary_last_queried_at
    ON vocabulary_items (user_id, last_queried_at DESC);

CREATE INDEX idx_vocabulary_term_type
    ON vocabulary_items (user_id, term_type);
```

关键词模糊搜索在第一版可以使用：

```sql
LOWER(term) LIKE LOWER('%keyword%')
```

当数据量明显增大后，再考虑 PostgreSQL trigram index。

不要一开始加入复杂全文检索。

### 10.3 Migration

使用 Flyway：

```text
V1__create_vocabulary_items.sql
V2__add_vocabulary_indexes.sql
```

已共享的 migration 不修改，后续变化创建新的 migration。

---

## 11. REST API 设计

### 11.1 创建或记录查询

```http
POST /api/vocabulary-items
```

Request：

```json
{
  "term": "unwind",
  "termType": "WORD",
  "phonetic": "/ˌʌnˈwaɪnd/",
  "partOfSpeech": "verb",
  "meaningZh": "放松；解开",
  "exampleEn": "I need some time to unwind.",
  "exampleZh": "我需要一点时间放松一下。"
}
```

语义：

- 不存在则创建；
- 已存在则增加 queryCount；
- 更新 lastQueriedAt；
- 非空字段合并更新。

### 11.2 获取单条

```http
GET /api/vocabulary-items/{id}
```

### 11.3 按 term 查询

```http
GET /api/vocabulary-items/by-term?term=unwind
```

是否增加 queryCount 必须明确。

建议：

- 普通读取不增加 queryCount；
- 只有“记录用户查询”的 POST upsert 增加 queryCount。

避免用户仅浏览页面时 queryCount 被不断增加。

### 11.4 搜索列表

```http
GET /api/vocabulary-items
```

Query params：

```text
keyword
termType
page
size
sort
```

示例：

```text
GET /api/vocabulary-items?keyword=wind&termType=WORD&page=0&size=20&sort=lastQueriedAt,desc
```

### 11.5 更新

```http
PATCH /api/vocabulary-items/{id}
```

用于用户在 Web 页面手动修改：

- phonetic；
- partOfSpeech；
- meaningZh；
- exampleEn；
- exampleZh。

普通编辑不增加 queryCount。

### 11.6 删除

```http
DELETE /api/vocabulary-items/{id}
```

成功返回：

```http
204 No Content
```

---

## 12. MCP Server 设计

### 12.1 MCP 的职责

MCP Server 是 AI 客户端进入词汇系统的标准化接口。

AI 客户端负责：

- 理解用户自然语言；
- 判断目标是单词还是词组；
- 生成或提供音标；
- 生成或提供中文释义；
- 提取例句；
- 决定是否调用 Tool。

MCP Server 负责：

- 参数校验；
- 归一化；
- 去重；
- 数据持久化；
- queryCount；
- 时间字段；
- 搜索；
- 结构化结果；
- 稳定错误。

### 12.2 MCP Tools

第一版建议：

```text
upsert_vocabulary_item
get_vocabulary_item
search_vocabulary_items
list_recent_vocabulary_items
delete_vocabulary_item
```

### 12.3 upsert_vocabulary_item

输入：

```json
{
  "term": "be a doobie",
  "termType": "PHRASE",
  "phonetic": "/biː ə ˈduːbi/",
  "partOfSpeech": "informal expression",
  "meaningZh": "做个乖孩子；听话一点",
  "exampleEn": "Be a doobie and help clean up.",
  "exampleZh": "做个乖孩子，帮忙收拾一下。"
}
```

输出：

```json
{
  "id": 12,
  "term": "be a doobie",
  "normalizedTerm": "be a doobie",
  "termType": "PHRASE",
  "phonetic": "/biː ə ˈduːbi/",
  "partOfSpeech": "informal expression",
  "meaningZh": "做个乖孩子；听话一点",
  "queryCount": 2,
  "created": false,
  "lastQueriedAt": "2026-07-15T20:30:00Z"
}
```

### 12.4 get_vocabulary_item

建议支持：

- 按 ID 查询；
- 或按 term 查询。

不要设计多个高度重复的 Tool，除非客户端兼容性要求这样做。

### 12.5 search_vocabulary_items

支持：

- keyword；
- termType；
- limit；
- sort。

返回结构化数组，而不是 Markdown 表格。

### 12.6 list_recent_vocabulary_items

用于 AI 查询用户最近问过的词。

输入：

```json
{
  "limit": 20
}
```

### 12.7 delete_vocabulary_item

删除是破坏性操作。

Tool description 必须清楚说明：

- 该操作会永久删除词条；
- 应只在用户明确要求时调用。

### 12.8 Tool 错误结构

推荐：

```json
{
  "success": false,
  "error": {
    "code": "VOCABULARY_ITEM_NOT_FOUND",
    "message": "Vocabulary item was not found"
  }
}
```

不要向 MCP 客户端返回：

- stack trace；
- SQL；
- 数据库密码；
- 内部连接字符串；
- 未处理异常文本。

---

## 13. MCP Transport

### 13.1 本地开发

第一版本地开发优先使用：

```text
stdio
```

优点：

- 配置简单；
- 适合本地 Codex、Claude Desktop 或其他 MCP Client；
- 不需要额外网络认证；
- 方便验证 Tool 调用。

### 13.2 远程部署

后续远程访问可以使用：

```text
Streamable HTTP
```

远程模式必须额外考虑：

- HTTPS；
- Authentication；
- Authorization；
- rate limiting；
- request logging；
- CORS 是否适用；
- secret 管理。

MCP transport 只属于适配层，不得影响 Application Service 和 Domain。

---

## 14. 前端架构

### 14.1 目录

```text
frontend/src/
├── app/
│   ├── App.tsx
│   ├── router.tsx
│   └── providers.tsx
├── features/
│   └── vocabulary/
│       ├── api/
│       ├── components/
│       ├── hooks/
│       ├── pages/
│       ├── schemas/
│       └── types.ts
├── shared/
│   ├── api/
│   ├── components/
│   ├── lib/
│   └── types/
├── styles/
└── main.tsx
```

### 14.2 页面

第一版建议：

```text
/
    Dashboard 或最近查询

/vocabulary
    词汇列表

/vocabulary/new
    手动创建

/vocabulary/:id
    词汇详情

/vocabulary/:id/edit
    编辑词汇
```

### 14.3 状态管理

#### TanStack Query

管理：

- vocabulary list；
- vocabulary detail；
- recent vocabulary；
- create mutation；
- update mutation；
- delete mutation；
- cache invalidation。

#### URL State

管理：

- keyword；
- termType；
- page；
- sort。

#### Local State

管理：

- Modal；
- input；
- 展开和折叠；
- 临时确认状态。

第一版不使用 Redux Toolkit。

### 14.4 表单

使用：

```text
React Hook Form
Zod
```

前端 validation 提升用户体验。

后端 Bean Validation 是最终权威。

### 14.5 异步状态

每个页面必须处理：

- loading；
- empty；
- validation error；
- network error；
- 404；
- conflict；
- retry；
- submitting；
- success feedback。

---

## 15. 错误处理

### 15.1 REST 错误格式

```json
{
  "timestamp": "2026-07-15T20:30:00Z",
  "status": 400,
  "code": "VALIDATION_ERROR",
  "message": "Request validation failed",
  "path": "/api/vocabulary-items",
  "requestId": "abc-123",
  "fieldErrors": [
    {
      "field": "term",
      "message": "term must not be blank"
    }
  ]
}
```

### 15.2 稳定错误码

建议：

```text
VALIDATION_ERROR
VOCABULARY_ITEM_NOT_FOUND
VOCABULARY_ITEM_CONFLICT
INVALID_TERM_TYPE
INTERNAL_ERROR
```

前端和 MCP 客户端应依赖稳定 code，而不是解析任意字符串。

---

## 16. 时间处理

数据库使用：

```text
TIMESTAMPTZ
```

Java 使用：

```text
Instant
```

API 和 MCP 输出使用 UTC ISO-8601：

```text
2026-07-15T20:30:00Z
```

前端负责根据用户本地时区显示。

为了测试稳定性，Service 不直接调用：

```java
Instant.now()
```

而是注入：

```java
Clock
```

测试时使用固定 Clock。

---

## 17. 安全设计

### 17.1 第一版

第一版可以是单用户本地系统。

建议：

- 固定 userId；
- 仅监听 localhost；
- PostgreSQL 不暴露到公网；
- `.env` 不提交；
- MCP stdio 不需要公开网络认证。

### 17.2 后续远程部署

需要增加：

- 用户认证；
- userId 来自认证上下文；
- MCP 客户端认证；
- HTTPS；
- 请求限流；
- 审计日志；
- 更严格的数据隔离。

### 17.3 Secret

不得提交：

- 数据库密码；
- MCP access token；
- OpenAI API key；
- JWT secret；
- 云服务 secret。

只提交：

```text
.env.example
```

---

## 18. 配置设计

建议 Spring profiles：

```text
default
local
test
prod
```

示例环境变量：

```env
POSTGRES_DB=vocabulary
POSTGRES_USER=vocabulary
POSTGRES_PASSWORD=change-me
POSTGRES_PORT=5432

SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/vocabulary
SPRING_DATASOURCE_USERNAME=vocabulary
SPRING_DATASOURCE_PASSWORD=change-me
```

MCP 配置示例：

```env
MCP_TRANSPORT=stdio
```

不要要求 OpenAI API key 才能启动后端。

---

## 19. 测试策略

### 19.1 Domain Unit Test

覆盖：

- term normalization；
- WORD；
- PHRASE；
- apostrophe；
- hyphen；
- 多空格；
- 大小写；
- queryCount 规则。

### 19.2 Service Test

覆盖：

- 新建词汇；
- 重复词汇 upsert；
- queryCount 增加；
- lastQueriedAt 更新；
- firstQueriedAt 不变；
- null 不覆盖已有字段；
- 删除不存在词汇；
- termType 冲突。

### 19.3 Repository Integration Test

使用 Testcontainers PostgreSQL。

覆盖：

- Flyway migration；
- 唯一约束；
- 按 normalizedTerm 查询；
- keyword search；
- pagination；
- sort。

### 19.4 Controller Test

覆盖：

- validation；
- success response；
- 404；
- conflict；
- error contract。

### 19.5 MCP Tool Test

覆盖：

- Tool schema；
- Tool 参数校验；
- Tool 调用 Application Service；
- Tool 返回结构；
- Tool 错误结构；
- Tool 不直接访问 Repository。

### 19.6 Frontend Test

覆盖：

- loading；
- empty；
- list；
- search；
- filter；
- create；
- update；
- delete；
- mutation error；
- duplicate submit disabled。

### 19.7 Smoke Test

必须至少验证：

```text
启动 PostgreSQL
-> 启动 Spring Boot
-> MCP Client 连接 Server
-> 调用 upsert_vocabulary_item
-> 数据写入 PostgreSQL
-> REST API 可以查询该数据
-> React 页面可以展示该数据
```

Mock 测试不能代替此流程。

---

## 20. 本地开发

### 20.1 启动 PostgreSQL

```bash
docker compose up -d postgres
```

### 20.2 启动后端

```bash
cd backend
./mvnw spring-boot:run
```

Windows：

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

### 20.3 启动前端

```bash
cd frontend
npm ci
npm run dev
```

### 20.4 测试

后端：

```bash
cd backend
./mvnw test
./mvnw package
```

前端：

```bash
cd frontend
npm run lint
npm run typecheck
npm test
npm run build
```

---

## 21. 部署架构

### 21.1 第一阶段

本地运行：

```text
React Vite Dev Server
Spring Boot
PostgreSQL Docker Container
MCP stdio
```

### 21.2 第二阶段

远程部署：

```text
Static Frontend Hosting
Reverse Proxy
Spring Boot Application
Managed PostgreSQL
MCP Streamable HTTP
```

### 21.3 不推荐的第一版部署

第一版不需要：

- Kubernetes；
- 多区域部署；
- Kafka；
- Redis Cluster；
- Service Mesh；
- 多个 Spring Boot 服务；
- 独立 API Gateway。

---

## 22. 可观测性

后端使用 SLF4J。

日志包含：

- requestId；
- toolName；
- vocabularyItemId；
- normalizedTerm；
- operation；
- success / failure；
- execution time。

不要记录：

- secret；
- password；
- token；
- 数据库连接字符串；
- 完整用户敏感信息。

可以使用 Spring Boot Actuator 提供：

```text
/actuator/health
```

第一版不需要完整 Prometheus 和 Grafana。

---

## 23. 关键设计决策

### 23.1 为什么使用 Java

- 与用户主要技术栈一致；
- Spring Boot 适合业务系统；
- Spring AI 提供 MCP 支持；
- REST 与 MCP 可以共用 Service；
- 数据库、事务、校验和测试生态成熟；
- 更适合作为完整后端项目展示。

### 23.2 为什么使用 PostgreSQL

- 支持事务；
- 唯一约束可靠；
- 时间类型清晰；
- 搜索能力可扩展；
- Testcontainers 支持成熟；
- 未来可以增加全文搜索和 trigram。

### 23.3 为什么不用 Redis

第一版查询量很小，PostgreSQL 足够。

加入 Redis 会增加：

- 缓存一致性；
- 配置；
- 测试；
- 部署；
- 失效策略。

没有明确性能瓶颈前不引入。

### 23.4 为什么不自动调用 LLM

AI 客户端本身已经负责理解用户输入和生成 Tool 参数。

后端再次调用 LLM 会导致：

- 重复能力；
- 额外成本；
- API key 依赖；
- 延迟；
- 不稳定输出；
- 更复杂测试。

第一版后端只做确定性业务处理。

### 23.5 为什么单词和词组共用一张表

二者拥有相同的：

- 音标；
- 释义；
- 例句；
- 查询次数；
- 查询时间；
- 搜索；
- 编辑；
- 删除。

使用 `termType` 区分即可。

### 23.6 为什么不自动拆分词组

词组是独立语义单元。

自动拆分会产生：

- 未明确查询的数据；
- 失真的 queryCount；
- 大量重复；
- 无意义单词；
- 复杂关联关系。

---

## 24. 后续扩展方向

未来可以增加：

### 24.1 复习系统

新增：

```text
familiarityLevel
nextReviewAt
reviewCount
lastReviewedAt
```

以及：

```text
ReviewRecord
```

### 24.2 多义项

拆分：

```text
VocabularyItem
VocabularyMeaning
VocabularyExample
```

### 24.3 标签

例如：

```text
daily conversation
interview
slang
work
medical
```

### 24.4 自动 enrichment

可选接入：

- dictionary API；
- pronunciation API；
- LLM。

必须作为独立可选 adapter，不能成为核心启动依赖。

### 24.5 多用户

增加：

- User；
- authentication；
- authorization；
- user-scoped unique constraint；
- MCP credential mapping。

### 24.6 统计

包括：

- 最常查询；
- 最近查询；
- WORD / PHRASE 比例；
- 每周新增；
- 查询趋势；
- 长期未复习词汇。

---

## 25. 架构约束

所有开发必须遵守：

1. REST 和 MCP 复用 Application Service；
2. MCP Tool 不直接调用 Repository；
3. Controller 不写核心业务逻辑；
4. 不直接返回 JPA Entity；
5. PostgreSQL 是唯一事实来源；
6. queryCount 只在明确的“查询记录”操作中增加；
7. 普通页面读取不增加 queryCount；
8. normalizedTerm 用于去重；
9. 数据库必须存在唯一约束；
10. 不使用 `ddl-auto=update` 作为正式迁移；
11. 不默认引入 Redis、Kafka、Redux 或微服务；
12. 不要求外部 LLM API key 才能启动；
13. 所有时间使用 UTC 持久化；
14. 必须真实运行测试和 smoke test；
15. 未经用户明确要求不自动 commit。

---

## 26. Definition of Done

一个功能只有满足适用项时才算完成：

### Backend

- [ ] Entity 和 DTO 分离；
- [ ] Flyway migration 可运行；
- [ ] Service 包含业务规则；
- [ ] REST 和 MCP 复用 Service；
- [ ] validation 完整；
- [ ] 统一错误格式；
- [ ] 测试通过；
- [ ] package 成功。

### MCP

- [ ] Tool name 稳定；
- [ ] Tool description 清楚；
- [ ] 输入输出结构化；
- [ ] Tool 不直接访问 Repository；
- [ ] 错误结构稳定；
- [ ] MCP Client smoke test 通过。

### Frontend

- [ ] 使用真实 REST API；
- [ ] loading、empty、error、success 完整；
- [ ] lint 通过；
- [ ] typecheck 通过；
- [ ] test 通过；
- [ ] build 通过。

### Integration

- [ ] MCP 写入的数据可以通过 REST 查询；
- [ ] REST 数据可以在 React 页面显示；
- [ ] PostgreSQL 中没有重复 normalizedTerm；
- [ ] queryCount 行为符合定义；
- [ ] README 启动步骤可复现。

---

## 27. 当前推荐实现顺序

### Phase 1：项目骨架

- 创建仓库结构；
- PostgreSQL Compose；
- Spring Boot；
- React Vite；
- Flyway；
- health check。

### Phase 2：核心领域

- VocabularyItem；
- TermType；
- VocabularyNormalizer；
- migration；
- Repository；
- Service；
- tests。

### Phase 3：REST API

- POST upsert；
- GET detail；
- GET search；
- PATCH；
- DELETE；
- error handling；
- controller tests。

### Phase 4：MCP Server

- MCP 配置；
- upsert tool；
- get tool；
- search tool；
- recent tool；
- delete tool；
- tool tests；
- stdio smoke test。

### Phase 5：React Frontend

- Router；
- Query Client；
- API Client；
- list；
- search；
- detail；
- create；
- edit；
- delete；
- tests。

### Phase 6：联调与工程化

- MCP 到数据库；
- REST 到数据库；
- React 到 REST；
- README；
- `.env.example`；
- CI；
- final smoke test。

---

## 28. 总结

本系统采用 React + Spring Boot + PostgreSQL + MCP 的模块化单体架构。

React 面向用户提供词汇管理界面，REST API 为 Web 前端提供标准访问方式，MCP Server 为 AI 客户端提供结构化工具。REST 与 MCP 共享同一个 Application Service，从而保证词汇去重、查询次数、最近查询时间和数据校验规则始终一致。

第一版专注于可靠完成“AI 直接写入个人词汇系统”这一核心流程，不引入不必要的复杂基础设施。所有后续能力，例如复习系统、多用户、自动释义和统计，都应建立在当前稳定领域模型和业务边界之上。
