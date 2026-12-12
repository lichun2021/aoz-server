package com.camelgames.doomsdayserver.service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.doomsdayserver.GameEnums.AllianceTaskType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.AllianceStageTask;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.configs.AllianceStageTaskConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBuilding;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.AllianceStageTaskChangeEvent;
import com.camelgames.doomsdayserver.schedule.AllianceStageTaskFinishedEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.TerritoryManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

public class AllianceStageTaskService {

    public static AllianceStageTaskService instance;

    protected GameStorageManager storageManager;

    public AllianceStageTaskService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createTask(AllianceStageTask stageTask) {
        this.storageManager.create(stageTask);
    }

    public void updateTask(AllianceStageTask stageTask) {
        this.storageManager.update(stageTask);
    }

    public void deleteTask(AllianceStageTask stageTask) {
        this.storageManager.delete(stageTask);
    }

    public List<AllianceStageTask> findStageTasks(long allianceId) {
        List<AllianceStageTask> list = this.storageManager.query(AllianceStageTask.class, allianceId);
        Collections.sort(list, new Comparator<AllianceStageTask>() {
            @Override
            public int compare(AllianceStageTask o1, AllianceStageTask o2) {
                return Integer.compare(o1.getTaskId(), o2.getTaskId());
            }
        });
        return list;
    }
    
