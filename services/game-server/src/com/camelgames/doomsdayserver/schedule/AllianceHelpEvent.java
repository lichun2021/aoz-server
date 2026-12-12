package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.alliance.AllianceHelpService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

public class AllianceHelpEvent extends ScheduleEvent {
    private static AtomicLong orderIdx = new AtomicLong(100l);
    private static ConcurrentSkipListMap<Long, Long> orderMap = new ConcurrentSkipListMap<Long, Long>();

    public AllianceHelpEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (Bootstrap.isStarted()) {
            List<Long> allOrderIds = Lists.newArrayList(orderMap.keySet());
            List<Long> userOrderIds = allOrderIds.subList(0, Math.min(10, allOrderIds.size()));

            Collections.sort(userOrderIds, new Comparator<Long>() {

                @Override
                public int compare(Long o1, Long o2) {
                    long userId1 = orderMap.get(o1);
                    long userId2 = orderMap.get(o2);
                    WorldUser user1 = WorldUserManager.getInstance().getUserRead(userId1);
                    WorldUser user2 = WorldUserManager.getInstance().getUserRead(userId2);
                    return new Long(user1.getCityNodeId()).compareTo(new Long(user2.getCityNodeId()));// 升序排序

                }
            });
            for (long id : userOrderIds) {
                long userId = orderMap.get(id);
                UserInfo user = AccountService.instance.getUserInfo(userId);
                AllianceHelpService.instance.helpAllRequest(user);
                orderMap.remove(id);
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public static void waitHelp(UserInfo user) {
        if (!isHelp(user.getId())) {
            orderMap.put(orderIdx.incrementAndGet(), user.getId());
        }
    }

    public static boolean isHelp(long userId) {
        return orderMap.containsValue(userId);
    }
}
