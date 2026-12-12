package com.camelgames.doomsdayserver.cross.client.callbacks;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.SortedSet;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.mail.PvpUser;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCreateCrossWarResultMail;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMail;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailBattleLocation;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailBattleUser;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailPvp;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailSolider;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.messages.view.ViewUserSimple;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class CreateCrossWarResultMailCallback extends CrossCallbackEvent {

    public static Class<RPCCreateCrossWarResultMail.Response> clazz = RPCCreateCrossWarResultMail.Response.class;

    private RPCCreateCrossWarResultMail.Response response;

    private static TypeReference<Map<Long, PvpUser>> Type = new TypeReference<Map<Long, PvpUser>>() {
    };

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCCreateCrossWarResultMail.Response) message;
    }

    @Override
    public void exec() {
        if (LoggerService.isTraceEnabled()) {
            LoggerService.trace("RPCCreateCrossWarResultMail-res:" + response);
        }
        if (this.response.success == true) {
            Map<Long, PvpUser> attackMap = JSON.parseObject(this.response.attackerMapStr, Type);
            Map<Long, PvpUser> defendMap = JSON.parseObject(this.response.defenderMapStr, Type);
            for (long reportId : this.response.idList) {
                List<Integer> serverId = this.response.idServerMap.get(reportId);
                if (!serverId.contains(ConstantConfig.server_id)) {
                    continue;
                }
                List<Long> userList = this.response.idUserMap.get(ConstantConfig.server_id);
                for (Long uid : userList) {
                    if (attackMap != null && defendMap != null) {
                        ViewMail mail = createBattleMail(reportId, uid, this.response.playBackId, this.response.attack, this.response.nodeId, this.response.win, this.response.endTime, attackMap,
                                defendMap, this.response.quickFight);
                        if (mail != null) {
                            AlliBattleService.instance.tryPushAlliBattleReportMail(uid, mail);
                            LoggerService.debug("RPCCreateCrossWarResultMail push mail to user!user={}, playbackId={}", uid, this.response.playBackId);
                            if (attackMap.size() == 0) {
                                LoggerService.debug("RPCCreateCrossWarResultMail attack user is null!attackerMapStr={}", this.response.attackerMapStr);
                            }
                            if (defendMap.size() == 0) {
                                LoggerService.debug("RPCCreateCrossWarResultMail defend user is null!defenceMapStr={}", this.response.defenderMapStr);
                            }
                        }
                    }
                }
            }
        } else {
            LoggerService.error(this.getId() + " error ");
        }
    }

    @Override
    public String getId() {
        SortedSet<Long> sets = Sets.newTreeSet();
        sets.addAll(this.response.idList);
        return this.getClass().getSimpleName() + "_" + GameUtility.convertListToString(sets).replaceAll(",", "_");
    }

    private ViewMail createBattleMail(long mailId, long userId, long playBackId, boolean attack, long nodeId, boolean win, int endTime, Map<Long, PvpUser> attackerMap, Map<Long, PvpUser> defenderMap,
            boolean quickFight) {
        ViewMail mail = new ViewMail();
        mail.id = mailId;
        mail.userId = userId;
        mail.type = MailType.Pvp.id();
        mail.sendTime = endTime;
        mail.canReward = false;
        mail.sender = new ViewUserSimple();
        mail.sender.id = UserInfo.ADMIN_USER;

        ViewMailPvp ext = new ViewMailPvp();

        ext.alliBattleNodeId = (int) (nodeId % 100);
        ext.quickFight = quickFight;
        ext.playBackId = quickFight ? 0L : playBackId;
        ext.atkVictory = win;
        ext.location =new ViewMailBattleLocation();
        ext.location.gid = 0;

        List<ViewMailBattleUser> attackers = Lists.newArrayList();
        for (PvpUser pu : attackerMap.values()) {
            ViewMailBattleUser bu = createViewMailBattleUser(pu, true);
            if (bu != null)
                attackers.add(bu);
        }
        ext.attackers = attackers;

        boolean showDefenderInfo = true;
        if (quickFight && !win && attackerMap.containsKey(userId)) {
            showDefenderInfo = false;
        }
        List<ViewMailBattleUser> defenders = Lists.newArrayList();
        for (PvpUser pu : defenderMap.values()) {
            ViewMailBattleUser bu = createViewMailBattleUser(pu, showDefenderInfo);
            if (bu != null)
                defenders.add(bu);
        }
        ext.defenders = defenders;
        mail.extData = ext;
        return mail;
    }

    private static ViewMailBattleUser createViewMailBattleUser(PvpUser pvpUser, boolean showSoliderInfo) {
        ViewUserSimple vus = AlliBattleService.instance.createViewUserSimple(pvpUser.getUserId());
        if (vus == null) {
            LoggerService.debug("RPCCreateCrossWarResultMail can not create ViewUserSimple!user={}", pvpUser.getUserId());
            return null;
        }
        ViewMailBattleUser vmbu = new ViewMailBattleUser();
        vmbu.user = vus;
        vmbu.powerLose = -Math.abs(WarriorConfManager.getInstance().getWarriorPower(pvpUser.getWounded()));
        vmbu.effs = pvpUser.getTechs();
        if (!pvpUser.getBattleValleyUseItem().isEmpty()) {
            vus.battlePvpItemBuffs = pvpUser.getBattleValleyUseItem();
        }
        
        if (!pvpUser.getBattleTkUseItem().isEmpty()) {
            vus.battlePvpTkItemBuffs = pvpUser.getBattleTkUseItem();
        }
        if (showSoliderInfo) {
            Map<Integer, ViewMailSolider> soliderMaps = Maps.newHashMap();
            for (Entry<Integer, Integer> ent : pvpUser.getSurvivals().entrySet()) {
                int id = ent.getKey();
                ViewMailSolider view = soliderMaps.get(id);
                if (view == null) {
                    view = new ViewMailSolider();
                    view.id = id;
                    soliderMaps.put(id, view);
                }
                view.survival += ent.getValue();
            }

            for (Entry<Integer, Integer> ent : pvpUser.getDeaths().entrySet()) {
                int id = ent.getKey();
                ViewMailSolider view = soliderMaps.get(id);
                if (view == null) {
                    view = new ViewMailSolider();
                    view.id = id;
                    soliderMaps.put(id, view);
                }
                view.death += ent.getValue();
            }

            for (Entry<Integer, Integer> ent : pvpUser.getWounded().entrySet()) {
                int id = ent.getKey();
                ViewMailSolider view = soliderMaps.get(id);
                if (view == null) {
                    view = new ViewMailSolider();
                    view.id = id;
                    soliderMaps.put(id, view);
                }
                view.injury += ent.getValue();
            }

            for (Entry<Integer, Integer> ent : pvpUser.getKills().entrySet()) {
                int id = ent.getKey();
                ViewMailSolider view = soliderMaps.get(id);
                if (view == null) {
                    view = new ViewMailSolider();
                    view.id = id;
                    soliderMaps.put(id, view);
                }
                view.kill += ent.getValue();
            }
            
            for (Entry<Integer, Integer> ent : pvpUser.getKillsPop().entrySet()) {
                int id = ent.getKey();
                ViewMailSolider view = soliderMaps.get(id);
                if (view == null) {
                    view = new ViewMailSolider();
                    view.id = id;
                    soliderMaps.put(id, view);
                }
                view.killPop += ent.getValue();
            }
            vmbu.soliders = Lists.newArrayList(soliderMaps.values());
        }

        return vmbu;
    }

}
