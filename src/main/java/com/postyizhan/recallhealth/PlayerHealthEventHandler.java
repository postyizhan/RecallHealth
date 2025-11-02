package com.postyizhan.recallhealth;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.event.ForgeSubscribe;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.world.WorldEvent;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.IPlayerTracker;

/**
 * 玩家生命值事件处理器
 * 监听玩家登录和登出事件，自动保存和恢复生命值数据
 * 适配 Minecraft 1.6.4
 */
public class PlayerHealthEventHandler implements IPlayerTracker {

    private PlayerHealthDataManager dataManager;

    public PlayerHealthEventHandler(PlayerHealthDataManager dataManager) {
        this.dataManager = dataManager;
    }

    /**
     * 玩家登录事件处理 (IPlayerTracker 接口方法)
     * 在玩家登录时恢复其生命值数据
     */
    @Override
    public void onPlayerLogin(EntityPlayer player) {
        // 只在服务器端处理
        if (player instanceof EntityPlayerMP) {
            if (!Config.enableHealthRecall) {
                if (Config.logDetailedInfo) {
                    RecallHealth.LOG.info("生命值恢复功能已禁用，跳过玩家 " + player.username + " 的数据恢复");
                }
                return;
            }

            RecallHealth.LOG.info("玩家 " + player.username + " 登录，尝试恢复生命值数据");

            // 延迟一点时间再恢复生命值，确保玩家完全加载
            final EntityPlayer finalPlayer = player;
            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        Thread.sleep(Config.healthRestoreDelay);

                        // 再次检查玩家是否仍然在线
                        if (finalPlayer.worldObj != null && !finalPlayer.isDead) {
                            boolean restored = dataManager.loadPlayerHealth(finalPlayer);
                            if (restored) {
                                RecallHealth.LOG.info("成功恢复玩家 " + finalPlayer.username + " 的生命值");
                            } else if (Config.logDetailedInfo) {
                                RecallHealth.LOG.info("玩家 " + finalPlayer.username + " 没有可恢复的生命值数据");
                            }
                        }
                    } catch (InterruptedException e) {
                        RecallHealth.LOG.warning("恢复玩家 " + finalPlayer.username + " 生命值时被中断");
                        Thread.currentThread().interrupt();
                    }
                }
            }).start();
        }
    }

    /**
     * 玩家登出事件处理 (IPlayerTracker 接口方法)
     * 在玩家登出时保存其生命值数据
     */
    @Override
    public void onPlayerLogout(EntityPlayer player) {
        // 只在服务器端处理
        if (player instanceof EntityPlayerMP) {
            if (!Config.enableHealthRecall) {
                if (Config.logDetailedInfo) {
                    RecallHealth.LOG.info("生命值保存功能已禁用，跳过玩家 " + player.username + " 的数据保存");
                }
                return;
            }

            RecallHealth.LOG.info("玩家 " + player.username + " 登出，保存生命值数据");

            // 检查玩家是否处于有效状态
            if (player.getHealth() > 0 && !player.isDead) {
                dataManager.savePlayerHealth(player);
                RecallHealth.LOG.info("成功保存玩家 " + player.username + " 的生命值数据");
            } else {
                if (Config.logDetailedInfo) {
                    RecallHealth.LOG.info("玩家 " + player.username + " 已死亡或生命值无效，跳过保存");
                }

                // 如果玩家死亡，可以选择删除其保存的数据
                if (Config.clearDataOnDeath) {
                    dataManager.deletePlayerHealth(player.username);
                    RecallHealth.LOG.info("玩家 " + player.username + " 死亡，已清除其生命值数据");
                }
            }
        }
    }

    /**
     * 玩家重生事件处理 (IPlayerTracker 接口方法)
     * 在玩家重生时可以选择清除其保存的生命值数据
     */
    @Override
    public void onPlayerRespawn(EntityPlayer player) {
        // 只在服务器端处理
        if (player instanceof EntityPlayerMP && Config.clearDataOnRespawn) {
            RecallHealth.LOG.info("玩家 " + player.username + " 重生，清除生命值数据");
            dataManager.deletePlayerHealth(player.username);
        }
    }

    /**
     * 玩家改变维度事件处理 (IPlayerTracker 接口方法)
     * 1.6.4 需要实现此方法
     */
    @Override
    public void onPlayerChangedDimension(EntityPlayer player) {
        // 维度改变时保存数据
        if (player instanceof EntityPlayerMP && Config.enableHealthRecall) {
            if (player.getHealth() > 0 && !player.isDead) {
                dataManager.savePlayerHealth(player);
                if (Config.logDetailedInfo) {
                    RecallHealth.LOG.info("玩家 " + player.username + " 改变维度，保存生命值数据");
                }
            }
        }
    }

    /**
     * 获取数据管理器
     * 
     * @return 数据管理器实例
     */
    public PlayerHealthDataManager getDataManager() {
        return dataManager;
    }

    /**
     * 设置数据管理器
     *
     * @param dataManager 新的数据管理器实例
     */
    public void setDataManager(PlayerHealthDataManager dataManager) {
        this.dataManager = dataManager;
    }

    /**
     * 玩家加入世界事件处理（用于单人游戏）
     * 在单人游戏中，PlayerLogin可能不会触发，使用EntityJoinWorldEvent作为备选
     */
    @ForgeSubscribe
    public void onPlayerJoinWorld(EntityJoinWorldEvent event) {
        // 只处理玩家实体且在服务器端
        if (event.entity instanceof EntityPlayer && !event.world.isRemote) {
            EntityPlayer player = (EntityPlayer) event.entity;

            if (!Config.enableHealthRecall) {
                return;
            }

            if (Config.logDetailedInfo) {
                RecallHealth.LOG.info("玩家 " + player.username + " 加入世界，尝试恢复生命值数据");
            }

            // 延迟恢复生命值，确保玩家完全加载
            final EntityPlayer finalPlayer = player;
            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        Thread.sleep(Config.healthRestoreDelay);

                        // 再次检查玩家是否仍然在线且数据管理器可用
                        if (finalPlayer.worldObj != null && !finalPlayer.isDead && dataManager != null) {
                            boolean restored = dataManager.loadPlayerHealth(finalPlayer);
                            if (restored) {
                                RecallHealth.LOG.info("成功恢复玩家 " + finalPlayer.username + " 的生命值");
                            } else if (Config.logDetailedInfo) {
                                RecallHealth.LOG.info("玩家 " + finalPlayer.username + " 没有可恢复的生命值数据");
                            }
                        }
                    } catch (InterruptedException e) {
                        RecallHealth.LOG.warning("恢复玩家 " + finalPlayer.username + " 生命值时被中断");
                        Thread.currentThread().interrupt();
                    }
                }
            }).start();
        }
    }

    /**
     * 世界保存事件处理（用于单人游戏）
     * 在单人游戏中保存所有玩家的生命值数据
     */
    @ForgeSubscribe
    public void onWorldSave(WorldEvent.Save event) {
        // 只在服务器端处理
        if (!event.world.isRemote && Config.enableHealthRecall && dataManager != null) {
            // 保存所有在线玩家的生命值数据
            for (Object playerObj : event.world.playerEntities) {
                if (playerObj instanceof EntityPlayer) {
                    EntityPlayer player = (EntityPlayer) playerObj;
                    if (player.getHealth() > 0 && !player.isDead) {
                        dataManager.savePlayerHealth(player);
                        if (Config.logDetailedInfo) {
                            RecallHealth.LOG.info("世界保存时保存玩家 " + player.username + " 的生命值数据");
                        }
                    }
                }
            }
        }
    }

    /**
     * 世界卸载事件处理（用于单人游戏）
     * 在世界卸载时保存所有玩家的生命值数据
     */
    @ForgeSubscribe
    public void onWorldUnload(WorldEvent.Unload event) {
        // 只在服务器端处理
        if (!event.world.isRemote && Config.enableHealthRecall && dataManager != null) {
            // 保存所有在线玩家的生命值数据
            for (Object playerObj : event.world.playerEntities) {
                if (playerObj instanceof EntityPlayer) {
                    EntityPlayer player = (EntityPlayer) playerObj;
                    if (player.getHealth() > 0 && !player.isDead) {
                        dataManager.savePlayerHealth(player);
                        RecallHealth.LOG.info("世界卸载时保存玩家 " + player.username + " 的生命值数据");
                    }
                }
            }
        }
    }
}

