# 学习助手APP - 配置说明

## 项目简介
这是一款为程序员打造的学习管理APP，包含天气查询、心得笔记、技能规划等功能。

## 功能模块

### 1. 登录注册模块 ✅
- 使用Room数据库（基于SQLite）存储用户数据
- 支持记住密码功能
- 完整的输入验证和错误提示

### 2. 主架构 ✅
- 使用Jetpack Compose实现底部导航
- 三个主要页面：天气、心得、规划
- 流畅的页面切换体验

### 3. 天气模块 ✅
- 集成天启天气API
- 显示详细的天气信息
- 支持城市查询

**配置步骤：**
1. 访问 http://tianqiapi.com/ 注册账号
2. 获取appid和appsecret
3. 在 `WeatherScreen.kt` 第43-44行替换为你的appid和appsecret

```kotlin
appId = "your_appid" // 替换这里
appSecret = "your_appsecret" // 替换这里
```

### 4. 心得沉淀模块 ✅
- 列表展示所有笔记
- 新建、编辑、删除笔记
- 支持多选批量删除
- 显示创建和修改时间

### 5. 技能规划模块 ✅
- 列表展示学习计划
- 新建、编辑、删除规划
- 支持按状态筛选（全部/未完成/已完成）
- 支持多选批量删除
- 显示开始时间、持续时间和结束时间

## 技术栈

- **语言**: Kotlin
- **UI框架**: Jetpack Compose
- **数据库**: Room (SQLite)
- **网络请求**: Retrofit + OkHttp
- **异步处理**: Coroutines + Flow
- **架构模式**: MVVM

## 项目结构

```
com.qg.studuyhelper
├── data                    # 数据层
│   ├── model              # 数据模型
│   │   ├── User.kt        # 用户实体
│   │   ├── Note.kt        # 笔记实体
│   │   └── StudyPlan.kt   # 学习规划实体
│   ├── dao                # 数据访问对象
│   │   ├── UserDao.kt
│   │   ├── NoteDao.kt
│   │   └── StudyPlanDao.kt
│   ├── AppDatabase.kt     # Room数据库
│   └── network            # 网络层
│       ├── WeatherApiService.kt
│       ├── WeatherResponse.kt
│       └── RetrofitClient.kt
├── viewmodel              # ViewModel层
│   ├── UserViewModel.kt
│   ├── NoteViewModel.kt
│   └── StudyPlanViewModel.kt
├── ui                     # UI层
│   ├── auth               # 认证页面
│   │   ├── LoginScreen.kt
│   │   └── RegisterScreen.kt
│   ├── main               # 主界面
│   │   └── MainScreen.kt
│   ├── weather            # 天气页面
│   │   └── WeatherScreen.kt
│   ├── notes              # 笔记页面
│   │   ├── NotesScreen.kt
│   │   └── NoteDetailScreen.kt
│   └── plans              # 规划页面
│       ├── StudyPlansScreen.kt
│       ├── PlanDetailScreen.kt
│       └── AddPlanDialog.kt
├── utils                  # 工具类
│   └── DateUtils.kt       # 日期工具
└── MainActivity.kt        # 主Activity
```

## 运行要求

- Android Studio Hedgehog 或更高版本
- JDK 11 或更高版本
- Android SDK 24+ (Android 7.0+)
- Gradle 9.3.1+

## 编译运行

1. 使用Android Studio打开项目
2. 等待Gradle同步完成
3. 连接Android设备或启动模拟器
4. 点击Run按钮运行

## 进阶功能（可选实现）

以下功能已在架构中预留，可以根据需要继续开发：

### 1. AI智能助手
- 集成星火大模型SDK
- 实现智能问答
- 心得自动总结
- 学习路径建议

### 2. 可视化成长
- 集成MPAndroidChart
- 学习时长统计图表
- 完成情况分析

### 3. 智能交互
- 学习提醒通知
- 便捷登录优化
- 实时反馈机制

### 4. 主题定制
- 多主题切换
- 个性化配色方案

## 注意事项

1. **天气API配置**：必须先注册天启天气并配置appid和appsecret才能正常使用天气功能
2. **网络权限**：应用已申请网络权限，确保设备可以访问互联网
3. **数据存储**：所有数据存储在本地，卸载应用会清除数据
4. **密码安全**：当前密码明文存储，生产环境应该加密存储

## 开发者

本项目为学习演示项目，代码结构清晰，注释完整，便于二次开发和维护。

## 许可证

MIT License
