package com.camelgames.doomsdayserver.cross.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.AlliBattleCostStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.allibattle.AlliBattleCostItem;
import com.camelgames.doomsdayserver.bean.allibattle.AlliBattleFlagAlliance;
import com.camelgames.doomsdayserver.bean.allibattle.AlliBattleFlagUser;
import com.camelgames.doomsdayserver.cross.AlliBattleDBToolManager;
import com.camelgames.doomsdayserver.cross.AlliBattleDataManager;
import com.camelgames.doomsdayserver.cross.AlliBattleRankBoardManager;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.bean.CrossUserArmy;
import com.camelgames.doomsdayserver.cross.manager.DeclareMailManager;
import com.camelgames.doomsdayserver.cross.manager.ProtectManager;
import com.camelgames.doomsdayserver.cross.manager.SettleMailManager;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AlliBattleFlagService;
import com.camelgames.doomsdayserver.service.AlliBattleItemService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OfflineMsgPushManager;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class LoadAlliBattleDataEvent extends ScheduleEvent {

    public static long counter = 0;

    @Override
    public void exec() {
        // 加载数据
        LoggerService.debug("LoadAlliBattleDataEvent load allibattle");
        AlliBattleDataManager.instance.loadAlliBattle();
        LoggerService.debug("LoadAlliBattleDataEvent load joining");
        AlliBattleDataManager.instance.loadJoining();
        
        OfflineMsgPushManager.checkWar();

        if (counter % 5 == 0) {
            // 检查flag
            LoggerService.debug("LoadAlliBattleDataEvent check flag alliance");
            checkFlagAlliance();
            LoggerService.debug("LoadAlliBattleDataEvent check flag user");
            // checkFlagUser();
            LoggerService.debug("LoadAlliBattleDataEvent check cost item");
            checkCostItem();

            // 检查邮件flag
            LoggerService.debug("LoadAlliBattleDataEvent check declare mail");
            checkDeclare();
            LoggerService.debug("LoadAlliBattleDataEvent check reminder mail");
            checkReminder();
            LoggerService.debug("LoadAlliBattleDataEvent check settle mail");
            checkSettle();
            LoggerService.debug("LoadAlliBattleDataEvent check protect mail");
            checkProtect();
            LoggerService.debug("LoadAlliBattleDataEvent successed");

            AlliBattleRankBoardManager.instance.load();
        }
        counter += 1;
    }

    @Override
    public String getId() {
        return this.getClass().getName();
    }

    private void checkFlagAlliance() {
        for (AlliBattle war : AlliBattleDataManager.instance.getAlliBattleMap().values()) {
            AlliBattleFlagService.instance.createAllianceFlag(war);
        }
    }

    private void checkFlagUser() {
        List<CrossUserArmy> armys = AlliBattleDBToolManager.instance.findArmys();
        for (CrossUserArmy army : armys) {
            if (army.getCurrentJoinWarId() == 0)
                continue;
            AlliBattle war = AlliBattleDataManager.instance.getAlliBattleMap().get(army.getCurrentJoinWarId());
            if (war == null || war.isEnd())
                continue;
            AlliBattleFlagService.instance.createUserFlag(army);
        }
    }

    private void checkCostItem() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        List<AlliBattleCostItem> items = dbTool.queryList("select * from " + AlliBattleCostItem.EntryTableName + " where status=? and cost_time<?", AlliBattleCostItem.class, new Object[] {
                AlliBattleCostStatus.cost.id(), (Time.nowLong() - 2 * Time.Minute) });
        if (items.size() == 0)
            return;
        List<Long> success = AlliBattleDBToolManager.instance.findCostRecordSuccess();
        for (AlliBattleCostItem item : items) {
            if (success.contains(item.getId())) {
                item.setStatus(AlliBattleCostStatus.success);
                AlliBattleItemService.instance.update(item);
            } else {
                item.setStatus(AlliBattleCostStatus.failed);
                AlliBattleItemService.instance.update(item);

                UserInfo user = AccountService.instance.getUserInfo(item.getUserId());
                if (user != null) {
                    RewardService.getInstance().giveRewards(user, item.getCost());
                }
            }
        }
    }

    private void checkDeclare() {
        List<AlliBattleFlagAlliance> flags = AlliBattleFlagService.instance.unDeclare();
        for (AlliBattleFlagAlliance flag : flags) {
            DeclareMailManager.sendDeclareMail(flag.getWarId());
        }
    }

    private void checkReminder() {
        List<AlliBattleFlagAlliance> exts = AlliBattleFlagService.instance.unReminder();
        for (AlliBattleFlagAlliance ext : exts) {
            if (ext.getDeclareTime() - Time.Minute * 3 <= Time.nowLong())
                continue;
            SendReminderMailEvent.submitEvent(ext.getWarId(), ext.getDeclareTime());
        }
        List<AlliBattleFlagAlliance> exts20 = AlliBattleFlagService.instance.unReminder20();
        for (AlliBattleFlagAlliance ext : exts20) {
            if (ext.getDeclareTime() - Time.Minute * 3 <= Time.nowLong())
                continue;
            SendReminder20PushEvent.submitEvent(ext.getWarId(), ext.getDeclareTime());
        }
    }

    private void checkSettle() {
        List<AlliBattleFlagUser> flags = AlliBattleFlagService.instance.unSettle();
        for (AlliBattleFlagUser flag : flags) {
            SettleMailManager.sendSettleMail(flag.getWarId());
        }
    }

    private void checkProtect() {
        List<AlliBattleFlagUser> list = AlliBattleFlagService.instance.unProtect();
        for (AlliBattleFlagUser f : list) {
            long currentWarId = AlliBattleDataManager.instance.getCurrentBattleServerId(f.getUserId());
            if (currentWarId == f.getWarId()) {
                ProtectManager.protect(f.getWarId(), f.getUserId());
            }
        }
    }

}
