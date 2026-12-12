package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameEnums.UserPackageGiftType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPackageGift;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.storage.EntryObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class UserPackageGiftService {

    public static UserPackageGiftService instance;

    protected GameStorageManager storageManager;

    public UserPackageGiftService() {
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
        return this.storageManager.get(clazz, id);
    }

    public <T extends EntryObject> List<T> findByOwnerId(Class<T> clazz, long userId) {
        return this.storageManager.query(clazz, userId);
    }


    public void processLogin(UserInfo user) {
        checkCanReward(user.getId());
        removeInvalidGift(user.getId());
    }

    private void removeInvalidGift(long userId) {
        List<UserPackageGift> gifts = this.findByOwnerId(UserPackageGift.class, userId);
        List<Long> ids = Lists.newArrayList();
        for (UserPackageGift gift : gifts) {
            if (Time.nowLong() - gift.getSendTime() >= GlobalConf.instance.getTakeAllianceOutOfDateDuration() * 1000) {
                ids.add(gift.getId());
            }
        }
        if (ids.size() > 0) {
            this.storageManager.getDbTool().executeUpdate("delete from " + UserPackageGift.EntryTableName +
                    " where id in (" + StringUtils.join(ids, ",") + ");", new Object[] {});
        }
    }

    public void checkCanReward(long userId) {
        List<UserPackageGift> gifts = findGifts(userId, 0);
        boolean isHaveGift = false;
        for (UserPackageGift gift : gifts) {
            if (Time.nowLong() - gift.getSendTime() < GlobalConf.instance.getTakeAllianceValidTimeDuration() * 1000) {
                isHaveGift = true;
                break;
            }
        }
        CommonResponse.getUpdate(userId).packageGiftCanReward = isHaveGift ? 1 : 0;
    }
    
    
    public List<UserPackageGift> findGifts(long userId, int type) {
        List<UserPackageGift> list =  Lists.newArrayList();
        list = this.findByOwnerId(UserPackageGift.class, userId);
//        list = this.storageManager.getDbTool().queryList("select * from " + UserPackageGift.EntryTableName + " where user_id=? and rewarded=? ", UserPackageGift.class, new Object[] { userId,type });
        List<UserPackageGift> typeList = Lists.newArrayList();
        for(UserPackageGift gift : list){
            if(gift.getRewarded() == type){
                typeList.add(gift);
            }
        }
        Collections.sort(typeList, new Comparator<UserPackageGift>() {
            @Override
            public int compare(UserPackageGift o1, UserPackageGift o2) {
                return Long.compare(o1.getId(), o2.getId());
            }
        });
        return typeList;
    }

    public List<UserPackageGift> findAllGifts(long userId) {
        List<UserPackageGift> list = this.findByOwnerId(UserPackageGift.class, userId);
        return list;
    }


    public void deletePackageGift(UserPackageGift packageGift) {
        this.storageManager.delete(packageGift);
    }

    public void createPackageGift(long sendid, UserPackageGiftType actionType, long userId, int anonymousSendPackageGift, List<Reward> rewards, String packageName, int layer) {
        UserPackageGift gift = new UserPackageGift();
        UserInfo sendUser = AccountService.instance.getUserInfo(sendid);
        gift.setSendUserId(sendUser.getId());
        gift.setUserId(userId);
        gift.setSendAction(actionType.id());
        gift.setSendTime(Time.nowLong());
        gift.setAnonymous(anonymousSendPackageGift);
        gift.setRewarded(0);
        gift.setRewards(RewardUtil.toList(rewards));
        if(actionType.id() == UserPackageGiftType.Payment.id() || actionType.id() == UserPackageGiftType.UseItem.id()){
            gift.setPackageName(packageName);
        }
        gift.setLayer(layer);
        
        create(gift); 
        // 产生新的联盟礼物必定会有气泡消息，不需要再去数据库检查
        CommonResponse.getUpdate(userId).packageGiftCanReward = 1;
    }

}
