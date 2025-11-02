# RecallHealth 1.7.10 → 1.6.4 移植说明

本文档记录了从 Minecraft 1.7.10 版本移植到 1.6.4 版本的主要变化。

## 版本信息

- **源版本**: Minecraft 1.7.10 + Forge 10.13.4.1614
- **目标版本**: Minecraft 1.6.4 + Forge 9.11.1.964
- **模组版本**: 1.0.0

## 主要 API 变化

### 1. 日志系统

**1.7.10:**
```java
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public static final Logger LOG = LogManager.getLogger(MODID);
LOG.info("消息");
LOG.warn("警告");
LOG.error("错误", exception);
```

**1.6.4:**
```java
import java.util.logging.Logger;

public static final Logger LOG = Logger.getLogger(MODID);
LOG.info("消息");
LOG.warning("警告");
LOG.severe("错误: " + exception.getMessage());
```

### 2. 玩家标识符

**1.7.10:**
```java
import java.util.UUID;

UUID playerUUID = player.getUniqueID();
String playerName = player.getCommandSenderName();
```

**1.6.4:**
```java
// 1.6.4 不支持 UUID，使用玩家名
String playerName = player.username;
```

### 3. 事件系统

**1.7.10:**
```java
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;

@SubscribeEvent
public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
    // 处理逻辑
}
```

**1.6.4:**
```java
import cpw.mods.fml.common.IPlayerTracker;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraftforge.event.ForgeSubscribe;

// 实现 IPlayerTracker 接口
public class PlayerHealthEventHandler implements IPlayerTracker {
    @Override
    public void onPlayerLogin(EntityPlayer player) {
        // 处理逻辑
    }
    
    @Override
    public void onPlayerLogout(EntityPlayer player) {
        // 处理逻辑
    }
    
    @Override
    public void onPlayerRespawn(EntityPlayer player) {
        // 处理逻辑
    }
    
    @Override
    public void onPlayerChangedDimension(EntityPlayer player) {
        // 处理逻辑
    }
}

// 注册方式
GameRegistry.registerPlayerTracker(healthEventHandler);

// Forge 事件总线使用 @ForgeSubscribe
@ForgeSubscribe
public void onWorldSave(WorldEvent.Save event) {
    // 处理逻辑
}
```

### 4. 玩家生命值操作

**1.7.10:**
```java
float health = player.getHealth();
player.setHealth(newHealth);
String name = player.getCommandSenderName();
```

**1.6.4:**
```java
float health = player.getHealth();
player.setEntityHealth(newHealth);  // 方法名不同
String name = player.username;
```

### 5. 配置系统

**1.7.10:**
```java
import net.minecraftforge.common.config.Configuration;

Configuration config = new Configuration(configFile);
String value = config.getString("key", category, defaultValue, "comment");
int value = config.getInt("key", category, defaultValue, min, max, "comment");
```

**1.6.4:**
```java
import net.minecraftforge.common.Configuration;

Configuration config = new Configuration(configFile);
config.load();  // 需要手动调用 load

String value = config.get(category, "key", defaultValue, "comment").getString();
int value = config.get(category, "key", defaultValue, "comment", min, max).getInt(defaultValue);

if (config.hasChanged()) {
    config.save();
}
```

### 6. 构建系统

**1.7.10:**
- 使用 GTNewHorizons 的现代构建脚本
- Gradle 插件: com.gtnewhorizons.gtnhconvention
- 自动化的依赖管理

**1.6.4:**
- 使用 ForgeGradle 1.0-SNAPSHOT
- 手动配置 Minecraft 和 Forge 版本
- 需要手动下载某些依赖（如 argo）

## 功能保持一致

以下功能在移植过程中保持不变：

1. ✅ 自动保存玩家生命值
2. ✅ 自动恢复玩家生命值
3. ✅ NBT 数据存储格式
4. ✅ 配置选项（功能相同）
5. ✅ 单人/多人游戏支持
6. ✅ 世界保存/卸载事件处理
7. ✅ 延迟恢复机制
8. ✅ 错误处理和日志记录

## 数据存储变化

**1.7.10:**
- 文件名格式: `UUID.dat` (例如: `550e8400-e29b-41d4-a716-446655440000.dat`)
- 使用玩家 UUID 作为唯一标识符

**1.6.4:**
- 文件名格式: `玩家名.dat` (例如: `Player.dat`)
- 使用玩家名作为唯一标识符
- ⚠️ 注意：玩家改名后数据不会自动迁移

## 兼容性注意事项

### 优点
- ✅ 代码更简单，没有 UUID 依赖
- ✅ 适用于更早的服务器版本
- ✅ 性能开销更小

### 局限
- ⚠️ 无法跨版本迁移数据（UUID vs 玩家名）
- ⚠️ 玩家改名后会丢失已保存的生命值数据
- ⚠️ 离线模式服务器可能存在冲突风险

## 测试建议

### 单人游戏测试
1. 创建新世界
2. 受到伤害
3. 退出并重新进入世界
4. 验证生命值是否恢复

### 多人游戏测试
1. 启动本地服务器
2. 玩家加入服务器
3. 受到伤害
4. 退出并重新加入
5. 验证生命值是否恢复

### 配置测试
1. 修改配置文件中的各项设置
2. 重启游戏/服务器
3. 验证配置是否生效

### 数据文件测试
1. 检查 `世界目录/recallhealth/` 是否创建
2. 验证 `.dat` 文件是否正确生成
3. 测试数据文件损坏情况的处理

## 编译说明

```bash
# 清理之前的编译
gradlew.bat clean

# 编译项目
gradlew.bat build

# 输出文件位置
# build/libs/RecallHealth-1.0.0.jar
```

## 已知问题

1. **线程安全**: 延迟恢复机制使用了新线程，可能存在线程安全问题（建议测试）
2. **玩家改名**: 使用玩家名作为标识符，改名后数据不会自动迁移
3. **日志格式**: 1.6.4 的日志系统格式化功能较弱，使用字符串拼接

## 未来改进建议

1. 考虑添加玩家名到数据的映射缓存
2. 实现数据迁移工具（从 1.7.10 UUID 格式到 1.6.4 玩家名格式）
3. 优化线程安全性（使用 MinecraftServer 的调度器）
4. 添加数据备份功能

## 开发者信息

- **移植时间**: 2024
- **原作者**: postyizhan
- **移植版本**: 1.0.0 (1.6.4)
- **许可证**: MIT License

