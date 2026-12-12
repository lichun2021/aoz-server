package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

/**
 * 
 * @author ocean 这个类用来做玩家塔防的日志记录，没有业务需求，也不需要在跳服的时候带走
 */
@CacheAnnotation(prefix = "u_td_log")
public class UserTowerDefenceLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 5936871341956364828L;

    private final transient String EntryTableName = "user_tower_defence_log";

    protected transient Object[] oldColumnValue;

    protected long id;
    protected long userId;
    protected int level;
    protected int star;
    protected boolean win;
    protected float fightTime;
    protected int createTime;
    protected int wave;
    protected int clientAddTech;
    protected int serverAddTech;

    protected int maxNormalLevel;
    protected int normalLevelStar;
    protected int maxDiffLevel;
    protected int diffLevelStar;

    protected String summary;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.level = rs.getInt("level");
        this.star = rs.getInt("star");
        this.win = rs.getBoolean("win");
        this.fightTime = rs.getFloat("fight_time");
        this.createTime = rs.getInt("create_time");
        this.wave = rs.getInt("wave");
        this.clientAddTech = rs.getInt("client_add_tech");
        this.serverAddTech = rs.getInt("server_add_tech");
        this.maxNormalLevel = rs.getInt("max_normal_level");
        this.normalLevelStar = rs.getInt("normal_level_star");
        this.maxDiffLevel = rs.getInt("max_diff_level");
        this.diffLevelStar = rs.getInt("diff_level_star");
        this.summary = rs.getString("summary");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "level", "star", "win", "fight_time", "create_time", "wave", "client_add_tech", "server_add_tech", "summary",
                "max_normal_level", "normal_level_star", "max_diff_level", "diff_level_star" };

    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, level, star, win, fightTime, createTime, wave, clientAddTech, serverAddTech, summary, maxNormalLevel, normalLevelStar,
                maxDiffLevel, diffLevelStar };
    }

    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.id };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public int getLevel() {
        return level;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getStar() {
        return star;
    }

    public void setStar(int star) {
        this.star = star;
    }

    public boolean isWin() {
        return win;
    }

    public void setWin(boolean win) {
        this.win = win;
    }

    public float getFightTime() {
        return fightTime;
    }

    public void setFightTime(float fightTime) {
        this.fightTime = fightTime;
    }

    public int getCreateTime() {
        return createTime;
    }

    public void setCreateTime(int createTime) {
        this.createTime = createTime;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public int getWave() {
        return wave;
    }

    public void setWave(int wave) {
        this.wave = wave;
    }

    public int getMaxNormalLevel() {
        return maxNormalLevel;
    }

    public void setMaxNormalLevel(int maxNormalLevel) {
        this.maxNormalLevel = maxNormalLevel;
    }

    public int getNormalLevelStar() {
        return normalLevelStar;
    }

    public void setNormalLevelStar(int normalLevelStar) {
        this.normalLevelStar = normalLevelStar;
    }

    public int getMaxDiffLevel() {
        return maxDiffLevel;
    }

    public void setMaxDiffLevel(int maxDiffLevel) {
        this.maxDiffLevel = maxDiffLevel;
    }

    public int getDiffLevelStar() {
        return diffLevelStar;
    }

    public void setDiffLevelStar(int diffLevelStar) {
        this.diffLevelStar = diffLevelStar;
    }

    public int getClientAddTech() {
        return clientAddTech;
    }

    public void setClientAddTech(int clientAddTech) {
        this.clientAddTech = clientAddTech;
    }

    public int getServerAddTech() {
        return serverAddTech;
    }

    public void setServerAddTech(int serverAddTech) {
        this.serverAddTech = serverAddTech;
    }

}
