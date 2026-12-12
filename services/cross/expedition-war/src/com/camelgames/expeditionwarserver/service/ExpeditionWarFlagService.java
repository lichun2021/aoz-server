package com.camelgames.expeditionwarserver.service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ExpeditionWarItemConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarStatus;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionUserInfo;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlag;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagAlliance;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagSeason;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagServer;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagUser;
import com.camelgames.expeditionwarserver.GameStorageManager;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarBattleLog;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarBuff;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNode;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUser;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUserManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionWar;
import com.camelgames.expeditionwarserver.world.WorldExpeditionWarManager;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;

public class ExpeditionWarFlagService {

    public static ExpeditionWarFlagService instance;

    protected GameStorageManager storageManager;

    public ExpeditionWarFlagService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createFlag(ExpeditionWarFlag flag) {
        this.storageManager.create(flag);
    }

    public void updateFlag(ExpeditionWarFlag flag) {
        this.storageManager.update(flag);
    }

    public List<ExpeditionWarFlagServer> findFlagServer(long warId) {
        return this.storageManager.query(ExpeditionWarFlagServer.class, warId);
    }

    public ExpeditionWarFlagServer findFlagServer(long warId, long serverId) {
        List<ExpeditionWarFlagServer> flags = findFlagServer(warId);
        for (ExpeditionWarFlagServer f : flags) {
            if (f.getServerId() == serverId)
                return f;
        }
        return null;
    }

    public ExpeditionWarFlagAlliance findFlagAlliance(long allianceId, long warId) {
        List<ExpeditionWarFlagAlliance> flags = this.storageManager.query(ExpeditionWarFlagAlliance.class, allianceId);
        for (ExpeditionWarFlagAlliance f : flags) {
            if (f.getWarId() == warId)
                return f;
        }
        return null;
    }

    public ExpeditionWarFlagUser findFlagUser(long userId, long warId) {
        List<ExpeditionWarFlagUser> flags = this.storageManager.query(ExpeditionWarFlagUser.class, userId);
        for (ExpeditionWarFlagUser f : flags) {
            if (f.getWarId() == warId)
                return f;
        }
        return null;
    }

    public void changeScore(long warId, Map<Long, Integer> killScoreMap) {
        WorldExpeditionWar war = WorldExpeditionWarManager.getInstance().getWarRead(warId);
        if (war == null) {
            return;
        }
        for (Entry<Long, Integer> ent : killScoreMap.entrySet()) {
            ExpeditionWarFlagUser fu = this.findFlagUser(ent.getKey(), war.getId());
            if (fu != null) {
            	ExpeditionWarBuff buff = ExpeditionBuffService.instance.findBuff(warId, war.getWarStatus(), fu.getUserId(), GlobalType.itemEWAttackScore.id(), 0);
            	long score = ent.getValue();
            	if(buff != null) {
            		ExpeditionWarItemConf conf = ConfigManager.getInstance().getExpeditionItemConfMap().get(GlobalType.itemEWAttackScore.id());
            		score *= (1f + conf.getEffect().get(0) / 1000f);
            		LoggerService.debug("ew change score user:{} score before :{},after:{}",fu.getUserId(),ent.getValue(),score);
            	}
                fu.addScore(war.getWarStatus(), ent.getValue());
                this.updateFlag(fu);
            }
        }
    }

    public void changeScore(ExpeditionWar war, int serverId, long realmScore, long allianceId, long allianceScore, Collection<Long> userIds, long userScore) {
        for (long userId : userIds) {
            ExpeditionWarFlagUser fu = this.findFlagUser(userId, war.getId());
            if (fu != null) {
                fu.addScore(war.getWarStatus(), userScore);
                this.updateFlag(fu);
            }
        }
        if (allianceId != AllianceInfo.NO_ALLIANCE) {
            ExpeditionWarFlagAlliance fa = this.findFlagAlliance(allianceId, war.getId());
            if (fa != null) {
                fa.addScore(war.getWarStatus(), allianceScore);
                this.updateFlag(fa);
            }
        }
        ExpeditionWarFlagServer fs = this.findFlagServer(war.getId(), serverId);
        if (fs != null) {
            fs.addScore(war.getWarStatus(), realmScore, GlobalConf.instance.getExpeditionWarMaxRealmScore());
            this.updateFlag(fs);
        }
    }

