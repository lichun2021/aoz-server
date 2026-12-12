package com.camelgames.expeditionwarserver.schedule.batch;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import com.alibaba.fastjson.JSON;
import com.camelgames.expeditionwarserver.Bootstrap;
import com.camelgames.expeditionwarserver.rpc.RequestContext;
import com.camelgames.expeditionwarserver.schedule.ExpeditionScheduleEvent;
import com.camelgames.expeditionwarserver.service.ExpeditionViewService;
import com.camelgames.expeditionwarserver.service.LoggerService;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNode;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMessage;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUserManager;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapNode;
import com.camelgames.doomsdayserver.schedule.batch.DelayMapNode;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

/**
 * 用于合并给客户端发送消息的数量
 */
public class ExpeditionBatchSyncMapDataNodeEvent extends ExpeditionScheduleEvent {

    private static AtomicLong orderIdx = new AtomicLong(100l);
    private static ConcurrentSkipListMap<Long, DelayMapNode> orderMap = new ConcurrentSkipListMap<Long, DelayMapNode>();

    public ExpeditionBatchSyncMapDataNodeEvent() {
        super(0);
    }

    @Override
    public void exec() {
        List<Long> orderIdxs = Lists.newArrayList(orderMap.keySet());
        Collections.sort(orderIdxs);

        Map<Long, RPCEWSyncMapData.Response> userRespMap = Maps.newHashMap();
        for (long orderId : orderIdxs) {
            DelayMapNode view = orderMap.get(orderId);

            RPCEWSyncMapData.Response resp = userRespMap.get(view.watchUserId);
            if (resp == null) {
                resp = new RPCEWSyncMapData.Response();
                resp.mapData = new ViewMapData();
                resp.mapData.additive = true;
                resp.userId = view.watchUserId;
                ExpeditionViewService.instance.fillResponseMessage(resp);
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
        for (Entry<Long, RPCEWSyncMapData.Response> ent : userRespMap.entrySet()) {
            RequestContext.addWorldMessage(new WorldExpeditionMessage(WorldExpeditionUserManager.getInstance().getUserRead(ent.getKey()).getServerId(), ent.getValue()));
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public static void delaySync(Collection<Long> watchUserIds, boolean createOrUpdate, ExpeditionMapNode node) {
        if (Bootstrap.isStarted()) {
            LoggerService.debug("BatchSyncMapDataNodeEvent " + JSON.toJSONString(watchUserIds) + "," + node.getId());
            for (long watchUserId : watchUserIds) {
                ViewMapNode view = createOrUpdate ? ExpeditionViewService.instance.createMapNodeView(node) : ExpeditionViewService.instance.createRemoveMapNodeView(node);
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
