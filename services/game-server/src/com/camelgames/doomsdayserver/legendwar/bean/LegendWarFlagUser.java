package com.camelgames.doomsdayserver.legendwar.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.doomsdayserver.GameEnums.LegendWarStatus;

@CacheAnnotation(prefix = "legend_war_flag_user")
public class LegendWarFlagUser extends LegendWarFlag {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "legend_war_flag_user";

    protected long userId;
    protected long coupons1;
    protected long coupons2;
    protected long coupons3;
    protected long coupons4;

    protected int win1;
    protected int loop1;
    protected int win2;
    protected int loop2;
    protected int win3;
    protected int loop3;
    protected int win4;
    protected int loop4;
    protected boolean join1;
    protected boolean join2;
    protected boolean join3;
    protected boolean join4;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.userId = rs.getLong("user_id");
        this.coupons1 = rs.getLong("coupons1");
        this.coupons2 = rs.getLong("coupons2");
        this.coupons3 = rs.getLong("coupons3");
        this.coupons4 = rs.getLong("coupons4");
        this.win1 = rs.getInt("win1");
        this.loop1 = rs.getInt("loop1");
        this.win2 = rs.getInt("win2");
        this.loop2 = rs.getInt("loop2");
        this.win3 = rs.getInt("win3");
        this.loop3 = rs.getInt("loop3");
        this.win4 = rs.getInt("win4");
        this.loop4 = rs.getInt("loop4");
        this.join1 = rs.getBoolean("join1");
        this.join2 = rs.getBoolean("join2");
        this.join3 = rs.getBoolean("join3");
        this.join4 = rs.getBoolean("join4");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "server_id", "war_id", "score1", "score2", "score3", "score4", "coupons1", "coupons2", "coupons3", "coupons4", "win1", "loop1", "win2", "loop2", "win3",
                "loop3", "win4", "loop4", "join1", "join2", "join3", "join4" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.serverId, this.warId, this.score1, this.score2, this.score3, this.score4, this.coupons1, this.coupons2, this.coupons3, this.coupons4,
                this.win1, this.loop1, this.win2, this.loop2, this.win3, this.loop3, this.win4, this.loop4, this.join1, this.join2, this.join3, this.join4 };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "score1", "score2", "score3", "score4", "coupons1", "coupons2", "coupons3", "coupons4", "win1", "loop1", "win2", "loop2", "win3", "loop3", "win4", "loop4" };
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

    public long getCoupons1() {
        return coupons1;
    }

    public long getCoupons2() {
        return coupons2;
    }

    public long getCoupons3() {
        return coupons3;
    }

    public long getCoupons4() {
        return coupons4;
    }

    public void setCoupons1(long coupons1) {
        this.coupons1 = coupons1;
    }

    public void setCoupons2(long coupons2) {
        this.coupons2 = coupons2;
    }

    public void setCoupons3(long coupons3) {
        this.coupons3 = coupons3;
    }

    public void setCoupons4(long coupons4) {
        this.coupons4 = coupons4;
    }

    public void addCoupons(LegendWarStatus status, long add) {
        switch (status) {
        case Fight1:
            this.coupons1 = Math.max(0, this.coupons1 + add);
            break;
        case Fight2:
            this.coupons2 = Math.max(0, this.coupons2 + add);
            break;
        case Fight3:
            this.coupons3 = Math.max(0, this.coupons3 + add);
            break;
        case Fight4:
            this.coupons4 = Math.max(0, this.coupons4 + add);
            break;
        default:
            break;
        }
    }

    public long getCoupons(LegendWarStatus status) {
        switch (status) {
        case Fight1:
            return this.coupons1;
        case Fight2:
            return this.coupons2;
        case Fight3:
            return this.coupons3;
        case Fight4:
            return this.coupons4;
        default:
            break;
        }
        return 0;
    }

    public void addWinFight(LegendWarStatus status) {
        switch (status) {
        case Fight1:
            this.win1++;
            break;
        case Fight2:
            this.win2++;
            break;
        case Fight3:
            this.win3++;
            break;
        case Fight4:
            this.win4++;
            break;
        default:
            break;
        }
    }

    public void addLoseFight(LegendWarStatus status) {
        switch (status) {
        case Fight1:
            this.win1 = 0;
            this.loop1++;
            break;
        case Fight2:
            this.win2 = 0;
            this.loop2++;
            break;
        case Fight3:
            this.win3 = 0;
            this.loop3++;
            break;
        case Fight4:
            this.win4 = 0;
            this.loop4++;
            break;
        default:
            break;
        }
    }

    public int getWinNumByStatus(LegendWarStatus status) {
        switch (status) {
        case Fight1:
            return this.win1;
        case Fight2:
            return this.win2;
        case Fight3:
            return this.win3;
        case Fight4:
            return this.win4;
        default:
            break;
        }
        return 0;
    }

    public int getLoopNumByStatus(LegendWarStatus status) {
        switch (status) {
        case Fight1:
            return this.loop1;
        case Fight2:
            return this.loop2;
        case Fight3:
            return this.loop3;
        case Fight4:
            return this.loop4;
        default:
            break;
        }
        return 0;
    }

    public int getWin1() {
        return win1;
    }

    public int getLoop1() {
        return loop1;
    }

    public int getWin2() {
        return win2;
    }

    public int getLoop2() {
        return loop2;
    }

    public int getWin3() {
        return win3;
    }

    public int getLoop3() {
        return loop3;
    }

    public int getWin4() {
        return win4;
    }

    public int getLoop4() {
        return loop4;
    }

    public void setWin1(int win1) {
        this.win1 = win1;
    }

    public void setLoop1(int loop1) {
        this.loop1 = loop1;
    }

    public void setWin2(int win2) {
        this.win2 = win2;
    }

    public void setLoop2(int loop2) {
        this.loop2 = loop2;
    }

    public void setWin3(int win3) {
        this.win3 = win3;
    }

    public void setLoop3(int loop3) {
        this.loop3 = loop3;
    }

    public void setWin4(int win4) {
        this.win4 = win4;
    }

    public void setLoop4(int loop4) {
        this.loop4 = loop4;
    }

    public boolean isJoin1() {
        return join1;
    }

    public boolean isJoin2() {
        return join2;
    }

    public boolean isJoin3() {
        return join3;
    }

    public boolean isJoin4() {
        return join4;
    }

    public void setJoin1(boolean join1) {
        this.join1 = join1;
    }

    public void setJoin2(boolean join2) {
        this.join2 = join2;
    }

    public void setJoin3(boolean join3) {
        this.join3 = join3;
    }

    public void setJoin4(boolean join4) {
        this.join4 = join4;
    }

    public void setJoinFlag(LegendWarStatus status) {
        switch (status) {
        case Fight1:
            this.join1 = true;
            break;
        case Fight2:
            this.join2 = true;
            break;
        case Fight3:
            this.join3 = true;
            break;
        case Fight4:
            this.join4 = true;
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
        if (this.join4) {
            n += 1;
        }
        return n;
    }

}
