package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang.StringUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.annotation.JSONField;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAlliancePve;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailBattleLocation;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailBattleUser;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailSolider;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "a_b_mail_pve")
public class AllianceBossPveMail extends MailBasic {

    /**
     * 
     */
    private static final long serialVersionUID = 9037179694910706514L;
    public static transient List<MailType> ValidateTypes = Lists.newArrayList();
    private static TypeReference<Map<Long, PvpUser>> AttackerDefenderType = new TypeReference<Map<Long, PvpUser>>() {
    };

    static {
        ValidateTypes.add(MailType.AllianceBossPve);
    }

    public static final int NO_MONSTER_LEVEL = -10;
    public static transient String EntryTableName = "mail_alliance_boss_pve";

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

    private Map<Long, PvpUser> defencers = Maps.newHashMap();

    private List<Reward> extRewards = Lists.newArrayList();
    private List<Reward> firstKillRewards = Lists.newArrayList();
    private boolean visitSuccess = false; // 访问是否成功
    private int monsterLevel = NO_MONSTER_LEVEL;
    private List<Integer> attackerTechData = Lists.newArrayList();
    private int xp;
    private int wave;
    private long dps;
    private int score;
    private int totalScore;
    private int bossGid;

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
        this.wave = rs.getInt("wave");
        this.dps = rs.getLong("dps");
        this.score = rs.getInt("score");
        this.totalScore = rs.getInt("total_score");
        this.bossGid = rs.getInt("boss_gid");

