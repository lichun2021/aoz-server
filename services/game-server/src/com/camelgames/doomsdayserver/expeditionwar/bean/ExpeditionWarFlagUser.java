package com.camelgames.doomsdayserver.expeditionwar.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Maps;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarStatus;

@CacheAnnotation(prefix = "expedition_war_flag_user_")
public class ExpeditionWarFlagUser extends ExpeditionWarFlag {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "expedition_war_flag_user";

    protected long userId;
    protected boolean fight1;
    protected boolean fight2;
    protected boolean fight3;
    protected boolean join1;
    protected boolean join2;
    protected boolean join3;
    
    private Map<Integer, Integer> itemUse = Maps.newHashMap();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.userId = rs.getLong("user_id");
        this.fight1 = rs.getBoolean("fight1");
        this.fight2 = rs.getBoolean("fight2");
        this.fight3 = rs.getBoolean("fight3");
        this.join1 = rs.getBoolean("join1");
        this.join2 = rs.getBoolean("join2");
        this.join3 = rs.getBoolean("join3");
        this.itemUse = GameUtility.convertListStringToMap(rs.getString("item_use"));
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "server_id", "war_id", "activity_id", "season_idx", "loop_idx", "war_type", "score1", "score2", "score3", "fight1", "fight2", "fight3", "join1", "join2",
                "join3","item_use" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.serverId, this.warId, this.activityId, this.seasonIdx, this.loopIdx, this.warType.id(), this.score1, this.score2, this.score3, this.fight1,
                this.fight2, this.fight3, this.join1, this.join2, this.join3,GameUtility.convertIntMapToStr(itemUse) };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "score1", "score2", "score3" };
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "user_id" };
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public boolean isFight1() {
        return fight1;
    }

    public void setFight1(boolean fight1) {
        this.fight1 = fight1;
    }

    public boolean isFight2() {
        return fight2;
    }

    public void setFight2(boolean fight2) {
        this.fight2 = fight2;
    }

    public boolean isFight3() {
        return fight3;
    }

    public void setFight3(boolean fight3) {
        this.fight3 = fight3;
    }

    public boolean isJoin1() {
        return join1;
    }

    public void setJoin1(boolean join1) {
        this.join1 = join1;
    }

    public boolean isJoin2() {
        return join2;
    }

    public void setJoin2(boolean join2) {
        this.join2 = join2;
    }

    public boolean isJoin3() {
        return join3;
    }

    public void setJoin3(boolean join3) {
        this.join3 = join3;
    }

    public void joinWar(ExpeditionWarStatus status) {
        switch (status) {
        case Fight1:
            this.fight1 = true;
            this.join1 = true;
            break;
        case Fight2:
            this.fight2 = true;
            this.join2 = true;
            break;
        case Fight3:
            this.fight3 = true;
            this.join3 = true;
            break;
        default:
            break;
        }
    }

    public void leaveWar(ExpeditionWarStatus status) {
        switch (status) {
        case Fight1:
            this.fight1 = false;
            break;
        case Fight2:
            this.fight2 = false;
            break;
        case Fight3:
            this.fight3 = false;
            break;
        default:
            break;
        }
    }

    public int getJoinNum() {
        int n = 0;
        if (this.join1) {
            n += 1;
        }
        if (this.join2) {
            n += 1;
        }
        if (this.join3) {
            n += 1;
        }
        return n;
    }
    
    public int getItemCountUsed(int gid) {
        return itemUse.getOrDefault(gid, 0);
    }

    public Map<Integer, Integer> getItemUse() {
        return itemUse;
    }

    // 记录使用数量
    public void recordUse(int gid, int count) {
        itemUse.put(gid, getItemCountUsed(gid) + count);
    }

}
