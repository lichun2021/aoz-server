package com.camelgames.doomsdayserver.bean.minigame;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.minigame.MiniGameConf;
import com.camelgames.doomsdayserver.configs.minigame.MiniGameLevelConf;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "user_mini_game")
public class UserMiniGame extends EntryObject implements SqlObject {

    /**
     * 
     */
    private static final long serialVersionUID = -2934198099836483000L;

    public static final String EntryTableName = "user_mini_game";

    private long userId;
    private Map<Integer, Integer> lvStarMap = Maps.newConcurrentMap();
    private int gameType;
    private List<Integer> rewardTask = Lists.newArrayList();

    private int fightLvId;
    private int fightTime;
    private String gameKey = "";

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.lvStarMap = GameUtility.convertListStringToMap(rs.getString("lv_star"));
        this.gameType = rs.getInt("game_type");
        this.rewardTask = GameUtility.convertStringToList(rs.getString("reward_task"), Integer.class);
        this.fightLvId = rs.getInt("fight_lv_id");
        this.fightTime = rs.getInt("fight_time");
        this.gameKey = rs.getString("game_key");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "lv_star", "game_type", "reward_task", "fight_lv_id", "fight_time", "game_key" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, GameUtility.convertIntMapToStr(this.lvStarMap), this.gameType, GameUtility.convertListToString(this.rewardTask), this.fightLvId, this.fightTime,
                this.gameKey };
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "user_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public Map<Integer, Integer> getLvStarMap() {
        return lvStarMap;
    }

    public void putLvStarMap(int key, int value) {
        this.lvStarMap.put(key, value);
    }

    public int getGameType() {
        return gameType;
    }

    public void setGameType(int gameType) {
        this.gameType = gameType;
    }

    public List<Integer> getRewardTask() {
        return rewardTask;
    }

    public void setRewardTask(List<Integer> rewardTask) {
        this.rewardTask = rewardTask;
    }

    public int getFightLvId() {
        return fightLvId;
    }

    public void setFightLvId(int fightLvId) {
        this.fightLvId = fightLvId;
    }

    public int getFightTime() {
        return fightTime;
    }

    public void setFightTime(int fightTime) {
        this.fightTime = fightTime;
    }

    public String getKey() {
        return gameKey;
    }

    public void setKey(String key) {
        this.gameKey = key;
    }

    public Map<Integer, Integer> getChapterStar() {
        Map<Integer, Integer> chapterStar = Maps.newConcurrentMap();
        for (Entry<Integer, Integer> entry : lvStarMap.entrySet()) {
            MiniGameConf miniGameConf = ConfigManager.getInstance().getMiniGameConf();
            MiniGameLevelConf conf = miniGameConf.getChapterConf(entry.getKey());
            if (chapterStar.containsKey(conf.getChapterId())) {
                chapterStar.put(conf.getChapterId(), chapterStar.get(conf.getChapterId()) + entry.getValue());
            } else {
                chapterStar.put(conf.getChapterId(), entry.getValue());
            }
        }
        return chapterStar;
    }

}
