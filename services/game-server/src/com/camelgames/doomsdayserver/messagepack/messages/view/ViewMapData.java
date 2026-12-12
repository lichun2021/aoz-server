package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.ArrayList;
import java.util.List;

public class ViewMapData extends MessageBase {
    @MessageField(name = "nds")
    public List<ViewMapNode> nodes;
    @MessageField(name = "trps")
    public List<ViewMapMarchTroop> troops;
    @MessageField(name = "rm_trps")
    public List<Long> removedTroopIds;
    @MessageField(name = "plns")
    public List<ViewPortalLine> portalLines;
    @MessageField(name = "rm_plns")
    public List<Long> removedPortalLineIds;
    @MessageField(name = "x")
    public Integer x;
    @MessageField(name = "y")
    public Integer y;
    @MessageField(name = "width")
    public Integer width;
    @MessageField(name = "height")
    public Integer height;
    @MessageField(name = "adtv")
    public Boolean additive;
    @MessageField(name = "id")
    public Integer serverId = ConstantConfig.server_id;
    @MessageField(name = "acnds")
    public List<Integer> allianceCityNodes;
    @MessageField(name = "sc")
    public List<Integer> simpleCities;
    @MessageField(name = "am")
    public List<Integer> activityMonster;
    @MessageField(name = "mn")
    public List<Integer> mineNodes;

    public Long syncSingleNodeId;

    public List<Long> getRemovedPortalLineIds() {
        if (removedPortalLineIds == null) {
            removedPortalLineIds = new ArrayList<Long>();
        }
        return removedPortalLineIds;
    }

    public List<Long> getRemovedTroopIds() {
        if (removedTroopIds == null) {
            removedTroopIds = new ArrayList<Long>();
        }
        return removedTroopIds;
    }

    public List<ViewMapNode> getNodes() {
        if (nodes == null) {
            nodes = new ArrayList<ViewMapNode>();
        }
        return nodes;
    }

    public List<Integer> getAllianceCityNodes() {
        if (allianceCityNodes == null) {
            allianceCityNodes = new ArrayList<>();
        }
        return allianceCityNodes;
    }

    public List<ViewMapMarchTroop> getTroops() {
        if (troops == null) {
            troops = new ArrayList<ViewMapMarchTroop>();
        }
        return troops;
    }

    public List<ViewPortalLine> getPortalLines() {
        if (portalLines == null) {
            portalLines = new ArrayList<ViewPortalLine>();
        }
        return portalLines;
    }

    public List<Integer> getSimpleCities() {
        if (simpleCities == null) {
            simpleCities = new ArrayList<>();
        }
        return simpleCities;
    }

    public List<Integer> getActivityMonster() {
        if (activityMonster == null) {
            activityMonster = new ArrayList<>();
        }
        return activityMonster;
    }

    public List<Integer> getMineNodes() {
        if (mineNodes == null) {
            mineNodes = new ArrayList<>();
        }
        return mineNodes;
    }

    public static boolean canMerge(ViewMapData a, ViewMapData b) {
        return a.x.equals(b.x) && a.y.equals(b.y) && a.width.equals(b.width) && a.height.equals(b.height) && a.additive.equals(b.additive);
    }

    public static ViewMapData merge(ViewMapData a, ViewMapData b) {
        if (!canMerge(a, b)) {
            return null;
        }
        ViewMapData c = new ViewMapData();
        c.x = b.x;
        c.y = b.y;
        c.additive = b.additive;
        c.width = b.width;
        c.height = b.height;
        c.getRemovedTroopIds().addAll(a.getRemovedTroopIds());
        c.getNodes().addAll(a.getNodes());
        c.getTroops().addAll(a.getTroops());
        c.getRemovedTroopIds().addAll(b.getRemovedTroopIds());
        c.getNodes().addAll(b.getNodes());
        c.getTroops().addAll(b.getTroops());
        c.getRemovedPortalLineIds().addAll(b.getRemovedPortalLineIds());
        c.getPortalLines().addAll(b.getPortalLines());
        return c;
    }
}
