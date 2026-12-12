package com.camelgames.valleywarserver.schedule;

import com.camelgames.doomsdayserver.GameEnums.ValleyActAlliGrade;
import com.camelgames.doomsdayserver.GameEnums.ValleyActStatus;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAct;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyGrade;
import com.camelgames.tools.Time;
import com.camelgames.valleywarserver.service.ValleyWarManager;
import com.camelgames.valleywarserver.service.ValleyWarService;

import java.util.List;
import java.util.Map;

public class RefActProcessEvent extends ScheduleEvent {

    public RefActProcessEvent() {
        super(Time.Minute);
    }

    @Override
    public void exec() {
        LoggerService.debug("RefActProcessEvent ====");
        if (ValleyWarManager.instance.findMinBattleServer() != ConstantConfig.server_id) {
            LoggerService.error("RefActProcessEvent min battler server {} != server_id {}", ValleyWarManager.instance.findMinBattleServer(), ConstantConfig.server_id);
            ScheduleEventManager.instance.submit(new RefActProcessEvent());
            return;
        }
        Map<Long, ValleyWarActivityConf> map = ValleyWarService.instance.getConfList();
        LoggerService.debug("act.getActStatus() {}:" + map.size());
        for (ValleyWarActivityConf conf : map.values()) {
            try {
                ValleyAct act = ValleyWarService.instance.findValleyAct(conf.getId());
                if (act == null) {
                    continue;
                }
                LoggerService.debug("act {} act.getActStatus() {}", act.getActId(), act.getActStatus());
                if (act.getActStatus() == ValleyActStatus.GROUP1 && !act.isGroupStagePrepared()) {
                    boolean caninit = true;
                    for (int serverGrop : conf.getServerGroupMap().keySet()) {
                        List<Long> allianceIdList = ValleyWarService.instance.getPreAlliancId(conf.getId(), ValleyActAlliGrade.Group.id(), serverGrop);
                        if (allianceIdList.size() != conf.getAlliSize()) {
                            LoggerService.error("allianceIdList.size error" + allianceIdList.size() + "__" + conf.getAlliSize());
                            caninit = false;
                            break;
                        }
                    }
                    if (caninit) {
                        for (int serverGrop : conf.getServerGroupMap().keySet()) {
                            List<Long> allianceIdList = ValleyWarService.instance.getPreAlliancId(conf.getId(), ValleyActAlliGrade.Group.id(), serverGrop);
                            LoggerService.debug("initValleyGroup :" + serverGrop + "_" + allianceIdList);
                            ValleyWarService.instance.initValleyGroup(conf, act, allianceIdList);
                            ValleyWarService.instance.initValleyWarInspire(act, allianceIdList);
                        }
                        act.setGroupStagePrepared(true);
                        ValleyWarService.instance.update(act);
                    }
                } else if (act.getActStatus() == ValleyActStatus.GROUP2 && !act.isGroup1DefPrepared()) {
                    ValleyWarService.instance.refValleyWarNode(conf, act);
                    ValleyWarService.instance.setValleyWarInspireActive(act);
                    act.setGroup1DefPrepared(true);
                    ValleyWarService.instance.update(act);
                } else if (act.getActStatus() == ValleyActStatus.GROUP3 && !act.isGroup2DefPrepared()) {
                    ValleyWarService.instance.refValleyWarNode(conf, act);
                    ValleyWarService.instance.setValleyWarInspireActive(act);
                    act.setGroup2DefPrepared(true);
                    ValleyWarService.instance.update(act);
                } else if (act.getActStatus() == ValleyActStatus.GROUP4 && !act.isGroup3DefPrepared()) {
                    ValleyWarService.instance.refValleyWarNode(conf, act);
                    ValleyWarService.instance.setValleyWarInspireActive(act);
                    act.setGroup3DefPrepared(true);
                    ValleyWarService.instance.update(act);
                } else if (act.getActStatus() == ValleyActStatus.GROUP5 && !act.isGroup4DefPrepared()) {
                  ValleyWarService.instance.refValleyWarNode(conf, act);
                    ValleyWarService.instance.setValleyWarInspireActive(act);
                    act.setGroup4DefPrepared(true);
                    ValleyWarService.instance.update(act);
                } else if (act.getActStatus() == ValleyActStatus.TOP32PREPARE && !act.isTop32Prepared()) {
                    for (int serverGrop : conf.getServerGroupMap().keySet()) {
                        Map<Integer, List<ValleyGrade>> gradeRanks = ValleyWarService.instance.finalPromotion(act, conf, serverGrop);
                        ValleyWarService.instance.initFinalValleyGroup(conf, act, gradeRanks);
                    }
                    ValleyWarService.instance.setValleyWarInspireActive(act);
                    act.setTop32Prepared(true);
                    ValleyWarService.instance.update(act);
                } else if (act.getActStatus() == ValleyActStatus.TOP32 && !act.isTop32DefPrepared()) {
                    ValleyWarService.instance.refValleyWarNode(conf, act);
                    ValleyWarService.instance.setValleyWarInspireActive(act);
                    act.setTop32DefPrepared(true);
                    ValleyWarService.instance.update(act);
                } else if (act.getActStatus() == ValleyActStatus.TOP16PREPARE && !act.isTop16Prepared()) {
                    for (int serverGrop : conf.getServerGroupMap().keySet()) {
                        List<Long> preTopN = ValleyWarService.instance.promotion(act, conf, serverGrop);
                        ValleyWarService.instance.initValleyGroup(conf, act, preTopN);
                    }
                    ValleyWarService.instance.setValleyWarInspireActive(act);
                    act.setTop16Prepared(true);
                    ValleyWarService.instance.update(act);
                } else if (act.getActStatus() == ValleyActStatus.TOP16 && !act.isTop16DefPrepared()) {
                    ValleyWarService.instance.refValleyWarNode(conf, act); 
                    ValleyWarService.instance.setValleyWarInspireActive(act);
                    act.setTop16DefPrepared(true);
                    ValleyWarService.instance.update(act);
                } else if (act.getActStatus() == ValleyActStatus.TOP8PREPARE && !act.isTop8Prepared()) {
                    for (int serverGrop : conf.getServerGroupMap().keySet()) {
                        List<Long> preTopN = ValleyWarService.instance.promotion(act, conf, serverGrop);
                        ValleyWarService.instance.initValleyGroup(conf, act, preTopN);
                    }
                    ValleyWarService.instance.setValleyWarInspireActive(act);
                    act.setTop8Prepared(true);
                    ValleyWarService.instance.update(act);
                } else if (act.getActStatus() == ValleyActStatus.TOP8 && !act.isTop8DefPrepared()) {
                    ValleyWarService.instance.refValleyWarNode(conf, act); 
                    ValleyWarService.instance.setValleyWarInspireActive(act);
                    act.setTop8DefPrepared(true);
                    ValleyWarService.instance.update(act);
                } else if (act.getActStatus() == ValleyActStatus.TOP4PREPARE && !act.isTop4Prepared()) {
                    for (int serverGrop : conf.getServerGroupMap().keySet()) {
                        List<Long> preTopN = ValleyWarService.instance.promotion(act, conf, serverGrop);
                        ValleyWarService.instance.initValleyGroup(conf, act, preTopN);
                    }
                    ValleyWarService.instance.setValleyWarInspireActive(act);
                    act.setTop4Prepared(true);
                    ValleyWarService.instance.update(act);
                } else if (act.getActStatus() == ValleyActStatus.TOP4 && !act.isTop4DefPrepared()) {
                    ValleyWarService.instance.refValleyWarNode(conf, act); 
                    ValleyWarService.instance.setValleyWarInspireActive(act);
                    act.setTop4DefPrepared(true);
                    ValleyWarService.instance.update(act);
                } else if (act.getActStatus() == ValleyActStatus.TOP2PREPARE && !act.isTop2Prepared()) {
                    for (int serverGrop : conf.getServerGroupMap().keySet()) {
                        List<Long> preTopN = ValleyWarService.instance.promotion(act, conf, serverGrop);
                        ValleyWarService.instance.initValleyGroup(conf, act, preTopN);
                    }
                    ValleyWarService.instance.setValleyWarInspireActive(act);
                    act.setTop2Prepared(true);
                    ValleyWarService.instance.update(act);
                } else if (act.getActStatus() == ValleyActStatus.TOP2 && !act.isTop2DefPrepared()) {
                    ValleyWarService.instance.refValleyWarNode(conf, act); 
                    ValleyWarService.instance.setValleyWarInspireActive(act);
                    act.setTop2DefPrepared(true);
                    ValleyWarService.instance.update(act);
                } else if (act.getActStatus() == ValleyActStatus.RESULT && !act.isChampionPrepared()) {
                    for (int serverGrop : conf.getServerGroupMap().keySet()) {
                        ValleyWarService.instance.promotion(act, conf, serverGrop);
                    }
                    act.setChampionPrepared(true);
                    ValleyWarService.instance.update(act);
                }
            } catch (Exception ex) {
                LoggerService.error("RefActProcessEvent error act {}", conf.getId(), ex);
            }
            
        }

        ScheduleEventManager.instance.submit(new RefActProcessEvent());

    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    @Override
    public void onFailed(Throwable e) {
        ScheduleEventManager.instance.submit(new RefActProcessEvent());
    }
}
