package com.camelgames.survialwarserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.SurvivalTaskStatus;
import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarConfManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarConstantConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarStageRewardConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWTicker;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalAlliInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar.ViewSurvivalWarGoal;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarTimeManager;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAct;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAlliInfo;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalUserInfo;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagAct;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagAlli;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagTask;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagUser;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.survialwarserver.GameStorageManager;
import com.camelgames.survialwarserver.bean.SurvivalWarNodeBase;
import com.camelgames.survialwarserver.bean.SurvivalWarTroop;
import com.camelgames.survialwarserver.service.battle.SurvivalBattleResult;
import com.camelgames.survialwarserver.world.WorldSurvivalAlliance;
import com.camelgames.survialwarserver.world.WorldSurvivalAllianceManager;
import com.camelgames.survialwarserver.world.WorldSurvivalMessage;
import com.camelgames.survialwarserver.world.WorldSurvivalMessageManager;
import com.camelgames.survialwarserver.world.WorldSurvivalUser;
import com.camelgames.survialwarserver.world.WorldSurvivalUserManager;
import com.camelgames.survialwarserver.world.WorldSurvivalWar;
import com.camelgames.survialwarserver.world.WorldSurvivalWarManager;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class SurvivalWarFlagService {

    public static SurvivalWarFlagService instance;

    protected GameStorageManager storageManager;

    public SurvivalWarFlagService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(SurvivalWarFlagAlli flag) {
        this.storageManager.create(flag);
    }

    public void create(SurvivalWarFlagUser flag) {
        this.storageManager.create(flag);
    }

    public void update(SurvivalWarFlagAlli flag) {
        this.storageManager.update(flag);
        refreshGroupScore(flag);
    }

    public void update(SurvivalWarFlagUser flag) {
        this.storageManager.update(flag);
    }

    public List<SurvivalWarFlagAlli> findFlagAlliList(long allianceId) {
        return this.storageManager.query(SurvivalWarFlagAlli.class, allianceId);
    }

    public List<SurvivalWarFlagAlli> findFlagAlliListWithWarId(long warId) {
        return this.storageManager.getMysqlStorageProvider().getDbTool().findBy(SurvivalWarFlagAlli.class, new String[] { "war_id" }, new Object[] { warId });
    }

    public void updateFlagAlliWithDBTool(SurvivalWarFlagAlli alli) {
        this.storageManager.getMysqlStorageProvider().getDbTool().update(alli);
    }

    public SurvivalWarFlagAlli findFlagAlli(long allianceId, long warId) {
        return this.findFlagAlliList(allianceId).stream()
                .filter(alli -> alli.getWarId() == warId)
                .findFirst().orElse(null);
    }

    public List<SurvivalWarFlagUser> findFlagUserList(long userId) {
        return this.storageManager.query(SurvivalWarFlagUser.class, userId);
    }

    public SurvivalWarFlagUser findFlagUser(long userId, long warId) {
        return findFlagUserList(userId).stream()
                .filter(user -> user.getWarId() == warId)
                .findFirst().orElse(null);
    }

    public List<SurvivalWarFlagUser> findFlagUsers(long warId) {
        String sql = "SELECT * FROM " + SurvivalWarFlagUser.EntryTableName + " WHERE war_id = ?";
        return this.storageManager.getMysqlStorageProvider().getDbTool().queryList(sql, SurvivalWarFlagUser.class, new Object[] { warId });
    }
    
    public List<SurvivalWarFlagUser> findAlliFlagUsers(long warId,long alliId) {
    	List<SurvivalWarFlagUser> alliUsers = Lists.newArrayList();
    	List<SurvivalWarFlagUser> warFlagUsers = findFlagUsers(warId);
    	for (SurvivalWarFlagUser user : warFlagUsers) {
			if(user.getAllianceId() == alliId) {
				alliUsers.add(user);
			}
		}
    	return alliUsers;
    }
    
    public SurvivalWarFlagUser findSeasonRoundFlagUser(long userId,int serson,int round) {
    	List<SurvivalWarFlagUser> users = findFlagUserList(userId);
    	for (SurvivalWarFlagUser user : users) {
			if(user.getSeasonId()== serson && user.getRoundId() == round) {
				return user;
			}
		}
    	return null;
    }

    private void refreshGroupScore(SurvivalWarFlagAlli flag) {
        SurvivalWar war = SurvivalService.instance.findSurvivalWar(flag.getWarId());
        if (war == null) {
            LoggerService.error("refreshGroupScore war id error id {}", flag.getWarId());
            return;
        }
        for (Long allianceId : war.getAlliances()) {
            WorldSurvivalAlliance alliance = WorldSurvivalAllianceManager.getInstance().getAllianceWrite(allianceId);
            alliance.updateTerriScore(flag.getAllianceId(), flag.getTotalTerrScore());
            alliance.update();
        }
    }

    public void checkFlag(long warId, long userId, ViewSurvivalAlliInfo viewAlli,long activityId) {
        SurvivalUserInfo user = SurvivalService.instance.findSurvivalUser(userId);
        if (user == null)
            return;
        Assertion.notNull(viewAlli, RPCErrorType.ErrorDataError, "join sw Error user %d, alliance is null",userId);
        List<SurvivalWarFlagUser> alliFlagUsers = findAlliFlagUsers(warId,viewAlli.id);
        SurvivalWarConstantConf constantConf = ConfigManager.getInstance().getSurvivalWarConstantConf();
        
        
        SurvivalAct survivalAct = SurvivalService.instance.findSurvivalAct(activityId);
        SurvivalWarFlagUser fu = this.findSeasonRoundFlagUser(userId, survivalAct.getSeason(),survivalAct.getRound());
        if(fu != null){
			Assertion.isTrue(viewAlli.id == fu.getAllianceId() , RPCErrorType.ErrorJoinSwInOtherAlli, "join sw in other alli user %d, oldAlli %d,curAlli %d",userId,fu.getAllianceId(),viewAlli.id);
		}else{
			Assertion.isTrue(alliFlagUsers.size() < constantConf.getJoinLimit(), RPCErrorType.ErrorJoinSwAlliLimit, "join sw count limit user %d, current %d",userId,alliFlagUsers.size());
            WorldSurvivalWar war = WorldSurvivalWarManager.getInstance().getWarRead(warId);
            SurvivalAct act = SurvivalService.instance.findSurvivalAct(war.getActivityId());
            fu = new SurvivalWarFlagUser();
            fu.setUserId(userId);
            fu.setWarId(warId);
            fu.setServerId(user.getServerId());
            fu.setAllianceId(user.getAllianceId());
            fu.setSeasonId(act.getSeason());
            fu.setRoundId(act.getRound());
            // fu.setFightDay(Time.nowLong());
            this.create(fu);
        }
    }

    public long getCoupons(long warId, long userId) {
//        SurvivalWarFlagUser flag = this.findFlagUser(userId, warId);
//        return flag == null ? 0 : flag.getSurvivalCoupon();
        return 0;
    }

    public void changeCoupons(long userId, int add) {
//        WorldSurvivalWar war = SurvivalService.instance.getCurrentWar(userId);
//        if (war == null) {
//            LoggerService.error("survial_war reward coupon error user {} not join war", userId);
//            return;
//        }
//        SurvivalWarFlagUser flag = this.findFlagUser(userId, war.getId());
//        Assertion.notNull(flag, RPCErrorType.ErrorDataError, "user %d war %d flag user is null", userId, war.getId());
//        if (add < 0) {
//            Assertion.isTrue(flag.getSurvivalCoupon() + add >= 0, RPCErrorType.ErrorNoMoreSource, "user %d war %d coupon is not enough", userId, war.getId());
//        }
//        flag.addSurvivalCoupon(add);
//        this.update(flag);
    }

    public SurvivalWarFlagAct findFlagAct(long warTime, int serverId) {
        List<SurvivalWarFlagAct> flags = this.storageManager.query(SurvivalWarFlagAct.class, warTime);
        for (SurvivalWarFlagAct f : flags) {
            if (f.getWarTime() - warTime == 0 && f.getServerId() == serverId) {
                return f;
            }
        }
        return null;
    }

    public void checkFlagAct(long warTime, long confId, int serverId) {
        SurvivalWarFlagAct f = findFlagAct(warTime, serverId);
        if (f == null) {
            f = new SurvivalWarFlagAct();
            f.setWarTime(warTime);
            f.setServerId(serverId);
            f.setReg(0);
            f.setWeekStart(SurvivalWarTimeManager.getCurMonday(warTime));
//            f.setRegisterStart(warTime - ConfigManager.getInstance().getSurvivalWarConstantConf().getSurvivalWarRegisterTime() * Time.Second);
//            f.setMatchStart(warTime - ConfigManager.getInstance().getSurvivalWarConstantConf().getSurvivalWarMatchTime() * Time.Second);
            f.setFightStart(f.getMatchStart() + Time.Day);
            f.setConfId(confId);
            this.storageManager.create(f);
        }
    }

    public void createTask(SurvivalWarFlagTask task) {
        this.storageManager.create(task);
    }

    public void updateTask(SurvivalWarFlagTask task) {
        this.storageManager.update(task);
    }

    public List<SurvivalWarFlagTask> findTasks(long userId, long warId) {
        List<SurvivalWarFlagTask> ret = Lists.newArrayList();
        List<SurvivalWarFlagTask> list = this.storageManager.query(SurvivalWarFlagTask.class, userId);
        for (SurvivalWarFlagTask l : list) {
            if (l.getWarId() == warId) {
                ret.add(l);
            }
        }
        Collections.sort(ret, new Comparator<SurvivalWarFlagTask>() {
            @Override
            public int compare(SurvivalWarFlagTask arg0, SurvivalWarFlagTask arg1) {
                return Long.compare(arg0.getMax(), arg1.getMax());
            }
        });
        return ret;
    }

    public SurvivalWarFlagTask findTasks(long userId, long warId, long goal) {
        List<SurvivalWarFlagTask> list = this.findTasks(userId, warId);
        for (SurvivalWarFlagTask l : list) {
            if (l.getMax() == goal) {
                return l;
            }
        }
        return null;
    }

    public List<ViewSurvivalWarGoal> toViewSurvivalWarGoals(long userId, long warId) {
        List<SurvivalWarFlagTask> tasks = findTasks(userId, warId);
        List<ViewSurvivalWarGoal> goals = new ArrayList<>();
        SurvivalWarFlagUser flag = SurvivalWarFlagService.instance.findFlagUser(userId, warId);
        SurvivalAlliInfo alliInfo = SurvivalService.instance.findSurvivalAlli(flag.getAllianceId());
        int idx = 0;
        for (SurvivalWarFlagTask task : tasks) {
            ViewSurvivalWarGoal goal = new ViewSurvivalWarGoal();
            goal.status = 0;
            if (task.getStatus() == SurvivalTaskStatus.Finish) {
                goal.status = 1;
            }
            if (task.getStatus() == SurvivalTaskStatus.Reward) {
                goal.status = 2;
            }
            goal.cur = Math.min(task.getCur(), task.getMax());
            goal.max = task.getMax();
            goal.index = ++idx;
            SurvivalWarStageRewardConf conf = SurvivalWarConfManager.getStageRewardConfByScoreAndOpenTime(task.getMax(), alliInfo.getServerOpenTime());
            goal.rewards = conf.getRewards();
            goals.add(goal);
        }
        return goals;
    }

    public void checkFlagTask(SurvivalWar war, SurvivalUserInfo user) {
        // 玩家进入刷一次就行了，，需要二次添加的条件太苛刻了
        if (!this.findTasks(user.getId(), war.getId()).isEmpty()) {
            return;
        }
        SurvivalAlliInfo alliInfo = SurvivalService.instance.findSurvivalAlli(user.getAllianceId());
        Map<Long, SurvivalWarStageRewardConf> stageReConfMap = SurvivalWarConfManager.getSurvivalStageRewardConfMapByOpenTime(alliInfo.getServerOpenTime());
        for (SurvivalWarStageRewardConf conf : stageReConfMap.values()) {
            SurvivalWarFlagTask task = this.findTasks(user.getId(), war.getId(), conf.getScore());
            if (task != null) {
                continue;
            }
            task = new SurvivalWarFlagTask();
            task.setWarId(war.getId());
            task.setUserId(user.getId());
            task.setServerId(user.getServerId());
            task.setCur(0);
            task.setMax(conf.getScore());
            task.setCityLvl(user.getCityLevel());
            task.setRoundId(war.getRound());
            this.createTask(task);
        }
    }

    public void changeScore(long userId, long addScore) {
        WorldSurvivalWar war = SurvivalService.instance.getCurrentWar(userId);
        if (war == null) {
            LoggerService.error("survial_war reward score error user {} score {}", userId, addScore);
            return;
        }
        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(userId);
        SurvivalWarFlagUser fu = this.findFlagUser(userId, war.getId());
        if (fu != null) {
            long oldScore = fu.getGoal();
            fu.addGoal(addScore);
            this.update(fu);
            if (addScore > 0L) {
                WorldSurvivalWarManager.getInstance().refreshUserScore(fu);
            }
//            SurvivalWarLogService.logUserGoal(war.getId(), userId, oldScore, fu.getGoal(), war.getStartTime());
        }
        SurvivalWarFlagAlli fa = this.findFlagAlli(user.getAllianceId(), war.getId());
        if (fa != null) {
            fa.addGoal(addScore);
            this.update(fa);
        }
        changeTaskScore(userId, addScore, war);
    }

    public void changeTaskScore(long userId, long addScore, WorldSurvivalWar war) {
        int oldTaskNum = this.getTaskNum(war.getId(), userId);
        List<SurvivalWarFlagTask> fts = this.findTasks(userId, war.getId());
        for (SurvivalWarFlagTask flagTask : fts) {
            flagTask.addGoal(addScore);
            this.updateTask(flagTask);
        }
        int newTaskNum = this.getTaskNum(war.getId(), userId);
        if (oldTaskNum != newTaskNum) {
            SurvivalArmyService.instance.updateViewSWUserData(userId);
        }
    }

    public void updateFirstScore(SurvivalBattleResult battleResult, SurvivalWarNodeBase info) {
        long allianceId = AllianceInfo.NO_ALLIANCE;
        for (SurvivalWarTroop troopInfo : battleResult.troops) {
            if (troopInfo.getUserId() == UserInfo.NPC_USER || troopInfo.getUserId() <= UserInfo.SW_MONSTER) {
                continue;
            }
            long userId = troopInfo.getUserId();
            WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(userId);
            if (user != null) {
                allianceId = user.getAllianceId();
            }
        }
        SurvivalWarFlagAlli flag = this.findFlagAlli(allianceId, info.getWarId());
        if (flag == null) {
            return;
        }
        if (info.getFirstScore() > 0 && battleResult.isAttackerWin) {
            flag.setFirstScore(flag.getFirstScore() + info.getFirstScore());
            this.update(flag);
            WorldSurvivalWarManager.getInstance().refreshAlliScore(flag);
            info.setFirstScore(0);
            SurvivalNodeService.instance.updateBaseNode(info);
            
            //战场内跑马灯
            if(info.getLevel() > 1) {
            	long now = Time.nowLong();
            	WorldSurvivalWar worldSurvivalWar = WorldSurvivalWarManager.getInstance().get(info.getWarId());
            	if(worldSurvivalWar != null) {
            		if(now > worldSurvivalWar.getStartTime() && Time.nowLong() < worldSurvivalWar.getEndTime()) {
            			Map<Integer, Long> firstOccupyLvNodeAllis = worldSurvivalWar.getFirstOccupyLvNodeAllis();
            			if(!firstOccupyLvNodeAllis.containsKey(info.getLevel())) {
            				SurvivalAlliInfo alliInfo = SurvivalService.instance.findSurvivalAlli(allianceId);
            				if(alliInfo != null) {
            					SurvivalWarFlagService.instance.sendTicker(info.getWarId(), TickerNoticeType.SWAlliFirstOccupyNode, alliInfo.getName(), alliInfo.getShortName(), String.valueOf(info.getLevel()), String.valueOf(alliInfo.getServerId()));
            					firstOccupyLvNodeAllis.put(info.getLevel(), allianceId);
            					LoggerService.debug("SWAlliFirstOccupyNode alliInfo:{},lv:{},firstOccupyLvNodeAllis:{}",allianceId,info.getLevel(),firstOccupyLvNodeAllis);
            				}
            			}
            		}
            	}
            }
        }
    }

    public int getTaskNum(long warId, long userId) {
        int num = 0;
        List<SurvivalWarFlagTask> tasks = this.findTasks(userId, warId);
        for (SurvivalWarFlagTask task : tasks) {
            if (task.getStatus() == SurvivalTaskStatus.Finish) {
                num += 1;
            }
        }
        return num;
    }

    public void sendTicker(long warId, TickerNoticeType type, String v1, String v2, String v3, String v4) {
        sendTicker(warId, type, v1, v2, v3, v4, null, null);
    }
    
    public void sendTicker(long warId, TickerNoticeType type, String v1, String v2, String v3, String v4, String v5, String v6) {
        Multimap<Integer, Long> svrUserMap = ArrayListMultimap.create();
        List<Map> rows = this.storageManager.getMysqlStorageProvider().getDbTool().getList("select user_id as u, server_id as s from " + SurvivalWarFlagUser.EntryTableName + " where war_id=" + warId,
                new Object[] {});
        for (Map row : rows) {
            long userId = ((Number) row.get("u")).longValue();
            int serverId = ((Number) row.get("s")).intValue();
            svrUserMap.put(serverId, userId);
        }

        for (int serverId : svrUserMap.keySet()) {
            RPCSWTicker.Response resp = new RPCSWTicker.Response();
            resp.tickerType = type.id();
            if (! Strings.isNullOrEmpty(v1)) {
                resp.str1 = v1;
            }
            if (!Strings.isNullOrEmpty(v2)) {
                resp.str2 = v2;
            }
            if (!Strings.isNullOrEmpty(v3)) {
                resp.str3 = v3;
            }
            if (!Strings.isNullOrEmpty(v4)) {
                resp.str4 = v4;
            }
            if (!Strings.isNullOrEmpty(v5)) {
                resp.str5 = v5;
            }
            if (!Strings.isNullOrEmpty(v6)) {
                resp.str6 = v6;
            }
            resp.tickerUserIds = Lists.newArrayList(svrUserMap.get(serverId));
            SurvivalViewService.instance.fillResponseMessage(resp);
            WorldSurvivalMessage msg = new WorldSurvivalMessage(serverId, resp);
            WorldSurvivalMessageManager.instance.commitToSend(msg);
        }
    }

//    public SurvivalWarAlliCoupon findAlliCoupon(long warId, long allianceId) {
//        List<SurvivalWarAlliCoupon> list = this.storageManager.query(SurvivalWarAlliCoupon.class, warId);
//        for (SurvivalWarAlliCoupon l : list) {
//            if (l.getAllianceId() == allianceId) {
//                return l;
//            }
//        }
//        return null;
//    }
//
//    public void addAlliCoupon(long warId, long allianceId, long nodeId, long addCoupon) {
//        SurvivalWarAlliCoupon coupon = findAlliCoupon(warId, allianceId);
//        if (coupon == null) {
//            coupon = new SurvivalWarAlliCoupon();
//            coupon.setWarId(warId);
//            coupon.setAllianceId(allianceId);
//            coupon.addNodeCoupon(nodeId, addCoupon);
//            this.storageManager.create(coupon);
//        } else {
//            coupon.addNodeCoupon(nodeId, addCoupon);
//            this.storageManager.update(coupon);
//        }
//    }
//
//    public SurvivalWarNodeCoupon findNodeCoupon(long warId, long nodeId) {
//        List<SurvivalWarNodeCoupon> list = this.storageManager.query(SurvivalWarNodeCoupon.class, warId);
//        for (SurvivalWarNodeCoupon l : list) {
//            if (l.getNodeId() == nodeId) {
//                return l;
//            }
//        }
//        return null;
//    }

    public void addNodeCoupon(long warId, long allianceId, long nodeId, long addCoupon) {
//        SurvivalWarNodeCoupon coupon = this.findNodeCoupon(warId, nodeId);
//        if (coupon == null) {
//            coupon = new SurvivalWarNodeCoupon();
//            coupon.setWarId(warId);
//            coupon.setAllianceId(allianceId);
//            coupon.setNodeId(nodeId);
//            coupon.setCoupon(addCoupon);
//            this.storageManager.create(coupon);
//        } else {
//            if (coupon.getAllianceId() != allianceId) {
//                coupon.setAllianceId(allianceId);
//                coupon.setCoupon(addCoupon);
//                this.storageManager.update(coupon);
//            } else {
//                coupon.setCoupon(coupon.getCoupon() + addCoupon);
//                this.storageManager.update(coupon);
//            }
//        }
    }

}
