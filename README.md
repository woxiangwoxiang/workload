# 教师工作量信息化管理系统（Workload 1.6）

面向高校院系构建的前后端分离**教师工作量信息化管理系统**，覆盖教学、教研、科研与管理服务四大维度的工作量采集、审核、绩点划拨、年度自动汇总及酬金统计，同时内置 RBAC 权限管理、Excel 批量导入导出、系统监控、AI 问答助手与在线代码生成器。

---

## 一、技术栈

### 后端
- **核心框架**：Java 17、Spring Boot 3.5.0
- **持久层与数据库**：MyBatis-Plus 3.5.12、MySQL 8.x、Druid 1.2.19
- **缓存与权限认证**：Redis、Sa-Token 1.36.0（`sa-token-redis-jackson`）、RSA 加密登录（Spring Security Crypto）
- **数据与文档处理**：EasyExcel 3.1.2（批量导入导出）、SpringDoc OpenAPI / Swagger UI、Thumbnailator（图片压缩）、Jsoup（XSS 清洗）
- **AI 与实时通信**：Spring AI 1.0.0（支持 Ollama 本地模型与 DeepSeek API 流式对话）、WebSocket、Spring Mail（邮箱验证码）
- **运维监控与工具**：OSHI（CPU / 内存 / 磁盘采集）、Hutool、Velocity（代码生成模板）、Screw（数据库文档生成）

### 前端（`app_ui`）
- **核心框架**：Vue 3.5、Vite 6.3、Vue Router 4、Pinia 2
- **UI 与可视化**：Element Plus、Ant Design Vue 4、TDesign Vue Next（含 `@tdesign-vue-next/chat`）、Tailwind CSS 3、ECharts 5
- **编辑器与工具**：Axios、JSEncrypt、WangEditor 5、AIEditor、`md-editor-v3`、`@stomp/stompjs`

---

## 二、核心功能模块

### 1. 教学工作量管理
| 模块 | 接口前缀 | 功能说明 |
| :--- | :--- | :--- |
| 本科教学工作量 | `/ugcaculate` | 本科课程（公共课、专业课、实践环节等）教学工作量录入、核对与审核 |
| 研究生教学工作量 | `/postgraduate` | 研究生课程教学工作量管理与审核 |
| 导师指导工作量 | `/pgworkload` | 研究生导师指导工作量记录与统计 |
| 毕业设计 | `/bs` | 本科毕业设计指导工作量管理 |
| 管理服务绩点 | `/msworkload` | 院系行政管理与公共服务类绩点管理 |
| 教学绩点划拨记录 | `/detailjx` | 支持将已确认的教学/毕设等工作量向协作教师划拨，并自动校验划拨总额上限 |
| 教学工作量汇总 | `/jxsummary` | 按工号与统计年度自动汇总各项已审核/确认无误的教学工作量与划拨绩点 |

### 2. 教研工作量管理
| 模块 | 接口前缀 | 功能说明 |
| :--- | :--- | :--- |
| 教学类项目 | `/teachproject` | 教改及各类教学建设项目申报与工作量记录 |
| 教学论文 | `/jypaper` | 教学研究论文信息管理 |
| 著作及教材 | `/book` | 出版教材与学术著作管理 |
| 教学成果 | `/jyaward` | 各类教学成果奖励记录 |
| 教学平台 | `/jyplatform` | 教学基地、实验教学示范中心等教学平台管理 |
| 教研绩点划拨记录 | `/detailjy` | 教研类项目/成果绩点向团队成员分配及审核记录 |
| 教研工作量汇总 | `/jysummary` | 按年度自动聚合未划拨归属绩点及审核通过的教研划拨绩点 |

