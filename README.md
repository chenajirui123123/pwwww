# 衣序轻量版 · YIXU Light

衣序是一款使用 **Kotlin + Jetpack Compose** 开发的本机离线 Android 衣橱应用。围绕快速录入、按位置找衣、可控随机搭配和旅行装箱设计，不要求每天登记穿着或洗衣服。

架构分支版本 `2.0.0-alpha13` · 本机离线 · 支持男装、女装与中性款式

[下载 Android 安装包](apk/Yixu-Light-2.0.0-alpha13-debug.apk?raw=true) · [更新说明](CHANGELOG.md) · [操作录像](docs/screenshots-light/final/motion-light.mp4)

## 安排一套穿搭

从底部的 **穿搭日历** 选好日期，点 **安排计划**，可以用两种方式搭配。

- **自选衣物**　在衣橱里搜索或按类别筛选，点选要穿的单品后保存。名称可以留空，日历里会显示「自选搭配」。
- **已有搭配**　选中一套收藏即可安排。比如想把「周末漫游」的鞋子换掉，选中它后切到「自选衣物」，取消原来的鞋，再选新鞋。原收藏会保留。

日历里的「计划」和「实际穿着」都会逐件展示衣物缩略图。实际穿着显示当天确认穿过的衣物，即使后来调整计划也能查看当时的搭配。点小图打开衣物档案，点穿着记录的日期可查看整条记录。录入了照片的单品显示原图，其余显示对应款式和颜色的插画。[查看计划与实际穿着对照截图](docs/screenshots-light/final/calendar-plan-actual.png)

想复用这套衣服，可以在新建或编辑计划时勾选 **同时收藏这套搭配**，再点 **保存**。也可以稍后在日历的计划卡片上点 **收藏这套**。同名且单品相同的组合会显示 **已收藏**。在 **我的 → 收藏的搭配** 可找到它。[查看自选衣物页面](docs/screenshots-light/final/custom-plan.png)

## 在日历里安排旅行

在 **穿搭日历** 顶部点「安排计划」右侧的蓝色 **旅行日程** 按钮，再点 **添加旅行** 选择出发和返程日期。可以自己勾选要带的单品，也可以点选已有的旅行胶囊。保存后，月历会用蓝线标出整段行程，包含出发和返程当天。

比如 1–10 日去杭州，点 5 日的 **安排计划**，就能从这趟行李里搭配。需要补选一件外套时，切到 **整个衣橱** 即可；切回行李范围后，当天已选的衣物会保留。要让外套也成为这趟的常备单品，可以打开胶囊里的 **编辑行李**。

已有的装箱清单和推荐组合都在 **旅行日程 → 我的旅行胶囊**。同一份胶囊可以用于多段行程。打开其中一套推荐组合，点 **安排到日历**，选好日期保存后就能回到当天。登记实际穿着始终由用户确认。[查看旅行日期](docs/screenshots-light/final/trip-calendar.png) · [查看行李与整个衣橱的切换](docs/screenshots-light/final/trip-picker.png)

## 在「我的」查看统计与管理账号

昵称下方的数字栏显示在用衣物、收藏搭配和这些衣物使用的收纳位置数。点数字或右侧箭头，可在本页展开「衣橱观察」，查看穿着记录覆盖率、类别分布和常穿单品。再点一次即可收起。

点昵称旁的铅笔修改昵称。同页可以切换语言，打开收藏、穿着历史、洗护历史和收纳位置，导出或恢复加密备份，以及退出账号。用密码注册的账号还可以在这里修改密码。

[收起时的「我的」](docs/screenshots-light/final/profile-overview.png) · [展开后的统计](docs/screenshots-light/final/profile-insights.png)

## 中文 / English

从欢迎页，或进入 **我的 → 语言**，选择 **简体中文** 或 **English**。切换立即生效，下次打开应用会保留选择。示例衣物、默认收纳位置和自动生成的名称随语言切换。自己填写的名称、位置和备注保留原文。

