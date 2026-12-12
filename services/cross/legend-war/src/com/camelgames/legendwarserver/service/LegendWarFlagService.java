package com.camelgames.legendwarserver.service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.LegendWarStatus;
import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.legendwar.bean.LegendUserInfo;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWar;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarFlag;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarFlagAlliance;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarFlagServer;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarFlagUser;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarFlagWin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWTicker;
import com.camelgames.legendwarserver.GameStorageManager;
import com.camelgames.legendwarserver.bean.LegendWarBattleLog;
import com.camelgames.legendwarserver.world.LegendMapNode;
import com.camelgames.legendwarserver.world.WorldLegendAlliance;
import com.camelgames.legendwarserver.world.WorldLegendAllianceManager;
import com.camelgames.legendwarserver.world.WorldLegendMessageManager;
import com.camelgames.legendwarserver.world.WorldLegendUser;
import com.camelgames.legendwarserver.world.WorldLegendUserManager;
import com.camelgames.legendwarserver.world.WorldLegendWar;
import com.camelgames.legendwarserver.world.WorldLegendWarManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class LegendWarFlagService {

    public static LegendWarFlagService instance;

    protected GameStorageManager storageManager;

    public LegendWarFlagService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createFlag(LegendWarFlag flag) {
        this.storageManager.create(flag);
    }

    public void updateFlag(LegendWarFlag flag) {
        this.storageManager.update(flag);
    }

    public void createFlag(LegendWarFlagWin flag) {
        this.storageManager.create(flag);
    }

    public List<LegendWarFlagServer> findFlagServer(long warId) {
        return this.storageManager.query(LegendWarFlagServer.class, warId);
    }

    public LegendWarFlagServer findFlagServer(long warId, long serverId) {
        List<LegendWarFlagServer> flags = findFlagServer(warId);
        for (LegendWarFlagServer f : flags) {
            if (f.getServerId() == serverId)
                return f;
        }
        return null;
    }

    public LegendWarFlagAlliance findFlagAlliance(long allianceId, long warId) {
        List<LegendWarFlagAlliance> flags = this.storageManager.query(LegendWarFlagAlliance.class, allianceId);
        for (LegendWarFlagAlliance f : flags) {
            if (f.getWarId() == warId)
                return f;
        }
        return null;
    }

    public LegendWarFlagUser findFlagUser(long userId, long warId) {
        List<LegendWarFlagUser> flags = this.storageManager.query(LegendWarFlagUser.class, userId);
        for (LegendWarFlagUser f : flags) {
            if (f.getWarId() == warId)
                return f;
        }
        return null;
    }

    public void changeScore(long userId, long score) {
        WorldLegendWar war = LegendService.instance.getCurrentWar(userId);
        if (war == null) {
            LoggerService.error("legend_war reward score error user {} not join war", userId);
            return;
        }
        WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(userId);
        LegendWarFlagUser fu = this.findFlagUser(userId, war.getId());
        if (fu == null) {
            fu = new LegendWarFlagUser();
            fu.setUserId(userId);
            fu.setWarId(war.getId());
            fu.setServerId(user.getServerId());
            fu.addScore(war.getStatus(), score);
            fu.setJoinFlag(war.getStatus());
            this.createFlag(fu);
        } else {
            fu.addScore(war.getStatus(), score);
            fu.setJoinFlag(war.getStatus());
            this.updateFlag(fu);
        }

        if (user.hasAlliance()) {
            LegendWarFlagAlliance fa = this.findFlagAlliance(user.getAllianceId(), war.getId());
            if (fa == null) {
                fa = new LegendWarFlagAlliance();
                fa.setAllianceId(user.getAllianceId());
                fa.setServerId(user.getServerId());
                fa.setWarId(war.getId());
                fa.addScore(war.getStatus(), score);
                this.createFlag(fa);
            } else {
                fa.addScore(war.getStatus(), score);
                this.updateFlag(fa);
            }
        }

        LegendWarFlagServer fs = this.findFlagServer(war.getId(), user.getServerId());
        if (fs == null) {
            fs = new LegendWarFlagServer();
            fs.setWarId(war.getId());
            fs.setServerId(user.getServerId());
            fs.addScore(war.getStatus(), score);
            this.createFlag(fs);
        } else {
            fs.addScore(war.getStatus(), score);
            this.updateFlag(fs);
        }

        LegendWarTaskService.instance.addScore(userId, score);
    }

    public long getCoupons(long warId, long userId, LegendWarStatus status) {
        LegendWarFlagUser flag = this.findFlagUser(userId, warId);
        if (flag != null) {
            return flag.getCoupons(status);
        }
        return 0;
    }

    public void changeCoupons(long userId, int add) {
        WorldLegendWar war = LegendService.instance.getCurrentWar(userId);
        if (war == null) {
            LoggerService.error("legend_war reward coupon error user {} not join war", userId);
            return;
        }
        LegendWarFlagUser flag = this.findFlagUser(userId, war.getId());
        Assertion.notNull(flag, RPCErrorType.ErrorDataError, "user %d war %d flag user is null", userId, war.getId());
        Assertion.isTrue(flag.getCoupons(war.getStatus()) + add >= 0, RPCErrorType.ErrorFrequentOperation,"user %d war %d flag user coupons not enough", userId, war.getId());
        flag.addCoupons(war.getStatus(), add);
        this.updateFlag(flag);
    }

    public int getWinNum(long userId) {
        int num = 0;
        WorldLegendWar war = LegendService.instance.getCurrentWar(userId);
        if (war != null) {
            LegendWarFlagUser atk = this.findFlagUser(userId, war.getId());
            if (atk != null) {
                num = atk.getWinNumByStatus(war.getStatus());
            }
        }
        return num;
    }

    public boolean recordWinWar(long attacker, long defender) {
        WorldLegendWar war = LegendService.instance.getCurrentWar(attacker);
        if (war == null)
            return false;
        LegendWarFlagUser atk = this.findFlagUser(attacker, war.getId());
        if (atk == null)
            return false;
        int loopNum = atk.getLoopNumByStatus(war.getStatus());
        if (hasCounted(attacker, defender, war.getId(), war.getStatus(), loopNum)) {
            return true;
        } else {
            LegendWarFlagWin wf = new LegendWarFlagWin();
            wf.setAttacker(attacker);
            wf.setDefender(defender);
            wf.setWarId(war.getId());
            wf.setStatus(war.getStatus());
            wf.setLoopNum(loopNum);
            createFlag(wf);

            atk.addWinFight(war.getStatus());

            WorldLegendUserManager.getInstance().refreshUser(attacker);
        }
        this.updateFlag(atk);
        return false;
    }

    public void recordLoseWar(long defender) {
        WorldLegendWar war = LegendService.instance.getCurrentWar(defender);
        if (war == null)
            return;
        LegendWarFlagUser def = this.findFlagUser(defender, war.getId());
        if (def == null)
            return;
        def.addLoseFight(war.getStatus());
        this.updateFlag(def);
    }

    public void checkFlag(LegendWar war, long userId) {
        LegendUserInfo user = LegendService.instance.findLegendUser(userId);
        if (user == null)
            return;
        LegendWarFlagUser fu = this.findFlagUser(userId, war.getId());
        if (fu == null) {
            fu = new LegendWarFlagUser();
            fu.setUserId(userId);
            fu.setWarId(war.getId());
            fu.setServerId(user.getServerId());
            this.createFlag(fu);
        }

        if (user.hasAlliance()) {
            LegendWarFlagAlliance fa = this.findFlagAlliance(user.getAllianceId(), war.getId());
            if (fa == null) {
                fa = new LegendWarFlagAlliance();
                fa.setAllianceId(user.getAllianceId());
                fa.setServerId(user.getServerId());
                fa.setWarId(war.getId());
                this.createFlag(fa);
            }
        }

        LegendWarFlagServer fs = this.findFlagServer(war.getId(), user.getServerId());
        if (fs == null) {
            fs = new LegendWarFlagServer();
            fs.setWarId(war.getId());
            fs.setServerId(user.getServerId());
            this.createFlag(fs);
        }
    }

    public boolean hasCounted(long attacker, long defender, long warId, LegendWarStatus status, int loop) {
        return this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForInt("select count(1) from " + LegendWarFlagWin.EntryTableName + " where attacker=" + attacker
                + " and defender=" + defender + " and war_id=" + warId + " and status=" + status.id() + " and loop_num=" + loop) > 0;
    }

    public void sendTicker(Set<Long> attackers) {
        Map<Long, Integer> map = Maps.newHashMap();
        for (long userId : attackers) {
            if (userId == UserInfo.ADMIN_USER || userId == UserInfo.NPC_USER || userId == UserInfo.NO_USER)
                continue;
            WorldLegendUser atk = WorldLegendUserManager.getInstance().getUserRead(userId);
            LoggerService.debug("lw sendTicker userId :{} atk.getWinNum :{},WarTicker :{}",atk.getId(),atk.getWinNum(),GlobalConf.instance.getLegendWarTicker());
            if (atk.getWinNum() > 0 && atk.getWinNum() % GlobalConf.instance.getLegendWarTicker() == 0) {
                map.put(atk.getId(), atk.getWinNum());
            }

            RPCLWTicker.Response msg = new RPCLWTicker.Response();
            msg.tickerType = TickerNoticeType.LegendWarWin.id();
            msg.str1 = "#" + atk.getServerId() + " " + atk.getName();
            if (atk.hasAlliance()) {
                WorldLegendAlliance alli = WorldLegendAllianceManager.getInstance().getAllianceRead(atk.getAllianceId());
                if (alli != null) {
                    msg.str1 = "#" + atk.getServerId() + "(" + alli.getShortName() + ")" + atk.getName();
                }
            }
            msg.str2 = atk.getWinNum() + "";
        }
        if (map.size() == 0)
            return;
        int maxNum = GameUtility.max(Lists.newArrayList(map.values()));
        List<Long> users = Lists.newArrayList();
        for (Entry<Long, Integer> ent : map.entrySet()) {
            if (ent.getValue() == maxNum) {
                users.add(ent.getKey());
            }
        }
        Collections.shuffle(users);
        long userId = users.get(0);
        WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(userId);
        WorldLegendWar war = WorldLegendWarManager.getInstance().getWarRead(user.getJoinWarId());
        if(war == null){
            LoggerService.error("sendTicker error war is null warId :{}", user.getJoinWarId());
        }
        if(Time.nowLong() - user.getSendTickerTime() < 5 * Time.Minute) {
        	LoggerService.debug("sendTicker LegendWarWin Time not enough user :{},time :{}",user.getId(),user.getSendTickerTime());
        	return;
        }
        user.setSendTickerTime(Time.nowLong());
        List<Integer> servers = war.getServers();
        for (int serverId : servers) {
            RPCLWTicker.Response msg = new RPCLWTicker.Response();
            msg.tickerType = TickerNoticeType.LegendWarWin.id();
            msg.str1 = "#" + user.getServerId() + " " + user.getName();
            if (user.hasAlliance()) {
                WorldLegendAlliance alli = WorldLegendAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
                if (alli != null) {
                    msg.str1 = "#" + user.getServerId() + "(" + alli.getShortName() + ")" + user.getName();
                }
            }
            msg.str2 = user.getWinNum() + "";
            msg.success = true;
            msg.sid = 0;
            msg.str4 = String.valueOf(user.getId());
            WorldLegendMessageManager.instance.sendToServer(serverId, msg);
            LoggerService.debug("sendTicker LegendWarWin user:{},winNum:{},toServer :{}",user.getId(),user.getWinNum(),serverId);
        }
    }

    public void logBattleLog(long userId, LegendMapNode mapNode, Map<Long, Map<Integer, Integer>> woundedSoliderMap, Map<Long, Map<Integer, Integer>> killSoliderMap) {
        if (userId == UserInfo.NPC_USER || userId == UserInfo.NO_USER)
            return;
        long warId = mapNode.getWarId();
        WorldLegendWar war = WorldLegendWarManager.getInstance().getWarRead(warId);
        if (war == null) {
            return;
        }
        LegendWarStatus status = null;
        if (war.getStatus() == LegendWarStatus.Fight1 || war.getStatus() == LegendWarStatus.Wait2) {
            status = LegendWarStatus.Fight1;
        } else if (war.getStatus() == LegendWarStatus.Fight2 || war.getStatus() == LegendWarStatus.Wait3) {
            status = LegendWarStatus.Fight2;
        } else if (war.getStatus() == LegendWarStatus.Fight3 || war.getStatus() == LegendWarStatus.Wait4) {
            status = LegendWarStatus.Fight3;
        } else if (war.getStatus() == LegendWarStatus.Fight4 || war.getStatus() == LegendWarStatus.WaitFinish) {
            status = LegendWarStatus.Fight4;
        } else {
            return;
        }
        WorldLegendUser wu = WorldLegendUserManager.getInstance().getUserRead(userId);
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
        if (wound == 0 && kill == 0) {
            return;
        }
        LegendWarBattleLog log = new LegendWarBattleLog();
        log.setUserId(userId);
        log.setWarId(warId);
        log.setStatus(status);
        log.setWoundCount(wound);
        log.setKillCount(kill);
        log.setServerId(wu.getServerId());
        this.storageManager.create(log);
    }

}
