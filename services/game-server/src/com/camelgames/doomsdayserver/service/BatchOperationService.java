package com.camelgames.doomsdayserver.service;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.AllianceBatchOperationType;
import com.camelgames.doomsdayserver.GameEnums.UserBatchOperationType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceBatchOperation;
import com.camelgames.doomsdayserver.bean.BatchOperation;
import com.camelgames.doomsdayserver.bean.UserBatchOperation;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.service.activity.common.WorldBossActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WorldBossNewActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.dungeonexplorer.DungeonExplorerActivityManager;
import com.camelgames.doomsdayserver.service.dungeonexplorer.DungeonExplorerService;
import com.camelgames.storage.mysql.JdbcDBTool;

public class BatchOperationService {

    public static BatchOperationService instance;

    protected GameStorageManager storageManager;
    protected JdbcDBTool dbTool;

    protected static final int BATCH_SIZE = 100;

    public BatchOperationService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public void createUserBatchOperation(long userId, UserBatchOperationType operationType, int value) {
        UserBatchOperation b = new UserBatchOperation();
        b.setUserId(userId);
        b.setOperationType(operationType);
        b.setValue(value);
        storageManager.create(b);
    }

    public void createAllianceBatchOperation(long allianceId, AllianceBatchOperationType operationType, int value) {
        AllianceBatchOperation b = new AllianceBatchOperation();
        b.setAllianceId(allianceId);
        b.setOperationType(operationType);
        b.setValue(value);
        storageManager.create(b);
    }

    public void deleteBatchOperation(BatchOperation b) {
        this.storageManager.delete(b);
    }

    public void exec() {
        //        execOldBatch();
        execUserBatch();
        execAllianceBatch();
    }

    private void execAllianceBatch() {
        List<AllianceBatchOperation> list = dbTool.getList("select * from " + AllianceBatchOperation.EntryTableName + " limit " + BATCH_SIZE, new Object[] {},
                AllianceBatchOperation.class);
        if (list.size() > 0) {
            List<AllianceBatchOperation> needRemoveOperations = new ArrayList<AllianceBatchOperation>();
            for (AllianceBatchOperation b : list) {
                boolean needRemove = true;
                if (b.getOperationType() == null) {
                    LoggerService.error("null batch alliance operation type ,id={}", b.getId());
                    needRemove = false;
                } else {
                    switch (b.getOperationType()) {
                    case AllianceBoss: {
                        ArtifactBossService.instance.addAllianceFightCount(b.getAllianceId(), b.getValue());
                    }
                        break;
                    default:
                        LoggerService.error("unknown batch operation type {}", b.getOperationType());
                        needRemove = false;
                    }
                }
                if (needRemove) {
                    needRemoveOperations.add(b);
                }
            }
            for (AllianceBatchOperation b : needRemoveOperations) {
                dbTool.delete(b);
            }
        }
    }

    private void execUserBatch() {
        List<UserBatchOperation> list = dbTool.getList("select * from " + UserBatchOperation.EntryTableName + " limit " + BATCH_SIZE, new Object[] {},
                UserBatchOperation.class);
        if (list.size() > 0) {
            List<UserBatchOperation> needRemoveOperations = new ArrayList<UserBatchOperation>();
            for (UserBatchOperation b : list) {
                boolean needRemove = true;
                if (b.getOperationType() == null) {
                    LoggerService.error("null batch user operation type ,id={}", b.getId());
                    needRemove = false;
                } else {
                    switch (b.getOperationType()) {
                    case IncUserXp: {
                        long userId = b.getUserId();
                        UserInfo user = AccountService.instance.getUserInfo(userId);
                        if (user != null && user.isLocalUser()) {
                            int addXp = b.getValue();
                            AccountService.instance.checkAndIncreaseXp(user, addXp);
                        }
                    }
                        break;
                    case AttackWorldBossItemLog: {
                        {
                            int currentNum = WorldBossActivityManager.instance.getCurrentActivityNum();
                            if (currentNum > 0) {
                                WorldBossService.instance.addAttackWorldBossItemLog(currentNum, b.getValue());
                            }
                        }

                        {
                            int currentNum = WorldBossNewActivityManager.instance.getCurrentActivityNum();
                            if (currentNum > 0) {
                                WorldBossService.instance.addAttackWorldBossNewItemLog(currentNum, b.getValue());
                            }
                        }

                    }
                        break;
                        case DungeonAddAttackItemLog: {
                            int currentNum = DungeonExplorerActivityManager.instance.getCurrentActivityNum();
                            if (currentNum > 0) {
                                DungeonExplorerService.instance.addAttackDungeonMonsterItemLog(currentNum, b.getValue());
                            }
                        }
                        break;

                        case DungeonAddHpItemLog: {
                            int currentNum = DungeonExplorerActivityManager.instance.getCurrentActivityNum();
                            if (currentNum > 0) {
                                DungeonExplorerService.instance.addHpDungeonMonsterItemLog(currentNum, b.getValue());
                            }
                        }
                        break;

                    default:
                        LoggerService.error("unknown batch operation type {}", b.getOperationType());
                        needRemove = false;
                    }
                }
                if (needRemove) {
                    needRemoveOperations.add(b);
                }
            }
            for (UserBatchOperation b : needRemoveOperations) {
                dbTool.delete(b);
            }
        }
    }

    @Deprecated
    private void execOldBatch() {
        List<BatchOperation> list = dbTool.getList("select * from " + BatchOperation.EntryTableName + " limit " + BATCH_SIZE, new Object[] {},
                BatchOperation.class);
        if (list.size() > 0) {
            List<BatchOperation> needRemoveOperations = new ArrayList<BatchOperation>();
            for (BatchOperation b : list) {
                boolean needRemove = true;
                switch (b.getOperationType()) {
                case BatchOperation.TYPE_USER_XP: {
                    long userId = b.getTargetId();
                    UserInfo user = AccountService.instance.getUserInfo(userId);
                    if (user != null) {
                        int addXp = b.getValue();
                        AccountService.instance.checkAndIncreaseXp(user, addXp);
                    }
                }
                    break;
                case BatchOperation.TYPE_ALLIANCE_BOSS: {
                    ArtifactBossService.instance.addAllianceFightCount(b.getTargetId(), b.getValue());
                }
                    break;
                case BatchOperation.TYPE_ATTACK_WORLDBOSS_ITEM_LOG: {
                    int currentNum = WorldBossActivityManager.instance.getCurrentActivityNum();
                    if (currentNum > 0) {
                        WorldBossService.instance.addAttackWorldBossItemLog(currentNum, b.getValue());
                    }
                }
                    break;
                default:
                    LoggerService.error("unknown batch operation type {}", b.getOperationType());
                    needRemove = false;
                }
                if (needRemove) {
                    needRemoveOperations.add(b);
                }
            }
            for (BatchOperation b : needRemoveOperations) {
                this.deleteBatchOperation(b);
            }
        }        
    }
}
