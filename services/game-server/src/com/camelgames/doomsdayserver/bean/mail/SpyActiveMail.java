package com.camelgames.doomsdayserver.bean.mail;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.annotation.JSONField;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.SpyResult;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.SkillType;
import com.camelgames.doomsdayserver.bean.AcademyTech;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.AcademyTechConf.AcademyTechLevelConf;
import com.camelgames.doomsdayserver.configs.AcademyTechConfManager;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.EquipConfManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.IntervalConfManager;
import com.camelgames.doomsdayserver.configs.UserTechConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.ZombieTechConf;
import com.camelgames.doomsdayserver.configs.ZombieTechConf.ZombieTechLevelConf;
import com.camelgames.doomsdayserver.messagepack.messages.TypeCount;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEquip;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFighter;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHero;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHeroActiveSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWMailSpyActive;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailBattleLocation;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailReinforceUser;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailSpyActive;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTitan;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ViewService;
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

@CacheAnnotation(prefix = "spy_a_m")
public class SpyActiveMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    private static TypeReference<Map<Long, ReinforceUser>> ReinforceUserType = new TypeReference<Map<Long, ReinforceUser>>() {
    };
    
    private static TypeReference<List<SpyHero>> heroListType = new TypeReference<List<SpyHero>>(){
    };
    
    private static TypeReference<List<SpyEquip>> equipListType = new TypeReference<List<SpyEquip>>(){
    };
    
    private static TypeReference<List<SpyTitan>> titanListType = new TypeReference<List<SpyTitan>>(){
    };

    private static TypeReference<List<SpyFighter>> fighterListType = new TypeReference<List<SpyFighter>>(){
    };

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.SpyActive);
    }

    public static transient String EntryTableName = "mail_spy_active";
    // -----------侦查目标城市信息
    private int level = AcademyTech.NOTOPEN;
    private SpyResult result = SpyResult.Success;
    private long targetId;
    private long nodeId; // 计算目标区域位置信息, 如x,y
    private int nodeGid; // 侦查目标区域类型信息，如城市,资源点等
    private int nodeLevel; // 侦查目标等级
    private Map<Integer, Long> totalRes = Maps.newHashMap();// 对方城市资源总存量，不包含未收取量
    private Map<Integer, Long> unchargeRes = Maps.newHashMap();// 对方城市资源未收取量
    private int wallMax; // 城防耐久度最高值
    private int wallCur; // 城防耐久度当前值
    private Map<Integer, Integer> solider = Maps.newHashMap(); // 对方城内自己的部队数量
    private Map<Integer, Integer> puppet = Maps.newHashMap(); // 对方城墙城防傀儡模糊数量
    private List<Integer> academyTech = Lists.newArrayList();// 对方具体科技加成
    private List<Integer> userTech = Lists.newArrayList();// 玩家科技加成
    private List<Integer> zombieTech = Lists.newArrayList();// 丧失科技加成
    private List<Integer> userEquip = Lists.newArrayList(); // 玩家的装备
    private List<Integer> userAllTech = Lists.newArrayList();//玩家所有科技
    private Map<Long, ReinforceUser> reinforceUser = Maps.newHashMap(); // 援军数据
    private List<Integer> pet = Lists.newArrayList();
    private List<Integer> petSkills = Lists.newArrayList();
    private List<Integer> badgeBuffs = Lists.newArrayList();
    private String petName = "";
    private PvpUser targetInfo;
    private List<SpyHero> heros = Lists.newArrayList();//玩家的英雄
    private List<SpyEquip> equips = Lists.newArrayList();//玩家的装备（带外设的）
    private List<SpyTitan> titans = Lists.newArrayList();//玩家泰坦
    private List<SpyFighter> fighters = Lists.newArrayList();//飞行单位
    private List<Integer> matrix = Lists.newArrayList(); // 矩阵 
    
    private List<Integer> defenceTowerTech = Lists.newArrayList();//防御塔等级 gid,level,gid,level
    
    private long legendReportId;
    private int legendServer;
    private long legendWarId;
    private int legendBattleServer;

    private int serverId;
    private int nodex = -1;
    private int nodey = -1;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.level = rs.getInt("level");
        this.result = IdEnum.get(SpyResult.class, rs.getInt("result"));

        this.targetId = rs.getLong("t_id");
        this.nodeId = rs.getLong("node_id");
        this.nodeGid = rs.getInt("node_gid");
        this.nodeLevel = rs.getInt("node_lvl");
        this.totalRes = GameUtility.parseTypeCountStringToMapIntLong(rs.getString("total_res"));
        this.unchargeRes = GameUtility.parseTypeCountStringToMapIntLong(rs.getString("uncharge_res"));
        this.wallMax = rs.getInt("w_max");
        this.wallCur = rs.getInt("w_cur");
        this.solider = GameUtility.parseTypeCountStringToMap(rs.getString("solider"));
        this.puppet = GameUtility.parseTypeCountStringToMap(rs.getString("puppet"));
        this.academyTech = GameUtility.convertStringToList(rs.getString("academy_tech"), Integer.class);
        this.userTech = GameUtility.convertStringToList(rs.getString("user_tech"), Integer.class);
        this.zombieTech = GameUtility.convertStringToList(rs.getString("zombie_tech"), Integer.class);
        this.userEquip = GameUtility.convertStringToList(rs.getString("user_equip"), Integer.class);
        this.userAllTech = GameUtility.convertStringToList(rs.getString("user_all_tech"), Integer.class);
        this.reinforceUser = JSON.parseObject(rs.getString("reinforce_user"), ReinforceUserType);
        this.pet = GameUtility.convertStringToList(rs.getString("pet"), Integer.class);
        this.petSkills = GameUtility.convertStringToList(rs.getString("pet_skills"), Integer.class);
        this.badgeBuffs = GameUtility.convertStringToList(rs.getString("badge_buffs"), Integer.class);
        this.petName = rs.getString("pet_name");
        this.heros = JSON.parseObject(rs.getString("heros"), heroListType);
        this.equips = JSON.parseObject(rs.getString("equips"), equipListType);
        this.titans = JSON.parseObject(rs.getString("titans"), titanListType);
        this.defenceTowerTech = GameUtility.convertStringToList(rs.getString("defence_tower_tech"), Integer.class);

        String targetStr = rs.getString("target_info");
        if (StringUtil.isNullOrTrimEmpty(targetStr)) {
            this.targetInfo = null;
        } else {
            this.targetInfo = JSON.parseObject(targetStr, new TypeReference<PvpUser>() {
            });
        }
        
        this.legendReportId = rs.getLong("legend_report_id");
        this.legendServer = rs.getInt("legend_server");
        this.legendWarId = rs.getLong("legend_war_id");
        this.legendBattleServer = rs.getInt("legend_battle_server");

        this.serverId = rs.getInt("server_id");
        this.nodex = rs.getInt("nodex");
        this.nodey = rs.getInt("nodey");
        this.matrix = GameUtility.convertStringToList(rs.getString("matrix"), Integer.class);
        this.fighters = JSON.parseObject(rs.getString("fighters"), fighterListType);
    }

    @JSONField(serialize = false, deserialize = false)
    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "level", "result", "t_id", "node_id", "node_gid", "node_lvl", "total_res",
                "uncharge_res", "w_max", "w_cur", "solider", "puppet", "academy_tech", "user_tech", "zombie_tech", "user_equip","user_all_tech", "reinforce_user", "pet", "pet_skills", "badge_buffs", "pet_name", "target_info","heros","equips", "defence_tower_tech",
                "legend_report_id", "legend_server", "legend_war_id", "legend_battle_server", "server_id", "nodex", "nodey", "titans", "matrix", "fighters"};
    }

    @JSONField(serialize = false, deserialize = false)
    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.level, this.result.id(), this.targetId, this.nodeId, this.nodeGid, this.nodeLevel, GameUtility.parseTypeCountMapToStringIntLong(this.totalRes), GameUtility.parseTypeCountMapToStringIntLong(
                        this.unchargeRes), this.wallMax, this.wallCur, GameUtility.parseTypeCountMapToString(this.solider), GameUtility.parseTypeCountMapToString(this.puppet), GameUtility
                                .convertListToString(this.academyTech), GameUtility.convertListToString(this.userTech),GameUtility.convertListToString(this.zombieTech), GameUtility.convertListToString(this.userEquip),GameUtility.convertListToString(this.userAllTech), JSON.toJSONString(
                                        this.reinforceUser), GameUtility.convertListToString(this.pet), GameUtility.convertListToString(this.petSkills), GameUtility.convertListToString(
                                                this.badgeBuffs),  this.petName, this.targetInfo == null ? ""
                                                : JSON.toJSONString(this.targetInfo) ,
                                                JSON.toJSONString(this.heros),
                                                JSON.toJSONString(this.equips),
                                                GameUtility.convertListToString(this.defenceTowerTech)
                                                , this.legendReportId, this.legendServer, this.legendWarId, this.legendBattleServer, this.serverId, this.nodex, this.nodey,JSON.toJSONString(this.titans)
                                                ,GameUtility.convertListToString(this.matrix), JSON.toJSONString(this.fighters) };
    }


	@Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getTargetId() {
        return targetId;
    }

    public void setTargetId(long targetId) {
        this.targetId = targetId;
    }

    public long getNodeId() {
        return nodeId;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    public int getNodeGid() {
        return nodeGid;
    }

    public void setNodeGid(int nodeGid) {
        this.nodeGid = nodeGid;
    }

    public int getNodeLevel() {
        return nodeLevel;
    }

    public void setNodeLevel(int nodeLevel) {
        this.nodeLevel = nodeLevel;
    }

    public Map<Integer, Long> getTotalRes() {
        return totalRes;
    }

    public void setTotalRes(Map<Integer, Long> totalRes) {
        this.totalRes = totalRes;
    }

    public Map<Integer, Long> getUnchargeRes() {
        return unchargeRes;
    }

    public void setUnchargeRes(Map<Integer, Long> unchargeRes) {
        this.unchargeRes = unchargeRes;
    }

    public int getWallMax() {
        return wallMax;
    }

    public void setWallMax(int wallMax) {
        this.wallMax = wallMax;
    }

    public int getWallCur() {
        return wallCur;
    }

    public void setWallCur(int wallCur) {
        this.wallCur = wallCur;
    }

    public Map<Integer, Integer> getPuppet() {
        return puppet;
    }

    public void setPuppet(Map<Integer, Integer> puppet) {
        this.puppet = puppet;
    }

    public List<Integer> getAcademyTech() {
        return academyTech;
    }

    public void setAcademyTech(List<Integer> academyTech) {
        this.academyTech = academyTech;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public SpyResult getResult() {
        return result;
    }

    public void setResult(SpyResult result) {
        this.result = result;
    }

    public List<Integer> getUserTech() {
        return userTech;
    }

    public void setUserTech(List<Integer> userTech) {
        this.userTech = userTech;
    }
    
    public List<Integer> getZombieTech() {
        return zombieTech;
    }

    public void setZombieTech(List<Integer> zombieTech) {
        this.zombieTech = zombieTech;
    }

    public List<Integer> getUserEquip() {
        return userEquip;
    }

    public void setUserEquip(List<Integer> userEquip) {
        this.userEquip = userEquip;
    }
    
    public List<Integer> getUserAllTech() {
        return userAllTech;
    }

    public void setUserAllTech(List<Integer> userAllTech) {
        this.userAllTech = userAllTech;
    }

    public Map<Long, ReinforceUser> getReinforceUser() {
        return reinforceUser;
    }

    public void setReinforceUser(Map<Long, ReinforceUser> reinforceUser) {
        this.reinforceUser = reinforceUser;
    }

    public Map<Integer, Integer> getSolider() {
        return solider;
    }

    public void setSolider(Map<Integer, Integer> solider) {
        this.solider = solider;
    }

    public List<Integer> getPet() {
        return pet;
    }

    public List<Integer> getPetSkills() {
        return petSkills;
    }

    public List<Integer> getBadgeBuffs() {
        return badgeBuffs;
    }

    public void setPet(List<Integer> pet) {
        this.pet = pet;
    }

    public void setPetSkills(List<Integer> petSkills) {
        this.petSkills = petSkills;
    }

    public void setBadgeBuffs(List<Integer> badgeBuffs) {
        this.badgeBuffs = badgeBuffs;
    }
    
    public List<SpyHero> getHeros() {
        return heros;
    }

    public void setHeros(List<SpyHero> heros) {
        this.heros = heros;
    }
    
    public List<SpyEquip> getEquips() {
        return equips;
    }

    public void setEquips(List<SpyEquip> equips) {
        this.equips = equips;
    }

    public List<Integer> getDefenceTowerTech() {
        return defenceTowerTech;
    }

    public void setDefenceTowerTech(List<Integer> defenceTowerTech) {
        this.defenceTowerTech = defenceTowerTech;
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

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public int getNodex() {
        return nodex;
    }

    public int getNodey() {
        return nodey;
    }

    public void setNodex(int nodex) {
        this.nodex = nodex;
    }

    public void setNodey(int nodey) {
        this.nodey = nodey;
    }
    
    public List<SpyTitan> getTitans() {
		return titans;
	}

	public void setTitans(List<SpyTitan> titans) {
		this.titans = titans;
	}
	
	public List<Integer> getMatrix() {
	    return matrix;
	}
	
	public void setMatrix(List<Integer> matrix) {
	    this.matrix = matrix;
	}

    public List<SpyFighter> getFighters() {
        return fighters;
    }

    public void setFighters(List<SpyFighter> fighters) {
        this.fighters = fighters;
    }

    /**
     * 侦查下发数据字段: ViewUserSimple;ViewAlliance;ViewMailBattleLocation
     * 
     * 玩家 有 无 有
     * 
     * 采集点 有 无 有
     * 
     * 联盟建筑 无 有 有
     */
    @JSONField(serialize = false, deserialize = false)
    @Override
    public MessageBase getExtData() {
        ViewMailSpyActive ext = new ViewMailSpyActive();

        if (this.result == SpyResult.Success) { // 注意侦查王城，守护塔(19级)，和侦查玩家(22级)效果一致
            if (GlobalType.mapKingdom.id() == this.nodeGid || GlobalType.mapKingdomTower.id() == this.nodeGid 
                    || GlobalType.mapViceCityYD.id() == this.nodeGid || GlobalType.mapViceCityHJ.id() == this.nodeGid ||
                    GlobalType.mapViceCityWS.id() == this.nodeGid) {
                ViewMailBattleLocation loc = new ViewMailBattleLocation();
                loc.gid = this.nodeGid;
                loc.serverId = this.serverId;
                if (this.nodex != -1 && this.nodey != -1) {
                    loc.x = this.nodex;
                    loc.y = this.nodey;
                } else {
                    loc.x = MapNode.idToX(this.nodeId);
                    loc.y = MapNode.idToY(this.nodeId);
                }
                loc.level = this.nodeLevel;
                ext.resourceLoc = loc;
                int level = this.level + 1;
                Map<Long, ViewMailReinforceUser> reinforceUserMap = Maps.newHashMap();
                if (level >= 15) { // 可以侦查到对方援军的领主名称领主等级
                    for (ReinforceUser temp : this.reinforceUser.values()) {
                        ViewMailReinforceUser view = this.getMailReinforceUserView(temp);
                        reinforceUserMap.put(temp.getUserId(), view);
                    }
                }

                int troopCount = 0;
                for (ReinforceUser temp : this.reinforceUser.values()) {
//                    for (int num : temp.getSoliders().values())
//                        troopCount += num;
                    troopCount += WarriorConfManager.getInstance().getWarriorPopulation(temp.getSoliders());
                }
                if (level >= 19) { // 可以侦查到对方援军的兵种类型和各自准确数量
                    for (ReinforceUser temp : this.reinforceUser.values()) {
                        ViewMailReinforceUser view = this.getMailReinforceUserView(temp);
                        view.soliders = GameUtility.convertMapToIntList(temp.getSoliders());
                        view.soliderTotalCount = WarriorConfManager.getInstance().getWarriorPopulation(temp.getSoliders());
//                        for (int num : temp.getSoliders().values()) {
//                            view.soliderTotalCount += num;
//                        }

                        fillReinforcePetBadge(level, temp, view);

                        reinforceUserMap.put(temp.getUserId(), view);
                    }
                    ext.troopTotalNum = troopCount;
                } else if (level >= 17) { // 可以侦察到对方援军的兵种类型和大致数量
                    for (ReinforceUser temp : this.reinforceUser.values()) {
                        ViewMailReinforceUser view = this.getMailReinforceUserView(temp);
                        view.soliderIntervals = IntervalConfManager.convertToTroopInterval(temp.getSoliders());
                        int soliderTotalNum = WarriorConfManager.getInstance().getWarriorPopulation(temp.getSoliders());;
//                        for (int num : temp.getSoliders().values()) {
//                            soliderTotalNum += num;
//                        }
                        view.soliderTotalCountInterval = IntervalConfManager.toTroopInterval(soliderTotalNum);
                        reinforceUserMap.put(temp.getUserId(), view);
                    }
                    if (troopCount > 0)
                        ext.troopCount = IntervalConfManager.toTroopInterval(troopCount);
                } else if (level >= 13) { // 可侦查对方援军的大致数量
                    if (troopCount > 0)
                        ext.troopCount = IntervalConfManager.toTroopInterval(troopCount);
                }

                if (reinforceUserMap.size() > 0) {
                    ext.troopUser = Lists.newArrayList(reinforceUserMap.values());
                }

                ext.spySuccess = true;
            } else {
                ViewMailBattleLocation loc = new ViewMailBattleLocation();
                loc.gid = this.nodeGid;
                loc.serverId = this.serverId;
                if (this.nodex != -1 && this.nodey != -1) {
                    loc.x = this.nodex;
                    loc.y = this.nodey;
                } else{
                    loc.x = MapNode.idToX(this.nodeId);
                    loc.y = MapNode.idToY(this.nodeId);
                }
               
                loc.level = this.nodeLevel;

                if (GlobalType.isAllianceBuilding(this.nodeGid)) {
                    ext.alliance = getTargetAllianceInfo();
                } else if (GlobalType.cityMajorCity.id() == this.nodeGid || GlobalType.mapCity.id() == this.nodeGid || GlobalType.isNormalResourceNode(this.nodeGid) || GlobalType.isSuperResourceNode(
                        this.nodeGid) || GlobalType.isTreasureMine(this.nodeGid)) {
                    ext.target = getTargerUserInfo();
                    loc.belongUser = this.targetId;
                }

                ext.resourceLoc = loc;

                int level = this.level + 1; // 注意此处level+1

                if (level >= 3) { // 可侦察对方城内资源具体数量和未收取数量
                    if (GlobalType.cityMajorCity.id() == this.nodeGid || GlobalType.mapCity.id() == this.nodeGid) {
                    	for (Entry<Integer, Long> ent : this.totalRes.entrySet()) {
                            if (ext.totalRes == null) {
                                ext.totalRes = Lists.newArrayList();
                            }
                            ext.totalRes.add(ent.getKey().longValue());
                            ext.totalRes.add(ent.getValue());
                        }
                        for (Entry<Integer, Long> ent : this.unchargeRes.entrySet()) {
                            if (ext.unchargeRes == null) {
                                ext.unchargeRes = Lists.newArrayList();
                            }
                            ext.unchargeRes.add(ent.getKey().longValue());
                            ext.unchargeRes.add(ent.getValue());
                        }
                    }
                }

                // 客户端关于城墙血量的处理方式，>=0就显示，<0不显示
                ext.wallMax = -1;
                ext.wallCur = -1;
                if (GlobalType.isAllianceBuilding(this.nodeGid) || GlobalType.cityMajorCity.id() == this.nodeGid || GlobalType.mapCity.id() == this.nodeGid) {
                    if (level >= 16) { // 可侦察到对方城墙耐久和当前耐久
                        ext.wallMax = this.wallMax;
                        ext.wallCur = this.wallCur;
                    }
                }

                int soliderPopCount = WarriorConfManager.getInstance().getWarriorPopulation(solider);
                if (this.solider.size() > 0) {
                    if (level >= 19) { // 可以侦察到对方参与防守部队的类型和各自准确数量
                        ext.solider = GameUtility.convertMapToIntList(this.solider);
                        ext.soliderCount = soliderPopCount;
                    } else if (level >= 12) { // 可侦查对方防守部队兵种类型和大致数量
                        ext.soliderInterval = IntervalConfManager.convertToTroopInterval(this.solider);
                        ext.soliderCount = IntervalConfManager.toTroopInterval(soliderPopCount);
                    } else if (level >= 8) { // 可以侦察到对方防守部队的大致总数
                        ext.soliderCount = IntervalConfManager.toTroopInterval(soliderPopCount);
                    }
                }

                Map<Long, ViewMailReinforceUser> reinforceUserMap = Maps.newHashMap();
                if (level >= 15) { // 可以侦查到对方援军的领主名称领主等级
                    for (ReinforceUser temp : this.reinforceUser.values()) {
                        ViewMailReinforceUser view = this.getMailReinforceUserView(temp);
                        reinforceUserMap.put(temp.getUserId(), view);
                    }
                }

                int troopCount = 0;
                for (ReinforceUser temp : this.reinforceUser.values()) {
                    troopCount += WarriorConfManager.getInstance().getWarriorPopulation(temp.getSoliders());
                }

                if (level >= 22) { // 可以侦查到对方援军的兵种类型和各自准确数量
                    for (ReinforceUser temp : this.reinforceUser.values()) {
                        ViewMailReinforceUser view = this.getMailReinforceUserView(temp);
                        view.soliders = GameUtility.convertMapToIntList(temp.getSoliders());
                        view.soliderTotalCount = WarriorConfManager.getInstance().getWarriorPopulation(temp.getSoliders());
                        fillReinforcePetBadge(level, temp, view);

                        reinforceUserMap.put(temp.getUserId(), view);
                    }
                    ext.troopTotalNum = troopCount;
                } else if (level >= 17) { // 可以侦察到对方援军的兵种类型和大致数量
                    for (ReinforceUser temp : this.reinforceUser.values()) {
                        ViewMailReinforceUser view = this.getMailReinforceUserView(temp);
                        view.soliderIntervals = IntervalConfManager.convertToTroopInterval(temp.getSoliders());

                        int soliderTotalNum = WarriorConfManager.getInstance().getWarriorPopulation(temp.getSoliders());
                        view.soliderTotalCountInterval = IntervalConfManager.toTroopInterval(soliderTotalNum);
                        reinforceUserMap.put(temp.getUserId(), view);
                    }
                    if (troopCount > 0)
                        ext.troopCount = IntervalConfManager.toTroopInterval(troopCount);
                } else if (level >= 13) { // 可侦查对方援军的大致数量
                    if (troopCount > 0)
                        ext.troopCount = IntervalConfManager.toTroopInterval(troopCount);
                }

                if (reinforceUserMap.size() > 0) {
                    ext.troopUser = Lists.newArrayList(reinforceUserMap.values());
                }

                if (this.puppet.size() > 0) {
                    if (level >= 20) { // 可侦察到对方城内驻防的城防傀儡的具体数量
                        ext.defence = GameUtility.convertMapToIntList(this.puppet);
                    } else if (level >= 10) { // 可侦察到对方城内驻防的城防傀儡的模糊数量
                        ext.defenceInterval = IntervalConfManager.convertToTroopInterval(this.puppet);
                    }
                }

                if (level >= 26) { // 可以侦察到对方的学院科技
                	ext.totalTechs = this.userAllTech;
                }
                
                if(level >= 25){//可以侦察到对方的装备效果
                    if(this.userEquip.size() != 0) {
                        ext.userEquips = this.userEquip;
                    }
                }

//                if (level >= 30) { // 可以侦察到对方的装备效果和角色科技
//                    List<Integer> allTechList = SpyActiveMail.getTotalTechEffectList(this.userAllTech);
//                    ext.totalTechs = allTechList;
//                }
                if(level >= 29){
                    List<ViewHero> viewHeros = Lists.newArrayList();
                    for(SpyHero spyHero : this.heros){
                        ViewHero viewHero = this.getViewHero(spyHero);
                        if(level < 32){
                            viewHero.activeSkill = null;
                        }
                        viewHeros.add(viewHero);
                    }
                    ext.heros = viewHeros;
                }
                
                if(level >= 18) {
                	List<ViewTitan> viewTitans = Lists.newArrayList();
                	if(this.titans != null) {
                		for(SpyTitan spyTitan : this.titans) {
                    		ViewTitan viewTitan = this.getViewTitan(spyTitan);
                    		viewTitans.add(viewTitan);
                    	}
                	}
                	ext.titans = viewTitans;
                }
                
                if(level >= 34){
                    List<ViewEquip> viewEquips = Lists.newArrayList();
                    for(SpyEquip spyEquip : this.equips){
                        ViewEquip viewEquip = this.getViewEquip(spyEquip);
                        viewEquips.add(viewEquip);
                    }
                    ext.equipsWithDiamond = viewEquips;
                    ext.matrix = this.matrix;
                }

                if(level >= 23) {
                    List<ViewFighter> viewFighters = Lists.newArrayList();
                    if(this.fighters != null) {
                        for(SpyFighter spyFighter : this.fighters) {
                            ViewFighter viewFighter = this.getViewFighter(spyFighter);
                            viewFighters.add(viewFighter);
                        }
                    }
                    ext.fighters = viewFighters;
                }
                
                if(level >= 10){
                    ext.defenceTowerTech = this.defenceTowerTech;
                }

                ext.spySuccess = true;
            }

            if (level >= 22 && this.pet.size() > 0) {
                ext.pet = this.pet;
                ext.petName = this.petName;
            }

            if (level >= 32 && this.badgeBuffs.size() > 0) {
                ext.badgeBuffs = this.badgeBuffs;
            }

            if (level >= 34 && this.petSkills.size() > 0) {
                ext.petSkills = this.petSkills;
            }

        } else {
            ViewMailBattleLocation loc = new ViewMailBattleLocation();
            loc.gid = this.nodeGid;
            loc.gid = this.serverId;
            loc.x = MapNode.idToX(this.nodeId);
            loc.y = MapNode.idToY(this.nodeId);
            loc.level = this.nodeLevel;

            if (GlobalType.isAllianceBuilding(this.nodeGid)) {
                ext.alliance = getTargetAllianceInfo();
            } else if (GlobalType.cityMajorCity.id() == this.nodeGid || GlobalType.mapCity.id() == this.nodeGid || GlobalType.isNormalResourceNode(this.nodeGid) || GlobalType.isSuperResourceNode(
                    this.nodeGid) || GlobalType.isTreasureMine(this.nodeGid)) {
                if (this.targetId != UserInfo.ADMIN_USER && this.targetId != UserInfo.NO_USER) {
                    ext.target = getTargerUserInfo();
                    loc.belongUser = this.targetId;
                }
            }

            ext.resourceLoc = loc;

            ext.spySuccess = false;
            ext.failedReason = this.result.id();
        }

        ext.activeSpyLvl = this.level;

        return ext;
    }

    private ViewHero getViewHero(SpyHero spyHero) {
        ViewHero viewHero = new ViewHero();
        viewHero.gid = spyHero.gid;
        viewHero.level = spyHero.level;
        viewHero.star = spyHero.star;
        viewHero.starStage = spyHero.starStage;
        viewHero.xp = spyHero.xp;
        viewHero.basicSkill = spyHero.basicSkill;
        viewHero.skillList = spyHero.skillList;
        if(spyHero.activeSkillGid != null && spyHero.activeSkillGid > 0){
            ViewHeroActiveSkill activeSkill = new ViewHeroActiveSkill();
            activeSkill.gid = spyHero.activeSkillGid;
            activeSkill.level = spyHero.activeSkillLv;
            
            viewHero.activeSkill = activeSkill;
        }
        viewHero.skinGid = spyHero.skinGid;
        return viewHero;
    }
    
    private ViewEquip getViewEquip(SpyEquip spyEquip) {
        ViewEquip viewEquip = new ViewEquip();
        viewEquip.gid = spyEquip.gid;
        viewEquip.rank = spyEquip.level;
        viewEquip.diamonds = spyEquip.diamondList;
        return viewEquip;
    }
    
    private ViewTitan getViewTitan(SpyTitan spyTitan) {
        ViewTitan viewTitan = new ViewTitan();
        viewTitan.gid = spyTitan.gid;
        viewTitan.type = spyTitan.type;
        viewTitan.advanceLevel = spyTitan.advanceLv;
        return viewTitan;
    }

    private ViewFighter getViewFighter(SpyFighter spyFighter) {
        ViewFighter viewFighter = new ViewFighter();
        viewFighter.gid = spyFighter.gid;
        viewFighter.level = spyFighter.level;
        viewFighter.advance = spyFighter.advance;
        viewFighter.skinGid = spyFighter.skinGid;
        return viewFighter;
    }

    /**
     * 科技GID,Level
     */
    public static List<Integer> getAcademyTechEffectList(List<Integer> list) {
        Map<Integer, Integer> techMap = Maps.newHashMap();
        for (int index = 0; index < list.size(); index += 2) {
            int techGid = list.get(index);
            if (SkillType.isSkill(techGid)) {
                continue;
            }
            int techLvl = list.get(index + 1);
            AcademyTechLevelConf levelConf = AcademyTechConfManager.getInstance().getAcademyTechLevelConf(techGid, techLvl);
            if (levelConf != null && levelConf.hasEffect()) {
                int effectGid = levelConf.getEffect().type;
                int effectValue = techMap.containsKey(effectGid) ? techMap.get(effectGid) + levelConf.getEffect().count : levelConf.getEffect().count;
                techMap.put(effectGid, effectValue);
            }
        }
        return GameUtility.convertMapToIntList(techMap);
    }
    
    /**
     * 科技GID,Level
     */
    public static List<Integer> getTotalTechEffectList(List<Integer> list) {
        Map<Integer, Integer> techMap = Maps.newHashMap();
        for (int index = 0; index < list.size(); index += 2) {
            int effectGid = list.get(index);
            int effectValue = list.get(index + 1);
            effectValue = techMap.containsKey(effectGid) ? techMap.get(effectGid) + effectValue : effectValue;
            techMap.put(effectGid, effectValue);
        }
        return GameUtility.convertMapToIntList(techMap);
    }

    /**
     * 科技GID,Level
     */
    public static List<Integer> getUserTechEffectList(List<Integer> list) {
        Map<Integer, Integer> techMap = Maps.newHashMap();
        for (int index = 0; index < list.size(); index += 2) {
            int techGid = list.get(index);
            if (SkillType.isSkill(techGid)) {
                continue;
            }
            int techLvl = list.get(index + 1);
            TypeCount tc = EquipConfManager.getInstance().getTypeCountByTech(techGid, techLvl);
            if (tc != null) {
                int effectGid = tc.type;
                int effectValue = techMap.containsKey(effectGid) ? techMap.get(effectGid) + tc.count : tc.count;
                techMap.put(effectGid, effectValue);
            }
        }
        return GameUtility.convertMapToIntList(techMap);
    }
    
    /**
     * 科技GID,Level
     */
    public static List<Integer> getUserZombieEffectList(List<Integer> list) {
        Map<Integer, Integer> techMap = Maps.newHashMap();
        for (int index = 0; index < list.size(); index += 2) {
            int techGid = list.get(index);
            int techLvl = list.get(index + 1);
            TypeCount tc = getTypeCountByZombieTech(techGid, techLvl);
            if (tc != null) {
                int effectGid = tc.type;
                int effectValue = techMap.containsKey(effectGid) ? techMap.get(effectGid) + tc.count : tc.count;
                techMap.put(effectGid, effectValue);
            }
        }
        return GameUtility.convertMapToIntList(techMap);
    }
    
    public static TypeCount getTypeCountByZombieTech(int gid, int lvl) {
        ZombieTechConf conf = ConfigManager.getInstance().getZombieTechConfMap().get(gid);
        if (conf != null) {
            for (ZombieTechLevelConf lvlConf : conf.getLevelConfs()) {
                if (lvl == lvlConf.getLevel()) {
                    return lvlConf.getTypeCount();
                }
            }
        } else {
            LoggerService.debug("gid :" + gid + " lvl:" + lvl);
        }
        return null;
    }
    
    @Override
    public boolean isValid() {
        if (this.nodeGid == 0)
            return false;

        if (this.result == SpyResult.Success) {
            if (GlobalType.isAllianceBuilding(this.nodeGid)) {
                if (this.targetInfo != null) {
                    return true;
                }
                if (!WorldAllianceManager.getInstance().hasAlliance(this.targetId)) {
                    return false;
                }
                WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(this.targetId);
                return worldAlliance != null;
            } else if (GlobalType.cityMajorCity.id() == this.nodeGid || GlobalType.mapCity.id() == this.nodeGid || GlobalType.isNormalResourceNode(this.nodeGid) || GlobalType.isSuperResourceNode(
                    this.nodeGid) || GlobalType.isTreasureMine(this.nodeGid)) {
                if (this.targetInfo != null) {
                    return true;
                }
                WorldUser worldUser = WorldUserManager.getInstance().getUserRead(this.targetId);
                return worldUser != null;
            }
        }
        return true;
    }

    public ViewMailReinforceUser getMailReinforceUserView(ReinforceUser user) {
        ViewMailReinforceUser view = new ViewMailReinforceUser();
        view.name = user.getName();
        view.id = user.getUserId();
        view.customIcon = user.getCustomIcon();
        view.icon = user.getSystemIcon();
        view.level = user.getLevel();
        if (user.getFullData() == 1) {
            view.cityLevel = user.getCityLevel();
        } else {
            view.cityLevel = CityService.instance.getCityLevel(user.getUserId());
        }
        return view;
    }

    private void fillReinforcePetBadge(int level, ReinforceUser user, ViewMailReinforceUser view) {
        if (level >= 25) {
            if (user.getPet().size() > 0) {
                view.pet = user.getPet();
                view.petName = user.getPetName();
            }
            if (user.getPetSkills().size() > 0)
                view.petSkills = user.getPetSkills();
        }
    }

    public String getPetName() {
        return petName;
    }

    public void setPetName(String petName) {
        this.petName = petName;
    }

    public PvpUser getTargetInfo() {
        return targetInfo;
    }

    public void setTargetInfo(PvpUser targetInfo) {
        this.targetInfo = targetInfo;
    }

    private ViewUserSimple getTargerUserInfo() {
        ViewUserSimple target = null;
        if (this.targetInfo != null) {
            target = new ViewUserSimple();
            target.id = this.targetInfo.getUserId();
            target.name = this.targetInfo.getUserName();
            target.customIcon = this.targetInfo.getUserCusIcon();
            target.icon = this.targetInfo.getUserSysIcon();
            target.iconBox = this.targetInfo.getIconBox();
            if (this.targetInfo.getAllianceId() > 0) {
                target.allianceId = this.targetInfo.getAllianceId();
                target.allianceFullName = this.targetInfo.getAllianceFullName();
                target.allianceShortName = this.targetInfo.getAllianceShortName();
                target.allianceFlag = this.targetInfo.getAllianceFlag();
            } else {
                target.allianceId = 0l;
            }
        } else {
            target = ViewService.instance.createMailUserInfoView(this.targetId);
        }
        return target;
    }

    private ViewAlliance getTargetAllianceInfo() {
        ViewAlliance alliance = new ViewAlliance();
        if (this.targetInfo != null) {
            alliance = new ViewAlliance();
            alliance.id = this.targetInfo.getAllianceId();
            alliance.shortName = this.targetInfo.getAllianceShortName();
            alliance.name = this.targetInfo.getAllianceFullName();
            alliance.flag = this.targetInfo.getAllianceFlag();
        } else {
            WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(this.targetId);
            alliance = ViewService.instance.createAllianceSimplestView(worldAlliance);
        }
        return alliance;
    }

    
    public static ViewLWMailSpyActive toLW(SpyActiveMail mail) {
        ViewLWMailSpyActive view = new ViewLWMailSpyActive();
        view.id = mail.getId();
        view.userId = mail.getUserId();
        view.sender = mail.getSender();
        view.receiver = mail.getReceiver();
        view.mailType = mail.getMailType().id();
        view.sendTime = (int) mail.getSendTime();
        view.titleId = mail.getTitle();
        view.contentId = mail.getContent();
        view.reward = GameUtility.convertListToString(mail.reward);
        view.level = mail.level;
        view.result = mail.result.id();
        view.targetId = mail.targetId;
        view.nodeId = mail.nodeId;
        view.nodeGid = mail.nodeGid;
        view.nodeLevel = mail.nodeLevel;
        view.totalRes = GameUtility.parseTypeCountMapToStringIntLong(mail.totalRes);
        view.unchargeRes = GameUtility.parseTypeCountMapToStringIntLong(mail.unchargeRes);
        view.wallMax = mail.wallMax;
        view.wallCur = mail.wallCur;
        view.solider = GameUtility.convertIntMapToStr(mail.solider);
        view.puppet = GameUtility.convertIntMapToStr(mail.puppet);
        view.academyTech = GameUtility.convertListToString(mail.academyTech);
        view.userTech = GameUtility.convertListToString(mail.userTech);
        view.userEquip = GameUtility.convertListToString(mail.userEquip);
        view.reinforceUser = JSON.toJSONString(mail.reinforceUser);
        view.badgeBuffs = GameUtility.convertListToString(mail.badgeBuffs);
        view.targetInfo = JSON.toJSONString(mail.targetInfo);
        view.legendReportId = mail.legendReportId;
        view.legendServer = mail.legendServer;
        view.legendWarId = mail.legendWarId;
        view.legendBattleServer = mail.legendBattleServer;
        view.serverId = mail.serverId;
        view.nodex = mail.nodex;
        view.nodey = mail.nodey;
        view.heros = JSON.toJSONString(mail.heros);
        view.equips = JSON.toJSONString(mail.equips);
        view.titans = JSON.toJSONString(mail.titans);
        view.matrix = GameUtility.convertListToString(mail.matrix);
        view.fighters = JSON.toJSONString(mail.fighters);
        return view;
    }

    public static SpyActiveMail fromLw(ViewLWMailSpyActive view) {
        SpyActiveMail mail = new SpyActiveMail();
        mail.id = view.id;
        mail.userId = view.userId;
        mail.sender = view.sender;
        mail.receiver = view.receiver;
        mail.mailType = IdEnum.get(MailType.class, view.mailType);
        mail.sendTime = view.sendTime;
        mail.titleId = view.titleId;
        mail.contentId = view.contentId;
        mail.reward = GameUtility.convertStringToList(view.reward, Integer.class);
        mail.level = view.level;
        mail.result = IdEnum.get(SpyResult.class, view.result);
        mail.targetId = view.targetId;
        mail.nodeId = view.nodeId;
        mail.nodeGid = view.nodeGid;
        mail.nodeLevel = view.nodeLevel;
        mail.totalRes = GameUtility.parseTypeCountStringToMapIntLong(view.totalRes);
        mail.unchargeRes = GameUtility.parseTypeCountStringToMapIntLong(view.unchargeRes);
        mail.wallMax = view.wallMax;
        mail.wallCur = view.wallCur;
        mail.solider = GameUtility.convertListStringToMap(view.solider);
        mail.puppet = GameUtility.convertListStringToMap(view.puppet);
        mail.academyTech = GameUtility.convertStringToList(view.academyTech, Integer.class);
        mail.userTech = GameUtility.convertStringToList(view.userTech, Integer.class);
        mail.userEquip = GameUtility.convertStringToList(view.userEquip, Integer.class);
        mail.reinforceUser = JSON.parseObject(view.reinforceUser, new TypeReference<Map<Long, ReinforceUser>>() {
        });

        mail.pet = GameUtility.convertStringToList(view.pet, Integer.class);
        mail.badgeBuffs = GameUtility.convertStringToList(view.badgeBuffs, Integer.class);
        mail.targetInfo = JSON.parseObject(view.targetInfo, new TypeReference<PvpUser>() {
        });
        mail.legendReportId = view.legendReportId;
        mail.legendServer = view.legendServer;
        mail.legendWarId = view.legendWarId;
        mail.legendBattleServer = view.legendBattleServer;
        mail.serverId = view.serverId;
        mail.nodex = view.nodex;
        mail.nodey = view.nodey;
        
        mail.heros = JSON.parseObject(view.heros, heroListType);
        mail.equips = JSON.parseObject(view.equips, equipListType);
        mail.titans = JSON.parseObject(view.titans, titanListType);
        mail.matrix = GameUtility.convertStringToList(view.matrix, Integer.class);
        mail.fighters = JSON.parseObject(view.fighters, fighterListType);
        return mail;
    }
    
    public static int getUserTechCount(List<Integer> userTechList, int type) {
        int userTechCount = 0;
        for (int idx = 0; idx < userTechList.size(); idx += 2) {
            int techGid = userTechList.get(idx);
            int techLvl = userTechList.get(idx + 1) + 1;
            UserTechConf lvlConf = ConfigManager.getInstance().getUserTechConfMap().get(techGid);
            if (lvlConf.getTechType() == type) {
                userTechCount += techLvl;
            }
        }
        return userTechCount;
    }
}
