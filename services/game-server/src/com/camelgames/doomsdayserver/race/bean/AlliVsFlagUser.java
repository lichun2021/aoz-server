package com.camelgames.doomsdayserver.race.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "alli_vs_f_u")
public class AlliVsFlagUser extends AlliVsFlag {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "allivs_flag_user";

    private long userId;
    private long allianceId;
    private boolean settle32;// 32强晋级成功或失败
    private boolean settle16;// 16强晋级成功或失败
    private boolean settle8;// 8强晋级成功或失败
    private boolean settle4;// 4强晋级成功或失败
    private boolean settle2;// 2强晋级成功或失败
    private boolean settle1;// 1强晋级成功或失败

    @Override
    protected void processExtraColumns(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.allianceId = rs.getLong("alliance_id");
        this.settle32 = rs.getBoolean("settle32");
        this.settle16 = rs.getBoolean("settle16");
        this.settle8 = rs.getBoolean("settle8");
        this.settle4 = rs.getBoolean("settle4");
        this.settle2 = rs.getBoolean("settle2");
        this.settle1 = rs.getBoolean("settle1");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "user_id", "alliance_id", "settle32", "settle16", "settle8", "settle4", "settle2", "settle1" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { userId, allianceId, settle32, settle16, settle8, settle4, settle2, settle1 };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getUserId() {
        return userId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public boolean isSettle32() {
        return settle32;
    }

    public boolean isSettle16() {
        return settle16;
    }

    public boolean isSettle8() {
        return settle8;
    }

    public boolean isSettle4() {
        return settle4;
    }

    public boolean isSettle2() {
        return settle2;
    }

    public boolean isSettle1() {
        return settle1;
    }

    public AlliVsFlagUser setUserId(long userId) {
        this.userId = userId;
        return this;
    }

    public AlliVsFlagUser setAllianceId(long allianceId) {
        this.allianceId = allianceId;
        return this;
    }

    public AlliVsFlagUser setSettle32(boolean settle32) {
        this.settle32 = settle32;
        return this;
    }

    public AlliVsFlagUser setSettle16(boolean settle16) {
        this.settle16 = settle16;
        return this;
    }

    public AlliVsFlagUser setSettle8(boolean settle8) {
        this.settle8 = settle8;
        return this;
    }

    public AlliVsFlagUser setSettle4(boolean settle4) {
        this.settle4 = settle4;
        return this;
    }

    public AlliVsFlagUser setSettle2(boolean settle2) {
        this.settle2 = settle2;
        return this;
    }

    public AlliVsFlagUser setSettle1(boolean settle1) {
        this.settle1 = settle1;
        return this;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
