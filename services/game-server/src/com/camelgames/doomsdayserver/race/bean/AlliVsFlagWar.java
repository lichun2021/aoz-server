package com.camelgames.doomsdayserver.race.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "alli_vs_f_w")
public class AlliVsFlagWar extends AlliVsFlag {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "allivs_flag_war";

    private boolean start;
    private boolean cancel;
    private boolean stage32;
    private boolean stage1;

    @Override
    public void processExtraColumns(ResultSet rs) throws SQLException {
        this.start = rs.getBoolean("start");
        this.cancel = rs.getBoolean("cancel");
        this.stage32 = rs.getBoolean("stage32");
        this.stage1 = rs.getBoolean("stage1");
    }

    @Override
    public String[] getExtraColumns() {
        return new String[] { "start", "cancel", "stage32", "stage1" };
    }

    @Override
    public Object[] getExtraValues() {
        return new Object[] { start, cancel, stage32, stage1 };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public boolean isStart() {
        return start;
    }

    public boolean isCancel() {
        return cancel;
    }

    public boolean isStage32() {
        return stage32;
    }

    public boolean isStage1() {
        return stage1;
    }

    public AlliVsFlagWar setStart(boolean start) {
        this.start = start;
        return this;
    }

    public AlliVsFlagWar setCancel(boolean cancel) {
        this.cancel = cancel;
        return this;
    }

    public AlliVsFlagWar setStage32(boolean stage32) {
        this.stage32 = stage32;
        return this;
    }

    public AlliVsFlagWar setStage1(boolean stage1) {
        this.stage1 = stage1;
        return this;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
