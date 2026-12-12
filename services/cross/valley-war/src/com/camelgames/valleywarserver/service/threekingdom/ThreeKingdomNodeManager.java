package com.camelgames.valleywarserver.service.threekingdom;

import com.camelgames.doomsdayserver.bean.activity.common.threekingdom.ThreeKingdomActivityConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.threekingdom.TKDiceConf;
import com.camelgames.doomsdayserver.configs.threekingdom.TKItemConf;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAlliInfo;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomDefendFormation;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomItemTakeEffect;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomLuckyDice;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomPrepareNode;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomUserInfo;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarNode;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarRealm;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.camelgames.valleywarserver.service.LoggerService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ThreeKingdomNodeManager {
    public static ThreeKingdomNodeManager instance = new ThreeKingdomNodeManager();
    
    public static final int CELL_COUNT = 16;
    public static final int ISLAND_COUNT = 7;
    
    private static Map<Integer, List<Integer>> islandPreMap = Maps.newHashMap();
    static {
        islandPreMap.put(11, Lists.newArrayList(12, 13));
        islandPreMap.put(12, Lists.newArrayList(11, 14, 15));
        islandPreMap.put(13, Lists.newArrayList(11, 14, 16));
        islandPreMap.put(14, Lists.newArrayList(12, 13, 17));
        islandPreMap.put(15, Lists.newArrayList(12, 26));
        
        islandPreMap.put(21, Lists.newArrayList(22, 23));
        islandPreMap.put(22, Lists.newArrayList(21, 24, 25));
        islandPreMap.put(23, Lists.newArrayList(21, 24, 26));
        islandPreMap.put(24, Lists.newArrayList(22, 23, 27));
        islandPreMap.put(26, Lists.newArrayList(23, 15));
    }

    public void initPrepareNodes(ThreeKingdomActivityConf actConf, long allianceId) {
        List<ThreeKingdomPrepareNode> nodes = findPrepareNode(allianceId, actConf.getId());
        if (nodes.size() == 0) {
            for (int i = 0; i < ThreeKingdomActivityConf.ISLAND_COUNT; i++) {
                for (int j = 0; j < ThreeKingdomActivityConf.CELL_COUNT; j++) {
                    ThreeKingdomPrepareNode node = new ThreeKingdomPrepareNode();
                    int nodeId = ThreeKingdomNodeManager.toNodeId(i, j);
                    node.setNodeId(nodeId);
                    node.setActId(actConf.getId());
                    node.setAllianceId(allianceId);
                    create(node);
                }
            }
        }
    }

    public ThreeKingdomPrepareNode findPrepareNode(long allianceId, long actId, int nodeId) {
        List<ThreeKingdomPrepareNode> nodes = findPrepareNode(allianceId, actId);
        for (ThreeKingdomPrepareNode node : nodes) {
            if (node.getNodeId() == nodeId) {
                return node;
            }
        }
        return null;
    }

    public List<ThreeKingdomPrepareNode> findPrepareNodeByDbTool(long allianceId, long actId) {
        return ThreeKingdomCenterService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().findBy(ThreeKingdomPrepareNode.class, new String[] { "act_id",
                "alliance_id" }, new Object[] { actId, allianceId });
    }

    public List<ThreeKingdomPrepareNode> findPrepareNode(long allianceId, long actId) {
        List<ThreeKingdomPrepareNode> nodes = findPrepareNodes(allianceId);
        return nodes.stream().filter(n -> n.getActId() == actId).collect(Collectors.toList());
    }

    public List<ThreeKingdomPrepareNode> findPrepareNodes(long allianceId) {
        return ThreeKingdomCenterService.instance.getStorageManager().query(ThreeKingdomPrepareNode.class, allianceId);
    }

    public void create(ThreeKingdomPrepareNode node) {
        ThreeKingdomCenterService.instance.getStorageManager().create(node);
    }

    public void update(ThreeKingdomPrepareNode node) {
        ThreeKingdomCenterService.instance.getStorageManager().update(node);
    }
    
    public void updateWarNode(ThreeKingdomWarNode node) {
        ThreeKingdomCenterService.instance.getStorageManager().update(node);
    }

    public boolean exchangeNodeItem(long allianceId, long actId, int nodeId1, int nodeId2) {
        List<ThreeKingdomPrepareNode> nodes = findPrepareNode(allianceId, actId);
        ThreeKingdomPrepareNode node1 = null;
        ThreeKingdomPrepareNode node2 = null;
        for (ThreeKingdomPrepareNode node : nodes) {
            if (node.getNodeId() == nodeId1) {
                node1 = node;
            }
            if (node.getNodeId() == nodeId2) {
                node2 = node;
            }
            if (node1 != null && node2 != null) {
                break;
            }
        }
        if (node1 == null || node2 == null) {
            LoggerService.error("exchange node item error! node1 {} node2 {}", nodeId1, nodeId2);
            return false;
        }
        int itemId1 = node1.getItemId();
        long itemUserId1 = node1.getItemUserId();
        int itemId2 = node2.getItemId();
        long itemUserId2 = node2.getItemUserId();
        if (itemId1 == 0 && itemId2 == 0) {
            return false;
        }
        node1.setItemId(itemId2);
        node1.setItemUserId(itemUserId2);
        node2.setItemId(itemId1);
        node2.setItemUserId(itemUserId1);
        update(node1);
        update(node2);
        return true;
    }

    public void createWarNode(long actId, long warId, Map<Integer, ThreeKingdomWarRealm> matches) {
        for (int i = 0; i < 3; i++) {
            ThreeKingdomWarRealm atk = matches.get(i);
            for (int j = 0; j < 3; j++) {
                if (j == i) {
                    continue;
                }
                ThreeKingdomWarRealm def = matches.get(j);
                List<ThreeKingdomPrepareNode> nodes = findPrepareNodeByDbTool(def.getAttAllianceId(), actId);
                List<ThreeKingdomDefendFormation> formations = ThreeKingdomFormationService.instance
                        .findDefFormationByDbTool(def.getAttAllianceId(), actId);

                for (ThreeKingdomPrepareNode node : nodes) {
                    ThreeKingdomDefendFormation formation = ThreeKingdomFormationService.instance
                            .findUserFormation(formations, node.getNodeId());
                    ThreeKingdomWarNode warNode = new ThreeKingdomWarNode();
                    warNode.setWarId(warId);
                    warNode.setWarRealmId(atk.getId());
                    warNode.setNodeId(node.getNodeId());
                    warNode.setDefAlliId(def.getAttAllianceId());
                    warNode.setAtkAlliId(atk.getAttAllianceId());
                    warNode.setWinAlliId(0);
                    warNode.setWinUserId(0);
                    if (formation != null) {
                        warNode.setDefUserId(formation.getUserId());
                        warNode.setOldSoliders(formation.getSoldiers());
                        warNode.setNewSoliders(formation.getSoldiers());
                        warNode.setTechs(formation.getTechs());
                        warNode.setBuffList(formation.getBuffList());
                        warNode.setTitanBattleInfo(formation.getTitanBattleInfo());
                        warNode.setTitanSkinInfo(formation.getTitanSkinInfo());
                        warNode.setTitanPowerList(formation.getTitanPowerList());
                        warNode.setFighterBattleInfo(formation.getFighterBattleInfo());
                        warNode.setFighterPower(formation.getFighterPower());
                        warNode.setFighterAdvanceLevel(formation.getFighterAdvanceLevel());
                        warNode.setFighterSkinGid(formation.getFighterSkinGid());
                    }
                    //镜像部队道具处理
            		if(node.getItemId() == GlobalType.tkMirrorItem.id()) {
            			ThreeKingdomDefendFormation fa = ThreeKingdomFormationService.instance.findUserFormation(formations, node.getItemUserId());
            			if(fa != null) {
            				warNode.setDefUserId(fa.getUserId());
                            warNode.setOldSoliders(fa.getSoldiers());
                            warNode.setNewSoliders(fa.getSoldiers());
                            warNode.setTechs(fa.getTechs());
                            warNode.setBuffList(fa.getBuffList());
                            warNode.setTitanBattleInfo(fa.getTitanBattleInfo());
                            warNode.setTitanSkinInfo(fa.getTitanSkinInfo());
                            warNode.setTitanPowerList(fa.getTitanPowerList());
                            warNode.setFighterPower(fa.getFighterPower());
                            warNode.setFighterBattleInfo(fa.getFighterBattleInfo());
                            warNode.setFighterAdvanceLevel(fa.getFighterAdvanceLevel());
                            warNode.setFighterSkinGid(fa.getFighterSkinGid());
            			}else {
            				LoggerService.error("item take effect error,actId :{},defAllianceId :{},itemUserId:{}",actId,def.getAttAllianceId(),node.getItemUserId());
            			}
            		}
                    warNode.setItemId(node.getItemId());
                    warNode.setItemUserId(node.getItemUserId());
                    ThreeKingdomCenterService.instance.create(warNode);
                }
                
                Map<Integer, TKDiceConf> tkDiceConfs = ConfigManager.getInstance().getTkDiceConfMap();
                RandomElementFactory<TKDiceConf> randoms = new RandomElementFactory<TKDiceConf>();
                for(TKDiceConf conf : tkDiceConfs.values()){
                	if(conf.getWeight() > 0) {
                		randoms.add(conf, conf.getWeight());
                	}
                }
                //生成幸运骰子
                for(int m = 0; m < 7; m++) {
                	List<ThreeKingdomWarNode> islandNodes = getNodesByIslandId(atk.getId(), def.getAttAllianceId(), m);
                	List<ThreeKingdomWarNode> diceNodes = Lists.newArrayList();
                	Collections.shuffle(islandNodes);
                	
                	int diceNodeCount = GlobalConf.instance.getTkLuckDiceRefreshCount();
                	for(int n = 0; n < diceNodeCount; n++) {
                		diceNodes.add(islandNodes.get(n));
                	}
                	
                	for(ThreeKingdomWarNode node : diceNodes) {
                		TKDiceConf ranConf = randoms.get();
                		ThreeKingdomLuckyDice dice = new ThreeKingdomLuckyDice();
                		dice.setAtkAlliId(atk.getAttAllianceId());
                		dice.setDefAlliId(def.getAttAllianceId());
                		dice.setWarId(warId);
                		dice.setWarRealmId(atk.getId());
                		dice.setNodeId(node.getNodeId());
                		dice.setDiceGid(ranConf.getGid());
                		
                		ThreeKingdomCenterService.instance.createDice(dice);
                	}
                	
                }
            }
            ThreeKingdomActCenterManager.instance.refreshScore(atk);
        }
        for (ThreeKingdomWarRealm m : matches.values()) {
            List<ThreeKingdomPrepareNode> nodes = findPrepareNodeByDbTool(m.getAttAllianceId(), actId);
            for (ThreeKingdomPrepareNode node : nodes) {
                if (node.getItemId() > 0) {
                    ThreeKingdomUserInfo userInfo = ThreeKingdomCenterService.instance.findUser(node.getItemUserId());
                    if (userInfo != null) {
                        TKItemConf itemConf = ConfigManager.getInstance().getTKItemConfMap().get(node.getItemId());
                        ThreeKingdomItemTakeEffect itemTakeEffect = new ThreeKingdomItemTakeEffect(actId, node.getItemUserId(), Time.nowLong(), userInfo.getServerId(), 1, node.getItemId(), itemConf.getPoints(),warId);
                        ThreeKingdomAlliInfo alliInfo = ThreeKingdomCenterService.instance.findAlli(m.getAttAllianceId());
                        if (alliInfo != null) {
                            itemTakeEffect.setAttkServerId(alliInfo.getServerId());
                            itemTakeEffect.setAttkAllianceName(alliInfo.getName());
                            itemTakeEffect.setAttkAllianceShortName(alliInfo.getShortName());
                        }
                        ThreeKingdomCenterService.instance.createThreeKingdomItemTakeEffect(itemTakeEffect);
                    }
                    node.setItemId(0);
                    node.setItemUserId(0);
                    ThreeKingdomCenterService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().update(node);
                }
            }
        }
    }

    public boolean hasDefendNode(long warId, long userId) {
        int count = ThreeKingdomCenterService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForInt("select count(*) from "
            + ThreeKingdomWarNode.EntryTableName + " where war_id=? and def_user_id=? and node_id>0 and item_id != " + GlobalType.tkMirrorItem.id(), new Object[] { warId,
                userId });
        return count > 0;
    }

    public List<ThreeKingdomWarNode> findNodes(long warRealmId) {
        return ThreeKingdomCenterService.instance.getStorageManager().query(ThreeKingdomWarNode.class, warRealmId);
    }
    
    public ThreeKingdomWarNode findNodeById(long warRealmId,long defendAllianceId,int nodeId) {
    	List<ThreeKingdomWarNode> nodes = findNodes(warRealmId);
    	ThreeKingdomWarNode node = null;
    	for(ThreeKingdomWarNode n : nodes) {
    		if(n.getNodeId() == nodeId && n.getDefAlliId() == defendAllianceId) {
    			node = n;
    		}
    	}
    	
    	return node;
    }
    
    public List<ThreeKingdomWarNode> findDefendNodes(long warRealmId,long defendAllianceId) {
    	List<ThreeKingdomWarNode> defendNodes = Lists.newArrayList();
    	List<ThreeKingdomWarNode> nodes = findNodes(warRealmId);
    	ThreeKingdomWarNode node = null;
    	for(ThreeKingdomWarNode n : nodes) {
    		if(n.getDefAlliId() == defendAllianceId) {
    			defendNodes.add(n);
    		}
    	}
    	
    	return defendNodes;
    }
    
    public List<ThreeKingdomWarNode> getNodesByIslandId(long warRealmId,long defendAllianceId,int islandId){
    	List<ThreeKingdomWarNode> nodes = findNodes(warRealmId);
    	List<ThreeKingdomWarNode> resultNodes = Lists.newArrayList();
    	
    	for(ThreeKingdomWarNode n : nodes) {
    		if(getIslandId(n.getNodeId()) == islandId && n.getDefAlliId() == defendAllianceId) {
    			resultNodes.add(n);
    		}
    	}
    	
    	return resultNodes;
    }
    
    public List<ThreeKingdomLuckyDice> findLuckyDices(long warRealmId) {
        return ThreeKingdomCenterService.instance.getStorageManager().query(ThreeKingdomLuckyDice.class, warRealmId);
    }
    
    public ThreeKingdomLuckyDice findLuckyDiceByNode(long realmId,long defendAllianceId,int nodeId){
    	List<ThreeKingdomLuckyDice> luckyDices = findLuckyDices(realmId);
    	
    	for(ThreeKingdomLuckyDice dice : luckyDices) {
    		if(dice.getDefAlliId() == defendAllianceId && dice.getNodeId() == nodeId) {
    			return dice;
    		}
    	}
    	
    	return null;
    }
    
    public boolean checkPreIslandDestroy(long warId, long warRealmId, long defendAllianceId, int islandId) {
        List<ThreeKingdomWarRealm> matches = ThreeKingdomCenterService.instance.findWarRealmsByWarId(warId);
        Map<Integer, Long> alliIds = Maps.newHashMap();
        int atkIdx = 0;
        int checkIdx = 0;
        for (ThreeKingdomWarRealm m : matches) {
            if (m.getId() == warRealmId) {
                atkIdx = m.getIdx();
            } else if (m.getAttAllianceId() == defendAllianceId) {
                checkIdx = m.getIdx();
            }
            alliIds.put(m.getIdx(), m.getAttAllianceId());
        }
        int islandIdx = (3 + checkIdx - atkIdx) % 3;
        
    	List<Integer> preList = islandPreMap.get(islandIdx * 10 + islandId + 1);
    	if (preList == null) {
    		return true;
    	} else {
			for (int preIsland : preList) {
			    int preIslandIdx = preIsland / 10;
			    int preIslandId = preIsland % 10 - 1;
			    long defendAid = alliIds.get((preIslandIdx + atkIdx) % 3);
				int destroyNode = 0;
				List<ThreeKingdomWarNode> nodes = getNodesByIslandId(warRealmId, defendAid, preIslandId);
				for(ThreeKingdomWarNode node : nodes) {
					if(node.getWinUserId() > 0) {
						destroyNode ++;
					}
				}
				if(destroyNode == nodes.size()) {
					return true;
				}
			}
		}
    	
    	
    	return false;
    }
    
    public boolean checkIslandDestroy(long warRealmId, long defendAllianceId, int islandId) {
    	List<ThreeKingdomWarNode> islandNodes = getNodesByIslandId(warRealmId, defendAllianceId, islandId);
    	for(ThreeKingdomWarNode node : islandNodes) {
    		if(node.getWinUserId() == 0)
    			return false;
    	}
    	return true;
    }
    
    public boolean checkAllNodesDestroy(long warRealmId,long defendAllianceId) {
    	List<ThreeKingdomWarNode> nodes = findNodes(warRealmId);
    	List<ThreeKingdomWarNode> defNodes = Lists.newArrayList();
    	for(ThreeKingdomWarNode node : nodes) {
    		if(node.getDefAlliId() == defendAllianceId) {
    			defNodes.add(node);
    		}
    	}
    	
    	for(ThreeKingdomWarNode node : defNodes) {
    		if(node.getWinUserId() == 0)
    			return false;
    	}
    	
    	return true;
    }
    
    public List<Integer> getNearNodeIdList(int nodeId){
    	int islandId = getIslandId(nodeId);//小岛id
    	int id = getCellId(nodeId);
    	int x = id / 4;
    	int y = id % 4;
    	List<Integer> nearNodeList = Lists.newArrayList();
    	for(int i = 0; i < 4; i++) {
    		for(int j = 0; j < 4; j++) {
    			if( (i == x && Math.abs(y - j) == 1) || (j == y && Math.abs(x - i) == 1)) {
    				nearNodeList.add(toNodeId(islandId, posToId(i, j)));
    			}
    		}
    	}
    	
    	return nearNodeList;
    }
    
    public int posToId(int x, int y) {
    	return x * 4 + y;
    }
    
    public int getCellId(int nodeId) {
        return (nodeId - 1) % CELL_COUNT;
    }
    
    public int getIslandId(int nodeId) {
        return (nodeId - 1) / CELL_COUNT;
    }
    
    public static int toNodeId(int island, int cell) {
        return island * CELL_COUNT + cell + 1; 
    }

	public ThreeKingdomWarNode getMostPowerfulNode(long warRealmId, long defendAllianceId,int islandId) {
		List<ThreeKingdomWarNode> nodes = getNodesByIslandId(warRealmId, defendAllianceId, islandId);
		ThreeKingdomWarNode mostPowerfulNode = null;
		int highestPower = 0;
		for(ThreeKingdomWarNode n : nodes) {
			if(n.getDefAlliId() == defendAllianceId && !n.getNewSoliders().isEmpty() && n.getItemId() != GlobalType.tkMirrorItem.id()) {
				int nodePower = WarriorConfManager.getInstance().getWarriorPower(n.getNewSoliders());
				if(nodePower > highestPower) {
					mostPowerfulNode = n;
					highestPower = WarriorConfManager.getInstance().getWarriorPower(n.getNewSoliders());
				}
			}
		}
		return mostPowerfulNode;
	}
	
	public int getFocusItemCount(long warRealmId,long defendAllianceId,int islandId) {
		int count = 0;
		List<ThreeKingdomWarNode> nodes = getNodesByIslandId(warRealmId, defendAllianceId, islandId);
		for(ThreeKingdomWarNode node : nodes) {
			if(node.getItemId() == GlobalType.tkFocusItem.id()) {
				count ++;
			}
		}
		
		return count;
	}
}
