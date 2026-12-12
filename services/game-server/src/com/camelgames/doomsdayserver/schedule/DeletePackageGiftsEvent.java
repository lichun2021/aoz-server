package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.bean.UserPackageGift;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.UserPackageGiftService;
import com.camelgames.tools.Time;

public class DeletePackageGiftsEvent extends ScheduleEvent {

    private long userId;

    public DeletePackageGiftsEvent(long userId) {
        this.userId = userId;
    }

    @Override
    public void exec() {
        try {
            int dealNum = 0;
            Long currentTime = Time.nowLong();
            List<UserPackageGift> allGifts = UserPackageGiftService.instance.findAllGifts(userId);
            for (UserPackageGift gift : allGifts) {
                if (gift.getRewarded() == 1) {
                    if (gift.getRewardTime() + Time.Week < currentTime) {
                        UserPackageGiftService.instance.delete(gift);
                    }
                } else {
                    if (gift.getSendTime() + GlobalConf.instance.getTakeAllianceOutOfDateDuration() * 1000 < currentTime) {
                        UserPackageGiftService.instance.delete(gift);
                        LoggerService.debug("alliance package gift delete , id:{}, userId:{}, sendTime :{}, nowLong :{}, durationSeconds:{}, reward:{}", gift.getId(),
                                gift.getUserId(), gift.getSendTime(), currentTime, currentTime - gift.getSendTime(), gift.getRewards());
                        dealNum++;
                        //删除满100条结束本次任务
                        if (dealNum > 99) {
                            break;
                        }
                    }
                }
            }

        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.userId + "_" + Time.nowLong();
    }

}
