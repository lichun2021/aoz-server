package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.GameEnums.PaymentType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoopMojoActivityService;
import com.camelgames.doomsdayserver.service.OpenFundActivityService;
import com.camelgames.doomsdayserver.service.OpenServerActivityService;
import com.camelgames.doomsdayserver.service.activity.common.ExpireNotificationActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.OpenFundActivityManager;
import com.camelgames.tools.Time;

public class PaymentSuccessEvent extends ScheduleEvent {

    private long userId;
    private PaymentType type;
    private long createTime;

    public PaymentSuccessEvent(long userId, PaymentType type) {
        super(0);
        this.userId = userId;
        this.type = type;
        this.createTime = Time.nowLong();
    }

    @Override
    public void exec() {
        if (type == PaymentType.monthcard) {
            CityService.instance.speedUpRedFarmWithMonthCard(userId);
        } else if (type == PaymentType.fund) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            OpenFundActivityService.instance.processLogin(user);
            ActivityExhibitionItem openFundActItem = OpenFundActivityManager.instance.getCurrentActItem(user);
            if (openFundActItem != null) {
                CommonResponse.addUpdateView(userId, openFundActItem);
            }
        }

        LoopMojoActivityService.instance.refresh(userId);

        OpenServerActivityService.instance.recordTopUpAndGiftpacksStar1(userId);
        OpenServerActivityService.instance.recordTopUpAndGiftpacksStar2(userId);
        OpenServerActivityService.instance.recordTopUpAndGiftpacksStar3(userId);
        ExpireNotificationActivityManager.instance.recordPay(userId, type);
        //        OpenServerActivityService.instance.recordActivateVIPAndMonthlyCardStar3(userId);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + userId + "_" + type.name() + "_" + createTime;
    }

}