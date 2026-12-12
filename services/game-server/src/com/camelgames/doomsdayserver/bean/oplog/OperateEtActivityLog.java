package com.camelgames.doomsdayserver.bean.oplog;

import com.camelgames.storage.CacheAnnotation;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "op_et_act_log")
public class OperateEtActivityLog extends OperateLog {
    private static final long serialVersionUID = 1L;
    public static final String EntryTableName = "operate_et_activity_log";
    
    private long activityId;
    private int refreshTaskCount;
    private int upgradeWarplane;
    private int upgradeTitan;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.activityId = rs.getLong("activity_id");
        this.refreshTaskCount = rs.getInt("refresh_task_count");
        this.upgradeWarplane = rs.getInt("upgrade_warplane");
        this.upgradeTitan = rs.getInt("upgrade_titan");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {
                "id", "user_id", "uid", "date_id", "last_time", "city_level",
                "activity_id", "refresh_task_count", "upgrade_warplane", "upgrade_titan"
        };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {
                id, userId, uid, dateId, lastTime, cityLevel,
                activityId, refreshTaskCount, upgradeWarplane, upgradeTitan
        };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] {};
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getRefreshTaskCount() {
        return refreshTaskCount;
    }

    public void setRefreshTaskCount(int refreshTaskCount) {
        this.refreshTaskCount = refreshTaskCount;
    }
    
    public int getUpgradeWarplane() {
        return upgradeWarplane;
    }

    public void setUpgradeWarplane(int upgradeWarplane) {
        this.upgradeWarplane = upgradeWarplane;
    }

    public int getUpgradeTitan() {
        return upgradeTitan;
    }

    public void setUpgradeTitan(int upgradeTitan) {
        this.upgradeTitan = upgradeTitan;
    }
}
