package com.camelgames.doomsdayserver.supercarnival;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCarnivalActivityConf;
import com.camelgames.doomsdayserver.bean.supercarnival.SuperCarnivalWarHospital;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperCarnivalWarHospital;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ArmyService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.UserStatisticService;
import com.camelgames.doomsdayserver.service.activity.common.SuperCarnivalActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SuperCarnivalIndependentActivityManager;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.doomsdayserver.supercarnival.schedules.SuperCarnivalTreatEvent;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

/**
 * 如果涉及到多个服务器,开启event后自动收获伤兵的风险太高了,所以干掉event自动收获功能
 * 
 * 1.玩家主动领取 harvestWound
 * 
 * 2.活动结束后,玩家在本服首次登陆时自动收获 processLogin
 * 
 */
public class SuperCarnivalHospitalService {

    public static SuperCarnivalHospitalService instance = new SuperCarnivalHospitalService();

    public void createHospital(SuperCarnivalWarHospital hospital) {
        AccountService.instance.getStorageManager().create(hospital);
        CommonResponse.getUpdate(hospital.getUserId()).superCarnivalHospitalHint = this.isHint(hospital.getUserId());
        //CommonResponse.getUpdate(hospital.getUserId()).superCarnivalHospitalWoundList = this.getWoundList(hospital.getUserId());
    }

    public void updateHospital(SuperCarnivalWarHospital hospital) {
        AccountService.instance.getStorageManager().update(hospital);
        CommonResponse.getUpdate(hospital.getUserId()).superCarnivalHospitalHint = this.isHint(hospital.getUserId());
        //CommonResponse.getUpdate(hospital.getUserId()).superCarnivalHospitalWoundList = this.getWoundList(hospital.getUserId());
    }

    public List<SuperCarnivalWarHospital> findHospitalList(long userId) {
        return AccountService.instance.getStorageManager().query(SuperCarnivalWarHospital.class, userId);
    }

    public SuperCarnivalWarHospital findHospital(long warId, long userId) {
        List<SuperCarnivalWarHospital> list = this.findHospitalList(userId);
        for (SuperCarnivalWarHospital l : list) {
            if (l.getWarId() == warId) {
                return l;
            }
        }
        return null;
    }

    public void processLogin(UserInfo user) {
        SuperCarnivalTreatEvent.submitEvent(user.getId());
        if (user.isCrossWarJumpedOutUser()) {
            return;
        }
        SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
        List<SuperCarnivalWarHospital> hospitals = this.findHospitalList(user.getId());
        boolean needRefresh = false;
        for (SuperCarnivalWarHospital hospital : hospitals) {
            if (war != null && war.isFight() && war.getId() == hospital.getWarId()) {
                continue;
            }
            if (!hospital.getWoundMap().isEmpty()) {
                LoggerService.debug("super-carnival-army-login user:{} war:{} wound:{}", hospital.getUserId(), hospital.getWarId(), GameUtility.parseTypeCountMapToString(hospital.getWoundMap()));
            }
            if (!hospital.getTreatMap().isEmpty()) {
                LoggerService.debug("super-carnival-army-login user:{} war:{} treat:{}", hospital.getUserId(), hospital.getWarId(), GameUtility.parseTypeCountMapToString(hospital.getTreatMap()));
            }
            Map<Integer, Integer> soldiers = Maps.newHashMap();
            soldiers = GameUtility.add(soldiers, hospital.getWoundMap()); //只需要增加woundMap, 因为woundMap包含了TreatMap的数据
            int totalCnt = 0;
            for (int v : soldiers.values()) {
                totalCnt += v;
            }
            if (soldiers.size() > 0) {
                Map<Integer, Integer> puppets = GameUtility.getAndClearSoldiersByType(soldiers, GlobalType.warriorPupplet);
                ArmyService.instance.addSoldiers(user, soldiers, "super-carnival-army-login");
                ArmyService.instance.addPuppets(user, puppets);

                hospital.doLoginClear();
                this.updateHospital(hospital);
                needRefresh = true;

                if (totalCnt > 0) {
                    ArmyService.instance.logSolidersDebug(user, "super-carnival-army-login");
                    //这个代码存在一个小的隐患，一场结束了很久的战斗有可能war的信息丢失或者无法找到，导致活动类型选择不正确。由于下面邮件只是一个提示邮件，所以风险很小
                    SuperCarnivalWar hospitalWar = SuperCarnivalService.instance.getWar(hospital.getWarId());
                    SuperCarnivalActivityConf conf = (hospitalWar != null && hospitalWar.isIndependent())
                            ? SuperCarnivalIndependentActivityManager.instance.getCurAct()
                            : SuperCarnivalActivityManager.instance.getCurAct();
                    if (conf != null) {
                        SuperCarnivalMailService.sendHealMail(conf, user, totalCnt);
                    } else {
                        LoggerService.error("SuperCarnivalHospitalService.processLogin send heal mail, can not find activity conf!user={} , totalCnt={}",
                                user.getId(), totalCnt);
                    }
                }
            }
        }
        if (needRefresh) {
            UserStatisticService.instance.refreshTroop(user);
            UserStatisticService.instance.refreshDefence(user);
        }
    }

