package com.camelgames.doomsdayserver.bean.oplog;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.OperateBattleType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "OperateBattleExtLog_")
public class OperateBattleExtLog extends OperateLog {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "operate_battle_ext_log";

    protected int attackAllianceDailyBoss;
    protected int killAllianceDailyBoss;
    protected int v1;
    protected int v2;
    protected int v3;
    protected int v4;
    protected int v5;
    protected int v6;
    protected int v7;
    protected int v8;
    protected int v9;
    protected int v10;
    protected boolean survialWar;
    protected boolean v11;
    protected boolean v12;
    protected boolean v13;
    protected boolean v14;
    protected boolean v15;
    protected boolean v16;
    protected boolean v17;
    protected boolean v18;
    protected boolean v19;
    protected boolean v20;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.attackAllianceDailyBoss = rs.getInt("attack_alliance_daily_boss");
        this.killAllianceDailyBoss = rs.getInt("kill_alliance_daily_boss");
        this.v1 = rs.getInt("v1");
        this.v2 = rs.getInt("v2");
        this.v3 = rs.getInt("v3");
        this.v4 = rs.getInt("v4");
        this.v5 = rs.getInt("v5");
        this.v6 = rs.getInt("v6");
        this.v7 = rs.getInt("v7");
        this.v8 = rs.getInt("v8");
        this.v9 = rs.getInt("v9");
        this.v10 = rs.getInt("v10");
        this.survialWar = rs.getBoolean("survial_war");
        this.v11 = rs.getBoolean("v11");
        this.v12 = rs.getBoolean("v12");
        this.v13 = rs.getBoolean("v13");
        this.v14 = rs.getBoolean("v14");
        this.v15 = rs.getBoolean("v15");
        this.v16 = rs.getBoolean("v16");
        this.v17 = rs.getBoolean("v17");
        this.v18 = rs.getBoolean("v18");
        this.v19 = rs.getBoolean("v19");
        this.v20 = rs.getBoolean("v20");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "uid", "date_id", "last_time", "city_level", "attack_alliance_daily_boss", "kill_alliance_daily_boss", "v1", "v2", "v3", "v4", "v5", "v6", "v7", "v8",
                "v9", "v10", "survial_war", "v11", "v12", "v13", "v14", "v15", "v16", "v17", "v18", "v19", "v20" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, uid, dateId, lastTime, this.cityLevel, attackAllianceDailyBoss, this.killAllianceDailyBoss, v1, v2, v3, v4, v5, v6, v7, v8, v9, v10, survialWar, v11, v12,
                v13, v14, v15, v16, v17, v18, v19, v20 };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] {};
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public void change(int gt, int current, int cityLevel) {
        OperateBattleType bt = IdEnum.get(OperateBattleType.class, gt);
        switch (bt) {
        case AttackAllianceDailyBoss:
            this.attackAllianceDailyBoss++;
            break;
        case KillAllianceDailyBoss:
            this.killAllianceDailyBoss++;
            break;
        default:
            break;
        }
        lastTime = Time.nowInt();
        this.cityLevel = cityLevel;
    }

    public int getAttackAllianceDailyBoss() {
        return attackAllianceDailyBoss;
    }

    public void setAttackAllianceDailyBoss(int attackAllianceDailyBoss) {
        this.attackAllianceDailyBoss = attackAllianceDailyBoss;
    }

    public int getKillAllianceDailyBoss() {
        return killAllianceDailyBoss;
    }

    public void setKillAllianceDailyBoss(int killAllianceDailyBoss) {
        this.killAllianceDailyBoss = killAllianceDailyBoss;
    }

    public int getV1() {
        return v1;
    }

    public void setV1(int v1) {
        this.v1 = v1;
    }

    public int getV2() {
        return v2;
    }

    public void setV2(int v2) {
        this.v2 = v2;
    }

    public int getV3() {
        return v3;
    }

    public void setV3(int v3) {
        this.v3 = v3;
    }

    public int getV4() {
        return v4;
    }

    public void setV4(int v4) {
        this.v4 = v4;
    }

    public int getV5() {
        return v5;
    }

    public void setV5(int v5) {
        this.v5 = v5;
    }

    public int getV6() {
        return v6;
    }

    public void setV6(int v6) {
        this.v6 = v6;
    }

    public int getV7() {
        return v7;
    }

    public void setV7(int v7) {
        this.v7 = v7;
    }

    public int getV8() {
        return v8;
    }

    public void setV8(int v8) {
        this.v8 = v8;
    }

    public int getV9() {
        return v9;
    }

    public void setV9(int v9) {
        this.v9 = v9;
    }

    public int getV10() {
        return v10;
    }

    public void setV10(int v10) {
        this.v10 = v10;
    }

    public boolean isSurvialWar() {
        return survialWar;
    }

    public void setSurvialWar(boolean survialWar) {
        this.survialWar = survialWar;
    }

    public boolean isV11() {
        return v11;
    }

    public void setV11(boolean v11) {
        this.v11 = v11;
    }

    public boolean isV12() {
        return v12;
    }

    public void setV12(boolean v12) {
        this.v12 = v12;
    }

    public boolean isV13() {
        return v13;
    }

    public void setV13(boolean v13) {
        this.v13 = v13;
    }

    public boolean isV14() {
        return v14;
    }

    public void setV14(boolean v14) {
        this.v14 = v14;
    }

    public boolean isV15() {
        return v15;
    }

    public void setV15(boolean v15) {
        this.v15 = v15;
    }

    public boolean isV16() {
        return v16;
    }

    public void setV16(boolean v16) {
        this.v16 = v16;
    }

    public boolean isV17() {
        return v17;
    }

    public void setV17(boolean v17) {
        this.v17 = v17;
    }

    public boolean isV18() {
        return v18;
    }

    public void setV18(boolean v18) {
        this.v18 = v18;
    }

    public boolean isV19() {
        return v19;
    }

    public void setV19(boolean v19) {
        this.v19 = v19;
    }

    public boolean isV20() {
        return v20;
    }

    public void setV20(boolean v20) {
        this.v20 = v20;
    }

}