    public void joinWar(ExpeditionWar war, long userId) {
        ExpeditionWarFlagUser fu = tryCreateFlagUser(war, userId);
        if (fu != null) {
            fu.joinWar(war.getWarStatus());
            this.updateFlag(fu);
        }
        tryCreateFlagAlli(war, userId);
    }

    public void leaveWar(ExpeditionWar war, long userId) {
        ExpeditionWarFlagUser fu = tryCreateFlagUser(war, userId);
        if (fu != null) {
            fu.leaveWar(war.getWarStatus());
            this.updateFlag(fu);
        }
    }

    public void sendTicker(Set<Long> attackers) {

    }

    public void createSeason(ExpeditionWarFlagSeason season) {
        this.storageManager.create(season);
    }

    public void updateSeason(ExpeditionWarFlagSeason season) {
        this.storageManager.update(season);
    }

    public ExpeditionWarFlagSeason findSeason(long activityId, long seasonIdx, int serverId) {
        List<ExpeditionWarFlagSeason> flags = this.storageManager.query(ExpeditionWarFlagSeason.class, seasonIdx);
        for (ExpeditionWarFlagSeason flag : flags) {
            if (flag.getServerId() == serverId && flag.getActivityId() == activityId) {
                return flag;
            }
        }
        return null;
    }

    public ExpeditionWarFlagUser tryCreateFlagUser(ExpeditionWar war, long userId) {
        ExpeditionWarFlagUser flag = null;
        ExpeditionUserInfo user = ExpeditionService.instance.findExpeditionUser(userId);
        if (user != null) {
            flag = this.findFlagUser(userId, war.getId());
            if (flag == null) {
                flag = new ExpeditionWarFlagUser();
                flag.setUserId(userId);
                flag.setWarId(war.getId());
                flag.setActivityId(war.getActivityId());
                flag.setServerId(user.getServerId());
                flag.setSeasonIdx(war.getSeasonIdx());
                flag.setLoopIdx(war.getLoopIdx());
                flag.setWarType(war.getWarType());
                this.createFlag(flag);
            }
        }
        return flag;
    }

    public ExpeditionWarFlagAlliance tryCreateFlagAlli(ExpeditionWar war, long userId) {
        ExpeditionWarFlagAlliance flag = null;
        ExpeditionUserInfo user = ExpeditionService.instance.findExpeditionUser(userId);
        if (user != null && user.hasAlliance()) {
            flag = this.findFlagAlliance(user.getAllianceId(), war.getId());
            if (flag == null) {
                flag = new ExpeditionWarFlagAlliance();
                flag.setAllianceId(user.getAllianceId());
                flag.setServerId(user.getServerId());
                flag.setWarId(war.getId());
                flag.setActivityId(war.getActivityId());
                flag.setSeasonIdx(war.getSeasonIdx());
                flag.setLoopIdx(war.getLoopIdx());
                flag.setWarType(war.getWarType());
                this.createFlag(flag);
            }
        }
        return flag;
    }

    public ExpeditionWarFlagServer tryCreateFlagServer(ExpeditionWar war, int serverId, boolean noUse) {
        ExpeditionWarFlagServer flag = ExpeditionWarFlagService.instance.findFlagServer(war.getId(), serverId);
        if (flag == null) {
            flag = new ExpeditionWarFlagServer();
            flag.setWarId(war.getId());
            flag.setServerId(serverId);
            flag.setActivityId(war.getActivityId());
            flag.setSeasonIdx(war.getSeasonIdx());
            flag.setLoopIdx(war.getLoopIdx());
            flag.setWarType(war.getWarType());
            flag.setNoUse(noUse);
            if (noUse) {
                flag.setMatchTip(1);
                flag.setStartTip(1);
                flag.setEndTip(1);
                flag.setBattle1Tip(1);
                flag.setReward1Tip(1);
                flag.setBattle2Tip(1);
                flag.setReward2Tip(1);
                flag.setBattle3Tip(1);
                flag.setReward3Tip(1);
            }
            ExpeditionWarFlagService.instance.createFlag(flag);
        }
        return flag;
    }

