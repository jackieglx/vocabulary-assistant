# AGENTS.md

## 1. 项目目标

本仓库实现一个个人英语词汇学习系统。

用户可以通过 React Web 应用管理词汇，也可以让支持 MCP 的 AI 客户端通过 MCP Tools 查询或写入词汇。

项目必须提供真实可运行的前端、后端、数据库持久化和 MCP Server，不得只实现 Mock 页面或内存数据。

## 2. 固定技术栈

除非用户明确要求修改，否则必须使用：

### Backend

- Java 21
- Spring Boot
- Spring Web MVC
- Spring AI MCP Server
- Spring Data JPA
- Bean Validation
- Flyway
- PostgreSQL
- Maven Wrapper
- JUnit 5
- Testcontainers

### Frontend

- React
- TypeScript
- Vite
- React Router
- TanStack Query
- React Hook Form
- Zod
- Vitest
- React Testing Library

不要默认引入：

- Redux Toolkit
- Redis
- Kafka
- 微服务
- Kubernetes
- GraphQL
- WebSocket
- 大型 UI 组件库

只有在明确需求和实际复杂度证明必要时才可引入。

## 3. 架构边界

系统采用模块化单体架构。

第一版目录为：

```
frontend/
backend/
docs/
```

后端按 feature 或 domain 组织，不采用纯 layer-based 的全局 Controller、Service、Repository 大目录。

推荐后端模块：

```
vocabulary
review
common
mcp
```

REST Controller 和 MCP Tool 都属于输入适配层。

二者必须调用相同的 Application Service：

```
REST Controller ─┐
                 ├─> VocabularyApplicationService ─> Repository
MCP Tool ────────┘
```

禁止：

- MCP Tool 直接调用 Repository；
- REST 与 MCP 各实现一套业务逻辑；
- Controller 或 Tool 中包含持久化和复杂业务规则；
- 前端直接访问数据库；
- 返回 JPA Entity 作为公开 API 或 MCP 输出。

## 4. 核心领域模型

单词和词组统一使用 `VocabularyItem` 建模。

核心字段至少包括：

```
id
term
normalizedTerm
termType
phonetic
partOfSpeech
meaningZh
exampleEn
exampleZh
queryCount
firstQueriedAt
lastQueriedAt
createdAt
updatedAt
```

`termType` 第一版只允许：

```
WORD
PHRASE
```

规则：

1. 用户查询单词时保存单词；
2. 用户查询固定搭配、短语动词、俚语或完整词组时保存词组；
3. 用户在一句例句中询问某个单词时，保存该单词，并将句子作为例句；
4. `normalizedTerm` 用于去重；
5. 同一用户的 `normalizedTerm` 必须唯一；
6. 查询已存在词条时不创建重复记录；
7. 查询已存在词条时必须增加 `queryCount`；
8. 查询已存在词条时必须更新 `lastQueriedAt`；
9. 第一次创建时设置 `queryCount = 1`；
10. 不记录“为什么查询这个词”。

归一化至少处理：

- 去除首尾空格；
- 合并连续空格；
- 转换为小写；
- 保留对实际表达有意义的标点。

不要在没有测试的情况下进行激进词形还原。

## 5. MCP Tool 规则

第一版只实现必要工具：

```
upsert_vocabulary_item
get_vocabulary_item
search_vocabulary_items
list_recent_vocabulary_items
delete_vocabulary_item
```

其中 `upsert_vocabulary_item` 是核心写入工具。

所有 MCP Tools 必须：

- 使用稳定、明确的工具名称；
- 提供准确的 description；
- 使用结构化输入 DTO；
- 使用结构化输出 DTO；
- 执行 Bean Validation；
- 返回稳定的错误码；
- 不返回 stack trace；
- 不在 Tool 中实现业务规则；
- 不因重复请求产生重复词条；
- 不擅自调用外部 LLM；
- 不要求 OpenAI API key 才能启动项目。

MCP Server 第一版不负责生成释义。

释义、音标和例句由调用 MCP Tool 的 AI 客户端提供，服务端负责验证、归一化、去重和持久化。

## 6. REST API 规则

REST API 和 MCP 必须拥有一致的业务语义。

推荐资源路径：

