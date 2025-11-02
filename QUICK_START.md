# RecallHealth 1.6.4 快速开始指南

## ✅ 构建成功！

模组已成功编译，jar 文件位于：
```
build/libs/RecallHealth-1.0.0.jar
```

## 🚀 立即使用

### 1. 安装模组

```powershell
# 复制到 Minecraft mods 文件夹
Copy-Item build\libs\RecallHealth-1.0.0.jar $env:APPDATA\.minecraft\mods\
```

或者手动复制：
- 从：`D:\code\RecallHealth\build\libs\RecallHealth-1.0.0.jar`
- 到：`%APPDATA%\.minecraft\mods\RecallHealth-1.0.0.jar`

### 2. 确认环境

- ✅ Minecraft 1.6.4
- ✅ Forge 9.11.1.964 或更高版本

### 3. 启动游戏

启动 Minecraft，在模组列表中应该能看到：
- **模组名称**: RecallHealth
- **版本**: 1.0.0
- **作者**: postyizhan

---

## 🎮 功能测试

### 基础功能测试

1. **创建世界** - 进入单人游戏
2. **受到伤害** - 让生命值降低到 15❤️ 左右
3. **退出世界** - 返回主菜单
4. **重新进入** - 再次加载该世界
5. **验证恢复** - 生命值应该恢复到 15❤️

### 查看日志

打开游戏日志查看模组输出：
```
.minecraft/logs/latest.log
```

应该能看到类似信息：
```
[INFO] I am RecallHealth at version 1.0.0
[INFO] 已注册生命值恢复事件处理器
[INFO] 玩家 XXX 登录，尝试恢复生命值数据
[INFO] 已恢复玩家 XXX 的生命值数据: 15.0/20.0
```

---

## ⚙️ 配置文件

首次运行后会生成配置文件：
```
.minecraft/config/recallhealth.cfg
```

### 默认配置
```ini
[general]
S:greeting=Hello World

[health_recall]
# 是否启用生命值恢复功能
B:enableHealthRecall=true

# 延迟恢复时间（毫秒）
I:healthRestoreDelay=1000

# 玩家死亡时是否清除数据
B:clearDataOnDeath=false

# 玩家重生时是否清除数据
B:clearDataOnRespawn=false

# 是否记录详细日志
B:logDetailedInfo=true
```

---

## 📊 数据存储

玩家生命值数据保存在：
```
.minecraft/saves/[世界名]/recallhealth/
```

每个玩家一个文件：
```
.minecraft/saves/MyWorld/recallhealth/
├── Steve.dat
├── Alex.dat
└── ...
```

---

## 🔧 重新构建

如果需要重新编译：

### 清理构建
```powershell
.\gradlew.bat clean
```

### 重新构建
```powershell
.\gradlew.bat build
```

### 一键清理+构建
```powershell
.\gradlew.bat clean build
```

---

## 📝 已修复的问题

✅ API 兼容性问题已修复：
- `getWorldDirectory()` → 使用 `getFolderName()`
- `setEntityHealth()` → 使用 `setHealth()`
- `Configuration.get()` 范围参数 → 手动验证

详细信息请查看：[BUILD_FIXES.md](BUILD_FIXES.md)

---

## 🐛 问题排查

### 模组无法加载

1. **检查 Forge 版本** - 必须是 9.11.1.964 或更高
2. **查看崩溃日志** - `.minecraft/crash-reports/`
3. **检查模组列表** - 在游戏中按 Mods 按钮

### 生命值未恢复

1. **检查配置** - `enableHealthRecall=true`
2. **查看日志** - 确认模组正常工作
3. **检查数据文件** - 确认 `.dat` 文件存在

### 配置文件未生成

1. 至少运行一次游戏
2. 手动创建配置文件
3. 重启游戏

---

## 📚 完整文档

- [README.md](README.md) - 完整使用说明
- [PORTING_NOTES.md](PORTING_NOTES.md) - 移植技术细节
- [BUILD_FIXES.md](BUILD_FIXES.md) - 构建问题修复
- [PROJECT_STRUCTURE.md](PROJECT_STRUCTURE.md) - 项目结构

---

## 🎯 核心特性

✅ 自动保存玩家生命值  
✅ 自动恢复玩家生命值  
✅ 单人/多人游戏支持  
✅ 完善的配置选项  
✅ NBT 数据存储  
✅ 详细的日志记录  

---

## 📧 反馈

如有问题或建议，欢迎反馈！

- **GitHub**: https://github.com/postyizhan/RecallHealth
- **版本**: 1.0.0 for Minecraft 1.6.4

---

## 🎉 开始使用

现在你可以：
1. ✅ 安装模组到游戏
2. ✅ 启动 Minecraft 1.6.4
3. ✅ 测试生命值保存/恢复功能
4. ✅ 根据需要调整配置

**祝游戏愉快！** 🎮

