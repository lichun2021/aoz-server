package com.camelgames.doomsdayserver.bean.alliraid;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.battlefield.bean.BattleFieldBattleReportResult;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "a_p_brr")
public class AlliPveBattleReportResult extends BattleFieldBattleReportResult {

    /**
     * 
     */
    private static final long serialVersionUID = 2526092984805464104L;

    public static String EntryTableName = "alli_pve_battle_report_result";

    @Override
    protected void processPvpUser(ResultSet rs) throws SQLException {

    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
