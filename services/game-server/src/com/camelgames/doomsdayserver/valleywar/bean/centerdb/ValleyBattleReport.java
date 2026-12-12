package com.camelgames.doomsdayserver.valleywar.bean.centerdb;

import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "valley_battle_report_")
public class ValleyBattleReport extends BattleReport {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "valley_battle_report";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public long getId() {
        return this.id;
    }

}
