# HyperOS DualBlack

适合浅色壁纸的 LSPosed 模块。锁屏上的文字尝试以纯黑粗体绘制，桌面可添加透明底双时钟。模块不修改系统时间或时区。

[下载 v2.0 APK](https://github.com/F1yreD/HyperOS-DualBlack/releases/download/v2.0/DualBlack-2.0.apk) · [发布记录](https://github.com/F1yreD/HyperOS-DualBlack/releases)

## 使用

1. 安装 APK，在 LSPosed 启用「纯黑锁屏与双时钟」，作用域只勾选系统界面（`com.android.systemui`），然后重启。
2. 长按桌面空白处，在 Android 小组件里添加「纯黑双时钟」，建议使用 4×2 或更宽的空间。它独立于原生桌面组件，单独使用无需启用 LSPosed。
3. 左侧跟随系统时区，右侧读取小米的 `resident_timezone`，无法读取时使用北京时间。更换常驻城市后可移除并重新添加组件。

没有桌面应用入口。要还原锁屏，请在 LSPosed 停用后重启。桌面组件可单独移除。

## 兼容范围

针对 HyperOS 4 / Android 17 的系统布局开发。已验证安装和小组件注册，重启后的视觉效果尚未确认。其他版本或第三方主题可能需要适配。

锁屏通过控件层级识别标准 TextView，绘制时临时调整文字颜色及粗细。密码输入和安全验证等区域会跳过。自绘、图片、特殊文字样式和缓存图层可能不受影响。深色通知卡片上的黑字可能不易阅读。排查问题时可在 LSPosed 日志中搜索 `DualBlack`。

## 本地构建

使用 PowerShell 7.4+，将下列环境变量设置为绝对路径。

| 变量 | 内容 |
| --- | --- |
| JAVA_HOME | JDK 17 目录 |
| BT | Android SDK Build Tools 35.0.0 目录 |
| ANDROID_JAR | [Android 编译依赖](https://repo.maven.apache.org/maven2/com/google/android/android/4.1.1.4/android-4.1.1.4.jar) |
| XPOSED_JAR | [Xposed API 82](https://api.xposed.info/de/robv/android/xposed/api/82/api-82.jar) |

在仓库根目录执行 `./build.ps1`，脚本会运行规则测试、生成 APK 并验证签名，结果在 `build/DualBlack.apk`。

首次构建会生成本地签名密钥。请妥善保管 `build/local.p12` 和 `build/key.txt`，不要提交或分享。自行构建使用不同签名，无法直接覆盖发布版。

## 许可证

本项目采用 [MIT 许可证](LICENSE)。Copyright (c) 2026 F1yreD.