Choose **Simplified Chinese** or **English** on the welcome screen or in **My space → Language**. Your selection is saved on this device. User-entered names, locations and notes stay unchanged. Demo items, built-in locations and generated names follow the selected language. You can search by their English names, locations, colors and categories.

<table>
<tr><th>Language selection</th><th>Outfit inspiration</th><th>My space</th></tr>
<tr>
<td><img src="docs/screenshots-language/language-qa/01-english-welcome.png" width="240" alt="English welcome screen and language selection"></td>
<td><img src="docs/screenshots-language/language-qa/03-english-inspiration.png" width="240" alt="English outfit inspiration screen"></td>
<td><img src="docs/screenshots-language/language-qa/04-english-profile.png" width="240" alt="English settings and language selection"></td>
</tr>
</table>

语言版验证与实现说明见 [中英文切换验证记录](docs/中英文切换验证记录.md)。

## 界面预览

以下是 Android 16 模拟器中的示例衣橱。

<table>
  <tr>
    <th>我的衣橱</th>
    <th>穿搭日历</th>
    <th>洗护记录</th>
  </tr>
  <tr>
    <td><img src="docs/screenshots-light/final/wardrobe-navigation.png" width="240" alt="衣橱首页显示穿搭灵感工具和四个底部栏目"></td>
    <td><img src="docs/screenshots-language/language-qa/06-english-calendar.png" width="240" alt="穿搭日历显示计划日期和安排计划入口"></td>
    <td><img src="docs/screenshots-language/language-qa/07-english-care.png" width="240" alt="洗护记录显示衣物状态和洗护历史入口"></td>
  </tr>
</table>

<details>
<summary>更多界面：衣物照片、装箱清单与手动搭配</summary>

<table>
  <tr>
    <th>完整展示衣物照片</th>
    <th>按位置整理装箱清单</th>
    <th>手动组合搭配</th>
  </tr>
  <tr>
    <td><img src="docs/screenshots-light/final/09-photo-full-frame.png" width="240" alt="衣物照片按原比例完整显示，保留袖子和裤脚"></td>
    <td><img src="docs/screenshots-light/final/08-packing.png" width="240" alt="旅行装箱清单展示单品、登记位置与装箱勾选状态"></td>
    <td><img src="docs/screenshots-light/final/12-many-piece-preview.png" width="240" alt="多件衣物搭配预览，显示主要单品与剩余件数"></td>
  </tr>
</table>

</details>

## 软件架构

衣序采用 **分层 MVVM**。账号页通过成员 A 的 `AccountController` 处理登录、注册和改密。衣橱 ViewModel 与账号控制器共用一个 `OperationCoordinator`，一起发布当前账号及其衣橱。切换账号和保存衣物共用同一个忙碌状态，读取失败后可以只重试读取。

![衣序轻量版中文架构图](docs/architecture/衣序分层架构_账号整合版.png)

单个搭配页面用 `InspirationPresenter` 保存筛选、锁定和候选单品。点“换一套”只更新预览，点“收藏这套”才经仓库写入本机数据库。

[完整架构说明与课堂讲解](docs/软件架构说明.md) · [架构重构验证记录](docs/架构重构验证记录.md)

## 可以做什么

| 使用场景 | 功能 |
| --- | --- |
| 买了一件新衣服 | 选类别、记位置即可保存，名称可以自动补全；照片、颜色、季节、品牌等可后补 |
| 第一次整理衣橱 | 批量选择最多 20 张照片，统一设置位置与类别，也能逐件修改，整批保存 |
| 相册里已有商品截图 | 从系统分享菜单将图片发送到衣序，确认当前空间后进入新衣物草稿 |
| 想不起衣服放在哪里 | 搜索名称、颜色、类别、品牌、备注或登记位置，也可以按位置浏览 |
| 换季整理、换柜子 | 多选衣物，批量更新收纳位置 |
| 不知道今天穿什么 | 在衣橱首页点「穿搭灵感」，锁定喜欢的单品，换一件或换整套；支持暂时排除与收藏 |
| 今天特别想穿某件衣服 | 在衣物详情选择“今天就想穿这件”，围绕它生成搭配 |
| 想看看衣橱里哪些衣服常穿 | 在「我的」点开三个数字，按近 30 天或全部时间查看穿着记录与类别分布 |
| 准备旅行 | 尽量复用单品生成多套穿搭，保存旅行胶囊，按登记位置查看并勾选装箱清单 |
| 已经有自己的搭配想法 | 手动选择衣物、保存搭配，之后查看完整单品与拿衣清单 |

