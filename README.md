# 输入法切换（IME Switcher）

一个极简的 Android 应用：在控制中心固定一个磁贴，点一下即可呼出系统原生的输入法选择器。
面向小米 HyperOS 开发，也适用于原生 Android。

**[下载最新 APK](https://github.com/sanweiya/ime-switcher/releases/latest)**

已在小米平板（HyperOS 4.0.3.0 / Android 17）上实测通过：
控制中心磁贴 → 收起控制中心 → 系统「选择输入法」对话框 → 取消后透明页自动退场。

## 功能

- 控制中心磁贴「输入法」：一键呼出系统原生选择器
- 应用内测试按钮，以及系统输入法设置入口
- 无权限、不联网、无后台常驻，APK 约 21 KB

## 原理

- `ImeTileService`：控制中心磁贴（`TileService`）。点击后通过
  `startActivityAndCollapse` 收起控制中心并拉起 `PickerActivity`；
  Android 14+ 使用 `PendingIntent` 重载以满足后台启动限制。
- `PickerActivity`：透明的中转 Activity，调用公开 API
  `InputMethodManager.showInputMethodPicker()`。

两个关键点（HyperOS 上实测遇到）：

1. **必须等窗口获得焦点后再调用**。否则系统日志会出现
   `Ignoring showInputMethodPickerFromClient ...`，选择器不会显示。
   `PickerActivity` 在 `onWindowFocusChanged(true)` 后稍等 200ms 再调用。
2. **中转页必须存活到选择器关闭**。若调用后立刻 `finish()`，选择器会随宿主窗口
   一起消失。页面会等待焦点被选择器抢走、再回到自身后才结束；用户切走时由
   `onStop()` 兜底清理。

## 下载与安装

从 [Releases](https://github.com/sanweiya/ime-switcher/releases/latest) 下载 APK，
在手机上直接安装。HyperOS 首次安装可能提示未知来源或安全确认，按提示允许即可。

安装后：

1. 打开「输入法切换」，点「立即打开选择器」确认功能正常
2. 下拉打开控制中心 → 编辑（铅笔图标）
3. 在「全部快捷开关」中找到「输入法」，拖到常用区域
4. 点磁贴即可呼出系统选择器

也可以直接通过 adb 安装和添加磁贴（已在本机 HyperOS 4 验证）：

```bash
adb install -r ime-switcher-1.0.apk
adb shell cmd statusbar add-tile com.cx.imeswitcher/.ImeTileService
```

> HyperOS / MIUI 首次通过 adb 安装时会弹出「USB 安装提示」，默认焦点在「拒绝」并
> 有 10 秒倒计时；需要在手机上点「继续安装」。这是系统的安全确认，不是应用问题。

## 构建

环境要求：JDK 17+、Android SDK Platform 35、Build-Tools 35.0.0。

用 Android Studio 打开工程直接构建，或：

```bash
./gradlew :app:assembleDebug
```

首次运行 wrapper 会自动下载 Gradle 8.11.1。若本机已有 Gradle 8.9+，也可：

```bash
gradle :app:assembleDebug
```

产物：`app/build/outputs/apk/debug/app-debug.apk`

如果 SDK 路径不同，修改 `local.properties` 中的 `sdk.dir`（该文件不提交到仓库）。
第一次构建需要能访问 Google Maven（AGP 8.7.3）。

## 控制中心磁贴

HyperOS 的紧凑磁贴布局只显示图标，本应用使用地球图标；在编辑列表中会显示
「输入法」名称。除手动编辑外，也可以直接用 adb 操作：

```bash
# 添加磁贴
adb shell cmd statusbar add-tile com.cx.imeswitcher/.ImeTileService

# 不展开控制中心，直接验证磁贴逻辑
adb shell cmd statusbar click-tile com.cx.imeswitcher/.ImeTileService

# 移除磁贴
adb shell cmd statusbar remove-tile com.cx.imeswitcher/.ImeTileService
```

## 排查

- 点磁贴没反应：确认系统里至少启用了两个输入法。只有一个输入法时，部分系统会
  直接忽略选择请求。
- 查看系统日志：`adb logcat | grep -i showInputMethodPicker`。若出现
  `Ignoring showInputMethodPickerFromClient`，说明调用时宿主窗口没有焦点，
  检查 `PickerActivity` 的焦点等待逻辑是否被改动。
- 锁屏状态下点磁贴会先要求解锁，解锁后再弹出选择器。

## 结构

```
app/src/main/
├── AndroidManifest.xml
├── java/com/cx/imeswitcher/
│   ├── MainActivity.java       # 使用说明与测试入口
│   ├── PickerActivity.java     # 透明中转页（等待焦点、保持存活）
│   └── ImeTileService.java     # 控制中心磁贴
└── res/
    ├── drawable/               # 磁贴地球图标、启动图标前景
    ├── layout/activity_main.xml
    ├── mipmap-anydpi*/         # 自适应 / 传统启动图标
    └── values*/                # 中文文案与主题
```
