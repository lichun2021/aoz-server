package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.combinerealm.RPCDoCombineRealmRecallTroops;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.tools.Time;

import java.util.List;

@RPCAnnotation
public class CombineRealmHandler {

    private static long nextRecallTime = 0;

    @RPCMethodAnnotation(auth = false)
    public RPCDoCombineRealmRecallTroops.Response doCombineRealmRecallTroops(RequestContext context, RPCDoCombineRealmRecallTroops.Request request) {
        long now = System.currentTimeMillis();
        RPCDoCombineRealmRecallTroops.Response response = new RPCDoCombineRealmRecallTroops.Response();
        synchronized (CombineRealmHandler.class) {
            if (now < nextRecallTime) {
                response.msg = "[Server:" + ConstantConfig.server_id + "]" + "有老的召回指令正在执行，麻烦耐心等待 " + (int) ((nextRecallTime - now) / 1000) + "秒!";
                return response;
            }
        }

        List<Long> users = GameStorageManager.getInstance().getDbTool().getJdbcTemplate().queryForList("select distinct user_id from " + TroopInfo.EntryName, Long.class);
        users.remove(UserInfo.ADMIN_USER);
        users.remove(UserInfo.NO_USER);
        users.remove(UserInfo.NPC_USER);
        if (users.size() == 0) {
            response.msg = "[Server:" + ConstantConfig.server_id + "]" + "所有部队都已经召回，可以执行后续合服流程!";
            return response;
        }

        long maxRandomTime = 10 * Time.Second;
        long cdTime = maxRandomTime + 5 * Time.Second;
        nextRecallTime = now + cdTime;
        for (final long userId : users) {
            ScheduleEventManager.instance.submit(new ScheduleEvent((long) (Math.random() * (maxRandomTime)) + Time.Second) {

                @Override
                public void exec() {
                    TroopService.instance.safeRemoveTroops(userId);
                }
                @Override
                public String getId() {
                    return "doCombineRealmRecallTroops" + userId;
                }

            });
        }

        response.msg = "[Server:" + ConstantConfig.server_id + "]" + "有 " + users.size() + " 用户的部队需要召回，召回时间预计 " + (int) (cdTime / Time.Second) + " 秒,请耐心等待!";
        return response;
    }

}
