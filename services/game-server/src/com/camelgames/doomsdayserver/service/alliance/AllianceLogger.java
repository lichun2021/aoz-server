package com.camelgames.doomsdayserver.service.alliance;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameEnums.AllianceLogCategory;
import com.camelgames.doomsdayserver.GameEnums.AllianceLogType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceLogItem;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.world.AllianceMapNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class AllianceLogger {
    private long allianceId;

    public AllianceLogger(long allianceId) {
        this.allianceId = allianceId;
    }

    public List<Long> getIds(AllianceLogCategory category, long startId, int count) {
        if (startId == 0) {
            startId = Long.MAX_VALUE;
        }
        List<Integer> typeIds = new ArrayList<Integer>();
        for (AllianceLogType type : AllianceLogType.values()) {
            if (type.name().startsWith(category.name())) {
                typeIds.add(type.id());
            }
        }

        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByAllianceId(allianceId);
        List<Long> ids = dbTool.getJdbcTemplate().queryForList(
                "select id from " + AllianceLogItem.EntryTableName + " where type in (" + StringUtils.join(typeIds, ",") + ") and alliance_id = ? and id < ? order by id desc limit 10  ",
                new Object[] { allianceId, startId }, Long.class);
        return ids;
    }

    private void addLogItem(final AllianceLogItem item) {
        AllianceService.instance.create(item);
    }

    public void removeItem(long id) {
        AllianceService.instance.deleteAllianceLogItem(id);
    }

    public List<AllianceLogItem> getLogItems(AllianceLogCategory category, long maxId) {
        List<Long> selectedIds = getIds(category, maxId, 10);
        List<AllianceLogItem> list = new ArrayList<AllianceLogItem>();
        for (Long id : selectedIds) {
            list.add(AllianceService.instance.getAllianceLogItem(allianceId, id));
        }
        return list;
    }

    private AllianceLogItem buildLogItem(AllianceLogType type) {
        AllianceLogItem item = new AllianceLogItem();
        item.setAllianceId(allianceId);
        item.setTime(Time.nowInt());
        item.setType(type);
        return item;
    }

    private AllianceLogItem buildSingleUserEvent(long userId, AllianceLogType type) {
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        AllianceLogItem item = buildLogItem(type);
        item.setStringValue1(userInfo.getName());
        item.setLongValue1(userId);
        return item;
    }

    private AllianceLogItem buildDoubleUserEvent(long userId, long userId2, AllianceLogType type) {
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        UserInfo userInfo2 = AccountService.instance.getUserInfo(userId2);
        AllianceLogItem item = buildLogItem(type);
        item.setStringValue1(userInfo.getName());
        item.setLongValue1(userId);
        item.setStringValue2(userInfo2.getName());
        item.setLongValue2(userId2);
        return item;
    }

    private AllianceLogItem buildBuildingEvent(long userId, int gid, AllianceLogType type) {
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        AllianceLogItem item = buildLogItem(type);
        item.setStringValue1(userInfo.getName());
        item.setLongValue1(userId);
        item.setIntValue1(gid);
        return item;
    }

    public void addAllianceCreateEvent(long userId) {
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(userInfo.getAllianceId());

        AllianceLogItem item = buildSingleUserEvent(userId, AllianceLogType.eventAllianceCreate);
        item.setTime(alliance.getCreateTime());
        addLogItem(item);
    }

    public void addAllianceJoinEvent(long userId, String leader) {
        AllianceLogItem item = buildSingleUserEvent(userId, AllianceLogType.eventAllianceJoin);
        if (StringUtils.isNotEmpty(leader)) {
            item.setStringValue2(leader);
            item.setIntValue1(1);
        } else {
            item.setIntValue1(0);
        }
        addLogItem(item);
    }

    public void addChangeChiefEvent(long userId) {
        addLogItem(buildSingleUserEvent(userId, AllianceLogType.eventAllianceChiefChange));
    }

    public void addKickMemberEvent(long userId, long targetUserId) {
        addLogItem(buildDoubleUserEvent(userId, targetUserId, AllianceLogType.eventAllianceKick));
    }

    public void addMemberQuitEvent(long userId) {
        addLogItem(buildSingleUserEvent(userId, AllianceLogType.eventAllianceLeave));
    }

    public void addChangeRankEvent(long userId, long targetUserId, int rank, boolean upOrDown) {
        AllianceLogItem logItem = buildDoubleUserEvent(userId, targetUserId, AllianceLogType.eventAllianceRankChange);
        logItem.setIntValue1(rank);
        logItem.setIntValue2(upOrDown ? 1 : 0);
        addLogItem(logItem);
    }

    public void addBuildingDemolishEvent(long userId, int gid) {
        addLogItem(buildBuildingEvent(userId, gid, AllianceLogType.eventAllianceBuildingDemolish));
    }

    public void addBuildingUpgradeEvent(long userId, int gid) {
        addLogItem(buildBuildingEvent(userId, gid, AllianceLogType.eventAllianceBuildingUpgrade));
    }

    public void addBuildingConstructEvent(long userId, int gid) {
        addLogItem(buildBuildingEvent(userId, gid, AllianceLogType.eventAllianceBuildingConstruct));
    }

    public void addPortableGateEvent(AllianceLogType type) {
        AllianceLogItem item = buildLogItem(type);
        addLogItem(item);
    }

    public void addMessage(long userId, String message) {
        AllianceLogItem logItem = buildSingleUserEvent(userId, AllianceLogType.message);
        logItem.setStringValue2(message);
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        if (userInfo.hasAlliance()) {
            AllianceInfo alliance = AllianceService.instance.getAllianceInfo(userInfo.getAllianceId());
            logItem.setStringValue3(alliance.getShortName());
        }
        addLogItem(logItem);
    }

    public void addSetRelationship(UserInfo user, long targetAllianceId, int relation) {
        WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(targetAllianceId);
        AllianceLogItem logItem = buildSingleUserEvent(user.getId(), AllianceLogType.eventAllianceSetRelationship);
        logItem.setStringValue2(worldAlliance.getShortName());
        logItem.setStringValue3(worldAlliance.getName());
        logItem.setLongValue2(worldAlliance.getId());
        logItem.setIntValue1(relation);
        addLogItem(logItem);
    }

    public void addBattleLog(WorldUser attacker, WorldUser defender, MapNode mapNode, boolean attackerWin, boolean quickFight, BattleReport battleReport) {
        long playBackId = battleReport != null && !quickFight ? battleReport.getId() : BattleReport.NO_REPORT;

        UserInfo attackerInfo = AccountService.instance.getUserInfo(attacker.getId());
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(allianceId);
        boolean isDefencer = BattleService.instance.isEnemy(attackerInfo, allianceInfo);
        AllianceLogItem logItem = this.buildLogItem(isDefencer ? AllianceLogType.battleDefence : AllianceLogType.battleAttack);
        logItem.setIntValue1(MapNode.idToX(mapNode.getId()));
        logItem.setIntValue2(MapNode.idToY(mapNode.getId()));
        logItem.setIntValue3(mapNode.getTypeId());
        if (isDefencer) {
            logItem.setIntValue4((!attackerWin) ? 1 : 0);
        } else {
            logItem.setIntValue4(attackerWin ? 1 : 0);
        }

        logItem.setLongValue1(attacker.getId());
        logItem.setStringValue1(attackerInfo.getName());
        if (attackerInfo.hasAlliance()) {
            AllianceInfo attackerAlliance = AllianceService.instance.getAllianceInfo(attackerInfo.getAllianceId());
            logItem.setStringValue2(attackerAlliance.getShortName());
        }

        if (mapNode.isAllianceNode()) {
            logItem.setBoolValue1(mapNode.isDeleted());
            AllianceMapNode allianceMapNode = ((AllianceMapNode) mapNode);
            AllianceInfo defencerAlliance = AllianceService.instance.getAllianceInfo(allianceMapNode.getAllianceId());
            logItem.setStringValue3(defencerAlliance.getShortName());

        } else {
            logItem.setLongValue2(defender.getId());
            logItem.setStringValue3(defender.getName());
        }
        if (defender != null && defender.hasAlliance()) {
            AllianceInfo defenderAllianceInfo = AllianceService.instance.getAllianceInfo(defender.getAllianceId());
            if (defenderAllianceInfo != null) {
                logItem.setStringValue4(defenderAllianceInfo.getShortName());
            }
        }

        logItem.setPlayBackId(playBackId);
        addLogItem(logItem);
    }

    public void addAllianceAppointmentOfficeEvent(long userId, int officeGid) {
        AllianceLogItem item = buildSingleUserEvent(userId, AllianceLogType.eventAppointmentAllianceOffice);
        item.setIntValue1(officeGid);
        item.setBoolValue1(true);
        addLogItem(item);

    }
    
    public void addAllianceShopBuy(long userId, int gid, int level, int count) {
        AllianceLogItem item = buildSingleUserEvent(userId, AllianceLogType.eventBuyInAlliShop);
        item.setIntValue1(gid);
        item.setIntValue2(level);
        item.setIntValue3(count);
        addLogItem(item);
    }

}