        String defStr = rs.getString("defencers");
        if (!StringUtils.isEmpty(defStr)) {
            this.defencers = JSON.parseObject(defStr, AttackerDefenderType);
        }
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "win", "play_back_id", "death_solider", "wounded_solider", "kill_solider",
                "survival_solider", "total_power", "lose_power", "loc_gid", "server_id", "loc_x", "loc_y", "loc_level", "node_loss", "node_left_solider", "ext_rewards", "first_kill_rewards", "visit_success",
                "monster_level", "attackers_tech", "xp", "wave", "dps", "score", "total_score", "boss_gid", "defencers" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.win, this.playBackId, this.deathSolider, this.woundedSolider, this.killSolider, this.survivalSolider, this.totalPower, this.losePower, this.locGid, this.serverId, this.locX, this.locY,
                this.locLevel, this.nodeLoss, this.nodeLeftSolider, RewardUtil.to(this.extRewards), RewardUtil.to(this.firstKillRewards), this.visitSuccess, this.monsterLevel,
                GameUtility.convertListToString(this.attackerTechData), this.xp, wave, dps, score, totalScore, bossGid, JSON.toJSONString(this.defencers) };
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

    public int getWave() {
        return wave;
    }

    public void setWave(int wave) {
        this.wave = wave;
    }

    public long getDps() {
        return dps;
    }

    public void setDps(long dps) {
        this.dps = dps;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(int totalScore) {
        this.totalScore = totalScore;
    }

    public int getBossGid() {
        return bossGid;
    }

    public void setBossGid(int bossGid) {
        this.bossGid = bossGid;
    }

    @JSONField(serialize = false, deserialize = false)
    @Override
    public MessageBase getExtData() {
        ViewMailAlliancePve ext = new ViewMailAlliancePve();

        ViewMailBattleLocation location = new ViewMailBattleLocation();
        location.serverId = this.serverId;
        location.x = this.locX;
        location.y = this.locY;
        location.gid = this.locGid;
        location.level = this.locLevel;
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
        ext.score = this.score;
        ext.totalScore = this.totalScore;
        ext.wave = this.wave;
        ext.damage = this.dps;
        ext.gid = this.bossGid;
        ext.x = this.locX;
        ext.y = this.locY;
        ext.level = this.monsterLevel;
        ext.defenders = createDefenceBattleUserList(true);
        return ext;
    }

    @JSONField(serialize = false, deserialize = false)
    public static ViewMailBattleUser pvpUserToViewMailSolider(PvpUser pvpUser, boolean showSoliderInfo) {
        ViewMailBattleUser vmbu = new ViewMailBattleUser();

        ViewUserSimple createMailUserInfoView = ViewService.instance.createMailUserInfoView(pvpUser.getUserId());
        if (createMailUserInfoView == null) {
            //迁服会导致返回null
            return null;
        }
        vmbu.user = createMailUserInfoView;
        if (pvpUser.getNodeId() != null && pvpUser.getNodeId() != 0L) {
            vmbu.user.x = MapNode.idToX(pvpUser.getNodeId());
            vmbu.user.y = MapNode.idToY(pvpUser.getNodeId());
        } else {
            WorldUser user = WorldUserManager.getInstance().getUserRead(pvpUser.getUserId());
            vmbu.user.x = MapNode.idToX(user.getCityNodeId());
            vmbu.user.y = MapNode.idToY(user.getCityNodeId());
        }

        if (vmbu.user != null && pvpUser.getAllianceId() > 0) { // 为了兼容老数据
            WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(pvpUser.getAllianceId());
            if (worldAlliance != null) {
                vmbu.user.allianceFullName = worldAlliance.getName();
                vmbu.user.allianceFlag = worldAlliance.getAllianceCustomFlagStr();
                vmbu.user.allianceId = worldAlliance.getId();
                vmbu.user.allianceShortName = worldAlliance.getShortName();
            }
        }

        vmbu.powerLose = -Math.abs(pvpUser.getPowerLose());
        if (showSoliderInfo) {
            if (pvpUser.getResource().size() != 0)
                vmbu.resource = pvpUser.getResource();
            if (pvpUser.getTechs().size() != 0)
                vmbu.effs = pvpUser.getTechs();

            Map<Integer, ViewMailSolider> soliderMaps = Maps.newHashMap();
            for (Entry<Integer, Integer> ent : pvpUser.getSurvivals().entrySet()) {
                int id = ent.getKey();
                ViewMailSolider view = soliderMaps.get(id);
                if (view == null) {
                    view = new ViewMailSolider();
                    view.id = id;
                    soliderMaps.put(id, view);
                }
                view.survival += ent.getValue();
            }

            for (Entry<Integer, Integer> ent : pvpUser.getDeaths().entrySet()) {
                int id = ent.getKey();
                ViewMailSolider view = soliderMaps.get(id);
                if (view == null) {
                    view = new ViewMailSolider();
                    view.id = id;
                    soliderMaps.put(id, view);
                }
                view.death += ent.getValue();
            }

            for (Entry<Integer, Integer> ent : pvpUser.getWounded().entrySet()) {
                int id = ent.getKey();
                ViewMailSolider view = soliderMaps.get(id);
                if (view == null) {
                    view = new ViewMailSolider();
                    view.id = id;
                    soliderMaps.put(id, view);
                }
                view.injury += ent.getValue();
            }

            for (Entry<Integer, Integer> ent : pvpUser.getKills().entrySet()) {
                int id = ent.getKey();
                ViewMailSolider view = soliderMaps.get(id);
                if (view == null) {
                    view = new ViewMailSolider();
                    view.id = id;
                    soliderMaps.put(id, view);
                }
                view.kill += ent.getValue();
            }

            if (soliderMaps.size() != 0)
                vmbu.soliders = Lists.newArrayList(soliderMaps.values());
        }

        return vmbu;
    }

    private List<ViewMailBattleUser> createDefenceBattleUserList(boolean showDefenderInfo) {
        List<ViewMailBattleUser> list = Lists.newArrayList();
        PvpUser firstUser = this.defencers.get(this.userId);
        if (firstUser != null) {
            ViewMailBattleUser bu = pvpUserToViewMailSolider(firstUser, showDefenderInfo);
            if (bu != null)
                list.add(bu);
        }
        for (PvpUser pvpUser : this.defencers.values()) {
            if (pvpUser.getUserId() != this.userId) {
                ViewMailBattleUser bu = pvpUserToViewMailSolider(pvpUser, showDefenderInfo);
                if (bu != null)
                    list.add(bu);
            }
        }
        return list;
    }

    public void setDefencers(Map<Long, PvpUser> defencers) {
        this.defencers = defencers;
    }

}
