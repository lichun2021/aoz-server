package com.camelgames.doomsdayserver.schedule.batch;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSyncMapDataTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapNode;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

/**
 * 用于合并给客户端发送消息的数量
 */
public class BatchSyncMapDataNodeEvent extends ScheduleEvent {

    private static AtomicLong orderIdx = new AtomicLong(100l);
    private static ConcurrentSkipListMap<Long, DelayMapNode> orderMap = new ConcurrentSkipListMap<Long, DelayMapNode>();

    public BatchSyncMapDataNodeEvent() {
        super(0);
    }

    @Override
    public void exec() {
        List<Long> orderIdxs = Lists.newArrayList(orderMap.keySet());
        Collections.sort(orderIdxs);

        Map<Long, RPCSyncMapDataTroop.Response> userRespMap = Maps.newHashMap();
        for (long orderId : orderIdxs) {
            DelayMapNode view = orderMap.get(orderId);

            RPCSyncMapDataTroop.Response resp = userRespMap.get(view.watchUserId);
            if (resp == null) {
                resp = new RPCSyncMapDataTroop.Response();
                resp.mapData = new ViewMapData();
                resp.mapData.additive = true;
                ViewService.instance.fillResponseMessage(resp);
                userRespMap.put(view.watchUserId, resp);
            }
            if (view.updateNode != null) {
                ViewMapNode oldNode = null;
                for (ViewMapNode node : resp.mapData.getNodes()) {
                    if (node.id == view.updateNode.id) {
                        oldNode = node;
                        break;
                    }
                }
                if (oldNode != null) {
                    resp.mapData.getNodes().remove(oldNode);
                }
                resp.mapData.getNodes().add(view.updateNode);
            }
            orderMap.remove(orderId);
        }
        for (Entry<Long, RPCSyncMapDataTroop.Response> ent : userRespMap.entrySet()) {
            WorldMessageManager.instance.send(ent.getKey(), ent.getValue());
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public static void delaySync(List<Long> watchUserIds, boolean createOrUpdate, MapNode node) {
        if (Bootstrap.isStarted()) {
            LoggerService.debug("BatchSyncMapDataNodeEvent " + JSON.toJSONString(watchUserIds) + "," + node.getId());
            for (long watchUserId : watchUserIds) {
                ViewMapNode view = createOrUpdate ? ViewService.instance.createMapNodeView(watchUserId, node)
                        : ViewService.instance.createRemoveMapNodeView(node);
                if (view == null)
                    continue;
                DelayMapNode data = new DelayMapNode();
                data.watchUserId = watchUserId;
                data.updateNode = view;
                orderMap.put(orderIdx.incrementAndGet(), data);
            }
        }
    }

}
