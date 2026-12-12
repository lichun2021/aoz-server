package com.camelgames.crosskingdomwarserver.service;

import java.util.Collections;
import java.util.List;

import com.camelgames.crosskingdomwarserver.GameStorageManager;
import com.camelgames.crosskingdomwarserver.world.WorldMessage;
import com.camelgames.crosskingdomwarserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.GameEnums.GameCountryFlag;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarTimeManager;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomAlliance;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomServer;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomServerExt;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWar;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar.RPCCrossKingdomWarDeclare;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCrossKingdomWarSimpleInfo;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class CrossKingdomWarService {

    public static CrossKingdomWarService instance;

    protected GameStorageManager storageManager;

    public CrossKingdomWarService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(CrossKingdomWar war) {
        this.storageManager.create(war);
    }

    public void update(CrossKingdomWar war) {
        this.storageManager.update(war);
    }

    public CrossKingdomWar findWar(long warId) {
        return this.storageManager.get(CrossKingdomWar.class, warId);
    }

    public void onBootstrap() {
    }

    public List<ViewCrossKingdomWarSimpleInfo> randomEnemyList(int atkSvrId) {
        List<ViewCrossKingdomWarSimpleInfo> views = Lists.newArrayList();
        CrossKingdomServer atkSvr = CrossKingdomServerService.instance.findServer(atkSvrId);
        CrossKingdomServerExt atkSvrExt = CrossKingdomServerService.instance.findServerExt(atkSvrId);
        if (atkSvr == null || atkSvrExt == null || !atkSvrExt.isOpenCrossWar())
            return views;
        // 根据势力值分组
        List<Integer> allSvrs = this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + CrossKingdomServerExt.EntryTableName
                + " where open_cross_war=1 order by xp desc", Integer.class);
        List<Integer> group = findGroup(allSvrs, GlobalConf.instance.getKingdomCrossWarGroupNum(), atkSvrId);

        List<Integer> enemySvrs = Lists.newArrayList(atkSvrExt.getPool());
        Collections.shuffle(enemySvrs);
        for (int defSvrId : group) {
            if (enemySvrs.contains(defSvrId))
                continue;
            enemySvrs.add(defSvrId);
        }
        for (int defSvrId : enemySvrs) {
            if (views.size() >= 3 || defSvrId == atkSvrId)
                continue;
            CrossKingdomServer defSvr = CrossKingdomServerService.instance.findServer(defSvrId);
            CrossKingdomServerExt defSvrExt = CrossKingdomServerService.instance.findServerExt(defSvrId);
            if (defSvr == null || defSvrExt == null)
                continue;
            long warTime = CrossKingdomWarDeclareService.getWarTimeIn2Svr(atkSvrId, defSvrId);
            if (warTime > CrossKingdomWarTimeManager.BattleTimeZero) {
                ViewCrossKingdomWarSimpleInfo view = new ViewCrossKingdomWarSimpleInfo();
                CrossKingdomAlliance alli = CrossKingdomAllianceService.instance.findById(defSvr.getKingdomAllianceId());
                if (alli == null)
                    continue;
                view.attack = false;
                view.serverId = defSvr.getId();
                view.allianceId = alli.getId();
                view.allianceShortName = alli.getShortName();
                view.allianceName = alli.getName();
                view.inBattle = false;
                view.timeLeft = (int) ((warTime - Time.nowLong()) / Time.Second);
                view.xpRank = CrossKingdomServerService.instance.getXpRank(defSvr.getId());
                view.xp = defSvrExt.getXp();
                view.startTime = (int) (warTime / Time.Second);
                view.winRate = defSvrExt.getWinRate();
                view.kingAlliPower = defSvr.getKingAlliPower();
                if (defSvr.getKingdomFlag() == 0) {
                    view.serverFlag = GameCountryFlag.US.id();
                } else {
                    view.serverFlag = defSvr.getKingdomFlag();
                }
                view.kingdomName = defSvr.getKingdomName();
                view.kingName = defSvr.getKingName();
                views.add(view);
            }
        }
        return views;
    }

    /**
     * 特别地，在玩家打开宣战界面或宣战失败的时候进行判断，若当前列表内的3个王国均已经在本周期内被其他王国宣战，则按以上算法生成新的列表。若组内所有王国均已在本周期内被宣战，则扩展到相邻的组别搜寻，以此类推，直到形成可用的宣战列表。
     * 若所有王国在本周期内均已被宣战过，则列表为空，显示字符串： 暂无可宣战对象
     */
    public static List<Integer> findGroup(List<Integer> pools, int n, int serverId) {
        List<List<Integer>> list = Lists.newArrayList();
        int m = pools.size() / n;
        for (int i = 0; i < m - 1; i++) {
            list.add(pools.subList(i * n, i * n + n));
        }
        list.add(pools.subList(Math.max(0, (m - 1) * n), pools.size()));

        List<Integer> ret = Lists.newArrayList();

        int index = 0;
        for (List<Integer> temp : list) {
            if (temp.contains(serverId))
                break;
            index++;
        }

        for (int i = 0; i <= 100000; i++) {
            int leftInd = index - i;
            if (leftInd >= 0) {
                ret.addAll(list.get(leftInd));
            }
            int rightInd = index + i;
            if (leftInd == rightInd)
                continue;
            if (rightInd < list.size()) {
                ret.addAll(list.get(rightInd));
            }
            if (leftInd < 0 && rightInd >= list.size()) {
                break;
            }
        }

        return ret;
    }

    public void syncWar(CrossKingdomWar war, int sid) {
        RPCCrossKingdomWarDeclare.Response resp = new RPCCrossKingdomWarDeclare.Response();
        resp.success = true;
        resp.warId = war.getId();
        resp.attackServerId = war.getAttackServerId();
        resp.defendServerId = war.getDefendServerId();
        resp.startTime = war.getStartTime();
        resp.finishTime = war.getFinishTime();
        resp.weekStart = war.getWeekStart();
        resp.loopStart = war.getLoopStart();
        resp.openUser = war.getOpenUser();
        resp.createTime = war.getCreateTime();
        resp.attackAlliance = war.getAttackAlliance();
        resp.defendAlliance = war.getDefendAlliance();
        resp.status = war.getStatus().id();
        resp.attackOldXp = war.getAttackOldXp();
        resp.attackNewXp = war.getAttackNewXp();
        resp.defendOldXp = war.getDefendOldXp();
        resp.defendNewXp = war.getDefendNewXp();
        resp.scores = war.getScores();
        resp.attackKingId = war.getAttackKingId();
        resp.defendKingId = war.getDefendKingId();
        resp.declareMail = war.isDeclareMail();
        resp.remindMail = war.isRemindMail();
        resp.rewardMail = war.isRemindMail();
        resp.occupyMail = war.isOccupyMail();
        resp.result = war.getResult().id();
        resp.attackWinAllianceId = war.getAttackWinAllianceId();
        resp.defendWinAllianceId = war.getDefendWinAllianceId();
        resp.userId = war.getOpenUser();
        resp.sid = sid;

        for (int serverId : war.getBattleServers()) {
            WorldMessage msg = new WorldMessage();
            msg.setServerId(serverId);
            msg.setData(resp);
            WorldMessageManager.instance.commitToSend(msg);
        }
    }

}
