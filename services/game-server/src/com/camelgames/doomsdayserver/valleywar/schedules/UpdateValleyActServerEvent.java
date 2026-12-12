package com.camelgames.doomsdayserver.valleywar.schedules;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameEnums.ValleyActAlliGrade;
import com.camelgames.doomsdayserver.GameEnums.ValleyActStatus;
import com.camelgames.doomsdayserver.GameEnums.ValleyWarMail;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarMailManager;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendAlliInfo;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OfflineMsgService;
import com.camelgames.doomsdayserver.service.activity.common.ValleyWarActivityManager;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.rank.Ranking;
import com.camelgames.doomsdayserver.valleywar.ValleyWarDataManager;
import com.camelgames.doomsdayserver.valleywar.ValleyWarDbToolManager;
import com.camelgames.doomsdayserver.valleywar.ValleyWarMailManager;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAct;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyActServer;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAlliInfo;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyGrade;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;
import com.ibm.icu.util.Calendar;

public class UpdateValleyActServerEvent extends ScheduleEvent {
    public static AtomicLong counter = new AtomicLong(0);

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }

        long i = counter.incrementAndGet() % 2;
        if (i == 0) {
            initGrade();
        } else {
            sendMails();
        }
    }
    
    /**
     * 每个活动只同步一次前N名可以参加战斗的ValleyAlliInfo,ValleyGrade信息,减少数据量
     */
    private void initGrade() {
        List<ValleyActServer> actSvrList = ValleyWarDbToolManager.instance.getReadDbTool().queryList("select * from " + ValleyActServer.EntryTableName + " where server_id=" + ConstantConfig.server_id,
                ValleyActServer.class, new Object[] {});
        for (ValleyActServer actSvr : actSvrList) {
            if (actSvr.getInitTime() > 0) {
                continue;
            }
            ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(actSvr.getActId());
            if (conf == null) {
                continue;
            }
            ValleyAct act = ValleyWarDataManager.instance.getActById(actSvr.getActId());
            if (act == null || act.getPreviewTime() > Time.nowLong()) {
                continue;
            }
            Map<Long, ViewLegendAlliInfo> topMap = Maps.newHashMap();
            List<RankUnit> units = RankingManager.instance.get(RankInfoType.AlliancePower).topN(200);
            for (RankUnit unit : units) {
                if (unit.getScore() == Ranking.DefaultScore || topMap.size() >= conf.getTopN()) {
                    break;
                }
                ViewLegendAlliInfo info = LegendWarService.instance.createLegendAlliInfo(unit.getId());
                if (info == null) {
                    continue;
                }
                topMap.put(info.id, info);
            }
            Map<Long, ValleyAlliInfo> infoMap = ValleyWarDbToolManager.instance.findAlliMap(topMap.keySet());
            for (long allianceId : topMap.keySet()) {
                ValleyAlliInfo info = infoMap.get(allianceId);
                if (info == null) {
                    info = new ValleyAlliInfo();
                    info.fillData(topMap.get(allianceId));
                    ValleyWarDbToolManager.instance.createValleyAlliInfo(info);
                } else {
                    info.fillData(topMap.get(allianceId));
                    ValleyWarDbToolManager.instance.updateValleyAlliInfo(info);
                }

                ValleyGrade grade = new ValleyGrade();
                grade.setAllianceId(allianceId);
                grade.setActId(actSvr.getActId());
                grade.setGrade(ValleyActAlliGrade.Group.id());
                grade.setAlliGroup(conf.getServerMap().get(ConstantConfig.server_id));
                grade.setServerId(ConstantConfig.server_id);
                ValleyWarDbToolManager.instance.createGrade(grade);
            }

            actSvr.setInitTime(Time.nowLong());
            ValleyWarDbToolManager.instance.updateValleyActServer(actSvr);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public void sendMails() {
        List<ValleyActServer> actSvrList = ValleyWarDbToolManager.instance.getReadDbTool().queryList("select * from " + ValleyActServer.EntryTableName + " where server_id=" + ConstantConfig.server_id,
                ValleyActServer.class, new Object[] {});
        for (ValleyActServer actSvr : actSvrList) {
            ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(actSvr.getActId());
            if (conf == null) {
                continue;
            }
            ValleyAct act = ValleyWarDataManager.instance.getActById(actSvr.getActId());
            long now = Time.nowLong();
            if (actSvr.getPreviewMailTime() == 0) {
                List<ValleyAlliInfo> infos = ValleyWarDbToolManager.instance.findValleyAlliInfo(act.getActId(), ConstantConfig.server_id, conf.getServerMap().get(ConstantConfig.server_id));
                if (infos.size() == conf.getTopN()) {
                    ValleyWarMailManager.sendOpenMail(act, conf);
                    List<Long> userList = CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id);
                    for (Long userId : userList) {
                        OfflineMsgService.instance.recordMessage(userId, NoticeType.valleyOpen, null);
                    }
                    actSvr.setPreviewMailTime(now);
                    ValleyWarDbToolManager.instance.updateValleyActServer(actSvr);
                }
            } else if (act.inGroupStage(now) && actSvr.getPreviewStartMailTime() == 0) {
//                ValleyWarMailManager.sendPreAllisMail(act, conf);
                actSvr.setPreviewStartMailTime(Time.nowLong());
                ValleyWarDbToolManager.instance.updateValleyActServer(actSvr);
            } else if (act.isTop32Prepared() && actSvr.getGroupResultMailTime() == 0) {
                ValleyWarMailManager.sendPreAllisRewardMail(act, conf);
                ValleyWarMailManager.sendNotiMail(act, conf, ValleyActAlliGrade.Top32.id(), ValleyWarMail.Group32);

                actSvr.setGroupResultMailTime(Time.nowLong());
                ValleyWarDbToolManager.instance.updateValleyActServer(actSvr);
            } else if (act.isTop16Prepared() && actSvr.getSixteenthFinalMailTime() == 0) {

                ValleyWarMailManager.battleResultMail(act, ValleyActAlliGrade.Top32.id(), conf, ValleyWarMail.Success32, ValleyWarMail.Fail32, conf.getFinalsRewardConfList().get(5), null, act
                        .getFinalStageDays().get(1));
//                ValleyWarMailManager.sendNotiMail(act, conf, ValleyActAlliGrade.Top32.id(), ValleyWarMail.Promotion);

                actSvr.setSixteenthFinalMailTime(Time.nowLong());
                ValleyWarDbToolManager.instance.updateValleyActServer(actSvr);
            } else if (act.isTop8Prepared() && actSvr.getEighthFinalMailTime() == 0) {
                ValleyWarMailManager.battleResultMail(act, ValleyActAlliGrade.Top16.id(), conf, ValleyWarMail.Success16, ValleyWarMail.Fail16, conf.getFinalsRewardConfList().get(4), null, act
                        .getFinalStageDays().get(3));
//                ValleyWarMailManager.sendNotiMail(act, conf, ValleyActAlliGrade.Top16.id(), ValleyWarMail.Promotion);

                actSvr.setEighthFinalMailTime(Time.nowLong());
                ValleyWarDbToolManager.instance.updateValleyActServer(actSvr);
            } else if (act.isTop4Prepared() && actSvr.getQuarterFinalMailTime() == 0) {
                ValleyWarMailManager.battleResultMail(act, ValleyActAlliGrade.Top8.id(), conf, ValleyWarMail.Success8, ValleyWarMail.Fail8, conf.getFinalsRewardConfList().get(3), null, act
                        .getFinalStageDays().get(5));
//                ValleyWarMailManager.sendNotiMail(act, conf, ValleyActAlliGrade.Top8.id(), ValleyWarMail.Promotion);

                actSvr.setQuarterFinalMailTime(Time.nowLong());
                ValleyWarDbToolManager.instance.updateValleyActServer(actSvr);
            } else if (act.isTop2Prepared() && actSvr.getSemiFinalMailTime() == 0) {
                ValleyWarMailManager.battleResultMail(act, ValleyActAlliGrade.Top4.id(), conf, ValleyWarMail.Success4, ValleyWarMail.Fail4, conf.getFinalsRewardConfList().get(2), null, act
                        .getFinalStageDays().get(7));
//                ValleyWarMailManager.sendNotiMail(act, conf, ValleyActAlliGrade.Top4.id(), ValleyWarMail.Promotion);

                actSvr.setSemiFinalMailTime(Time.nowLong());
                ValleyWarDbToolManager.instance.updateValleyActServer(actSvr);
            } else if (act.isChampionPrepared() && actSvr.getFinalMailTime() == 0) {
                ValleyWarMailManager.battleResultMail(act, ValleyActAlliGrade.Top2.id(), conf, ValleyWarMail.ChampionReward, ValleyWarMail.Fail2, conf.getFinalsRewardConfList().get(1), conf
                        .getFinalsRewardConfList().get(0), act.getFinalStageDays().get(9));
                ValleyWarMailManager.sendFinalMail(act, conf);
                actSvr.setFinalMailTime(Time.nowLong());
                ValleyWarDbToolManager.instance.updateValleyActServer(actSvr);
            } else if (act.isChampionPrepared() && actSvr.getSettleMailTime() == 0) {
                ValleyWarMailManager.sendSettleMail(act, conf);
                ValleyWarMailManager.sendPersonalScoreMail(act, conf);
                actSvr.setSettleMailTime(Time.nowLong());
                ValleyWarDbToolManager.instance.updateValleyActServer(actSvr);
            }
        }
    }
}
