package com.camelgames.expeditionwarserver.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncWarBuff;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWTicker;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWBuff;
import com.camelgames.expeditionwarserver.GameStorageManager;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarNodeBase;
import com.camelgames.expeditionwarserver.world.ExpeditionBaseNode;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNode;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionAlliance;
import com.camelgames.expeditionwarserver.world.WorldExpeditionAllianceManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMapRegion;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMapRegionManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMessage;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMessageManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUser;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUserManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionWar;
import com.camelgames.expeditionwarserver.world.WorldExpeditionWarManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class ExpeditionBaseNodeService {

    public static ExpeditionBaseNodeService instance;

    private GameStorageManager storageManager;

    public ExpeditionBaseNodeService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createBaseNode(ExpeditionWarNodeBase tower) {
        this.storageManager.create(tower);
    }

    public void updateBaseNode(ExpeditionWarNodeBase tower) {
        this.storageManager.update(tower);
    }

    public void deleteBaseNode(ExpeditionWarNodeBase tower) {
        this.storageManager.delete(tower);
    }

    public List<ExpeditionWarNodeBase> findBaseNodes(long warId) {
        return this.storageManager.query(ExpeditionWarNodeBase.class, warId);
    }

    public boolean isInitExpeditionBaseNode(long warId) {
        return this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForInt("select count(1) from " + ExpeditionWarNodeBase.EntryTableName + " where war_id=" + warId) > 0;
    }

    public void syncWarBuffTicker(ExpeditionMapNode node) {
        WorldExpeditionWar war = WorldExpeditionWarManager.getInstance().getWarRead(node.getWarId());
        if (war == null)
            return;
        ViewEWBuff buff = node.getNodeBuffs(war.getWarStatus());
        if (buff == null || buff.gid == 0)
            return;
        WorldExpeditionUser defUser = WorldExpeditionUserManager.getInstance().getUserRead(node.getFirstDefenceUser());
        if (defUser == null)
            return;
        for (int serverId : war.getFlagServerIds()) {
            RPCEWTicker.Response resp = new RPCEWTicker.Response();
            resp.tickerType = TickerNoticeType.EWBuffChange.id();
            resp.str1 = "#" + defUser.getServerId();
            if (defUser.hasAlliance()) {
                WorldExpeditionAlliance defAlli = WorldExpeditionAllianceManager.getInstance().getAllianceRead(defUser.getAllianceId());
                if (defAlli != null) {
                    resp.str1 = "#" + defUser.getServerId() + "(" + defAlli.getShortName() + ")";
                }
            }
            resp.str2 = "" + buff.buffs.get(0);
            ExpeditionViewService.instance.fillResponseMessage(resp);
            WorldExpeditionMessage msg = new WorldExpeditionMessage(serverId, resp);
            WorldExpeditionMessageManager.instance.commitToSend(msg);
        }
    }

    public void syncWarBuffList(long warId) {
        WorldExpeditionWar war = WorldExpeditionWarManager.getInstance().getWarRead(warId);
        if (war == null)
            return;
        Map<Integer, List<ViewEWBuff>> multimap = Maps.newHashMap();
        for (int serverId : war.getFlagServerIds()) {
            multimap.put(serverId, new ArrayList<ViewEWBuff>());
        }

        List<WorldExpeditionMapRegion> regions = WorldExpeditionMapRegionManager.getInstance(war.getId()).getAllRegions();
        for (WorldExpeditionMapRegion region : regions) {
            for (long nodeId : region.getBaseNodeIds()) {
                ExpeditionBaseNode node = (ExpeditionBaseNode) ExpeditionMapNodeManager.getInstance(war.getId()).getMapNodeRead(nodeId);
                if (node.hasDefencing() && node.getGid() == GlobalType.mapExpeditionBuffTower.id()) {
                    WorldExpeditionUser defUser = WorldExpeditionUserManager.getInstance().getUserRead(node.getFirstDefenceUser());
                    if (defUser == null || !multimap.containsKey(defUser.getServerId()))
                        continue;
                    ViewEWBuff buff = node.getNodeBuffs(war.getWarStatus());
                    if (buff == null)
                        continue;
                    multimap.get(defUser.getServerId()).add(buff);
                }
            }
        }

        for (Entry<Integer, List<ViewEWBuff>> ent : multimap.entrySet()) {
            RPCEWSyncWarBuff.Response resp = new RPCEWSyncWarBuff.Response();
            resp.success = true;
            resp.sid = 0;
            resp.buffs = ent.getValue();

            WorldExpeditionMessage msg = new WorldExpeditionMessage(ent.getKey(), resp);
            WorldExpeditionMessageManager.instance.commitToSend(msg);
        }
    }

    public List<ViewEWBuff> getWarBuffList(long warId, long userId) {
        List<ViewEWBuff> list = Lists.newArrayList();
        WorldExpeditionWar war = WorldExpeditionWarManager.getInstance().getWarRead(warId);
        if (war != null) {
            WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(userId);
            if (user != null) {
                List<WorldExpeditionMapRegion> regions = WorldExpeditionMapRegionManager.getInstance(war.getId()).getAllRegions();
                for (WorldExpeditionMapRegion region : regions) {
                    for (long nodeId : region.getBaseNodeIds()) {
                        ExpeditionBaseNode node = (ExpeditionBaseNode) ExpeditionMapNodeManager.getInstance(war.getId()).getMapNodeRead(nodeId);
                        if (node.hasDefencing() && node.getGid() == GlobalType.mapExpeditionBuffTower.id()) {
                            WorldExpeditionUser defUser = WorldExpeditionUserManager.getInstance().getUserRead(node.getFirstDefenceUser());
                            if (defUser != null && defUser.getServerId() == user.getServerId()) {
                                ViewEWBuff buff = node.getNodeBuffs(war.getWarStatus());
                                if (buff != null) {
                                    list.add(buff);
                                }
                            }
                        }
                    }
                }
            }
        }
        return list;
    }

    public int getWarBuffTech(long userId, TechEffectType type) {
        int buffEff = 0;
        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(userId);
        if (user == null || user.getJoinWarId() == 0) {
            return buffEff;
        }

        WorldExpeditionWar war = WorldExpeditionWarManager.getInstance().getWarRead(user.getJoinWarId());
        if (war == null) {
            return buffEff;
        }

        List<WorldExpeditionMapRegion> regions = WorldExpeditionMapRegionManager.getInstance(war.getId()).getAllRegions();
        for (WorldExpeditionMapRegion region : regions) {
            for (long nodeId : region.getBaseNodeIds()) {
                ExpeditionBaseNode node = (ExpeditionBaseNode) ExpeditionMapNodeManager.getInstance(war.getId()).getMapNodeRead(nodeId);
                if (node.hasDefencing() && node.isExpeditionBuffTower()) {
                    WorldExpeditionUser defUser = WorldExpeditionUserManager.getInstance().getUserRead(node.getFirstDefenceUser());
                    ViewEWBuff view = node.getNodeBuffs(war.getWarStatus());
                    if (defUser == null || defUser.getServerId() != user.getServerId() || view == null)
                        continue;
                    for (int idx = 0; idx < view.buffs.size(); idx += 2) {
                        int gid = view.buffs.get(idx);
                        int count = view.buffs.get(idx + 1);
                        if (gid == type.id()) {
                            buffEff += count;
                        }
                    }
                }
            }
        }
        return buffEff;
    }

}
