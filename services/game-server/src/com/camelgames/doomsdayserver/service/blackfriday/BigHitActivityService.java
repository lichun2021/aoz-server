package com.camelgames.doomsdayserver.service.blackfriday;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.blackfriday.BigHitBroadcastS;
import com.camelgames.doomsdayserver.bean.activity.blackfriday.UserBigHitAct;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.blackfriday.BigHitActivityConf;
import com.camelgames.doomsdayserver.configs.blackfriday.BigHitRateConf;
import com.camelgames.doomsdayserver.configs.blackfriday.BigHitTaskConf;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewBigHitBroadcast;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.BigHitActivityManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

/**
 * @Title: BlackFridayConnectService
 * @ClassName: com.camelgames.doomsdayserver.service.blackfriday.BlackFridayConnectService.java
 * @Description: 连线服务
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-10-12
 */
public class BigHitActivityService {

    public static BigHitActivityService instance;

    public BigHitActivityService() {
        instance = this;
    }

    private GameStorageManager storageManager;

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void updateUserAct(UserBigHitAct userAct) {
        this.storageManager.update(userAct);
    }

    public UserBigHitAct getUserAct(long userId, BigHitActivityConf actConf) {
        List<UserBigHitAct> acts = storageManager.query(UserBigHitAct.class, userId);
        for (UserBigHitAct t : acts) {
            if (t.getActId() == actConf.getBase().getId()) {
                return t;
            }
        }

        UserBigHitAct userAct = new UserBigHitAct();
        userAct.setUserId(userId);
        userAct.setActId(actConf.getBase().getId());
        userAct.setHitMojo(actConf.getBaseMojo());

        List<Integer> taskDatas = Lists.newArrayList();
        for (Map.Entry<Integer, BigHitTaskConf> e : actConf.getTaskMap().entrySet()) {
            taskDatas.add(e.getKey());


            if (e.getValue().getType() == TaskTypeEnum.LOGIN.id()) {
                if (e.getValue().getRequirement() == 1) {
                    taskDatas.add(1);
                    taskDatas.add(1);
                    //增加完成任务的记录
                    BigHitActivityService.instance.addBigHitTaskComLog(userId, e.getKey());
                } else {
                    taskDatas.add(0);
                    taskDatas.add(1);
                }
            } else {
                taskDatas.add(0);
                taskDatas.add(0);
            }
        }

        userAct.setTasks(taskDatas);
        storageManager.create(userAct);
        return userAct;
    }

    public void paySuccess(UserBigHitAct userAct) {
        userAct.setBuyStatus(GameEnums.BlackFridayBuyState.alreadyBuy.id());
        this.storageManager.update(userAct);
        CommonResponse.getUpdate(userAct.getUserId()).actTips = ActivityTipService.getTips(userAct.getUserId());
    }

    public void recordTaskProgress(long userId, int type, int addValue) {
        try {
            LoggerService.debug("black friday big hit record add value uid:{} type:{}", userId, type);
            BigHitActivityConf actConf = BigHitActivityManager.instance.getCurrentActivity();
            if (actConf == null || !actConf.getBase().isValid()) {
                return;
            }

            if (!isNeedRecord(userId)) {
                LoggerService.debug("black friday big hit city level too small, not record progress.uid:{}, taskType:{}", userId, type);
                return;
            }
            WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
            Assertion.notNull(user, RPCErrorType.ErrorDataError, "no such user, userId=" + userId);
            UserBigHitAct userAct = this.getUserAct(userId, actConf);

            if (userAct.getTakeRewardStatus() == GameEnums.BigHitTakeState.taked.id()) {
                LoggerService.debug("black friday big hit has finished ,uid:{}.", userId);
                return;
            }

            Integer taskId = actConf.getTaskTypeTaskIdMap().get(type);
            BigHitTaskConf taskConf = actConf.getTaskMap().get(taskId);
            List<Integer> userTask = userAct.getTasks();
            int size = userTask.size();
            for (int i = 0; i < size; i += 3) {
                Integer utid = userTask.get(i);
                if (utid.intValue() == taskId.intValue()) {
                    if (userTask.get(i + 1) == GameEnums.BlackFridayTaskStateEnum.UN_FINISH.id()) {
                        userTask.set(i + 2, userTask.get(i + 2) + addValue);

                        if (userTask.get(i + 2) >= taskConf.getRequirement()) {
                            userTask.set(i + 1, GameEnums.BlackFridayTaskStateEnum.COMPLETE.id());

                            addBigHitTaskComLog(userAct.getUserId(), utid);


                            CommonResponse.getUpdate(userId).actTips = ActivityTipService.getTips(userId);
                        }
                    }
                    break;
                }

            }

            this.storageManager.update(userAct);
        } catch (Exception e) {
            LoggerService.error("black friday error occear :uid:{}, type:{}, addValue:{}", userId, type, addValue);
            LoggerService.error("black friday error occear :", e);
        }
    }