位置表示**上次登记的位置**，需要用户在搬动衣物后更新。软件不会自动知道衣物的实时位置或洗护状态。

搭配与旅行胶囊使用可解释的本地规则和随机探索。基本组合为“上衣＋下装”或“连衣裙”，可加入鞋、外套和包；旅行套数按不同上衣／下装或连衣裙计算，不靠换鞋增加套数。算法尽量复用单品，但不保证全局最少件数。目前没有自动识别衣物、智能抠图或虚拟试衣功能。

### 可选记录，不增加日常负担

底部导航依次为 **衣橱、穿搭日历、洗护记录、我的**。在「穿搭日历」安排穿搭或登记实际穿着，在「洗护记录」手动更新衣物状态、查看洗护历史。在「我的」点数字栏即可展开或收起统计。

- 保存或调整计划、生成或收藏搭配、更新位置、勾选行李，都不会自动生成实际穿着记录。
- 历史不会自动过期，归档衣物仍保留既有记录。
- 统计描述用户主动登记的数据，“没有记录”不等于“没有穿过”。

## 安装体验

1. 在 Android 手机上下载 [Yixu-Light-2.0.0-alpha13-debug.apk](apk/Yixu-Light-2.0.0-alpha13-debug.apk?raw=true)。
2. 根据系统提示允许本次安装，安装后打开“衣序轻量版”。
3. 选择“直接开始我的衣橱”即可使用；也可选择“先逛逛示例衣橱”体验独立的演示空间。
4. 如需密码保护，可在本机建立独立账号。无需部署服务器或注册在线账号。

安装包是 **debug 签名的可运行预览版**。最低声明支持 Android 8.0 / API 26，已验证环境为 Android 16 / API 36、4 GB 内存模拟器；其他系统与实体手机尚未验收。

包名：`com.wardrobe.atelier.light`，可以与原版衣序同时安装。安装包校验值见 [SHA256SUMS.txt](apk/SHA256SUMS.txt)。

## 在 Android Studio 中运行

### 开发环境

| 项目 | 当前工程配置 |
| --- | --- |
| 语言与界面 | Kotlin、Jetpack Compose、Material 3 |
| Gradle JDK | JDK 21（可使用 Android Studio 自带 JBR） |
| Gradle Wrapper | 9.6.0 |
| Android Gradle Plugin | 9.3.3 |
| Kotlin Compose 插件 | 2.2.10 |
| Android SDK | compileSdk / targetSdk 36，Build-Tools 36.0.0 |
| 最低 Android 版本 | API 26 |
| 数据存储 | 本机 SQLite、应用私有图片目录 |

本项目已在 Android Studio Quail 2 / 2026.1.2 Patch 1 环境构建。上述版本来自当前工程及构建记录。

### 打开工程

```bash
git clone --branch architecture/layered-mvvm https://github.com/chenajirui123123/pwwww.git
cd pwwww
```

1. 在 Android Studio 中打开仓库根目录，即包含 `settings.gradle.kts` 的文件夹。
2. 在 SDK Manager 安装 Android API 36 和 Build-Tools 36.0.0，将 Gradle JDK 设置为 JDK 21。
3. 等待 Gradle 同步完成。首次构建需要联网下载依赖；应用运行本身无需联网。
4. 选择 `app` 和模拟器或手机，点击 **Run**。

