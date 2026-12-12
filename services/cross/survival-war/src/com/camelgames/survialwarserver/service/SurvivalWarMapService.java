package com.camelgames.survialwarserver.service;

import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarConstantConf;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarMonsterConfig;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarNodeConfig;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarNodeLevelConfig;
import com.camelgames.survialwarserver.GameStorageManager;
import com.camelgames.survialwarserver.bean.SurvivalWarNodeBase;
import com.camelgames.survialwarserver.bean.SurvivalWarNodeMonster;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SurvivalWarMapService {
    public static SurvivalWarMapService instance;
    protected GameStorageManager storageManager;

    public SurvivalWarMapService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createMap(long warId, List<Long> matchAlliances) {
        Map<Long, SurvivalWarNodeConfig> confs = ConfigManager.getInstance().getSurvivalWarNodeConfigIdMap();
        List<SurvivalWarNodeBase> nodes = new ArrayList<>();
        for (SurvivalWarNodeConfig conf : confs.values()) {
        	SurvivalWarNodeLevelConfig lvConfig = ConfigManager.getInstance().getSurvivalWarNodeLevelConfigMap().get(conf.getLevel());
            SurvivalWarNodeBase node = new SurvivalWarNodeBase();
            node.setWarId(warId);
            node.setNodeId(conf.getId());
            node.setAllianceId(-1);
            node.setType(conf.isCanAttack() ? 1:2);
            node.setLevel(conf.getLevel());
            if(lvConfig != null) {
            	 node.setFirstScore(lvConfig.getFirstPoint());
                 node.setTimePoint(lvConfig.getTimePoint());
            }
            this.create(node);
            if (conf.getLevel() > 0) {
                this.createNodeMonster(warId, conf.getLevel(), conf.getId());
            }
            nodes.add(node);
        }
        SurvivalWarConstantConf constantConf = ConfigManager.getInstance().getSurvivalWarConstantConf();
        List<Integer> alliBases = constantConf.getAlliBase();
        for(int i = 0;i < alliBases.size();i++) {
        	if(i > (matchAlliances.size()-1)) {
        		break;
        	}
        	long allianceId = matchAlliances.get(i);
        	int nodeId = alliBases.get(i);
        	SurvivalWarNodeBase node = findNode(warId, nodeId);
        	if(node != null) {
        		node.setAllianceId(allianceId);
        		this.update(node);
                SurvivalWarReplayService.instance.logInitAlli(warId, allianceId);
        	}
        }
        for (SurvivalWarNodeBase node : nodes) {
            long nodeId = node.getNodeId();
            SurvivalWarNodeConfig conf = ConfigManager.getInstance().getSurvivalWarNodeConfigIdMap().get(nodeId);
            if(conf != null) {
            	SurvivalWarReplayService.instance.logInitNode(warId, nodeId, conf.getLevel(), node.getAllianceId());
            }else {
            	LoggerService.error("createMap error warId:{} nodeId:{}",warId,nodeId);
			}
        }
    }

    public void createNodeMonster(long warId, int level, long nodeId) {
        SurvivalWarNodeLevelConfig conf = ConfigManager.getInstance().getSurvivalWarNodeLevelConfigMap().get(level);
        for (int gid : conf.getSoldiers()) {
            SurvivalWarMonsterConfig monsterConfig = ConfigManager.getInstance().getSurvivalWarMonsterConfigMap().get(gid);
            SurvivalWarNodeMonster monster = new SurvivalWarNodeMonster();
            monster.setWarId(warId);
            monster.setNodeId(nodeId);
            monster.setGid(gid);
            monster.setSoldierMap(monsterConfig.randomSoldiers());
            monster.setOriSoldierMap(new HashMap<>(monster.getSoldierMap()));
            create(monster);
        }
    }

    public void create(SurvivalWarNodeMonster monster) {
        storageManager.create(monster);
    }

    public void update(SurvivalWarNodeMonster monster) {
        storageManager.update(monster);
    }

    public void create(SurvivalWarNodeBase node) {
        storageManager.create(node);
    }

    public void update(SurvivalWarNodeBase node) {
        storageManager.update(node);
    }

    public SurvivalWarNodeBase findNodeByDbTool(long warId, int nodeId) {
        return storageManager.getMysqlStorageProvider().getDbTool()
                .findBy(SurvivalWarNodeBase.class, new String[] { "war_id", "node_id" }, new Object[] { warId, nodeId })
                .stream()
                .findFirst()
                .orElse(null);
    }

    public List<SurvivalWarNodeBase> findNodes(long warId) {
        return storageManager.query(SurvivalWarNodeBase.class, warId);
    }

    public SurvivalWarNodeBase findNode(long warId, int nodeId) {
        return findNodes(warId).stream().filter(n -> n.getNodeId() == nodeId).findFirst().orElse(null);
    }

    public List<SurvivalWarNodeMonster> findMonsters(long warId, int nodeId) {
        return storageManager.getMysqlStorageProvider().getDbTool().findBy(SurvivalWarNodeMonster.class, new String[] { "war_id", "node_id" }, new Object[] { warId, nodeId });
    }

    public SurvivalWarNodeMonster findMonster(long id) {
        return storageManager.get(SurvivalWarNodeMonster.class, id);
    }
}