```
POST   /api/vocabulary-items
GET    /api/vocabulary-items/{id}
GET    /api/vocabulary-items
PATCH  /api/vocabulary-items/{id}
DELETE /api/vocabulary-items/{id}
```

API Request 和 Response 使用 DTO，不直接暴露 Entity。

列表接口需要支持合理的：

- keyword search；
- term type filter；
- pagination；
- sort。

统一错误响应至少包括：

```
timestamp
status
code
message
path
fieldErrors
```

## 7. 数据库规则

使用 PostgreSQL 和 Flyway。

禁止把：

```
spring.jpa.hibernate.ddl-auto=update
```

作为正式迁移方案。

必须通过数据库约束保证：

```
(user_id, normalized_term)
```

唯一。

索引必须根据实际查询方式设计，不要预先添加大量无依据的索引。

共享后的 Flyway migration 不得随意修改，应创建新的 migration。

## 8. 前端规则

前端按 feature 组织：

```
src/
├── app/
├── features/
│   ├── vocabulary/
│   └── review/
└── shared/
```

TanStack Query 管理：

- 词汇列表；
- 词汇详情；
- 最近查询；
- 创建、修改和删除 mutation；
- cache invalidation。

URL search params 管理：

- 搜索关键词；
- term type；
- 页码；
- 排序。

局部 UI 状态使用 `useState` 或 `useReducer`。

不要把 API 数据复制进 Redux。

第一版没有明确需求时不使用 Redux Toolkit。

每个异步页面必须处理：

- loading；
- empty；
- validation error；
- network error；
- not found；
- conflict；
- success feedback；
- retry；
- submitting。

## 9. 安全和配置

任何 secret 都不得提交到 Git。

只提交：

```
.env.example
```

数据库密码、API key 和 token 必须通过环境变量提供。

MCP Server 不得把认证信息、连接字符串或完整异常堆栈写入响应。

第一版如果只支持单用户，可以明确使用固定开发用户，但必须在文档中说明，不得伪装成已完成多用户认证。

不得在没有明确需求时擅自实现复杂 JWT 或 OAuth2 系统。

## 10. 开发流程

开始修改前必须：

1. 阅读本文件；
2. 阅读 README；
3. 阅读 `docs/` 中相关架构和契约；
4. 检查当前仓库结构；
5. 检查现有构建、测试和配置；
6. 确认当前真实实现和已知失败；
7. 给出本次任务的最小垂直切片。

优先实现完整垂直切片：

```
Migration
-> Entity / Repository
-> Application Service
-> REST / MCP Adapter
-> Tests
-> Frontend API Client
-> React UI
-> Smoke Test
```

不要一次生成大量未连接页面或空壳类。

## 11. 测试要求

后端至少覆盖：

- 新建单词；
- 新建词组；
- normalized term 去重；
- 重复查询增加 queryCount；
- 重复查询更新 lastQueriedAt；
- validation failure；
- Repository integration；
- Flyway migration；
- MCP Tool 调用；
- REST 与 MCP 调用相同 Service。

前端至少覆盖：

- 列表 loading；
- empty state；
- error state；
- 搜索；
- 创建词条；
- 重复提交禁用；
- mutation success；
- mutation failure。

必须至少执行一次真实 MCP smoke test，验证 MCP Client 能够调用 Tool 并在 PostgreSQL 中写入数据。

Mock 测试不能替代真实联调。

## 12. 验证命令

完成适用修改后运行：

```
cd backend
./mvnw test
./mvnw package
cd frontend
npm ci
npm run lint
npm run typecheck
npm test
npm run build
```

涉及数据库时运行 PostgreSQL 和 migration。

涉及 MCP 时执行真实 MCP client smoke test。

不能运行的命令必须明确报告原因，禁止声称未经执行的命令已经通过。

## 13. Git 规则

- 不修改无关文件；
- 不覆盖用户已有修改；
- 不提交 secret；
- 不执行破坏性 Git 命令；
- 未经用户明确要求，不得自动 commit；
- 完成后提供建议 commit message，但不自行提交。

## 14. 完成报告

最终报告必须包含：

1. 修改文件；
2. 核心设计决定；
3. 数据库迁移；
4. REST endpoint；
5. MCP Tools；
6. 实际执行的命令；
7. 每个命令的真实结果；
8. smoke test 结果；
9. 未完成项和 blocker；
10. 不得隐瞒错误或失败。