`local.properties` 不提交到 Git，由 Android Studio 根据本机 SDK 路径生成。

### 命令行构建

macOS 可使用工程脚本，自动查找标准安装路径下的 Android Studio JBR：

```bash
./scripts/build-macos.sh
```

其他环境配置好 JDK 和 Android SDK 后，可运行：

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

Windows 使用 `gradlew.bat`。依赖已全部缓存时，可以追加 `--offline`。

生成的 APK 位于 `app/build/outputs/apk/debug/app-debug.apk`。

### 工程结构

```text
app/src/main/java/com/wardrobe/atelier/
├── MainActivity.kt       # 应用入口与依赖组装
├── presentation/         # 账号控制器、共享衣橱状态、页面搭配会话、语言显示状态
├── data/                 # 本机存储、账号与加密备份
├── domain/               # 实体、业务用例、规则与 Repository 接口
└── ui/                   # Compose 页面、设计组件与交互动画
app/src/main/res/         # 字体、图标、原创主题图层
app/src/test/             # JVM 规则测试
app/src/androidTest/      # Android 数据与界面测试
scripts/                  # 构建、隔离验证脚本
apk/                      # 可安装预览版与 SHA-256 校验值
docs/                     # 设计说明、截图、录像与验证记录
```

## 离线数据与备份

- 应用没有网络权限，不连接服务器，也不会自动同步至其他设备。
- 本机空间无需密码，能使用这台设备的人也能进入；独立账号的数据彼此隔离，本机账号暂无邮件找回密码功能。
- 支持 JPG / PNG / WebP，单图不超过 5 MB。通过系统文件选择器或分享授权读取图片，再复制到应用私有目录，无需读取整个相册。
- 在“我的”导出带独立口令的加密备份，包含衣物照片、搭配、旅行胶囊、行程日期和历史。请保管备份文件及口令。
- 可以导入原版衣序备份；恢复会替换当前空间全部内容。轻量版备份包含新增数据，应使用轻量版恢复。
- 卸载应用或清除应用数据会移除本机内容，换机或卸载前请先导出备份。

## 验证情况

本次 `2.0.0-alpha13` 在 Android 16（API 36）模拟器上完成验证。

| 检查 | 结果 |
| --- | --- |
| JVM 单元测试 | 45 项通过 |
| Android 数据与界面测试 | 41 项通过，覆盖「我的」一级操作、统计展开和收起、中英文切换、旅行日历、数据升级与备份恢复 |
| Android Lint | 0 个错误，20 个警告 |

自选计划测试会回读本机数据库，核对所选单品、原收藏和穿着记录。此前版本的小屏、大字体和图片导入验收另有记录。[底部导航测试](app/src/androidTest/java/com/wardrobe/atelier/MainNavigationTest.kt) · [自选计划测试](app/src/androidTest/java/com/wardrobe/atelier/CustomPlanTest.kt) · [架构验证记录](docs/架构重构验证记录.md) · [早期界面验证记录](docs/轻量版验证记录.md)

运行隔离验证时，请指定自己的测试设备序列号：

```bash
ANDROID_SERIAL=emulator-5556 ./scripts/verify-light-macos.sh
```

脚本使用 `com.wardrobe.atelier.light.preview` 测试包并清除其测试数据，不会清除正式轻量版或原版衣序。`emulator-5556` 仅为示例，请按 `adb devices` 的结果修改。验证后需要普通安装包时，重新执行不带 `-PisolatedPreview` 的构建。

## 版本说明

本仓库当前交付衣序轻量版，来自原版 `5d34771` 的独立开发分支；当前架构版本在 `architecture/layered-mvvm` 分支维护。

`apk/` 中的 1.0 / 1.1 安装包，以及 `docs/测试记录.md` 和旧截图目录是保留的历史资料。近期功能、升级注意事项和各版本验证结果见[更新说明](CHANGELOG.md)。
