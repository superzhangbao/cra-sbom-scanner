# Android CRA SBOM 项目计划与概要设计

## 1. 项目背景

本项目目标是构建一个面向欧盟 Cyber Resilience Act（CRA）的 Android 应用供应链分析样例与扫描工具。项目包含两个核心交付物：

1. 一个功能较完整的 Android 混合应用，用于模拟真实移动端产品的软件组成。
2. 一个独立扫描工具，用于扫描 APK、AAB 或 Android 工程目录，并输出标准 SBOM 文件。

CRA 对带有数字元素的产品提出了网络安全和漏洞管理要求。对于 App 类软件产品，制造商需要能够识别、记录和维护软件组件信息，并以常用、机器可读格式输出 SBOM。基于该目标，本项目不只做三方库统计，而是以 CRA 合规资料中的 SBOM 产出为核心。

## 2. 项目目标

### 2.1 混合 Android App

开发一个复杂度适中的 Android App，项目内同时包含：

- Native Android 功能。
- Flutter 功能模块。
- React Native 功能模块。
- 三端均包含真实三方库依赖。
- 可构建 APK / AAB。
- 内置一份用于验证扫描准确性的依赖基准清单。

该应用用于验证扫描工具对不同生态依赖的识别能力，包括 Maven、Pub、npm、native so、asset bundle 等。

### 2.2 CRA SBOM 扫描工具

开发一个独立工具应用，支持：

- 拖入 APK 文件扫描。
- 拖入 AAB 文件扫描。
- 拖入 Android 工程目录扫描。
- 一键识别 Native Android、Flutter、React Native 相关依赖。
- 输出三方库统计报告。
- 单独输出标准 SBOM 文件。
- 输出 CRA 辅助技术资料包。

### 2.3 标准 SBOM 输出

扫描工具必须支持至少两种标准格式：

- CycloneDX JSON，默认输出格式，建议优先支持 1.6。
- SPDX JSON，建议优先支持 SPDX 2.3，后续扩展 SPDX 3.x。

除标准 SBOM 外，工具还应输出可读报告与扫描证据，便于人工审查。

## 3. 推荐目录结构

```text
codex-talk01/
  PROJECT_PLAN_AND_DESIGN.md

  hybrid-demo-app/
    android/
    flutter_module/
    rn_module/
    docs/
      architecture.md
      third-party-inventory.md
      dependency-ground-truth.md
      build-and-run.md

  third-party-scanner/
    scanner-core/
    scanner-cli/
    scanner-desktop/
    docs/
      scanner-design.md
      sbom-format.md
      cra-output-package.md
      known-limitations.md
```

## 4. HybridDemoApp 概要设计

### 4.1 技术栈

Native Android：

- Kotlin。
- Android Gradle Plugin。
- Jetpack Compose 或 Material XML。
- Gradle Kotlin DSL。
- AndroidX。

Flutter：

- Flutter module 方式嵌入 Android。
- Dart 生态三方库。
- MethodChannel 与 Native 通信。

React Native：

- React Native module 方式嵌入 Android。
- npm / yarn 依赖。
- NativeModule 与 Android 通信。

### 4.2 应用结构

```text
Android Native Host
  ├── Dashboard 首页
  ├── Native 功能区
  │   ├── 登录与用户信息
  │   ├── 网络请求列表
  │   ├── 本地数据库
  │   ├── 图片加载
  │   └── 后台同步任务
  ├── Flutter 功能区
  │   ├── 数据图表
  │   ├── Flutter 路由
  │   ├── 本地缓存
  │   └── Native MethodChannel 通信
  └── React Native 功能区
      ├── 列表页
      ├── 详情页
      ├── 动画组件
      ├── 本地存储
      └── Android NativeModule 通信
```

### 4.3 Native Android 功能

Native 模块应覆盖常见 Android App 能力：

- 首页 Dashboard。
- 用户登录模拟。
- REST API 请求。
- Room 本地数据库。
- WorkManager 后台任务。
- Coil 图片加载。
- 设置页。
- App 版本、设备信息和构建信息展示。

计划三方库：

```text
androidx.core
androidx.appcompat
androidx.activity
androidx.fragment
androidx.lifecycle
androidx.navigation
androidx.room
androidx.work
com.google.android.material
com.squareup.retrofit2
com.squareup.okhttp3
io.coil-kt
org.jetbrains.kotlinx:kotlinx-coroutines
org.jetbrains.kotlinx:kotlinx-serialization-json
com.google.dagger:hilt-android
```

