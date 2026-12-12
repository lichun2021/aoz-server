package com.camelgames.valleywarserver.service.threekingdom;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.bean.mail.PvpMail;
import com.camelgames.doomsdayserver.bean.mail.PvpUser;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKSyncBattleMail;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWMailPvp;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAlliInfo;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomUserInfo;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;
import com.camelgames.valleywarserver.GameStorageManager;
import com.camelgames.valleywarserver.world.WorldMessage;
import com.camelgames.valleywarserver.world.WorldMessageManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public class ThreeKingdomMailService {

    public static ThreeKingdomMailService instance;

    protected GameStorageManager storageManager;

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public ThreeKingdomMailService() {
        instance = this;
    }

    public void createMail(MailBasic mail) {
        this.storageManager.create(mail);
    }

    public PvpMail sendPvpMail(List<Long> userIds, int nodeId, long warId, boolean isQuickFight, boolean isAtkWin, BattleReport battleReport, Map<Long, PvpUser> attackerMap,
            Map<Long, PvpUser> defenderMap, int mailScore, int nodeScore) {
        Map<Integer, List<ViewLWMailPvp>> multimap = Maps.newHashMap();
        PvpMail resultMail = null;
        for (long userId : userIds) {
            ThreeKingdomUserInfo userInfo = ThreeKingdomCenterService.instance.findUser(userId);
            if (userInfo == null) {
                continue;
            }
            PvpMail mail = new PvpMail();
            mail.setTkWarId(warId);
            fillCommonData(mail, userId, MailType.Pvp);
            mail.setPlayBackId(battleReport == null ? BattleReport.NO_REPORT : battleReport.getRealId());
            mail.setLocAllianceId(AllianceInfo.NO_ALLIANCE);
            if (defenderMap.size() == 0) {
                mail.setLocGid(GlobalType.mapValleyEmpty.id());
            } else {
                mail.setLocGid(GlobalType.mapValleyBase.id());
            }
            mail.setLocUser(userIds.size() > 1 ? userIds.get(1) : 0);
            mail.setServerId(ConstantConfig.server_id);
            mail.setLocX(nodeId);
            mail.setLocY(nodeScore);

            if (mail.getLocUser() > UserInfo.ADMIN_USER) {
                PvpUser locPvpUser = new PvpUser();
                ThreeKingdomUserInfo locyUser = ThreeKingdomCenterService.instance.findUser(mail.getLocUser());
                locPvpUser.setUserId(locyUser.getId());
                locPvpUser.setUserName(locyUser.getName());
                locPvpUser.setUserCusIcon(locyUser.getCustomIcon());
                locPvpUser.setUserSysIcon(locyUser.getSystemIcon());
                locPvpUser.setIconBox(locyUser.getIconBox());

                if (locyUser.hasAlliance()) {
                    ThreeKingdomAlliInfo worldAlli = ThreeKingdomCenterService.instance.findAlli(locyUser.getAllianceId());
                    if (worldAlli != null) {
                        locPvpUser.setAllianceId(worldAlli.getId());
                        locPvpUser.setAllianceFullName(worldAlli.getName());
                        locPvpUser.setAllianceShortName(worldAlli.getShortName());
                        locPvpUser.setAllianceFlag(worldAlli.getAllianceCustomFlagStr());
                    }
                }
                mail.setLocPvpUser(locPvpUser);

            }

            // 设置进攻方是否胜利
            mail.setWin(isAtkWin);
            // 设置进攻方, 防守方 PvpUser信息
            mail.setAttackers(attackerMap);
            mail.setDefenders(defenderMap);
            mail.setQuickFight(isQuickFight);
            mail.setPetXp(mailScore);
            this.createMail(mail);
            
            resultMail = mail;

            List<ViewLWMailPvp> list = multimap.get(userInfo.getServerId());
            if (list == null) {
                list = Lists.newArrayList();
                multimap.put(userInfo.getServerId(), list);
            }
            list.add(PvpMail.toLW(mail));
        }

        for (int serverId : multimap.keySet()) {
            RPCTKSyncBattleMail.Response resp = new RPCTKSyncBattleMail.Response();
            if (battleReport != null) {
                resp.battleId = battleReport.getId();
                resp.nodeId = nodeId;
                resp.finishTime = battleReport.getEndTime();
                resp.startTime = battleReport.getStartTime();
                try {
                    resp.battleData = MyMessagePack.getInstance().read(battleReport.getData(), BattleData.class);
                } catch (IOException e) {
                    throw RPCExceptions.error(RPCErrorType.ErrorBattleRecordExpired);
                }
            } else {
                resp.battleId = warId;
                resp.nodeId = nodeId;
                resp.finishTime = Time.nowInt();
                resp.startTime = Time.nowInt();
            }

            resp.type = 1;
            resp.success = true;
            resp.nodeScore = nodeScore;

            Collection<ViewLWMailPvp> co = multimap.get(serverId);
            for (ViewLWMailPvp mail : co) {
                resp.pvps.add(mail);
                resp.userId = mail.userId;
            }
            WorldMessage message = new WorldMessage(serverId, resp);
            WorldMessageManager.instance.send(message);
        }
        
        return resultMail;
    }

    private void fillCommonData(MailBasic mail, long userId, MailType mailType) {
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(mailType);
    }

}
