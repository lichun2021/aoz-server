package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameEnums.BuildingStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.UserSwitch;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.OfflineConf;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;

public class UserSwitchService {

    public static UserSwitchService instance;

    protected GameStorageManager storageManager;

    public UserSwitchService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserSwitch userSwitch) {
        this.storageManager.create(userSwitch);
    }

    public void update(UserSwitch userSwitch) {
        this.storageManager.update(userSwitch);
    }

    public void delete(UserSwitch userSwitch) {
        this.storageManager.delete(userSwitch);
    }

    public UserSwitch findByUserId(long userId) {
        return this.storageManager.getCross(UserSwitch.class, userId);
    }

    public void processLogin(UserInfo user) {
        UserSwitch userSwitch = this.findByUserId(user.getId());
        if (userSwitch == null) {
            Map<Integer, Integer> switches = Maps.newHashMap();
            for (GlobalType gt : GlobalType.getSwitchTypeList()) {
                switches.put(gt.id(), UserSwitch.OPEN);
            }

            userSwitch = new UserSwitch();
            userSwitch.setUserId(user.getId());
            userSwitch.setSwitches(switches);
            userSwitch.setLast(0);

            this.create(userSwitch);
        } else {
            for (GlobalType gt : GlobalType.getSwitchTypeList()) {
                if (!userSwitch.getSwitches().containsKey(gt.id())) {
                    userSwitch.getSwitches().put(gt.id(), UserSwitch.OPEN);
                    this.update(userSwitch);
                }
            }
        }
        refreshSwitch(user);
        refreshAcceptHelp(user.getId());
    }
    
    public void refreshSwitch(UserInfo user) {
        UserSwitch swi = this.findByUserId(user.getId());
        if (swi != null) {
            Random rdm = new Random(Time.nowLong());
            swi.setFarmVertifyCode(rdm.nextInt(10000));
            swi.setBuildVertifyCode(rdm.nextInt(10000) + 100000);
            this.update(swi);

            CommonResponse.getUpdate(user.getId()).farmVertifyCode = swi.getFarmVertifyCode();
            CommonResponse.getUpdate(user.getId()).buildVertifyCode = swi.getBuildVertifyCode();
        }
    }


    public boolean isOpen(long userId, NoticeType noticeType) {
        boolean open = true;

        long noticeId = noticeType.id();
        OfflineConf conf = ConfigManager.getInstance().getOfflineTextConfMap().get(noticeId);
        if (conf != null) {
            UserSwitch userSwitch = this.findByUserId(userId);
            if (userSwitch != null && userSwitch.getSwitches().containsKey(conf.getCategory())) {
                open = userSwitch.isOpen(conf.getCategory());
            }
        }

        return open;
    }
    
    private boolean isNightCloseSound(long userId, NoticeType noticeType) {
        boolean open = false;

        long noticeId = noticeType.id();
        OfflineConf conf = ConfigManager.getInstance().getOfflineTextConfMap().get(noticeId);
        if (conf != null) {
            UserSwitch userSwitch = this.findByUserId(userId);
            if (userSwitch != null && userSwitch.getSwitches().containsKey(conf.getCategory())) {
                open = userSwitch.isCloseSoundAtNight(conf.getCategory());
            }
        }

        return open;
    }

    public List<Integer> getUserSwithList(long userId) {
        UserSwitch userSwitch = UserSwitchService.instance.findByUserId(userId);
        List<Integer> list = Lists.newArrayList();
        for (Entry<Integer, Integer> ent : userSwitch.getSwitches().entrySet()) {
            if (GlobalType.isUserSwitch(ent.getKey())) {
                list.add(ent.getKey());
                list.add(ent.getValue());
            }
        }
        return list;
    }

    public Boolean isOpenPushSound(long userId, NoticeType noticeType){
       boolean isNightCloseSound =  isNightCloseSound(userId, noticeType);
       return !isNightCloseSound || !SystemPushNotificationService.instance.userClientIsNight(userId);
        
    }

    public void refreshAcceptHelp(long userId) {
        UserSwitch swi = this.findByUserId(userId);
        if (swi == null || Time.isSameDay(Time.nowLong(), swi.getAcceptHelpTime() * Time.Second)) {
            return;
        }
        swi.setAcceptHelpCount(GlobalConf.instance.getAcceptHelpCount());
        swi.setAcceptHelpTime(Time.nowInt());
        this.update(swi);
        CommonResponse.getUpdate(userId).hospitalAcceptHelpCount = swi.getAcceptHelpCount();
    }

    public void doAcceptHelp(Building building) {
        if (building.getGid() == GlobalType.cityHospital.id() && building.getStatus() == BuildingStatus.producing) {
            UserSwitchService.instance.refreshAcceptHelp(building.getUserId());
            UserSwitch swi = UserSwitchService.instance.findByUserId(building.getUserId());
            if (swi != null) {
                swi.setAcceptHelpCount(Math.max(0, swi.getAcceptHelpCount() - 1));
                UserSwitchService.instance.update(swi);
                CommonResponse.getUpdate(building.getUserId()).hospitalAcceptHelpCount = swi.getAcceptHelpCount();
            }
        }
    }

    /**
     * 登陆时同步用户手机的推送开关状态，true：用户开启。false：用户关闭
     * @param userId
     * @param isClientOpenPush
     */
    public void synClientOpenPushStatus(long userId, boolean isClientOpenPush){
        UserSwitch swi = this.findByUserId(userId);
        if (swi == null ) {
            return;
        }

        //仅仅在设置发生了变化的时候执行更新操作
        if(isClientOpenPush != swi.isClientOpenPush()) {
            swi.setClientOpenPush(isClientOpenPush);
            this.update(swi);
        }
    }

    public Integer getUserSwitchVal(long userId, int switchGid) {
        UserSwitch userSwitch = this.findByUserId(userId);
        if (userSwitch == null) {
            return 0;
        }
        if (switchGid == GlobalType.switchTroopAndBattle2.id()) {
            UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(userId);
            return userInfoExt.getAttackerPowerLimit();
        }
        return userSwitch.getSwitches().getOrDefault(switchGid, 0);
    }

    /**
     * 先检查开关是否打开, 然后返回开关对应的值
     *
     * @param switchGid 开关的Gid
     */
    public int getUserSwitchValWithOpen(long userId, int switchGid) {
        UserSwitch userSwitch = this.findByUserId(userId);
        if (userSwitch == null) {
            return 0;
        }
        if (userSwitch.getSwitches().getOrDefault(switchGid, 0) == 0) {
            // 开关没打开
            return 0;
        }
        if (switchGid == GlobalType.switchTroopAndBattle2.id()) {
            UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(userId);
            return userInfoExt.getAttackerPowerLimit();
        }
        return 0;
    }
}
