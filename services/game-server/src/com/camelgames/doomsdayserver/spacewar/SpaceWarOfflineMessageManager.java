package com.camelgames.doomsdayserver.spacewar;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarOfflineMessage;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class SpaceWarOfflineMessageManager {

    public static SpaceWarOfflineMessageManager instance = new SpaceWarOfflineMessageManager();

    public Map<String, List<Long>> map = Maps.newConcurrentMap();

    public void onBootstrap() {
        ScheduleEventManager.instance.submitWithFixedDelay(new ScheduleEvent() {

            @Override
            public void exec() {
                removeOfflineMessage();
            }

            @Override
            public String getId() {
                return "SpaceWarOfflineMessageManager";
            }

        }, Time.Minute, Time.Second);
    }

    public void addOfflineMessage(long userId, NoticeType noticeType, Number param) {
        if (!WorldUserManager.getInstance().exists(userId))
            return;
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        if (worldUser == null || worldUser.isLocalUser())
            return;

        List<Long> list = Lists.newArrayList();
        list.add((long) worldUser.getFromServerId());
        list.add(userId);
        list.add((long) noticeType.id());
        list.add((long) param.intValue());
        map.put(UUID.randomUUID().toString(), list);
    }

    public void removeOfflineMessage() {
        List<String> uuids = Lists.newArrayList(map.keySet());

        Map<Long, RPCSTWarOfflineMessage.Response> messages = Maps.newHashMap();
        for (String uuid : map.keySet()) {
            List<Long> list = map.get(uuid);

            long serverId = list.get(0);
            long userId = list.get(1);
            long noticeType = list.get(2);
            long param = list.get(3);

            RPCSTWarOfflineMessage.Response msg = messages.get(serverId);
            if (msg == null) {
                msg = new RPCSTWarOfflineMessage.Response();
                msg.userId = userId;
                msg.success = true;
                msg.sid = 0;
                messages.put(serverId, msg);
            }
            msg.list.add(userId);
            msg.list.add(noticeType);
            msg.list.add(param);
        }

        for (RPCSTWarOfflineMessage.Response msg : messages.values()) {
            try {
                WorldUser worldUser = WorldUserManager.getInstance().getUserRead(msg.userId);
                if (worldUser != null) {
                    worldUser.send(msg);
                }
            } catch (Exception exp) {
                LoggerService.error("push cross offline message error");
            }
        }

        for (String uuid : uuids) {
            map.remove(uuid);
        }
    }

}
