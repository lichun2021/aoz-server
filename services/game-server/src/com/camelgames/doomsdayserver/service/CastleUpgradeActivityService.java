package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.CastleLevelActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.CastleLevelActivityConf.CastleRewardConf;
import com.camelgames.doomsdayserver.bean.activity.common.MainCityBPActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserCastleUpgradeActivity;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.mail.SysMail;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.common.CastleUpgradeActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.MainCityBPActivityManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.text.MessageFormat;
import java.util.List;

public class CastleUpgradeActivityService {

    public static CastleUpgradeActivityService instance;

    private GameStorageManager storageManager;

    public CastleUpgradeActivityService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createInfo(UserCastleUpgradeActivity info) {
        this.storageManager.create(info);
    }

    public void updateInfo(UserCastleUpgradeActivity info) {
        this.storageManager.update(info);
    }

    public void deleteInfo(UserCastleUpgradeActivity info) {
        this.storageManager.delete(info);
    }

    public List<UserCastleUpgradeActivity> findInfos(long userId) {
        return this.storageManager.query(UserCastleUpgradeActivity.class, userId);
    }

    public List<UserCastleUpgradeActivity> findInfos(long userId, long activityId) {
        List<UserCastleUpgradeActivity> ret = Lists.newArrayList();
        List<UserCastleUpgradeActivity> infos = findInfos(userId);
        for (UserCastleUpgradeActivity info : infos) {
            if (info.getActivityId() == activityId) {
                ret.add(info);
            }
        }
        return ret;
    }

    public UserCastleUpgradeActivity findInfo(long userId, long activityId, int level) {
        List<UserCastleUpgradeActivity> infos = this.findInfos(userId, activityId);
        for (UserCastleUpgradeActivity info : infos) {
            if (info.getTarLvl() == level) {
                return info;
            }
        }
        return null;
    }

    public boolean hasValidInfo(long userId, long activityId) {
        List<UserCastleUpgradeActivity> infos = this.findInfos(userId, activityId);
        if (infos.isEmpty()) {
            return false;
        } else {
            for (UserCastleUpgradeActivity info : infos) {
                if (!info.hasReward() && info.isTimeValid()) {
                    return true;
                }
            }
            return false;
        }
    }

    public void processLogin(UserInfo user) {
        checkMail(user);
        long serverOpenTime = ActivityConfManager.instance.getServerLoopOpenTime() * Time.Second;
        if (serverOpenTime == 0) {
            return;
        }
        refreshCastle(user);

        CastleLevelActivityConf curAct = CastleUpgradeActivityManager.instance.getCurrentActivity();
        if (curAct == null) {
            return;
        }
        if (serverOpenTime + curAct.getOpenServerTimeOffset() <= Time.nowLong()) {
            return;
        }
        if (user.getCreateTime() * Time.Second < Time.nowLong() - curAct.getCreateTimeOffset()) {
            return;
        }
        int cityLvl = CityService.instance.getCityLevel(user.getId());
        MainCityBPActivityConf mainCityBPActivityConf = MainCityBPActivityManager.instance.getCurrentActivityConf();
        for (CastleRewardConf conf : curAct.getCastleMap().values()) {
            UserCastleUpgradeActivity info = this.findInfo(user.getId(), curAct.getId(), conf.getLevel());
            if (info == null && mainCityBPActivityConf == null) {
                long startOfDay = Time.nowLong();
                info = new UserCastleUpgradeActivity();
                info.setUserId(user.getId());
                info.setActivityId(curAct.getId());
                info.setEnterTime(Time.nowLong());
                info.setTarLvl(conf.getLevel());
                info.setCurLvl(cityLvl);
                info.setStartTime(startOfDay);
                info.setEndTime(startOfDay + curAct.getDurationOffset());
                this.createInfo(info);
            }
        }
    }

    private void checkMail(UserInfo user) {
        if (!user.isLocalUser()) {
            return;
        }
        long now = Time.nowLong();
        List<UserCastleUpgradeActivity> infos = this.findInfos(user.getId());
        for (UserCastleUpgradeActivity info : infos) {
            if (info.canReward() && !info.hasReward() && info.getEndTime() <= now) {
                info.setRewardTime(now);
                this.updateInfo(info);

                CastleLevelActivityConf actConf = CastleUpgradeActivityManager.instance.getActById(info.getActivityId());
                if (actConf == null) {
                    continue;
                }
                CastleRewardConf rwdConf = actConf.getCastleMap().get(info.getTarLvl());
                if (rwdConf == null) {
                    continue;
                }
                SysMail mail = new SysMail();
                mail.setMailType(MailType.SysAnno);
                mail.setUserId(info.getUserId());
                mail.setReceiver(info.getUserId());
                mail.setReward(RewardUtil.toList(rwdConf.getRewards()));
                MailText titleText = TextService.instance.createMailText(MailTextType.Title, user.getLanguage(), actConf.getTitle(user.getLanguage()));
                mail.setTitle(titleText.getId());
                MailText contentText = TextService.instance.createMailText(MailTextType.Content, user.getLanguage(),
                        MessageFormat.format(actConf.getContent(user.getLanguage()), "" + (info.getTarLvl() + 1)));
                mail.setContent(contentText.getId());
                mail.setStart(0);
                mail.setEnd(0);
                MailService.instance.createRewardMail(mail);
            }
        }
    }

    public void refreshCastle(UserInfo user) {
        CastleLevelActivityConf curAct = CastleUpgradeActivityManager.instance.getCurrentActivity();
        if (curAct == null) {
            return;
        }
        int cityLvl = CityService.instance.getCityLevel(user.getId());
        for (CastleRewardConf conf : curAct.getCastleMap().values()) {
            UserCastleUpgradeActivity info = this.findInfo(user.getId(), curAct.getId(), conf.getLevel());
            if (info != null && info.isTimeValid() && !info.hasReward()) {
                info.setCurLvl(cityLvl);
                this.updateInfo(info);
            }
        }
    }

    public List<Long> getActTips(long userId) {
        List<Long> list = Lists.newArrayList();
        CastleLevelActivityConf curAct = CastleUpgradeActivityManager.instance.getCurrentActivity();
        if (curAct != null) {
            long cnt = 0;
            List<UserCastleUpgradeActivity> infos = this.findInfos(userId, curAct.getId());
            for (UserCastleUpgradeActivity info : infos) {
                if (!info.hasReward() && info.isTimeValid() && info.canReward()) {
                    cnt += 1;
                }
            }
            if (cnt > 0) {
                list.add(curAct.getId());
                list.add(cnt);
            }
        }
        return list;
    }

}
