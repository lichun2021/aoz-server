package com.camelgames.valleywarserver.service;

import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAllianceNode;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyFormation;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWar;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarNode;
import com.google.common.collect.Lists;

import java.util.Comparator;
import java.util.List;

public class ValleyWarNodeManager {

    public static ValleyWarNodeManager instance = new ValleyWarNodeManager();

    public void create(ValleyWarNode warNode) {
        ValleyWarService.instance.getStorageManager().create(warNode);
    }

    public void update(ValleyWarNode warNode) {
        ValleyWarService.instance.getStorageManager().update(warNode);
    }

    public List<ValleyWarNode> findNodes(long warId) {
        return ValleyWarService.instance.getStorageManager().query(ValleyWarNode.class, warId);
    }

    public ValleyWarNode findNode(long warId, int nodeId) {
        List<ValleyWarNode> list = this.findNodes(warId);
        for (ValleyWarNode l : list) {
            if (l.getNodeId() == nodeId) {
                return l;
            }
        }
        return null;
    }

    public void createValleyWarNode(ValleyWarActivityConf actConf, ValleyWar war) {
    	
    	long warId = war.getId();
        List<Integer> existsNodeIds = Lists.newArrayList();
        List<ValleyFormation> formations = ValleyFormationService.instance.findFormationsByDbTool(war.getDefAllianceId(), actConf.getId());
        int random = (int) (Math.random() * (7));
        List<ValleyAllianceNode> allianceNodes = ValleyWarNodeManager.instance.findAllianceNodes(war.getDefAllianceId(), actConf.getId());
        if(allianceNodes.size() != 70) {
        	LoggerService.error("createValleyWarNode fialed,warId:{}, allianceNodes:{}",warId,allianceNodes.size());
        }
        for(ValleyAllianceNode allianceNode : allianceNodes) {
        	int n1 = allianceNode.getNodeId() - actConf.getPointMap().size() / 7 * random;
            int n2 = allianceNode.getNodeId() - actConf.getPointMap().size() / 7 * random + actConf.getPointMap().size();
            int nodeId = n1 > 0 ? n1 : n2;
            allianceNode.setRandomNodeId(nodeId);
        }
        
        int autoConfCount = GlobalConf.instance.getGvgAutoDefense();
        int onNodeFormationCount = 0;
        
        for (ValleyFormation formation : formations) {
        	if(formation.getNodeId() == -1)
        		continue;
            int n1 = formation.getNodeId() - actConf.getPointMap().size() / 7 * random;
            int n2 = formation.getNodeId() - actConf.getPointMap().size() / 7 * random + actConf.getPointMap().size();
            int nodeId = n1 > 0 ? n1 : n2;
            if (formation.getNodeId() == 0) {
                continue;
            }

            existsNodeIds.add(nodeId);
            
            ValleyAllianceNode allianceNode = getValleyAllianceNode(war.getDefAllianceId(), actConf.getId(), formation.getNodeId());
            if(allianceNode == null) {
            	LoggerService.error("allianceNode is null allid:{},actId:{},nodeId:{}",war.getDefAllianceId(),actConf.getId(),formation.getNodeId());
            }
            int nodeScore = allianceNode.getScore();
            ValleyWarNode node = new ValleyWarNode();
            node.setWarId(war.getId());
            node.setNodeId(nodeId);
            node.setWinUserId(0);
            node.setWinAlliId(0);
            node.setScore(nodeScore);
            if (formation.getUserId() != 0) {
                node.setUserId(formation.getUserId());
                node.setAlliId(formation.getAllianceId());
                node.setOldSoliders(formation.getSoldiers());
                node.setNewSoliders(formation.getSoldiers());
                node.setTechs(formation.getTechs());
                node.setBuffList(formation.getBuffList());
                node.setTitanBattleInfo(formation.getTitanBattleInfo());
                node.setTitanSkinInfo(formation.getTitanSkinInfo());
                node.setTitanPowerList(formation.getTitanPowerList());
                node.setFighterPower(formation.getFighterPower());
                node.setFighterBattleInfo(formation.getFighterBattleInfo());
                node.setFighterAdvanceLevel(formation.getFighterAdvanceLevel());
                node.setFighterSkinGid(formation.getFighterSkinGid());

                if (formation.getItemId() != 0) {
                    node.setItemId(formation.getItemId());
                }
                onNodeFormationCount++;
            }

            ValleyWarNodeManager.instance.create(node);
        }
        
        List<ValleyFormation> idleFormations = Lists.newArrayList();
        for(ValleyFormation formation : formations) {
        	if(formation.getNodeId() == -1) {
        		idleFormations.add(formation);
        	}
        }
        idleFormations.sort(Comparator.comparing(ValleyFormation::getPower).reversed());
        int autoSetCount = 0;
        if(onNodeFormationCount < autoConfCount) {
        	autoSetCount = Math.min(autoConfCount-onNodeFormationCount, idleFormations.size());
        }
        int index = 0;
        for(ValleyAllianceNode allianceNode : allianceNodes) {
        	 if (existsNodeIds.contains(allianceNode.getRandomNodeId())) {
                 continue;
             }
        	 
        	 int nodeScore = allianceNode.getScore();
             ValleyWarNode node = new ValleyWarNode();
             node.setWarId(war.getId());
             node.setNodeId(allianceNode.getRandomNodeId());
             node.setWinUserId(0);
             node.setWinAlliId(0);
             node.setUserId(0);
             node.setAlliId(war.getDefAllianceId());
             node.setScore(nodeScore);
             
             if(autoSetCount > 0) {
            	 ValleyFormation idleFormation = idleFormations.get(index);
            	 if(idleFormation != null) {
            		 node.setUserId(idleFormation.getUserId());
                     node.setAlliId(idleFormation.getAllianceId());
                     node.setOldSoliders(idleFormation.getSoldiers());
                     node.setNewSoliders(idleFormation.getSoldiers());
                     node.setTechs(idleFormation.getTechs());
                     node.setBuffList(idleFormation.getBuffList());
                     node.setTitanBattleInfo(idleFormation.getTitanBattleInfo());
                     node.setTitanSkinInfo(idleFormation.getTitanSkinInfo());
                     node.setTitanPowerList(idleFormation.getTitanPowerList());
                     node.setFighterPower(idleFormation.getFighterPower());
                     node.setFighterBattleInfo(idleFormation.getFighterBattleInfo());
                     node.setFighterAdvanceLevel(idleFormation.getFighterAdvanceLevel());
                     node.setFighterSkinGid(idleFormation.getFighterSkinGid());
                     if (idleFormation.getItemId() != 0) {
                         node.setItemId(idleFormation.getItemId());
                     }
                     index ++;
                	 autoSetCount--;
                	 LoggerService.debug("createValleyWarNode autoSet formation warid:{},userId:{},nodeId:{}",warId,idleFormation.getUserId(),node.getNodeId());
            	 }
             }
             
             ValleyWarNodeManager.instance.create(node);
        }

        ValleyWarManager.instance.refreshScore(war);
    }
    
