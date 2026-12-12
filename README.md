# LazyJei

LazyJei 将 Minecraft 1.12.2 的 JEI 首次注册表扫描和索引构建延迟到玩家进世界后第一次打开支持 JEI 的界面。模组加载阶段仍会完成 JEI 的插件发现、配置和资源监听器注册。

## 安装

在 Minecraft **1.12.2** 的 Forge 或 Cleanroom 客户端安装 LazyJei 和 JEI。Forge 开发环境使用 MixinBooter **11.13**，Cleanroom **0.6.13-alpha** 使用内置的 MixinBooter **11.8**。服务端无需安装 LazyJei。

发行包要求安装 JEI，使用通配版本声明。Forge 客户端已验证以下版本：

- [MixinBooter](https://github.com/CleanroomMC/MixinBooter)
- [JEI 4.16.1.1013](https://www.curseforge.com/minecraft/mc-mods/jei/files/5846804)
- [JEI 4.24.0.1040](https://www.curseforge.com/minecraft/mc-mods/jei/files/9334752)
- [JEI 4.24.0.1043](https://www.curseforge.com/minecraft/mc-mods/jei/files/9728557)

JEI 4.24.0.1043 还通过了 Outlands 2026.12.11-2 最小客户端的主菜单启动验证。

## 游戏内表现

- 进入单人世界或服务器后，首次打开背包、箱子、工作台或者其他容器界面即启动后台加载。只进入世界或打开暂停菜单时保持等待。
- 加载时，左下角显示进度。JEI 搜索、书签、配方查看和物品转移会在加载完成后启用，容器操作及正常游戏输入照常进行。
- 关闭界面后，进度条移到 HUD，加载继续。初始化完成时，当前界面会直接显示 JEI。之后打开界面时复用同一份运行时。
- 资源重载在首次加载前只更新 JEI 的纹理，在首次加载期间会排队刷新，首次完成后使用 JEI 原有的重载流程。发生初始化错误时，详情写入 `logs/latest.log`。

## JEI 插件兼容性

JEI 的容器界面由 LazyJei 自动识别。直接继承 `GuiScreen` 的界面若通过 `IGuiScreenHandler` 支持 JEI，集成方可在正常模组初始化期间调用 `com.github.debris.lazyjei.api.JeiScreens.register(MyScreen.class)`，让该界面也能触发首次加载。JEI 插件内部的界面处理器随插件注册一起建立，在此之前只有已知容器和提前登记的界面可用于触发。

注册和索引阶段在后台执行，`onRuntimeAvailable` 和 GUI / 输入事件的发布在客户端线程执行。LazyJei 接管 JEI 自身的进度调用。要求在模组加载阶段取得 JEI 运行时，或在注册回调中直接调用平台进度、窗口或渲染 API 的第三方插件，需要单独适配。

已安装 ModularUI 时，LazyJei 会在 ModularUI 收到 JEI 运行时前跳过拖拽、悬停、焦点清理和提示框定位中的 JEI 调用。此补丁针对 ModularUI 3.1.6 验证。

## 构建

Gradle wrapper 使用 **9.6.1**，RetroFuturaGradle 使用 **2.0.2**，开发环境使用 Forge **14.23.5.2847** 和 JEI **4.24.0.1043**。用 JDK **25** 运行 Gradle。构建使用 Azul Java **8** 编译和运行游戏，并使用 Azul Java **21** 处理开发环境的 Minecraft 源码。工作区基于 [CleanroomMC ForgeDevEnv](https://github.com/CleanroomMC/ForgeDevEnv)。

```powershell
.\gradlew.bat build
.\gradlew.bat runClient
```

发行 JAR 位于 `build/libs/lazyjei-1.0.2.jar`。已有 Gradle 缓存时，可设置环境变量 `GRADLE_USER_HOME` 指向该缓存并传入 `--offline`。代码组织见 [CODE_CONVENTION.md](CODE_CONVENTION.md)。
