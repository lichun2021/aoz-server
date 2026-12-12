package com.camelgames.doomsdayserver.service.alliance;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.SummonMonsterNodeInfo;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.service.AllianceSummonDiffManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.world.AllianceBattleManager;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.SummonMonsterNode;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

public class AllianceSummonService {

    public static AllianceSummonService instance;
    protected GameStorageManager storageManager;

    public AllianceSummonService() {
        instance = this;
    }

    public void create(SummonMonsterNodeInfo info) {
        storageManager.create(info);
    }

    public void delete(SummonMonsterNodeInfo info) {
        storageManager.delete(info);
    }

    public void update(SummonMonsterNodeInfo info) {
        storageManager.update(info);
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public SummonMonsterNodeInfo findSummonNode(long infoId) {
        return this.storageManager.get(SummonMonsterNodeInfo.class, infoId);
    }

    public SummonMonsterNodeInfo createSummonNode(long nodeId, int gid, int level, double hp, long userId, long allianceId) {
        SummonMonsterNodeInfo info = new SummonMonsterNodeInfo();
        info.setAllianceId(allianceId);
        info.setGid(gid);
        info.setLevel(level);
        info.setHp(hp);
        info.setNodeId(nodeId);
        info.setSummonUser(userId);
        this.create(info);
        return info;
    }

    public void updateSummonNode(SummonMonsterNode node, double hp) {
        SummonMonsterNodeInfo info = this.findSummonNode(node.getInfoId());
        if (info == null) {
            info = createSummonNode(node.getId(), node.getGid(), node.getLevel(), hp, node.getUserId(), node.getAllianceId());
        } else {
            info.setHp(hp);
            this.update(info);
        }
        node = (SummonMonsterNode) MapNodeManager.getInstance().getMapNodeWrite(node.getId());
        node.needSync();
        node.setHp(hp);
        node.update();
    }

    public void deleteSummonNode(SummonMonsterNode node) {
        SummonMonsterNodeInfo info = this.findSummonNode(node.getInfoId());
        if (info != null) {
            this.delete(info);
        }
        List<TroopInfo> troops = TroopService.instance.getMarchingTroopList(node.getId());
        node.needSync();
        node.delete();
        for (TroopInfo troop : troops) {
            LoggerService.debug("remove AllianceBattleManager troop:{},userId:{}", troop.getId(), troop.getUserId());
            AllianceBattleManager.getInstance().refreshOnRemoveAttackingTroop(troop);
        }
    }

    public void checkSummonedMonsterCount(long allianceId, long userId) {
        int userSummonCount = this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForInt("select count(1) from " + SummonMonsterNodeInfo.EntryTableName
                + " where alliance_id=" + allianceId + " and summon_user=" + userId);
        Assertion.isTrue(userSummonCount == 0, RPCErrorType.ErrorSummonMonster1, "alliance %d user %d has already summoned monster", allianceId, userId);
        int allianceSummonCount = this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForInt("select count(1) from " + SummonMonsterNodeInfo.EntryTableName
                + " where alliance_id=" + allianceId);
        Assertion.isTrue(allianceSummonCount < AllianceSummonDiffManager.instance.getSummonMonsterCountLimit(), RPCErrorType.ErrorSummonMonster4,
                "alliance %d user %d has already summoned monster", allianceId, userId);
    }

    public void checkJoinAlliTimeLimit(long userId) {
        Assertion.isTrue(
                AllianceService.instance.getJoinAllianceTime(userId) + AllianceSummonDiffManager.instance.getSummonMonsterJoinAlliTime() <= Time.nowInt(),
                RPCErrorType.ErrorSummonMonster2, "user %d join alliance time limit", userId);
    }
}
