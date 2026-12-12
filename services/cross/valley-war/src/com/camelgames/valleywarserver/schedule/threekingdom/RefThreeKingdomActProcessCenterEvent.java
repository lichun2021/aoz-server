package com.camelgames.valleywarserver.schedule.threekingdom;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ThreeKingdomStatus;
import com.camelgames.doomsdayserver.bean.activity.common.threekingdom.ThreeKingdomActivityConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAct;
import com.camelgames.tools.Time;
import com.camelgames.valleywarserver.schedule.ScheduleEvent;
import com.camelgames.valleywarserver.schedule.ScheduleEventManager;
import com.camelgames.valleywarserver.service.ValleywarSystemConfigService;
import com.camelgames.valleywarserver.service.threekingdom.ThreeKingdomCenterService;
import com.camelgames.valleywarserver.service.threekingdom.ThreeKingdomWarCenterManager;

import java.time.LocalDateTime;
import java.util.Map;

public class RefThreeKingdomActProcessCenterEvent extends ScheduleEvent {

    public RefThreeKingdomActProcessCenterEvent(int dividendNum) {
        super(Time.Minute / dividendNum);
    }

    @Override
    public void exec() {
        LoggerService.debug("RefThreeKingdomActProcessEvent ==== now:{}", LocalDateTime.now());
        if (ThreeKingdomWarCenterManager.instance.findMinBattleServer() != ConstantConfig.server_id) {
            LoggerService.error("RefThreeKingdomActProcessEvent min battler server {} != server_id {}", ThreeKingdomWarCenterManager.instance.findMinBattleServer(), ConstantConfig.server_id);
            ScheduleEventManager.instance.submit(new RefThreeKingdomActProcessCenterEvent(ValleywarSystemConfigService.instance.getRefreshDebugRadio()));
            return;
        }
        Map<Long, ThreeKingdomActivityConf> map = ThreeKingdomCenterService.instance.getConfList();

        //LoggerService.debug("tk conf map - act.getActMapSize() {}:", map.size());
        for (ThreeKingdomActivityConf conf : map.values()) {
            ThreeKingdomAct act = ThreeKingdomCenterService.instance.findThreeKingdomAct(conf.getId());
            if (act == null) {
                continue;
            }
            LoggerService.debug("Refresh ThreeKingdom Act : {}, Status : {}", act.getActId(), act.getActStatus());
            //产生grade
            if (!act.isGenedGrade()) {
                boolean genRes = ThreeKingdomCenterService.instance.processGenGrade(conf);
                if(genRes) {
                    act.setGenGradeTime(Time.nowLong());
                    ThreeKingdomCenterService.instance.update(act);
                }
                //产生小分组,战斗,和成员分布信息
            }  else if (act.isGenedGrade() && !act.isGroupStagePrepared() &&  act.getActStatus() == ThreeKingdomStatus.GROUP1 ) {
                boolean genGradeGroupRes = ThreeKingdomCenterService.instance.processGenGradeGroup(conf, act);
                ThreeKingdomCenterService.instance.initDefbuffInspire(act);
                if(genGradeGroupRes){
                    act.setGroupStagePrepared(true);
                    ThreeKingdomCenterService.instance.update(act);
                }
            } else if (act.getActStatus() == ThreeKingdomStatus.GROUP2 && !act.isGroup1DefPrepared()) {
                ThreeKingdomCenterService.instance.refWarNode(conf, act);
                ThreeKingdomCenterService.instance.setInspireActive(act);
                ThreeKingdomCenterService.instance.initDefbuffInspire(act);
                act.setGroup1DefPrepared(true);
                ThreeKingdomCenterService.instance.update(act);
            } else if (act.getActStatus() == ThreeKingdomStatus.GROUP3 && !act.isGroup2DefPrepared()) {
                ThreeKingdomCenterService.instance.refWarNode(conf, act);
                ThreeKingdomCenterService.instance.setInspireActive(act);
                ThreeKingdomCenterService.instance.initDefbuffInspire(act);
                act.setGroup2DefPrepared(true);
                ThreeKingdomCenterService.instance.update(act);
            } else if (act.getActStatus() == ThreeKingdomStatus.GROUP4 && !act.isGroup3DefPrepared()) {
                ThreeKingdomCenterService.instance.refWarNode(conf, act);
                ThreeKingdomCenterService.instance.setInspireActive(act);
                ThreeKingdomCenterService.instance.initDefbuffInspire(act);
                act.setGroup3DefPrepared(true);
                ThreeKingdomCenterService.instance.update(act);
            }  else if (act.getActStatus() == ThreeKingdomStatus.GROUP5 && !act.isGroup4DefPrepared()) {
                ThreeKingdomCenterService.instance.refWarNode(conf, act);
                ThreeKingdomCenterService.instance.setInspireActive(act);
                act.setGroup4DefPrepared(true);
                ThreeKingdomCenterService.instance.update(act);
                //进行结算并分积分第一天的分组
            } else if (act.getActStatus() == ThreeKingdomStatus.FINAL1PREPARE && !act.isFinal1Prepared()) {
                //计算小组赛战绩在本中心服执行分组
                boolean genFinalGroupSucc = ThreeKingdomCenterService.instance.processCalGruopWarAndGroupPointWar(conf, act);//依照小组赛成绩生成积分赛第一次分组
                if(genFinalGroupSucc) {
                    ThreeKingdomCenterService.instance.initDefbuffInspire(act);
                    act.setFinal1Prepared(true);
                    ThreeKingdomCenterService.instance.update(act);
                    //LoggerService.debug("tk generate 3 day 1th final processCalGruopWarAndGroupPointWar done.{}", LocalDateTime.now());
                }
            } else if (act.getActStatus() == ThreeKingdomStatus.FINAL1FIGHT && !act.isFinal1DefPrepared()) {
                ThreeKingdomCenterService.instance.refWarNode(conf, act);
                ThreeKingdomCenterService.instance.setInspireActive(act);
                act.setFinal1DefPrepared(true);
                ThreeKingdomCenterService.instance.update(act);
                //第三天分组准备,结算第一场积分赛成绩
            } else if (act.getActStatus() == ThreeKingdomStatus.FINAL2PREPARE && !act.isFinal2Prepared()) {
                boolean genFinalGroupScoreSuss = ThreeKingdomCenterService.instance.calFinalGroupScore(act, 1);//产生第三天分组准备
                if(genFinalGroupScoreSuss) {
                    ThreeKingdomCenterService.instance.saveFirstFinalRankData(conf, 1);
                }
                boolean genFinal2GroupSucc = ThreeKingdomCenterService.instance.processGroup2PointWar(conf, act,3);
                if(genFinalGroupScoreSuss && genFinal2GroupSucc) {
                    ThreeKingdomCenterService.instance.initDefbuffInspire(act);
                    act.setFinal2Prepared(true);
                    ThreeKingdomCenterService.instance.update(act);
                    //LoggerService.debug("tk generate 3 day 2th final prepare done.{}", LocalDateTime.now());
                }
            } else if (act.getActStatus() == ThreeKingdomStatus.FINAL2FIGHT && !act.isFinal2DefPrepared()) {
                ThreeKingdomCenterService.instance.refWarNode(conf, act);
                ThreeKingdomCenterService.instance.setInspireActive(act);
                act.setFinal2DefPrepared(true);
                ThreeKingdomCenterService.instance.update(act);
                //第五天分组准备,结算第二场积分赛分数
            }  else if (act.getActStatus() == ThreeKingdomStatus.FINAL3PREPARE && !act.isFinal3Prepared()) {
                boolean genFinalGroupScoreSuss = ThreeKingdomCenterService.instance.calFinalGroupScore(act, 3);//产生第5天分组准备
                if(genFinalGroupScoreSuss){
                    ThreeKingdomCenterService.instance.saveFirstFinalRankData(conf, 2);
                }
                boolean genFinal3GroupSucc = ThreeKingdomCenterService.instance.processGroup2PointWar(conf, act,5);
                if(genFinalGroupScoreSuss && genFinal3GroupSucc) {
                    ThreeKingdomCenterService.instance.initDefbuffInspire(act);
                    act.setFinal3Prepared(true);
                    ThreeKingdomCenterService.instance.update(act);
                    //LoggerService.debug("tk generate 3 day 3th final prepare done.{}", LocalDateTime.now());
                }

            } else if (act.getActStatus() == ThreeKingdomStatus.FINAL3FIGHT && !act.isFinal3DefPrepared()) {
                ThreeKingdomCenterService.instance.refWarNode(conf, act);
                ThreeKingdomCenterService.instance.setInspireActive(act);
                act.setFinal3DefPrepared(true);
                ThreeKingdomCenterService.instance.update(act);
                //结算第三场积分赛成绩
            } else if (act.getActStatus() == GameEnums.ThreeKingdomStatus.RESULT && !act.isResultPrepared()) {
                boolean genFinalGroupScoreSuss = ThreeKingdomCenterService.instance.calFinalGroupScore(act, 5);//产生计算最后两天的汇总成绩

                if (genFinalGroupScoreSuss) {
                    act.setResultPrepared(true);
                    ThreeKingdomCenterService.instance.update(act);
                    ThreeKingdomCenterService.instance.saveFirstFinalRankData(conf, 3);
                }

            }else if (act.getActStatus() == GameEnums.ThreeKingdomStatus.RESULT && act.isResultPrepared() && !act.isSendOtherRwsPrepared()) {
                act.setSendOtherRwsPrepared(true);
                ThreeKingdomCenterService.instance.update(act);

            }
        }


        ScheduleEventManager.instance.submit(new RefThreeKingdomActProcessCenterEvent(ValleywarSystemConfigService.instance.getRefreshDebugRadio()));

    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    @Override
    public void onFailed(Throwable e) {
        ScheduleEventManager.instance.submit(new RefThreeKingdomActProcessCenterEvent(ValleywarSystemConfigService.instance.getRefreshDebugRadio()));
    }
}