    public void harvestHospital(UserInfo user, String logName) {
        List<SuperCarnivalWarHospital> hospitals = this.findHospitalList(user.getId());
        for (SuperCarnivalWarHospital hospital : hospitals) {
            if (hospital.getTreatTime() <= Time.nowLong()) {
                Map<Integer, Integer> soldiers = Maps.newHashMap();
                soldiers = GameUtility.add(soldiers, hospital.getTreatMap());
                Map<Integer, Integer> puppets = GameUtility.getAndClearSoldiersByType(soldiers, GlobalType.warriorPupplet);

                ArmyService.instance.addSoldiers(user, soldiers, logName);
                ArmyService.instance.addPuppets(user, puppets);

                hospital.doHarvestClear();
                this.updateHospital(hospital);
                UserStatisticService.instance.refreshTroop(user);
                UserStatisticService.instance.refreshDefence(user);

                ArmyService.instance.logSolidersDebug(user, logName);
            }
        }
    }

    public ViewSuperCarnivalWarHospital getHospitalView(long userId) {
        ViewSuperCarnivalWarHospital view = new ViewSuperCarnivalWarHospital();
        SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
        if (war != null) {
            SuperCarnivalWarHospital hospital = this.findHospital(war.getId(), userId);
            if (hospital != null) {
                view.woundList = GameUtility.convertMapToIntList(hospital.getWoundMap());
                view.cureList = GameUtility.convertMapToIntList(hospital.getTreatMap());
                view.timeLeft = Math.max(0, hospital.getTreatTime() - Time.nowLong()) / Time.Second;
            }
        }
        return view;
    }

    public void addWoundedSoldiers(UserInfo userInfo, long superCarnivalWarId, Map<Integer, Integer> woundedSoldiers) {
        MapNodeManager.getInstance().lockUser(userInfo.getId());
        SuperCarnivalWarHospital hospital = this.findHospital(superCarnivalWarId, userInfo.getId());
        if (hospital == null) {
            hospital = new SuperCarnivalWarHospital();
            hospital.setUserId(userInfo.getId());
            hospital.setWarId(superCarnivalWarId);
            hospital.addWounds(woundedSoldiers);
            this.createHospital(hospital);
        } else {
            hospital.addWounds(woundedSoldiers);
            this.updateHospital(hospital);
        }
    }

    public boolean isHint(long userId) {
        List<SuperCarnivalWarHospital> hospitals = this.findHospitalList(userId);
        for (SuperCarnivalWarHospital hospital : hospitals) {
            if (hospital.needHint()) {
                return true;
            }
        }
        return false;
    }

    public List<Integer> getWoundList(long userId) {
        List<SuperCarnivalWarHospital> hospitals = this.findHospitalList(userId);
        for (SuperCarnivalWarHospital hospital : hospitals) {
            if (!hospital.getWoundMap().isEmpty()) {
                return GameUtility.convertMapToIntList(hospital.getWoundMap());
            }
        }
        return new ArrayList<Integer>();
    }

}