### 4.4 Flutter 功能

Flutter 模块用于测试 Pub 生态依赖识别与 Flutter asset 扫描能力。

功能：

- 图表面板。
- 网络请求。
- 本地缓存。
- 本地数据库。
- 打开外部 URL。
- 与 Android 互传扫描样例数据。

计划三方库：

```text
dio
flutter_riverpod
cached_network_image
shared_preferences
sqflite
path_provider
fl_chart
url_launcher
intl
```

### 4.5 React Native 功能

React Native 模块用于测试 npm 生态依赖识别、JS bundle 分析与 RN native module 识别能力。

功能：

- RN 列表页。
- RN 详情页。
- 本地数据缓存。
- SVG 图形展示。
- Lottie 动画。
- 设备信息展示。
- 与 Android 互传数据。

计划三方库：

```text
react
react-native
@react-navigation/native
@react-navigation/native-stack
axios
@react-native-async-storage/async-storage
react-native-svg
lottie-react-native
react-native-mmkv
react-native-device-info
```

### 4.6 依赖基准清单

HybridDemoApp 构建时应生成或维护一份基准清单：

```text
hybrid-demo-app/docs/third-party-inventory.md
hybrid-demo-app/android/app/src/main/assets/dependency-manifest.json
```

`dependency-manifest.json` 作为验证扫描准确性的 ground truth。扫描工具可以读取它，但报告中必须标记该证据来源为内置清单，不能把它作为唯一判断依据。

示例字段：

```json
{
  "name": "okhttp",
  "group": "com.squareup.okhttp3",
  "version": "4.12.0",
  "ecosystem": "maven",
  "usedBy": "native-android",
  "license": "Apache-2.0",
  "isTopLevel": true,
  "evidence": [
    "build.gradle.kts",
    "dependency-manifest.json"
  ]
}
```

## 5. ThirdPartyScanner 概要设计

### 5.1 工具形态

建议拆成三个模块：

```text
scanner-core
  负责扫描、解析、归一化、SBOM 模型生成。

scanner-cli
  命令行入口，适合 CI/CD 和批处理。

scanner-desktop
  桌面 GUI，支持拖拽 APK / AAB / 工程目录扫描。
```

推荐技术栈：

- Kotlin。
- Compose Desktop 或 JavaFX。
- kotlinx.serialization。
- Apache Commons Compress。
- Gradle Tooling API，可选。
- dex / bytecode 解析库，可选使用 ASM 或相关 Android dex 解析工具。

### 5.2 用户流程

```text
用户拖入 APK / AAB / 工程目录
  ↓
工具识别输入类型
  ↓
执行解包或工程解析
  ↓
扫描 Native / Flutter / RN 证据
  ↓
生成内部组件模型
  ↓
归一化组件坐标、版本、许可证和依赖关系
  ↓
输出 CycloneDX SBOM
  ↓
输出 SPDX SBOM
  ↓
输出 HTML / CSV / evidence JSON 报告
```

### 5.3 CLI 示例

```bash
third-party-scanner scan app-release.apk \
  --format cyclonedx-json \
  --output reports/app.cdx.json

third-party-scanner scan ./hybrid-demo-app \
  --format all \
  --output-dir reports/
```

### 5.4 GUI 功能

桌面工具应包含：

- 文件 / 目录拖拽区域。
- 输入类型识别结果。
- 扫描进度。
- 组件统计摘要。
- 按生态分类的依赖表格。
- 置信度过滤。
- SBOM 导出按钮。
- CRA 技术资料包导出按钮。

## 6. 扫描范围与策略

### 6.1 工程目录扫描

扫描文件：

```text
settings.gradle
settings.gradle.kts
build.gradle
build.gradle.kts
gradle/libs.versions.toml
gradle.lockfile
pubspec.yaml
pubspec.lock
package.json
yarn.lock
package-lock.json
android/app/build.gradle
```

识别内容：

- Gradle 声明依赖。
- Gradle resolved dependency graph。
- Flutter Pub 依赖。
- npm / yarn 依赖。
- Flutter module 与 RN module 的 Android bridge。
- license、notice、pom metadata。

### 6.2 APK 扫描

扫描内容：

