# JetLinks 项目脚手架 · 2.21

本模板用于在 JetLinks 平台上开发独立业务应用。默认采用**独立网关 + 整合服务**，也支持拆分微服务。两种方式都从网关 `8800` 访问，默认启用 SaaS。

## 开发边界

| 要做的事 | 代码放在哪里 | 使用约定 |
| --- | --- | --- |
| 实现业务功能 | [modules/](modules/) | 应用维护自己的实体、表和业务规则。扩展设备等标准对象时，用对象 ID 关联，通过公开命令查询和操作，保留身份与权限上下文。 |
| 启动独立应用 | [microservices/](microservices/) 下的独立目录 | 只装配应用所需模块，通过服务发现加入平台集群。不要把业务实现写进网关、认证、IoT 等标准服务。 |
| 开发页面 | [runtime-ui/modules/](runtime-ui/modules/) 下的独立模块 | 复用前端壳、路由、菜单和权限组件。`index.ts` 注册路由，`baseMenu.ts` 提供菜单。 |
| 调整平台装配 | [bootstrap/](bootstrap/)、[microservices/](microservices/)、[shared-resources/](shared-resources/) | 分别维护整合服务、网关及拆分服务、按需共享的配置。平台依赖由根 [pom.xml](pom.xml) 的 `jetlinks.pro.version` 和 `jetlinks-parent` BOM 管理。 |

**业务开发统一使用平台的本体对象语义声明。** 业务模块复用 `jetlinks-core` 的语义注解和 `relation-component` 的公开契约，不直接依赖 `ontology-*`。

