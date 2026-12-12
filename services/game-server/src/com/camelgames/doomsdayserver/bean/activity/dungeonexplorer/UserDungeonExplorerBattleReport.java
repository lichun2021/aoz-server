package com.camelgames.doomsdayserver.bean.activity.dungeonexplorer;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

/**
 * @Title: UserDungeonExplorerBattleReport
 * @ClassName: com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.UserDungeonExplorerBattleReport.java
 * @Description: 地牢战斗报告数据
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 20-11-10
 */
@CacheAnnotation(prefix = "user_dungeon_explorer_battle_report_")
public class UserDungeonExplorerBattleReport extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -5823864786514523347L;
    public static final String EntryTableName = "user_dungeon_explorer_battle_report";

    private long id;

    private long userId;

    private boolean isWin;

    private int happenTime;

    private int layer;
    /**
     * 玩家获得的奖励碎片/随机buff
     */
    private List<Reward> rewards;

    private long soldierPower;

    private long soldierPop;

    private long loseSoldierPop;

    private long losePower;

    private long killEnemyPop;

    private long woundedPop;

    private long playBackId;

    private long actId;

    private int period;

    private int monsterId;

    private int monsterLevel;

    private long finalBossDamage;

    private int type;

    private int attackCellType;

    transient Object[] oldColumnValue;


    public UserDungeonExplorerBattleReport() {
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
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.isWin = rs.getInt("win") == 1 ? true : false;
        this.happenTime = rs.getInt("happen_time");
        this.rewards = RewardUtil.from(rs.getString("rewards"));
        this.layer = rs.getInt("layer");
        this.soldierPower = rs.getLong("soldier_power");
        this.soldierPop = rs.getLong("soldier_pop");
        this.loseSoldierPop = rs.getLong("lose_soldier_pop");
        this.losePower = rs.getLong("lose_power");
        this.killEnemyPop = rs.getLong("kill_enemy_pop");
        this.woundedPop = rs.getLong("wounded_pop");
        this.playBackId = rs.getLong("play_back_id");
        this.actId = rs.getLong("act_id");
        this.period = rs.getInt("period");
        this.monsterId = rs.getInt("monster_id");
        this.monsterLevel = rs.getInt("monster_level");
        this.type = rs.getInt("type");
        this.finalBossDamage = rs.getLong("final_boss_damage");
        this.attackCellType = rs.getInt("attack_cell_type");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "user_id", "win", "layer", "rewards", "happen_time", "soldier_power", "soldier_pop", "lose_soldier_pop", "lose_power",
                "kill_enemy_pop", "wounded_pop", "play_back_id", "act_id", "period", "monster_id", "monster_level", "type", "final_boss_damage", "attack_cell_type"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{id, userId, isWin, layer, RewardUtil.convertListToStr(rewards), happenTime, soldierPower, soldierPop, loseSoldierPop,
                losePower, killEnemyPop, woundedPop, playBackId, actId, period, monsterId, monsterLevel, type, finalBossDamage, attackCellType};
    }


    @Override
    public String[] getSqlOwnerFields() {
        return new String[]{"user_id"};
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[]{"id"};
    }


    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[]{userId};
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public boolean isWin() {
        return isWin;
    }

    public void setWin(boolean win) {
        isWin = win;
    }

    public int getHappenTime() {
        return happenTime;
    }

    public void setHappenTime(int happenTime) {
        this.happenTime = happenTime;
    }

    public int getLayer() {
        return layer;
    }

    public void setLayer(int layer) {
        this.layer = layer;
    }

    public List<Reward> getRewards() {
        return rewards;
    }

    public void setRewards(List<Reward> rewards) {
        this.rewards = rewards;
    }

    public long getSoldierPower() {
        return soldierPower;
    }

    public void setSoldierPower(long soldierPower) {
        this.soldierPower = soldierPower;
    }

    public long getSoldierPop() {
        return soldierPop;
    }

    public void setSoldierPop(long soldierPop) {
        this.soldierPop = soldierPop;
    }

    public long getLoseSoldierPop() {
        return loseSoldierPop;
    }

    public void setLoseSoldierPop(long loseSoldierPop) {
        this.loseSoldierPop = loseSoldierPop;
    }

    public long getLosePower() {
        return losePower;
    }

    public void setLosePower(long losePower) {
        this.losePower = losePower;
    }

    public long getKillEnemyPop() {
        return killEnemyPop;
    }

    public void setKillEnemyPop(long killEnemyPop) {
        this.killEnemyPop = killEnemyPop;
    }

    public long getWoundedPop() {
        return woundedPop;
    }

    public void setWoundedPop(long woundedPop) {
        this.woundedPop = woundedPop;
    }

    public long getPlayBackId() {
        return playBackId;
    }

    public void setPlayBackId(long playBackId) {
        this.playBackId = playBackId;
    }

    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public int getPeriod() {
        return period;
    }

    public void setPeriod(int period) {
        this.period = period;
    }

    public int getMonsterId() {
        return monsterId;
    }

    public void setMonsterId(int monsterId) {
        this.monsterId = monsterId;
    }

    public int getMonsterLevel() {
        return monsterLevel;
    }

    public void setMonsterLevel(int monsterLevel) {
        this.monsterLevel = monsterLevel;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public long getFinalBossDamage() {
        return finalBossDamage;
    }

    public void setFinalBossDamage(long finalBossDamage) {
        this.finalBossDamage = finalBossDamage;
    }

    public int getAttackCellType() {
        return attackCellType;
    }

    public void setAttackCellType(int attackCellType) {
        this.attackCellType = attackCellType;
    }
}


