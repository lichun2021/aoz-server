package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWMailActivityMonster;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailActivityMonster;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailBattleLocation;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "act_b_m")
public class ActivityMonsterMail extends MailBasic {

    private static final long serialVersionUID = -1440516980482072963L;
    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.ActivityMonsterScore);
    }

    public static final int NO_MONSTER_LEVEL = -10;
    public static transient String EntryTableName = "mail_activity_monster";

    private boolean win;
    private long playBackId;

    // 进攻方 考虑到玩家数据可能会发生变化，所以数据库中保存一份历史记录
    private int deathSolider; // 损失
    private int woundedSolider;// 受伤
    private int killSolider;// 复活
    private int survivalSolider; // 剩余士兵
    private int totalPower; // 战斗力
    private int losePower; // 损失战斗力
    
    private long legendReportId;
    private int legendServer;
    private long legendWarId;
    private int legendBattleServer;

    // 防守方
    public int locGid;
    public int serverId;
    public int locX;
    public int locY;
    private int monsterLevel = NO_MONSTER_LEVEL;

    private long bossLeftHp;
    private long bossTotalHp;
    private long dps;
    private long damagePersent;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.win = rs.getBoolean("win");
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
        this.monsterLevel = rs.getInt("monster_level");

        this.dps = rs.getLong("dps");
        this.bossLeftHp = rs.getInt("boss_left_hp");
        this.bossTotalHp = rs.getInt("boss_total_hp");
        this.damagePersent = rs.getInt("damage_persent");
        
        this.legendReportId = rs.getLong("legend_report_id");
        this.legendServer = rs.getInt("legend_server");
        this.legendWarId = rs.getLong("legend_war_id");
        this.legendBattleServer = rs.getInt("legend_battle_server");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "win", "play_back_id", "death_solider", "wounded_solider", "kill_solider",
                "survival_solider", "total_power", "lose_power", "loc_gid", "server_id", "loc_x", "loc_y", "monster_level", "dps", "boss_left_hp", "boss_total_hp", "damage_persent" ,
                "legend_report_id", "legend_server", "legend_war_id", "legend_battle_server",};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward), this.win,
                this.playBackId, this.deathSolider, this.woundedSolider, this.killSolider, this.survivalSolider, this.totalPower, this.losePower, this.locGid, this.serverId, this.locX, this.locY, this.monsterLevel,
                dps, bossLeftHp, bossTotalHp, damagePersent, this.legendReportId, this.legendServer, this.legendWarId, this.legendBattleServer};
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailActivityMonster ext = new ViewMailActivityMonster();
        ext.atkVictory = win;
        ext.attDeathSolider = deathSolider;
        ext.attKillSolider = killSolider;
        ext.attLosePower = losePower;
        ext.attSurvivalSolider = survivalSolider;
        ext.attTotalPower = totalPower;
        ext.attWoundedSolider = woundedSolider;
        ext.dps = (int) dps;
        ext.gid = locGid;
        ext.leftHp = bossLeftHp;
        ViewMailBattleLocation location = new ViewMailBattleLocation();
        location.serverId = serverId;
        location.x = locX;
        location.y = locY;
        location.gid = locGid;
        location.level = monsterLevel;
        ext.location = location;
        ext.monsterLevel = monsterLevel;
        ext.playBackId = playBackId;
        ext.totalHp = bossTotalHp;
        return ext;
    }

    public boolean isWin() {
        return win;
    }

    public void setWin(boolean win) {
        this.win = win;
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

    public int getMonsterLevel() {
        return monsterLevel;
    }

    public void setMonsterLevel(int monsterLevel) {
        this.monsterLevel = monsterLevel;
    }

    public long getBossLeftHp() {
        return bossLeftHp;
    }

    public void setBossLeftHp(long bossLeftHp) {
        this.bossLeftHp = bossLeftHp;
    }

    public long getBossTotalHp() {
        return bossTotalHp;
    }

    public void setBossTotalHp(long bossTotalHp) {
        this.bossTotalHp = bossTotalHp;
    }

    public long getDps() {
        return dps;
    }

    public void setDps(long dps) {
        this.dps = dps;
    }

    public long getDamagePersent() {
        return damagePersent;
    }

    public void setDamagePersent(long damagePersent) {
        this.damagePersent = damagePersent;
    }
    
    public long getLegendReportId() {
        return legendReportId;
    }

    public void setLegendReportId(long legendReportId) {
        this.legendReportId = legendReportId;
    }

    public int getLegendServer() {
        return legendServer;
    }

    public long getLegendWarId() {
        return legendWarId;
    }

    public void setLegendServer(int legendServer) {
        this.legendServer = legendServer;
    }

    public void setLegendWarId(long legendWarId) {
        this.legendWarId = legendWarId;
    }

    public int getLegendBattleServer() {
        return legendBattleServer;
    }

    public void setLegendBattleServer(int legendBattleServer) {
        this.legendBattleServer = legendBattleServer;
    }
    

    public static ViewLWMailActivityMonster toLW(ActivityMonsterMail mail) {
        ViewLWMailActivityMonster view = new ViewLWMailActivityMonster();
        view.id = mail.getId();
        view.userId = mail.getUserId();
        view.sender = mail.getSender();
        view.receiver = mail.getReceiver();
        view.mailType = mail.getMailType().id();
        view.sendTime = (int) mail.getSendTime();
        view.titleId = mail.getTitle();
        view.contentId = mail.getContent();
        view.reward = GameUtility.convertListToString(mail.reward);
        view.win = mail.win;
        view.playBackId = mail.playBackId;
        view.deathSolider = mail.deathSolider;
        view.woundedSolider = mail.woundedSolider;
        view.killSolider = mail.killSolider;
        view.survivalSolider = mail.survivalSolider;
        view.totalPower = mail.totalPower;
        view.losePower = mail.losePower;
        view.locGid = mail.locGid;
        view.serverId = mail.serverId;
        view.locX = mail.locX;
        view.locY = mail.locY;
        view.monsterLevel = mail.monsterLevel;
        view.bossLeftHp = mail.bossLeftHp;
        view.bossTotalHp = mail.bossTotalHp;
        view.dps = mail.dps;
        view.damagePersent = mail.damagePersent;
        view.legendReportId = mail.legendReportId;
        view.legendServer = mail.legendServer;
        view.legendWarId = mail.legendWarId;
        view.legendBattleServer = mail.legendBattleServer;
        return view;
    }

    public static ActivityMonsterMail fromLW(ViewLWMailActivityMonster view) {
        ActivityMonsterMail mail = new ActivityMonsterMail();
        mail.id = view.id;
        mail.userId = view.userId;
        mail.sender = view.sender;
        mail.receiver = view.receiver;
        mail.mailType = IdEnum.get(MailType.class, view.mailType);
        mail.sendTime = view.sendTime;
        mail.titleId = view.titleId;
        mail.contentId = view.contentId;
        mail.reward = GameUtility.convertStringToList(view.reward, Integer.class);
        mail.win = view.win;
        mail.playBackId = view.playBackId;
        mail.deathSolider = view.deathSolider;
        mail.woundedSolider = view.woundedSolider;
        mail.killSolider = view.killSolider;
        mail.survivalSolider = view.survivalSolider;
        mail.totalPower = view.totalPower;
        mail.losePower = view.losePower;
        mail.locGid = view.locGid;
        mail.serverId = view.serverId;
        mail.locX = view.locX;
        mail.locY = view.locY;
        mail.monsterLevel = view.monsterLevel;
        mail.bossLeftHp = view.bossLeftHp;
        mail.bossTotalHp = view.bossTotalHp;
        mail.dps = view.dps;
        mail.damagePersent = view.damagePersent;
        mail.legendReportId = view.legendReportId;
        mail.legendServer = view.legendServer;
        mail.legendWarId = view.legendWarId;
        mail.legendBattleServer = view.legendBattleServer;
        return mail;
    }


}
