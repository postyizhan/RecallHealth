# RecallHealth 1.6.4 项目结构

本文档说明了移植后的 RecallHealth 模组的完整项目结构。

## 📁 项目目录树

```
RecallHealth/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── postyizhan/
│       │           └── recallhealth/
│       │               ├── RecallHealth.java              # 主模组类
│       │               ├── Config.java                    # 配置管理
│       │               ├── PlayerHealthDataManager.java   # 数据管理器
│       │               ├── PlayerHealthEventHandler.java  # 事件处理器
│       │               ├── CommonProxy.java               # 通用代理
│       │               └── ClientProxy.java               # 客户端代理
│       └── resources/
│           ├── mcmod.info                                 # 模组信息
│           └── LICENSE                                    # 许可证文件
│
├── gradle/                                                # Gradle 包装器
├── build.gradle                                           # Gradle 构建脚本
├── gradlew.bat                                           # Windows Gradle 包装器
├── init.gradle                                           # Gradle 初始化脚本
├── .gitignore                                            # Git 忽略规则
├── .gitattributes                                        # Git 属性
├── LICENSE                                               # 项目许可证
├── README.md                                             # 项目说明文档
├── PORTING_NOTES.md                                      # 移植说明文档
└── PROJECT_STRUCTURE.md                                  # 本文件

└── RecallHealth-1.7.10/                                  # 原 1.7.10 版本（参考）
```

## 📄 核心文件说明

### Java 源代码

#### 1. **RecallHealth.java**
- **作用**: 主模组入口类
- **注解**: @Mod
- **功能**: 
  - 定义模组 ID 和版本
  - 管理模组生命周期
  - 代理系统初始化

#### 2. **Config.java**
- **作用**: 配置文件管理
- **功能**:
  - 加载和保存配置
  - 提供配置选项访问
  - 配置验证

#### 3. **PlayerHealthDataManager.java**
- **作用**: 玩家生命值数据管理
- **功能**:
  - 保存玩家生命值到 NBT 文件
  - 从 NBT 文件加载生命值
  - 管理数据文件的增删改查
  - 数据目录管理

#### 4. **PlayerHealthEventHandler.java**
- **作用**: 游戏事件监听和处理
- **实现接口**: IPlayerTracker
- **监听事件**:
  - 玩家登录 (onPlayerLogin)
  - 玩家登出 (onPlayerLogout)
  - 玩家重生 (onPlayerRespawn)
  - 玩家改变维度 (onPlayerChangedDimension)
  - 玩家加入世界 (EntityJoinWorldEvent)
  - 世界保存 (WorldEvent.Save)
  - 世界卸载 (WorldEvent.Unload)

#### 5. **CommonProxy.java**
- **作用**: 服务器端和客户端通用代理
- **功能**:
  - 初始化健康系统
  - 注册事件处理器
  - 管理数据管理器生命周期

#### 6. **ClientProxy.java**
- **作用**: 客户端特定代理
- **功能**: 继承 CommonProxy，可扩展客户端特定功能

### 资源文件

#### 1. **mcmod.info**
```json
{
  "modid": "recallhealth",
  "name": "RecallHealth",
  "version": "1.0.0",
  "mcversion": "1.6.4"
}
```

#### 2. **LICENSE**
- MIT License

### 构建文件

#### 1. **build.gradle**
```gradle
version = "1.0.0"
group = "com.postyizhan.recallhealth"
archivesBaseName = "RecallHealth"

minecraft {
    version = "1.6.4-9.11.1.964"
}
```

## 🔧 编译和运行

### 编译模组

```powershell
# 清理之前的编译
.\gradlew.bat clean

# 编译项目
.\gradlew.bat build
```

### 输出文件

编译成功后，jar 文件位于：
```
build/libs/RecallHealth-1.0.0.jar
```

### 开发环境设置

```powershell
# 设置开发工作空间
.\gradlew.bat setupDecompWorkspace

# 生成 IDE 项目文件（如果使用 Eclipse）
.\gradlew.bat eclipse

# 生成 IDE 项目文件（如果使用 IntelliJ IDEA）
.\gradlew.bat idea
```

## 📊 数据存储结构

### 游戏中的数据目录

```
.minecraft/
└── saves/
    └── [世界名称]/
        └── recallhealth/              # 数据目录
            ├── Player1.dat            # 玩家1的数据
            ├── Player2.dat            # 玩家2的数据
            └── ...
```

### NBT 数据格式

每个 `.dat` 文件包含：
```
NBTTagCompound {
    health: float        # 当前生命值
    maxHealth: float     # 最大生命值
    lastSaved: long      # 最后保存时间戳
}
```

## 🎮 配置文件

### 配置文件位置

```
.minecraft/config/recallhealth.cfg
```

### 配置选项

```ini
[general]
S:greeting=Hello World

[health_recall]
B:enableHealthRecall=true
I:healthRestoreDelay=1000
B:clearDataOnDeath=false
B:clearDataOnRespawn=false
B:logDetailedInfo=true
```

## 🔄 与 1.7.10 版本的主要差异

| 特性 | 1.7.10 | 1.6.4 |
|------|--------|-------|
| 玩家标识 | UUID | 玩家名 |
| 日志系统 | Log4j2 | java.util.logging |
| 事件注解 | @SubscribeEvent | @ForgeSubscribe + IPlayerTracker |
| 玩家登录事件 | PlayerEvent.PlayerLoggedInEvent | IPlayerTracker.onPlayerLogin |
| 玩家名获取 | player.getCommandSenderName() | player.username |
| 设置生命值 | player.setHealth() | player.setEntityHealth() |
| 配置加载 | 自动加载 | 手动调用 config.load() |

## 📝 开发注意事项

1. **线程安全**: 延迟恢复使用了独立线程，需要注意线程安全问题
2. **玩家标识**: 使用玩家名，不支持改名后的数据迁移
3. **API 兼容**: 严格遵循 Minecraft 1.6.4 和 Forge 9.11.1.964 的 API
4. **编码格式**: 所有文件使用 UTF-8 编码

## 🧪 测试清单

- [ ] 单人游戏 - 生命值保存
- [ ] 单人游戏 - 生命值恢复
- [ ] 多人游戏 - 生命值保存
- [ ] 多人游戏 - 生命值恢复
- [ ] 配置文件加载
- [ ] 配置选项生效
- [ ] 玩家死亡处理
- [ ] 玩家重生处理
- [ ] 维度切换处理
- [ ] 世界保存/卸载
- [ ] 数据文件创建
- [ ] 数据文件读取
- [ ] 日志输出正常

## 📚 相关文档

- [README.md](README.md) - 用户使用文档
- [PORTING_NOTES.md](PORTING_NOTES.md) - 详细移植说明
- [LICENSE](LICENSE) - 开源许可证

## 👥 贡献

欢迎提交问题和改进建议！

## 📧 联系方式

- **作者**: postyizhan
- **GitHub**: https://github.com/postyizhan/RecallHealth
- **版本**: 1.0.0 (Minecraft 1.6.4)

