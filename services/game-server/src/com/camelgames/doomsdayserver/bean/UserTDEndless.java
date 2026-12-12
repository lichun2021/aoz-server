package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.JsonUtils;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "u_td_endless")
public class UserTDEndless extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -8257635859608975452L;

    public static final String EntryTableName = "user_td_endless";

    private long userId;
    private int fightCount;
    private int refreshTime;
    private int maxScore;
    private int lastWave;
    private String key;
    private int hp;
    private int money;
    private int currentScore;
    private List<Integer> towerData = Lists.newArrayList();
    private List<Integer> itemData = Lists.newArrayList(); //当前玩家生效或者可以使用的道具列表
    private List<Integer> selectedItemData = Lists.newArrayList(); //玩家曾经选择过的道具列表
    private List<Integer> rewards = Lists.newArrayList();
    private List<Integer> refreshRewards = Lists.newArrayList();
    private int refreshCount;
    private List<Integer> waveMonsters = Lists.newArrayList();
    private List<Integer> waveEntrance = Lists.newArrayList();
    private int maxWave;
    private int totalRefreshCost;
    private int totalFightCount;
    private int startFightTime;
    private int lastFightTime;
    private float battleTime;
    private float totalBattleTime;
    private boolean weekRankReward;
    
    private List<Integer> bornItemData = Lists.newArrayList(); //当前玩家开战前从军械背包带入的道具列表
    private List<Integer> selectedBornItemData = Lists.newArrayList(); //玩家使用过的带入的道具列表
    private List<Integer> powers = Lists.newArrayList();//玩家进入无尽塔防的4种战力值

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        key = rs.getString("secret_key");
        fightCount = rs.getInt("fight_count");
        refreshTime = rs.getInt("refresh_time");
        maxScore = rs.getInt("max_score");
        lastWave = rs.getInt("last_wave");
        hp = rs.getInt("hp");
        money = rs.getInt("money");
        currentScore = rs.getInt("current_score");
        towerData = GameUtility.splitAsIntegerList(rs.getString("tower_data"), ",");
        itemData = GameUtility.splitAsIntegerList(rs.getString("item_data"), ",");
        selectedItemData = GameUtility.splitAsIntegerList(rs.getString("selected_item_data"), ",");
        rewards = GameUtility.splitAsIntegerList(rs.getString("rewards"), ",");
        refreshRewards = GameUtility.splitAsIntegerList(rs.getString("refresh_rewards"), ",");
        refreshCount = rs.getInt("refresh_count");
        waveMonsters = GameUtility.splitAsIntegerList(rs.getString("wave_monsters"), ",");
        waveEntrance = GameUtility.splitAsIntegerList(rs.getString("wave_entrance"), ",");
        maxWave = rs.getInt("max_wave");
        totalRefreshCost = rs.getInt("total_refresh_cost");
        totalFightCount = rs.getInt("total_fight_count");
        startFightTime = rs.getInt("start_fight_time");
        lastFightTime = rs.getInt("last_fight_time");
        battleTime = rs.getFloat("battle_time");
        totalBattleTime = rs.getFloat("total_battle_time");
        weekRankReward = rs.getBoolean("weekrank_reward");
        bornItemData = GameUtility.splitAsIntegerList(rs.getString("born_item_data"), ",");
        selectedBornItemData = GameUtility.splitAsIntegerList(rs.getString("selected_born_item_data"), ",");
        powers = GameUtility.splitAsIntegerList(rs.getString("powers"), ",");
    }

    public String toDebugData() {
        Map m = new TreeMap();
        m.put("hp", hp);
        m.put("money", money);
        m.put("currentScore", currentScore);
        m.put("lastWave", lastWave);
        m.put("towerData", towerData);
        m.put("itemData", itemData);
        m.put("selectedItemData", selectedItemData);
        m.put("rewards", rewards);
        m.put("refreshRewards", refreshRewards);
        m.put("waveMonsters", waveMonsters);
        m.put("waveEntrance", waveEntrance);
        m.put("bornItemData", bornItemData);
        m.put("selectedBornItemData", selectedBornItemData);
        return JsonUtils.toString(m);
    }

    public void testInitByDebugData(Map m) {
        this.hp = (Integer) m.get("hp");
        this.money = (Integer) m.get("money");
        this.currentScore = (Integer) m.get("currentScore");
        this.lastWave = (Integer) m.get("lastWave");
        this.towerData = m.containsKey("towerData") ? (List)m.get("towerData") : Lists.newArrayList();
        this.itemData = m.containsKey("itemData") ? (List) m.get("itemData") : Lists.newArrayList();
        this.selectedItemData = m.containsKey("selectedItemData") ? (List) m.get("selectedItemData") : Lists.newArrayList();
        this.rewards = m.containsKey("rewards") ? (List) m.get("rewards") : Lists.newArrayList();
        this.refreshRewards = m.containsKey("refreshRewards") ? (List) m.get("refreshRewards") : Lists.newArrayList();
        this.waveMonsters = m.containsKey("waveMonsters") ? (List) m.get("waveMonsters") : Lists.newArrayList();
        this.waveEntrance = m.containsKey("waveEntrance") ? (List) m.get("waveEntrance") : Lists.newArrayList();
        this.bornItemData = m.containsKey("bornItemData") ? (List) m.get("bornItemData") : Lists.newArrayList();
        this.selectedBornItemData = m.containsKey("selectedBornItemData") ? (List) m.get("selectedBornItemData") : Lists.newArrayList();
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "secret_key", "fight_count", "refresh_time", "max_score", "last_wave", "hp", "money", "current_score", "tower_data",
                "item_data", "selected_item_data", "rewards", "refresh_rewards", "refresh_count", "wave_monsters", "wave_entrance", "max_wave",
                "total_refresh_cost", "total_fight_count", "start_fight_time", "last_fight_time", "battle_time", "total_battle_time", "weekrank_reward",
                "born_item_data", "selected_born_item_data", "powers"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, key, fightCount, refreshTime, maxScore, lastWave, hp, money, currentScore,
                GameUtility.convertListToString(towerData), GameUtility.convertListToString(itemData), GameUtility.convertListToString(selectedItemData),
                GameUtility.convertListToString(rewards), GameUtility.convertListToString(refreshRewards), this.refreshCount,
                GameUtility.convertListToString(waveMonsters), GameUtility.convertListToString(waveEntrance), maxWave, totalRefreshCost, totalFightCount,
                startFightTime, lastFightTime, battleTime, totalBattleTime, weekRankReward, 
                GameUtility.convertListToString(bornItemData), GameUtility.convertListToString(selectedBornItemData), GameUtility.convertListToString(powers)};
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

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public int getFightCount() {
        return fightCount;
    }

    public void setFightCount(int fightCount) {
        this.fightCount = fightCount;
    }

    public int getRemainCount() {
        return Math.max(0, GlobalConf.instance.getEndlessBattleTime() - this.fightCount);
    }

    public int getRefreshTime() {
        return refreshTime;
    }

    public void setRefreshTime(int refreshTime) {
        this.refreshTime = refreshTime;
    }

    public int getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(int maxScore) {
        this.maxScore = maxScore;
    }

    public int getLastWave() {
        return lastWave;
    }

    public void setLastWave(int lastWave) {
        this.lastWave = lastWave;
    }

    public int getHp() {
        return hp;
    }

    public void setHp(int hp) {
        this.hp = hp;
    }

    public int getMoney() {
        return money;
    }

    public void setMoney(int money) {
        this.money = money;
    }

    public List<Integer> getTowerData() {
        return towerData;
    }

    public void setTowerData(List<Integer> towerData) {
        this.towerData = towerData;
    }

    public List<Integer> getItemData() {
        return itemData;
    }

    public void setItemData(List<Integer> itemData) {
        this.itemData = itemData;
    }

    public List<Integer> getSelectedItemData() {
        return selectedItemData;
    }

    public void setSelectedItemData(List<Integer> selectedItemData) {
        this.selectedItemData = selectedItemData;
    }

    public List<Integer> getRewards() {
        return rewards;
    }

    public void setRewards(List<Integer> rewards) {
        this.rewards = rewards;
    }

    public List<Integer> getRefreshRewards() {
        return refreshRewards;
    }

    public void setRefreshRewards(List<Integer> refreshRewards) {
        this.refreshRewards = refreshRewards;
    }

    public boolean hasRefreshReward() {
        return refreshRewards != null && refreshRewards.size() > 0;
    }

    public int getRefreshCount() {
        return refreshCount;
    }

    public void setRefreshCount(int refreshCount) {
        this.refreshCount = refreshCount;
    }

    public List<Integer> getWaveMonsters() {
        return waveMonsters;
    }

    public void setWaveMonsters(List<Integer> waveMonsters) {
        this.waveMonsters = waveMonsters;
    }

    public List<Integer> getWaveEntrance() {
        return waveEntrance;
    }

    public void setWaveEntrance(List<Integer> waveEntrance) {
        this.waveEntrance = waveEntrance;
    }

    public int getCurrentScore() {
        return currentScore;
    }

    public void setCurrentScore(int currentScore) {
        this.currentScore = currentScore;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public int getMaxWave() {
        return maxWave;
    }

    public void setMaxWave(int maxWave) {
        this.maxWave = maxWave;
    }

    public int getTotalRefreshCost() {
        return totalRefreshCost;
    }

    public void setTotalRefreshCost(int totalRefreshCost) {
        this.totalRefreshCost = totalRefreshCost;
    }

    public int getTotalFightCount() {
        return totalFightCount;
    }

    public void setTotalFightCount(int totalFightCount) {
        this.totalFightCount = totalFightCount;
    }

    public int getStartFightTime() {
        return startFightTime;
    }

    public void setStartFightTime(int startFightTime) {
        this.startFightTime = startFightTime;
    }

    public int getLastFightTime() {
        return lastFightTime;
    }

    public void setLastFightTime(int lastFightTime) {
        this.lastFightTime = lastFightTime;
    }

    public float getBattleTime() {
        return battleTime;
    }

    public void setBattleTime(float battleTime) {
        this.battleTime = battleTime;
    }

    public float getTotalBattleTime() {
        return totalBattleTime;
    }

    public void setTotalBattleTime(float totalBattleTime) {
        this.totalBattleTime = totalBattleTime;
    }

    public boolean isWeekRankReward() {
        return weekRankReward;
    }

    public void setWeekRankReward(boolean weekRankReward) {
        this.weekRankReward = weekRankReward;
    }

    public List<Integer> getBornItemData() {
        return bornItemData;
    }

    public void setBornItemData(List<Integer> bornItemData) {
        this.bornItemData = bornItemData;
    }

    public List<Integer> getSelectedBornItemData() {
        return selectedBornItemData;
    }

    public void setSelectedBornItemData(List<Integer> selectedBornItemData) {
        this.selectedBornItemData = selectedBornItemData;
    }

    public List<Integer> getPowers() {
        return powers;
    }

    public void setPowers(List<Integer> powers) {
        this.powers = powers;
    }
}
