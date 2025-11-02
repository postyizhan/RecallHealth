package com.postyizhan.recallhealth;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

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

    public static void synchronizeConfiguration(File configFile) {
        Configuration configuration = new Configuration(configFile);

        // 基础配置
        greeting = configuration.getString("greeting", Configuration.CATEGORY_GENERAL, greeting, "How shall I greet?");

        // 生命值恢复功能配置
        enableHealthRecall = configuration
            .getBoolean("enableHealthRecall", CATEGORY_HEALTH, enableHealthRecall, "是否启用生命值恢复功能");

        healthRestoreDelay = configuration.getInt(
            "healthRestoreDelay",
            CATEGORY_HEALTH,
            healthRestoreDelay,
            100,
            10000,
            "玩家登录后延迟多少毫秒恢复生命值（确保玩家完全加载）");

        clearDataOnDeath = configuration
            .getBoolean("clearDataOnDeath", CATEGORY_HEALTH, clearDataOnDeath, "玩家死亡时是否清除其保存的生命值数据");

        clearDataOnRespawn = configuration
            .getBoolean("clearDataOnRespawn", CATEGORY_HEALTH, clearDataOnRespawn, "玩家重生时是否清除其保存的生命值数据");

        logDetailedInfo = configuration.getBoolean("logDetailedInfo", CATEGORY_HEALTH, logDetailedInfo, "是否记录详细的日志信息");

        if (configuration.hasChanged()) {
            configuration.save();
        }
    }
}
