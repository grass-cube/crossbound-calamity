# Crossbound 独立构建说明（不再需要 构建工具）

## 一句话

双击 `build_mod.bat`：编译 → 出包到 `dist\` → 自动装进游戏 mods（游戏开着就暂存成 `.pending`）。

## 本地依赖（都已经就位，别删）

| 路径 | 作用 | 大小 |
|---|---|---|
| `D:\jdk17-temurin` | JDK 17，编译用（已从 构建工具 自带 JDK 拷出，独立存在） | 327 MB |
| `%USERPROFILE%\.gradle-cb` | Gradle 缓存：模组依赖 + NeoForm 反编译/重映射产物 | 6.5 GB |
| `%USERPROFILE%\.build\gradle` | **只是指向 `.gradle-cb` 的目录联结点（junction）** | 0 |

> 为什么要那个 junction：NeoForm 的中间产物里把缓存路径写死成了 `C:\Users\Administrator\.build\gradle\...`，
> 真实文件已经搬去 `.gradle-cb`，靠这个联结点让老路径仍然能解析。删掉它会报
> `NoSuchFileException: ...\.build\gradle\caches\modules-2\...`。

## 构建命令

```bat
cd /d D:\mod\NEW
set JAVA_HOME=D:\jdk17-temurin
set GRADLE_USER_HOME=%USERPROFILE%\.gradle-cb
gradlew.bat build --console=plain --offline
```

- 产物：`build\libs\modid-1.0.jar`
- `build_mod.bat` 会再复制一份成 `dist\crossbound-1.0.0-forge-1.20.1.jar`，并找
  `D:\.minecraft\versions\*\mods\crossbound-1.0.0-forge-1.20.1.jar` 自动覆盖安装。
- 游戏（`javaw.exe`）在跑时不会覆盖，改放 `.pending`；退出游戏后再双击
  `install_pending.bat`（或直接再跑一次 `build_mod.bat`）装上。

## 工程里跟 构建工具 有关的改动

- `build.gradle` 已改名为 **`deps.gradle`**（内容不变：Curios 5.4.2 + GeckoLib 4.4.9），
  `build.gradle` 末尾改成 `apply from: 'deps.gradle'`。
- `gradle.properties` 增加两行，钉死 JDK，避免 Gradle 去下载别的 JDK：
  ```
  org.gradle.java.home=D:/jdk17-temurin
  org.gradle.java.installations.paths=D:/jdk17-temurin
  ```
- `crossbound.build`、`elements\`、`models\` 这些是 构建工具 工作区文件，构建**不读**它们，
  留着只是存档；确认不需要 构建工具 了可以整个删掉（不影响编译）。

## 什么时候需要联网

- 加新模组依赖 / 升级 GeckoLib、Curios 时（去掉 `--offline` 跑一次，之后又能离线）。
- 其余情况全离线可编译，`clean build` 约 3 秒（构建缓存命中）。

## 常见问题

- **`'E' 不是内部或外部命令`**：`.bat` 被动过、变成了 LF 换行。用记事本另存为 CRLF，或别改它。
- **`NoClassDefFoundError`**（游戏里）：在游戏运行时覆盖了 jar。Forge 按 jar 条目偏移建索引，
  运行中换文件必崩。以后用 `build_mod.bat`，它检测到 `javaw.exe` 就只写 `.pending`。
- **`找不到符号`**：先看第一条 `error:` 行；多半是改了实体/物品字段但没同步另一个类。
