package com.camelgames.doomsdayserver.threekingdom.schedules;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.ServerEnums;
import com.camelgames.doomsdayserver.bean.activity.common.threekingdom.ThreeKingdomActivityConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarMailManager;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendAlliInfo;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OfflineMsgService;
import com.camelgames.doomsdayserver.service.activity.common.threekingdom.ThreeKingdomActivityManager;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.rank.Ranking;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomDataManager;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomDbToolManager;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomMailManager;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomService;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAct;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomActServer;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAlliInfo;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicLong;

public class UpdateThreeKingdomActServerEvent extends ScheduleEvent {
    private static AtomicLong counter = new AtomicLong(0);

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }

        long i = counter.incrementAndGet() % 2;
        if (i == 0) {
            sendMails();
        } else {
            initAllianceInfoToCenterDb();
        }
    }

    /**
     * 每个活动只同步一次前N名可以参加战斗的ThreeKingdomAlliInfo,减少数据量
     */
    private void initAllianceInfoToCenterDb() {
        String getActServerSql = "select * from " + ThreeKingdomActServer.EntryTableName + " where server_id=" + ConstantConfig.server_id;
        List<ThreeKingdomActServer> actSvrList = ThreeKingdomDbToolManager.instance.getReadDbTool().queryList(getActServerSql,ThreeKingdomActServer.class, new Object[]{});
        for (ThreeKingdomActServer actSvr : actSvrList) {
            if (actSvr.getInitTime() > 0) {
                //LoggerService.debug("Game syn three kingdom alliance db complete,sid:{}", actSvr.getServerId());
                continue;
            }
            ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(actSvr.getActId());
            if (conf == null) {
                LoggerService.debug("Game syn three kingdom alliance conf is null,sid:{}", actSvr.getServerId());
                continue;
            }
            ThreeKingdomAct act = ThreeKingdomDataManager.instance.getActById(actSvr.getActId());
            if (act == null || act.getPreviewTime() > Time.nowLong()) {
                LoggerService.debug("Game syn three kingdom alliance act is null or not in PreviewTime():{}, act.getPreviewTime():{}", actSvr.getServerId(),act!=null?act.getPreviewTime():"act is null");
                continue;
            }
            Map<Long, ViewLegendAlliInfo> topMap = Maps.newHashMap();
            int canJoinAlliSize = getCanJoinAlliSize(conf);
            List<RankUnit> units = RankingManager.instance.get(RankInfoType.AlliancePower).topN(canJoinAlliSize);
            for (RankUnit unit : units) {
                if (unit.getScore() == Ranking.DefaultScore || topMap.size() >= conf.getAlliSize()) {
                    break;
                }
                ViewLegendAlliInfo info = LegendWarService.instance.createLegendAlliInfo(unit.getId());
                if (info == null) {
                    continue;
                }
                topMap.put(info.id, info);
            }
            Map<Long, ThreeKingdomAlliInfo> oldInfoMap = ThreeKingdomDbToolManager.instance.findAlliMap(ConstantConfig.server_id);
            Map<Long, ThreeKingdomAlliInfo> infoMap = ThreeKingdomDbToolManager.instance.findAlliMap(topMap.keySet());
            for (Entry<Long, ViewLegendAlliInfo> e: topMap.entrySet()) {
                ThreeKingdomAlliInfo info = infoMap.get(e.getKey());
                if (info == null) {
                    info = new ThreeKingdomAlliInfo();
                    info.fillData(topMap.get(e.getKey()));
                    ThreeKingdomDbToolManager.instance.createThreeKingdomAlliInfo(info);
                } else {
                    info.fillData(topMap.get(e.getKey()));
                    ThreeKingdomDbToolManager.instance.updateThreeKingdomAlliInfo(info);
                }
            }
            for (Entry<Long, ThreeKingdomAlliInfo> entry : oldInfoMap.entrySet()) {
                if (!topMap.containsKey(entry.getKey())) {
                    ThreeKingdomAlliInfo info = oldInfoMap.get(entry.getKey());
                    ThreeKingdomDbToolManager.instance.deleteThreeKingdomAlliInfo(info);
                }
            }

            actSvr.setInitTime(Time.nowLong());
            ThreeKingdomDbToolManager.instance.updateThreeKingdomActServer(actSvr);

            LoggerService.debug("Tk, Begin send alliance check.sid={}, time ={}", actSvr.getServerId(), LocalDateTime.now());
        }
    }

    private int getCanJoinAlliSize(ThreeKingdomActivityConf conf) {
        Integer myGroupIdx = conf.getServerMap().get(ConstantConfig.server_id);
        List<Integer> serverIds = conf.getServerGroupMap().get(myGroupIdx);
        int myGroupServerSize = serverIds != null ? serverIds.size() : 0;
        int canJoinAlliSize = conf.getTop60() + (conf.getAlliSize() - myGroupServerSize* conf.getTop60());
        return canJoinAlliSize;
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public void sendMails() {
        List<ThreeKingdomActServer> actSvrList = ThreeKingdomDbToolManager.instance.getReadDbTool().queryList("select * from " + ThreeKingdomActServer.EntryTableName + " where server_id=" + ConstantConfig.server_id,
                ThreeKingdomActServer.class, new Object[]{});
        for (ThreeKingdomActServer actSvr : actSvrList) {
            ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(actSvr.getActId());
            if (conf == null) {
                continue;
            }
            ThreeKingdomAct act = ThreeKingdomDataManager.instance.getActById(actSvr.getActId());
            if(act==null){
                continue;
            }
            long now = Time.nowLong();
            if (actSvr.getPreviewMailTime() == 0) {
                boolean res = ThreeKingdomMailManager.sendActivityOpenMail(act, conf);
                if(res) {
                    List<Long> userList = CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id);
                    for (Long userId : userList) {
                        OfflineMsgService.instance.recordMessage(userId, ServerEnums.NoticeType.ThreeKingdomOpen, null);
                    }
                    actSvr.setPreviewMailTime(now);
                    ThreeKingdomDbToolManager.instance.updateThreeKingdomActServer(actSvr);
                }
            } else if(act.getActStatus() == GameEnums.ThreeKingdomStatus.FINAL1PREPARE && actSvr.getGroupResultMailTime() == 0 && act.isFinal1Prepared()){
                ThreeKingdomMailManager.sendGroupResultRewardMail(act, conf);
                ThreeKingdomMailManager.sendGroupChoosedAllisMail(act, conf);

                actSvr.setGroupResultMailTime(Time.nowLong());
                ThreeKingdomDbToolManager.instance.updateThreeKingdomActServer(actSvr);
            } else if(act.getActStatus() == GameEnums.ThreeKingdomStatus.RESULT && actSvr.getSettleMailTime() == 0 && act.isResultPrepared()) {
                LoggerService.debug("threekingdom UpdateThreeKingdomActServerEvent send settle mail");
                ThreeKingdomMailManager.sendFinalResultRewardMail(act, conf);
                ThreeKingdomMailManager.sendFinalResAllisMail(act, conf);
                actSvr.setSettleMailTime(Time.nowLong());
                ThreeKingdomDbToolManager.instance.updateThreeKingdomActServer(actSvr);
            } else if(act.getActStatus() == GameEnums.ThreeKingdomStatus.RESULT && actSvr.getSendOtherRwdTime() == 0 && act.isResultPrepared() && act.isSendOtherRwsPrepared()) {
                LoggerService.debug("threekingdom UpdateThreeKingdomActServerEvent send personal unrecieve reward mail");
                ThreeKingdomMailManager.sendPersonalPhaseMail(act, conf);
                ThreeKingdomMailManager.sendPersonalScoreMail(act, conf);
                ThreeKingdomService.instance.sendHuntTreasure(act, conf);
                actSvr.setSendOtherRwdTime(Time.nowLong());
                ThreeKingdomDbToolManager.instance.updateThreeKingdomActServer(actSvr);

            }
        }
    }
}
