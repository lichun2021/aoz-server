package com.camelgames.doomsdayserver.service;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.TutorialType;
import com.camelgames.doomsdayserver.bean.TutorialInfo;
import com.camelgames.doomsdayserver.bean.TutorialTaskInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.TutorialConf;
import com.camelgames.doomsdayserver.configs.TutorialShowConf;
import com.camelgames.doomsdayserver.configs.TutorialTaskConf;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class TutorialService {

    public static TutorialService instance;

    protected GameStorageManager storageManager;

    public TutorialService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(TutorialInfo tutorial) {
        this.storageManager.create(tutorial);
    }

    public void createTask(TutorialTaskInfo task) {
        this.storageManager.create(task);
    }

    public void update(TutorialInfo tutorial) {
        this.storageManager.update(tutorial);

        CommonResponse.getUpdate(tutorial.getUserId()).finishTutorial = tutorial.getFinishStatus();
        CommonResponse.getUpdate(tutorial.getUserId()).tutorShowIds = Lists.newArrayList(tutorial.getShowIds());
        if (!tutorial.isFinish())
            CommonResponse.getUpdate(tutorial.getUserId()).tutorial = Lists.newArrayList(tutorial.getStep());
    }

    public void update(TutorialTaskInfo task) {
        this.storageManager.update(task);
    }

    public void delete(TutorialInfo tutorial) {
        this.storageManager.delete(tutorial);
    }

    public TutorialInfo findById(long userId) {
        return this.storageManager.getCross(TutorialInfo.class, userId);
    }

    public TutorialTaskInfo findTask(long userId) {
        return this.storageManager.getCross(TutorialTaskInfo.class, userId);
    }

    public void processLogin(UserInfo user) {
        TutorialInfo tutorial = findById(user.getId());
        if (tutorial == null) {
            tutorial = new TutorialInfo();
            tutorial.setUserId(user.getId());
            TutorialService.instance.create(tutorial);
        }
//        checkUserTutor(user, tutorial);
        
//        boolean finished = true;
//        for(Integer step : ConfigManager.getInstance().getTutorialConfMap().keySet()){
//            if(!tutorial.getStep().contains(step)){
//                finished = false;
//                break;
//            }
//        }
//        tutorial.setFinish(finished);
//        TutorialService.instance.update(tutorial);
    }


    /**
     * 强制引导是否完成.
     * 
     * @param userId
     * @return
     */
    public boolean isFinishForceStep(long userId) {
        TutorialInfo tutorial = this.findById(userId);
        if (tutorial == null)
            return false;

        UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(userId);
        Map<Integer, TutorialConf> map = (userInfoExt == null || userInfoExt.getTutorialIndex() == 0) ? ConfigManager.getInstance().getTutorialConfMap()
                : ConfigManager.getInstance().getTutorialConfMap1();
        for (TutorialConf conf : map.values()) {
            if (conf.getType() != 1) {
                continue;
            }
            if (!tutorial.getStep().contains(conf.getId()))
                return false;
        }
        return true;
    }
    
    
    /**
     * 记录任务打点
     * 
     * @param userId
     * @param type
     *            任务类型
     * @param v1
     *            相关类型的前置条件
     * @param v2
     *            数值.
     */
    public void recordTutorTask(long userId, TutorialType type, int v1, int v2) {
        if (v2 <= 0)
            return;
        LoggerService.debug("userTutorial task record.uid=" + userId + ",type=" + type + ",v1=" + v1 + ",v2=" + v2);
        TutorialInfo info = findById(userId);
        if (info != null && info.isFinish()) {
            return;
        }
        TutorialTaskInfo task = findTask(userId);
        if (task == null) {
            task = new TutorialTaskInfo();
            task.setUserId(userId);
            createTask(task);
        }
        // 过滤配置,找到可增加的.
        Map<Integer, TutorialTaskConf> confs = ConfigManager.getInstance().getTutorialTaskConfMap();
        // 可记录的ids
        List<Integer> addIds = Lists.newArrayList();
        for (TutorialTaskConf conf : confs.values()) {
            if (conf.getType() != type) {
                continue;
            }
            if (type.useV1() && !conf.getV1().contains(v1)) {
                continue;
            }
            addIds.add(conf.getTaskGid());
        }
        if (addIds.size() == 0) {
            return;
        }
        boolean hasFinishStep = false;
        Map<Integer, Integer> userTasks = task.getTasks();
        if (userTasks == null) {
            userTasks = Maps.newHashMap();
            task.setTasks(userTasks);
        }
        UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(userId);
        Map<Integer, TutorialConf> stepConfs = (userInfoExt == null || userInfoExt.getTutorialIndex() == 0) ? ConfigManager.getInstance().getTutorialConfMap()
                : ConfigManager.getInstance().getTutorialConfMap1();
        for (Integer taskId : addIds) {
            Integer oldValue = userTasks.get(taskId);
            if (oldValue == null) {
                oldValue = 0;
            }
            if (type.needCumulative()) {
                userTasks.put(taskId, oldValue + v2);
            } else {
                userTasks.put(taskId, v2);
            }
            if (userTasks.get(taskId) < confs.get(taskId).getV2()) {
                continue;
            }
            if (info == null) {
                info = new TutorialInfo();
                info.setUserId(userId);
                create(info);
            }

            for (TutorialConf tc : stepConfs.values()) {
                if (tc.getTaskGid() != taskId) {
                    continue;
                }
                if (info.getStep().contains(tc.getId())) {
                    continue;
                }
                info.getStep().add(tc.getId());
                hasFinishStep = true;
//                UserStatService.instance.tutorRecord(userId, tc.getId());
                LoggerService.debug("userTutorial finished step.uid=" + userId + ",step=" + tc.getId());
            }
        }
        update(task);
        if (hasFinishStep) {
            // 补充中间缺失.
            int max = info.getMaxTutorialGid();
            for (TutorialConf tc : stepConfs.values()) {
                if (tc.getId() > max) {
                    continue;
                }
                if (info.getStep().contains(tc.getId())) {
                    continue;
                }
                if (tc.getType() == 0) {
                    continue;
                }
                info.getStep().add(tc.getId());
            }
            update(info);
        }
    }

    /**
     * 记录需要推送的id.前端查看后调用rpc删除.
     * 
     * @param uid
     * @param type
     * @param gid
     * @param value
     */
    public void recordTutorShow(long uid, TutorialType type, int gid, int value) {
        Map<Integer, TutorialShowConf> confs = ConfigManager.getInstance().getTutorialShowConfMap();
        if (confs == null || confs.size() == 0) {
            return;
        }
        TutorialInfo tutor = this.findById(uid);
        if (tutor == null) {
            return;
        }
//        RaceType userRace = CityService.instance.getUserRace(uid);
        List<Integer> canShow = Lists.newArrayList();
        for (TutorialShowConf conf : confs.values()) {
            if (conf.getType() != type) {
                continue;
            }
            if (conf.getValueGid() > 0 && conf.getValueGid() != gid) {
                continue;
            }
//            if (type != TutorialType.FIRST_GET_HERO && conf.getValue() != value) {
//                continue;
//            }
            if (tutor.getShowIds().contains(conf.getId())) {
                continue;
            }
//            if (conf.getRace() != null && conf.getRace() != userRace) {
//                // 种族不符.
//                continue;
//            }
            canShow.add(conf.getId());
        }
        if (canShow.size() == 0) {
            return;
        }
        tutor.getShowIds().addAll(canShow);
        this.update(tutor);
    }
}

