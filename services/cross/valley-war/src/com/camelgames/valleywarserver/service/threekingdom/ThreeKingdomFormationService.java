package com.camelgames.valleywarserver.service.threekingdom;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomDefendFormation;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomPrepareNode;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomUserInfo;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKDefFormation;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKPrepareNode;
import com.google.common.collect.Lists;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class ThreeKingdomFormationService {

    public static ThreeKingdomFormationService instance = new ThreeKingdomFormationService();

    public void createDefFormation(ThreeKingdomDefendFormation form) {
        ThreeKingdomCenterService.instance.getStorageManager().create(form);
    }

    public void updateDefFormation(ThreeKingdomDefendFormation form) {
        ThreeKingdomCenterService.instance.getStorageManager().update(form);
    }

    public void deleteDefFormation(ThreeKingdomDefendFormation form) {
        ThreeKingdomCenterService.instance.getStorageManager().delete(form);
    }

    public List<ThreeKingdomDefendFormation> findDefFormations(long alliId) {
        return ThreeKingdomCenterService.instance.getStorageManager().query(ThreeKingdomDefendFormation.class, alliId);
    }

    public List<ThreeKingdomDefendFormation> findDefFormations(long alliId, long actId) {
        List<ThreeKingdomDefendFormation> formations = findDefFormations(alliId);
        return formations.stream().filter(f -> f.getActId() == actId).collect(Collectors.toList());
    }

    public List<ThreeKingdomDefendFormation> findDefFormationByDbTool(long alliId, long actId) {
        return ThreeKingdomCenterService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().findBy(ThreeKingdomDefendFormation.class, new String[] { "act_id",
                "alliance_id" }, new Object[] { actId, alliId });
    }
    
    public ThreeKingdomDefendFormation findUserFormation(List<ThreeKingdomDefendFormation> formations, long userId) {
        for (ThreeKingdomDefendFormation fa : formations) {
            if (fa.getUserId() == userId) {
                return fa;
            }
        }
        return null;
    }
    
    public ThreeKingdomDefendFormation findUserFormation(List<ThreeKingdomDefendFormation> formations, int nodeId) {
        for (ThreeKingdomDefendFormation fa : formations) {
            if (fa.getNodeId() == nodeId) {
                return fa;
            }
        }
        return null;
    }
    
    public int getDefFormationCount(List<ThreeKingdomDefendFormation> formations) {
        int count = 0;
        for (ThreeKingdomDefendFormation fa : formations) {
            if (!fa.isIdle()) {
                count++;
            }
        }
        return count;
    }

    public int getDefFormationCount(List<ThreeKingdomDefendFormation> formations, int island) {
        int count = 0;
        for (ThreeKingdomDefendFormation fa : formations) {
            if (!fa.isIdle() && ThreeKingdomNodeManager.instance.getIslandId(fa.getNodeId()) == island) {
                count++;
            }
        }
        return count;
    }

    public ThreeKingdomDefendFormation findUserFormation(long alliId, long actId, long userId) {
        List<ThreeKingdomDefendFormation> formations = findDefFormations(alliId, actId);
        for (ThreeKingdomDefendFormation fa : formations) {
            if (fa.getUserId() == userId) {
                return fa;
            }
        }
        return null;
    }

    public ThreeKingdomDefendFormation findUserDefFormation(long actId, long userId) {
        List<ThreeKingdomDefendFormation> formations = ThreeKingdomCenterService.instance.getDbTool().queryList(
                "select * from " + ThreeKingdomDefendFormation.EntryTableName + "where act_id = ? and user_id = ?;",
                ThreeKingdomDefendFormation.class, new Object[] { actId, userId });
        if (formations != null && formations.size() > 0) {
            return formations.get(0);
        }
        return null;
    }

    public ViewTKDefFormation getDefFormationView(ThreeKingdomDefendFormation fa/* , inspire 数据 */) {
        if (fa == null) {
            return null;
        }
        ThreeKingdomUserInfo user = ThreeKingdomCenterService.instance.findUser(fa.getUserId());
        if (user == null) {
            return null;
        }
        ViewTKDefFormation view = new ViewTKDefFormation();
        view.userId = fa.getUserId();
        view.nodeId = fa.getNodeId();
        view.name = user.getName();
        view.power = fa.getPower();
        view.soldiers = GameUtility.convertMapToIntList(fa.getSoldiers());
        view.icon = user.getSystemIcon();
        view.customIcon = user.getCustomIcon();
        view.buffList = fa.getBuffList();
        view.techs = fa.getTechs();
        view.titanBattleInfo = fa.getTitanBattleInfo();
        view.titanSkinInfo = fa.getTitanSkinInfo();
        view.fighterBattleInfo = fa.getFighterBattleInfo();
        view.fighterAdvanceLevel = fa.getFighterAdvanceLevel();
        view.fighterSkinGid = fa.getFighterSkinGid();
        // TODO 鼓舞数据
        return view;
    }
    
    public List<ViewTKPrepareNode> getDefNodeView(long alliId, long actId) {
        List<ViewTKPrepareNode> nodes = Lists.newArrayList();
        List<ThreeKingdomDefendFormation> formations = findDefFormations(alliId, actId);
        List<ThreeKingdomPrepareNode> preNodes = ThreeKingdomNodeManager.instance.findPrepareNode(alliId, actId);
        preNodes.sort(new Comparator<ThreeKingdomPrepareNode>() {

            @Override
            public int compare(ThreeKingdomPrepareNode n1, ThreeKingdomPrepareNode n2) {
                return n1.getNodeId() - n2.getNodeId();
            }
        });
        for (ThreeKingdomPrepareNode n : preNodes) {
            ViewTKPrepareNode view = new ViewTKPrepareNode();
            ThreeKingdomDefendFormation f = this.findUserFormation(formations, n.getNodeId());
            if (f != null) {
                view.fa = getDefFormationView(f);
            }
            if (n.getItemId() > 0) {
                view.itemBuffs = Lists.newArrayList(n.getItemId());
                view.itemUserId = n.getItemUserId();
            }
            nodes.add(view);
        }
        return nodes;
    }

    public List<ViewTKDefFormation> getIdleDefFormation(long alliId, long actId) {
        List<ViewTKDefFormation> ret = Lists.newArrayList();
        List<ThreeKingdomDefendFormation> formations = findDefFormations(alliId, actId);
        formations.forEach(f -> {
            if (f.isIdle()) {
                ret.add(getDefFormationView(f));
            }
        });
        return ret;
    }
}