### 3. 科研工作量管理
| 模块 | 接口前缀 | 功能说明 |
| :--- | :--- | :--- |
| 纵向项目 | `/zprojects` | 国家级、省部级等纵向科研项目工作量管理 |
| 横向项目 | `/hprojects` | 企事业单位委托横向科研项目工作量管理 |
| 科研论文 | `/paperinfo` | 科研学术论文收录与绩点管理 |
| 高被引/热点论文 | `/hcpaper` | 高被引及热点论文专项统计 |
| 科研成果 | `/achievement` | 科研奖项、专利及其他科研成果管理 |
| 科研平台 | `/kyplatform` | 重点实验室、研究院等科研平台管理 |
| 科研绩点划拨记录 | `/detailky` | 科研项目/论文/成果绩点二次划拨与审核 |
| 科研工作量汇总 | `/kysummary` | 按年度自动聚合六大类科研绩点及团队划拨记录，防止重复统计 |

### 4. 基础数据与业务协同
- **基础档案**：教师目录（`/teacher`）、教师详细信息（`/teacherinfo`）、课程目录（`/course`）、班级组成（`/classroom`）
- **酬金管理**（`/feeinfo`）：教师工作量对应酬金明细的维护、查询与批量导入导出
- **反馈修改**（`/feedback`）：教师对工作量核算数据提出异议反馈与管理员处理流转
- **通用能力**：业务模块普遍支持多条件分页筛选、增删改查、批量删除以及 **EasyExcel 批量导入 / 导出**

### 5. 系统管理与安全
- **认证与安全**（`/auth`）：图形验证码、RSA 公钥加密登录、Sa-Token 会话管理、注册、修改密码、QQ 邮箱验证码找回密码、管理员强制下线；全局集成基于 Jsoup 的 XSS 清洗过滤器
- **RBAC 权限体系**：用户管理（`/user`）、角色管理（`/role`）、菜单与按钮权限管理（`/permission`），按角色区分管理员与教师数据视角
- **通用配置**：数据字典（`/dict`）、系统公告（`/notice`）、文件上传与管理（`/file`，支持图片压缩）

### 6. 系统监控与开发工具
- **系统监控**：
  - 服务器状态监控（`/system/resource`，CPU / 内存 / 磁盘仪表盘）
  - 在线用户监控（`/user/onlinepage`）
  - 操作日志与按日访问趋势图（`/log`、`/log/echarts/{currentDay}`）
  - Druid SQL 连接池监控、Redis 缓存监控、Swagger / OpenAPI 在线接口文档
- **AI 助手**（`/ai/stream/{modelType}/{prompt}/{deepThink}` & `/history`）：
  - 基于 Spring AI，支持 **Ollama（如 `deepseek-r1:8b`）** 与 **DeepSeek API（`deepseek-chat`）** 流式对话、自定义深度思考模式及聊天记录保存
- **代码生成器**（`/generator` & `/record`）：
  - 支持读取数据库表结构、通过 SQL 或 AI 辅助快速生成前后端 CRUD 代码，并记录生成历史

---

## 三、项目目录结构

