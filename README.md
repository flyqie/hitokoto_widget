# Hitokoto Widget

一款基于「一言」官方接口的 Android 桌面小部件应用，修改自酷安「一言」应用，并针对 Android 10+ 进行了现代化重构。

> Android 10+（API 29+） · 目标/编译 Android 15（API 35） · 版本 1.1.0

## 界面预览

<p align="center">
  <img src="docs/screenshots/widget.png" width="260" alt="桌面小部件" />
</p>
<p align="center">桌面小部件效果</p>

| 设置界面 | 历史记录 | API 测速 |
| :---: | :---: | :---: |
| <img src="docs/screenshots/settings.png" width="230" alt="设置界面" /> | <img src="docs/screenshots/history.png" width="230" alt="历史记录" /> | <img src="docs/screenshots/api_speed.png" width="230" alt="API 测速" /> |

## 功能特性

### 桌面小部件

- 支持横排（左对齐 / 居中 / 右对齐）与竖排布局
- 自定义文字颜色、hitokoto/source 文字大小、文字加粗、阴影效果
- 可隐藏来源、调整竖排布局中 source 的位置、设置竖排布局列数过滤器
- 支持强制繁体显示
- 支持自由调整小部件尺寸
- 单击 / 双击小部件可分别配置为：刷新、分享、设置、复制、无

### 刷新与数据源

- 内置一言官方接口：`https://v1.hitokoto.cn/?encode=json`
- 支持本地源与自定义 API 源（JSON / 纯文本响应）
- 基于 WorkManager 的自动刷新，可配置刷新间隔（1~1440 分钟）
- 支持仅 Wi-Fi 下刷新、刷新时震动、立刻刷新
- 内置 API 测速功能，并可查看 / 重置 / 编辑源配置文件

### 本地一言与历史统计

- 支持单条添加、批量添加（纯文本换行或 JSON 数组格式）
- 支持本地一言的编辑、删除、立即应用到小部件
- 自动记录刷新历史，支持搜索、查看明细、保存/删除本地、再次应用
- 统计刷新次数、单击次数、双击次数以及最快双击间隔
- 支持分享当前的一言、复制当前的一言
- 崩溃日志自动保存，并可在应用内查看最近的错误日志

### 兼容性与工程

- 最低 Android 10（API 29），targetSdk / compileSdk 35
- 使用 AndroidX、Material Components、ViewPager2、PreferenceFragmentCompat
- 适配 Scoped Storage、FileProvider、PendingIntent、Package Visibility 与现代后台刷新限制
- Edge-to-edge 布局并统一处理状态栏 / 导航栏 / 输入法 insets
- 配置与数据文件位于应用专属外部目录，无需传统存储权限

### 多语言

应用会根据系统语言自动切换界面语言，当前支持：

- 简体中文（默认，`res/values/`）
- 繁體中文（`res/values-b+zh+Hant/`）
- English（`res/values-en/`）
- 日本語（`res/values-ja/`）

## 构建

### 环境要求

- JDK 17
- Android SDK Platform 35（`platforms;android-35`）
- Android SDK Build-Tools 36.0.0（`build-tools;36.0.0`）
- Gradle Wrapper 9.6.0，Android Gradle Plugin 9.5.3

请确保 `ANDROID_HOME` 或 `ANDROID_SDK_ROOT` 指向本机 Android SDK，或在项目根目录创建未提交的 `local.properties`：

```properties
sdk.dir=/path/to/Android/Sdk
```

### 常用命令

```bash
# 构建 Debug APK
./gradlew :app:assembleDebug

# 运行 Android Lint
./gradlew :app:lintDebug
```

Windows 下可使用 `gradlew.bat` 代替 `./gradlew`。

构建产物位于：

```text
app/build/outputs/apk/debug/app-debug.apk
```

