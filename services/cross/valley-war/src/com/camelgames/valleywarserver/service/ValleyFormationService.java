package com.camelgames.valleywarserver.service;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyFormation;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyUserInfo;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarInspire;
import com.camelgames.doomsdayserver.valleywar.view.ViewFormation;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyNodeUserInfo;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;

public class ValleyFormationService {

    public static ValleyFormationService instance = new ValleyFormationService();

    public void createFormation(ValleyFormation form) {
        ValleyWarService.instance.getStorageManager().create(form);
    }

    public void updateFormation(ValleyFormation form) {
        ValleyWarService.instance.getStorageManager().update(form);
    }

    public void updateFormationByDbTool(ValleyFormation form) {
        ValleyWarService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().update(form);
    }

    public void deleteFormation(ValleyFormation form) {
        ValleyWarService.instance.getStorageManager().delete(form);
    }

    /**
     * 阵型设置, ownerId = allianceId, 走缓存的查询
     */
    public List<ValleyFormation> findFormations(long alliId) {
        return ValleyWarService.instance.getStorageManager().query(ValleyFormation.class, alliId);
    }

    public List<ValleyFormation> findFormationsByDbTool(long alliId, long actId) {
        return ValleyWarService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().findBy(ValleyFormation.class, new String[] { "act_id", "alliance_id" },
                new Object[] { actId, alliId });
    }

    public List<ValleyFormation> findFormations(long alliId, long actId) {
        List<ValleyFormation> ret = Lists.newArrayList();
        List<ValleyFormation> list = this.findFormations(alliId);
        for (ValleyFormation l : list) {
            if (l.getActId() == actId) {
                ret.add(l);
            }
        }
        return ret;
    }

    public ValleyFormation findUserFormation(long alliId, long actId, long userId) {
        List<ValleyFormation> list = this.findFormations(alliId);
        for (ValleyFormation l : list) {
            if (l.getActId() == actId && l.getUserId() == userId) {
                return l;
            }
        }
        return null;
    }
    
    /**
     * 联盟上阵数量
     * @param alliId
     * @param actId
     * @return
     */
    public int getFormationCountInNode(long alliId,long actId) {
    	List<ValleyFormation> list = this.findFormations(alliId);
    	int count = 0;
    	for (ValleyFormation l : list) {
            if (l.getActId() == actId && l.getNodeId() > 0) {
                count ++;
            }
        }
    	return count;
    }
    
    public int getFormationCountInNodeJDBC(long alliId,long actId) {
        List<ValleyFormation> formations = ValleyWarService.instance.getDbTool().queryList("select * from " + ValleyFormation.EntryTableName + " where act_id = "
                + actId + " and alliance_id =" + alliId + " and node_id > 0", ValleyFormation.class, new Object[] {});
        return formations.size();
    }

    public ValleyFormation findFormationByNodeId(long alliId, long actId, int nodeId) {
        List<ValleyFormation> list = this.findFormations(alliId, actId);
        for (ValleyFormation l : list) {
            if (l.getNodeId() == nodeId) {
                return l;
            }
        }
        return null;
    }
    
    public ValleyFormation findFormationByNodeIdJDBC(long alliId, long actId, int nodeId) {
    	List<ValleyFormation> formations = ValleyWarService.instance.getDbTool().queryList("select * from " + ValleyFormation.EntryTableName + " where act_id = "
                + actId + " and alliance_id =" + alliId + " and node_id = " + nodeId, ValleyFormation.class, new Object[] {});
    	if(formations != null && formations.size() > 0) {
        	return formations.get(0);
        }
        return null;
    }

    public List<ViewFormation> toView(long alliId, long actId) {
        List<ViewFormation> views = Lists.newArrayList();
        List<ValleyFormation> list = this.findFormations(alliId, actId);
        for (ValleyFormation l : list) {
            if (l.getNodeId() == 0) {
                continue;
            }
            views.add(l.toView());
        }
        return views;
    }

    public List<ViewValleyNodeUserInfo> viewValleyNodeUserInfo(Long alliId, Long actId) {
        List<ViewValleyNodeUserInfo> nodeInfo = Lists.newArrayList();
        List<ValleyFormation> formations = ValleyFormationService.instance.findFormations(alliId, actId);
        ValleyWarInspire inspire = ValleyWarService.instance.findValleyWarInspire( actId, alliId);
        for (ValleyFormation formation : formations) {
            if (formation.getUserId() != 0) {
                ValleyUserInfo user = ValleyUserManager.instance.findUser(formation.getUserId());
                if (user != null) {
                    ViewValleyNodeUserInfo info = new ViewValleyNodeUserInfo();
                    info.userId = formation.getUserId();
                    info.nodeId = formation.getNodeId();
                    info.name = user.getName();
                    info.power = formation.getPower();
                    info.soldiers = GameUtility.convertMapToIntList(formation.getSoldiers());
                    info.icon = user.getSystemIcon();
                    info.customIcon = user.getCustomIcon();
                    info.buffList = formation.getBuffList();
                    info.techs = formation.getTechs();
                    info.titanSkinInfo = formation.getTitanSkinInfo();
                    if (formation.getItemId() != 0) {
                        info.itemBuffs = new ArrayList<Integer>();
                        info.itemBuffs.add(formation.getItemId());
                        info.itemUseUser = formation.getUseUser();
                    }
                    if(inspire != null) {
                    	info.inspire = inspire.getActiveLevel();
                    }
                    nodeInfo.add(info);
                   
                }
            }
        }
        return nodeInfo;
    }

    public ValleyFormation findUserFormation( long actId, long userid) {
        List<ValleyFormation> formations = ValleyWarService.instance.getDbTool().queryList("select * from " + ValleyFormation.EntryTableName + " where act_id = "
                + actId + " and user_id =" + userid, ValleyFormation.class, new Object[] {});
        if(formations != null && formations.size() > 0) {
        	return formations.get(0);
        }
        return null;
    }

    public void updateUserFormation(ValleyFormation form) {
        ValleyWarService.instance.getDbTool().update(form);
    }

}