```text
workload1.6/
├── pom.xml                                    # Maven 后端依赖与构建配置
├── sql/                                       # 数据库初始化与业务 SQL 脚本
│   ├── authority-new.sql                      # 完整数据库结构与初始数据
│   ├── authority-2026.0.4.sql                 # 基础权限系统表结构与数据
│   └── sys_jxcaculate.sql                     # 工作量相关业务表脚本
├── src/main/
│   ├── java/com/example/authority/
│   │   ├── AuthorityApplication.java          # Spring Boot 启动类
│   │   ├── annotations/ & aspect/             # 自定义注解与 AOP 切面（日志等）
│   │   ├── config/                            # Sa-Token、MyBatis-Plus、Redis、AI、WebSocket、Swagger 等配置
│   │   ├── controller/                        # 41 个业务与系统控制器
│   │   ├── entity/                            # 数据库实体与 DTO
│   │   ├── mapper/ & service/                 # MyBatis-Plus 持久层与服务层
│   │   ├── filter/ & interceptor/ & handler/  # XSS 过滤、拦截器与全局异常处理
│   │   └── utils/                             # RSA、Redis、邮件、XSS 等工具类
│   └── resources/
│       ├── application.yml                    # 环境切换配置（默认 prod）
│       ├── application-dev.yml                # 开发环境配置
│       ├── application-prod.yml               # 生产环境配置
│       ├── mapper/                            # MyBatis XML 映射文件
│       └── templates/                         # Velocity 代码生成模板
└── app_ui/                                    # Vue 3 + Vite 前端工程
    ├── package.json                           # 前端依赖与脚本
    ├── vite.config.js                         # Vite 服务与代理配置
    ├── .env.dev / .env.prod                   # 前后端接口与界面品牌环境变量
    └── src/
        ├── views/backend/                     # 教学、教研、科研、汇总、酬金、反馈等业务页面
        ├── views/system/                      # 首页仪表盘、用户、角色、菜单、字典、公告、文件管理
        ├── views/monitor/                     # 在线用户、日志、缓存、Druid、Swagger 监控页面
        ├── views/tools/                       # AI 助手、代码生成器与生成记录页面
        ├── router/ & stores/ & utils/         # 路由、Pinia 状态管理、Axios 封装与导出工具
```

---

## 四、快速开始

### 1. 环境要求
- **JDK**：17 及以上
- **Maven**：3.8 及以上
- **MySQL**：8.0 及以上
- **Redis**：6.0 及以上
- **Node.js**：18 及以上（推荐使用 `npm` 或 `pnpm`）

### 2. 初始化数据库
1. 在 MySQL 中创建数据库（例如 `workload`，字符集 `utf8mb4`）。
2. 导入 `sql/` 目录下的 SQL 初始化脚本（优先参考 `sql/authority-new.sql` 及 `sql/sys_jxcaculate.sql`）。

### 3. 配置并启动后端
1. 根据本地环境修改 `src/main/resources/application-dev.yml`（或 `application-prod.yml`）中的配置项：
   - `spring.datasource`：MySQL 连接地址、端口、库名、用户名与密码
   - `spring.data.redis`：Redis 主机、端口、数据库索引与密码
   - `files.upload.path` / `files.upload.urlprefix`：本地文件上传存储路径与访问前缀
   - `spring.mail`（可选）：邮件通知与验证码发送的 SMTP 配置
   - `spring.ai`（可选）：Ollama 地址与模型名称，或 DeepSeek API Key
2. 本地开发时可将 `src/main/resources/application.yml` 中的 `spring.profiles.active` 设为 `dev`，或直接通过命令行启动：

```bash
# 运行开发模式
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# 打包生产 Jar
mvn clean package -DskipTests
```

后端默认监听端口 **`9090`**，统一上下文路径为 **`/api`**：
- API 基础地址：`http://localhost:9090/api`
- Swagger 接口文档：`http://localhost:9090/api/swagger-ui/index.html`
- Druid 监控面板：`http://localhost:9090/api/druid/`

### 4. 配置并启动前端
1. 进入前端目录 `app_ui/`，根据实际后端地址修改 `.env.dev` / `.env.prod` 中的 `VITE_API_URL` 和 `VITE_WS_URL`。
2. 安装依赖并启动开发服务器：

```bash
cd app_ui
npm install        # 或 pnpm install
npm run dev        # 默认运行在 http://localhost:31480
```

3. 构建生产环境静态资源：

```bash
npm run build      # 输出至 app_ui/dist 目录
```

---

## 五、安全与部署建议

- 生产环境部署前，请务必修改默认数据库连接密码、Redis 密码、Druid 控制台账号密码及邮箱授权码，建议通过**环境变量或外部配置文件**注入，避免明文凭据提交至公开仓库。
- `app_ui/.env.prod` 与 `files.upload.urlprefix` 需同步调整为正式域名或服务器地址，并通过 Nginx 反向代理前端静态资源与后端 `/api`（含 WebSocket）请求。
