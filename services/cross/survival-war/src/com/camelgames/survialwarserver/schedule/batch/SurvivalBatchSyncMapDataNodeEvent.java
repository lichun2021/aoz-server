package com.camelgames.survialwarserver.schedule.batch;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSyncMapData.Response;
import com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar.ViewSWMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar.ViewSWMapNode;
import com.camelgames.doomsdayserver.schedule.batch.DelayMapNode;
import com.camelgames.survialwarserver.Bootstrap;
import com.camelgames.survialwarserver.rpc.RequestContext;
import com.camelgames.survialwarserver.schedule.SurvivalScheduleEvent;
import com.camelgames.survialwarserver.service.SurvivalViewService;
import com.camelgames.survialwarserver.world.SurvivalMapNode;
import com.camelgames.survialwarserver.world.WorldSurvivalMessage;
import com.camelgames.survialwarserver.world.WorldSurvivalUser;
import com.camelgames.survialwarserver.world.WorldSurvivalUserManager;
import com.camelgames.survialwarserver.world.WorldSurvivalWarManager;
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
public class SurvivalBatchSyncMapDataNodeEvent extends SurvivalScheduleEvent {

    private static AtomicLong orderIdx = new AtomicLong(100l);
    private static ConcurrentSkipListMap<Long, DelayMapNode> orderMap = new ConcurrentSkipListMap<Long, DelayMapNode>();

    public SurvivalBatchSyncMapDataNodeEvent() {
        super(0);
    }

    @Override
    public void exec() {
        List<Long> orderIdxs = Lists.newArrayList(orderMap.keySet());
        Collections.sort(orderIdxs);

        Map<Long, Response> userRespMap = Maps.newHashMap();
        for (long orderId : orderIdxs) {
            DelayMapNode view = orderMap.get(orderId);

            RPCSWSyncMapData.Response resp = userRespMap.get(view.watchUserId);
            if (resp == null) {
                resp = new RPCSWSyncMapData.Response();
                resp.mapData = new ViewSWMapData();
                resp.userId = view.watchUserId;
                SurvivalViewService.instance.fillResponseMessage(resp);
                userRespMap.put(view.watchUserId, resp);
            }
            if (view.updateSWNode != null) {
                ViewSWMapNode oldNode = null;
                for (ViewSWMapNode node : resp.mapData.getNodes()) {
                    if (node.id == view.updateSWNode.id) {
                        oldNode = node;
                        break;
                    }
                }
                if (oldNode != null) {
                    resp.mapData.getNodes().remove(oldNode);
                }
                resp.mapData.getNodes().add(view.updateSWNode);
            }
            orderMap.remove(orderId);
        }
        for (Entry<Long, Response> ent : userRespMap.entrySet()) {
            WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(ent.getKey());
            if (user.getViewportNodeId() != -1) {
                RequestContext.addWorldMessage(new WorldSurvivalMessage(user.getServerId(), ent.getValue()));
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public static void delaySync(Collection<Long> watchUserIds, boolean createOrUpdate, SurvivalMapNode node) {
        if (Bootstrap.isStarted() && WorldSurvivalWarManager.getInstance().isDelaySync(node.getWarId())) {
            for (long watchUserId : watchUserIds) {
                ViewSWMapNode view = createOrUpdate ? SurvivalViewService.instance.createMapNodeView(watchUserId, node) :
                        SurvivalViewService.instance.createRemoveMapNodeView(node);
                if (view == null)
                    continue;
                DelayMapNode data = new DelayMapNode();
                data.watchUserId = watchUserId;
                data.updateSWNode = view;
                orderMap.put(orderIdx.incrementAndGet(), data);
            }
        }
    }

}
