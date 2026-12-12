package com.camelgames.doomsdayserver.cross;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.allibattle.AlliBattleAppointment;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.bean.AlliBattleBestWar;
import com.camelgames.doomsdayserver.cross.bean.AlliBattleRecommentWar;
import com.camelgames.doomsdayserver.cross.bean.CrossAlliance;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceExt;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliBattleLive;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.service.AlliBattleFlagService;
import com.camelgames.doomsdayserver.service.AlliBattleLiveService;
import com.camelgames.storage.RamCache;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class AlliBattleLiveManager {

    public static AlliBattleLiveManager instance = new AlliBattleLiveManager();

    private LinkedHashMap<Long, AlliBattle> recommentWarMap = Maps.newLinkedHashMap();
    private Map<Long, Integer> watchMap = Maps.newHashMap();
    private LinkedHashMap<Long, AlliBattle> bestWars = Maps.newLinkedHashMap();
    private Map<Long, AlliBattle> appointmentWarMap = Maps.newHashMap();
    private RamCache cache = new RamCache("AlliBattleLiveManager");
    private Map<Long, CrossAlliance> alliMap = Maps.newHashMap();
    private Map<Long, CrossAllianceExt> alliExtMap = Maps.newHashMap();

    private Map<Long, AlliBattle> loadAppointmentWars() {
        Map<Long, AlliBattle> ret = Maps.newHashMap();
        List<Long> appointmentWars = AlliBattleFlagService.instance.findAppointmentWars();
        if (appointmentWars.size() > 0) {
            List<AlliBattle> wars = AlliBattleDBToolManager.instance.getReadDbTool().queryList("select * from " + AlliBattle.EntryTableName + " where id in (" + GameUtility.convertListToString(
                    appointmentWars) + ") and declare_time>=" + (Time.nowLong() - Time.Hour), AlliBattle.class, new Object[] {});
            for (AlliBattle war : wars) {
                ret.put(war.getId(), war);
            }
        }
        return ret;
    }

    public void loadWar() {
        if (AlliBattleLiveOpenManager.instance.getOpenLiveFlag() == 0) {
            return;
        }
        this.recommentWarMap = loadFromDb("select war_id from " + AlliBattleRecommentWar.EntryTableName);
        this.bestWars = loadFromDb("select war_id from " + AlliBattleBestWar.EntryTableName);
        this.appointmentWarMap = loadAppointmentWars();

        Set<Long> alliIds = Sets.newHashSet();
        for (AlliBattle war : this.recommentWarMap.values()) {
            alliIds.add(war.getAttackAllianceId());
            alliIds.add(war.getDefendAllianceId());
        }
        for (AlliBattle war : this.bestWars.values()) {
            alliIds.add(war.getAttackAllianceId());
            alliIds.add(war.getDefendAllianceId());
        }
        for (AlliBattle war : this.appointmentWarMap.values()) {
            alliIds.add(war.getAttackAllianceId());
            alliIds.add(war.getDefendAllianceId());
        }

        JdbcDBTool dbTool = AlliBattleDBToolManager.instance.getReadDbTool();
        List<CrossAlliance> alliList = Lists.newArrayList();
        List<CrossAllianceExt> alliExtList = Lists.newArrayList();
        if (alliIds.size() > 0) {
            alliList = dbTool.queryList("select * from " + CrossAlliance.EntryTableName + " where id in (" + GameUtility.convertListToString(alliIds) + ")", CrossAlliance.class, new Object[] {});
            alliExtList = dbTool.queryList("select * from " + CrossAllianceExt.EntryTableName + " where id in (" + GameUtility.convertListToString(alliIds) + ")", CrossAllianceExt.class,
                    new Object[] {});
        }
        for (CrossAlliance ca : alliList) {
            this.alliMap.put(ca.getId(), ca);
        }
        for (CrossAllianceExt cae : alliExtList) {
            this.alliExtMap.put(cae.getId(), cae);
        }
    }

    private LinkedHashMap<Long, AlliBattle> loadFromDb(String sql) {
        JdbcDBTool dbTool = AlliBattleDBToolManager.instance.getReadDbTool();
        LinkedHashMap<Long, AlliBattle> ret = Maps.newLinkedHashMap();
        List<Long> warIds = dbTool.getJdbcTemplate().queryForList(sql, Long.class);
        if (warIds.size() > 0) {
            List<AlliBattle> wars = dbTool.queryList("select * from " + AlliBattle.EntryTableName + " where id in (" + GameUtility.convertListToString(warIds) + ")", AlliBattle.class,
                    new Object[] {});
            Map<Long, AlliBattle> warMap = Maps.newHashMap();
            for (AlliBattle war : wars) {
                warMap.put(war.getId(), war);
            }
            for (long warId : warIds) {
                ret.put(warId, warMap.get(warId));
            }
        }
        return ret;
    }

    public AlliBattle findRecommentWar(long warId) {
        return this.recommentWarMap.get(warId);
    }

    public AlliBattle findAppointmentWar(long warId) {
        return this.appointmentWarMap.get(warId);
    }

    public void addAppointmentWar(AlliBattle war) {
        this.appointmentWarMap.put(war.getId(), war);
    }

    public List<ViewAlliBattleLive> queryRecommend(long userId) {
        long now = Time.nowLong();
        List<ViewAlliBattleLive> list = Lists.newArrayList();
        for (AlliBattle war : recommentWarMap.values()) {
            if (list.size() >= GlobalConf.instance.getAlliBattleLiveNum())
                continue;
            ViewAlliBattleLive view = createViewAlliBattleLive(war, userId);
            if (view != null) {
                list.add(view);
            }
        }
        return list;
    }

    public List<ViewAlliBattleLive> queryBest() {
        long now = Time.nowLong();
        List<ViewAlliBattleLive> list = Lists.newArrayList();
        for (AlliBattle war : bestWars.values()) {
            if (list.size() >= GlobalConf.instance.getAlliBattleLiveNum() || war.getEndTime() == 0)
                continue;
            ViewAlliBattleLive view = new ViewAlliBattleLive();
            view.atk = createViewAlli(war.getAttackAllianceId());
            view.def = createViewAlli(war.getDefendAllianceId());
            if (view.atk == null || view.def == null) {
                continue;
            }
            view.warId = war.getId();
            view.inBattle = false;
            view.timeLeft = (int) ((war.getEndTime() - war.getDeclareTime()) / Time.Second);
            view.win = war.isAttackWin();
            view.watchNum = war.getReplayNum();
            view.live = false;
            view.mapIndex = war.getMapIndex();
            list.add(view);
        }
        return list;
    }

    private ViewAlliance createViewAlli(long allianceId) {
        ViewAlliance view = null;
        String key = "ViewAllianceAllibattlLive" + allianceId;
        Object obj = cache.get(key);
        if (obj != null) {
            view = (ViewAlliance) obj;
        } else {
            CrossAlliance ca = this.alliMap.get(allianceId);
            if (ca != null) {
                view = new ViewAlliance();
                view.id = allianceId;
                view.serverId = ca.getServerId();
                view.name = ca.getName();
                view.shortName = ca.getShortName();
                view.flag = ca.getAllianceCustomFlagStr();
                CrossAllianceExt ext = this.alliExtMap.get(allianceId);
                int score = (int) (ext == null ? 0 : ext.getScore());
                view.crossWarScore = score;
                view.crossWarRank = AlliBattleDBToolManager.instance.getReadDbTool().getJdbcTemplate().queryForInt("select count(1) from " + CrossAllianceExt.EntryTableName + " where score>" + score)
                        + 1;
                view.globalChallengerRank = AlliBattleChallengerManager.instance.getAlliChallenger(allianceId, score);
            }
            if (view != null) {
                cache.set(key, obj);
            }
        }
        return view;
    }

    public void updateReplayNum(long warId, int replayNum) {
        AlliBattle r = recommentWarMap.get(warId);
        if (r != null) {
            r.setReplayNum(replayNum);
        }

        AlliBattle b = bestWars.get(warId);
        if (b != null) {
            b.setReplayNum(replayNum);
        }
    }

    public void updateRecommentWar(AlliBattle war) {
        if (this.recommentWarMap.containsKey(war.getId())) {
            this.recommentWarMap.put(war.getId(), war);
        }
    }

    public List<ViewAlliBattleLive> queryAppointment(long userId) {
        List<ViewAlliBattleLive> list = Lists.newArrayList();
        List<AlliBattleAppointment> appointList = AlliBattleLiveService.instance.findAppointments(userId);
        List<Long> appointmentIds = Lists.newArrayList();
        for (AlliBattleAppointment temp : appointList) {
            appointmentIds.add(temp.getWarId());
        }
        for (AlliBattle war : this.appointmentWarMap.values()) {
            if (!appointmentIds.contains(war.getId())) {
                continue;
            }
            if (list.size() >= GlobalConf.instance.getAlliBattleLiveNum()) {
                continue;
            }
            ViewAlliBattleLive view = createViewAlliBattleLive(war, userId);
            if (view != null) {
                list.add(view);
            }
        }
        return list;
    }

    private ViewAlliBattleLive createViewAlliBattleLive(AlliBattle war, long userId) {
        long now = Time.nowLong();
        ViewAlliBattleLive view = new ViewAlliBattleLive();
        view.atk = createViewAlli(war.getAttackAllianceId());
        view.def = createViewAlli(war.getDefendAllianceId());
        if (view.atk == null || view.def == null) {
            return null;
        }
        view.warId = war.getId();
        view.inBattle = now >= war.getDeclareTime() + GlobalConf.instance.getAlliBattleLiveDelay();
        if (now <= war.getDeclareTime() + GlobalConf.instance.getAlliBattleLiveDelay()) {
            view.timeLeft = (int) (Math.abs(war.getStartTime() + GlobalConf.instance.getAlliBattleLiveDelay() - Time.nowLong()) / Time.Second);
        } else {
            view.timeLeft = (int) (Math.abs(war.getFinishTime() + GlobalConf.instance.getAlliBattleLiveDelay() - Time.nowLong()) / Time.Second);
        }
        view.watchNum = watchMap.containsKey(war.getId()) ? watchMap.get(war.getId()) : 0;
        view.appointmented = AlliBattleLiveService.instance.find(userId, war.getId()) != null;
        view.live = true;
        view.mapIndex = war.getMapIndex();
        return view;
    }

}
