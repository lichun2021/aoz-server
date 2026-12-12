package com.camelgames.survialwarserver.service;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.SurvivalWarActivityConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.SurvivalWarAirdropConf;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarAlliRewardConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarConfManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarConstantConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarLadderConfManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarNodeConfig;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSyncTerriScore;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRankAlliInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRankUserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalAlliInfo;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.rank.Ranking;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarSorter;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAct;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalActServer;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAlliInfo;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalServerConfig;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalUserInfo;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarAirdrop;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarAlliLadder;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarAllianceRecord;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagAlli;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagUser;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarInspire;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarUserLadder;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarUserRecord;
import com.camelgames.doomsdayserver.survivalwar.bean.gamedb.SurvivalActState;
import com.camelgames.doomsdayserver.survivalwar.view.ViewSWEnterData;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.survialwarserver.GameStorageManager;
import com.camelgames.survialwarserver.rpc.RequestContext;
import com.camelgames.survialwarserver.world.WorldSurvivalAlliance;
import com.camelgames.survialwarserver.world.WorldSurvivalAllianceManager;
import com.camelgames.survialwarserver.world.WorldSurvivalMessage;
import com.camelgames.survialwarserver.world.WorldSurvivalMessageManager;
import com.camelgames.survialwarserver.world.WorldSurvivalUser;
import com.camelgames.survialwarserver.world.WorldSurvivalUserManager;
import com.camelgames.survialwarserver.world.WorldSurvivalWar;
import com.camelgames.survialwarserver.world.WorldSurvivalWarManager;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class SurvivalService {

    public static SurvivalService instance;

    protected GameStorageManager storageManager;

    public SurvivalService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public SurvivalUserInfo findSurvivalUser(long userId) {
        if (userId <= UserInfo.SW_MONSTER) {
            SurvivalUserInfo user = new SurvivalUserInfo();
            user.setId(UserInfo.SW_MONSTER);
            return user;
        }
        return this.storageManager.get(SurvivalUserInfo.class, userId);
    }

    public List<SurvivalUserInfo> findSurvivalMemberList(long allianceId) {
        return this.storageManager.query(SurvivalUserInfo.class, allianceId);
    }

    public void createSurvivalWar(SurvivalWar war) {
        this.storageManager.create(war);
        WorldSurvivalWarManager.getInstance().refreshWar(war.getId());
    }

    public void updateSurvivalWar(SurvivalWar war) {
        this.storageManager.update(war);
        WorldSurvivalWarManager.getInstance().refreshWar(war.getId());
    }

    public SurvivalWar findSurvivalWar(long warId) {
        return this.storageManager.get(SurvivalWar.class, warId);
    }
    
    public SurvivalAct findSurvivalAct(long activityId) {
    	SurvivalAct act = this.storageManager.get(SurvivalAct.class, activityId);
        return act;
    }

    public void create(SurvivalAct act) {
        this.storageManager.create(act);
    }

    public void update(SurvivalAct act) {
        this.storageManager.update(act);
    }

    public void create(SurvivalActState survivalActState) {
        this.storageManager.create(survivalActState);
    }

    public void update(SurvivalActState survivalActState) {
        this.storageManager.update(survivalActState);
    }

    public SurvivalActState findSurvivalWarState(long activityId, int serverId) {
        List<SurvivalActState> states = this.storageManager.query(SurvivalActState.class, activityId);
        return states.stream().filter(s -> s.getServerId() == serverId).findFirst().orElse(null);
    }

    public void updateSurvivalUser(SurvivalUserInfo user) {
        if (user.isNpc()) {
            LoggerService.error("update npcuser", new RuntimeException());
            return;
        }
        LoggerService.debug("updateSurvivalUser user:{},power:{}",user.getId(),user.getPower());
        this.storageManager.update(user);
    }
    
    public int getUserEffectValue(long userId, TechEffectType effectType) {
        WorldSurvivalUser wu = WorldSurvivalUserManager.getInstance().getUserRead(userId);
        return wu != null && wu.getBuffs().containsKey(effectType.id()) ? wu.getBuffs().get(effectType.id()) : 0;
    }

    public void syncWar(SurvivalWar war) {
        WorldSurvivalWarManager.getInstance().refreshWar(war.getId());

        List<Long> alliBeforeScores = Lists.newArrayList();
        List<Long> alliScores = Lists.newArrayList();
        List<Long> warAlliIds = Lists.newArrayList();
        List<Long> alliOrders = Lists.newArrayList();
        List<Long> userOrders = Lists.newArrayList();
        List<Long> proLadderAlliances = Lists.newArrayList();
        List<SurvivalWarFlagAlli> flagAllis = SurvivalWarFlagService.instance.findFlagAlliListWithWarId(war.getId());
        SurvivalWarSorter.doAlliSort(flagAllis);
        Set<Integer> serverIds = Sets.newHashSet();
        for (SurvivalWarFlagAlli f : flagAllis) {
             serverIds.add(f.getServerId());
             warAlliIds.add(f.getAllianceId());
             alliScores.add(f.getAllianceId());
             alliBeforeScores.add(f.getAllianceId());
//             alliScores.add(f.getTotalTerrScore());传段位分不传领地积分
             SurvivalWarAlliLadder alliLadder = SurvivalLadderService.instance.findAlliLadder(f.getAllianceId(), f.getActivityId());
             if(alliLadder != null) {
            	 SurvivalWarAlliRewardConf rewardConf = ConfigManager.getInstance().getSurvivalWarAlliRewardConfMap().get(alliLadder.getLadderXp());
            	 if(rewardConf.getProt() == 1 && alliLadder.getBeforeLadderXp() == alliLadder.getLadderXp()) {
            		 proLadderAlliances.add(f.getAllianceId());
            	 }
            	 alliBeforeScores.add((long)alliLadder.getBeforeLadderXp());
            	 alliScores.add((long)alliLadder.getLadderXp());
             }else {
            	 alliBeforeScores.add(0l);
            	 alliScores.add(0l);
            	 LoggerService.error("RPCSWSync end allianceLadder is null allianceId:{}",f.getAllianceId());
			}
             alliOrders.add(f.getAllianceId());
        }
        Multimap<Integer, Long> userScores = ArrayListMultimap.create();
        
        List<Map> resultItems = this.storageManager.getMysqlStorageProvider().getDbTool().getList("select user_id,server_id, goal+inspire_score+item_score+airdrop_score as score from " + SurvivalWarFlagUser.EntryTableName
                + " where war_id=?  order by score desc ", new Object[] { war.getId() });
        for (Map row : resultItems) {
            long userId = ((Number) row.get("user_id")).longValue();
            int serverId = ((Number) row.get("server_id")).intValue();
            long score = ((Number) row.get("score")).longValue();//弹窗弹段位分
            userScores.put(serverId, userId);
            SurvivalWarUserLadder userLadder = SurvivalLadderService.instance.findUserLadder(userId, war.getActivityId());
            if(userLadder != null) {
            	if(score == 0) {
            		userScores.put(serverId, (long)userLadder.getLadderXp());
            	}else {
            		userScores.put(serverId, (long)userLadder.getBeforeLadderXp());
				}
            	userScores.put(serverId, (long)userLadder.getLadderXp());
            }else {
            	userScores.put(serverId, 0l);
            	userScores.put(serverId, 0l);
            	LoggerService.error("RPCSWSync end userLadder is null user:{}",userId);;
			}
            if(score > 0) {
            	userOrders.add(userId);
            }
        }

        LoggerService.debug("syncWar war:{},serverIds:{},alliOrders:{},userOrders:{}",war.getId(),serverIds,alliOrders,userOrders);
        for (int serverId : serverIds) {
            RPCSWSync.Response resp = new RPCSWSync.Response();
            resp.warId = war.getId();
            resp.startTime = war.getStartTime();
            resp.endTime = war.getEndTime();
            resp.warStatus = war.getWarStatus().id();
            resp.winAllianceId = war.getWinAllianceId();
            resp.battleServerId = war.getBattleServerId();
            resp.activityId = war.getActivityId();
            resp.warTime = war.getWarTime();
            resp.weekStart = war.getWeekStart();
            resp.warAlliIds = warAlliIds;
            resp.success = true;
            resp.sid = 0;
            resp.alliScores = alliScores;
            resp.alliBeforeScores = alliBeforeScores;
            resp.userScores = Lists.newArrayList(userScores.get(serverId));
            resp.alliOrders = alliOrders;
            resp.mapIdx = war.getMapIdx();
            resp.ladderProAlliances = proLadderAlliances;
            resp.userOrders = userOrders;
            WorldSurvivalMessage msg = new WorldSurvivalMessage(serverId, resp);
            WorldSurvivalMessageManager.instance.commitToSend(msg);
        }
    }

    public boolean isMinBattleServerId() {
        List<Integer> servers = this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + SurvivalServerConfig.EntryTableName + " where status=1",
                Integer.class);
        int min = GameUtility.min(servers);
        return min == ConstantConfig.server_id;
    }

    public RandomElementFactory<Integer> rdmBattleServerId() {
        List<Integer> servers = this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + SurvivalServerConfig.EntryTableName + " where status=1",
                Integer.class);
        RandomElementFactory<Integer> fac = new RandomElementFactory<Integer>();
        for (int serverId : servers) {
            fac.add(serverId, 1000);
        }
        return fac;
    }

