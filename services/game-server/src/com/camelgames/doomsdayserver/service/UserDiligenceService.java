package com.camelgames.doomsdayserver.service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.DiligenceType;
import com.camelgames.doomsdayserver.ServerEnums.NewBattlePassTaskType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserDiligence;
import com.camelgames.doomsdayserver.bean.UserDiligenceTotal;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.DiligenceConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.EntryObject;
import com.google.common.collect.Sets;

public class UserDiligenceService {

    public static UserDiligenceService instance;

    protected GameStorageManager storageManager;

    public UserDiligenceService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public <T extends EntryObject> void create(T t) {
        this.storageManager.create(t);
    }

    public <T extends EntryObject> void delete(T t) {
        this.storageManager.delete(t);
    }

    public <T extends EntryObject> void update(T t) {
        this.storageManager.update(t);
    }

    public <T extends EntryObject> T findById(Class<T> clazz, long id) {
        return this.storageManager.getCross(clazz, id);
    }

    public <T extends EntryObject> List<T> findByOwnerId(Class<T> clazz, long userId) {
        return this.storageManager.query(clazz, userId);
    }


    public void processLogin(UserInfo user) {
        Map<Integer, DiligenceConf> confMap = ConfigManager.getInstance().getDiligenceConfMap();
        List<UserDiligence> diligences = this.findDiligences(user.getId());
        Set<Integer> initDiligenceIds = Sets.newHashSet(confMap.keySet());
        for (UserDiligence diligence : diligences) {
            if (confMap.containsKey(diligence.getGid())) {
                initDiligenceIds.remove(diligence.getGid());
            } else {
                this.deleteDiligence(diligence);
            }
        }
        for (int diligenceId : initDiligenceIds) {
            initDiligence(user, diligenceId);
        }
        
        UserDiligenceTotal userDiligenceTotal = this.findDiligenceTotal(user.getId());
        if(userDiligenceTotal == null){
            userDiligenceTotal = new UserDiligenceTotal();
            List<Integer> stepStatus = userDiligenceTotal.getStepStatus();
            userDiligenceTotal.setUserId(user.getId());
            stepStatus.add(0);
            stepStatus.add(0);
            stepStatus.add(0);
            stepStatus.add(0);
            stepStatus.add(0);
            stepStatus.add(0);
            this.createDiligenceTotal(userDiligenceTotal);
        }

        this.refreshDiligences(user);
        
        checkCanReward(user.getId());
    }
    
    /**
     * 检查是否有可领的勤政奖励
     */
    public void checkCanReward(long userId){
        UserDiligenceTotal userDiligenceTotal = this.findDiligenceTotal(userId);
        boolean canReward = false;
        if(userDiligenceTotal != null){
            if(userDiligenceTotal.getValue() >= GlobalConf.instance.getGodRewardsNum() ){
                canReward = true;
            }
            List<Integer> stepStatus = userDiligenceTotal.getStepStatus();
            for(int step : stepStatus){
                if(step == 1){
                    canReward = true;
                    break;
                }
            }
            CommonResponse.getUpdate(userId).diligenceTotalValue = userDiligenceTotal.getValue();
        }
        if(canReward){
            CommonResponse.getUpdate(userId).diligenceCanReward = 1;
        }else {
            CommonResponse.getUpdate(userId).diligenceCanReward = 0;
        }
        
        
    }
    
    private void initDiligence(UserInfo user, int diligenceId) {
        DiligenceConf conf = ConfigManager.getInstance().getDiligenceConfMap().get(diligenceId);
        UserDiligence diligence = new UserDiligence();
        diligence.setUserId(user.getId());
        diligence.setGid(conf.getId());
        diligence.setCurrentValue(0);
       
        this.createDiligence(diligence);
    }
    
    public void createDiligenceTotal(UserDiligenceTotal diligenceTotal){
        this.storageManager.create(diligenceTotal);
    }
    
    public UserDiligenceTotal findDiligenceTotal(long userId){
        return this.storageManager.getCross(UserDiligenceTotal.class, userId);
    }
    
    public void deleteDiligenceTotal(UserDiligenceTotal diligenceTotal){
        this.storageManager.delete(diligenceTotal);
    }
    
    public void createDiligence(UserDiligence diligence) {
        this.storageManager.create(diligence);
    }
    
    public List<UserDiligence> findDiligences(long userId) {
        List<UserDiligence> list = this.storageManager.query(UserDiligence.class, userId);
        Collections.sort(list, new Comparator<UserDiligence>() {
            @Override
            public int compare(UserDiligence o1, UserDiligence o2) {
                return Integer.compare(o1.getGid(), o2.getGid());
            }
        });
        return list;
    }
    
    public void deleteDiligence(UserDiligence diligence) {
        this.storageManager.delete(diligence);
    }


    public void refreshDiligences(UserInfo user) {
        List<UserDiligence> diligences = this.findDiligences(user.getId());
        for(UserDiligence diligence : diligences){
            if (diligence != null && diligence.needClear()) {
                diligence.clear();
                this.update(diligence);
            }

        }
    }


    public void record(long userId, DiligenceType type, int count) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (type == null)
            return;
        if (count <= 0)
            return;
        
        this.refreshDiligences(user);
        UserDiligenceTotal diligenceTotal = this.findDiligenceTotal(userId);
        Assertion.notNull(diligenceTotal, RPCErrorType.ErrorDataError, "diligenceTotal is null userId {}", userId);
        DiligenceConf conf = ConfigManager.getInstance().getDiligenceConfMap().get(type.id());
        int currentTotalNum = diligenceTotal.getValue();
        List<UserDiligence> userDiligences = findDiligences(user.getId());
        for(UserDiligence userDiligence : userDiligences){
            if(userDiligence.getGid() != conf.getId()){
                continue;
            }
            int addNum = (int)(count*conf.getCoe());
            addNum = Math.min(addNum, conf.getMaxnum()-userDiligence.getCurrentValue());
            
            if(userDiligence.getCurrentValue() < conf.getMaxnum()){
                userDiligence.setCurrentValue(Math.min(userDiligence.getCurrentValue()+addNum,  conf.getMaxnum()));
            }
            diligenceTotal.setValue(currentTotalNum + addNum);
            refreshDiligenceTotalSteps(diligenceTotal,false);
            update(userDiligence);
            update(diligenceTotal);
        }
        
        AccountService.instance.update(user);
        checkCanReward(user.getId());
        CommonResponse.getUpdate(userId).diligenceTotalValue = diligenceTotal.getValue();
        NewBattlePassService.instance.asynRecord(user, NewBattlePassTaskType.DiligenceScore, diligenceTotal.getValue());
    }
    
    public void refreshDiligenceTotalSteps(UserDiligenceTotal diligenceTotal,boolean isReward){
        List<Integer> godRewadsZcoin = GlobalConf.instance.getGodRewardsZcoin();
        List<Integer> stepStatus = diligenceTotal.getStepStatus();
        int currentValue = diligenceTotal.getValue();
        for(int i = 0;i < stepStatus.size(); i++){
            int j = i *2;
            if(isReward){
                if(currentValue >= godRewadsZcoin.get(j)){
                    stepStatus.set(i, 1);
                }else {
                    stepStatus.set(i, 0);
                }
            }else {
                if(stepStatus.get(i) == 0 && currentValue >= godRewadsZcoin.get(j)){
                    stepStatus.set(i, 1);
                }
            }
           
        }
        
        update(diligenceTotal);
    }

}
