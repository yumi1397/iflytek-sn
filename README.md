# iflytek-sn · 讯飞管控

Android 小工具（包名 `iflytek.sn.com`，应用名“讯飞管控”），对接讯飞 AI 学家长端（`https://api.xunfeixxj.com`）的接口，把常用设备管控做成三页 UI。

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

## 构建（不走 Gradle，纯手写）

1. 编译 Java：`javac -source 8 -target 8 -classpath android.jar:json.jar -d classes src/iflytek/sn/com/MainActivity.java`
2. 转 dex：`java -cp r8.jar com.android.tools.r8.D8 --lib android.jar --min-api 22 --output dexout classes/iflytek/sn/com/MainActivity*.class`
3. 资源/清单：`python3 mk_res.py` 生成 `resources.arsc`；`python3 gen_manifest.py` 生成手写二进制 `AndroidManifest.xml`
   - 注意：手写 AXML 的 `<application>` 属性必须按资源 ID 升序（`label 0x01010001 → icon 0x01010002 → debuggable 0x0101000f`），否则 `android:icon` 解析不到
4. 打包 zip：`AndroidManifest.xml`、`classes.dex`、`resources.arsc`、`res/drawable/ic_launcher.png`
5. 签名 v1+v2+v3：`java -cp apksig.jar:. SignApk ks.jks <storepass> <alias> app_unsigned.apk app.apk`
6. 安装：`adb install -r app.apk`

依赖 jar（自行下载）：android.jar（SDK）、json.jar（org.json）、r8.jar（D8）、apksig.jar（com.android.apksig）。

## 文件

| 文件 | 说明 |
|---|---|
| `MainActivity.java` | 全部界面与接口逻辑（三页） |
| `gen_manifest.py` | 手写二进制 AndroidManifest.xml（含 ResourceMap、icon 引用） |
| `mk_res.py` | 手写 resources.arsc（drawable/ic_launcher.png） |
| `SignApk.java` | apksig 的 v1+v2+v3 签名入口 |
| `build.sh` | 构建步骤备忘 |

## 说明

- 源码里 `TOKEN`（讯飞 v02 token）和 `USERID`（孩子 xxjUserId）已替换为占位符，自行填入自己的值。
- 应用内所有接口调用都带 `Authorization: Bearer <TOKEN>` 与 `base` 请求头（`{"userid":"..."}`，appcenter 类还要带 `"sn"`）。
- Release 里附带的 `app.apk` 是构建好的成品（v1+v2+v3 签名，图标为“67”）。