- 新业务对象通过 `RelationObjectProvider` 声明类型和关系。为已有对象补充属性或动作时，使用 `@ObjectSupport` 复用原对象身份。
- 例如，巡检记录在业务表中保存 `deviceId`，用 `@PropertyReference(targetType = "device")` 声明设备引用。设备名称和状态仍通过公开命令读取，不修改标准设备表或跨服务联表。详见[业务字段扩展](docs/development-best-practices.md#业务字段扩展)。
- 对外开放的对象功能用 `@FunctionSemantics` 区分查询（`FunctionKind.query`）和动作（`FunctionKind.action`）。业务模块负责实现和授权校验。

前端菜单和按钮的 `permission`、`actions` 对应后端资源和操作。后端同时校验功能权限与资产数据权限，业务实体和接口复用 `ExtendableEntity`、`@Asset`、`AssetsHolder`。

## 构建与启动

准备 Java 21、Maven 和 Docker Compose。在 `~/.m2/settings.xml` 中为仓库 ID `jetlinks` 配置可下载 `2.21.0-SNAPSHOT` 的凭据。新项目可从 [GitHub 模板](https://github.com/jetlinks-v2/jetlinks-project-template/generate) 创建并包含 `2.21` 分支，或直接克隆该分支。

以下命令启动默认整合版。接入运营中心时，先配置下方的 agent 环境变量。**本地独立运行**时，使用 `mvn -Dsaas.enabled=false clean package` 构建，避免 agent 持续重试连接。

```bash
git clone -b 2.21 --single-branch -o template git@github.com:jetlinks-v2/jetlinks-project-template.git my-project
cd my-project
mvn clean package
docker compose -f bootstrap/docker-compose.yml up -d --build --wait
curl -f http://localhost:8800/system/config/front
```

Compose 会启动 Redis、TimescaleDB 和 Elasticsearch。网关通过集群发现 `all-in-one-service:8200`。从旧版迁移时，将前端和反向代理的入口从 `8844` 改为 `8800`。**整合服务和拆分版核心服务不能在同一集群混跑。**

| 部署方式 | SaaS（默认） | 不接入运营中心 | Compose 文件 |
| --- | --- | --- | --- |
| 整合版（默认） | `mvn clean package` | `mvn -Dsaas.enabled=false clean package` | [bootstrap/docker-compose.yml](bootstrap/docker-compose.yml) |
| 拆分版 | `mvn -Pmicroservice clean package` | `mvn -Pmicroservice -Dsaas.enabled=false clean package` | [microservices/docker-compose.yml](microservices/docker-compose.yml) |

按所选方式构建，再将启动命令中的 `-f` 路径换成对应文件。切换 profile 时保留 `clean` 并重建镜像，避免沿用旧资源。

- **巡检和工单中心**在整合版由 `bootstrap` 装配，在拆分版由 [business-service](microservices/business-service/) 提供。构建时加 `-DskipWorkorderCenter` 可仅关闭工单中心。详见[服务与路由](docs/development-best-practices.md#巡检与工单中心)。
- **本地调试**时在各服务的 `application-local.yml` 覆盖数据库、Redis 和集群参数。先启动网关，再启动整合服务或拆分服务。默认集群种子为 `127.0.0.1:18800`。Compose 使用 `default,prod`，不加载本地覆盖。
- **已有数据库**需为整合版 AI 检索安装 pgvector，并在业务库执行 [init-vector.sql](bootstrap/init-vector.sql)。整合版 Compose 首次创建数据库时自动执行。
- **SaaS 接入**由 Maven `saas` profile 装配。运营中心单独部署，仅在整合服务或拆分版认证服务注入 `JETLINKS_SAAS_AGENT_SERVER_URI`、`JETLINKS_SAAS_AGENT_ACCESS_ID`、`JETLINKS_SAAS_AGENT_ACCESS_KEY`。地址须从服务所在容器可达。普通多租户应用可独立装配租户能力。详见 [agent 配置与验收](docs/development-best-practices.md#接入-saas-的-agent-配置)。

## 前端开发

使用 Node.js ≥ 22.18 和 pnpm 10。在项目根目录按锁定提交初始化子模块，然后进入前端工作区。

```bash
git submodule update --init --recursive
cd runtime-ui
pnpm install
```

前端开发默认启用 SaaS，使用 `pnpm dev` 启动，使用 `VITE_APP_ENVIRONMENT=saas pnpm build` 构建。前端配置独立于后端 Maven profile。后端关闭 SaaS 时，排除前端 SaaS 扩展并清空环境标识。

```bash
pnpm -F jetlinks-web-core dev -- --exclude-modules saas-runtime-ui --VITE_APP_ENVIRONMENT=
# 需要打包时执行
pnpm -F jetlinks-web-core build -- --exclude-modules saas-runtime-ui --VITE_APP_ENVIRONMENT=
```

默认访问 [localhost:9666](http://localhost:9666)，开发代理指向 `http://127.0.0.1:8800`。端口和代理地址见 [runtime-ui/.env.development](runtime-ui/.env.development)。

## 开发第一个应用

参考[业务模块](modules/examples/demo-manager/)、[启动服务](microservices/demo-service/)和[前端模块](runtime-ui/modules/jetlinks-demo-ui/)。在根 POM 中将自己的业务模块和启动服务加入同一个 profile。

```bash
# 在仓库根目录构建示例
mvn -Pdemo -pl microservices/demo-service -am verify
# 配好数据库、Redis、集群和 JWT 公钥后启动
java -jar microservices/demo-service/target/application.jar
```

示例通过网关访问 `/demo/record`。更多示例见 [modules/examples/](modules/examples/)。接入 SaaS 应用菜单时，按[测试环境操作指南](docs/新增应用本地接入SaaS测试环境操作指南.pdf)配置订阅、应用实例与角色。

## JWT 密钥与生产环境

> [!WARNING]
> 模板的开发密钥已公开，`prod` 不会自动换钥。每个生产环境必须使用独立的 RSA 密钥对（至少 2048 位），通过部署环境或 Secret 注入，禁止提交私钥。

- `JWT_PRIMARY_KEY` 为 PKCS#8 DER 私钥的单行 Base64，仅注入整合服务或拆分版认证服务。
- `JWT_PUBLIC_KEY` 为配套的 X.509/SPKI DER 公钥的单行 Base64，同步到所有验签服务。
- 每个环境设置独立的 `RPC_TOKEN`，同一集群的所有节点保持一致。

依赖版本兼容、部署与租户约定见[二次开发与多租户最佳实践](docs/development-best-practices.md)。使用 AI 辅助开发时先读 [AGENTS.md](AGENTS.md)。
