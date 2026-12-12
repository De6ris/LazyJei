# LazyJei 代码约定

## 入口与平台

- 延续 DebrisClient1.12 的组织方式。根包存放模组常量、`Platform` 和 `ModReference`，`forge.ModImpl` 负责 Forge 生命周期和事件注册。
- Minecraft 客户端状态、客户端任务调度及 Forge 模组查询统一通过 `Platform`。通过 `ModReference.hasMod` 检查可选模组是否存在。
- Forge 界面事件、JEI 集成逻辑和 Mixin 按职责放入独立包。Forge 入口与尚未加载的可选模组类保持隔离。

## Mixin 与方法

- 禁用反射。私有成员优先使用 `@Accessor`、`@Invoker` 或 `@Shadow`，针对明确的调用点使用 Mixin 注入。
- 禁用 `@Redirect`。包装或延后调用时优先使用 `@WrapOperation`，保留的调用通过 `Operation.call` 执行。只调整表达式结果时使用 `@ModifyExpressionValue`。
- Minecraft 输入、渲染和 JEI 内部状态修改优先使用 Mixin 或公开事件。只有确认 Mixin 的加载时序不足以覆盖目标时才引入 ClassTransformer，并记录原因。
- 用短方法描述独立职责，及早返回，避免在钩子中堆叠分支。注入点应明确对应目标版本，更新依赖时检查签名和时序。
- 使用 Java 8 语法、四空格缩进、显式导入。语言字符串放在模组资源中。

## 构建

- 复用 DebrisClient1.12 的 Gradle、RetroFuturaGradle、映射与 MixinBooter 版本。优先验证当前 Gradle 缓存；本机绝对路径只用于本地验证。
- 声明运行时依赖时同时核对 Forge 独立依赖版本和 Cleanroom 内置模组报告的版本。

## JEI 集成

- JEI 是必需依赖。通过 MixinBooter 的连接器在模组发现阶段启用 JEI Mixin。优先使用已验证版本的共同签名。调用迁移时声明各版本的精确目标，共用处理方法，并保留关键调用的命中校验。升级 Gradle 中的 JEI 版本后，用同一份 LazyJei 构建验证新版本和已适配版本。
- 可选联动使用独立的 Mixin 配置和编译依赖，通过 `ModReference.earlyHasMod` 检查所需模组后启用。通过联动方持有的 JEI 运行时判断其是否已收到初始化回调。
- 生命周期与界面状态由客户端线程管理。后台任务仅维护扫描工作与线程间可见的进度，完成后通过客户端任务发布 JEI 运行时和事件处理器。
- JEI 的线程断言只对负责初始化的后台线程放行。初始化用的过滤器在该线程内提前可读，完成后再注册到 Forge 事件总线。
- Forge 和 Cleanroom 的进度钩子统一落在 JEI 的调用点。初始化线程用本地计数处理 JEI 的 `push`、`step` 和 `pop`，其他线程沿原调用执行。兼容性检查以两个平台共同提供的调用签名为准。
- 容器界面走通用触发逻辑。非容器界面通过 `JeiScreens` 预注册，避免把全局 GUI 侦测扩大到暂停菜单、聊天室或其他无关界面。
