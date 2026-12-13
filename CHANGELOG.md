# 更新说明

本文件记录 `architecture/layered-mvvm` 分支的 Android 预览版。已安装同签名衣序轻量版的用户可以直接覆盖安装。升级前请先保存正在编辑的内容。[安装包校验值](apk/SHA256SUMS.txt)

## 2.0.0-alpha14 · 2026-12-13

衣橱首页的「穿搭灵感」和「批量录入」改为并排大按钮，带有衣服和相片图标。首页移除了单独显示的衣物件数，可在「我的」查看衣橱统计。

[查看衣橱首页](docs/screenshots-light/final/wardrobe-navigation.png) · [下载 alpha14 APK](apk/Yixu-Light-2.0.0-alpha14-debug.apk?raw=true)

## 2.0.0-alpha13 · 2026-12-13

穿搭日历顶部并排显示「安排计划」和「旅行日程」。右侧蓝色按钮带有行李箱图标，点击后进入所选日期的旅行日程。月历下方的蓝线图例用于辨认旅行日期。

[查看日历](docs/screenshots-light/final/trip-calendar.png) · [下载 alpha13 APK](apk/Yixu-Light-2.0.0-alpha13-debug.apk?raw=true)

## 2.0.0-alpha12 · 2026-12-13

- 「我的」直接显示账号资料。修改昵称、穿着历史、洗护历史、收纳位置、备份、改密和退出账号都可在本页操作。
- 点三项衣橱数字即可原位展开「衣橱观察」，查看近 30 天或全部时间的记录；再次点击即可收起。
- 移除「买前看一眼」和新衣录入时附带的同类衣物提示。衣橱仍支持按类别和颜色找衣。

[查看「我的」](docs/screenshots-light/final/profile-overview.png) · [查看统计](docs/screenshots-light/final/profile-insights.png) · [下载 alpha12 APK](apk/Yixu-Light-2.0.0-alpha12-debug.apk?raw=true)

## 2.0.0-alpha11 · 2026-12-13

- 旅行胶囊并入穿搭日历。「旅行日程」集中管理行程、已有胶囊和装箱清单，「我的」里的「轻装出门」入口已移除。
- 支持为旅行设置连续日期、手选行李和复用胶囊。日历蓝线标出旅行日期，当天可以选用胶囊中的组合，也可以切到整个衣橱临时补选。
- 旅行日期、清单和装箱进度均在本机保存，支持随加密备份恢复。升级后，原有胶囊可在日历中继续使用。

[下载 alpha11 APK](apk/Yixu-Light-2.0.0-alpha11-debug.apk?raw=true)

## 2.0.0-alpha10 · 2026-12-13

日历的计划与实际穿着卡片分别按各自保存的单品顺序展示小图和名称。实际穿着及历史记录显示当天确认穿过的单品。优先展示衣物照片，无照片时展示对应款式和颜色的插画。单品较多时会自动换行，点小图可打开衣物档案。

[查看日历界面](docs/screenshots-light/final/calendar-plan-actual.png) · [下载 alpha10 APK](apk/Yixu-Light-2.0.0-alpha10-debug.apk?raw=true)

## 2.0.0-alpha9 · 2026-12-13

- 新建或调整穿搭计划时，可勾选「同时收藏这套搭配」。默认只保存当天的计划。计划卡片也支持事后点「收藏这套」。
- 收藏保留搭配名称和所选衣物，日期和计划备注留在日历。同名、同一组衣物只收藏一次。改动已收藏搭配的单品后，可以把新组合作为另一套收藏保留。

[下载 alpha9 APK](apk/Yixu-Light-2.0.0-alpha9-debug.apk?raw=true)

## 2.0.0-alpha8 · 2026-12-13

- **衣橱里的穿搭灵感。** 在衣橱首页点「穿搭灵感」，即可组合、锁定或收藏单品搭配。从工具返回会回到衣橱，重新打开还能接着调整上次锁定的组合。
- **穿搭日历和洗护记录成为底部栏目。** 在「穿搭日历」选择日期、安排计划或登记穿着，在「洗护记录」切换衣物状态或查看历史。切换栏目会保留所选日期和洗护筛选。

Android 16 模拟器验证通过，包含 46 项 JVM 单元测试和 32 项 Android 测试。[底部导航测试](app/src/androidTest/java/com/wardrobe/atelier/MainNavigationTest.kt) · [下载 alpha8 APK](apk/Yixu-Light-2.0.0-alpha8-debug.apk?raw=true)

## 2.0.0-alpha7 · 2026-12-13

- **直接安排穿搭。** 在「我的 → 穿搭日历 → 安排计划 → 自选衣物」按名称搜索或按类别挑选单品。选一件即可保存，名称可省略。还没有收藏搭配时也能使用。
- **为当天换一件。** 在「已有搭配」选中一套，再切回「自选衣物」，原单品会预先勾选。增减单品和改名只写入这条计划，原收藏可继续使用。只有确认实际穿着后才生成穿着记录。
- **继续编辑。** 保存后可从日历重新打开计划。选择衣物时会显示已选数量，已有搭配列表使用简洁的单品缩略图。[查看实际界面](docs/screenshots-light/final/custom-plan.png)

**验证**　46 项 JVM 单元测试、31 项 Android 测试通过。新增的两项界面测试覆盖从空收藏创建计划、重建页面后保留所选衣物，以及从收藏创建并再次修改计划。测试同时核对原收藏和穿着记录。[测试代码](app/src/androidTest/java/com/wardrobe/atelier/CustomPlanTest.kt) · [下载 alpha7 APK](apk/Yixu-Light-2.0.0-alpha7-debug.apk?raw=true)

## 2.0.0-alpha6 · 2026-12-13

- **英文衣橱。** 示例衣物、默认收纳位置、自动生成的搭配名、表单和系统提示跟随应用语言。可以用英文名称、位置或颜色搜索衣物，用户自己填写的名称和备注保留原文。
- **精简灵感页。** 衣物预览下保留点按锁定提示，换一套和收藏放在底部。需要替换或跳过某件衣物时，展开「调整单品」。衣橱和个人页也精简了重复说明。[查看英文灵感页](docs/screenshots-language/language-qa/03-english-inspiration.png)
- **旧数据升级。** 从此版本起，会记录名称来自系统还是用户。更早的版本缺少这项标记，升级时，如果手填名称恰好与旧版的自动命名规则完全相同，它可能随语言切换显示译名。数据库中原有名称会保留。

**验证**　46 项 JVM 单元测试、29 项 Android 测试通过，覆盖语言切换、界面文字检查及同名衣物的备份恢复。[语言切换测试](app/src/androidTest/java/com/wardrobe/atelier/LanguageTest.kt) · [下载 alpha6 APK](apk/Yixu-Light-2.0.0-alpha6-debug.apk?raw=true)
