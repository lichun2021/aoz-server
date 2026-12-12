package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.MapBuildingConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailBattleLocation;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailPve;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_pve_wb_")
public class PveWorldBossMail extends MailBasic {

    private static final long serialVersionUID = -6633221534036974811L;
    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.PveWorldBoss);
    }

    public static final int NO_MONSTER_LEVEL = -10;
    public static transient String EntryTableName = "mail_pve_world_boss";

    private long playBackId;

    // 进攻方 考虑到玩家数据可能会发生变化，所以数据库中保存一份历史记录
    private int deathSolider; // 损失
    private int woundedSolider;// 受伤
    private int killSolider;// 复活
    private int survivalSolider; // 剩余士兵
    private int totalPower; // 战斗力
    private int losePower; // 损失战斗力

    // 防守方
    public int locGid;
    public int serverId;
    public int locX;
    public int locY;
    public int locLevel;

    private List<Integer> attackerTechData = Lists.newArrayList();

    //活动id和活动的轮数，主要是方便问题的排查和分析
    private long activityId;
    private int activityNum;

    private long damage;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.playBackId = rs.getLong("play_back_id");
        this.deathSolider = rs.getInt("death_solider");
        this.woundedSolider = rs.getInt("wounded_solider");
        this.killSolider = rs.getInt("kill_solider");
        this.survivalSolider = rs.getInt("survival_solider");
        this.totalPower = rs.getInt("total_power");
        this.losePower = rs.getInt("lose_power");
        this.locGid = rs.getInt("loc_gid");
        this.serverId = rs.getInt("server_id");
        this.locX = rs.getInt("loc_x");
        this.locY = rs.getInt("loc_y");
        this.locLevel = rs.getInt("loc_level");
        this.attackerTechData = GameUtility.convertStringToList(rs.getString("attackers_tech"), Integer.class);
        this.activityId = rs.getLong("activity_id");
        this.activityNum = rs.getInt("activity_num");
        this.damage = rs.getLong("damage");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "play_back_id", "death_solider",
                "wounded_solider", "kill_solider", "survival_solider", "total_power", "lose_power", "loc_gid", "server_id", "loc_x", "loc_y", "loc_level",
                "attackers_tech", "activity_id", "activity_num", "damage" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId,
                GameUtility.convertListToString(this.reward),
                this.playBackId, this.deathSolider, this.woundedSolider, this.killSolider, this.survivalSolider, this.totalPower, this.losePower, this.locGid, this.serverId, this.locX, this.locY, this.locLevel,
                GameUtility.convertListToString(this.attackerTechData), activityId, activityNum, damage };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getPlayBackId() {
        return playBackId;
    }

    public void setPlayBackId(long playBackId) {
        this.playBackId = playBackId;
    }

    public int getDeathSolider() {
        return deathSolider;
    }

    public void setDeathSolider(int deathSolider) {
        this.deathSolider = deathSolider;
    }

    public int getWoundedSolider() {
        return woundedSolider;
    }

    public void setWoundedSolider(int woundedSolider) {
        this.woundedSolider = woundedSolider;
    }

    public int getKillSolider() {
        return killSolider;
    }

    public void setKillSolider(int killSolider) {
        this.killSolider = killSolider;
    }

    public int getSurvivalSolider() {
        return survivalSolider;
    }

    public void setSurvivalSolider(int survivalSolider) {
        this.survivalSolider = survivalSolider;
    }

    public int getTotalPower() {
        return totalPower;
    }

    public void setTotalPower(int totalPower) {
        this.totalPower = totalPower;
    }

    public int getLosePower() {
        return losePower;
    }

    public void setLosePower(int losePower) {
        this.losePower = losePower;
    }

    public int getLocGid() {
        return locGid;
    }

    public void setLocGid(int locGid) {
        this.locGid = locGid;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public int getLocX() {
        return locX;
    }

    public void setLocX(int locX) {
        this.locX = locX;
    }

    public int getLocY() {
        return locY;
    }

    public void setLocY(int locY) {
        this.locY = locY;
    }

    public int getLocLevel() {
        return locLevel;
    }

    public void setLocLevel(int locLevel) {
        this.locLevel = locLevel;
    }

    public List<Integer> getAttackerTechData() {
        return attackerTechData;
    }

    public void setAttackerTechData(List<Integer> attackerTechData) {
        this.attackerTechData = attackerTechData;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailPve ext = new ViewMailPve();

        ViewMailBattleLocation location = new ViewMailBattleLocation();
        location.serverId = this.serverId;
        location.x = this.locX;
        location.y = this.locY;
        location.gid = this.locGid;
        location.level = this.locLevel;
        MapBuildingConf conf = MapBuildingConfManager.getInstance().getMapBuildingConf(this.locGid, this.locLevel);
        if (conf != null) {
            location.res = conf.getRes();
        }
        ext.location = location;
        ext.playBackId = this.playBackId;

        ext.attLosePower = this.losePower;
        ext.attDeathSolider = this.deathSolider;
        ext.attWoundedSolider = this.woundedSolider;
        ext.attKillSolider = this.killSolider;
        ext.attSurvivalSolider = this.survivalSolider;
        ext.attTotalPower = this.totalPower;
        ext.damage = damage;
        return ext;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getActivityNum() {
        return activityNum;
    }

    public void setActivityNum(int activityNum) {
        this.activityNum = activityNum;
    }

    public long getDamage() {
        return damage;
    }

    public void setDamage(long damage) {
        this.damage = damage;
    }

}
