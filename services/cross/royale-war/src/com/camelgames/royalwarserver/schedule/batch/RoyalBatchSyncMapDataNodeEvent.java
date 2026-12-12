package com.camelgames.royalwarserver.schedule.batch;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapNode;
import com.camelgames.doomsdayserver.schedule.batch.DelayMapNode;
import com.camelgames.royalwarserver.Bootstrap;
import com.camelgames.royalwarserver.rpc.RequestContext;
import com.camelgames.royalwarserver.schedule.RoyalScheduleEvent;
import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.royalwarserver.service.RoyalViewService;
import com.camelgames.royalwarserver.world.RoyalMapNode;
import com.camelgames.royalwarserver.world.WorldRoyalMessage;
import com.camelgames.royalwarserver.world.WorldRoyalUser;
import com.camelgames.royalwarserver.world.WorldRoyalUserManager;
import com.camelgames.royalwarserver.world.WorldRoyalWarManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 用于合并给客户端发送消息的数量
 */
public class RoyalBatchSyncMapDataNodeEvent extends RoyalScheduleEvent {

    private static AtomicLong orderIdx = new AtomicLong(100l);
    private static ConcurrentSkipListMap<Long, DelayMapNode> orderMap = new ConcurrentSkipListMap<Long, DelayMapNode>();

    public RoyalBatchSyncMapDataNodeEvent() {
        super(0);
    }

    @Override
    public void exec() {
        List<Long> orderIdxs = Lists.newArrayList(orderMap.keySet());
        Collections.sort(orderIdxs);

        Map<Long, RPCRWSyncMapData.Response> userRespMap = Maps.newHashMap();
        for (long orderId : orderIdxs) {
            DelayMapNode view = orderMap.get(orderId);

            RPCRWSyncMapData.Response resp = userRespMap.get(view.watchUserId);
            if (resp == null) {
                resp = new RPCRWSyncMapData.Response();
                resp.mapData = new ViewMapData();
                resp.mapData.additive = true;
                resp.userId = view.watchUserId;
                RoyalViewService.instance.fillResponseMessage(resp);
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
        for (Entry<Long, RPCRWSyncMapData.Response> ent : userRespMap.entrySet()) {
            WorldRoyalUser wu = WorldRoyalUserManager.getInstance().getUserRead(ent.getKey());
            if (wu == null || !WorldRoyalUserManager.getInstance().joinWar(wu.getId())) {
                continue;
            }
            RequestContext.addWorldMessage(new WorldRoyalMessage(wu.getServerId(), ent.getValue()));
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public static void delaySync(Collection<Long> watchUserIds, boolean createOrUpdate, RoyalMapNode node) {
        if (Bootstrap.isStarted() && WorldRoyalWarManager.getInstance().isDelaySync(node.getWarId())) {
            LoggerService.debug("BatchSyncMapDataNodeEvent " + JSON.toJSONString(watchUserIds) + "," + node.getId());
            for (long watchUserId : watchUserIds) {
                ViewMapNode view = createOrUpdate ? RoyalViewService.instance.createMapNodeView(node) : RoyalViewService.instance.createRemoveMapNodeView(node);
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