    public void initValleyAllianceNodes(ValleyWarActivityConf actConf, long allianceId) {
    	List<ValleyAllianceNode> allianceNodes = findAllianceNodes(allianceId, actConf.getId());
    	if(allianceNodes.size() == 0) {
    		for (int nodeId : actConf.getPointMap().keySet()) {
                int nodeScore = actConf.getPointMap().get(nodeId);
                ValleyAllianceNode node = new ValleyAllianceNode();
                node.setNodeId(nodeId);
                node.setActId(actConf.getId());
                node.setScore(nodeScore);
                node.setAllianceId(allianceId);
                createValleyAllianceNode(node);
            }	
    	}
    }

	private void createValleyAllianceNode(ValleyAllianceNode node) {
		ValleyWarService.instance.getStorageManager().create(node);
	}
	
	public void updateValleyAllianceNode(ValleyAllianceNode node) {
		ValleyWarService.instance.getStorageManager().update(node);
	}
	
	public List<ValleyAllianceNode> findAllianceNodes(long alliId) {
        return ValleyWarService.instance.getStorageManager().query(ValleyAllianceNode.class, alliId);
    }

    public List<ValleyAllianceNode> findAllianceNodes(long alliId, long actId) {
        List<ValleyAllianceNode> ret = Lists.newArrayList();
        List<ValleyAllianceNode> list = this.findAllianceNodes(alliId);
        for (ValleyAllianceNode l : list) {
            if (l.getActId() == actId) {
                ret.add(l);
            }
        }
        return ret;
    }
    
    public ValleyAllianceNode getValleyAllianceNode(long alliId, long actId,int nodeId) {
    	ValleyAllianceNode allianceNode = null;
    	List<ValleyAllianceNode> allianceNodes = findAllianceNodes(alliId,actId);
    	for(ValleyAllianceNode node : allianceNodes) {
    		if(node.getNodeId() == nodeId) {
    			allianceNode = node;
    			return allianceNode;
    		}
    	}
    	
    	return allianceNode;
    }
}