    public ExpeditionWarFlagSeason tryCreateFlagSeason(ExpeditionWar war, int serverId) {
        ExpeditionWarFlagSeason flag = ExpeditionWarFlagService.instance.findSeason(war.getActivityId(), war.getSeasonIdx(), serverId);
        if (flag == null) {
            flag = new ExpeditionWarFlagSeason();
            flag.setActivityId(war.getActivityId());
            flag.setServerId(serverId);
            flag.setSeasonIdx(war.getSeasonIdx());
            ExpeditionWarFlagService.instance.createSeason(flag);
        }
        return flag;
    }

    public List<Integer> findFlagServerIds(long warId) {
        List<Integer> list = Lists.newArrayList();
        List<ExpeditionWarFlagServer> flags = findFlagServer(warId);
        for (ExpeditionWarFlagServer flag : flags) {
            if (flag.isNoUse())
                continue;
            list.add(flag.getServerId());
        }
        return list;
    }

    public void checkMaxPpl(ExpeditionWar war, int serverId) {
        String name = "";
        if (war.getWarStatus() == ExpeditionWarStatus.Fight1) {
            name = "fight1";
        } else if (war.getWarStatus() == ExpeditionWarStatus.Fight2) {
            name = "fight2";
        } else if (war.getWarStatus() == ExpeditionWarStatus.Fight3) {
            name = "fight3";
        }
        if (Strings.isNullOrEmpty(name)) {
            return;
        }
        int count = this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForInt("select count(1) from " + ExpeditionWarFlagUser.EntryTableName + " where war_id=" + war
                .getId() + " and " + name + "=true and server_id=" + serverId);
        Assertion.isTrue(count < GlobalConf.instance.getExpeditionWarMaxPpl(), RPCErrorType.ErrorEWMaxPPL, "");
    }

    public boolean isFirstJoinWar(long warId, long userId) {
        ExpeditionWar war = ExpeditionService.instance.findExpeditionWar(warId);
        if (war == null) {
            return false;
        }
        ExpeditionWarFlagUser fu = findFlagUser(userId, warId);
        if (fu == null) {
            return true;
        }
        switch (war.getWarStatus()) {
        case Fight1:
            return !fu.isJoin1();
        case Fight2:
            return !fu.isJoin2();
        case Fight3:
            return !fu.isJoin3();
        }
        return false;
    }

    public void logBattleLog(long userId, ExpeditionMapNode mapNode, Map<Long, Map<Integer, Integer>> woundedSoliderMap, Map<Long, Map<Integer, Integer>> killSoliderMap) {
        if (userId == UserInfo.NPC_USER || userId == UserInfo.NO_USER)
            return;
        long warId = mapNode.getWarId();
        WorldExpeditionWar war = WorldExpeditionWarManager.getInstance().getWarRead(warId);
        if (war == null) {
            return;
        }
        ExpeditionWarStatus status = null;
        if (war.getWarStatus() == ExpeditionWarStatus.Fight1 || war.getWarStatus() == ExpeditionWarStatus.Wait2) {
            status = ExpeditionWarStatus.Fight1;
        } else if (war.getWarStatus() == ExpeditionWarStatus.Fight2 || war.getWarStatus() == ExpeditionWarStatus.Wait3) {
            status = ExpeditionWarStatus.Fight2;
        } else if (war.getWarStatus() == ExpeditionWarStatus.Fight3 || war.getWarStatus() == ExpeditionWarStatus.WaitFinish) {
            status = ExpeditionWarStatus.Fight3;
        } else {
            return;
        }
        WorldExpeditionUser wu = WorldExpeditionUserManager.getInstance().getUserRead(userId);
        if (wu == null) {
            return;
        }
        long wound = 0;
        long kill = 0;
        if (woundedSoliderMap.containsKey(userId)) {
            Map<Integer, Integer> m = woundedSoliderMap.get(userId);
            for (int v : m.values()) {
                wound += v;
            }
        }
        if (killSoliderMap.containsKey(userId)) {
            Map<Integer, Integer> m = killSoliderMap.get(userId);
            for (int v : m.values()) {
                kill += v;
            }
        }
        if (wound == 0 || kill == 0) {
            return;
        }
        ExpeditionWarBattleLog log = new ExpeditionWarBattleLog();
        log.setUserId(userId);
        log.setWarId(warId);
        log.setStatus(status);
        log.setWoundCount(wound);
        log.setKillCount(kill);
        log.setServerId(wu.getServerId());
        this.storageManager.create(log);
    }

}
