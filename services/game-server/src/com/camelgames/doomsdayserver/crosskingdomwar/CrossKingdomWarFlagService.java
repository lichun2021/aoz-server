package com.camelgames.doomsdayserver.crosskingdomwar;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.mail.CrossKingdomWarKickoutBlacklandMail;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWar;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWarClearBlacklandFlag;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWarUserFlag;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;

public class CrossKingdomWarFlagService {

    public static CrossKingdomWarFlagService instance;

    protected GameStorageManager storageManager;

    public CrossKingdomWarFlagService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createWarUserFlag(CrossKingdomWarUserFlag flag) {
        this.storageManager.create(flag);
    }

    private CrossKingdomWarUserFlag findWarUserFlag(long warId, long userId) {
        List<CrossKingdomWarUserFlag> flags = this.storageManager.query(CrossKingdomWarUserFlag.class, userId);
        for (CrossKingdomWarUserFlag flag : flags) {
            if (flag.getWarId() == warId)
                return flag;
        }
        return null;
    }

    public void moveInBlackland(long warId, long userId, long allianceId) {
        CrossKingdomWarUserFlag flag = this.findWarUserFlag(warId, userId);
        if (flag == null) {
            flag = new CrossKingdomWarUserFlag();
            flag.setWarId(warId);
            flag.setUserId(userId);
            flag.setAllianceId(allianceId);
            this.createWarUserFlag(flag);
        }
    }

    public boolean isJoinCrossWar(long userId) {
        CrossKingdomWar war = CrossKingdomWarService.instance.getCurrentWar();
        if (war != null && war.inMoveCityStage()) {
            WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
            CrossKingdomWarUserFlag flag = CrossKingdomWarFlagService.instance.findWarUserFlag(war.getId(), userId);
            return flag != null && WorldMapManager.instance.isCityRectInBlacklanRect(user.getCityNodeId());
        }
        return false;
    }

    public void trySendKickoutBlacklandMail(long userId) {
        List<Reward> reward = Lists.newArrayList();
        reward.add(new Reward(GlobalType.itemMoveCityAdvance.id(), 0, 1));

        CrossKingdomWarKickoutBlacklandMail mail = new CrossKingdomWarKickoutBlacklandMail();
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setMailType(MailType.CrossKingdomWarKickoutBlackland);
        mail.setReward(RewardUtil.toList(reward));
        MailService.instance.createRewardMail(mail);
    }

    public void createBlacklandFlag(CrossKingdomWarClearBlacklandFlag flag) {
        this.storageManager.create(flag);
    }

    public CrossKingdomWarClearBlacklandFlag findBlacklandFlag(long warId, long userId) {
        List<CrossKingdomWarClearBlacklandFlag> flags = this.storageManager.query(CrossKingdomWarClearBlacklandFlag.class, userId);
        for (CrossKingdomWarClearBlacklandFlag flag : flags) {
            if (flag.getWarId() == warId)
                return flag;
        }
        return null;
    }

}
