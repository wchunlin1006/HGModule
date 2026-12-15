# 果+ · HGModule

面向红果短剧的 Xposed / LSPosed 模块，提供控件精简、清屏播放、画质与倍速设置。

安装包名：`com.hmodule` · 应用名称：**果+** · 当前版本：**v1.2.2**

[源码仓库](https://github.com/wchunlin1006/HGModule) · [安装包](https://github.com/wchunlin1006/HGModule/releases/tag/v1.2.2) · [Hook JSON](https://github.com/wchunlin1006/HGModule/releases/tag/Adaptation) · [问题反馈](https://github.com/wchunlin1006/HGModule/issues)

## 功能

| 分类 | 功能 |
| --- | --- |
| 精简控件 | 按顶部入口、侧边栏、播放操作、互动与弹幕、短剧信息、底部导航分组，逐项选择隐藏，支持精简“游戏中心”“领金币”悬浮球及底栏“福利”标签；频道标签支持全部精简或自定义选择“关注、漫剧、真人剧”，滑动切换会跳过已精简频道；开关统一启停 |
| 清屏播放 | 隐藏播放页控件与状态栏，可保留滚动弹幕并隐藏发弹幕按钮；退出后恢复未精简的控件；可从长按播放抽屉的“清屏播放（果+）”切换 |
| 暂停时退出清屏 | 暂停时临时显示未精简控件，继续播放后恢复清屏；精简选择保持有效 |
| 显示设置 | 控件透明度、隐藏状态栏、隐藏系统导航小白条 |
| 播放设置 | 默认画质（最高 1080P，不可用时按支持列表回退）、默认倍速、左侧双击进入清屏播放、右侧双击打开评论区 |
| 手势设置 | 禁用下拉刷新、顶部下滑拦截 |
| 内容与账号 | 已适配的广告与挂件拦截、VIP 状态及图标相关 Hook；效果取决于客户端版本和业务逻辑 |


## 安装与使用

需要 Android 10（API 29）或以上，以及支持 **libxposed API 102** 的 Xposed / LSPosed 框架。

1. 安装 APK，在框架中启用果+，勾选红果应用作用域。
2. 完全结束红果进程后重新打开；按框架要求重启作用域或系统。
3. 在 LSPosed 的模块页面打开果+，或通过红果设置入口、长按“清屏播放（果+）”进入模块设置。
4. 打开总开关，再配置需要使用的功能。点击“精简控件”设置行进入单项选择，右侧开关控制整体启停。

功能设置持久保存。清除功能配置不会删除版本适配缓存。

## 版本适配

#### 国内版

- 已适配：7.3.2.32、7.3.9.32、7.4.7.32，其他版本请自测

#### 海外版

- 未专项适配，自测

## 打赏

若果+为你带来了更好的使用体验，欢迎通过打赏支持项目的持续开发、维护与版本适配，你的支持将成为项目不断完善的动力。

| 支付宝 | 微信支付 |
| --- | --- |
| <img src="app/src/main/assets/donation/alipay.png" alt="支付宝收款二维码" width="260"> | <img src="app/src/main/assets/donation/wechat.png" alt="微信支付收款二维码" width="260"> |

## 构建与测试

环境：JDK 17、Android SDK 36、Gradle Wrapper 8.13、Android Gradle Plugin 8.13.0、Kotlin 2.1.0。

```bash
git clone https://github.com/wchunlin1006/HGModule.git
cd HGModule
./gradlew testReleaseUnitTest lintRelease assembleRelease
```

Windows 使用 `gradlew.bat testReleaseUnitTest lintRelease assembleRelease`。配置 `ANDROID_HOME` 或在 `local.properties` 中设置 SDK 路径。Release 构建开启 R8 优化与资源压缩，APK 输出在 `app/build/outputs/apk/release/`。

签名配置参考 `keystore.properties.example`，自行创建 `keystore.properties`。发布构建应配置固定签名，覆盖安装需要保持签名一致。

## 代码结构

```text
app/src/main/kotlin/com/hmodule/
├── MainHook.kt              # Xposed 入口
├── MainActivity.kt          # 模块界面
├── adaptation/              # 版本适配、缓存及校验
├── config/                  # 功能配置与跨进程共享
├── controls/                # 控件策略、显示恢复与布局补位
├── hooks/                   # 红果 Hook 与版本映射
└── ui/                      # 公共样式、配置页面、手势分页
app/src/test/                # 自动回归测试
adaptation/                  # 适配配置
tools/                       # 开发辅助工具
```

## 许可证

[GNU GPL v3](LICENSE)。
