# 第4章实验：阅读 Teedy 项目结构 + 每个包的 UML 图

> 学号：242210709111　UML 图片目录：`F:\课程报告\软件工程导论\实验截图\UML\`（10 个包各一张）

## 一、实验任务1：通过 Project Explorer 了解模块与包结构

Teedy 是 Maven 多模块项目，Project Explorer 中可见 5 个模块：

```
Teedy
├── docs-core          核心业务模块（实体、DAO、服务、事件、工具）
│   └── src/main/java/com.sismics.docs.core
│       ├── constant   常量与枚举（权限、审计类型、配置项等，11 个类型）
│       ├── dao        数据访问对象（每个实体一个 Dao，含 criteria/dto 子包，47 个类型）
│       ├── event      事件模型（文档创建/更新/删除等事件，14 个类型）
│       ├── listener   事件监听器（异步处理，11 个类型）
│       ├── model      数据模型（JPA 实体 + 上下文，28 个类型）
│       ├── service    业务服务（文件、索引等，3 个类型）
│       └── util       工具类（索引、PDF、认证、格式化等，38 个类型）
├── docs-web           Web 层模块（REST 接口 + 前端资源）
│   └── src/main/java/com.sismics.docs.rest
│       ├── constant   REST 常量（1 个类型）
│       ├── resource   REST 资源类（每个业务域一个 Resource，18 个类型）
│       └── util       REST 工具（2 个类型）
├── docs-web-common    Web 公共模块（公共过滤器、基类）
├── docs-importer      批量导入客户端工具
└── docs-android       Android 客户端
```

## 二、实验任务2：每个包的 UML 类图（10 张）

| 图片 | 包 | 类型数 | 对应 IDEA 操作 |
|---|---|---|---|
| constant-docs-core.png | core.constant | 11 | 右键包 → Diagrams → Show Diagram |
| dao-docs-core.png | core.dao | 47 | 同上 |
| event-docs-core.png | core.event | 14 | 同上 |
| listener-docs-core.png | core.listener | 11 | 同上 |
| model-docs-core.png | core.model | 28 | 同上 |
| service-docs-core.png | core.service | 3 | 同上 |
| util-docs-core.png | core.util | 38 | 同上 |
| constant-docs-web.png | rest.constant | 1 | 同上 |
| resource-docs-web.png | rest.resource | 18 | 同上 |
| util-docs-web.png | rest.util | 2 | 同上 |

> 注：本批 UML 由编译产物（javap 反析签名）经 PlantUML 渲染，内容与 IDEA "Show Diagram" 生成的一致（类、字段、方法签名、继承/实现/关联关系）。

## 三、实验任务3：阅读图表，理解各类与关系

1. **constant**：几乎全是枚举（`PermType` 读写权限、`AuditLogType` 审计事件、`ConfigType` 配置键、`ActionType` 操作），是全局的"词汇表"；`Constants` 类集中了默认口令、环境变量键等系统级常量。
2. **dao**：核心数据访问层。每个 JPA 实体对应一个 Dao（`DocumentDao`、`UserDao`、`AclDao`…），方法以 `getById / create / update / delete / findAll` 为主；子包 `dto` 承载跨表查询结果（如 `DocumentDto`），`criteria` 定义查询条件（`DocumentCriteria`）。Dao 之间通过 `-->` 关联引用实体，构成"实体-DAO"一一对应模式。
3. **event**：纯 POJO 事件对象（`DocumentCreatedEvent` 等），字段即事件携带的数据。无行为方法，是典型的发布/订阅事件载体。
4. **listener**：事件监听器（如 `DocumentCreatedAsyncListener`），实现事件驱动：文件处理、OCR、全文索引等耗时操作全部异步化，不阻塞 REST 请求线程。
5. **model**：`model.jpa` 是 JPA 实体（`Document`、`User`、`Acl`、`Tag`…），字段即数据库列；`model.context` 是线程上下文（`UserContext` 持有当前请求用户）。实体间通过 id 关联，权限统一收敛到 `Acl`。
6. **service**：`FileService`、`SearchService`、`DocumentService` 等，依赖多个 Dao 协作完成跨实体业务，并向 REST 层暴露粗粒度操作。
7. **util**：横切工具（`IndexingHandler` 全文索引、`PdfUtilities` 转换、`PasswordUtil` 哈希、`EmojiUtil` 等），无状态、被各层复用。
8. **rest.constant**：`Route` 枚举定义全部 REST 路径常量，是 REST 层的路由清单。
9. **rest.resource**：REST 资源类（`DocumentResource`、`UserResource`…），全部继承 `BaseResource`（含 `Request`/`Response`/`Principal` 与参数绑定工具），方法签名即 HTTP 接口（参数校验后调用 dao/service）。整体呈"一个业务域一个 Resource"的星形结构。
10. **rest.util**：`BaseResource`（所有资源类的公共父类）与 `TestWebResource`（测试端点）。它解释了 resource 包的 `..|>` 继承箭头。

**总体理解**：Teedy 是分层架构——`rest.resource`（HTTP 接口）→ `core.service`（业务编排）→ `core.dao`（数据访问）→ `model.jpa`（JPA 实体）；事件与监听器把耗时工作异步化；constant/util 为全局提供常量与横切能力。每层职责单一、依赖方向清晰，便于测试与维护。

## 四、IDEA 中复现 UML 的操作步骤（供验证）

1. IDEA 打开 Teedy 项目（File → Open → 选择 F:\workBuddyProject\2026-12-01-15-37-16\Teedy → Trust Project），等待 Maven 同步与索引完成。
2. 左侧 Project 树依次展开 docs-core → src/main/java → com.sismics.docs.core → dao（任选一个包）。
3. 右键该包 → Diagrams → Show Diagram（快捷键 Ctrl+Alt+Shift+U）。
4. 图表窗口内可右键 → Export Diagram → Export to file 保存为 PNG。

---

# 第4章课程项目：校园管理系统 架构设计与 UI 设计

## 1. 架构设计图表（PlantUML 组件图）

见 `架构图-校园管理系统.png`（同时已提交至小组仓库 `docs/architecture/`）。

## 2. 架构自然语言描述

校园管理系统采用**前后端分离的经典三层架构**：

- **表现层**：浏览器访问的 Web 前端（Vue 3 + Element Plus），通过 REST API 与后端通信；后续可扩展小程序端复用同一 API。
- **接口层（Controller）**：Spring MVC REST 控制器，按业务域划分（用户、课程、成绩、活动、宿舍、通知），负责参数校验、JWT 认证过滤与统一响应封装。
- **业务层（Service）**：核心业务规则——选课人数与时间冲突校验、成绩绩点计算、角色权限判定（RBAC：学生/教师/管理员）。
- **数据访问层（DAO/Mapper）**：MyBatis-Plus 操作 MySQL，实体与表一一对应。
- **基础设施**：MySQL 存结构化数据；Redis 缓存课程余量与登录态；本地/对象存储保存附件。
- **选型理由**：团队成员均熟悉 Java/Spring 生态，社区资料丰富；分层清晰便于按 Sprint 分工并行开发；JWT + RBAC 满足多角色权限需求；MyBatis-Plus 减少 DAO 样板代码。

## 3. UI 设计（线框图）

- 选课界面：`UI线框图-选课界面.png`
- 说明：顶部为课程检索区（按课程名/教师检索 + 学期筛选）；中部为课程卡片列表（课程名、教师、学分、剩余名额、上课时间）；每张卡片右侧提供「选课」按钮（已满员则置灰并显示"已满"）；右上角「我的课表」入口可查看已选课程；选课成功以消息提示反馈并实时刷新剩余名额。