    private boolean isNeedRecord(long userId) {
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        if (worldUser == null || worldUser.getCityLevel() <= GlobalConf.instance.getTransferServerLevelLimit()) {
            LoggerService.debug("black friday big hit get tips cannot init user act data.uid:{},cityLvl:{}, datetime:{}", userId, worldUser != null ? worldUser.getCityLevel() : 0, LocalDateTime.now());
            return false;
        }
        return true;
    }

    public int doHit(int reqTaskId, UserInfo user, BigHitActivityConf actConf, UserBigHitAct userAct) {
        float rate = 0f;
        int changeMojo = 0;
        LoggerService.debug("User uid:{} bighit hitNum is {}", userAct.getUserId(), userAct.getHitNum());
        if (userAct.getHitNum() < 2) {

            for (BigHitRateConf rateConf : actConf.getRateConfs()) {
                if (rateConf.getNums().contains(userAct.getHitNum() + 1)) {
                    rate = rateConf.getRateRand().get().getRate();
                    break;
                }
            }

        } else {
            if (userAct.getBuyStatus() == GameEnums.BlackFridayBuyState.alreadyBuy.id()) {
                for (BigHitRateConf rateConf : actConf.getRateConfs()) {
                    if (rateConf.getNums().contains(userAct.getHitNum() + 1)) {
                        rate = rateConf.getRateRand().get().getRate();
                        break;
                    }
                }
            } else {
                return changeMojo;
            }
        }

        if (rate <= 0) {
            LoggerService.debug("User uid : {} has no random rate, manual set 6 num rate", userAct.getUserId());
            for (BigHitRateConf rateConf : actConf.getRateConfs()) {
                if (rateConf.getNums().contains(actConf.getTaskMap().size())) {
                    rate = rateConf.getRateRand().get().getRate();
                    break;
                }
            }
            LoggerService.debug("User uid : {} has no random rate, manual set 6 num rate - {}", userAct.getUserId(), rate);
        }

        Assertion.isTrue(rate > 0, RPCErrorType.ErrorDataError, "black friday big hit uid:%d,rate big than 1 :%f", user.getId(), rate);


        List<Integer> tasks = userAct.getTasks();
        int size = tasks.size();
        for (int i = 0; i < size; i += 3) {
            int taskId = tasks.get(i);
            int status = tasks.get(i + 1);
            if (taskId == reqTaskId) {
                Assertion.isTrue(status == 1, RPCErrorType.ErrorDataError, "black friday big hit uid:%d, taskId:%d status:%d", user.getId(), taskId, status);
                double randomMojo = actConf.getBaseMojo() * rate;
                int mojoNum = (int) Math.floor(randomMojo);
                userAct.setHitMojo(userAct.getHitMojo() <= 0 ? actConf.getBaseMojo() : userAct.getHitMojo());
                userAct.setHitMojo(userAct.getHitMojo() + mojoNum);

                tasks.set(i + 1, 2);

                changeMojo = mojoNum;
                if (userAct.getHitNum() < actConf.getTaskMap().size()) {
                    userAct.setHitNum(userAct.getHitNum() + 1);
                }

                ConnectLineActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.BIG_HIT.id(), 1);

                //新手活动合集
                AcClActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.BIG_HIT.id(), 1);

                BigHitActivityService.instance.updateUserAct(userAct);
                break;
            }
        }
        LoggerService.debug("User uid:{} bighit hitNum After hit is {}", userAct.getUserId(), userAct.getHitNum());


        broadcastLocalAndServers(user, actConf, userAct);

        return changeMojo;
    }

    private void broadcastLocalAndServers(UserInfo user, BigHitActivityConf actConf, UserBigHitAct userAct) {
        if (userAct.getHitMojo() >= actConf.getBroadcastMojoVal()) {
            LoggerService.debug("big hit broadcast local and servers,uid:{} timeInt:{} ", user.getId(), Time.nowInt());
            saveGlobal(user, actConf, userAct);
        }
    }

    private void saveGlobal(UserInfo user, BigHitActivityConf actConf, UserBigHitAct userAct) {
        BigHitBroadcastS bigHitBroadcastS = new BigHitBroadcastS();
        bigHitBroadcastS.setActivityId(actConf.getBase().getId());
        bigHitBroadcastS.setGroupId(actConf.getGroupId());
        bigHitBroadcastS.setValue(user.getName());
        bigHitBroadcastS.setAddTime(Time.nowInt());
        bigHitBroadcastS.setMojoVal(userAct.getHitMojo());
        bigHitBroadcastS.setSid(ConstantConfig.server_id);
        bigHitBroadcastS.setUserId(userAct.getUserId());
        this.storageManager.getCrossKingdomWarDbTool().save(bigHitBroadcastS);
    }

    public void addBigHitTaskComLog(long userId, int taskId) {
        try {
            RewardLog log = new RewardLog(0, 0, 0, String.valueOf(taskId));
            log.setLogName("black_friday_big_hit_com_task");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("black_friday_big_hit_com_task log error!");
        }
    }

    public void processLogin(UserInfo user) {
        //黑五暴击活动记录累积登录任务完成情况
        if (BigHitActivityService.instance.checkCumuLogin(user.getId())) {
            BigHitActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.LOGIN.id(), 1);
        }
    }

    public boolean checkCumuLogin(long userId) {
        BigHitActivityConf actConf = BigHitActivityManager.instance.getCurrentActivity();
        if (actConf == null || !actConf.getBase().isValid()) {
            return false;
        }
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        if (worldUser == null || worldUser.getCityLevel() <= GlobalConf.instance.getTransferServerLevelLimit()) {
            LoggerService.debug("black friday big hit get tips cannot init user act data.uid:{},cityLvl:{}, datetime:{}", userId, worldUser != null ? worldUser.getCityLevel() : 0, LocalDateTime.now());
            return false;
        }
        UserBigHitAct userAct = getUserAct(userId, actConf);
        int dayOfYear = LocalDateTime.now().getDayOfYear();
        if (userAct.getLastLoginDay() == dayOfYear) {
            LoggerService.debug("black friday user login same day ,uid:{}", userId);
            return false;
        } else {
            userAct.setLastLoginDay(dayOfYear);
            this.storageManager.update(userAct);
            return true;
        }
    }

    public void checkRewardUnTake(long actId) {
        BigHitActivityConf actConf = BigHitActivityManager.instance.getActivity(actId);
        if (actConf == null) {
            LoggerService.debug("black friday big hit act is null,actId:{}", actId);
            return;
        }

        int now = Time.nowInt();
        if (now < actConf.getBase().getEndTime()) {
            LoggerService.debug("black friday big hit act is not finish,actId:{}, now:{}, act end time:{}", actId, now, actConf.getBase().getEndTime());
            return;
        }

        String sql = "select * from " + UserBigHitAct.EntryTableName + " where act_id = ?";
        List<UserBigHitAct> userActs = this.storageManager.getDbTool().queryList(sql, UserBigHitAct.class, new Object[]{actId});

        LoggerService.debug("black friday big hit auto take rwds user act num :{}", userActs.size());

        for (UserBigHitAct userAct : userActs) {
            LoggerService.debug("black friday big hit begin check un get reward,uid:{}", userAct.getUserId());
            if (userAct.getBuyStatus() == GameEnums.BlackFridayBuyState.alreadyBuy.id() && userAct.getTakeRewardStatus() == GameEnums.BigHitTakeState.notTake.id()) {
                List<Reward> rwds = Lists.newArrayList();
                rwds.add(new Reward(GlobalType.freeMojo, userAct.getHitMojo()));
                BigHitActivityManager.sendBigHitAutoTakeRwdsMail(userAct.getUserId(), actConf, "100", "101", Lists.newArrayList(), rwds);
                userAct.setTakeRewardStatus(GameEnums.BigHitTakeState.taked.id());
                this.storageManager.update(userAct);
                LoggerService.debug("black friday big hit check un get reward,uid:{}, auto taked,time:{}, mojo num:{}", userAct.getUserId(), LocalDateTime.now(), userAct.getHitMojo());
            }/* else {
                if (userAct.getBuyStatus() == GameEnums.BlackFridayBuyState.notBuy.id()) {
                    LoggerService.debug("black friday big hit check un get reward,uid:{}, not buy", userAct.getUserId());
                } else if (userAct.getTakeRewardStatus() == GameEnums.BigHitTakeState.taked.id()) {
                    LoggerService.debug("black friday big hit check un get reward,uid:{}, user already get rwds by self", userAct.getUserId());
                }
            }*/
        }

    }

    /****************************************************************************************跨服广播部分BEGIN**************************************************/
    public List<ViewBigHitBroadcast> getRecentTs(long actId, int groupId) {
        List<BigHitBroadcastS> tss = this.storageManager.getReadCrossKingdomWarDbTool().queryList("select * from " + BigHitBroadcastS.EntryTableName + " " +
                        "where activity_id = ? and group_id = ? order by mojo_val desc, add_time_int desc " +
                        "limit 10",
                BigHitBroadcastS.class, new Object[]{actId, groupId});
        List<ViewBigHitBroadcast> res = Lists.newArrayList();
        for (BigHitBroadcastS ts : tss) {
            ViewBigHitBroadcast b = new ViewBigHitBroadcast();
            b.mojoVal = ts.getMojoVal();
            if (ts.getSid() == ConstantConfig.server_id) {
                String prefix = "";
                WorldUser wu = WorldUserManager.getInstance().getUserRead(ts.getUserId());
                if (wu != null) {
                    if (wu.getAllianceId() > 0) {
                        WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(wu.getAllianceId());
                        if (wa != null) {
                            prefix = "(" + wa.getShortName() + ")" + ts.getValue();
                        } else {
                            prefix = ts.getValue();
                        }
                    } else {
                        prefix = ts.getValue();
                    }
                } else {
                    prefix = ts.getValue();
                }
                b.userName = prefix;
            } else {
                b.userName = "(#" + ts.getSid() + ")" + ts.getValue();
            }
            res.add(b);
        }

        return res;
    }
    /****************************************************************************************跨服广播部分End**************************************************/


    /****************************************************************************************以下部分为测试方法**************************************************/
    public void testClearUserDataByUid(long userId) {
        BigHitActivityConf actConf = BigHitActivityManager.instance.getCurrentActivity();
        UserBigHitAct userAct = this.getUserAct(userId, actConf);
        this.storageManager.delete(userAct);
    }

}
