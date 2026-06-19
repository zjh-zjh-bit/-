# TaskManager - 安卓任务管理应用

一个简洁高效的安卓任务管理应用，帮助用户管理日常任务。

## 🌟 功能特性

### 📝 任务管理
- **创建任务**：支持自定义任务内容、选择日期、设置四档优先级（高/中高/中/低）
- **完成状态**：点击任务或复选框切换完成状态，自动添加划线效果
- **删除任务**：长按任务弹出确认对话框，支持删除错误添加的任务

### 📅 双视图展示
- **今日任务**：竖向列表展示当天所有任务
- **全部任务**：时间线布局，按日期分组展示所有任务，非今日任务显示倒计时（如"3天后"、"2天前"）

### 🎯 智能排序
- 按优先级降序排列
- 同优先级按创建时间升序
- 已完成任务自动后置

### 💾 数据持久化
- 使用 SharedPreferences 存储数据
- 应用重启后数据不丢失

## 🛠️ 技术栈

- **语言**：Kotlin
- **框架**：Android Jetpack (Fragment, ViewPager2, RecyclerView)
- **UI**：Material Design Components
- **数据存储**：SharedPreferences + Gson
- **构建工具**：Gradle 8.2

## 📁 项目结构

```
app/src/main/java/com/taskmanager/
├── ui/                 # 界面层
│   ├── MainActivity.kt           # 主活动
│   ├── TodayTasksFragment.kt     # 今日任务页
│   ├── AllTasksFragment.kt       # 全部任务页
│   └── AddTaskDialogFragment.kt  # 添加任务弹窗
├── adapter/            # 适配器
│   ├── TodayTaskAdapter.kt       # 今日任务列表适配器
│   ├── GlobalTaskAdapter.kt      # 全部任务列表适配器
│   └── ViewPagerAdapter.kt       # 页面切换适配器
├── model/              # 数据模型
│   └── Task.kt                   # 任务数据类（含 Priority 枚举）
└── util/               # 工具类
    ├── TaskManager.kt            # 任务管理（CRUD操作）
    ├── TaskSorter.kt             # 任务排序工具
    └── DateUtil.kt               # 日期工具（含倒计时计算）
```

## 🚀 快速开始

### 环境要求
- Android Studio Hedgehog | 2023.1.1+
- JDK 17+
- Android SDK API 24+

### 运行步骤
1. 使用 Android Studio 打开项目
2. 等待 Gradle 同步完成
3. 连接设备或启动模拟器
4. 点击 Run 按钮启动应用

## 📱 操作指南

| 操作 | 说明 |
|------|------|
| 添加任务 | 点击右下角 FAB 按钮，输入内容后确定 |
| 切换页面 | 左右滑动或点击顶部 Tab |
| 完成任务 | 点击任务项或勾选复选框 |
| 删除任务 | 长按任务项，确认后删除 |
