package com.camelgames.doomsdayserver.service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.ArtifactBossNodeInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.artifactboss.ArtifactBossAct;
import com.camelgames.doomsdayserver.bean.activity.artifactboss.ArtifactBossAlliance;
import com.camelgames.doomsdayserver.bean.activity.artifactboss.ArtifactBossUser;
import com.camelgames.doomsdayserver.bean.activity.common.ArtifactBossActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.ArtifactBossActivityConf.ArtifactBossStageRewardConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.CheckArtifactBossInfoEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.activity.common.ArtifactBossActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceRallyService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.AllianceBattleManager;
import com.camelgames.doomsdayserver.world.ArtifactBossNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

public class ArtifactBossService {

    public static ArtifactBossService instance;

    private GameStorageManager storageManager;

    public ArtifactBossService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createInfo(ArtifactBossNodeInfo info) {
        this.storageManager.create(info);
    }

    public void updateInfo(ArtifactBossNodeInfo info) {
        this.storageManager.update(info);
    }

    public void deleteInfo(ArtifactBossNodeInfo info) {
        this.storageManager.delete(info);
    }

    public ArtifactBossNodeInfo findByInfoId(long infoId) {
        return this.storageManager.get(ArtifactBossNodeInfo.class, infoId);
    }

    public ArtifactBossNodeInfo findByNodeId(long nodeId) {
        List<ArtifactBossNodeInfo> list = this.storageManager.query(ArtifactBossNodeInfo.class, nodeId);
        return list.isEmpty() ? null : list.get(0);
    }

    public ArtifactBossNodeInfo createArtifactBossNode(long nodeId, int gid, int level, long activityId) {
        ArtifactBossNodeInfo info = new ArtifactBossNodeInfo();
        info.setNodeId(nodeId);
        info.setGid(gid);
        info.setLevel(level);
        info.setActivityId(activityId);
        this.storageManager.create(info);
        return info;
    }

    public void updateArtifactBossNode(ArtifactBossNode node, long activityId) {
        ArtifactBossNodeInfo info = this.storageManager.get(ArtifactBossNodeInfo.class, node.getInfoId());
        if (info == null) {
            info = createArtifactBossNode(node.getId(), node.getGid(), node.getLevel(), activityId);
        } else {
            this.storageManager.update(info);
        }
        node = (ArtifactBossNode) MapNodeManager.getInstance().getMapNodeWrite(node.getId());
        node.needSync();
        node.update();
    }

    public void deleteArtifactBossNode(ArtifactBossNode node) {
        ArtifactBossNodeInfo info = this.findByInfoId(node.getInfoId());
        if (info != null) {
            //注意一下这种情况有可能是正常的，例如某个节点垮了两个region，第一个region删掉以后，后面一个region就会出现这种情况
            LoggerService.debug("remove AllianceBossNode, can not find db record! node id={}, infoid={}", node.getId(), node.getInfoId());
            this.deleteInfo(info);
        }
        List<TroopInfo> troops = TroopService.instance.getMarchingTroopList(node.getId());
        node.delete();
        // 如果有联盟那么要删除联盟战争
        for (TroopInfo troop : troops) {
            LoggerService.debug("remove AllianceBattleManager troop:{},userId:{}", troop.getId(), troop.getUserId());
            AllianceBattleManager.getInstance().refreshOnRemoveAttackingTroop(troop);
        }
    }

    public void onBootstrap() {
        ScheduleEventManager.instance.submitWithFixedDelay(new CheckArtifactBossInfoEvent(), Time.Second, Time.Second);
        //        ScheduleEventManager.instance.submitWithFixedDelay(new ClearExpireArtifactBossNodeEvent(), Time.Minute, Time.Minute);
    }

    public void createArtifactBossAct(ArtifactBossAct act) {
        this.storageManager.create(act);
    }

    public void updateArtifactBossAct(ArtifactBossAct act) {
        this.storageManager.update(act);
    }

    public void deleteArtifactBossAct(ArtifactBossAct act) {
        this.storageManager.delete(act);
    }

    public List<ArtifactBossAct> findArtifactBossActs(long activityId) {
        List<ArtifactBossAct> list = this.storageManager.query(ArtifactBossAct.class, activityId);
        Collections.sort(list, new Comparator<ArtifactBossAct>() {
            @Override
            public int compare(ArtifactBossAct o1, ArtifactBossAct o2) {
                return Long.compare(o1.getBossWeek(), o2.getBossWeek());
            }
        });
        return list;
    }

