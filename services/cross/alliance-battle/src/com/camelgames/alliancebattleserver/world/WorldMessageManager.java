package com.camelgames.alliancebattleserver.world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.alliancebattleserver.rpc.RequestContext;
import com.camelgames.alliancebattleserver.schedule.batch.RemoveAndAddTroopDataDelaySyncEvent;
import com.camelgames.alliancebattleserver.service.BattleUserService;
import com.camelgames.alliancebattleserver.service.CacheService;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.cross.bean.CrossUserArmy;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCBarrageAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCreateCrossWarResultMail;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCFinishAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCGSCrossWarDeclare;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattle.Response;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattleUserData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWatcherEnterAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWatcherSyncAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWatcherUpdateAlliBattleData;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataData;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataUserData;
import com.camelgames.tools.Time;

public class WorldMessageManager {
    public static WorldMessageManager instance;

    public WorldMessageManager() {
        instance = this;
    }

    public WorldMessage createUpdateUserDataMessage(ViewAlliBattleUpdataUserData userData, long userId) {
        RPCUpdateAlliBattleUserData.Response response = new RPCUpdateAlliBattleUserData.Response();
        response.success = true;
        response.userData = userData;
        response.userId = userId;

        WorldWarUser cacheUser = CacheService.instance.getUser(userId);
        CrossUserArmy army = BattleUserService.instance.getUserArmy(userId);
        WorldMessage message = new WorldMessage(response, army.getCurrentJoinWarId());
        message.setServerId(cacheUser.getServerId());
        return message;
    }

    public void sendResponseMessage(AlliBattleResponseMessage response, long currentWarId) {
        response.success = true;
        WorldMessage message = new WorldMessage(response, currentWarId);
        List<Long> allPlayers = WorldAllianceWarManager.instance.findWatchersInWar(currentWarId);
        message.setWatchers(allPlayers);
        send(message);
    }

    public void sendUpdateData(ViewAlliBattleUpdataData data, long currentWarId) {
        RPCUpdateAlliBattle.Response response = new RPCUpdateAlliBattle.Response();
        response.success = true;
        response.updateData = data;
        WorldMessage message = new WorldMessage(response, currentWarId);
        List<Long> allPlayers = WorldAllianceWarManager.instance.findWatchersInWar(currentWarId);
        message.setWatchers(allPlayers);
        send(message);
    }

    // 给指定serverId的gameserver发送数据
    public void sendServerMessage(AlliBattleResponseMessage response, int serverId) {
        WorldMessage message = new WorldMessage(response, 0);
        message.setServerId(serverId);
        send(message);
    }

    public void send(WorldMessage message) {
        if (message.getWarId() > 0 && message.data instanceof RPCUpdateAlliBattle.Response) {
            RPCUpdateAlliBattle.Response response = (RPCUpdateAlliBattle.Response) message.getData();
            if (GameEnums.UpdateAlliBattleAction.RemoveTroop.id() == response.updateData.action //
                    || GameEnums.UpdateAlliBattleAction.AddTroop.id() == response.updateData.action //
                    || GameEnums.UpdateAlliBattleAction.RemoveMarch.id() == response.updateData.action //
            // || GameEnums.UpdateAlliBattleAction.SpeedUpMarch.id() ==
            // response.updateData.action
            ) {
                RemoveAndAddTroopDataDelaySyncEvent.delaySync(message);
            } else {
                RequestContext.addWorldMessage(message);
            }
        } else {
            RequestContext.addWorldMessage(message);
        }
    }

    public void comitToContext(long currentWarId, RPCUpdateAlliBattle.Response response) {
        WorldMessage message = new WorldMessage(response, currentWarId);
        List<Long> allPlayers = WorldAllianceWarManager.instance.findWatchersInWar(currentWarId);
        message.setWatchers(allPlayers);
        RequestContext.addWorldMessage(message);
    }