//    public boolean hasNoTroop(long userId) {
//        return SurvivalTroopService.instance.getTroopInfoList(userId).size() == 0;
//    }

    public WorldSurvivalWar getCurrentWar(long userId) {
        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(userId);
        if (user.getJoinWarId() > 0) {
            return WorldSurvivalWarManager.getInstance().getWarRead(user.getJoinWarId());
        }
        return null;
    }

    public boolean needSync(long userId) {
        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(userId);
        return user != null && user.getJoinWarId() > 0;
    }

    public void createSurvivalAlli(SurvivalAlliInfo alli) {
        this.storageManager.create(alli);
    }

    public void createSurvivalUser(SurvivalUserInfo user) {
        this.storageManager.create(user);
    }

    public void updateAlliUserData(ViewSWEnterData enterData) {
        ViewSurvivalAlliInfo viewAlli = enterData.viewAlli;
        if (viewAlli != null) {
            SurvivalAlliInfo alli = SurvivalService.instance.findSurvivalAlli(viewAlli.id);
            if (alli == null) {
                alli = new SurvivalAlliInfo();
                alli.fillCommonData(viewAlli);
                createSurvivalAlli(alli);
            } else {
                alli.fillCommonData(viewAlli);
                updateSurvivalAlli(alli);
            }
            WorldSurvivalAllianceManager.getInstance().refreshAlliance(alli.getId());
        }


        ViewLegendUserInfo viewUser = enterData.viewUser;
        if (viewUser != null) {
            SurvivalUserInfo user = SurvivalService.instance.findSurvivalUser(viewUser.id);
            if (user == null) {
                user = new SurvivalUserInfo();
                user.fill(viewUser);
                createSurvivalUser(user);
            } else {
            	LoggerService.debug("updateAlliUserData user:{},power:{}",user.getId(),viewUser.power);
                user.fill(viewUser);
                updateSurvivalUser(user);
            }
        }
    }

    
    public void createSurvivalAct(SurvivalWarActivityConf actConf, List<Integer> serverIds) {
        SurvivalAct act = this.findSurvivalAct(actConf.getId());
        if (act == null) {
            // 初始化赛季的第一轮赛程
            act = new SurvivalAct();
            act.setActId(actConf.getId());
            act.setChooseTime(actConf.getBase().getBeginTime() * Time.Second);
            act.setPrepareTime(act.getChooseTime() + actConf.getDays1() * Time.Day);
            act.setFightTime(act.getPrepareTime() + actConf.getDays2() * Time.Day);
            act.setFightEndTime(act.getFightTime() + actConf.getDays3() * Time.Day);
            act.setEndviewTime(act.getFightEndTime() + actConf.getDays4() * Time.Day);
            act.setRound(1);
            act.setMaxRound(actConf.getRound());
            act.setSeason(actConf.getSeason());
            act.setActEndTime(act.getChooseTime() + (actConf.getDays1() + actConf.getDays2()+actConf.getDays3()+actConf.getDays4())* Time.Day *act.getMaxRound() );
            this.storageManager.create(act);
        }
        for (int serverId : serverIds) {
            SurvivalActServer svr = this.findSurvivalActServer(act.getActId(), serverId);
            if (svr == null) {
                svr = new SurvivalActServer();
                svr.setActId(act.getActId());
                svr.setServerId(serverId);
                this.storageManager.create(svr);
            }
            SurvivalActState state = findSurvivalWarState(act.getActId(), serverId);
            if (state == null) {
                state = new SurvivalActState();
                state.setActivityId(act.getActId());
                state.setServerId(serverId);
                create(state);
            }
        }
    }

    public SurvivalActServer findSurvivalActServer(long activityId, int serverId) {
        List<SurvivalActServer> list = this.storageManager.query(SurvivalActServer.class, activityId);
        for (SurvivalActServer l : list) {
            if (l.getServerId() == serverId) {
                return l;
            }
        }
        return null;
    }

    public List<SurvivalActServer> findAllActServers(long activityId){
    	List<SurvivalActServer> list = this.storageManager.query(SurvivalActServer.class, activityId);
    	return list;
    }
    
    public SurvivalAlliInfo findSurvivalAlli(long allianceId) {
        if (allianceId == AllianceInfo.NO_ALLIANCE)
            return null;
        return this.storageManager.get(SurvivalAlliInfo.class, allianceId);
    }
    
    public void updateSurvivalAlli(SurvivalAlliInfo alli) {
        this.storageManager.update(alli);
    }
    
    public int randomBattleServerId() {
        RandomElementFactory<Integer> factory = new RandomElementFactory<Integer>();
        List<Integer> servers = this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + SurvivalServerConfig.EntryTableName + " where status=1",
                Integer.class);
        for (Integer serverId : servers) {
            factory.add(serverId, 100);
        }
        return factory.isEmpty() ? 0 : factory.get();
    }
    
    public List<SurvivalUserInfo> findSurvivalMemberListInSql(long allianceId) {
        return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + SurvivalUserInfo.EntryTableName + " where alliance_id=" + allianceId, SurvivalUserInfo.class,
                new Object[] {});
    }
    
    
    public void createAirdrop(SurvivalWarAirdrop airdrop) {
        this.storageManager.create(airdrop);
    }

    public void updateAirdrop(SurvivalWarAirdrop airdrop) {
        this.storageManager.update(airdrop);
    }
    
    public List<SurvivalWarAirdrop> getAirdrops(long userId, long warId) {
    	List<SurvivalWarAirdrop> airdrops = this.storageManager.query(SurvivalWarAirdrop.class, userId);
    	List<SurvivalWarAirdrop> result = Lists.newArrayList();
    	for(SurvivalWarAirdrop airdrop : airdrops) {
    		if(airdrop.getWarId() == warId ) {
    			result.add(airdrop);
    		}
    	}
    	return result;
    }
    
    public SurvivalWarAirdrop getAirdrop(long userId, long warId, int gid, int level,int idx) {
    	List<SurvivalWarAirdrop> airdrops = getAirdrops(userId, warId);
    	for(SurvivalWarAirdrop airdrop : airdrops) {
    		if(airdrop.getGid() == gid && airdrop.getLevel() == level && airdrop.getIdx() == idx)
    			return airdrop;
    	}
    	return null;
    }
    
    public List<SurvivalWarAirdrop> initAirDrops(long userId, long warId, List<Integer> battleEffects) {
		LoggerService.debug("initAirDrops userId:{},warId:{},battleEffects{}",userId,warId,battleEffects);
		List<SurvivalWarAirdrop> airdrops = Lists.newArrayList();
		Map<Integer, List<SurvivalWarAirdropConf>> airdropMap = ConfigManager.getInstance().getSurvivalWarAirdropConfMap();
		
		Map<Integer, Integer> effectMap = GameUtility.convertIntListToMap(battleEffects);
		int midAttack = effectMap.get(TechEffectType.battleAttackMiddle.id()) != null?effectMap.get(TechEffectType.battleAttackMiddle.id()):0;
		int backAttack = effectMap.get(TechEffectType.battleAttackBack.id()) != null?effectMap.get(TechEffectType.battleAttackBack.id()):0;
		
		SurvivalWarConstantConf constantConf = ConfigManager.getInstance().getSurvivalWarConstantConf();
		int count = constantConf.getAirdropTime().size();
		for(int i = 1; i <= count; i++) {
			List<SurvivalWarAirdropConf> airdropConfs = airdropMap.get(i);
			List<SurvivalWarAirdropConf> confs = Lists.newArrayList();
	        confs.add(chooseConfig(airdropConfs, midAttack, backAttack, 1));
	        confs.add(chooseConfig(airdropConfs, midAttack, backAttack, 2));
            for (SurvivalWarAirdropConf airdropConf : confs) {
                SurvivalWarAirdrop airdrop = new SurvivalWarAirdrop();
                airdrop.setUserId(userId);
                airdrop.setWarId(warId);
                airdrop.setLevel(airdropConf.getLv());
                airdrop.setGid(airdropConf.getGid());
                airdrop.setIdx(i);
                airdrop.setEffect(airdropConf.getEffect());
                if (airdropConf.getPrice() > 0) {
                    airdrop.setOriginPrice(airdropConf.getPrice());
                    RandomElementFactory<Integer> fac = new RandomElementFactory<>();
                    for (int j = 0; j < airdropConf.getDiscount().size(); j += 2) {
                        fac.add(airdropConf.getDiscount().get(j), airdropConf.getDiscount().get(j+1));
                    }
                    int discount = fac.get();
                    airdrop.setDiscount(discount);
                    int price = (int)(airdropConf.getPrice() * discount * 0.01f);
                    airdrop.setPrice(price);

                }
                SurvivalService.instance.createAirdrop(airdrop);
                airdrops.add(airdrop);
            }
		}
		
		return airdrops;
	}
    
    private SurvivalWarAirdropConf chooseConfig(List<SurvivalWarAirdropConf> airdropConfs, int midAttack, int backAttack, int index) {
    	SurvivalWarAirdropConf chooseConf = null;
        for (SurvivalWarAirdropConf conf : airdropConfs) {
            if (conf.getIndex() != index) {
                continue;
            }
            if (conf.getGid() == GlobalType.survivalAirdropFreeGid.id()) {
                chooseConf = conf;
                break;
            } else if (conf.getGid() == GlobalType.survivalAirdropMidGid.id()) {
                if(midAttack > backAttack)
                    chooseConf = conf;
            } else if(conf.getGid() == GlobalType.survivalAirdropBackGid.id()){
                if(midAttack <= backAttack)
                    chooseConf = conf;
            }
        }
        return chooseConf;
    }

    public List<Long> findSurvivalMemberIdList(long allianceId) {
        return this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + SurvivalUserInfo.EntryTableName + " where alliance_id=" + allianceId,
                Long.class);
    }
    
    public int getMaxRallySoldierCount(long userId) {
        WorldSurvivalUser wu = WorldSurvivalUserManager.getInstance().getUserRead(userId);
        return wu == null ? 0 : wu.getMaxRallySolider();
    }
    
    public List<SurvivalWarInspire> findSurvivalWarInspire(long warId) {
        return this.storageManager.query(SurvivalWarInspire.class, warId);
    }
    
    public void create(SurvivalWarInspire inspire) {
        this.storageManager.create(inspire);
    }
    
    public void update(SurvivalWarInspire inspire) {
        this.storageManager.update(inspire);
    }
    
    public SurvivalWarInspire findSurvivalWarInspire(long warId, long allianceId) {
        List<SurvivalWarInspire> lst = findSurvivalWarInspire(warId);
        for (SurvivalWarInspire inspire : lst) {
            if (inspire.getAllianceId() == allianceId) {
                return inspire;
            }
        }
        return null;
    }
    
    public Map<Integer, Integer> getInspireEffects(long allianceId, long warId) {
        Map<Integer, Integer> effects = new HashMap<Integer, Integer>();
        SurvivalWarInspire inspire = SurvivalService.instance.findSurvivalWarInspire(warId, allianceId);
        if(inspire != null) {
        	int count = inspire.getInspireCount();
        	effects = SurvivalWarConfManager.getInstance().getInspireEffects(count);
        }
        return effects;
    }
    
    public List<Long> getUserScoreRanks(long warId) {
        List<Long> ret = Lists.newArrayList();
        List<Map> resultMap = this.storageManager.getMysqlStorageProvider().getDbTool().getList("select user_id, goal+inspire_score+item_score+airdrop_score as score from " + SurvivalWarFlagUser.EntryTableName
                + " where war_id=? and (goal+inspire_score+item_score+airdrop_score) > 0 order by score desc", new Object[] { warId });
        for (Map row : resultMap) {
            long user_id = ((Number) row.get("user_id")).longValue();
            ret.add(user_id);
        }
        return ret;
    }

    public void syncTerriScore(Map<Integer, RPCSWSyncTerriScore.Response> respMap) {
        for (Map.Entry<Integer, RPCSWSyncTerriScore.Response> resp : respMap.entrySet()) {
            RequestContext.addWorldMessage(new WorldSurvivalMessage(resp.getKey(), resp.getValue()));
        }
    }

    public ViewRankAlliInfo alliRank(WorldSurvivalWar war, long allianceId) {
        Ranking rank = war.getAlliRank();
        return toAlliRankView(rank, war.getActivityId(), allianceId, 100);
    }

    private ViewRankAlliInfo toAlliRankView(Ranking rank, long activityId, long allianceId, int limit) {
        ViewRankAlliInfo rankInfo = new ViewRankAlliInfo();
        if (rank == null) {
            return rankInfo;
        }
        List<RankUnit> units = rank.topN(limit);
        for (RankUnit unit : units) {
            // if (unit.getScore() <= 0) {
            //     break;
            // }
            ViewAlliance view = toAlliInfo(activityId, unit.getId(), unit.getScore(), unit.getIndex() + 1);
            if (view != null) {
                // score2是时间
                view.commonRankScore2 = unit.getScore2();
                rankInfo.ranks.add(view);
            }
            if (unit.getId() == allianceId) {
                rankInfo.info = view;
            }
        }
        Collections.sort(rankInfo.ranks, new Comparator<ViewAlliance>() {
            @Override
            public int compare(ViewAlliance v1, ViewAlliance v2) {
                if (!Objects.equals(v1.commnRankScore, v2.commnRankScore)) {
                    return Long.compare(v2.commnRankScore, v1.commnRankScore);
                } else if (!Objects.equals(v1.swLadderXp, v2.swLadderXp)) {
                    return Long.compare(v2.swLadderXp, v1.swLadderXp);
                } else {
                    return Long.compare(v1.commonRankScore2, v2.commonRankScore2);
                }
            }
        });
        return rankInfo;
    }

    private ViewAlliance toAlliInfo(long activityId, long allianceId, long score, int index) {
        WorldSurvivalAlliance alliance = WorldSurvivalAllianceManager.getInstance().getAllianceRead(allianceId);
        ViewAlliance view = null;
        if (alliance == null) {
            return view;
        }
        view = new ViewAlliance();
        view.id = alliance.getId();
        view.name = alliance.getName();
        view.shortName = alliance.getShortName();
        view.flag = alliance.getAllianceCustomFlagStr();
        view.power = alliance.getPower();
        view.serverId = alliance.getServerId();
        view.memberCount = alliance.getMemberCount();
        view.commnRankScore = score;
        view.commonRankIndex = index;
        SurvivalWarAlliLadder alliLadder = SurvivalLadderService.instance.findAlliLadder(allianceId, activityId);
        view.swLadderXp = alliLadder != null && alliLadder.getLadderXp() > 0 ? alliLadder.getLadderXp() : 1;
        return view;
    }

    public ViewRankUserInfo userRank(WorldSurvivalWar war, long userId) {
        return toUserRankView(war.getUserRank(), userId, 100);
    }

    private ViewRankUserInfo toUserRankView(Ranking rank, long userId, int limit) {
        ViewRankUserInfo rankInfo = new ViewRankUserInfo();
        if (rank == null) {
            return rankInfo;
        }
        List<RankUnit> units = rank.topN(limit);
        for (RankUnit unit : units) {
            if (unit.getScore() <= 0) {
                break;
            }
            ViewUserSimple view = toUserInfo(unit.getId(), unit.getScore(), unit.getIndex() + 1);
            if (view != null) {
                rankInfo.ranks.add(view);
            }
            if (unit.getId() == userId) {
                rankInfo.info = view;
            }
        }
        return rankInfo;
    }

    private ViewUserSimple toUserInfo(long userId, long score, int index) {
        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(userId);
        ViewUserSimple view = null;
        if (user == null) {
            return view;
        }
        view = new ViewUserSimple();
        view.id = user.getId();
        view.name = user.getName();
        view.icon = user.getSystemIcon();
        view.customIcon = user.getCustomIcon();
        view.iconBox = user.getIconBox();
        view.serverId = user.getServerId();
        view.allianceId = user.getAllianceId();
        if (user.hasAlliance()) {
            WorldSurvivalAlliance alliance = WorldSurvivalAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            if (alliance != null) {
                view.allianceId = alliance.getId();
                view.allianceFullName = alliance.getName();
                view.allianceShortName = alliance.getShortName();
            }
        }
        view.commnRankScore = score;
        view.commonRankIndex = index;
        return view;
    }
    
    public boolean hasNoTroop(long userId) {
        return SurvivalTroopService.instance.getTroopInfoList(userId).size() == 0;
    }
    
    public boolean isAllianceBaseNode(long nodeId) {
    	SurvivalWarNodeConfig nodeConfig = ConfigManager.getInstance().getSurvivalWarNodeConfigIdMap().get(nodeId);
    	return !nodeConfig.isCanAttack();
    }

    public void createAllianceRecord(WorldSurvivalWar war, SurvivalAct act, long allianceId, int rank, int ladderXP, long score) {
        SurvivalWarAllianceRecord record = new SurvivalWarAllianceRecord();
        record.setAllianceId(allianceId);
        record.setActivityId(act.getActId());
        record.setSeasonId(act.getSeason());
        record.setRoundId(act.getRound());
        record.setWarId(war.getId());
        record.setRank(rank);
        record.setStartTime(war.getStartTime());
        record.setLadderXP(ladderXP);
        record.setScore(score);
        this.storageManager.create(record);
    }

    public void createUserRecord(WorldSurvivalWar war, SurvivalAct act, long userId, long allianceId, int rank, int ladderXP, long score) {
        SurvivalWarUserRecord record = new SurvivalWarUserRecord();
        record.setUserId(userId);
        record.setAllianceId(allianceId);
        record.setSeasonId(act.getSeason());
        record.setRoundId(act.getRound());
        record.setWarId(war.getId());
        record.setRank(rank);
        record.setLadderXP(ladderXP);
        record.setScore(score);
        this.storageManager.create(record);
    }
}
