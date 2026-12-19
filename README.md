# iflytek-sn · 讯飞管控

Android Studio 工程（包名 `iflytek.sn.com`，应用名“讯飞管控”），对接讯飞 AI 学家长端（`https://api.xunfeixxj.com`）的接口，把常用设备管控做成三页 UI。

## 构建

用 Android Studio 打开仓库根目录（Gradle + Android Gradle Plugin 8.1）→ Sync → Run 'app'，或 Build → Build Bundle(s)/APK(s) → Build APK(s)。

- `minSdk 22`，`targetSdk 34`，`compileSdk 34`
- 无第三方依赖（JSON 用 Android 自带的 `org.json`），源码全部在 `app/src/main/java/iflytek/sn/com/MainActivity.java`
- 图标 `app/src/main/res/drawable/ic_launcher.png`

## 功能

### ① SN 验证
- 输入设备 SN → `/parentmanage/info/getDeviceInfoBySn` → 弹出版本信息（productId / modelId / deviceRomVerName / deviceRomVer）
- SN 历史记录：SharedPreferences `xf`/`hist`，最多 7 条，点一下填回输入框

### ② 安装软件
- 刷新已安装列表（`/appcenterV2/app/personal/queryDownloadAppList`），点「卸载」→ `/appcenter/handle/uninstallAppV2`
- 应用列表（内置 5 个带 appDetailId 的应用，点「安装」）
- 按 appDetailId 安装 → `/appcenter/handle/installApp`
- 自定义上传 APK：选文件 → 算 MD5 → `/appcenterV2/parentUpload/appDetect` → `getAppDetectResult` → `parentUpload/installApp`

### ③ 远程控制
- 网址守护 / 应用守护 / 查词开关 / 翻译开关 / USB 传输 / 护眼守护 开关 → `/deviceControl/user/commonDeviceControlV2`
- 一键锁机（今天设为不可用）→ `/deviceControl/user/setDeviceTempDurationV3`，`tempServiceTime=0, optType=6, availableTimes=[0,0]`
- 一键解锁（今天全天可用）→ 同接口，`tempServiceTime=1440, optType=5, availableTimes=[0,1439]`
- 刷新状态：读回 `getDeviceControlByControlKeyV2`（各开关值、可用时段、可用时长）

## 说明

- 源码里 `TOKEN`（讯飞 v02 token）和 `USERID`（孩子 xxjUserId）是占位符，请填自己的值。
- 所有接口调用都带 `Authorization: Bearer <TOKEN>` 与 `base` 请求头（`{"userid":"..."}`；appcenter 类还要带 `"sn"`）。
