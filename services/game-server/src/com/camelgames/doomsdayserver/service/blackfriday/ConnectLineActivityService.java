package com.camelgames.doomsdayserver.service.blackfriday;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.PaymentOrder;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.blackfriday.UserConnectLineData;
import com.camelgames.doomsdayserver.bean.activity.blackfriday.UserConnectLineTaskAct;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.blackfriday.ConnectLineActivityConf;
import com.camelgames.doomsdayserver.configs.blackfriday.ConnectLineLineConf;
import com.camelgames.doomsdayserver.configs.blackfriday.ConnectLineProcessConf;
import com.camelgames.doomsdayserver.configs.blackfriday.ConnectLineTaskConf;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewStarLvlRwd;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.FourthAnniversaryBpActivityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.PopPanelSuitActivityService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.TitanService;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.ConnectLineActivityManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * @Title: BlackFridayConnectService
 * @ClassName: com.camelgames.doomsdayserver.service.blackfriday.BlackFridayConnectService.java
 * @Description: 连线服务
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-10-12
 */
public class ConnectLineActivityService {
    public static ConnectLineActivityService instance;

    public ConnectLineActivityService() {
        instance = this;
    }

    private GameStorageManager storageManager;

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void updateUserLineData(UserConnectLineData userLineData) {
        this.storageManager.update(userLineData);
    }

    public UserConnectLineTaskAct getUserConnectLineAct(long userId, ConnectLineActivityConf actConf) {
        List<UserConnectLineTaskAct> userActs = storageManager.query(UserConnectLineTaskAct.class, userId);
        for (UserConnectLineTaskAct t : userActs) {
            if (t.getActId() == actConf.getBase().getId()) {
                return t;
            }
        }

        UserConnectLineTaskAct userAct = new UserConnectLineTaskAct();
        userAct.setUserId(userId);
        userAct.setCurStage(1);
        userAct.setLastLoginDay(LocalDateTime.now().getDayOfYear());
        List<Integer> taskDatas = Lists.newArrayList();
        for (ConnectLineTaskConf taskConf : actConf.getTaskConfList()) {
            taskDatas.add(taskConf.getId());

            if (taskConf.getType() == TaskTypeEnum.LOGIN.id()) {
                if (taskConf.getRequirement() == 1) {
                    taskDatas.add(1);
                    taskDatas.add(1);
                    //增加日志记录内容
                    this.addConnectLineTaskComLog(userId, actConf, taskConf.getId());
                } else {
                    taskDatas.add(0);
                    taskDatas.add(1);
                }
            } else if (taskConf.getType() == TaskTypeEnum.USE_TITAN_XP.id()) {
                if (TitanService.instance.titanLevelMax(userId)) {
                    taskDatas.add(1);
                    taskDatas.add(taskConf.getRequirement());
                    this.addConnectLineTaskComLog(userId, actConf, taskConf.getId());
                } else {
                    taskDatas.add(0);
                    taskDatas.add(0);
                }
            } else if (taskConf.getType() == TaskTypeEnum.USE_TITAN_EQUIP_MATERIAL.id()) {
                if (TitanService.instance.titanEquipPartMax(userId)) {
                    taskDatas.add(1);
                    taskDatas.add(taskConf.getRequirement());
                    this.addConnectLineTaskComLog(userId, actConf, taskConf.getId());
                } else {
                    taskDatas.add(0);
                    taskDatas.add(0);
                }
            } else {
                taskDatas.add(0);
                taskDatas.add(0);
            }
        }

        userAct.setTasks(taskDatas);
        userAct.setActId(actConf.getBase().getId());
        this.storageManager.create(userAct);

        //初始化一下line数据
        getUserConnectLineLine(userId, actConf);

        return userAct;
    }

    public UserConnectLineData getUserConnectLineLine(long userId, ConnectLineActivityConf actConf) {
        List<UserConnectLineData> userLines = storageManager.query(UserConnectLineData.class, userId);
        for (UserConnectLineData l : userLines) {
            if (l.getActId() == actConf.getBase().getId()) {
                return l;
            }
        }
        UserConnectLineData userLineData = new UserConnectLineData();
        userLineData.setUserId(userId);
        List<Integer> lineDatas = Lists.newArrayList();
        for (Map.Entry<Integer, ConnectLineLineConf> e : actConf.getLineMap().entrySet()) {
            lineDatas.add(e.getKey());
            lineDatas.add(0);
        }

        userLineData.setLineIds(lineDatas);
        userLineData.setActId(actConf.getBase().getId());
        this.storageManager.create(userLineData);

        return userLineData;
    }

