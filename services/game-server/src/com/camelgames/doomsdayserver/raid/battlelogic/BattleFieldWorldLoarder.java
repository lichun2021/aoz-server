package com.camelgames.doomsdayserver.raid.battlelogic;

import java.util.List;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaid;
import com.camelgames.doomsdayserver.raid.AlliancePveWarService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.Time;

public class BattleFieldWorldLoarder {
    public static BattleFieldWorldLoarder instance;

    public BattleFieldWorldLoarder() {
        instance = this;
    }

    public void load() {

        long startTime = Time.nowLong();
        loadWars();
        LoggerService.debug("load battle useTime:{}", (Time.nowLong() - startTime));

    }

    private void loadWars() {
        String sql = "select * from " + AllianceRaid.EntryTableName + " where status = ? or status = ? ";
        List<AllianceRaid> warList = GameStorageManager.getInstance().getDbTool().queryList(sql, AllianceRaid.class, new Object[] { GameEnums.AllianceRaidStatus.fight.id(), GameEnums.AllianceRaidStatus.waiting.id() });
        for (AllianceRaid warItem : warList) {
            long warId = warItem.getId();
            AlliancePveWarService.instance.startWar(warId);
        }
    }

}
