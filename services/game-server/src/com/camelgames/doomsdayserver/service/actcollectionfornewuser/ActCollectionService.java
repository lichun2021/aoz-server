package com.camelgames.doomsdayserver.service.actcollectionfornewuser;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.ActCollectionRwdState;
import com.camelgames.doomsdayserver.GameEnums.ActCollectionType;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserAcClLineData;
import com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserAcClTaskAct;
import com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserAcCumuLoginAct;
import com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserActCollectionData;
import com.camelgames.doomsdayserver.bean.activity.common.OpenFundActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.actcollectionfoenewuser.ActCollectionActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.actcollectionfoenewuser.ActCollectionSubActConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenFundActivity;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.actcollectionfornewuser.AcClActivityConf;
import com.camelgames.doomsdayserver.configs.actcollectionfornewuser.AcCumuLoginActivityConf;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewStarLvlRwd;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.OpenFundActivityService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.common.OpenFundActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.actcollectionfornewuser.AcClActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.actcollectionfornewuser.AcCumuLoginActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.actcollectionfornewuser.ActCollectionActivityManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;


public class ActCollectionService {
    public static ActCollectionService instance = new ActCollectionService();

    public GameStorageManager getStorageManager() {
        return AccountService.instance.getStorageManager();
    }

    public void createUserAct(UserActCollectionData userAct) {
        this.getStorageManager().create(userAct);
    }

    public void updateUserAct(UserActCollectionData userAct) {
        this.getStorageManager().update(userAct);
    }