    public void onBootstrap() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        List<Long> alliances = dbTool.getJdbcTemplate().queryForList("select id from " + AllianceInfo.EntryTableName, Long.class);
        for (long allianceId : alliances) {
            initAllStageTasks(allianceId);
        }
    }

    public void initAllStageTasks(long allianceId){
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(allianceId);
        if(allianceInfo != null && allianceInfo.getInitStageTask() == 0){
            Map<Integer, AllianceStageTaskConf> confMap = ConfigManager.getInstance().getAllianceStageTaskConfMap();
            Set<Integer> initTaskIds = Sets.newHashSet(confMap.keySet());
            for (int taskId : initTaskIds) {
                initStageTask(allianceInfo, taskId);
            }
            LoggerService.debug(allianceInfo.getId()+" init stage task complete");
            allianceInfo.setInitStageTask(1);
            AllianceService.instance.update(allianceInfo);
            
            tryUpdateStageTaskFlag(allianceId);
        }
       
    }

    private void initStageTask(AllianceInfo alliance, int taskId) {
        AllianceStageTaskConf conf = ConfigManager.getInstance().getAllianceStageTaskConfMap().get(taskId);
        AllianceStageTask task = new AllianceStageTask();
        task.setAllianceId(alliance.getId());
        task.setTaskId(conf.getTaskId());
        task.setGroupId(conf.getGroupId());
        task.setTargetValue(conf.getTargetCount());
        int current = 0;
        switch (conf.getTaskType()) {
        case allianceCityLv:{
            current = 0;
            AllianceBuildingInfo allianceBuildingInfo = AllianceBuildingService.instance.getAllianceBuilding(alliance.getId(), GlobalType.mapAllianceCity);
            if(allianceBuildingInfo != null){
                current =  allianceBuildingInfo.getLevel() + 1;
            }
        }
            break;
        case createFlag:{
//            List<AllianceBuildingInfo> flags = AllianceBuildingService.instance.getAllianceBuildings(alliance.getId(), GlobalType.mapAllianceFlag);
//            current = flags.size();
            current = 0;
        }
            break;
        case superResource:{
            int currentCount = TerritoryManager.instance.getAllSuperResourceNodeInAllianceTerritory(alliance.getId()).size();
            current = currentCount;
//            current = 0;
        }
            break;
        case DonateScore:{
            current = 0;
        }
            break;
        case HelpReq:{
            current = 0;    
        }
            break;
        case RemAttack:{
            current = 0;
        }
            break;
        case KillMonster:{
            current = 0;
        }
            break;
        default:
            break;
        }
        task.setCurrentValue(current);
        this.createTask(task);
    }

    public void recordStageTask(long allianceId, AllianceTaskType taskType, int param1) {
        recordStageTask(allianceId, taskType, param1, 0);
    }

    public void recordStageTask(long allianceId, AllianceTaskType taskType, int param1, int param2) {
        List<AllianceStageTask> tasks = this.findStageTasks(allianceId);
        List<AllianceStageTask> currentGroupTasks = findCurrentGroupTask(allianceId);
        int currentGroup = 0;
        if(currentGroupTasks.size() > 0){
            currentGroup = currentGroupTasks.get(0).getGroupId();
        }
        int newGroup = currentGroup;
        for (AllianceStageTask task : tasks) {
            if (task.isComplete()) {
                continue;
            }
            AllianceStageTaskConf conf = ConfigManager.getInstance().getAllianceStageTaskConfMap().get(task.getTaskId());
            if (conf == null || conf.getTaskType() != taskType) {
                continue;
            }
            long current = task.getCurrentValue();
            switch (conf.getTaskType()) {
            case allianceCityLv:{
                AllianceBuildingInfo allianceBuildingInfo = AllianceBuildingService.instance.getAllianceBuilding(allianceId, GlobalType.mapAllianceCity);
                if(allianceBuildingInfo != null){
                    current =  allianceBuildingInfo.getLevel() + 1;
                }
                
            }
                break;
            case createFlag:{
                List<AllianceBuildingInfo> buildings = AllianceBuildingService.instance.getAllianceBuildings(allianceId);
                int flagCount = 0;
                for (AllianceBuildingInfo buildingInfo : buildings) {
                    if (buildingInfo.getGid() == GlobalType.mapAllianceFlag.getId()) {
                        flagCount++;
                    }
                }
                if(flagCount > current){
                    current = flagCount;
                }
            }
                break;
            case superResource:{
                int currentCount = TerritoryManager.instance.getAllSuperResourceNodeInAllianceTerritory(allianceId).size();
                if(currentCount > current){
                    current = currentCount;
                }
            }
                break;
            case DonateScore:{
                current += param1;
            }
                break;
            case HelpReq:{
                current += 1;    
            }
                break;
            case RemAttack:{
                current += 1;
            }
                break;
            case KillMonster:{
                current += 1;
            }
                break;
            default:
                break;
            }

            if (current > task.getCurrentValue()) {
                task.setCurrentValue(current);
                ScheduleEventManager.instance.submit(new AllianceStageTaskChangeEvent(task ,current));
            }
            if(task.isComplete() && currentGroup == task.getGroupId()){
            	LoggerService.debug("alliance task Complete taskId :{}, allianceId {}",task.getTaskId(),allianceId);
                ScheduleEventManager.instance.submit(new AllianceStageTaskFinishedEvent(allianceId, taskType, task.getTaskId()));
            }
        }
        tryUpdateStageTaskFlag(allianceId);
        List<AllianceStageTask> newGroupTasks = findCurrentGroupTask(allianceId);
        if(newGroupTasks.size() > 0){
            newGroup = newGroupTasks.get(0).getGroupId();
        }
        if(newGroup > currentGroup){
            checkSendAllianceFinishMail(allianceId,newGroup);
        }
    }


    /**
     * 检查下一阶段的完成情况
     * @param allianceId
     * @param newGroup
     */
    private void checkSendAllianceFinishMail(long allianceId, int newGroup) {
        List<AllianceStageTask> newGroupTasks = findCurrentGroupTask(allianceId);
        for(AllianceStageTask task : newGroupTasks){
            if(task.isComplete()){
                AllianceStageTaskConf conf = ConfigManager.getInstance().getAllianceStageTaskConfMap().get(task.getTaskId());
                if(conf != null){
                    ScheduleEventManager.instance.submit(new AllianceStageTaskFinishedEvent(allianceId, conf.getTaskType(), task.getTaskId()));
                }
            }
        }
    }

    public List<AllianceStageTask> findCurrentGroupTask(long allianceId) {
        List<AllianceStageTask> tasks = this.findStageTasks(allianceId);
        int currentGroup = 0;
        for (AllianceStageTask task : tasks) {
            if (!task.isComplete()) {
                currentGroup = task.getGroupId();
                break;
            }
        }

        List<AllianceStageTask> list = Lists.newArrayList();
        for (AllianceStageTask task : tasks) {
            if (task.getGroupId() == currentGroup) {
                list.add(task);
            }
        }
        return list;
    }
    
    /**
     * 当前章节 如果全部完成就是0
     * @param allianceId
     * @return
     */
    public int getCurrentGroup(long allianceId){
    	int currentGroup = 0;
    	
    	List<AllianceStageTask> tasks = this.findStageTasks(allianceId);
        for (AllianceStageTask task : tasks) {
            if (!task.isComplete()) {
                currentGroup = task.getGroupId();
                break;
            }
        }
        
        return currentGroup;
    }

    public List<Integer> getStageTaskFlag(long allianceId) {
        // 如果全部阶段任务都完成了,关闭阶段任务
        boolean groupAllRewards = true;
        List<AllianceStageTask> allTasks = this.findStageTasks(allianceId);
        for (AllianceStageTask task : allTasks) {
            if (!task.isComplete()) {
                groupAllRewards = false;
                break;
            }
        }
        if (groupAllRewards) {
            return Lists.newArrayList(-1);
        }

        List<Integer> ret = Lists.newArrayList();
        List<AllianceStageTask> tasks = this.findCurrentGroupTask(allianceId);
        int groupId = 0;
        int finishNum = 0;
        int totalNum = tasks.size();
        for (AllianceStageTask task : tasks) {
            if (task.isComplete()) {
                finishNum += 1;
            }
            groupId = task.getGroupId();
        }

        ret.add(groupId);
        ret.add(finishNum);
        ret.add(totalNum);
        return ret;
    }

    public void tryUpdateStageTaskFlag(long allianceId) {
        List<AllianceMember> allianceMembers = AllianceService.instance.getAllianceMembers(allianceId);
        if(allianceMembers.size() > 0){
            for(AllianceMember member : allianceMembers){
                CommonResponse.getUpdate(member.getUserId()).allianceStageTaskFlag = this.getStageTaskFlag(allianceId); 
            }
        }
    }
    
    public void tryUpdateStageTaskCanReward(long allianceId, long userId){
    	List<AllianceStageTask> tasks = this.findStageTasks(allianceId);
    	
    	UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(userId);
    	if(userInfoExt == null)
    		return;
    	int currentTaskGroup = getCurrentGroup(allianceId);
    	Set<Integer> canRewardTasks = userInfoExt.getAllianceStageTaskCanReward();
    	if(currentTaskGroup == 0){
    		 for(AllianceStageTask task : tasks){
    			 if(!canRewardTasks.contains(task.getTaskId())){
    				 userInfoExt.addAllianceStageCanReward(task.getTaskId());
    			 }
    		 }
    	}
    	if(currentTaskGroup > 0){
    		 for(AllianceStageTask task : tasks){
    			 if(!canRewardTasks.contains(task.getTaskId())){
    				 if(task.getGroupId() < currentTaskGroup){
    					 userInfoExt.addAllianceStageCanReward(task.getTaskId());
    				 }else if(task.getGroupId() == currentTaskGroup){
    					if(task.isComplete()){
    						userInfoExt.addAllianceStageCanReward(task.getTaskId());
    					}
    				 }
    			 }
    		 }
    	}
    	
    	AccountExtService.instance.update(userInfoExt);
    	
    	CommonResponse.getUpdate(userId).allianceStageTaskCanReward = Lists.newArrayList(userInfoExt.getAllianceStageTaskCanReward());
        CommonResponse.getUpdate(userId).allianceStageTaskFinished = Lists.newArrayList(userInfoExt.getAllianceStageTaskFinished());
    }
    
    public void leaveAlliance(long userId){
    	UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(userId);
    	if(userInfoExt == null)
    		return;
    	userInfoExt.clearAllianceStageTaskCanReward();
    	AccountExtService.instance.update(userInfoExt);
    	CommonResponse.getUpdate(userId).allianceStageTaskCanReward = Lists.newArrayList(userInfoExt.getAllianceStageTaskCanReward());
    }
}
