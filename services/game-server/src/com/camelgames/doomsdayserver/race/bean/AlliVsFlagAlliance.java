package com.camelgames.doomsdayserver.race.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "alli_vs_f_a")
public class AlliVsFlagAlliance extends AlliVsFlag {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "allivs_flag_alliance";

    private long allianceId;
    private boolean joined;
    private boolean stage32;
    private boolean stage16;
    private boolean stage8;
    private boolean stage4;
    private boolean stage2;
    private boolean stage1;

    @Override
    public void processExtraColumns(ResultSet rs) throws SQLException {
        this.allianceId = rs.getLong("alliance_id");
        this.joined = rs.getBoolean("joined");
        this.stage32 = rs.getBoolean("stage32");
        this.stage16 = rs.getBoolean("stage16");
        this.stage8 = rs.getBoolean("stage8");
        this.stage4 = rs.getBoolean("stage4");
        this.stage2 = rs.getBoolean("stage2");
        this.stage1 = rs.getBoolean("stage1");
    }

    @Override
    public String[] getExtraColumns() {
        return new String[] { "alliance_id", "joined", "stage32", "stage16", "stage8", "stage4", "stage2", "stage1" };
    }

    @Override
    public Object[] getExtraValues() {
        return new Object[] { allianceId, joined, stage32, stage16, stage8, stage4, stage2, stage1 };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public boolean isJoined() {
        return joined;
    }

    public boolean isStage32() {
        return stage32;
    }

    public boolean isStage16() {
        return stage16;
    }

    public boolean isStage8() {
        return stage8;
    }

    public boolean isStage4() {
        return stage4;
    }

    public boolean isStage2() {
        return stage2;
    }

    public boolean isStage1() {
        return stage1;
    }

    public AlliVsFlagAlliance setAllianceId(long allianceId) {
        this.allianceId = allianceId;
        return this;
    }

    public AlliVsFlagAlliance setJoined(boolean joined) {
        this.joined = joined;
        return this;
    }

    public AlliVsFlagAlliance setStage32(boolean stage32) {
        this.stage32 = stage32;
        return this;
    }

    public AlliVsFlagAlliance setStage16(boolean stage16) {
        this.stage16 = stage16;
        return this;
    }

    public AlliVsFlagAlliance setStage8(boolean stage8) {
        this.stage8 = stage8;
        return this;
    }

    public AlliVsFlagAlliance setStage4(boolean stage4) {
        this.stage4 = stage4;
        return this;
    }

    public AlliVsFlagAlliance setStage2(boolean stage2) {
        this.stage2 = stage2;
        return this;
    }

    public AlliVsFlagAlliance setStage1(boolean stage1) {
        this.stage1 = stage1;
        return this;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
