package com.camelgames.doomsdayserver.world;

import com.alipay.api.domain.UserIdentity;
import com.camelgames.doomsdayserver.CrossOptimizeManager;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWatcher;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class TowerManager {

    public static TowerManager instance;
    private ConcurrentHashMap<Long, TowerUser> towers = new ConcurrentHashMap<Long, TowerUser>();
    private ConcurrentHashMap<Long, TowerAlliance> allianceTowers = new ConcurrentHashMap<Long, TowerAlliance>();

    public TowerManager() {
        instance = this;
    }

    public TowerAlliance getTowerAlliance(long allianceId) {
        TowerAlliance towerAlliance = this.allianceTowers.get(allianceId);
        if (towerAlliance == null) {
            synchronized (this) {
                if (towerAlliance == null) {
                    towerAlliance = new TowerAlliance(allianceId);
                    this.allianceTowers.put(allianceId, towerAlliance);
                }
            }
        }
        return towerAlliance;
    }

    public TowerUser getTower(long id) {
        TowerUser tower = this.towers.get(id);
        if (tower == null) {
            synchronized (this) {
                if (tower == null) {
                    tower = new TowerUser(id);
                    this.towers.put(id, tower);
                }
            }
        }
        return tower;
    }

    public void addRallyTroop(MapNode mapNode, TroopInfo troopInfo) {
        if (troopInfo == null || troopInfo.getMarchType() == MarchType.crownMarch)
            return;
        if (troopInfo.isRallyTroop() && troopInfo.getStatus() == TroopStatus.rallying) {
            if (mapNode.isAllianceNode()) {
                this.addAllianceWatchingTroop(mapNode, troopInfo);
            } else {
                Set<Long> update = Sets.newHashSet();
                update.addAll(mapNode.getDefendTroops().values());
                update.add(mapNode.getUserId());

                notifyUpdate(troopInfo, update);
            }
        }
    }

    public void removeRallyTroop(MapNode mapNode, TroopInfo troopInfo) {
        if (troopInfo.isRallyTroop()) {
            if (mapNode.isAllianceNode()) {
                removeAllianceWatchingTroop(mapNode, troopInfo);
            } else {
                Set<Long> delete = Sets.newHashSet();
                delete.addAll(mapNode.getDefendTroops().values());
                delete.add(mapNode.getUserId());

                notifyDelete(troopInfo, delete);
            }
        }
    }

    public void beforeAddDefenceTroop(MapNode mapNode, TroopInfo troopInfo) {
        if (troopInfo == null || troopInfo.getMarchType() == MarchType.crownMarch)
            return;
        boolean isSuperCarnival = mapNode.isSuperCarnivalCity();
        long defendUserId = mapNode.getUserId();
        WorldUser defendWorldUser = WorldUserManager.getInstance().getUserRead(defendUserId);
        boolean allianceNode = mapNode.isAllianceNode();
        
        int type = 1;//1 走联盟逻辑 2 走个人逻辑
        if(isSuperCarnival) {
        	if(defendWorldUser != null && defendWorldUser.getFromServerId() != ConstantConfig.server_id) {
        		type = 2;
        	}else {
				type = 1;
			}
        }else{
        	if(allianceNode) {
        		type = 1;
        	}else {
        		type = 2;
        	}
        }
        if (type == 1) {
            addAllianceWatchingTroop(mapNode, troopInfo);
        } else {
            removeMarchingTroop(mapNode, troopInfo);
        }
    }

    public void afterAddDefenceTroop(MapNode mapNode, TroopInfo troopInfo) {
        if (troopInfo == null || troopInfo.getMarchType() == MarchType.crownMarch)
            return;
        boolean isSuperCarnival = mapNode.isSuperCarnivalCity();
        long defendUserId = mapNode.getUserId();
        WorldUser defendWorldUser = WorldUserManager.getInstance().getUserRead(defendUserId);
        boolean allianceNode = mapNode.isAllianceNode();
        
        int type = 1;//1 走联盟逻辑 2 走个人逻辑
        if(isSuperCarnival) {
        	if(defendWorldUser != null && defendWorldUser.getFromServerId() != ConstantConfig.server_id) {
        		type = 2;
        	}else {
				type = 1;
			}
        }else{
        	if(allianceNode) {
        		type = 1;
        	}else {
        		type = 2;
        	}
        }
        
        if (type == 1) {
            addAllianceWatchingTroop(mapNode, troopInfo);
        } else {
            if (!TroopService.instance.isWithdraw(troopInfo)) {
                MapNode toNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
                for (Entry<Long, Long> entry : toNode.getMarchingTroops().entrySet()) {
                    TroopInfo temp = TroopService.instance.getTroopInfo(entry.getValue(), entry.getKey());
                    if (temp == null)
                        return;
                    if (TroopService.instance.isWithdraw(temp)) {
                        notifyDelete(temp, Sets.newHashSet(troopInfo.getUserId()));
                    } else {
                        notifyUpdate(temp, troopInfo.getUserId());
                        MarchingTroop marchingTroop = MarchingTroopManager.getInstance().getTroopRead(troopInfo.getId());
                        CrossOptimizeManager.sendSyncMapDataMarchingTroopMessage(Lists.newArrayList(troopInfo.getUserId()), marchingTroop, true);
                    }
                }
            }
        }
    }

    public void beforeRemoveDefenceTroop(MapNode mapNode, TroopInfo troopInfo) {
        if (troopInfo == null || troopInfo.getMarchType() == MarchType.crownMarch)
            return;
        boolean isSuperCarnival = mapNode.isSuperCarnivalCity();
        long defendUserId = mapNode.getUserId();
        WorldUser defendWorldUser = WorldUserManager.getInstance().getUserRead(defendUserId);
        boolean allianceNode = mapNode.isAllianceNode();
        
        int type = 1;//1 走联盟逻辑 2 走个人逻辑
        if(isSuperCarnival) {
        	if(defendWorldUser != null && defendWorldUser.getFromServerId() != ConstantConfig.server_id) {
        		type = 2;
        	}else {
				type = 1;
			}
        }else{
        	if(allianceNode) {
        		type = 1;
        	}else {
        		type = 2;
        	}
        }
        if (type == 1) {
            removeAllianceWatchingTroop(mapNode, troopInfo);
        } else {
            removeMarchingTroop(mapNode, troopInfo);
        }
    }

    public void afterRemoveDefenceTroop(MapNode mapNode, TroopInfo troopInfo) {
    	boolean isSuperCarnival = mapNode.isSuperCarnivalCity();
        long defendUserId = mapNode.getUserId();
        WorldUser defendWorldUser = WorldUserManager.getInstance().getUserRead(defendUserId);
        boolean allianceNode = mapNode.isAllianceNode();
        
        int type = 1;//1 走联盟逻辑 2 走个人逻辑
        if(isSuperCarnival) {
        	if(defendWorldUser != null && defendWorldUser.getFromServerId() != ConstantConfig.server_id) {
        		type = 2;
        	}else {
				type = 1;
			}
        }else{
        	if(allianceNode) {
        		type = 1;
        	}else {
        		type = 2;
        	}
        }
        if (type == 1) {
            removeAllianceWatchingTroop(mapNode, troopInfo);
        } else {
            UserInfo user = AccountService.instance.getUserInfo(troopInfo.getUserId());

            Map<Long, Long> deleteTroops = Maps.newHashMap();
            if (troopInfo.getFromNodeId() != user.getCityNodeId()) {
                MapNode fromNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getFromNodeId());
                deleteTroops.putAll(fromNode.getMarchingTroops());
            }

            if (troopInfo.getToNodeId() != user.getCityNodeId()) {
                MapNode toNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
                deleteTroops.putAll(toNode.getMarchingTroops());
                deleteTroops.putAll(toNode.getWaitingAttackTroops());
                deleteTroops.putAll(toNode.getRallyingTroops());
            }

            notifyDelete(deleteTroops, troopInfo.getUserId());
            for (long tempId : deleteTroops.keySet()) {
                MarchingTroop marchingTroop = MarchingTroopManager.getInstance().getTroopRead(tempId);
                CrossOptimizeManager.sendSyncMapDataMarchingTroopMessage(Lists.newArrayList(troopInfo.getUserId()), marchingTroop, true);
            }
        }
    }

    public void addMarchingTroop(MapNode mapNode, TroopInfo troopInfo) {
        if (troopInfo == null || troopInfo.getMarchType() == MarchType.crownMarch)
            return;
        boolean isSuperCarnival = mapNode.isSuperCarnivalCity();
        long defendUserId = mapNode.getUserId();
        WorldUser defendWorldUser = WorldUserManager.getInstance().getUserRead(defendUserId);
        boolean allianceNode = mapNode.isAllianceNode();
        
        int type = 1;//1 走联盟逻辑 2 走个人逻辑
        if(isSuperCarnival) {
        	if(defendWorldUser != null && defendWorldUser.getFromServerId() != ConstantConfig.server_id) {
        		type = 2;
        	}else {
				type = 1;
			}
        }else{
        	if(allianceNode) {
        		type = 1;
        	}else {
        		type = 2;
        	}
        }
        
        if (type == 1) {
    		addAllianceWatchingTroop(mapNode, troopInfo);	
            
        } else {
            Set<Long> delete = Sets.newHashSet();
            MapNode fromNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getFromNodeId());
            delete.addAll(fromNode.getDefendTroops().values());
            delete.add(fromNode.getUserId());
            notifyDelete(troopInfo, delete);

            Set<Long> update = Sets.newHashSet();
            MapNode toNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
            if (troopInfo.getMarchType() != MarchType.reinforce && troopInfo.getMarchType() != MarchType.transport) {
                for (long tempId : toNode.getDefendTroops().values()) {
                	if(isSuperCarnival) {
                		if (BattleService.instance.isCarnivalEnemy(troopInfo.getUserId(), tempId)) {
                			update.add(tempId);
                		}
                	}else {
                		if (BattleService.instance.isEnemy(troopInfo.getUserId(), tempId)) {
                            update.add(tempId);
                        }
                	}
                    
                }
            }
            update.add(toNode.getUserId());
            notifyUpdate(troopInfo, update);

            if (TroopService.instance.isWithdraw(troopInfo)) {
                notifyDelete(fromNode.getMarchingTroops(), troopInfo.getUserId());
                notifyDelete(fromNode.getWaitingAttackTroops(), troopInfo.getUserId());
            }
        }
    }

    public void removeMarchingTroop(MapNode mapNode, TroopInfo troopInfo) {
    	boolean isSuperCarnival = mapNode.isSuperCarnivalCity();
        long defendUserId = mapNode.getUserId();
        WorldUser defendWorldUser = WorldUserManager.getInstance().getUserRead(defendUserId);
        boolean allianceNode = mapNode.isAllianceNode();
        
        int type = 1;//1 走联盟逻辑 2 走个人逻辑
        if(isSuperCarnival) {
        	if(defendWorldUser != null && defendWorldUser.getFromServerId() != ConstantConfig.server_id) {
        		type = 2;
        	}else {
				type = 1;
			}
        }else{
        	if(allianceNode) {
        		type = 1;
        	}else {
        		type = 2;
        	}
        }
    	
        if (type == 1) {
            removeAllianceWatchingTroop(mapNode, troopInfo);
        } else {
            Set<Long> delete = Sets.newHashSet();

            MapNode fromNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getFromNodeId());
            delete.addAll(fromNode.getDefendTroops().values());
            delete.add(fromNode.getUserId());

            MapNode toNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
            delete.addAll(toNode.getDefendTroops().values());
            delete.add(toNode.getUserId());

            notifyDelete(troopInfo, delete);
        }
    }

    private void notifyDelete(Map<Long, Long> troopMap, long uid) {
        if (uid == UserInfo.NO_USER || uid == UserInfo.NPC_USER || uid == UserInfo.ADMIN_USER)
            return;
        Set<Long> troopIds = Sets.newHashSet();
        for (long tid : troopMap.keySet()) {
            TroopInfo troopInfo = TroopService.instance.getTroopInfo(troopMap.get(tid), tid);
            if (troopInfo == null || troopInfo.getMarchType() == MarchType.allianceNpc)
                continue;
            troopIds.add(troopInfo.getId());
        }
        getTower(uid).removeWatchingTroop(troopIds);
    }

    private void notifyUpdate(TroopInfo troopInfo, long uid) {
        if (troopInfo == null)
            return;
        if (uid == UserInfo.NO_USER || uid == UserInfo.NPC_USER || uid == UserInfo.ADMIN_USER || uid == troopInfo.getUserId())
            return;
        TowerUser tower = getTower(uid);
        tower.addWatchingTroop(troopInfo);
    }

    private void notifyUpdate(TroopInfo troopInfo, Set<Long> userIds) {
        for (long uid : userIds) {
            notifyUpdate(troopInfo, uid);
        }
    }

    private void notifyDelete(TroopInfo troopInfo, Set<Long> userIds) {
        if (troopInfo.getMarchType() != MarchType.allianceNpc) {
            for (long uid : userIds) {
                if (uid == UserInfo.NO_USER || uid == UserInfo.NPC_USER || uid == UserInfo.ADMIN_USER || uid == troopInfo.getUserId())
                    continue;
                TowerUser tower = getTower(uid);
                tower.removeWatchingTroop(troopInfo.getId());
            }
        }
    }

    public void clear(long userId) {
        TowerUser tower = TowerManager.instance.getTower(userId);
        tower.clear();
    }

    public void processLogin(UserInfo user) {
        TowerUser tower = TowerManager.instance.getTower(user.getId());
        Map<Long, Long> userTroopMap = new HashMap<Long, Long>(tower.getTroops());
        for (long troopId : userTroopMap.keySet()) {
            TroopInfo troopInfo = TroopService.instance.getTroopInfo(userTroopMap.get(troopId), troopId);
            if (troopInfo == null) {
                tower.removeWatchingTroop(troopId);
            }
        }

        if (user.hasAlliance()) {
            TowerAlliance towerAlliance = this.getTowerAlliance(user.getAllianceId());
            Map<Long, Long[]> allianceTroopMap = new HashMap<Long, Long[]>(towerAlliance.getTroops());
            for (long troopId : allianceTroopMap.keySet()) {
                long troopUserId = allianceTroopMap.get(troopId)[1];
                TroopInfo troopInfo = TroopService.instance.getTroopInfo(troopUserId, troopId);
                if (troopInfo == null) {
                    towerAlliance.removeWatchingTroop(troopId);
                }
            }
        }

    }

    public List<ViewWatcher> getWatchTroops(UserInfo user) {
        TowerUser tower = TowerManager.instance.getTower(user.getId());
        Map<Long, Long> troopMap = new HashMap<Long, Long>(tower.getTroops());
        if (user.hasAlliance()) {
            TowerAlliance towerAlliance = TowerManager.instance.getTowerAlliance(user.getAllianceId());
            Map<Long, Long[]> allianceTroopMap = new HashMap<Long, Long[]>(towerAlliance.getTroops());
            for (Entry<Long, Long[]> entry : allianceTroopMap.entrySet()) {
                troopMap.put(entry.getKey(), entry.getValue()[1]);
            }
        }

        List<ViewWatcher> watcher = Lists.newArrayList();
        for (Entry<Long, Long> entry : troopMap.entrySet()) {
            TroopInfo troopInfo = TroopService.instance.getTroopInfo(entry.getValue(), entry.getKey());
            if (troopInfo != null) {
                ViewWatcher wat = ViewService.instance.createWatcherView(user.getId(), troopInfo);
                if (wat != null) {
                    watcher.add(wat);
                }
            }
        }
        return watcher;
    }

    private void addAllianceWatchingTroop(MapNode mapNode, TroopInfo troopInfo) {
        long allianceId = ((AllianceMapNode) mapNode).getAllianceId();
        TowerAlliance towerAlliance = this.getTowerAlliance(allianceId);
        towerAlliance.addWatchingTroop(mapNode.getId(), troopInfo);
    }
    
    private void removeAllianceWatchingTroop(MapNode mapNode, TroopInfo troopInfo) {
        if (troopInfo != null && troopInfo.getMarchType() != MarchType.allianceNpc) {
            long allianceId = ((AllianceMapNode) mapNode).getAllianceId();
            TowerAlliance towerAlliance = this.getTowerAlliance(allianceId);
            towerAlliance.removeWatchingTroop(troopInfo.getId());
        }
    }

    public void joinAlliance(long userId, long allianceId) {
        this.getTowerAlliance(allianceId).joinAlliance(userId);
    }

    public void leaveAlliance(long userId, long allianceId) {
        this.getTowerAlliance(allianceId).leaveAlliance(userId);
    }

    public void dismissAlliance(long allianceId) {
        this.getTowerAlliance(allianceId).dismissAlliance();
    }

    public void destoryAllianceMapNode(long allianceId, long nodeId) {
        this.getTowerAlliance(allianceId).clearNode(nodeId);
    }

    public void safeRemoveWatchingAllianceBossTroop(long allianceId, long troopId) {
        TowerAlliance towerAlliance = this.getTowerAlliance(allianceId);
        towerAlliance.removeWatchingTroop(troopId);
    }

    public void udpateWatchingAllianceBosstroop(MapNode mapNode, TroopInfo troopInfo) {
        addAllianceWatchingTroop(mapNode, troopInfo);
    }

}
