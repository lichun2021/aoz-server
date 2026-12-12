package com.camelgames.doomsdayserver.bean.alliraid;

import com.camelgames.doomsdayserver.battlefield.bean.BattleFieldBattleReport;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "a_p_br")
public class AlliPveBattleReport extends BattleFieldBattleReport {
    /**
     * 
     */
    private static final long serialVersionUID = -8139412842196858417L;
    public static String EntryTableName = "alli_pve_battle_reprot";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }
}
