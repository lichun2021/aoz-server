package com.camelgames.doomsdayserver.bean.oplog.minigame;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.bean.oplog.OperateLog;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "operate_mine_game_log_")
public class OperateMiniGameLog extends OperateLog {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "operate_mine_game_log";

    private int lvId;
    private boolean victory;
    private int star;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        lvId = rs.getInt("lv_id");
        victory = rs.getBoolean("victory");
        star = rs.getInt("star");

    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "uid", "date_id", "last_time", "city_level", "lv_id", "victory", "star" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, uid, dateId, lastTime, this.cityLevel, lvId, victory, star };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] {};
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public void setLvId(int lvId) {
        this.lvId = lvId;
    }

    public void setVictory(boolean victory) {
        this.victory = victory;
    }

    public void setStar(int star) {
        this.star = star;
    }

    public OperateMiniGameLog() {

    }

    public OperateMiniGameLog(long userId, int cityLv, int lvId, boolean victory, int star) {
        this.uid = userId;
        this.userId = userId;
        this.dateId = OperateLogService.instance.getDateId(Time.nowLong());
        this.lastTime = Time.nowInt();
        this.cityLevel = cityLv;
        this.lvId = lvId;
        this.victory = victory;
        this.star = star;
    }
}