package com.camelgames.doomsdayserver.schedule;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.PaymentService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class PaymentCheckStatusEvent extends ScheduleEvent {

    private List<Long> userIds = Lists.newArrayList();

    public PaymentCheckStatusEvent(List<Long> userIds, long delay) {
        super(delay);
        this.userIds = userIds;
    }

    @Override
    public void exec() {
        long startTime = Time.nowLong();
        for (long userId : userIds) {
            PaymentService.instance.updateUserPackagePaymentConfs(userId);
        }
        long endTime = Time.nowLong();
        if (endTime - startTime >= Time.Minute) {
            LoggerService.debug("PaymentCheckStatusEvent gt1 {}", JSON.toJSONString(this.userIds));
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }

    public static void submitEvent() {
        List<Long> onlineUserIds = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        Collections.shuffle(onlineUserIds);

        List<List<Long>> groupUserIds = Lists.partition(onlineUserIds, 50);
        for (int idx = 0; idx < groupUserIds.size(); idx++) {
            ScheduleEventManager.instance.submit(new PaymentCheckStatusEvent(groupUserIds.get(idx), idx * Time.Second));
        }
    }

    public static void main(String[] args) {
        List<Long> onlineUserIds = Lists.newArrayList();
        for (long i = 0; i <= 10; i++) {
            onlineUserIds.add(i);
        }
        List<List<Long>> groupUserIds = Lists.partition(onlineUserIds, 50);
        for (List<Long> userIds : groupUserIds) {
            System.out.println(JSON.toJSONString(userIds));
        }
    }

}
