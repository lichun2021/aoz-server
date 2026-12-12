package com.camelgames.alliancebattleserver.schedule.batch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import com.camelgames.alliancebattleserver.schedule.ScheduleEvent;
import com.camelgames.alliancebattleserver.world.WorldMessage;
import com.camelgames.alliancebattleserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.UpdateAlliBattleAction;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattle.Response;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataData;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;

public class RemoveAndAddTroopDataDelaySyncEvent extends ScheduleEvent {
    private static AtomicLong orderIdx = new AtomicLong(100l);
    private static ConcurrentSkipListMap<Long, WorldMessage> orderMap = new ConcurrentSkipListMap<Long, WorldMessage>();

    @Override
    public void exec() {
        List<Long> keyList = new ArrayList<Long>(orderMap.keySet());
        if (keyList.size() <= 0) {
            return;
        }
        long startTime = Time.nowLong();

        // 针对1场war把消息打成一个包
        Map<Long, List<ViewAlliBattleUpdataData>> batchResponseMap = new LinkedHashMap<Long, List<ViewAlliBattleUpdataData>>();

        Map<Integer, Integer> actCountMap = new HashMap<Integer, Integer>();
        for (Long key : keyList) {
            WorldMessage message = orderMap.get(key);
            RPCUpdateAlliBattle.Response response = (Response) message.getData();
            ViewAlliBattleUpdataData updateData = response.updateData;
            Long warId = message.getWarId();
            if (warId == null) {
                LoggerService.error("delay sync error message {}", response);
                orderMap.remove(key);
                continue;
            }
            if (updateData == null) {
                LoggerService.error("delay sync updateData null error message {}", response);
                orderMap.remove(key);
                continue;
            }
            GameUtility.add(actCountMap, updateData.action, 1);
            List<ViewAlliBattleUpdataData> dataList = batchResponseMap.get(warId);
            if (dataList == null) {
                dataList = new ArrayList<ViewAlliBattleUpdataData>();
                batchResponseMap.put(warId, dataList);
            }
            tryToMerge(dataList, updateData);
            orderMap.remove(key);
        }

        for (Long warId : batchResponseMap.keySet()) {
            RPCUpdateAlliBattle.Response response = new RPCUpdateAlliBattle.Response();
            response.success = true;
            List<ViewAlliBattleUpdataData> dataList = batchResponseMap.get(warId);
            if (dataList == null || dataList.size() == 0) {
                LoggerService.error("send empty batch response war:{}, keyList:{}", warId, JsonUtils.toString(keyList));
            } else {
                response.updateData = dataList.get(0);
                dataList.remove(0);
                response.updateDataList = dataList;
            }
            WorldMessageManager.instance.comitToContext(warId, response);
        }

        LoggerService.debug("RemoveTroopDataDelaySyncEvent totalMessageCount:{},actCountMap:{} use time {}", keyList.size(), JsonUtils.toString(actCountMap), Time.nowLong() - startTime);
    }

    private void tryToMerge(List<ViewAlliBattleUpdataData> dataList, ViewAlliBattleUpdataData updateData) {
        if (GameEnums.UpdateAlliBattleAction.RemoveTroop.id() == updateData.action) {
            mergeRemoveTroop(dataList, updateData);
        } else if (GameEnums.UpdateAlliBattleAction.AddTroop.id() == updateData.action) {
            dataList.add(updateData);
        } else if (GameEnums.UpdateAlliBattleAction.RemoveMarch.id() == updateData.action) {
            mergeRemoveMarchTroop(dataList, updateData);
        } else if (GameEnums.UpdateAlliBattleAction.SpeedUpMarch.id() == updateData.action) {
            mergeSpeedupData(dataList, updateData);
        } else {
            dataList.add(updateData);
        }

    }

    private void mergeSpeedupData(List<ViewAlliBattleUpdataData> dataList, ViewAlliBattleUpdataData updateData) {
        boolean merge = false;
        for (ViewAlliBattleUpdataData data : dataList) {
            if (GameUtility.equalsInteger(data.action, updateData.action) && GameUtility.equalsLong(data.id, updateData.id)) {
                data.timeLeft = updateData.timeLeft;
                data.totalTime = updateData.totalTime;
                merge = true;
                break;
            }
        }
        if (merge == false) {
            dataList.add(updateData);
        }
    }

    private void mergeRemoveMarchTroop(List<ViewAlliBattleUpdataData> dataList, ViewAlliBattleUpdataData updateData) {
        boolean merge = false;
        for (ViewAlliBattleUpdataData data : dataList) {
            if (GameUtility.equalsInteger(data.action, updateData.action) && GameUtility.equalsLong(data.id, updateData.id)) {
                if (data.removeTroops == null) {
                    data.removeTroops = new ArrayList<Long>();
                    data.removeTroops.add(data.id);
                }

                if (!data.removeTroops.contains(updateData.id)) {
                    data.removeTroops.add(updateData.id);
                }
                merge = true;
                break;
            }

        }

        if (merge == false) {
            dataList.add(updateData);
        }
    }

    private void mergeRemoveTroop(List<ViewAlliBattleUpdataData> dataList, ViewAlliBattleUpdataData updateData) {
        if (!GameUtility.equalsInteger(UpdateAlliBattleAction.RemoveTroop.id(), updateData.action)) {
            dataList.add(updateData);
            return;
        }
        boolean merge = false;
        for (ViewAlliBattleUpdataData data : dataList) {
            if (GameUtility.equalsInteger(data.action, updateData.action) && GameUtility.equalsLong(data.id, updateData.id)) {
                if (data.removeTroops == null) {
                    data.removeTroops = new ArrayList<Long>();
                    if (data.troopId != null) {
                        data.removeTroops.add(data.troopId);
                    }
                }
                if (!data.removeTroops.contains(updateData.troopId)) {
                    data.removeTroops.add(updateData.troopId);
                }
                merge = true;
                break;
            }
        }
        if (merge == false) {
            dataList.add(updateData);
        }
    }

    public static void delaySync(WorldMessage response) {
        if (response != null) {
            orderMap.put(orderIdx.incrementAndGet(), response);
        }
    }

}