```text
AndroidManifest.xml
classes.dex
META-INF/
assets/
assets/flutter_assets/
assets/index.android.bundle
lib/**/*.so
res/raw/
dependency-manifest.json
```

识别内容：

- APK 包名、versionName、versionCode。
- Android SDK 信息。
- Maven 依赖痕迹。
- dex 包名特征。
- Flutter engine / Flutter assets。
- React Native bundle。
- native so 文件。
- 内置 license / notice。

### 6.3 AAB 扫描

扫描内容：

```text
base/
base/manifest/
base/dex/
base/assets/
base/lib/
feature modules/
```

识别内容：

- base module 中的依赖。
- dynamic feature module 中的依赖。
- native libraries。
- assets 与 bundle。

### 6.4 证据分级

```text
HIGH
  来自 lock 文件、Gradle dependency graph、Maven metadata、dependency-manifest.json。

MEDIUM
  来自 APK / AAB 中的 metadata、assets、license 文件、bundle 标识。

LOW
  来自 classes.dex 包名、JS bundle 字符串、native so 名称推断。
```

### 6.5 组件状态

```text
Declared
  工程文件中声明的依赖。

Resolved
  构建系统解析后的依赖。

Shipped
  最终 APK / AAB 中实际打包的依赖。

Inferred
  从二进制、bundle 或字符串中推断出的依赖。
```

## 7. 内部组件模型

扫描工具应先生成内部组件模型，再导出不同标准格式，避免把扫描逻辑和 SBOM 格式绑定。

```json
{
  "componentId": "pkg:maven/com.squareup.okhttp3/okhttp@4.12.0",
  "name": "okhttp",
  "version": "4.12.0",
  "group": "com.squareup.okhttp3",
  "ecosystem": "maven",
  "type": "library",
  "scope": "runtime",
  "isTopLevel": true,
  "isShipped": true,
  "licenses": ["Apache-2.0"],
  "hashes": {
    "SHA-256": "..."
  },
  "evidence": [
    {
      "source": "build.gradle.kts",
      "confidence": "HIGH"
    },
    {
      "source": "classes.dex",
      "confidence": "LOW"
    }
  ],
  "versionStatus": "EXACT"
}
```

### 7.1 字段说明

```text
componentId
  组件唯一 ID，优先使用 Package URL。

name
  组件名称。

version
  组件版本，未知时为空或 UNKNOWN。

group
  Maven group、npm scope 或其他命名空间。

ecosystem
  maven / npm / pub / native / android-sdk / unknown。

type
  library / framework / application / file。

scope
  runtime / compile / test / provided / unknown。

isTopLevel
  是否为顶层依赖。

isShipped
  是否实际进入最终交付物。

licenses
  SPDX license id 列表，无法确认时标记 UNKNOWN。

hashes
  可获取时记录 SHA-256。

evidence
  组件识别证据列表。

versionStatus
  EXACT / INFERRED / UNKNOWN。
```

## 8. SBOM 输出设计

### 8.1 CycloneDX JSON

默认输出：

```text
reports/app.cdx.json
```

要求：

- 使用 CycloneDX JSON 格式。
- 包含 metadata。
- 包含 components。
- 包含 dependencies。
- 使用 purl 标识组件。
- 写入 licenses。
- 写入 hashes。
- 使用 properties 扩展记录扫描证据、置信度、组件状态。

### 8.2 SPDX JSON

兼容输出：

```text
reports/app.spdx.json
```

要求：

- 使用 SPDX JSON 格式。
- 包含 documentNamespace。
- 包含 packages。
- 包含 relationships。
- 许可证字段尽量对齐 SPDX License List。
- 未知许可证标记为 NOASSERTION。

### 8.3 辅助报告

```text
reports/app-third-party.html
reports/app-third-party.csv
reports/app-evidence.json
reports/app-scan-metadata.json
```

HTML 报告用于人工审查，CSV 用于表格统计，evidence JSON 用于追溯扫描依据。

## 9. CRA 技术资料包

工具应支持一键导出 CRA 辅助包：

```text
cra-package/
  sbom.cdx.json
  sbom.spdx.json
  dependency-evidence.json
  license-summary.csv
  vulnerability-ready-components.json
  scan-metadata.json
  known-limitations.md
```

`scan-metadata.json` 应包含：

```text
扫描时间
扫描工具版本
输入文件路径
输入文件 SHA-256
APK 包名
versionName
versionCode
minSdk
targetSdk
SBOM 格式版本
扫描策略版本
```

