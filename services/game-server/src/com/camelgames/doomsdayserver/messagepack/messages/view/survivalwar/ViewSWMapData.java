package com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar;

import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.ArrayList;
import java.util.List;

public class ViewSWMapData extends MessageBase {
    @MessageField(name = "nds")
    public List<ViewSWMapNode> nodes;
    @MessageField(name = "trps")
    public List<ViewSWMapMarchTroop> troops;
    @MessageField(name = "rm_trps")
    public List<Long> removedTroopIds;
    @MessageField(name = "nid")
    public Long nodeId;
    @MessageField(name = "id")
    public Integer serverId = ConstantConfig.server_id;
    @MessageField(name = "adtv")
    public boolean additive;



    public List<Long> getRemovedTroopIds() {
        if (removedTroopIds == null) {
            removedTroopIds = new ArrayList<Long>();
        }
        return removedTroopIds;
    }

    public List<ViewSWMapNode> getNodes() {
        if (nodes == null) {
            nodes = new ArrayList<ViewSWMapNode>();
        }
        return nodes;
    }

    public List<ViewSWMapMarchTroop> getTroops() {
        if (troops == null) {
            troops = new ArrayList<ViewSWMapMarchTroop>();
        }
        return troops;
    }

    public static boolean canMerge(ViewSWMapData a, ViewSWMapData b) {
        return a.nodeId.equals(b.nodeId);
    }

    public static ViewSWMapData merge(ViewSWMapData a, ViewSWMapData b) {
        if (!canMerge(a, b)) {
            return null;
        }
        ViewSWMapData c = new ViewSWMapData();
        c.nodeId = b.nodeId;
        c.getRemovedTroopIds().addAll(a.getRemovedTroopIds());
        c.getNodes().addAll(a.getNodes());
        c.getTroops().addAll(a.getTroops());
        c.getRemovedTroopIds().addAll(b.getRemovedTroopIds());
        c.getNodes().addAll(b.getNodes());
        c.getTroops().addAll(b.getTroops());
        return c;
    }
}
