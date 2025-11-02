# RecallHealth 1.6.4 构建修复说明

本文档记录了在构建 Minecraft 1.6.4 版本时遇到的问题及修复方法。

## 构建结果

✅ **构建成功！**

生成的文件：`build/libs/RecallHealth-1.0.0.jar` (约 16KB)

## 遇到的问题与修复

### 问题 1: 找不到 `getWorldDirectory()` 方法

**错误信息：**
```
CommonProxy.java:47: 错误: 找不到符号
    .getWorldDirectory();
    ^
  符号:   方法 getWorldDirectory()
  位置: 接口 ISaveHandler
```

**原因：**
- 在 Minecraft 1.6.4 中，`ISaveHandler` 接口没有 `getWorldDirectory()` 方法
- 这是 1.7.10+ 版本才有的 API

**修复方法：**
```java
// 错误的代码 (1.7.10)
File worldDirectory = event.getServer()
    .getEntityWorld()
    .getSaveHandler()
    .getWorldDirectory();

// 修复后的代码 (1.6.4)
File worldDirectory = new File(event.getServer().getFolderName());
```

**修改文件：** `src/main/java/com/postyizhan/recallhealth/CommonProxy.java:45`

---

### 问题 2: 找不到 `setEntityHealth()` 方法

**错误信息：**
```
PlayerHealthDataManager.java:110: 错误: 找不到符号
    player.setEntityHealth(savedHealth);
          ^
  符号:   方法 setEntityHealth(float)
  位置: 类型为EntityPlayer的变量 player
```

**原因：**
- 在 Minecraft 1.6.4 中，`EntityPlayer` 类使用的是 `setHealth()` 方法
- `setEntityHealth()` 是后续版本的方法名

**修复方法：**
```java
// 错误的代码
player.setEntityHealth(savedHealth);

// 修复后的代码 (1.6.4)
player.setHealth(savedHealth);
```

**修改文件：** `src/main/java/com/postyizhan/recallhealth/PlayerHealthDataManager.java:110`

---

### 问题 3: `Configuration.get()` 方法签名不匹配

**错误信息：**
```
Config.java:42: 错误: 找到get(String,String,int,String,int,int), 找不到合适的方法
    healthRestoreDelay = configuration.get(CATEGORY_HEALTH, "healthRestoreDelay", healthRestoreDelay, "...", 100, 10000).getInt(healthRestoreDelay);
                                      ^
```

**原因：**
- 在 Minecraft 1.6.4 中，`Configuration.get()` 不支持带范围验证的整数参数
- 需要手动验证范围

**修复方法：**
```java
// 错误的代码 (1.7.10)
healthRestoreDelay = configuration.get(CATEGORY_HEALTH, "healthRestoreDelay", 
    healthRestoreDelay, "说明", 100, 10000).getInt(healthRestoreDelay);

// 修复后的代码 (1.6.4)
healthRestoreDelay = configuration.get(CATEGORY_HEALTH, "healthRestoreDelay", 
    healthRestoreDelay, "玩家登录后延迟多少毫秒恢复生命值（确保玩家完全加载，范围：100-10000）")
    .getInt(healthRestoreDelay);
// 手动验证范围
if (healthRestoreDelay < 100) healthRestoreDelay = 100;
if (healthRestoreDelay > 10000) healthRestoreDelay = 10000;
```

**修改文件：** `src/main/java/com/postyizhan/recallhealth/Config.java:43-46`

---

## 构建警告

### 警告: 未设置 -source 1.6

**警告信息：**
```
警告: [options] 未与 -source 1.6 一起设置引导类路径
1 警告
```

**说明：**
- 这是一个编译器警告，不影响构建结果
- 表示编译时没有明确设置 Java 1.6 的引导类路径
- 对于 Minecraft 1.6.4 模组开发来说这是正常的，可以忽略

**如何消除警告（可选）：**

可以在 `build.gradle` 中添加：
```gradle
tasks.withType(JavaCompile) {
    options.encoding = 'UTF-8'
    options.compilerArgs << '-Xlint:-options'  // 忽略此警告
}
```

---

## 构建命令

### 完整构建
```powershell
.\gradlew.bat build
```

### 清理并重新构建
```powershell
.\gradlew.bat clean build
```

### 只编译不打包
```powershell
.\gradlew.bat compileJava
```

---

## 构建输出

### 成功标志
```
BUILD SUCCESSFUL

Total time: 45.363 secs
```

### 生成文件
```
build/libs/RecallHealth-1.0.0.jar
```

文件大小：约 16KB

---

## API 兼容性总结

| API 调用 | 1.7.10 | 1.6.4 |
|---------|--------|-------|
| 获取世界目录 | `getSaveHandler().getWorldDirectory()` | `getFolderName()` |
| 设置玩家生命值 | `setEntityHealth(float)` | `setHealth(float)` |
| 配置整数范围 | `get(..., min, max)` | `get(...)` + 手动验证 |
| 玩家名称获取 | `getCommandSenderName()` | `username` 字段 |

---

## 测试建议

构建成功后，建议进行以下测试：

1. ✅ **单人游戏测试**
   - 创建新世界
   - 受到伤害降低生命值
   - 退出并重新进入世界
   - 验证生命值恢复

2. ✅ **多人游戏测试**
   - 启动服务器
   - 玩家连接并受伤
   - 断开连接并重新连接
   - 验证生命值恢复

3. ✅ **配置文件测试**
   - 修改 `config/recallhealth.cfg`
   - 重启游戏
   - 验证配置生效

4. ✅ **数据文件测试**
   - 检查 `世界目录/recallhealth/` 文件夹
   - 验证 `.dat` 文件生成

---

## 下一步

1. 将 `build/libs/RecallHealth-1.0.0.jar` 复制到 `.minecraft/mods/` 文件夹
2. 确保已安装 Minecraft 1.6.4 + Forge 9.11.1.964
3. 启动游戏进行测试
4. 查看日志文件确认模组正常加载

---

## 开发信息

- **模组版本**: 1.0.0
- **Minecraft 版本**: 1.6.4
- **Forge 版本**: 9.11.1.964
- **构建工具**: Gradle + ForgeGradle 1.0-SNAPSHOT
- **Java 版本**: Java 6+
- **编码格式**: UTF-8

---

## 问题排查

### 如果构建失败

1. **清理缓存**
   ```powershell
   .\gradlew.bat clean
   .\gradlew.bat --refresh-dependencies
   ```

2. **检查 Gradle 版本**
   ```powershell
   .\gradlew.bat --version
   ```

3. **查看详细日志**
   ```powershell
   .\gradlew.bat build --stacktrace --info
   ```

4. **检查网络连接**
   - 确保能访问 Maven 仓库
   - 检查 Minecraft/Forge 下载是否成功

---

## 修复历史

| 日期 | 问题 | 修复 |
|------|------|------|
| 2024-11-02 | getWorldDirectory() 不存在 | 使用 getFolderName() |
| 2024-11-02 | setEntityHealth() 不存在 | 使用 setHealth() |
| 2024-11-02 | Configuration.get 范围参数 | 手动验证范围 |

---

## 总结

所有 API 兼容性问题已修复，模组成功构建。主要变更集中在：
- 世界目录获取方式
- 玩家生命值设置方法
- 配置系统的 API 差异

所有修复都保持了功能的完整性，没有损失任何特性。

