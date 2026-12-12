package com.camelgames.doomsdayserver.bean.mail;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.annotation.JSONField;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWMailPvp;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailBattleLocation;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailBattleUser;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailPvp;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailSolider;
import com.camelgames.doomsdayserver.service.GuardianService.GuardianConvertResult;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.utils.StringUtil;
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

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

@CacheAnnotation(prefix = "pvp_m")
public class PvpMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    private static TypeReference<Map<Long, PvpUser>> AttackerDefenderType = new TypeReference<Map<Long, PvpUser>>() {
    };

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.Pvp);
    }

    public static transient String EntryTableName = "mail_pvp";

    private long playBackId; // 战斗录像ID,唯一的
    private int serverId;
    private int locX;
    private int locY;
    private long locUser;
    private int locGid;
    private int locLevel;

    private Long locAllianceId;
    private String locAllianceFlag;
    private String locAllianceShortName;
    private String locAllianceFullName;

    private int locRefugeeLoss;
    private int locRefugeeCapacity;
    private int locRefugeeRemain;
    private boolean locRefugeeLossLimit;


    private int curHp;
    private int maxHp;
    private int burnTime;
    private boolean win; // 进攻方是否胜利
    private List<Integer> totalRes = Lists.newArrayList(); // 总掠夺资源,
                                                           // 所有玩家只保留此一份，必须是正数

    private Map<Long, PvpUser> attackers = Maps.newHashMap();
    private Map<Long, PvpUser> defenders = Maps.newHashMap();
    private boolean quickFight;
    private boolean guardianShow; // false:没有建造守护神殿 或者 没有死兵
    private int guardianXp;
    private int guardianType;
    private boolean sos;
    private int petXp = -1; // -1:老数据,不带神兽的战斗 0:达到上限 >0:当日获取的经验

    private PvpUser locPvpUser;
    private boolean massacre;
    private boolean heroWoundToDeath;

    private int massacreCount;
    private long slaughterCarnivalId; //激战狂欢日活动的id
    
    private int heroWoundToSurvivedCount;
    private int heroDeadToWoundCount;
    private int heroWoundToDeathCount;
    private Map<Long, Long> heroDeadToWoundUsers = Maps.newHashMap();
    private Map<Long, Long> heroWoundToSurvivedUsers = Maps.newHashMap();
    private Map<Long, Long> zombieHospitalUsers = Maps.newHashMap();
    
    private long legendReportId;
    private int legendServer;
    private long legendWarId;
    private int legendBattleServer;
    private boolean legendTip = false;
    
    private long valleyWarId; // 勇者峡谷warId
	private String valleyWarName = ""; // 勇者峡谷名字
	
	private long tkWarId;// 三国争霸warId
	private String tkWarName;//三国争霸名称
	
	private long royalWarId;//吃鸡活动id
	private int itemGid;//吃鸡活动中可以直接用道具产生战报
	
	private long survivalWarId;//地格争夺warId
	private long nodeId;//地格争夺nodeid,暂时只有地格争夺用,后续涉及到nodeid不使用xy的也用此字段

	@Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.playBackId = rs.getLong("play_back_id");
        this.serverId = rs.getInt("server_id");
        this.locX = rs.getInt("loc_x");
        this.locY = rs.getInt("loc_y");
        this.locUser = rs.getLong("loc_user");
        this.locGid = rs.getInt("loc_gid");
        this.locLevel = rs.getInt("loc_lvl");
        this.locAllianceId = rs.getLong("loc_alliance_id");
        this.locAllianceFlag = rs.getString("loc_alliance_flag");
        this.locAllianceShortName = rs.getString("loc_alliance_short_name");
        this.locAllianceFullName = rs.getString("loc_alliance_full_name");

        this.locRefugeeLoss = rs.getInt("loc_refugee_loss");
        this.locRefugeeLossLimit = rs.getBoolean("loc_refugee_loss_limit");
        this.locRefugeeCapacity = rs.getInt("loc_refugee_capacity");
        this.locRefugeeRemain = rs.getInt("loc_refugee_remain");

        this.curHp = rs.getInt("cur_hp");
        this.maxHp = rs.getInt("max_hp");
        this.burnTime = rs.getInt("burn_time");
        this.win = rs.getBoolean("win");
        this.totalRes = GameUtility.convertStringToList(rs.getString("total_res"), Integer.class);
        this.attackers = JSON.parseObject(rs.getString("attackers"), AttackerDefenderType);
        this.defenders = JSON.parseObject(rs.getString("defenders"), AttackerDefenderType);
        this.quickFight = rs.getBoolean("quick_fight");
        this.guardianShow = rs.getBoolean("show_guardian");
        this.guardianXp = rs.getInt("guardian_xp");
        this.guardianType = rs.getInt("guardian_type");
        this.sos = rs.getBoolean("sos");
        this.petXp = rs.getInt("pet_xp");
        this.slaughterCarnivalId = rs.getLong("slaughter_carnival_id");
        this.heroDeadToWoundUsers = GameUtility.convertListStringToLongMap(rs.getString("hero_dead_towound_users"));
        this.heroWoundToSurvivedUsers = GameUtility.convertListStringToLongMap(rs.getString("hero_wound_tosurvived_users"));
        this.zombieHospitalUsers = GameUtility.convertListStringToLongMap(rs.getString("zombie_hospital_users"));

        String targetStr = rs.getString("loc_pvp_user");
        if (StringUtil.isNullOrTrimEmpty(targetStr)) {
            this.locPvpUser = null;
        } else {
            this.locPvpUser = JSON.parseObject(targetStr, new TypeReference<PvpUser>() {
            });
        }

        this.massacre = rs.getBoolean("massacre");
        this.heroWoundToDeath = rs.getBoolean("hero_wound_to_death");
        this.massacreCount = rs.getInt("massacre_count");
        
        this.heroWoundToSurvivedCount = rs.getInt("hero_wound_to_survived_count");
        this.heroDeadToWoundCount = rs.getInt("hero_dead_to_wound_count");
        this.heroWoundToDeathCount = rs.getInt("hero_wound_to_death_count");
        
        this.legendReportId = rs.getLong("legend_report_id");
        this.legendServer = rs.getInt("legend_server");
        this.legendWarId = rs.getLong("legend_war_id");
        this.legendBattleServer = rs.getInt("legend_battle_server");
        this.legendTip = rs.getBoolean("legend_tip");
        
        this.valleyWarId = rs.getLong("valley_war_id");
        this.valleyWarName = rs.getString("valley_war_name");
        
        this.tkWarId = rs.getLong("tk_war_id");
        this.tkWarName = rs.getString("tk_war_name");
        
        this.royalWarId = rs.getLong("royal_war_id");
        this.itemGid = rs.getInt("item_gid");
        
        this.survivalWarId = rs.getLong("survival_war_id");
        this.nodeId = rs.getLong("node_id");
    }

	@JSONField(serialize = false, deserialize = false)
    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "play_back_id", "server_id", "loc_x", "loc_y", "loc_user", "loc_gid", "loc_lvl",
                "loc_alliance_id", "loc_alliance_flag", "loc_alliance_short_name", "loc_alliance_full_name", "cur_hp", "max_hp", "burn_time", "win", "total_res", "attackers", "defenders",
                "quick_fight", "show_guardian", "guardian_xp", "guardian_type", "sos", "pet_xp", "loc_pvp_user", "loc_refugee_loss", "loc_refugee_loss_limit",
                "loc_refugee_capacity", "loc_refugee_remain", "massacre","hero_wound_to_death", "massacre_count", "slaughter_carnival_id" ,
                "hero_wound_to_survived_count","hero_dead_to_wound_count","hero_wound_to_death_count","hero_dead_toWound_users","hero_wound_tosurvived_users", "zombie_hospital_users",
                "legend_report_id", "legend_server", "legend_war_id",
                "legend_battle_server","legend_tip","valley_war_id","valley_war_name","tk_war_id","tk_war_name","royal_war_id","item_gid","survival_war_id","node_id"};
    }

    @Override
    @JSONField(serialize = false, deserialize = false)
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.playBackId, this.serverId, this.locX, this.locY, this.locUser, this.locGid, this.locLevel, this.locAllianceId, this.locAllianceFlag, this.locAllianceShortName, this.locAllianceFullName,
                this.curHp, this.maxHp, this.burnTime, this.win, GameUtility.convertListToString(this.totalRes), JSON.toJSONString(this.attackers), JSON.toJSONString(this.defenders), this.quickFight,
                this.guardianShow, this.guardianXp, this.guardianType, this.sos, this.petXp, this.locPvpUser == null ? "" : JSON.toJSONString(this.locPvpUser),
                locRefugeeLoss, locRefugeeLossLimit, locRefugeeCapacity, locRefugeeRemain, massacre,this.heroWoundToDeath, massacreCount, this.slaughterCarnivalId ,
                this.heroWoundToSurvivedCount,
                this.heroDeadToWoundCount,
                this.heroWoundToDeathCount,
                GameUtility.convertLongMapToStr(this.heroDeadToWoundUsers),
                GameUtility.convertLongMapToStr(this.heroWoundToSurvivedUsers),
                GameUtility.convertLongMapToStr(this.zombieHospitalUsers),
                this.legendReportId, this.legendServer, this.legendWarId, this.legendBattleServer, this.legendTip,this.valleyWarId,this.valleyWarName,this.tkWarId, this.tkWarName,this.royalWarId,this.itemGid,
                this.survivalWarId,this.nodeId
                };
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

    public long getLocUser() {
        return locUser;
    }

    public void setLocUser(long locUser) {
        this.locUser = locUser;
    }

    public int getLocGid() {
        return locGid;
    }

    public void setLocGid(int locGid) {
        this.locGid = locGid;
    }

    public int getLocLevel() {
        return locLevel;
    }

    public void setLocLevel(int locLevel) {
        this.locLevel = locLevel;
    }

    public boolean isWin() {
        return win;
    }

    public void setWin(boolean win) {
        this.win = win;
    }

    public List<Integer> getTotalRes() {
        return totalRes;
    }

    public void setTotalRes(List<Integer> totalRes) {
        this.totalRes = totalRes;
    }

    public Map<Long, PvpUser> getAttackers() {
        return attackers;
    }

    public void setAttackers(Map<Long, PvpUser> attackers) {
        this.attackers = attackers;
    }

    public Map<Long, PvpUser> getDefenders() {
        return defenders;
    }

    public void setDefenders(Map<Long, PvpUser> defenders) {
        this.defenders = defenders;
    }

    public boolean isQuickFight() {
        return quickFight;
    }

    public void setQuickFight(boolean quickFight) {
        this.quickFight = quickFight;
    }

    public int getCurHp() {
        return curHp;
    }

    public void setCurHp(int curHp) {
        this.curHp = curHp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public void setMaxHp(int maxHp) {
        this.maxHp = maxHp;
    }

    public int getBurnTime() {
        return burnTime;
    }

    public void setBurnTime(int burnTime) {
        this.burnTime = burnTime;
    }

    public PvpUser firstAttacker() {
        return this.attackers.size() == 0 ? null : Lists.newArrayList(this.attackers.values()).get(0);
    }

    public Long getLocAllianceId() {
        return locAllianceId;
    }

    public void setLocAllianceId(Long locAllianceId) {
        this.locAllianceId = locAllianceId;
    }

    public String getLocAllianceFlag() {
        return locAllianceFlag;
    }

    public void setLocAllianceFlag(String locAllianceFlag) {
        this.locAllianceFlag = locAllianceFlag;
    }

    public String getLocAllianceShortName() {
        return locAllianceShortName;
    }

    public void setLocAllianceShortName(String locAllianceShortName) {
        this.locAllianceShortName = locAllianceShortName;
    }

    public String getLocAllianceFullName() {
        return locAllianceFullName;
    }

    public void setLocAllianceFullName(String locAllianceFullName) {
        this.locAllianceFullName = locAllianceFullName;
    }

    public boolean isGuardianShow() {
        return guardianShow;
    }

    public int getGuardianXp() {
        return guardianXp;
    }

    public PvpMail setGuardianShow(boolean guardian) {
        this.guardianShow = guardian;
        return this;
    }

    public PvpMail setGuardianXp(int guardianXp) {
        this.guardianXp = guardianXp;
        return this;
    }
    
    public boolean isLegendTip() {
        return legendTip;
    }

    public void setLegendTip(boolean legendTip) {
        this.legendTip = legendTip;
    }

    @JSONField(serialize = false, deserialize = false)
    @Override
    public MessageBase getExtData() {
        ViewMailPvp ext = new ViewMailPvp();
        ext.location = createBattleLocation();

        ext.atkVictory = this.win;

        if (this.totalRes.size() != 0)
            ext.totalRes = this.totalRes;

        List<ViewMailBattleUser> attackers = createAttackBattleUserList();
        if (attackers.size() != 0)
            ext.attackers = attackers;

        ext.quickFight = this.quickFight;

        boolean showDefenderInfo = true;
        if (this.quickFight && !this.win && this.attackers.containsKey(this.receiver)) {
            showDefenderInfo = false;
        }
        ext.playBackId = showDefenderInfo ? this.playBackId : 0L;

        List<ViewMailBattleUser> defenders = createDefenceBattleUserList(showDefenderInfo);
        if (defenders.size() != 0)
            ext.defenders = defenders;

        if (this.guardianType != GuardianConvertResult.ConvertFailed) {
            ext.guardianType = this.guardianType;
            ext.guardianXp = this.guardianXp;
        }

        if (this.sos) {
            ext.sos = true;
        }

        if (this.petXp >= 0)
            ext.petXp = this.petXp;

        if (this.massacre){
            ext.massacre = true;
            ext.massacreCount = this.massacreCount;
        }
        
        if(this.heroWoundToSurvivedUsers != null && this.heroWoundToSurvivedUsers.size() > 0){
            ext.heroWoundToSurvivedUsers = GameUtility.convertMapToLongList(this.heroWoundToSurvivedUsers);
        }
        
        if(this.heroDeadToWoundUsers != null && this.heroDeadToWoundUsers.size() > 0){
            ext.heroDeadToWoundUsers = GameUtility.convertMapToLongList(this.heroDeadToWoundUsers);
        }
        
        if(this.zombieHospitalUsers != null && this.zombieHospitalUsers.size() > 0){
            ext.zombieHospitalUsers = GameUtility.convertMapToLongList(this.zombieHospitalUsers);
        }
        
        if(this.heroWoundToDeath){
            ext.heroWoundToDeath = true;
            ext.heroWoundToDeathCount = this.heroWoundToDeathCount;
        }
        
        if (this.slaughterCarnivalId > 0) {
            ext.slaughterCarnivalId = this.slaughterCarnivalId;
        }
        
        fillLegendWarParams(ext);
        ext.legendWarId = this.legendWarId;
        ext.valleyWarId = this.valleyWarId;
        ext.tkWarId = this.tkWarId;
        ext.royalWarId = this.royalWarId;
        ext.itemGid = this.itemGid;
        if(ext.valleyWarId > 0 || ext.tkWarId > 0) {
        	ext.petXp = this.petXp;//此时此字段代表个人积分
        }
        ext.survivalWarId = this.survivalWarId;
        ext.survivalNodeId = this.nodeId;
        
        return ext;
    }

    @JSONField(serialize = false, deserialize = false)
    public static ViewMailBattleUser pvpUserToViewMailSolider(PvpUser pvpUser, boolean showSoliderInfo) {
        ViewMailBattleUser vmbu = new ViewMailBattleUser();

        if (pvpUser.getFullData() == 1) {
            vmbu.user = new ViewUserSimple();
            vmbu.user.id = pvpUser.getUserId();
            vmbu.user.name = pvpUser.getUserName();
            vmbu.user.icon = pvpUser.getUserSysIcon();
            vmbu.user.customIcon = pvpUser.getUserCusIcon();
            if (pvpUser.getAllianceId() > 0) {
                vmbu.user.allianceId = pvpUser.getAllianceId();
                vmbu.user.allianceFullName = pvpUser.getAllianceFullName();
                vmbu.user.allianceShortName = pvpUser.getAllianceShortName();
                vmbu.user.allianceFlag = pvpUser.getAllianceFlag();
            } else {
                vmbu.user.allianceId = 0l;
            }
        } else {
            vmbu.user = ViewService.instance.createMailUserInfoView(pvpUser.getUserId());
        }
        if (vmbu.user == null)
            return null;
        if (pvpUser.getSurvivalNodeId() > 0) {
            vmbu.user.survivalNodeId = pvpUser.getSurvivalNodeId();
        } else if (pvpUser.getNodex() != -1 && pvpUser.getNodey() != -1) {
            vmbu.user.x = pvpUser.getNodex();
            vmbu.user.y = pvpUser.getNodey();
        } else if (pvpUser.getNodeId() != null && pvpUser.getNodeId() != 0L && pvpUser.getUserId() > 0) {
            vmbu.user.x = MapNode.idToX(pvpUser.getNodeId());
            vmbu.user.y = MapNode.idToY(pvpUser.getNodeId());
        } else {
            WorldUser user = WorldUserManager.getInstance().getUserRead(pvpUser.getUserId());
            vmbu.user.x = MapNode.idToX(user.getCityNodeId());
            vmbu.user.y = MapNode.idToY(user.getCityNodeId());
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

            if (pvpUser.getKillsPop() != null) {
                for (Entry<Integer, Integer> ent : pvpUser.getKillsPop().entrySet()) {
                    int id = ent.getKey();
                    ViewMailSolider view = soliderMaps.get(id);
                    if (view == null) {
                        view = new ViewMailSolider();
                        view.id = id;
                        soliderMaps.put(id, view);
                    }
                    view.killPop += ent.getValue();
                }
            }

            if (soliderMaps.size() != 0)
                vmbu.soliders = Lists.newArrayList(soliderMaps.values());
        }
        
        if(pvpUser.getTitanStaminaCostMap().size() > 0) {
        	vmbu.titanStaminaCost = GameUtility.convertMapToIntList(pvpUser.getTitanStaminaCostMap());
        }
        if (pvpUser.getServerId() > 0) {
            vmbu.user.serverId = pvpUser.getServerId();
        }
        
        if (pvpUser.getIconBox() > 0) {
            vmbu.user.iconBox = pvpUser.getIconBox();
        }
        
        if (!pvpUser.getBattleValleyUseItem().isEmpty()) {
            vmbu.user.battleValleyUseItem = pvpUser.getBattleValleyUseItem();
        }
        
        if (!pvpUser.getBattleTkUseItem().isEmpty()) {
            vmbu.user.battleTkUseItem = pvpUser.getBattleTkUseItem();
        }
        if(pvpUser.inheritCount != null) {
        	vmbu.user.inheritCount = pvpUser.getInheritCount();
        }
        
        if(pvpUser.focusCount != null) {
        	vmbu.user.focusCount = pvpUser.getFocusCount();
        }
        
        if(!pvpUser.getDiceBuffGids().isEmpty()) {
        	vmbu.user.diceBuffGids = pvpUser.getDiceBuffGids();
        }
        
        if(pvpUser.getStormItemUseCount() != null) {
        	vmbu.user.stormItemCount = pvpUser.getStormItemUseCount();
        }
        
        if (!pvpUser.getRoyalItemGids().isEmpty()) {
            vmbu.user.royalItems = pvpUser.getRoyalItemGids();
        }
        if(!pvpUser.getSurvivalItemGids().isEmpty()) {
        	vmbu.user.survivalItems = pvpUser.getSurvivalItemGids();
        	LoggerService.debug("user:{},survivalItems:{}",pvpUser.getUserId(),pvpUser.getSurvivalItemGids());
        }
        if(!pvpUser.getSurvivalNodeBuffs().isEmpty()) {
        	vmbu.user.survivalNodeBuffs = pvpUser.getSurvivalNodeBuffs();
        	LoggerService.debug("user:{},survivalNodeBuffs:{}",pvpUser.getUserId(),pvpUser.getSurvivalNodeBuffs());
        }
        
        if(!pvpUser.getExpeditionItemGids().isEmpty()) {
        	vmbu.user.expeditionItems = pvpUser.getExpeditionItemGids();
        	LoggerService.debug("user:{},expeditionItems:{}",pvpUser.getUserId(),pvpUser.getExpeditionItemGids());
        }
        
        if(!pvpUser.expeditionBattleBuffs.isEmpty()) {
        	vmbu.user.expeditionBattleBuffs = pvpUser.expeditionBattleBuffs;
        	LoggerService.debug("user:{},expeditionBattleBuffs:{}",pvpUser.getUserId(),pvpUser.expeditionBattleBuffs);
        }
        
        return vmbu;
    }

    @JSONField(serialize = false, deserialize = false)
    @Override
    public MessageBase getExtDataShare(long watcherId) {
        ViewMailPvp ext = new ViewMailPvp();
        ext.location = createBattleLocation();

        ext.atkVictory = this.win;

        if (this.totalRes.size() != 0)
            ext.totalRes = this.totalRes;

        List<ViewMailBattleUser> attackers = createAttackBattleUserList();
        if (attackers.size() != 0)
            ext.attackers = attackers;

        boolean showDefenderInfo = true;
        if (this.quickFight && !this.win && !this.isSameAllianceWithDefender(watcherId)) {
            showDefenderInfo = false;
        }
        ext.playBackId = showDefenderInfo ? this.playBackId : 0L;
        ext.quickFight = !showDefenderInfo;

        List<ViewMailBattleUser> defenders = createDefenceBattleUserList(showDefenderInfo);
        if (defenders.size() != 0)
            ext.defenders = defenders;

        if (this.sos) {
            ext.sos = true;
        }

        if (this.petXp >= 0)
            ext.petXp = this.petXp;
        
        if (this.legendTip)
            ext.v6 = true;

        if (this.massacre){
            ext.massacre = true;
            ext.massacreCount = this.massacreCount;
        }
        
        
        if(this.heroWoundToDeath){
        	ext.heroWoundToDeath = true;
            ext.heroWoundToDeathCount = this.heroWoundToDeathCount;
        }

        if (this.slaughterCarnivalId > 0) {
            ext.slaughterCarnivalId = this.slaughterCarnivalId;
        }
        if(this.valleyWarId > 0) {
        	ext.valleyWarId = this.valleyWarId;
        }
        
        if(this.tkWarId > 0) {
        	ext.tkWarId = this.tkWarId;
        }
        
        if(this.royalWarId > 0) {
        	ext.royalWarId = this.royalWarId;
        }
        
        if(this.survivalWarId > 0) {
        	ext.survivalWarId = this.survivalWarId;
        	ext.survivalNodeId = this.nodeId;
        }
        
        if(this.itemGid > 0) {
        	ext.itemGid = this.itemGid;
        }
        
        fillLegendWarParams(ext);
        return ext;
    }

    private boolean isSameAllianceWithDefender(long watcherId) {
        for (long tempUser : this.defenders.keySet()) {
            if (!BattleService.instance.isEnemy(tempUser, watcherId)) {
                return true;
            }
        }
        return false;
    }

    private List<ViewMailBattleUser> createAttackBattleUserList() {
        List<ViewMailBattleUser> list = Lists.newArrayList();
        for (PvpUser pvpUser : this.attackers.values()) {
            ViewMailBattleUser bu = pvpUserToViewMailSolider(pvpUser, true);
            if (bu != null)
                list.add(bu);
        }
        return list;
    }

    private List<ViewMailBattleUser> createDefenceBattleUserList(boolean showDefenderInfo) {
        List<ViewMailBattleUser> list = Lists.newArrayList();
        PvpUser firstUser = this.defenders.get(this.locUser);
        if (firstUser != null) {
            ViewMailBattleUser bu = pvpUserToViewMailSolider(firstUser, showDefenderInfo);
            if (bu != null)
                list.add(bu);
        }
        for (PvpUser pvpUser : this.defenders.values()) {
            if (pvpUser.getUserId() != this.locUser) {
                ViewMailBattleUser bu = pvpUserToViewMailSolider(pvpUser, showDefenderInfo);
                if (bu != null)
                    list.add(bu);
            }
        }
        return list;
    }

    private ViewMailBattleLocation createBattleLocation() {
        ViewMailBattleLocation location = new ViewMailBattleLocation();
        location.serverId = this.serverId;
        location.x = this.locX;
        location.y = this.locY;
        location.belongUser = this.locUser;
        location.gid = this.locGid;
        location.level = this.locLevel;

        if (this.getLocGid() == GlobalType.mapCity.getId() || GlobalType.isAllianceBuilding(this.locGid)) {
            location.curHp = this.curHp;
            location.maxHp = this.maxHp;
            location.burnTime = this.locGid == GlobalType.mapAlliancePortalGate.id() ? 0 : this.burnTime;
            if (this.getLocGid() == GlobalType.mapCity.getId()) {
                location.refugeeLoss = this.locRefugeeLoss;
                location.refugeeLossLimit = this.locRefugeeLossLimit;
                location.refugeeCapacity = this.locRefugeeCapacity;
                location.refugeeRemain = this.locRefugeeRemain;
            }
        }

        location.allianceId = this.locAllianceId;
        if (this.locAllianceId != AllianceInfo.NO_ALLIANCE) {
            location.allianceFlag = this.locAllianceFlag;
            location.allianceShortName = this.locAllianceShortName;
        }

        return location;
    }

    public int getGuardianType() {
        return guardianType;
    }

    public PvpMail setGuardianType(int guardianType) {
        this.guardianType = guardianType;
        return this;
    }

    public boolean isSos() {
        return sos;
    }

    public void setSos(boolean sos) {
        this.sos = sos;
    }

    public int getPetXp() {
        return petXp;
    }

    public void setPetXp(int petXp) {
        this.petXp = petXp;
    }

    @JSONField(serialize = false, deserialize = false)
    public PvpUser getLocPvpUserInfo() {
        if (this.locPvpUser != null) {
            return locPvpUser;
        }
        if (this.locUser > UserInfo.ADMIN_USER) {
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(this.locUser);
            if (worldUser != null) {
                PvpUser temp = new PvpUser();
                temp.setUserId(worldUser.getId());
                temp.setUserName(worldUser.getName());
                temp.setUserCusIcon(worldUser.getCustomIcon());
                temp.setUserSysIcon(worldUser.getSystemIcon());
                temp.setIconBox(worldUser.getIconBox());
                
                if (worldUser.hasAlliance()) {
                    WorldAlliance worldAlli = WorldAllianceManager.getInstance().getAllianceRead(worldUser.getAllianceId());
                    if (worldAlli != null) {
                        temp.setAllianceId(worldAlli.getId());
                        temp.setAllianceFullName(worldAlli.getName());
                        temp.setAllianceShortName(worldAlli.getShortName());
                        temp.setAllianceFlag(worldAlli.getAllianceCustomFlagStr());
                    }
                }
                return temp;
            }
        }
        return null;
    }

    public void setLocPvpUser(PvpUser locPvpUser) {
        this.locPvpUser = locPvpUser;
    }

    public PvpUser getLocPvpUser() {
        return locPvpUser;
    }

    @JSONField(serialize = false, deserialize = false)
    public void initLocPvpUser() {
        if (this.locUser > UserInfo.ADMIN_USER) {
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(this.locUser);
            if (worldUser != null) {
                this.locPvpUser = new PvpUser();
                locPvpUser.setUserId(worldUser.getId());
                locPvpUser.setUserName(worldUser.getName());
                locPvpUser.setUserCusIcon(worldUser.getCustomIcon());
                locPvpUser.setUserSysIcon(worldUser.getSystemIcon());
                locPvpUser.setIconBox(worldUser.getIconBox());
                
                if (worldUser.hasAlliance()) {
                    WorldAlliance worldAlli = WorldAllianceManager.getInstance().getAllianceRead(worldUser.getAllianceId());
                    if (worldAlli != null) {
                        locPvpUser.setAllianceId(worldAlli.getId());
                        locPvpUser.setAllianceFullName(worldAlli.getName());
                        locPvpUser.setAllianceShortName(worldAlli.getShortName());
                        locPvpUser.setAllianceFlag(worldAlli.getAllianceCustomFlagStr());
                    }
                }
            }
        }
    }

    public boolean isOld() {
        return this.locPvpUser == null;
    }
    
    public long firstAttackerId() {
        if (this.attackers.size() == 0)
            return UserInfo.NO_USER;
        return Lists.newArrayList(this.attackers.keySet()).get(0);
    }

    public int getLocRefugeeLoss() {
        return locRefugeeLoss;
    }

    public void setLocRefugeeLoss(int locRefugeeLoss) {
        this.locRefugeeLoss = locRefugeeLoss;
    }

    public boolean isLocRefugeeLossLimit() {
        return locRefugeeLossLimit;
    }

    public void setLocRefugeeLossLimit(boolean locRefugeeLossLimit) {
        this.locRefugeeLossLimit = locRefugeeLossLimit;
    }

    public int getLocRefugeeCapacity() {
        return locRefugeeCapacity;
    }

    public void setLocRefugeeCapacity(int locRefugeeCapacity) {
        this.locRefugeeCapacity = locRefugeeCapacity;
    }

    public int getLocRefugeeRemain() {
        return locRefugeeRemain;
    }

    public void setLocRefugeeRemain(int locRefugeeRemain) {
        this.locRefugeeRemain = locRefugeeRemain;
    }

    public boolean isMassacre() {
        return massacre;
    }

    public void setMassacre(boolean massacre) {
        this.massacre = massacre;
    }
    
    public boolean isHeroWoundToDeath() {
        return heroWoundToDeath;
    }

    public void setHeroWoundToDeath(boolean heroWoundToDeath) {
        this.heroWoundToDeath = heroWoundToDeath;
    }

    public void addMassacreCountMap(Map<Integer, Integer> massacreToDeathMap) {
        if (massacreToDeathMap != null) {
            this.massacreCount += WarriorConfManager.getInstance().getWarriorPopulation(massacreToDeathMap);
        }
    }
    
    public void addHeroWoundToSurvivedMap(Map<Long, Map<Integer, Integer>> heroWoundToSurvivedMap) {
        for(Entry<Long,Map<Integer, Integer>> entry : heroWoundToSurvivedMap.entrySet()){
            heroWoundToSurvivedUsers.put(entry.getKey(), (long)WarriorConfManager.getInstance().getWarriorPopulation(entry.getValue()));
        }
    }
    
    public void addHeroDeadToWoundMap(Map<Long, Map<Integer, Integer>> heroDeadToWoundMap) {
        for(Entry<Long,Map<Integer, Integer>> entry : heroDeadToWoundMap.entrySet()){
            heroDeadToWoundUsers.put(entry.getKey(), (long)WarriorConfManager.getInstance().getWarriorPopulation(entry.getValue()));
        }
    }
    
    public void addZombieHospitalWounded(Map<Long, Map<Integer, Integer>> zombieHospitalMap) {
        for(Entry<Long,Map<Integer, Integer>> entry : zombieHospitalMap.entrySet()){
            zombieHospitalUsers.put(entry.getKey(), (long)WarriorConfManager.getInstance().getWarriorPopulation(entry.getValue()));
        }
    }
    
    public void addHeroWoundToDeathMap(Map<Integer, Integer> heroWoundToDeathMap) {
        if (heroWoundToDeathMap != null) {
            this.heroWoundToDeathCount += WarriorConfManager.getInstance().getWarriorPopulation(heroWoundToDeathMap);
        }
    }
    
   
    
    public int getMassacreCount() {
        return massacreCount;
    }

    public void setMassacreCount(int massacreCount) {
        this.massacreCount = massacreCount;
    }

    public long getSlaughterCarnivalId() {
        return slaughterCarnivalId;
    }

    public void setSlaughterCarnivalId(long slaughterCarnivalId) {
        this.slaughterCarnivalId = slaughterCarnivalId;
    }
    
    public int getHeroWoundToSurvivedCount() {
        return heroWoundToSurvivedCount;
    }

    public void setHeroWoundToSurvivedCount(int heroWoundToSurvivedCount) {
        this.heroWoundToSurvivedCount = heroWoundToSurvivedCount;
    }

    public int getHeroDeadToWoundCount() {
        return heroDeadToWoundCount;
    }

    public void setHeroDeadToWoundCount(int heroDeadToWoundCount) {
        this.heroDeadToWoundCount = heroDeadToWoundCount;
    }

    public int getHeroWoundToDeathCount() {
        return heroWoundToDeathCount;
    }

    public void setHeroWoundToDeathCount(int heroWoundToDeathCount) {
        this.heroWoundToDeathCount = heroWoundToDeathCount;
    }
    
    public Map<Long, Long> getHeroDeadToWoundUsers() {
        return heroDeadToWoundUsers;
    }

    public void setHeroDeadToWoundUsers(Map<Long, Long> heroDeadToWoundUsers) {
        this.heroDeadToWoundUsers = heroDeadToWoundUsers;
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
    
    public long getValleyWarId() {
		return valleyWarId;
	}

	public void setValleyWarId(long valleyWarId) {
		this.valleyWarId = valleyWarId;
	}

	public String getValleyWarName() {
		return valleyWarName;
	}

	public void setValleyWarName(String valleyWarName) {
		this.valleyWarName = valleyWarName;
	}
	
	public long getTkWarId() {
		return tkWarId;
	}

	public void setTkWarId(long tkWarId) {
		this.tkWarId = tkWarId;
	}
    
	public String getTkWarName() {
		return tkWarName;
	}

	public void setTkWarName(String tkWarName) {
		this.tkWarName = tkWarName;
	}
	
	public long getRoyalWarId() {
		return royalWarId;
	}

	public void setRoyalWarId(long royalWarId) {
		this.royalWarId = royalWarId;
	}

	public int getItemGid() {
		return itemGid;
	}

	public void setItemGid(int itemGid) {
		this.itemGid = itemGid;
	}
	
	public long getSurvivalWarId() {
		return survivalWarId;
	}

	public void setSurvivalWarId(long survivalWarId) {
		this.survivalWarId = survivalWarId;
	}
	
	public long getNodeId() {
		return nodeId;
	}

	public void setNodeId(long nodeId) {
		this.nodeId = nodeId;
	}
    
    private void fillLegendWarParams(ViewMailPvp pvp) {
        PvpUser current = this.attackers.get(this.userId);
        if (current == null) {
            current = this.defenders.get(this.userId);
        }
        if (current == null)
            return;
        if (current.getLegendV1() > -1) {
            pvp.v1 = current.getLegendV1();
        }
        if (current.getLegendV3() >= 2) {
            if (current.getLegendV2() > -1) {
                pvp.v2 = current.getLegendV2();
            } else {
                pvp.v2 = 0;
            }
            pvp.v3 = current.getLegendV3();
            if (current.getLegendV4() > -1) {
                pvp.v4 = current.getLegendV4();
            } else {
                pvp.v4 = 0;
            }
        }
        if (current.getLegendV5() >= 2) {
            pvp.v5 = current.getLegendV5();
        }
        if (pvp.v1 != null && pvp.v1 == 0 && pvp.v3 == null) {
            pvp.v3 = 0;
        }
    }
    
    public static ViewLWMailPvp toLW(PvpMail mail) {
        ViewLWMailPvp view = new ViewLWMailPvp();
        view.id = mail.getId();
        view.userId = mail.getUserId();
        view.sender = mail.getSender();
        view.receiver = mail.getReceiver();
        view.mailType = mail.getMailType().id();
        view.sendTime = (int) mail.getSendTime();
        view.titleId = mail.getTitle();
        view.contentId = mail.getContent();
        view.reward = GameUtility.convertListToString(mail.reward);
        view.playBackId = mail.playBackId;
        view.serverId = mail.serverId;
        view.locX = mail.locX;
        view.locY = mail.locY;
        view.locUser = mail.locUser;
        view.locGid = mail.locGid;
        view.locLevel = mail.locLevel;
        view.locAllianceId = mail.locAllianceId;
        view.locAllianceFlag = mail.locAllianceFlag;
        view.locAllianceShortName = mail.locAllianceShortName;
        view.locAllianceFullName = mail.locAllianceFullName;
        view.curHp = mail.curHp;
        view.maxHp = mail.maxHp;
        view.burnTime = mail.burnTime;
        view.win = mail.win;
        view.totalRes = GameUtility.convertListToString(mail.totalRes);
        view.attackers = JSON.toJSONString(mail.attackers);
        view.defenders = JSON.toJSONString(mail.defenders);
        view.quickFight = mail.quickFight;
        view.guardianShow = mail.guardianShow;
        view.guardianXp = mail.guardianXp;
        view.guardianType = mail.guardianType;
        view.sos = mail.sos;
        view.petXp = mail.petXp;
        view.locPvpUser = JSON.toJSONString(mail.locPvpUser);
        view.legendReportId = mail.legendReportId;
        view.legendServer = mail.legendServer;
        view.legendWarId = mail.legendWarId;
        view.legendBattleServer = mail.legendBattleServer;
        view.legendTip = mail.legendTip;
        view.massacreCount = mail.massacreCount;
        
        view.heroWoundToSurvivedUsers = GameUtility.convertMapToLongList(mail.heroWoundToSurvivedUsers);
        
        view.valleyWarId = mail.valleyWarId;
        view.valleyWarName = mail.valleyWarName;
        
        view.tkWarId = mail.tkWarId;
        view.tkWarName = mail.tkWarName;
        view.royalWarId = mail.royalWarId;
        view.itemGid = mail.itemGid;
        
        view.survivalWarId = mail.survivalWarId;
        view.survivalNodeId = mail.nodeId;
        
        return view;
    }
    
    public static PvpMail fromLw(ViewLWMailPvp view) {
        PvpMail mail = new PvpMail();
        mail.id = view.id;
        mail.userId = view.userId;
        mail.sender = view.sender;
        mail.receiver = view.receiver;
        mail.mailType = IdEnum.get(MailType.class, view.mailType);
        mail.sendTime = view.sendTime;
        mail.titleId = view.titleId;
        mail.contentId = view.contentId;
        mail.reward = GameUtility.convertStringToList(view.reward, Integer.class);
        mail.playBackId = view.playBackId;
        mail.serverId = view.serverId;
        mail.locX = view.locX;
        mail.locY = view.locY;
        mail.locUser = view.locUser;
        mail.locGid = view.locGid;
        mail.locLevel = view.locLevel;
        mail.locAllianceId = view.locAllianceId;
        mail.locAllianceFlag = view.locAllianceFlag;
        mail.locAllianceShortName = view.locAllianceShortName;
        mail.locAllianceFullName = view.locAllianceFullName;
        mail.curHp = view.curHp;
        mail.maxHp = view.maxHp;
        mail.burnTime = view.burnTime;
        mail.win = view.win;
        mail.totalRes = GameUtility.convertStringToList(view.totalRes, Integer.class);
        mail.attackers = JSON.parseObject(view.attackers, new TypeReference<Map<Long, PvpUser>>() {
        });
        mail.defenders = JSON.parseObject(view.defenders, new TypeReference<Map<Long, PvpUser>>() {
        });
        mail.quickFight = view.quickFight;
        mail.guardianShow = view.guardianShow;
        mail.guardianXp = view.guardianXp;
        mail.guardianType = view.guardianType;
        mail.sos = view.sos;
        mail.petXp = view.petXp;
        mail.locPvpUser = JSON.parseObject(view.locPvpUser, new TypeReference<PvpUser>() {
        });
        mail.legendReportId = view.legendReportId;
        mail.legendServer = view.legendServer;
        mail.legendWarId = view.legendWarId;
        mail.legendBattleServer = view.legendBattleServer;
        mail.legendTip = view.legendTip;
        mail.massacreCount = view.massacreCount;
        
        mail.heroWoundToSurvivedUsers = GameUtility.convertListLongToLongMap(view.heroWoundToSurvivedUsers);
        
        mail.valleyWarId = view.valleyWarId;
        mail.valleyWarName = view.valleyWarName;
        
        mail.tkWarId = view.tkWarId;
        mail.tkWarName = view.tkWarName;
        mail.royalWarId = view.royalWarId;
        mail.itemGid = view.itemGid;
        
        mail.survivalWarId = view.survivalWarId;
        mail.nodeId = view.survivalNodeId;
        
        return mail;
    }

}