    public boolean checkCumuLogin(long userId) {
        ConnectLineActivityConf actConf = ConnectLineActivityManager.instance.getCurrentActivity();
        if (actConf == null || !actConf.getBase().isValid()) {
            return false;
        }

        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        if (worldUser == null || worldUser.getCityLevel() <= GlobalConf.instance.getTransferServerLevelLimit()) {
            LoggerService.debug("black friday cumulogin check login cannot init user act data.uid:{},cityLvl:{}, datetime:{}", userId, worldUser != null ? worldUser.getCityLevel() : 0,
                    LocalDateTime.now());
            return false;
        }

        UserConnectLineTaskAct userTask = ConnectLineActivityService.instance.getUserConnectLineAct(userId, actConf);

        int dayOfYear = LocalDateTime.now().getDayOfYear();
        if (userTask.getLastLoginDay() == dayOfYear) {
            LoggerService.debug("black friday connect line user login same day ,uid:{}", userId);
            return false;
        } else {
            userTask.setLastLoginDay(dayOfYear);
            this.storageManager.update(userTask);
            return true;
        }
    }

    public void processLogin(UserInfo user) {
        //黑五连线活动记录累积登录任务完成情况
        if (ConnectLineActivityService.instance.checkCumuLogin(user.getId())) {
            ConnectLineActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.LOGIN.id(), 1);
        }
    }

    public void recordTaskProgress(long userId, int type, int addValue) {
        recordTaskProgress(userId, type, addValue, null);
    }

    public void recordTaskProgress(long userId, int type, int addValue, PaymentOrder order) {
        try {
            LoggerService.debug("black friday connect line add task,uid:{}, type:{}, addV:{}", userId, type, addValue);
            ConnectLineActivityConf actConf = ConnectLineActivityManager.instance.getCurrentActivity();
            if (actConf == null || !actConf.getBase().isValid()) {
                return;
            }
            if (!isNeedRecord(userId)) {
                LoggerService.debug("black friday connect line this user no need record task progress,as his level is less than limit, uid:{}, taskType:{}", userId, type);
                return;
            }
            MapNodeManager.getInstance().lockUser(userId);
            WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
            Assertion.notNull(user, RPCErrorType.ErrorDataError, "no such user, userId=" + userId);
            UserConnectLineTaskAct userAct = this.getUserConnectLineAct(userId, actConf);
            //取出来16给我任务进行对应的检查
            List<Integer> dealSubTasks = userAct.getTasks().subList((userAct.getCurStage() - 1) * 48, 48 * userAct.getCurStage());
            Map<Integer, List<Integer>> taskTypeTaskIdListMap = actConf.getTaskTypeTaskIdMap(userAct.getCurStage());
            if (taskTypeTaskIdListMap.isEmpty()) {
                LoggerService.debug("black friday connect line data error, uid {} is not correct stage.{}", userId, userAct.getCurStage());
                return;
            }
            List<Integer> taskTypeTaskIdList = actConf.getTaskTypeTaskIdMap(userAct.getCurStage()).get(type);
            if (taskTypeTaskIdList == null || taskTypeTaskIdList.isEmpty()) {
                LoggerService.debug("black friday connect type {} no task here, uid:{} return", type, userId);
                return;
            }
            if (order != null) {
                if (order.getConnectLinePage() == 0) {
                    // 购买礼包时，会先走‘购买礼包’的流程，后走礼包包含的黄金
                    if (type == TaskTypeEnum.PACKAGE_BUY.id()) {
                        order.setConnectLinePage(userAct.getCurStage());
                    }
                } else if (order.getConnectLinePage() > 0 && order.getConnectLinePage() != userAct.getCurStage()) {
                    return;
                }
            }
            for (Integer tid : taskTypeTaskIdList) {
                //任务索引乘以3,tid -10001 从0~15
                int userTaskIdIdx = (tid - (userAct.getCurStage() - 1) * 10000 - actConf.getMinTaskId()) * 3/* + (userAct.getCurStage() - 1) * 16 * 3*/;
                Integer dealTask = dealSubTasks.get(userTaskIdIdx);
                Integer dealTaskStatus = dealSubTasks.get(userTaskIdIdx + 1);
                if (dealTaskStatus.intValue() == GameEnums.BlackFridayTaskStateEnum.UN_FINISH.id()) {
                    int actTaskIndex = (tid - (userAct.getCurStage() - 1) * 10000 - actConf.getMinTaskId()) * 3 + (userAct.getCurStage() - 1) * 16 * 3;
                    userAct.getTasks().set(actTaskIndex + 2, userAct.getTasks().get(actTaskIndex + 2) + addValue);
                    /*userTaskArr.set(userTaskIdIdx + 2, userTaskArr.get(userTaskIdIdx + 2) + addValue);*/
                    ConnectLineTaskConf taskConf = actConf.getTaskMap().get(dealTask);
                    if (userAct.getTasks().get(actTaskIndex + 2) >= taskConf.getRequirement()) {
                        userAct.getTasks().set(actTaskIndex + 1, GameEnums.BlackFridayTaskStateEnum.COMPLETE.id());
                        addConnectLineTaskComLog(userId, actConf, dealTask);
                        LoggerService.debug("black friday connect add task,uid:{}, type:{}, finalV:{}", userId, type, userAct.getTasks().get(actTaskIndex + 2));
                    }
                }
                LoggerService.debug("black friday connect add task,uid:{}, type:{}, finish, tid:{}", userAct.getUserId(), type, tid);
            }
            checkLineComplete(userId, actConf, dealSubTasks, userAct);
            this.storageManager.update(userAct);
            LoggerService.debug("black friday connect add task,uid:{}, type:{}, finish, tasks:{}", userId, type, userAct.getTasks());
            CommonResponse.getMessage(user.getId()).getUpdate().actTips = ActivityTipService.getTips(user.getId());
            LoggerService.debug("black friday connect add task,uid:{}, type:{}, finish", userId, type);
        } catch (Exception e) {
            LoggerService.error("black friday error occear :uid:{}, type:{}, addValue:{}", userId, type, addValue, e);
        }
    }

    private void checkLineComplete(long userId, ConnectLineActivityConf actConf, List<Integer> userTaskArr, UserConnectLineTaskAct userAct) {
        UserConnectLineData userLineData = this.getUserConnectLineLine(userId, actConf);

        //取出来十条对应的line检查line是不是完成了
        // 此处数据从0~9, 10~19分段检索line完成情况
        int curStage = userAct.getCurStage();
        for (int i = (curStage - 1) * 10; i < (curStage - 1) * 10 + 10; i++) {
            ConnectLineLineConf lineConf = actConf.getLineConfList().get(i);
            if (userLineData.getLineIds().get(i * 2 + 1) > GameEnums.BlackFridayTaskStateEnum.UN_FINISH.id()) {
                LoggerService.debug("black friday connect line completer, uid:{}, lineId:{}", userId, userLineData.getLineIds().get(i));
                continue;
            }

            boolean isNeedUpdateUserLine = true;
            List<Integer> taskIdListForLine = lineConf.getTaskIds();
            for (Integer tid : taskIdListForLine) {
                //任务索引乘以3,tid -10001 从0~15
                int actTaskIndex = (tid - (userAct.getCurStage() - 1) * 10000 - actConf.getMinTaskId() + (userAct.getCurStage() - 1) * 16) * 3;

                Integer changeTeakStatus = userAct.getTasks().get(actTaskIndex + 1);
                if (changeTeakStatus.intValue() == GameEnums.BlackFridayTaskStateEnum.UN_FINISH.id()) {
                    isNeedUpdateUserLine = false;
                    break;
                }
            }

            if (isNeedUpdateUserLine) {
                userLineData.getLineIds().set((lineConf.getId() - 1) * 2 + 1, GameEnums.BlackFridayTaskStateEnum.COMPLETE.id());
                userLineData.setStarNum(userLineData.getStarNum() + 1);
                if (userLineData.getStarNum() > 0 && userLineData.getStarNum() / 10 >= 1 && userLineData.getStarNum() % 10 == 0 && userAct.getCurStage() < actConf.getMaxStage()) {
                    userAct.setCurStage(userAct.getCurStage() + 1);
                }
                this.storageManager.update(userLineData);
                FourthAnniversaryBpActivityService.instance.recordBpTask(userId, GameEnums.FourthAnniversaryBpTask.Act3025LineCount);
                addConnectLineLineComLog(userId, lineConf.getId());
            }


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

    private int calStar(UserConnectLineData userLine) {
        int size = userLine.getLineIds().size();
        int num = 0;
        for (int idx = 0; idx < size; idx += 2) {
            if (userLine.getLineIds().get(idx + 1) == 1) {
                num += 1;
            }
        }
        return num;
    }

    public List<ViewStarLvlRwd> checkStarRwds(UserConnectLineData userConnectLineData, ConnectLineActivityConf actConf) {

        int starNum = this.calStar(userConnectLineData);

        List<ViewStarLvlRwd> list = Lists.newArrayList();
        for (Map.Entry<Integer, ConnectLineProcessConf> ent : actConf.getProcessMap().entrySet()) {
            ViewStarLvlRwd view = new ViewStarLvlRwd();
            view.lvl = ent.getValue().getNum();
            view.status = 0;
            if (starNum >= ent.getKey()) {
                view.status = 1;
            }
            if (userConnectLineData.hasRewardLvl(ent.getValue().getNum())) {
                view.status = 2;
            }
            list.add(view);
        }

        return list;

    }

    public List<Reward> takeTaskReward(List<Integer> takeIds, UserInfo user, UserConnectLineTaskAct userTask, ConnectLineActivityConf actConf) {
        List<Integer> userTaskArrs = userTask.getTasks();

        int userTaskArrsSize = userTaskArrs.size();
        List<Reward> allRwds = Lists.newArrayList();
        for (Integer takeId : takeIds) {
            for (int i = 0; i < userTaskArrsSize; i += 3) {
                Integer userTaskId = userTaskArrs.get(i);
                Integer userTaskState = userTaskArrs.get(i + 1);
                if (takeId.intValue() == userTaskId.intValue()) {
                    Assertion.isTrue(userTaskState == GameEnums.BlackFridayTaskStateEnum.COMPLETE.id(), RPCErrorType.ErrorDataError, "user %d taskId %d state %d can not take",
                            userTask.getUserId(), takeId, userTaskState);
                    ConnectLineTaskConf taskConf = actConf.getTaskMap().get(takeId);

                    Assertion.isTrue(taskConf != null, RPCErrorType.ErrorDataError, "user %d taskId %d no conf", userTask.getUserId(), takeId);
                    allRwds = RewardUtil.combine(allRwds, taskConf.getRwds());

                    userTaskArrs.set(i + 1, GameEnums.BlackFridayTaskStateEnum.GET_REWARD.id());
                }
            }
        }

        RewardService.getInstance().giveRewards(user, allRwds);
        this.storageManager.update(userTask);

        CommonResponse.getMessage(user.getId()).getUpdate().actTips = ActivityTipService.getTips(user.getId());

        return allRwds;
    }

    public List<Reward> takeStarReward(int starNum, UserInfo user, UserConnectLineData userConnectLineData, ConnectLineActivityConf actConf) {
        ConnectLineProcessConf progressConf = actConf.getProcessMap().get(starNum);
        Assertion.isTrue(progressConf != null, RPCErrorType.ErrorDataError, "user %d progressConf %d no conf", userConnectLineData.getUserId(), starNum);
        List<Integer> lvlRwds = userConnectLineData.getLvlRwds();

        Assertion.isTrue(!lvlRwds.contains(starNum), RPCErrorType.ErrorDataError, "user %d progressConf %d has already getted", userConnectLineData.getUserId(), starNum);

        lvlRwds.add(starNum);
        RewardService.getInstance().giveRewards(user, progressConf.getRwds());

        this.storageManager.update(userConnectLineData);
        PopPanelSuitActivityService.instance.addSuitPart(user.getId(), progressConf.getRwds());
        CommonResponse.getMessage(user.getId()).getUpdate().actTips = ActivityTipService.getTips(user.getId());

        return progressConf.getRwds();
    }

    public void addConnectLineTaskComLog(long userId, ConnectLineActivityConf actConf, int taskId) {
        try {
            ConnectLineTaskConf taskConf = actConf.getTaskMap().get(taskId);
            RewardLog log = new RewardLog(0, 0, 0, String.valueOf(taskId), String.valueOf(taskConf.getType()));
            log.setLogName("black_friday_connect_line_com_task");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("black_friday_connect_line_com_task log error!");
        }
    }

    public void addConnectLineLineComLog(long userId, int lineId) {
        try {
            RewardLog log = new RewardLog(0, 0, 0, String.valueOf(lineId));
            log.setLogName("black_friday_connect_line_com_line");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("black_friday_connect_line_com_line log error!");
        }
    }

    /****************************************************************************************以下部分为测试方法**************************************************/
    public void testClearUserDataByUid(long userId) {
        ConnectLineActivityConf actConf = ConnectLineActivityManager.instance.getCurrentActivity();
        UserConnectLineTaskAct userTask = this.getUserConnectLineAct(userId, actConf);
        this.storageManager.delete(userTask);

        UserConnectLineData userLine = this.getUserConnectLineLine(userId, actConf);
        this.storageManager.delete(userLine);
    }

}
