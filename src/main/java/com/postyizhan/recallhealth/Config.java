package com.postyizhan.recallhealth;

import java.io.File;

import net.minecraftforge.common.Configuration;

/**
 * 配置管理类
 * 负责加载和保存模组配置
 */
public class Config {

    // 基础配置
    public static String greeting = "Hello World";

    // 生命值恢复功能配置
    public static boolean enableHealthRecall = true;
    public static int healthRestoreDelay = 1000; // 毫秒
    public static boolean clearDataOnDeath = false;
    public static boolean clearDataOnRespawn = false;
    public static boolean logDetailedInfo = true;

    // 配置分类
    private static final String CATEGORY_HEALTH = "health_recall";

    /**
     * 同步配置文件
     * @param configFile 配置文件
     */
    public static void synchronizeConfiguration(File configFile) {
        Configuration configuration = new Configuration(configFile);

        try {
            configuration.load();

            // 基础配置
            greeting = configuration.get(Configuration.CATEGORY_GENERAL, "greeting", greeting, "How shall I greet?").getString();

            // 生命值恢复功能配置
            enableHealthRecall = configuration.get(CATEGORY_HEALTH, "enableHealthRecall", enableHealthRecall, "是否启用生命值恢复功能").getBoolean(enableHealthRecall);

            // 1.6.4: Configuration.get 不支持范围参数，需要手动验证
            healthRestoreDelay = configuration.get(CATEGORY_HEALTH, "healthRestoreDelay", healthRestoreDelay, "玩家登录后延迟多少毫秒恢复生命值（确保玩家完全加载，范围：100-10000）").getInt(healthRestoreDelay);
            // 验证范围
            if (healthRestoreDelay < 100) healthRestoreDelay = 100;
            if (healthRestoreDelay > 10000) healthRestoreDelay = 10000;

            clearDataOnDeath = configuration.get(CATEGORY_HEALTH, "clearDataOnDeath", clearDataOnDeath, "玩家死亡时是否清除其保存的生命值数据").getBoolean(clearDataOnDeath);

            clearDataOnRespawn = configuration.get(CATEGORY_HEALTH, "clearDataOnRespawn", clearDataOnRespawn, "玩家重生时是否清除其保存的生命值数据").getBoolean(clearDataOnRespawn);

            logDetailedInfo = configuration.get(CATEGORY_HEALTH, "logDetailedInfo", logDetailedInfo, "是否记录详细的日志信息").getBoolean(logDetailedInfo);

        } catch (Exception e) {
            RecallHealth.LOG.severe("加载配置文件时发生错误: " + e.getMessage());
        } finally {
            if (configuration.hasChanged()) {
                configuration.save();
            }
        }
    }
}

