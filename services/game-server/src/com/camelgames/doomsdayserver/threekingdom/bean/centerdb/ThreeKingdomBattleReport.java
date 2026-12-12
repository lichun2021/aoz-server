package com.camelgames.doomsdayserver.threekingdom.bean.centerdb;

import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "three_kingdom_battle_report_")
public class ThreeKingdomBattleReport extends BattleReport {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "three_kingdom_battle_report";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public long getId() {
        return this.id;
    }

}