## 10. SBOM 校验

导出 SBOM 后必须执行基础校验：

- CycloneDX JSON Schema 校验。
- SPDX JSON Schema 或 SPDX 工具校验。
- Package URL 格式校验。
- SPDX License ID 校验。
- 重复组件去重校验。
- dependency graph 闭环检测。
- 缺失版本标记。
- 低置信度组件标记。

## 11. 已知限制

仅扫描 APK / AAB 时，存在不可避免的识别限制：

- R8 / ProGuard 混淆会降低 dex 包名识别准确率。
- Flutter AOT 编译后，Dart 依赖版本通常无法从二进制中完整恢复。
- React Native JS bundle 压缩后，npm 依赖版本可能无法完整恢复。
- 被 shade / relocate 的 JVM 库可能无法准确还原原始坐标。
- native so 内部静态链接的开源组件通常需要符号、license 或额外元数据辅助判断。

因此工具必须在报告中输出：

```text
confidence: HIGH / MEDIUM / LOW
versionStatus: EXACT / INFERRED / UNKNOWN
evidence: 证据来源
manualReviewRequired: true / false
```

## 12. 开发里程碑

### 阶段 1：工程初始化

- 创建 monorepo 目录。
- 创建 Native Android 主工程。
- 创建 Flutter module。
- 创建 React Native module。
- 打通 Native 启动 Flutter 页面。
- 打通 Native 启动 React Native 页面。

### 阶段 2：HybridDemoApp 功能开发

- 实现 Native 首页和基础业务模块。
- 接入 Native 三方库。
- 实现 Flutter 图表、网络、缓存和通信。
- 接入 Flutter 三方库。
- 实现 RN 列表、详情、动画和通信。
- 接入 RN 三方库。
- 生成三方库清单和 dependency manifest。
- 构建 APK / AAB。

### 阶段 3：scanner-core 开发

- 实现输入类型识别。
- 实现 APK 解包扫描。
- 实现 AAB 解包扫描。
- 实现 Android 工程目录扫描。
- 实现 Gradle / Pub / npm lock 文件解析。
- 实现 dex、assets、bundle、so 的证据扫描。
- 实现内部组件模型。

### 阶段 4：SBOM 导出器开发

- 实现 CycloneDX JSON 导出。
- 实现 SPDX JSON 导出。
- 实现 purl 生成。
- 实现 license 归一化。
- 实现 dependency graph 输出。
- 实现 SBOM schema 校验。

### 阶段 5：工具应用开发

- 实现 CLI。
- 实现桌面 GUI。
- 实现拖拽扫描。
- 实现扫描进度与结果表格。
- 实现报告导出。
- 实现 CRA package 导出。

### 阶段 6：验证与调优

- 使用 HybridDemoApp 工程目录扫描。
- 使用 HybridDemoApp APK 扫描。
- 对比 ground truth。
- 统计识别率。
- 修复误报和漏报。
- 输出样例报告。

## 13. 最终交付物

```text
HybridDemoApp 源码
HybridDemoApp APK / AAB
Native / Flutter / React Native 三方库清单
dependency-manifest.json
ThirdPartyScanner 源码
scanner-cli 可执行入口
scanner-desktop 桌面工具
CycloneDX SBOM 示例
SPDX SBOM 示例
HTML / CSV / evidence JSON 示例报告
CRA 技术资料包示例
使用说明文档
已知限制说明
```

## 14. 验收标准

### 14.1 HybridDemoApp

- App 可正常构建并运行。
- Native、Flutter、React Native 三个功能区均可访问。
- 三个技术栈均包含真实三方库。
- 能生成 APK / AAB。
- 项目内有完整三方库基准清单。

### 14.2 ThirdPartyScanner

- 可扫描 Android 工程目录。
- 可扫描 APK。
- 可扫描 AAB。
- 可识别 Maven、Pub、npm、native so 等组件。
- 可输出组件分类统计。
- 可输出 CycloneDX JSON。
- 可输出 SPDX JSON。
- 可输出 CRA 技术资料包。
- 每个组件包含证据和置信度。

### 14.3 SBOM

- SBOM 文件为标准机器可读格式。
- 组件包含名称、版本、生态、purl、许可证、依赖关系和证据扩展。
- 缺失版本和低置信度组件有明确标记。
- 可用于后续漏洞匹配和合规审查。

