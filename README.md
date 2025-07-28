# RecallHealth - 生命值恢复模组

一个用于Minecraft 1.7.10的Forge模组，能够在玩家退出世界时保存生命值数据，并在重新加入时恢复。

## 功能特性

### 🎯 核心功能
- **自动保存生命值** - 玩家退出世界时自动保存当前生命值
- **自动恢复生命值** - 玩家重新加入世界时自动恢复之前的生命值
- **支持单人和多人游戏** - 兼容单人存档和多人服务器
- **NBT数据存储** - 使用可靠的NBT格式存储玩家数据

### 🔧 技术特性
- **多事件监听** - 监听玩家登录、登出、加入世界、世界保存等事件
- **延迟恢复机制** - 确保玩家完全加载后再恢复生命值
- **错误处理** - 完善的异常捕获和日志记录
- **配置灵活** - 丰富的配置选项满足不同需求

## 安装方法

1. 确保已安装 **Minecraft 1.7.10** 和 **Minecraft Forge 10.13.4.1614**
2. 下载模组jar文件
3. 将jar文件放入 `.minecraft/mods` 文件夹
4. 启动游戏

## 配置选项

配置文件位置：`config/recallhealth.cfg`

### 基础配置
```ini
[general]
# 问候语设置
S:greeting=Hello World
```

### 生命值恢复配置
```ini
[health_recall]
# 是否启用生命值恢复功能
B:enableHealthRecall=true

# 玩家登录后延迟多少毫秒恢复生命值（确保玩家完全加载）
I:healthRestoreDelay=1000

# 玩家死亡时是否清除其保存的生命值数据
B:clearDataOnDeath=false

# 玩家重生时是否清除其保存的生命值数据
B:clearDataOnRespawn=false

# 是否记录详细的日志信息
B:logDetailedInfo=true
```

## 数据存储

- **存储位置**: `世界目录/recallhealth/`
- **文件格式**: `玩家UUID.dat` (NBT格式)
- **存储内容**: 
  - 玩家当前生命值
  - 玩家最大生命值
  - 最后保存时间

## 使用说明

### 单人游戏
1. 创建或加载世界
2. 受到伤害降低生命值
3. 退出世界
4. 重新进入世界 - 生命值将自动恢复

### 多人游戏
1. 加入服务器
2. 受到伤害降低生命值
3. 退出服务器
4. 重新加入服务器 - 生命值将自动恢复

## 日志信息

模组会在日志中记录以下信息：

```
[recallhealth]: 已注册生命值恢复事件处理器
[recallhealth]: 已更新生命值数据管理器，新数据目录: /path/to/world/recallhealth
[recallhealth]: 玩家 PlayerName 加入世界，尝试恢复生命值数据
[recallhealth]: 已保存玩家 PlayerName 的生命值数据: 15.0/20.0
[recallhealth]: 已恢复玩家 PlayerName 的生命值数据: 15.0/20.0
```

## 故障排除

### 生命值没有恢复
1. 检查配置文件中 `enableHealthRecall` 是否为 `true`
2. 查看日志是否有错误信息
3. 确认数据文件是否存在于 `世界目录/recallhealth/` 中
4. 检查玩家是否在有效状态（未死亡）

### 数据文件损坏
1. 删除对应的 `.dat` 文件
2. 重新进入游戏将创建新的数据文件

## 开发信息

- **版本**: 1.0.0
- **Minecraft版本**: 1.7.10
- **Forge版本**: 10.13.4.1614
- **开发者**: postyizhan
- **许可证**: MIT License

## 更新日志

### v1.0.0
- 初始版本发布
- 实现基础的生命值保存和恢复功能
- 添加配置系统
- 支持单人和多人游戏
- 完善的错误处理和日志记录

## 贡献

欢迎提交Issue和Pull Request来改进这个模组！

## 许可证

本项目采用MIT许可证 - 详见 [LICENSE](LICENSE) 文件
