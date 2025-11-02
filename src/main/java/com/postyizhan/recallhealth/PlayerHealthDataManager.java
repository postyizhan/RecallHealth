package com.postyizhan.recallhealth;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.UUID;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;

/**
 * 玩家生命值数据管理器
 * 负责保存和加载玩家生命值数据到NBT文件
 * 适配 Minecraft 1.6.4
 */
public class PlayerHealthDataManager {

    private static final String DATA_FOLDER = "recallhealth";
    private static final String HEALTH_KEY = "health";
    private static final String MAX_HEALTH_KEY = "maxHealth";
    private static final String LAST_SAVED_KEY = "lastSaved";

    private final File dataDirectory;

    public PlayerHealthDataManager(File worldDirectory) {
        this.dataDirectory = new File(worldDirectory, DATA_FOLDER);
        if (!dataDirectory.exists()) {
            dataDirectory.mkdirs();
        }
    }

    /**
     * 保存玩家生命值数据
     * 
     * @param player 玩家实体
     */
    public void savePlayerHealth(EntityPlayer player) {
        if (player == null) {
            RecallHealth.LOG.warning("尝试保存空玩家的生命值数据");
            return;
        }

        // 获取玩家标识符（1.6.4 使用玩家名）
        String playerIdentifier = getPlayerIdentifier(player);
        File playerDataFile = getPlayerDataFile(playerIdentifier);

        try {
            NBTTagCompound playerData = new NBTTagCompound();
            playerData.setFloat(HEALTH_KEY, player.getHealth());
            playerData.setFloat(MAX_HEALTH_KEY, player.getMaxHealth());
            playerData.setLong(LAST_SAVED_KEY, System.currentTimeMillis());

            // 确保父目录存在
            File parentDir = playerDataFile.getParentFile();
            if (!parentDir.exists()) {
                parentDir.mkdirs();
            }

            // 写入NBT文件
            FileOutputStream fileOutputStream = new FileOutputStream(playerDataFile);
            CompressedStreamTools.writeCompressed(playerData, fileOutputStream);
            fileOutputStream.close();

            RecallHealth.LOG.info(
                String.format("已保存玩家 %s 的生命值数据: %.1f/%.1f",
                    player.username,
                    player.getHealth(),
                    player.getMaxHealth()));

        } catch (IOException e) {
            RecallHealth.LOG.severe("保存玩家 " + player.username + " 生命值数据时发生错误: " + e.getMessage());
        }
    }

    /**
     * 加载并恢复玩家生命值数据
     * 
     * @param player 玩家实体
     * @return 是否成功恢复数据
     */
    public boolean loadPlayerHealth(EntityPlayer player) {
        if (player == null) {
            RecallHealth.LOG.warning("尝试加载空玩家的生命值数据");
            return false;
        }

        String playerIdentifier = getPlayerIdentifier(player);
        File playerDataFile = getPlayerDataFile(playerIdentifier);

        if (!playerDataFile.exists()) {
            if (Config.logDetailedInfo) {
                RecallHealth.LOG.info("玩家 " + player.username + " 没有保存的生命值数据");
            }
            return false;
        }

        try {
            FileInputStream fileInputStream = new FileInputStream(playerDataFile);
            NBTTagCompound playerData = CompressedStreamTools.readCompressed(fileInputStream);
            fileInputStream.close();

            if (playerData.hasKey(HEALTH_KEY)) {
                float savedHealth = playerData.getFloat(HEALTH_KEY);
                float savedMaxHealth = playerData.getFloat(MAX_HEALTH_KEY);
                long lastSaved = playerData.getLong(LAST_SAVED_KEY);

                // 设置玩家生命值 (1.6.4 使用 setHealth)
                player.setHealth(savedHealth);

                // 如果最大生命值发生变化，也需要更新
                if (Config.logDetailedInfo && savedMaxHealth != player.getMaxHealth()) {
                    RecallHealth.LOG.info(
                        String.format("玩家 %s 的最大生命值已变化: %.1f -> %.1f",
                            player.username,
                            savedMaxHealth,
                            player.getMaxHealth()));
                }

                RecallHealth.LOG.info(
                    String.format("已恢复玩家 %s 的生命值数据: %.1f/%.1f (保存时间: %s)",
                        player.username,
                        savedHealth,
                        player.getMaxHealth(),
                        new java.util.Date(lastSaved)));

                return true;
            }

        } catch (IOException e) {
            RecallHealth.LOG.severe("加载玩家 " + player.username + " 生命值数据时发生错误: " + e.getMessage());
        }

        return false;
    }

    /**
     * 删除玩家生命值数据
     * 
     * @param playerIdentifier 玩家标识符
     * @return 是否成功删除
     */
    public boolean deletePlayerHealth(String playerIdentifier) {
        File playerDataFile = getPlayerDataFile(playerIdentifier);
        if (playerDataFile.exists()) {
            boolean deleted = playerDataFile.delete();
            if (deleted) {
                RecallHealth.LOG.info("已删除玩家 " + playerIdentifier + " 的生命值数据");
            } else {
                RecallHealth.LOG.warning("无法删除玩家 " + playerIdentifier + " 的生命值数据文件");
            }
            return deleted;
        }
        return true; // 文件不存在也算删除成功
    }

    /**
     * 检查玩家是否有保存的生命值数据
     * 
     * @param playerIdentifier 玩家标识符
     * @return 是否存在数据
     */
    public boolean hasPlayerHealthData(String playerIdentifier) {
        return getPlayerDataFile(playerIdentifier).exists();
    }

    /**
     * 获取玩家标识符
     * 1.6.4 版本使用玩家名
     * 
     * @param player 玩家实体
     * @return 玩家标识符
     */
    private String getPlayerIdentifier(EntityPlayer player) {
        // 1.6.4 版本使用玩家名作为标识符
        return player.username;
    }

    /**
     * 获取玩家数据文件
     * 
     * @param playerIdentifier 玩家标识符
     * @return 数据文件
     */
    private File getPlayerDataFile(String playerIdentifier) {
        return new File(dataDirectory, playerIdentifier + ".dat");
    }

    /**
     * 获取数据目录
     * 
     * @return 数据目录
     */
    public File getDataDirectory() {
        return dataDirectory;
    }

    /**
     * 清理所有玩家数据（谨慎使用）
     * 
     * @return 清理的文件数量
     */
    public int clearAllPlayerData() {
        int deletedCount = 0;
        File[] files = dataDirectory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isFile() && file.getName().endsWith(".dat")) {
                    if (file.delete()) {
                        deletedCount++;
                    }
                }
            }
        }
        RecallHealth.LOG.info("已清理 " + deletedCount + " 个玩家生命值数据文件");
        return deletedCount;
    }
}

