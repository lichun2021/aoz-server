package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.MapBuildingConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWMailPve;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailBattleLocation;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailPve;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_pve")
public class PveMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.Pve);
    }

    public static final int NO_MONSTER_LEVEL = -10;
    public static transient String EntryTableName = "mail_pve";

    private boolean win;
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

    private int nodeLoss; // 损失
    private int nodeLeftSolider; // 剩余士兵

    private List<Reward> extRewards = Lists.newArrayList();
    private List<Reward> firstKillRewards = Lists.newArrayList();
    private boolean visitSuccess = false; // 访问是否成功
    private int monsterLevel = NO_MONSTER_LEVEL;
    private List<Integer> attackerTechData = Lists.newArrayList();
    private int xp;
    private int petXp = -1; // -1:老数据,不带神兽的战斗 0:达到上限 >0:当日获取的经验
    private int pveChapterGid = 0;
    
    private long legendReportId;
    private int legendServer;
    private long legendWarId;
    private int legendBattleServer;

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
        this.locLevel = rs.getInt("loc_level");
        this.nodeLoss = rs.getInt("node_loss");
        this.nodeLeftSolider = rs.getInt("node_left_solider");
        this.extRewards = RewardUtil.from(rs.getString("ext_rewards"));
        this.firstKillRewards = RewardUtil.from(rs.getString("first_kill_rewards"));
        this.visitSuccess = rs.getBoolean("visit_success");
        this.monsterLevel = rs.getInt("monster_level");
        this.attackerTechData = GameUtility.convertStringToList(rs.getString("attackers_tech"), Integer.class);
        this.xp = rs.getInt("xp");
        this.petXp = rs.getInt("pet_xp");
        this.pveChapterGid = rs.getInt("pve_chapter_gid");
        
        this.legendReportId = rs.getLong("legend_report_id");
        this.legendServer = rs.getInt("legend_server");
        this.legendWarId = rs.getLong("legend_war_id");
        this.legendBattleServer = rs.getInt("legend_battle_server");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "win", "play_back_id", "death_solider", "wounded_solider", "kill_solider",
                "survival_solider", "total_power", "lose_power", "loc_gid", "server_id", "loc_x", "loc_y", "loc_level", "node_loss", "node_left_solider", "ext_rewards", "first_kill_rewards", "visit_success",
                "monster_level", "attackers_tech", "xp", "pet_xp", "pve_chapter_gid" ,"legend_report_id", "legend_server", "legend_war_id", "legend_battle_server" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward), this.win,
                this.playBackId, this.deathSolider, this.woundedSolider, this.killSolider, this.survivalSolider, this.totalPower, this.losePower, this.locGid, this.serverId, this.locX, this.locY, this.locLevel,
                this.nodeLoss, this.nodeLeftSolider, RewardUtil.to(this.extRewards), RewardUtil.to(this.firstKillRewards), this.visitSuccess, this.monsterLevel, GameUtility.convertListToString(
                        this.attackerTechData), this.xp, this.petXp, this.pveChapterGid,this.legendReportId, this.legendServer, this.legendWarId,
                        this.legendBattleServer };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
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

    public int getLocLevel() {
        return locLevel;
    }

    public void setLocLevel(int locLevel) {
        this.locLevel = locLevel;
    }

    public int getNodeLoss() {
        return nodeLoss;
    }

    public void setNodeLoss(int nodeLoss) {
        this.nodeLoss = nodeLoss;
    }

    public int getNodeLeftSolider() {
        return nodeLeftSolider;
    }

    public void setNodeLeftSolider(int nodeLeftSolider) {
        this.nodeLeftSolider = nodeLeftSolider;
    }

    public List<Reward> getFirstKillRewards() {
        return firstKillRewards;
    }

    public void setFirstKillRewards(List<Reward> firstKillRewards) {
        this.firstKillRewards = firstKillRewards;
    }

    public List<Reward> getExtRewards() {
        return extRewards;
    }

    public void setExtRewards(List<Reward> extRewards) {
        this.extRewards = extRewards;
    }

    public boolean isVisitSuccess() {
        return visitSuccess;
    }

    public void setVisitSuccess(boolean visitSuccess) {
        this.visitSuccess = visitSuccess;
    }

    public int getMonsterLevel() {
        return monsterLevel;
    }

    public void setMonsterLevel(int monsterLevel) {
        this.monsterLevel = monsterLevel;
    }

    public List<Integer> getAttackerTechData() {
        return attackerTechData;
    }

    public void setAttackerTechData(List<Integer> attackerTechData) {
        this.attackerTechData = attackerTechData;
    }

    public int getXp() {
        return xp;
    }

    public void setXp(int xp) {
        this.xp = xp;
    }

    public int getPetXp() {
        return petXp;
    }

    public void setPetXp(int petXp) {
        this.petXp = petXp;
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
        ext.atkVictory = this.win;
        ext.playBackId = this.playBackId;

        ext.attLosePower = this.losePower;
        ext.attDeathSolider = this.deathSolider;
        ext.attWoundedSolider = this.woundedSolider;
        ext.attKillSolider = this.killSolider;
        ext.attSurvivalSolider = this.survivalSolider;
        ext.attTotalPower = this.totalPower;

        ext.defLoss = this.nodeLoss;
        ext.defLeftSolider = this.nodeLeftSolider;
        if (this.extRewards.size() > 0)
            ext.extReward = this.extRewards;
        if (this.firstKillRewards.size() > 0)
            ext.firstKillReward = this.firstKillRewards;
        if (this.monsterLevel != PveMail.NO_MONSTER_LEVEL) {
            ext.monsterLevel = this.monsterLevel;
        }
        ext.xp = this.xp;
        ext.visitSuccess = this.visitSuccess;
        if (this.petXp >= 0)
            ext.petXp = this.petXp;
        if (this.pveChapterGid > 0)
            ext.pveChapterGid = this.pveChapterGid;

        return ext;
    }

    public int getPveChapterGid() {
        return pveChapterGid;
    }

    public void setPveChapterGid(int pveChapterGid) {
        this.pveChapterGid = pveChapterGid;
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
    
    
    public static ViewLWMailPve toLW(PveMail mail) {
        ViewLWMailPve view = new ViewLWMailPve();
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
        view.serverId = mail.serverId;
        view.locX = mail.locX;
        view.locY = mail.locY;
        view.locGid = mail.locGid;
        view.locLevel = mail.locLevel;
        view.nodeLoss = mail.nodeLoss;
        view.nodeLeftSolider = mail.nodeLeftSolider;
        view.extRewards = RewardUtil.to(mail.extRewards);
        view.firstKillRewards = RewardUtil.to(mail.firstKillRewards);
        view.visitSuccess = mail.visitSuccess;
        view.monsterLevel = mail.monsterLevel;
        view.attackerTechData = GameUtility.convertListToString(mail.attackerTechData);
        view.xp = mail.xp;
        view.petXp = mail.petXp;
        view.pveChapterGid = mail.pveChapterGid;
        view.legendReportId = mail.legendReportId;
        view.legendServer = mail.legendServer;
        view.legendWarId = mail.legendWarId;
        view.legendBattleServer = mail.legendBattleServer;
        return view;
    }

    public static PveMail fromLW(ViewLWMailPve view) {
        PveMail mail = new PveMail();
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
        mail.serverId = view.serverId;
        mail.locX = view.locX;
        mail.locY = view.locY;
        mail.locGid = view.locGid;
        mail.locLevel = view.locLevel;
        mail.nodeLoss = view.nodeLoss;
        mail.nodeLeftSolider = view.nodeLeftSolider;
        mail.extRewards = RewardUtil.from(view.extRewards);
        mail.firstKillRewards = RewardUtil.from(view.firstKillRewards);
        mail.visitSuccess = view.visitSuccess;
        mail.monsterLevel = view.monsterLevel;
        mail.attackerTechData = GameUtility.convertStringToList(view.attackerTechData, Integer.class);
        mail.xp = view.xp;
        mail.petXp = view.petXp;
        mail.pveChapterGid = view.pveChapterGid;
        mail.legendReportId = view.legendReportId;
        mail.legendServer = view.legendServer;
        mail.legendWarId = view.legendWarId;
        mail.legendBattleServer = view.legendBattleServer;
        return mail;
    }

}
