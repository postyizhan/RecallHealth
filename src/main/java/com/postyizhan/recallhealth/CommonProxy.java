package com.postyizhan.recallhealth;

import java.io.File;

import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/**
 * 通用代理类
 * 处理服务器和客户端共用的逻辑
 */
public class CommonProxy {

    // 玩家生命值事件处理器
    protected PlayerHealthEventHandler healthEventHandler;
    protected PlayerHealthDataManager healthDataManager;

    // preInit "Run before anything else. Read your config, create blocks, items, etc, and register them with the
    // GameRegistry." (Remove if not needed)
    public void preInit(FMLPreInitializationEvent event) {
        Config.synchronizeConfiguration(event.getSuggestedConfigurationFile());

        RecallHealth.LOG.info(Config.greeting);
        RecallHealth.LOG.info("I am RecallHealth at version " + RecallHealth.VERSION);
    }

    // load "Do your mod setup. Build whatever data structures you care about. Register recipes." (Remove if not needed)
    public void init(FMLInitializationEvent event) {
        // 初始化生命值数据管理器和事件处理器
        initializeHealthSystem();
    }

    // postInit "Handle interaction with other mods, complete your setup based on this." (Remove if not needed)
    public void postInit(FMLPostInitializationEvent event) {}

    // register server commands in this event handler (Remove if not needed)
    public void serverStarting(FMLServerStartingEvent event) {
        // 在服务器启动时更新数据管理器的世界目录
        // 1.6.4: 直接从 MinecraftServer 获取世界文件夹
        File worldDirectory = new File(event.getServer().getFolderName());

        if (healthDataManager == null) {
            // 如果数据管理器还没有初始化，直接创建
            healthDataManager = new PlayerHealthDataManager(worldDirectory);
            if (healthEventHandler != null) {
                healthEventHandler.setDataManager(healthDataManager);
            }
            RecallHealth.LOG.info(
                "服务器启动时初始化生命值数据管理器，数据目录: " +
                healthDataManager.getDataDirectory().getAbsolutePath());
        } else {
            // 如果已经初始化，更新世界目录
            updateDataManager(worldDirectory);
        }
    }

    /**
     * 初始化生命值系统
     */
    protected void initializeHealthSystem() {
        if (Config.enableHealthRecall) {
            // 注册事件处理器
            if (healthEventHandler == null) {
                // 创建临时数据管理器（服务器启动时会重新创建）
                File tempDir = new File(".");
                healthDataManager = new PlayerHealthDataManager(tempDir);
                healthEventHandler = new PlayerHealthEventHandler(healthDataManager);
                
                // 注册 IPlayerTracker (1.6.4 方式)
                GameRegistry.registerPlayerTracker(healthEventHandler);
                
                // 注册 Forge 事件总线事件（用于世界保存/卸载等）
                MinecraftForge.EVENT_BUS.register(healthEventHandler);
                
                RecallHealth.LOG.info("已注册生命值恢复事件处理器");
            }
        } else {
            RecallHealth.LOG.info("生命值恢复功能已禁用");
        }
    }

    /**
     * 更新数据管理器的世界目录
     * 
     * @param worldDirectory 新的世界目录
     */
    public void updateDataManager(File worldDirectory) {
        if (healthEventHandler != null) {
            PlayerHealthDataManager newDataManager = new PlayerHealthDataManager(worldDirectory);
            healthEventHandler.setDataManager(newDataManager);
            this.healthDataManager = newDataManager;
            RecallHealth.LOG.info(
                "已更新生命值数据管理器，新数据目录: " +
                newDataManager.getDataDirectory().getAbsolutePath());
        }
    }

    /**
     * 获取生命值数据管理器
     * 
     * @return 数据管理器实例
     */
    public PlayerHealthDataManager getHealthDataManager() {
        return healthDataManager;
    }

    /**
     * 获取生命值事件处理器
     * 
     * @return 事件处理器实例
     */
    public PlayerHealthEventHandler getHealthEventHandler() {
        return healthEventHandler;
    }
}

