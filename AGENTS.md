# JetLinks Project Template Agent Guide

## Shared Skills First

JetLinks 二开使用[共享技能仓库](https://github.com/jetlinks/jetlinks-develop-skills)，不在本仓库维护通用技能。先检查当前会话。任务明确时直接用对应的 `jetlinks-*`，入口不清楚或需跨场景分流时用 `jetlinks-router`。只为实际涉及的决策补充技能。

缺少所需技能时先用 `$skill-installer` 从共享仓库自动安装，优先安装路由及所需领域技能，按需补齐引用依赖。仅在安装器不可用、安装失败或会话无法加载时说明阻塞，必要时提示重启 Codex。

## Repo Scope Routing

- 本仓库是二开脚手架。先看根 `README.md`、`pom.xml`、`.gitmodules` 与[二次开发与多租户最佳实践](docs/development-best-practices.md)，核对实际启用的 Maven profile、资源和子模块。
- Java 21。根 `pom.xml` 使用 `jetlinks.pro.version` 导入 `jetlinks-parent` BOM，应用版本与平台版本分开维护。标准模块源码未检出时查依赖源码、公开命令契约或对应版本仓库。
- 默认 `standalone` 构建 `microservices/api-gateway-service/` 和 `bootstrap/`，由网关对外提供入口。拆分模式使用 `microservice`，不要让两种模式的核心服务加入同一集群。`shared-resources/` 按服务职责装配设备指标和签发服务开发配置。
- 启动模块默认启用 Maven `saas` profile。独立部署无需运营中心时，用 `-Dsaas.enabled=false` 清理重建。只在整合服务或拆分版认证服务配置 agent，不引入运营控制端 `saas-manager`。修改装配时检查两种部署形态及 SaaS 开关组合。
- 二开业务实现归 `modules/`，独立应用可在 `microservices/` 下建立自己的启动模块。示例见 `modules/examples/`、`modules/examples/mvc-service/` 和 `microservices/demo-service/`。标准启动模块的依赖清单仅供平台装配参考。
- 标准对象扩展使用业务关联表和对象 ID，通过公开命令获取标准数据和执行操作，保留身份及权限上下文。业务实体复用 `ExtendableEntity`、`@Asset` 和 `AssetsHolder`，不手写平行的租户、部门或创建人过滤。
- 前端在 `runtime-ui/` 安装依赖、启动与构建。二开页面放在 `runtime-ui/modules/` 的独立模块，复用平台菜单、权限、路由和组件，权限标识与后端资源及操作一致。先检查子模块规则和导出，按锁定提交初始化，不统一推进远端指针。不要为单一场景修改前端壳或共享模块。
- 前端页面选型、交互和实现直接使用 `jetlinks-web`。选壳层时先核对本地布局与组件，视觉打磨结合 `frontend-design`，沿用当前工作区和 Ant Design 风格。`microservices/ui-service` 和 `bootstrap` 的 `ui` profile 用于装配已发布的静态资源。

## 平台通用对象能力的模块边界

以下职责属于平台上游。模板通过公开契约使用这些能力，不在业务模块中复制实现。

- 通用语义及注解在 `jetlinks-core` 定义，参考 `PropertyReference`、`FunctionSemantics`。注解只描述语义，不引用上层组件的解析器、查询实现或管理服务。
- 通用对象能力归 `common-component` 或 `relation-component`。跨对象复用的基础机制放在 `common-component`，对象类型、关系、归属等公共契约和操作放在 `relation-component`。
- `ontology` 只负责组织和管理这些能力，例如配置、修订和管理接口。通用对象能力及语义注解不得定义在 `ontology-component` 或 `ontology-manager`。业务模块声明和使用通用能力时无需依赖本体模块。

## JSON 使用约束

- 新增和调整代码避免直接使用 Fastjson，优先复用当前层的 `ObjectMappers` / Jackson；已有 `JSONObject` 接口、序列化注解及旧数据格式等必要兼容用法保留，不做破坏性替换。

## Search Baseline

- 搜索默认排除 `node_modules/`、`dist/`、`target/`、`coverage/`、`.idea/`、`.git/`。
- 不把三方依赖里的 `docs/`、示例代码、生成产物当作业务文档或业务实现。
- 不要忽略 `.gitmodules` 定义的子模块根目录；它们同样属于当前仓库事实来源。
- 先看目标模块已有的 `README.md`、`docs/plans/README.md`、功能说明或索引文档，再看相近历史文档，最后回到当前代码确认真实实现。
- 历史文档只用于加速理解；当前代码、配置、资源目录和相邻模块才是最终事实来源。

## Task Level

- S 包括答疑、审查、排障、单点修复和低风险小改。
- M 包括边界明确的单模块多文件功能开发或重构。
- L 包括跨模块、前后端联动、接口、事件、数据结构变更和架构调整。

## Plan-First Execution Gate

开始实现前判断任务级别。M / L、需求仍在变化、用户要求先看方案、多子任务或分阶段交付、有多种实现方案，或影响接口、数据结构、事件、权限、配置、菜单、路由或兼容性时，先计划并等待用户确认。其余 S 级任务、范围明确的低风险修复、纯文档小改和格式调整可简短计划后直接做。发现方案分歧、风险升级或需求变化时切回先确认流程。

1. 优先使用可用的系统 Plan 模式，否则手动执行同一流程。计划包含目标、影响范围与责任模块、明确不做的内容、实施步骤、风险或待确认点、验证方式。
2. 需要确认时，先将精简计划写入本次要更新的原始文档，遵循下方 README 例外。无合适载体才新增精简专题文档。摘要说明步骤、边界和待确认点，获确认后再实施代码、配置或文档修改。
3. 需求变更影响范围、方案、步骤顺序或风险判断时，更新同一计划并再次确认。

## Documentation Update Policy

### README 文档边界

- README 只保留长期有效的模块职责、使用方式、行为契约和文档入口，不记任务流水。
- 测试次数与结果、单次验证命令、复现过程、临时计划、提交号、PR 地址和交付进度放在 PR 描述或 CI 中，不写入 README。
- 本文件关于计划和验证结果、commit hash、PR 地址的回填要求不适用于 README；不得为满足留痕要求向 README 追加这些内容。

### 更新范围与载体

代码、配置、接口、数据结构、页面交互、字典或业务规则实际改变，仓库结构、模块边界、工作流变化，或影响后续落点、兼容、验证或交付判断时同步文档。纯答疑、审查、排障、同步、合并、变基、提交 PR、纯格式或注释调整和临时分析，默认不在 `docs/plans/` 留记录。

优先原位更新模块说明、接口文档或已有索引。仓库级规则用根目录对应的权威文档。`docs/plans/README.md` 用作索引，不建立逐任务流水或固定归档流程。

- S 级通常只补已有说明，无行为变化可不写。M 级更新责任模块原文档，无合适位置且有长期复用价值才补专题文档。
- L 级同时更新相应的 `docs/plans/README.md` 索引。跨模块且长期复用的决定才另写决策文档。

### 实施与回填

需同步文档时，先在目标文档说明精简计划、范围或实现入口。方案和实现变化回写原处，与实现同批提交。除 README 外，写明目标或结论、影响范围与责任模块、关键代码路径、验证结果或待验证风险。已有提交号和 PR 链接时补回同一文档，不另建验证记录。

项目文档与经验沉淀分开。仅有稳定、可复用且非显然的经验时使用 `jetlinks-capture`。先提出建议，获用户确认后再写入 `.ai/`、playbook 或共享技能。

## Delivery And Verification

在连贯阶段末集中验证，不逐操作构建。遵循当前领域技能。涉及提交、推送、PR、测试证据或交付文案时先用 `jetlinks-delivery`。

- 后端记录编译、测试结果及关键接口、事件、数据结构影响。
- 前端记录 lint、类型检查、构建结果及关键页面或交互验证。优先使用 Codex 内置浏览器，仅在其无法完成时使用外部浏览器。
- 全栈覆盖两端，并核对接口契约、字段命名、枚举、字典和值域。

按上述文档边界回填。环境受限时在本次更新的文档中注明待执行命令、未验证项和剩余风险，遵守 README 例外。
