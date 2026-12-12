package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "u_loop_mojo_act")
public class UserLoopMojoActivity extends UserActivityBasic {
    private static final long serialVersionUID = -7850917960550868347L;

    public static final String EntryTableName = "user_loop_mojo_activity";

    private int level;
    private int current;
    private int total;
    private int times;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.level = rs.getInt("level");
        this.current = rs.getInt("current");
        this.total = rs.getInt("total");
        this.times = rs.getInt("times");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "level", "current", "total", "times" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.level, this.current, this.total, this.times };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "current", "total", "times" };
    }

    public int getLevel() {
        return level;
    }

    public int getCurrent() {
        return current;
    }

    public int getTotal() {
        return total;
    }

    public int getTimes() {
        return times;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public void setCurrent(int current) {
        this.current = current;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public void setTimes(int times) {
        this.times = times;
    }

}