安装到设备或模拟器：

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.flyqie.hitokoto_widget/.ui.MainActivity
```

## 项目结构

```text
.
├── .github/workflows/android.yml   # GitHub Actions：构建 Debug APK 与运行 Lint
├── app/
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/flyqie/hitokoto_widget/
│       │   ├── base/       # Activity / Fragment 基类与 insets 处理
│       │   ├── bean/       # 数据模型
│       │   ├── crash/      # 崩溃日志处理
│       │   ├── manager/    # 配置、API、刷新、历史、统计等管理逻辑
│       │   ├── net/        # Volley 网络请求封装
│       │   ├── service/    # WorkManager 刷新任务与点击检测
│       │   ├── ui/         # Activity 与设置 Fragment
│       │   ├── util/       # 公共工具类
│       │   ├── view/       # 自定义列表与滑动控件
│       │   └── widget/     # 小部件 Provider 与点击 Receiver
│       └── res/
│           ├── layout/     # 布局
│           ├── values/     # 简体中文（默认）及基础资源
│           ├── values-b+zh+Hant/  # 繁体中文
│           ├── values-en/  # 英语
│           ├── values-ja/  # 日语
│           ├── xml/        # 设置页、FileProvider、小部件配置等
│           └── ...
├── docs/screenshots/       # README 截图
├── build.gradle
├── settings.gradle
└── gradle.properties
```

## 数据文件与源配置

应用使用应用专属外部目录（`Android/data/com.flyqie.hitokoto_widget/files/`）保存配置与数据：

- 源配置：`apiConfig.json`
- 本地自定义一言：`hitokoto/customHitokotoB.json`
- 崩溃日志：`crash/`

`apiConfig.json` 中每个源的基本字段如下：

```json
{
  "apiId": "0",
  "apiName": "一言官方源",
  "apiAddress": "https://v1.hitokoto.cn/?encode=json",
  "apiHitokotoKey": "hitokoto",
  "apiSourceKey": "from",
  "resultType": "json"
}
```

- `resultType` 支持 `json` 与 `text`
- `apiHitokotoKey` / `apiSourceKey` 用于指定响应中 hitokoto 与 source 对应的字段名
- 可在应用内通过「打开源配置文件」直接编辑，修改后重新选择源或刷新即可生效

## 持续集成

仓库提供 GitHub Actions 工作流 [`.github/workflows/android.yml`](.github/workflows/android.yml)，在 push、pull request 及手动触发时：

1. 配置 JDK 17 与 Android SDK（Platform 35、Build-Tools 36.0.0）
2. 执行 `:app:assembleDebug` 构建 Debug APK
3. 执行 `:app:lintDebug` 运行 Android Lint
4. 上传 Debug APK 与 Lint 报告作为构建产物

### 发布流程

仓库还提供 [`.github/workflows/release.yml`](.github/workflows/release.yml)，在推送 `v*` 标签或手动触发时构建已签名的 Release APK，并自动创建 GitHub Release、上传 APK 作为发布资源。

使用前需要在仓库的 **Settings → Secrets and variables → Actions** 中配置以下 Secrets：

| Secret | 说明 |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | 签名密钥库文件（`.jks` / `.keystore`）的 Base64 内容 |
| `ANDROID_KEYSTORE_PASSWORD` | 密钥库密码 |
| `ANDROID_KEY_ALIAS` | 密钥别名 |
| `ANDROID_KEY_PASSWORD` | 密钥密码 |

生成 Base64 内容：

```bash
# Linux / macOS
base64 -w 0 release.keystore

# Windows PowerShell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("release.keystore"))
```

推送版本标签即可触发发布：

```bash
git tag v1.1.0
git push origin v1.1.0
```

也可以在 Actions 页面手动触发 `Release` 工作流并填写要发布的标签名。未提供上述签名环境变量时，本地执行 `assembleRelease` 会生成未签名的 `app-release-unsigned.apk`。

## 来源与致谢

- 本项目修改自酷安「一言」应用，原始参考 APK 为仓库中的 `一言 - v1.6.1.apk`
- 一言官方接口：[https://v1.hitokoto.cn/](https://v1.hitokoto.cn/)
- 应用图标：Aleksandr Reva
- 开源依赖：AndroidX、Material Components、Volley、ColorPickerView、WorkManager 等

原应用著作权归原作者所有，本项目仅供学习、交流与个人使用。