    public ArtifactBossAct findArtifactBossAct(long activityId, long bossWeek) {
        List<ArtifactBossAct> list = this.findArtifactBossActs(activityId);
        for (ArtifactBossAct l : list) {
            if (l.getBossWeek() == bossWeek) {
                return l;
            }
        }
        return null;
    }

    public void createArtifactBossUser(ArtifactBossUser user) {
        this.storageManager.create(user);
        CommonResponse.getUpdate(user.getUserId()).artifactBossMaxTimes = getArtifactBossMaxNum(user.getUserId());
        CommonResponse.getUpdate(user.getUserId()).artifactBossCurTimes = getArtifactBossCurNum(user.getUserId());
    }

    public void updateArtifactBossUser(ArtifactBossUser user) {
        this.storageManager.update(user);
        CommonResponse.getUpdate(user.getUserId()).artifactBossMaxTimes = getArtifactBossMaxNum(user.getUserId());
        CommonResponse.getUpdate(user.getUserId()).artifactBossCurTimes = getArtifactBossCurNum(user.getUserId());
    }

    public void deleteArtifactBossUser(ArtifactBossUser user) {
        this.storageManager.delete(user);
    }

    public void createArtifactBossAlliance(ArtifactBossAlliance alliance) {
        this.storageManager.create(alliance);
    }

    public void updateArtifactBossAlliance(ArtifactBossAlliance alliance) {
        this.storageManager.update(alliance);
    }

    public void deleteArtifactBossAlliance(ArtifactBossAlliance alliance) {
        this.storageManager.delete(alliance);
    }

    public ArtifactBossUser findArtifactBossUser(long userId, long activityId, long bossWeek) {
        List<ArtifactBossUser> list = this.storageManager.query(ArtifactBossUser.class, userId);
        for (ArtifactBossUser l : list) {
            if (l.getActivityId() == activityId && l.getBossWeek() == bossWeek) {
                return l;
            }
        }
        return null;
    }

    public ArtifactBossAlliance findAlliance(long allianceId, long activityId, long bossWeek) {
        List<ArtifactBossAlliance> list = this.storageManager.query(ArtifactBossAlliance.class, allianceId);
        for (ArtifactBossAlliance l : list) {
            if (l.getActivityId() == activityId && l.getBossWeek() == bossWeek) {
                return l;
            }
        }
        return null;
    }

    public void processLogin(UserInfo user) {

    }

    public long getCurBossWeek() {
        return Time.mondayOfCurrentWeek(Time.nowLong());
    }

    public ArtifactBossUser findOrCreateArtifactBossUser(long userId, long activityId, long bossWeek) {
        ArtifactBossUser bossUser = this.findArtifactBossUser(userId, activityId, bossWeek);
        if (bossUser == null) {
            bossUser = new ArtifactBossUser();
            bossUser.setUserId(userId);
            bossUser.setActivityId(activityId);
            bossUser.setBossWeek(bossWeek);
            this.createArtifactBossUser(bossUser);
        }
        return bossUser;
    }

    public void logFight(long userId, ArtifactBossNode node, boolean win) {
        long bossWeek = getCurBossWeek();
        ArtifactBossUser bossUser = this.findOrCreateArtifactBossUser(userId, node.getActivityId(), bossWeek);
        if (win) {
            bossUser.fightSucc();
            this.updateArtifactBossUser(bossUser);
        }
    }

    public void addAllianceFightCount(long allianceId, int count) {
        ArtifactBossActivityConf conf = ArtifactBossActivityManager.instance.getCurrentActivity();
        if (conf == null) {
            LoggerService.error("can not find current activity! allianceId={}, count={}", allianceId, count);
            return;
        }
        long bossWeek = getCurBossWeek();
        ArtifactBossAlliance bossAlliance = this.findAlliance(allianceId, conf.getId(), bossWeek);
        if (bossAlliance == null) {
            bossAlliance = new ArtifactBossAlliance();
            bossAlliance.setAllianceId(allianceId);
            bossAlliance.setActivityId(conf.getId());
            bossAlliance.setBossWeek(bossWeek);
            this.createArtifactBossAlliance(bossAlliance);
        }
        bossAlliance.fightSucc(count);

        for (ArtifactBossStageRewardConf stage : conf.getStageRewardList()) {
            if (!bossAlliance.hasRewardTarget(stage.getFightCount()) && bossAlliance.canRewardTarget(stage.getFightCount())) {
                bossAlliance.addRewardTarget(stage.getFightCount());
                sendAllianceRewards(allianceId, conf.getId(), bossWeek, stage);
            }
        }
        this.updateArtifactBossAlliance(bossAlliance);
    }