    public void commitToSend(WorldMessage message) {
        boolean sendToSingleUser = false;
        sendToSingleUser = message.getData() instanceof RPCCreateCrossWarResultMail.Response;
        sendToSingleUser |= message.getData() instanceof RPCFinishAlliBattle.Response;
        sendToSingleUser |= (message.getData() instanceof RPCUpdateAlliBattleUserData.Response && !message.getData().isBroadcast);
        sendToSingleUser |= (message.getData() instanceof RPCGSCrossWarDeclare.Response && !message.getData().isBroadcast);
        sendToSingleUser |= (message.getData() instanceof RPCWatcherEnterAlliBattle.Response);
        sendToSingleUser |= (message.getData() instanceof RPCWatcherSyncAlliBattle.Response);
        sendToSingleUser |= (message.getData() instanceof RPCWatcherUpdateAlliBattleData.Response);
        sendToSingleUser |= (message.getData() instanceof RPCBarrageAlliBattle.Response);
        if (sendToSingleUser) {
            WorldServer wServer = WorldServerManager.instance.getServerWrite(message.getServerId());
            if (wServer == null) {
                LoggerService.error("serverId:{} is null can not send message:{}", message.getServerId(), message.getData());
            } else {
                LoggerService.trace("sendMessage-single warId:{},userId:{},msg:{}", message.getWarId(), message.getData().userId, message.getData());
                AlliBattleResponseMessage res = message.getData();
                res.alliBattleSendTime = Time.nowLong();
                res.success = true;
                boolean succ = wServer.send(res);
                if (!succ) {
                    LoggerService.error("sendMessage-single send error warId:{},userId:{},msg:{}", message.getWarId(), message.getData().userId, message.getData());
                }
            }
        } else {
            List<Long> userList = message.userIdList;
            Map<Integer, List<Long>> serverUserList = new HashMap<Integer, List<Long>>();
            for (Long user : userList) {
                WorldWarUser warUser = CacheService.instance.getUser(user);
                if (warUser == null) {
                    continue;
                }
                int serverId = warUser.getServerId();
                List<Long> serverUsers = serverUserList.get(serverId);
                if (serverUsers == null) {
                    serverUsers = new ArrayList<Long>();
                    serverUserList.put(serverId, serverUsers);
                }
                if (!serverUsers.contains(user)) {
                    serverUsers.add(user);
                }
            }

            for (Integer serverId : serverUserList.keySet()) {
                WorldServer wServer = WorldServerManager.instance.getServerWrite(serverId);
                if (wServer == null) {
                    LoggerService.error("serverId:{} is null can not send message message:{}", serverId, message.getData());
                } else {
                    AlliBattleResponseMessage res = (AlliBattleResponseMessage) message.getData().getDeepClone();
                    res.users = serverUserList.get(serverId);
                    res.alliBattleSendTime = Time.nowLong();
                    int action = -1;
                    int dataListSize = 0;
                    if (res instanceof RPCUpdateAlliBattle.Response) {
                        Response updateResponse = (RPCUpdateAlliBattle.Response) res;
                        if (updateResponse.updateData != null) {
                            action = updateResponse.updateData.action;
                        } else if (updateResponse.updateDataList != null && updateResponse.updateDataList.size() > 0) {
                            action = updateResponse.updateDataList.get(0).action;
                            dataListSize = updateResponse.updateDataList.size();
                        }

                        // 如果updateDataList的data的batchSyncUserIds 全部清空
                        if (updateResponse.updateDataList != null && updateResponse.updateDataList.size() > 0) {
                            for (ViewAlliBattleUpdataData data : updateResponse.updateDataList) {
                                data.batchSyncUserIds = null;
                            }
                        }
                    }
                    LoggerService.debug("sendMessage warId:{},serverId:{},firstAct:{},dataListSize:{},msg:{},time:{}", message.getWarId(), serverId, action, dataListSize, res.getClass().getName(),
                            Time.nowLong());
                    boolean succ = wServer.send(res);
                    if (!succ) {
                        LoggerService.error("sendMessage-multi send error warId:{},serverId:{},firstAct:{},dataListSize:{},msg:{},time:{}", message.getWarId(), 
                                serverId, action, dataListSize, res.getClass().getName(), Time.nowLong());
                    }
                }
            }
        }
    }

    public ViewAlliBattleUpdataUserData getAlliBattleUpdateUser(long userId) {
        return RequestContext.getAlliBattleUpdateUserData(userId);

    }

}
