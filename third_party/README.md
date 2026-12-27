# 构建依赖

这里保存构建所需的上游文件。它们随仓库一起检出，无需初始化子模块。各组件沿用自己的许可证和版权声明。

| 目录 | 来源与版本 | 构建用途 |
| --- | --- | --- |
| [stspsvita](stspsvita/) | [STSPSVita v1.0.4](https://github.com/mmrmagno/stspsvita/tree/fe544133a3c0b94ac2549352a1503bea872adae3) | Java 后端、兼容类、TeaVM 构建工具、图形和字体接口 |
| [freetype](freetype/) | FreeType 2.13.3 | 字体栅格化。保留 HarmonyOS 的 CMake 构建所需源码、头文件、配置模板和许可文件 |
| [stb](stb/) | stb_vorbis 1.25 | OGG 音频解码。图片解码使用 STSPSVita 自带的 stb_image 2.30 |
| [java](java/) | [29 个 Java 库的版本和 SHA-256](../dependencies.lock.json) | ASM 字节码处理、TeaVM 转译及其依赖 |
| [workshop](workshop/) | [ModTheSpire、BaseMod、StSLib 的版本、相对路径和 SHA-256](../mods/catalog.json) | 编译内置的储君 Mod 和适配字节码 |

## STSPSVita 如何参与鸿蒙构建

1. [prepare.ps1](../prepare.ps1) 从 `backend/src`、`backend/stubs/src` 和 `transpiler/src` 复制代码和服务配置，在 `work/` 内应用鸿蒙适配。后端为游戏提供 libGDX 接口及平台兼容类。
2. `BuildVita` 调用 TeaVM，把本机游戏 JAR、后端和所选 Mod 转成 C 源码。[core/CMakeLists.txt](../core/CMakeLists.txt) 生成适配过的头文件，并将代码编译为各架构的 `libgame.a`。
3. [应用的 CMake 配置](../entry/src/main/cpp/CMakeLists.txt) 将 `native/src/glue` 中用到的原生接口与 FreeType、游戏静态库和鸿蒙窗口、音频等实现链接成 `libslaythespire.so`。设备上无需安装 Vita 运行环境。

升级 STSPSVita 时，保留 `native/third_party` 的相对目录结构并核对 `prepare.ps1` 中的源码替换规则。上游许可证见 [LICENSE](stspsvita/LICENSE) 和 [LICENSES](stspsvita/LICENSES/)。

## 依赖更新

- 构建和测试直接读取 `third_party/java/`，按[锁文件](../dependencies.lock.json) 离线校验 SHA-256。升级依赖时同步更新 JAR 和锁文件。
- 三个框架 JAR 直接放在 `third_party/workshop/`。[储君源码和素材](../mods/regent/) 来自 IDrawFurries 的[储君 Mod](https://steamcommunity.com/sharedfiles/filedetails/?id=3859786314) 0.1.34，源码由工坊原包反编译整理，保留[原始元数据](../mods/regent/ModTheSpire.json)。原包 SHA-256 为 `548E123167B47E289F41E8CB0AA936A56D7289BDDB8DAC8A5B83506DD3F37FF3`。
- 原版游戏 JAR、DevEco Studio 和 HarmonyOS SDK/NDK 仍由本机提供。

## 许可文件

Portions of this software are copyright © 1996–2024 The FreeType Project (www.freetype.org). All rights reserved.

参见 [FreeType 许可说明](freetype/LICENSE.TXT)、[FreeType Project License](freetype/docs/FTL.TXT) 和 [stb 许可证](stb/LICENSE)。工坊组件包含的元数据和声明保留在原始 JAR 中。
