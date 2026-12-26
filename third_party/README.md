# 构建依赖

这里保存构建所需的上游文件。它们随仓库一起检出，无需初始化子模块。各组件沿用自己的许可证和版权声明。

| 目录 | 来源与版本 | 构建用途 |
| --- | --- | --- |
| [stspsvita](stspsvita/) | [STSPSVita v1.0.4](https://github.com/mmrmagno/stspsvita/tree/fe544133a3c0b94ac2549352a1503bea872adae3) | Java 后端、兼容类、TeaVM 构建工具、图形和字体接口 |
| [freetype](freetype/) | FreeType 2.13.3 | 字体栅格化。保留 HarmonyOS 的 CMake 构建所需源码、头文件、配置模板和许可文件 |
| [stb](stb/) | stb_vorbis 1.25 | OGG 音频解码。图片解码使用 STSPSVita 自带的 stb_image 2.30 |
| [workshop](workshop/) | [四个工坊组件的版本、相对路径和 SHA-256](../mods/catalog.json) | 仅用于储君版的字节码适配和资源打包 |

## STSPSVita 如何参与鸿蒙构建

1. [prepare.ps1](../prepare.ps1) 从 `backend/src`、`backend/stubs/src` 和 `transpiler/src` 复制代码和服务配置，在 `work/` 内应用鸿蒙适配。后端为游戏提供 libGDX 接口及平台兼容类。
2. `BuildVita` 调用 TeaVM，把本机游戏 JAR、后端和所选 Mod 转成 C 源码。[core/CMakeLists.txt](../core/CMakeLists.txt) 生成适配过的头文件，并将代码编译为各架构的 `libgame.a`。
3. [应用的 CMake 配置](../entry/src/main/cpp/CMakeLists.txt) 将 `native/src/glue` 中用到的原生接口与 FreeType、游戏静态库和鸿蒙窗口、音频等实现链接成 `libslaythespire.so`。设备上无需安装 Vita 运行环境。

升级 STSPSVita 时，保留 `native/third_party` 的相对目录结构并核对 `prepare.ps1` 中的源码替换规则。上游许可证见 [LICENSE](stspsvita/LICENSE) 和 [LICENSES](stspsvita/LICENSES/)。

## 依赖更新

- Java 构建库由 [锁文件](../dependencies.lock.json) 固定 Maven 坐标和 SHA-256。[恢复脚本](../scripts/restore-deps.ps1) 只将锁定的文件加入类路径，缓存位于 Git 忽略的 `work/deps/java/`。升级时同步检查 ASM、TeaVM 及其传递依赖。
- 四个 JAR 直接放在 `third_party/workshop/`。只有显式指定 `-Workshop` 时，脚本才按 `mods/catalog.json` 中的 `workshopId` 进入 Steam 工坊的数字子目录。升级储君时，同步更新 JAR、`mods/catalog.json` 和 [展开的素材](../mods/regent/assets/sts2_regent/)。默认打包按 JAR 内路径读取展开文件，选角头像和剑贴图按[项目说明](../README.md)单独处理。构建脚本不会自动覆盖仓库中的文件。
- 原版游戏 JAR、DevEco Studio 和 HarmonyOS SDK/NDK 仍由本机提供。

## 许可文件

Portions of this software are copyright © 1996–2024 The FreeType Project (www.freetype.org). All rights reserved.

参见 [FreeType 许可说明](freetype/LICENSE.TXT)、[FreeType Project License](freetype/docs/FTL.TXT) 和 [stb 许可证](stb/LICENSE)。工坊组件包含的元数据和声明保留在原始 JAR 中。