    private void sendAllianceRewards(long allianceId, long activityId, long bossWeek, ArtifactBossStageRewardConf stage) {
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember m : members) {
            ArtifactBossUser user = this.findOrCreateArtifactBossUser(m.getUserId(), activityId, bossWeek);
            if (!user.hasRewardTarget(stage.getFightCount())) {
                Mails.sendArtifactBossAllianceStageRewards(m.getUserId(), stage.getFightCount(), stage.getRewards(), activityId, bossWeek);
                user.addRewardTarget(stage.getFightCount());
                this.updateArtifactBossUser(user);
            }
        }
    }

    public void logFight(long userId, ArtifactBossNode node, List<Reward> rewards) {
        long bossWeek = getCurBossWeek();
        ArtifactBossUser bossUser = this.findArtifactBossUser(userId, node.getActivityId(), bossWeek);
        for (Reward rwd : rewards) {
            if (rwd.getId() == GlobalType.itemMaterialCard1.id()) {
                bossUser.setCommon(bossUser.getCommon() + rwd.getCount());
                this.updateArtifactBossUser(bossUser);
            }
        }
    }

    public int getArtifactBossMaxNum(long userId) {
        return ArtifactBossActivityManager.instance.getMaxFightNum();
    }

    public int getArtifactBossCurNum(long userId) {
        ArtifactBossActivityConf curAct = ArtifactBossActivityManager.instance.getCurrentActivity();
        if (curAct == null) {
            return 0;
        }
        long bossWeek = getCurBossWeek();
        ArtifactBossAct a = this.findArtifactBossAct(curAct.getId(), bossWeek);
        if (a == null || System.currentTimeMillis() > a.getEndTime()) {
            return 0;
        }
        ArtifactBossUser bossUser = this.findArtifactBossUser(userId, curAct.getId(), bossWeek);
        int maxNum = getArtifactBossMaxNum(userId);
        return Math.max(0, maxNum - ((bossUser == null) ? 0 : bossUser.getFightCount()));
    }

    public void checkArtifactBossMarchTimes(long userId, ArtifactBossNode destNode) {
        ArtifactBossActivityConf conf = ArtifactBossActivityManager.instance.getCurrentActivity();
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "user %d artifact boss act conf is null", userId);

        long bossWeek = ArtifactBossService.instance.getCurBossWeek();
        ArtifactBossAct act = this.findArtifactBossAct(conf.getId(), bossWeek);
        Assertion.notNull(act, RPCErrorType.ErrorDataError, "user %d artifact boss act info is null", userId);
        int curFight = 0;
        int maxFight = this.getArtifactBossMaxNum(userId);
        ArtifactBossUser bossUser = this.findArtifactBossUser(userId, conf.getId(), bossWeek);
        if (bossUser != null) {
            curFight += bossUser.getFightCount();
        }
        for (TroopInfo troop : TroopService.instance.getTroopInfoList(userId)) {
            if (TroopService.instance.isWithdraw(troop)) {
                continue;
            }
            if (troop.isRallyLeader()) {
                MapNode node = MapNodeManager.getInstance().getMapNodeRead(troop.getRallyNodeId());
                if (node.isArtifactBoss()) {
                    curFight += 1;
                }
            } else if (troop.isRallyPartner()) {
                TroopInfo leaderTroop = AllianceRallyService.instance.getLeaderTroop(troop);
                if (leaderTroop != null) {
                    MapNode node = MapNodeManager.getInstance().getMapNodeRead(leaderTroop.getRallyNodeId());
                    if (node.isArtifactBoss()) {
                        curFight += 1;
                    }
                }
            }
        }
        Assertion.isTrue(curFight < maxFight, RPCErrorType.ErrorAllianceBattleAttackLimit4, "user %d max time", userId);
    }
}