    public UserActCollectionData queryUserAct(long userId, long actId) {
        List<UserActCollectionData> list = this.getStorageManager().query(UserActCollectionData.class, userId);
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getActivityId() == actId) {
                return list.get(i);
            }
        }
        return null;
    }

    public UserActCollectionData queryUserActByUid(long userId) {
        List<UserActCollectionData> list = this.getStorageManager().query(UserActCollectionData.class, userId);
        for (int i = 0; i < list.size(); i++) {
            return list.get(i);
        }
        return null;
    }


    public List<UserActCollectionData> queryUserActs(long userId) {
        return this.getStorageManager().query(UserActCollectionData.class, userId);
    }

    public UserActCollectionData initUserActData(UserInfo user, ActCollectionActivityConf actConf) {
        UserActCollectionData userAct = new UserActCollectionData();
        userAct.setActivityId(actConf.getBase().getId());
        userAct.setUserId(user.getId());
        int now = Time.nowInt() - 60; // 新号升级城堡后创建数据可能会导致开启时间比下发服务器时间晚，这里做一个trick
        userAct.setEnterTime(now);
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(user.getId());
        if (worldUser == null) {
            LoggerService.error("UserActCollectionData init world user is null, uid:{}", user.getId());
            throw new RuntimeException();
        }

        Map<Integer, Integer> subActConfMap = Maps.newHashMap();
        Map<Integer, Integer> subStartTimeMap = Maps.newHashMap();
        Map<Integer, Integer> subEndTimeMap = Maps.newHashMap();
        for (ActCollectionSubActConf subActConf : actConf.getSubActTypeConfMap().values()) {
            subStartTimeMap.put(subActConf.getType(), now);
            int endTime = subStartTimeMap.get(subActConf.getType()) + subActConf.getDurationSecs();
            subEndTimeMap.put(subActConf.getType(), endTime);
            ActCollectionType att = ActCollectionType.getByType(subActConf.getType());
            switch (att) {
                case OpenFund: {

                    if (worldUser.getCityLevel()>= subActConf.getMinCityLv()  ) {
                        boolean isBuyOpenFund = false;
                        isBuyOpenFund = checkOpenFundBuied(user.getId());
                        if (!isBuyOpenFund) {
                            subActConfMap.put(subActConf.getType(), ActCollectionRwdState.UnComplete.id());
                        } else {
                            subActConfMap.put(subActConf.getType(), ActCollectionRwdState.CanGetRwd.id());
                            ActCollectionService.instance.addTaskComLog(userAct.getUserId(), subActConf.getType(), 1);
                        }
                    } else {
                        subActConfMap.put(subActConf.getType(), ActCollectionRwdState.UnComplete.id());

                    }
                }
                break;
                case GoldQueue: {
                    if (worldUser.getCityLevel() >= subActConf.getMinCityLv() ) {
                        boolean isBuyGoldQueen = checkBuildQueueBuied(user.getId());
                        if (!isBuyGoldQueen) {
                            subActConfMap.put(subActConf.getType(), ActCollectionRwdState.UnComplete.id());
                        } else {
                            subActConfMap.put(subActConf.getType(), ActCollectionRwdState.CanGetRwd.id());
                            ActCollectionService.instance.addTaskComLog(userAct.getUserId(), subActConf.getType(), 1);
                            LoggerService.debug("YYYYYY complete GoldQueue when init act collection act:uid:{}, isBuyGoldQueen: {}, time:{}", user.getId(),isBuyGoldQueen, LocalDateTime.now());
                        }
                    } else {
                        subActConfMap.put(subActConf.getType(), ActCollectionRwdState.UnComplete.id());
                    }
                }
                break;
                case CumuLoginForNu: {
                    UserAcCumuLoginAct userAcCumuLoginAct = AcCumuLoginActivityService.instance.getUserActByUserId(userAct.getUserId());
                    if (worldUser.getCityLevel() >= subActConf.getMinCityLv() ) {
                        subActConfMap.put(subActConf.getType(), ActCollectionRwdState.UnComplete.id());
                        AcCumuLoginActivityConf acCumuLoginActivityConf = AcCumuLoginActivityManager.instance.getCurrConf();
                        if (acCumuLoginActivityConf == null) {
                            subActConfMap.put(subActConf.getType(), ActCollectionRwdState.UnComplete.id());
                        } else {
                            //合集结束时间早于累登开放时间

                            if (userAcCumuLoginAct != null && userAcCumuLoginAct.getPaiedLoginTime() > 0) {
                                subActConfMap.put(subActConf.getType(), ActCollectionRwdState.CanGetRwd.id());
                                ActCollectionService.instance.addTaskComLog(userAct.getUserId(), subActConf.getType(), 1);
                            } else {
                                /*if(userAcCumuLoginAct != null && userAcCumuLoginAct.getCanBuyEnd() < now){
                                    LoggerService.error("ac cumulogin can buy end time is error:uid:{}", user.getId());
                                    throw new IllegalArgumentException("ac cumulogin act cannot buy.");
                                }*/
                                subActConfMap.put(subActConf.getType(), ActCollectionRwdState.UnComplete.id());
                            }

                        }
                    } else {
                        subActConfMap.put(subActConf.getType(), ActCollectionRwdState.UnComplete.id());
                    }
                }
                break;
                case ConnectLineForNu: {
                    UserAcClLineData userAcClLineData = AcClActivityService.instance.getUserConnectLineLineByUid(user.getId());
                    if (worldUser.getCityLevel() >= subActConf.getMinCityLv()  ) {
                        AcClActivityConf acClActivityConf = AcClActivityManager.instance.getCurrentConf();
                        if (acClActivityConf == null) {
                            subActConfMap.put(subActConf.getType(), ActCollectionRwdState.UnComplete.id());
                        } else {
                            if (userAcClLineData != null && userAcClLineData.getStarNum() == acClActivityConf.getAllStarNum()) {
                                subActConfMap.put(subActConf.getType(), ActCollectionRwdState.CanGetRwd.id());
                                ActCollectionService.instance.addTaskComLog(userAct.getUserId(), subActConf.getType(), 1);
                            } else {
                                subActConfMap.put(subActConf.getType(), ActCollectionRwdState.UnComplete.id());
                            }
                        }
                    } else {
                        subActConfMap.put(subActConf.getType(), ActCollectionRwdState.UnComplete.id());
                    }
                }
                break;
                default:
                    break;
            }
        }

        userAct.setSubActData(subActConfMap);
        userAct.setSubStartTimeMap(subStartTimeMap);
        userAct.setSubEndTimeMap(subEndTimeMap);
        userAct.setEndTime(now + actConf.getActDurationSecs());
        ActCollectionService.instance.createUserAct(userAct);
        return userAct;
    }

    public boolean checkBuildQueueBuied(long userId) {
        List<CityBuff> cityBuffs = CityBuffService.instance.findByOwnerId(CityBuff.class, userId);
        for(CityBuff cityBuff: cityBuffs) {
            if (cityBuff.getGid() == GlobalType.itemBuildQueue.id() && cityBuff.isPermanentSkin()) {
                return true;
            }
        }
        return false;
    }

    public boolean checkOpenFundBuied(long userId) {
        UserOpenFundActivity userOpenFundActivity =  OpenFundActivityService.instance.findFund(userId);
        if(userOpenFundActivity!=null && userOpenFundActivity.getGid() > 0){
            return true;
        }
        return false;
    }

    public void recordProgress(long userId, int type) {
        ActCollectionActivityConf actConf = ActCollectionActivityManager.instance.getCurrentConf();
        if (actConf == null) {
            LoggerService.debug("no found ActCollectionActivityConf, plz check");
            return;
        }
        UserActCollectionData userAct = ActCollectionService.instance.queryUserAct(userId, actConf.getBase().getId());
        if (userAct == null) {
            LoggerService.debug("no found UserActCollectionActivity, plz check", userId);
            return;
        }

        Integer subEndTime = userAct.getSubEndTimeMap().get(type);
        Integer subStartTime = userAct.getSubStartTimeMap().get(type);
        int now = Time.nowInt();
        if(subStartTime == null || subEndTime==null){
            LoggerService.debug("{} act collection sub act not inited", type);
            return;
        }
        if (now > subEndTime || now < subStartTime) {
            LoggerService.debug("sub act is out of date or not begin.no record data.uid:{}", userId);
            return;
        }

        if (userAct.getSubActData().get(type).intValue() <= ActCollectionRwdState.UnComplete.id() && userAct.isEnable()) {
            userAct.getSubActData().put(type, ActCollectionRwdState.CanGetRwd.id());
            this.addTaskComLog(userAct.getUserId(), type, 1);
        } else {
            LoggerService.debug("act sub collection {} is already finished.", type);
        }


        checkFinalFinish(userAct);
        this.updateUserAct(userAct);
        CommonResponse.getUpdate(userAct.getUserId()).actTips = ActCollectionService.instance.getTips(userAct.getUserId());
    }

    public void checkFinalFinish(UserActCollectionData userAct) {
        if (userAct.isAllSubComplete() && userAct.getFinalRwdState() == ActCollectionRwdState.UnComplete.id()) {
            userAct.setFinalRwdState(ActCollectionRwdState.CanGetRwd.id());
            this.updateUserAct(userAct);
            this.addTaskComLog(userAct.getUserId(), 9999, 1);
        }
    }

    public void checkGoldenQueueFinish(UserActCollectionData userAct) {
        if (userAct.getSubActData().get(ActCollectionType.GoldQueue.id()) == ActCollectionRwdState.UnComplete.id()) {
            if (checkBuildQueueBuied(userAct.getUserId())) {
                userAct.getSubActData().put(ActCollectionType.GoldQueue.id(), ActCollectionRwdState.CanGetRwd.id());
                this.updateUserAct(userAct);
                addTaskComLog(userAct.getUserId(), ActCollectionType.GoldQueue.id(), 1);
                LoggerService.debug("YYYYYY complete GoldQueue when check goldQueen complete:uid:{}, time:{}", userAct.getUserId(), LocalDateTime.now());
            }
        }
    }

    public void processLogin(UserInfo user) {
        ActCollectionActivityConf actConf = ActCollectionActivityManager.instance.getCurrentConf();
        if (actConf == null) {
            LoggerService.debug("ActCollectionActivity is not open, uid:{}", user.getId());
            return;
        }

        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(user.getId());
        if(worldUser==null){
            LoggerService.debug("act collect processlogin error, wrold user is null:{}", user.getId());
            return;
        }
        if (worldUser.getCityLevel()  < actConf.getMinCityLevel()) {
            LoggerService.debug("worldUser not enough ActCollectionActivity can not open, uid:{}", user.getId());
            return;
        }


        UserActCollectionData userAct = this.queryUserAct(user.getId(), actConf.getBase().getId());



        if (userAct == null) {
            userAct = ActCollectionService.instance.initUserActData(user, actConf);
        }else {
            checkGoldenQueueFinish(userAct);
        }
        checkFinalFinish(userAct);

        if (userAct.getEndTime() > Time.nowInt()) {
            LoggerService.debug("UserActCollectionActivity is not finish, uid:{}", user.getId());
            return;
        }

        List<Reward> rwds = Lists.newArrayList();
        if (userAct.getFinalRwdState() == ActCollectionRwdState.CanGetRwd.id()) {
            rwds.addAll(actConf.getFinalRewards());

            userAct.setFinalRwdState(ActCollectionRwdState.Complete.id());
            for(Reward r :actConf.getFinalRewards()){
                ActCollectionService.instance.addGetRewardLog(userAct.getUserId(), r, "act_collection_send_final_rwd_mail", 9999);
            }
            LoggerService.debug("UserActCollectionActivity collect final rwds, uid:{}, rwd:{}", user.getId(), actConf.getFinalRewards());
        }

        for (Entry<Integer, Integer> e : userAct.getSubActData().entrySet()) {
            if (e.getValue() == ActCollectionRwdState.CanGetRwd.id()) {
                ActCollectionSubActConf subConf = actConf.getSubActTypeConfMap().get(e.getKey());
                rwds.addAll(subConf.getRwds());
                userAct.getSubActData().put(e.getKey(), ActCollectionRwdState.Complete.id());
                for(Reward r :subConf.getRwds()){
                    ActCollectionService.instance.addGetRewardLog(userAct.getUserId(), r, "act_collection_send_sub_rwd_mail", 9999);
                }
                LoggerService.debug("UserActCollectionActivity collect sub rwds, uid:{}, subType:{}, rwd:{}", user.getId(), e.getKey(), subConf.getRwds());
            }
        }

        if(rwds.size()>0){
            Mails.sendActCollectionReward(MailType.ActCollectionItem,userAct.getUserId(), actConf,"7", "8", rwds);
            updateUserAct(userAct);
        }
    }


    public boolean testClearUserActCollectionDataByUid(UserInfo user) {
        ActCollectionActivityConf actConf = ActCollectionActivityManager.instance.getCurrentConf();
        if (actConf == null) {
            LoggerService.debug("ActCollectionActivity is not open, uid:{}", user.getId());
            return false;
        }


        UserActCollectionData userAct = this.queryUserAct(user.getId(), actConf.getBase().getId());
        if (userAct == null) {
            LoggerService.debug("UserActCollectionActivity is not init, uid:{}", user.getId());
            return true;
        }

        /*if (userAct.getEndTime() < Time.nowInt()) {
            LoggerService.debug("UserActCollectionActivity is not finish, uid:{}", user.getId());
            return false;
        }*/

        this.getStorageManager().delete(userAct);
        return true;
    }

    public List<Long> getTips(long userId) {
        List<Long> list = Lists.newArrayList();
        ActCollectionActivityConf actConf = ActCollectionActivityManager.instance.getCurrentConf();
        int now = Time.nowInt();

        if(actConf==null){
            return list;
        }

        //检查用户数据是不是存在
        UserActCollectionData userAct = ActCollectionService.instance.queryUserAct(userId, actConf.getBase().getId());
        if (userAct == null) {
            LoggerService.debug("User Act is null.{}- uid:{}", actConf.getBase().getId(), userId);
            return list;
        }

        // 检查活动是不是已经过期,过期不返回红点
        if (userAct.getEndTime() < now) {
            LoggerService.debug("User Act is null.{}- uid:{}", actConf.getBase().getId(), userId);
            return list;
        }
        //检查父活动的完成状态
        if (userAct.getFinalRwdState() == ActCollectionRwdState.CanGetRwd.id()) {
            LoggerService.debug("User Act final rwd can get reward.subType:{}- uid:{}", userId);
            list.add(Long.valueOf(actConf.getBase().getId()));
            list.add(1L);
        }

        //检查子活动的完成状态
        for (Entry<Integer, Integer> e : userAct.getSubActData().entrySet()) {
            Integer subActEndTime = userAct.getSubEndTimeMap().get(e.getKey());
            if (subActEndTime != null && now < subActEndTime && e.getValue() == ActCollectionRwdState.CanGetRwd.id()) {
                LoggerService.debug("User Sub Act can get reward.subType:{}- uid:{}", e.getKey(), userId);
                list.add(Long.valueOf(actConf.getBase().getId()));
                list.add(1L);
            }
        }

        List<Long> acClTips = checkAcClTips(userId, now);
        if(acClTips.size()>0) {
            list.addAll(acClTips);
        }

        List<Long> acCumuLoginTips = checkAcCumuLoginTips(userId, now);
        if(acCumuLoginTips.size()>0){
            list.addAll(acCumuLoginTips);
        }
        List<Long> fundTips = checkFunTips(userAct);
        if(fundTips.size()>0) {
            list.addAll(fundTips);
        }
        if (list.size() > 0 && !list.contains(actConf.getBase().getId())) {
                //凡是子集有完成的奖励就把合集加上去
                list.add(Long.valueOf(actConf.getBase().getId()));
                list.add(1L);
        }

        return list;
    }

    private List<Long> checkFunTips(UserActCollectionData userAct) {
        List<Long> list = Lists.newArrayList();
        if(userAct.getSubActData().get(ActCollectionType.OpenFund.id()) == ActCollectionRwdState.CanGetRwd.id()) {
            OpenFundActivityConf openFundActivityConf = OpenFundActivityManager.instance.getCurrConf();
            if(openFundActivityConf!=null) {
                list.add(openFundActivityConf.getId());
                list.add(1L);
            }
        }
        return list;

    }

    public List<Long> checkAcClTips(long userId, int now) {
        List<Long> list = Lists.newArrayList();
        AcClActivityConf acClActivityConf = AcClActivityManager.instance.getCurrentConf();
        if (acClActivityConf == null) {
            LoggerService.debug("User Sub Act can not get r.subType:{}- uid:{}", ActCollectionType.ConnectLineForNu.id(), userId);
        } else {
            UserAcClTaskAct userAcClTaskAct = AcClActivityService.instance.getUserConnectLineAct(userId, acClActivityConf);
            if (userAcClTaskAct != null && userAcClTaskAct.getStart() <= now && now <= userAcClTaskAct.getEnd()) {
                UserAcClLineData userAcClLineData = AcClActivityService.instance.getUserConnectLineLine(userId, acClActivityConf);
                //只有在活动有效期内才做红点的检查,只是检查星级奖励的状态
                if (userAcClLineData != null&&userAcClLineData.getStarNum()!= acClActivityConf.getAllStarNum()) {
                    List<ViewStarLvlRwd> starLvlRwd = AcClActivityService.instance.checkStarRwds(userAcClLineData, acClActivityConf);
                    for (ViewStarLvlRwd r : starLvlRwd) {
                        if (!userAcClLineData.hasRewardLvl(r.lvl) && r.status == 1) {
                            list.add(acClActivityConf.getBase().getId());
                            list.add(1L);
                            break;
                        }
                    }
                }
            }

        }
        return list;
    }

    public List<Long> checkAcCumuLoginTips(long userId, int now) {
        List<Long> list = Lists.newArrayList();
        AcCumuLoginActivityConf acCumuLoginActivityConf = AcCumuLoginActivityManager.instance.getCurrConf();
        if (acCumuLoginActivityConf == null) {
            LoggerService.debug("User Sub Act can not get r.subType:{}- uid:{}", ActCollectionType.CumuLoginForNu.id(), userId);
        } else {
            UserAcCumuLoginAct userAcCumuLoginAct = AcCumuLoginActivityService.instance.getUserAct(userId, acCumuLoginActivityConf);


            if (userAcCumuLoginAct != null) {
                if (userAcCumuLoginAct.getStart() <= now && now <= userAcCumuLoginAct.getEnd()) {
                    UserActCollectionData userActCollectionData = ActCollectionService.instance.queryUserActByUid(userId);
                    if (userAcCumuLoginAct.getTakePaidRewardStaus() == 1){
                        if(userActCollectionData!=null)  {
                            if(userActCollectionData.getSubActData().get(ActCollectionType.CumuLoginForNu.id())==ActCollectionRwdState.CanGetRwd.id()){
                                list.add(acCumuLoginActivityConf.getBase().getId());
                                list.add(1L);
                                return list;
                            }else{
                                return list;
                            }
                        }else{
                            return list;
                        }
                    }
                    if (userAcCumuLoginAct.getTakeFreeRewardStaus() == 1 && userAcCumuLoginAct.getPaiedLoginTime() ==0) {
                        if (Time.nowInt() < userAcCumuLoginAct.getTakrFreeEnd()) {
                            list.add(acCumuLoginActivityConf.getBase().getId());
                            list.add(1L);
                        }
                    }
                }
            }

        }
        return list;
    }

    public void checkCityLevel(long userId) {
        ActCollectionActivityConf actCollectionActivityConf = ActCollectionActivityManager.instance.getCurrentConf();
        if (actCollectionActivityConf != null) {
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
            if (worldUser == null) {
                return;
            } else if (worldUser.getCityLevel() == actCollectionActivityConf.getMinCityLevel()) {
                UserInfo user = AccountService.instance.getUserInfo(userId);

                processLogin(user);
                ActCollectionActivityManager.instance.syncAct(userId);
            }
        }
    }

    public List<Reward> takeSubActRwd(ActCollectionSubActConf subConf, UserActCollectionData userAct, UserInfo user) {
        if (subConf != null) {
            Integer state = userAct.getSubActData().get(subConf.getType());
            if (state != null && state == ActCollectionRwdState.CanGetRwd.id()) {
                subConf.getRwds().forEach(r -> {
                    RewardService.getInstance().giveReward(user, r);
                    addGetRewardLog(userAct.getUserId(), r, "get_sub_rewds", subConf.getType() );

                });
                userAct.getSubActData().put(subConf.getType(), ActCollectionRwdState.Complete.id());

                updateUserAct(userAct);
                CommonResponse.getUpdate(userAct.getUserId()).actTips = ActivityTipService.getTips(userAct.getUserId());
                return subConf.getRwds();
            }
        } else {
            LoggerService.debug("take sub act conf not found, uid:{}, ", userAct.getUserId());
        }
        return Lists.newArrayList();
    }

    public List<Reward> takeFinalRwd(ActCollectionActivityConf actConf, UserActCollectionData userAct, UserInfo user) {

        Assertion.isTrue(userAct.getFinalRwdState() == ActCollectionRwdState.CanGetRwd.id(), RPCErrorType.ErrorDataError, "uid: {} red state not correct:{}", user.getId(), userAct.getFinalRwdState());

        userAct.setFinalRwdState(ActCollectionRwdState.Complete.id());
        this.updateUserAct(userAct);

        actConf.getFinalRewards().forEach(r -> {
            RewardService.getInstance().giveReward(user, r);
            addGetRewardLog(userAct.getUserId(), r, "get_final_rewds",9999);
        });



        ActCollectionActivityManager.instance.syncAct(user.getId());
        CommonResponse.getUpdate(userAct.getUserId()).actTips = ActivityTipService.getTips(userAct.getUserId());

        return actConf.getFinalRewards();
    }

    public void addTaskComLog(long userId, int type,int count){
        try {
            RewardLog getRewardLog = new RewardLog(type, count);
            getRewardLog.setLogName("act_collection_complete_task");
            RequestContext.addRewardLog(userId, getRewardLog);
        } catch (Exception e) {
            LoggerService.error("add act collection complete log error!");
        }
    }

    public void addGetRewardLog(long userId,Reward r,String action, int subType){
        try {
            RewardLog getRewardLog = new RewardLog(r.getId(), r.getLevel(),r.getCount(),String.valueOf(subType));
            getRewardLog.setLogName(action);
            RequestContext.addRewardLog(userId, getRewardLog);
        } catch (Exception e) {
            LoggerService.error("add act collection reward log error!");
        }
    }


}
