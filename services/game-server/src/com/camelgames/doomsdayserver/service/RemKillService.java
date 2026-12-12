package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPveInfo;
import com.camelgames.doomsdayserver.bean.UserRemKill;
import com.camelgames.doomsdayserver.bean.mail.RemKillRemindMail;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.RemKillBaseConf;
import com.camelgames.doomsdayserver.configs.RemKillLevelConf;
import com.camelgames.doomsdayserver.service.battle.NpcService;

import java.util.List;

public class RemKillService {

    public static RemKillService instance;

    protected GameStorageManager storageManager;

    public RemKillService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserRemKill rem) {
        this.storageManager.create(rem);
    }

    public void update(UserRemKill rem) {
        this.storageManager.update(rem);
    }

    public List<UserRemKill> getRemKills(long userId) {
        return this.storageManager.query(UserRemKill.class, userId);
    }

    public UserRemKill getOrCreateRemKills(long userId, int gid, int stage) {
        List<UserRemKill> list = this.storageManager.query(UserRemKill.class, userId);
        for (UserRemKill rem : list) {
            if (rem.getGid() == gid && rem.getStage() == stage) {
                return rem;
            }
        }

        UserRemKill rem = new UserRemKill();
        rem.setUserId(userId);
        rem.setGid(gid);
        rem.setStage(stage);
        RemKillLevelConf conf = ConfigManager.getInstance().getRemKillBaseConfMap().get(gid).getLevelConfs().get(stage);
        rem.setSoliders(conf.randomSoliders());
        this.create(rem);
        return rem;
    }

    public void processLogin(UserInfo user) {
        trySendRemKillRemindMail(user);
    }

    public boolean canStartRemKillMarch(long userId, RemKillBaseConf remConf) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        UserPveInfo pve = NpcService.instance.getUserPveInfo(user);
        int leftCount = GlobalConf.instance.getRemKillTimes() - pve.getRemKillTodayTimes();
        
        int gidLeftCount = remConf.getCount() != -1 ? remConf.getCount() - pve.getRemKillTimes(remConf.getGid()) : Integer.MAX_VALUE;
        for (TroopInfo troopInfo : TroopService.instance.getTroopInfoList(userId)) {
            if (!TroopService.instance.isWithdraw(troopInfo) && troopInfo.getMarchType() == MarchType.remKill) {
                leftCount -= troopInfo.getCount();
                if (troopInfo.getRemKillGid() == remConf.getGid()) {
                    gidLeftCount -= troopInfo.getCount();
                }
            }
        }

        return leftCount > 0 && gidLeftCount > 0;
    }

    public boolean hasRemKillMarch(long userId, RemKillBaseConf remConf) {
        for (TroopInfo troopInfo : TroopService.instance.getTroopInfoList(userId)) {
            if (!TroopService.instance.isWithdraw(troopInfo) && troopInfo.getMarchType() == MarchType.remKill) {
                if (troopInfo.getRemKillGid() == remConf.getGid()) {
                    return true;
                }
            }
        }
        return false;
    }

    public void trySendRemKillRemindMail(UserInfo user) {
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        UserPveInfo pve = NpcService.instance.getUserPveInfo(user);
        if (pve != null && cityLevel >= GlobalConf.instance.getRemKillOpenLevel() && !pve.isRemKillRemind()) {
            pve.setRemKillRemind(true);
            NpcService.instance.update(pve);

            RemKillRemindMail mail = new RemKillRemindMail();
            mail.setUserId(user.getId());
            mail.setReceiver(user.getId());
            mail.setMailType(MailType.RemKillRemind);
            MailService.instance.createNewMail(mail);
        }
    }

}
