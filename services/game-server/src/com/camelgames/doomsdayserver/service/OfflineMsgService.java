package com.camelgames.doomsdayserver.service;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.bean.OfflineMsg;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserSwitch;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.OfflineConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewNotice;
import com.camelgames.doomsdayserver.spacewar.SpaceWarOfflineMessageManager;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;

import java.text.MessageFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class OfflineMsgService {

    public static OfflineMsgService instance;

    protected GameStorageManager storageManager;

    public OfflineMsgService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(OfflineMsg noticeInfo) {
        this.storageManager.create(noticeInfo);
    }

    public void update(OfflineMsg noticeInfo) {
        this.storageManager.update(noticeInfo);
    }

    public void delete(OfflineMsg noticeInfo) {
        this.storageManager.delete(noticeInfo);
    }

    public List<OfflineMsg> findByUserId(long userId) {
        return this.storageManager.query(OfflineMsg.class, userId);
    }

    public OfflineMsg findById(long userId, long id) {
        return this.storageManager.get(OfflineMsg.class, userId, id);
    }

    public void checkAndDelete(long userId) {
        UserSwitch userSwitch = UserSwitchService.instance.findByUserId(userId);
        if (userSwitch != null) {
            long lastId = userSwitch.getLast();
            List<OfflineMsg> noticeInfo = OfflineMsgService.instance.findByUserId(userId);
            for (OfflineMsg temp : noticeInfo) {
                if (temp.getId() <= lastId)
                    OfflineMsgService.instance.delete(temp);
            }
        }
    }

    public ViewNotice toViewNotice(UserSwitch userSwitch, OfflineMsg noticeInfo) {
        ViewNotice view = null;
        if (NoticeType.isSystemNoticeType((int) noticeInfo.getNoticeId())) {
            view = new ViewNotice();
            view.id = (int) noticeInfo.getNoticeId();
            view.title = noticeInfo.getTitle1();
            view.content = noticeInfo.getContent1();
            view.isSlient = false;

        } else {
            UserInfo user = AccountService.instance.getUserInfo(userSwitch.getUserId());

            OfflineConf conf = ConfigManager.getInstance().getOfflineTextConfMap().get(noticeInfo.getNoticeId());
            if (conf != null) {
                boolean canPush = userSwitch.isOpen(conf.getCategory());
                if (canPush) {
                    view = new ViewNotice();
                    view.id = conf.getCategory();
                    view.title = new MessageFormat(conf.getTitle().getText(user.getLanguage())).format(noticeInfo.getTitle());
                    view.content = "(" + user.getName() + ")" + new MessageFormat(conf.getContent().getText(user.getLanguage())).format(noticeInfo.getContent());
                    view.isSlient = !UserSwitchService.instance.isOpenPushSound(userSwitch.getUserId(), IdEnum.get(NoticeType.class, (int) noticeInfo.getNoticeId()));
                }
            }
        }
        return view;
    }

    public void recordMessage(long userId, NoticeType noticeType, Number param) {
        try {
            if (!WorldUserManager.getInstance().isLocalUser(userId) && !WorldUserManager.getInstance().exists(userId)) {
                /*
                 * WorldUserManager载入的时候，只允许两种情况出现
                 * 1. WorldUser是本服
                 * 2. 类似时空这种跳服过来的用户
                 * 如果不加这个判断，那么可能会把某些其他服的WorldUser通过下面的getUserRead引入
                 */
                return;
            }
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
            if (worldUser == null || worldUser.isDestroyIos())
                return;
            if (!worldUser.isLocalUser()) {
                switch (noticeType) {
                case BeSpyed:
                case PeaceShieldExpired:
                case PeaceShieldWillExpire:
                case AttackBegin:
                case AttackEnd:
                case AttackFarmBegin:
                case AttackFarmEnd:
                case AttackAlliBuildBegin:
                case AttackAlliBuildEnd:
                    SpaceWarOfflineMessageManager.instance.addOfflineMessage(userId, noticeType, param);
                    return;
                }
            }
            if (isOnline(worldUser,noticeType)){
                return;
            }
            UserInfo user = AccountService.instance.getUserInfo(userId);
            if (user == null){
                return;
            }
            if (!UserSwitchService.instance.isOpen(userId, noticeType)){
                return;
            }

            OfflineMsg noticeInfo = new OfflineMsg();
            noticeInfo.setUserId(userId);
            noticeInfo.setNoticeId(noticeType.id());
            switch (noticeType) {
            case TechQueueFinish: {
                String content = ConfigManager.getInstance().getOfflineWordConfMap().get(param.longValue()).getText(worldUser.getLanguage());
                noticeInfo.setContent1(content);
            }
                break;
            case FinishNormalQueue: {
                noticeInfo.setContent1(worldUser.getName());

                String content = ConfigManager.getInstance().getOfflineWordConfMap().get(param.longValue()).getText(worldUser.getLanguage());
                noticeInfo.setContent2(content);
            }
                break;
            case SpyTroopReturnCity:
            case FarmTroopReturnCity:
            case FinishRecurit:
            case AttackReturn: {
                noticeInfo.setContent1(worldUser.getName());
            }
                break;
            case PeaceShieldWillExpire: {
                noticeInfo.setContent1(Integer.toString(param.intValue()));
            }
                break;
            case LWStart:
            case RWStart:
            case SWPreFight: {
                noticeInfo.setContent1(param.intValue() + "");
            }
                break;
            case PeaceShieldExpired:
            case BeSpyed:
            case AttackBegin:
            case AttackEnd:
            case AttackFarmBegin:
            case AttackFarmEnd:
            case AttackAlliBuildBegin:
            case AttackAlliBuildEnd:
            case AllianceBossOpen:
            case AlliBattleReminder:
            case AlliRaidReminder:
            case AlliVsOpen:
            case CkWarStart:
            case STWarStart:
            case KWWarStart:
            case SuperCarnivalWarStart:
            case UserStaminaFull:
            case RedPackageSend:
            case FogWillExpire:
            case FogExpired:
            case FoodProductionAddWillExpire:
            case IronProductionAddWillExpire:
            case StoneProductionAddWillExpire:
            case WoodProductionAddWillExpire:
            case FarmSpeedWillExpire:
            case SeashopRefresh:
            case StartRallyRuins:
            case Coach:
            case AlliVoteBegin:
            case AlliVoteWillEnd:
            case WarriorUpgrade:
                
            case WarriorTreatment:
//            case RecruitingHeroes:
            case OpenWorld:
            case OpenWorldMission:
            case DefenseTower:
            case CarFactory:
            case AllianceAgenda:
            case ComebackPush:
            case InCityWar:
            case ZombiePetExploreFinish:
            case MarchSpeedPackageSend:
            case ComebackRewardPush:
            case autoSMOffLineNotice:
                break;
            default:
                return;
            }
            if (PushNotificationService.instance.canPush(user)) {
                PushNotificationService.instance.pushNotification(user, noticeInfo, UserSwitchService.instance.isOpenPushSound(userId, noticeType));
            } else {
                this.create(noticeInfo);
            }
        } catch (Exception exp) {
            LoggerService.debug(exp.getMessage());
        }
    }

    public void recordMessage(long userId, NoticeType noticeType, int serverId, String allianceName) {
        try {
            if (!WorldUserManager.getInstance().exists(userId))
                return;
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
            UserInfo user = AccountService.instance.getUserInfo(userId);
            if (user == null || worldUser == null || worldUser.isDestroyIos())
                return;
            
            if(isOnline(worldUser, noticeType)){
                return;
            }

            if (!UserSwitchService.instance.isOpen(userId, noticeType))
                return;

            OfflineMsg noticeInfo = new OfflineMsg();
            noticeInfo.setUserId(userId);
            noticeInfo.setNoticeId(noticeType.id());
            if (noticeType == NoticeType.AlliBattleReminder) {
                noticeInfo.setContent1("(#" + serverId + ")" + allianceName);
            } else if (noticeType == NoticeType.AlliBattleReminder15) {
                noticeInfo.setContent1("(#" + serverId + ")");
                noticeInfo.setContent2("" + allianceName);
            } else if (noticeType == NoticeType.CKWarWin) {
                noticeInfo.setContent1("(#" + serverId + ")");
            } else if (noticeType == NoticeType.CKWarDeclare) {
                noticeInfo.setContent1("(#" + serverId + ")");
            } else {
                return;
            }
            if (PushNotificationService.instance.canPush(user)) {
                PushNotificationService.instance.pushNotification(user, noticeInfo, UserSwitchService.instance.isOpenPushSound(userId, noticeType));
            } else {
                this.create(noticeInfo);
            }
        } catch (Exception exp) {
            LoggerService.debug(exp.getMessage());
        }
    }
    
    public void recordCrossMineMessage(long userId, NoticeType type, String attacker) {
        List<NoticeType> types = Lists.newArrayList(NoticeType.crossMineOccupy, NoticeType.crossMineRobed);
        if (!types.contains(type))
            return;
        try {
            if (!WorldUserManager.getInstance().exists(userId))
                return;
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
            UserInfo user = AccountService.instance.getUserInfo(userId);
            if (user == null || worldUser == null)
                return;
            if(isOnline(worldUser, type)){
                return;
            }

            if (!UserSwitchService.instance.isOpen(userId, type))
                return;

            OfflineMsg noticeInfo = new OfflineMsg();
            noticeInfo.setUserId(userId);
            noticeInfo.setNoticeId(type.id());
            noticeInfo.setContent1(attacker);
            if (PushNotificationService.instance.canPush(user)) {
                PushNotificationService.instance.pushNotification(user, noticeInfo, UserSwitchService.instance.isOpenPushSound(userId, type));
            } else {
                this.create(noticeInfo);
            }
        } catch (Exception exp) {
            LoggerService.debug(exp.getMessage());
        }
    }

    public void recordMessage(long userId, NoticeType type, String senderName, String msg) {
        List<NoticeType> types = Lists.newArrayList(NoticeType.AlliBattleAppointment, NoticeType.AlliancePrivateMsg);
        if (!types.contains(type))
            return;
        try {
            if (!WorldUserManager.getInstance().exists(userId))
                return;
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
            UserInfo user = AccountService.instance.getUserInfo(userId);
            if (user == null || worldUser == null || worldUser.isDestroyIos())
                return;
            if(isOnline(worldUser, type)){
                return;
            }

            if (!UserSwitchService.instance.isOpen(userId, type))
                return;

            OfflineMsg noticeInfo = new OfflineMsg();
            noticeInfo.setUserId(userId);
            noticeInfo.setNoticeId(type.id());
            noticeInfo.setContent1(senderName);
            noticeInfo.setContent2(msg);
            if (PushNotificationService.instance.canPush(user)) {
                PushNotificationService.instance.pushNotification(user, noticeInfo, UserSwitchService.instance.isOpenPushSound(userId, NoticeType.AlliancePrivateMsg));
            } else {
                this.create(noticeInfo);
            }
        } catch (Exception exp) {
            LoggerService.debug(exp.getMessage());
        }
    }

    public void recordSystemMessage(UserInfo user, NoticeType noticeType, String title, String content) {
        try {
            if(StringUtils.isEmpty(title) || StringUtils.isEmpty(content)){
                return;
            }

            if (PushNotificationService.instance.canPush(user)) {
                PushNotificationService.instance.pushNotification(user, title, content, true, noticeType);
            } else {
                OfflineMsg noticeInfo = new OfflineMsg();
                noticeInfo.setUserId(user.getId());
                noticeInfo.setNoticeId(noticeType.id());
                noticeInfo.setTitle1(title);
                noticeInfo.setContent1(content);
                this.create(noticeInfo);
}
        } catch (Exception exp) {
            LoggerService.debug(exp.getMessage());
        }
    }

    public void recordAttackBeginMsg(MapNode targetNode, Map<Integer, Integer> soldiers) {
        int solidersPower = WarriorConfManager.getInstance().getWarriorPower(soldiers);
        if (targetNode.isResourceNode()) {
            for (long userId : targetNode.getDefendTroops().values()) {
                long min = AccountExtService.instance.getMinTowerPower(userId);
                if (min < solidersPower) {
                    OfflineMsgService.instance.recordMessage(userId, NoticeType.AttackFarmBegin, 0);
                }
            }
        } else if (targetNode.isCity()) {
            long min = AccountExtService.instance.getMinTowerPower(targetNode.getUserId());
            if (min < solidersPower) {
                OfflineMsgService.instance.recordMessage(targetNode.getUserId(), NoticeType.AttackBegin, targetNode.getTypeId());
            }
        } 
        else if (targetNode.isAllianceNode() && targetNode.getUserId() > 0) {
            List<Long> allUser = Lists.newArrayList(targetNode.getDefendTroops().values());
            for (long uid : allUser) {
                long min = AccountExtService.instance.getMinAlliTowerPower(uid);
                if (min < solidersPower) {
                    OfflineMsgService.instance.recordMessage(uid, NoticeType.AttackAlliBuildBegin, targetNode.getTypeId());
                }
            }
        }
    }

    public void recordAttackEndMsg(MapNode mapNode, Set<Long> defenders) {
        NoticeType t = NoticeType.AttackEnd;
        if (mapNode.isAllianceNode()) {
            t = NoticeType.AttackAlliBuildEnd;
        } else if (mapNode.isResourceNode()) {
            t = NoticeType.AttackFarmEnd;
        }
        for (long defenderId : defenders) {
            if (mapNode.isCity() || mapNode.isResourceNode()) {
                Map<Long, Long> troops = Maps.newHashMap();
                troops.putAll(mapNode.getRallyingTroops());
                troops.putAll(mapNode.getMarchingTroops());
                Map<Integer, Integer> soldiers = Maps.newHashMap();
                long allAttackerPower = 0L;
                for (Map.Entry<Long, Long> troop : troops.entrySet()) {
                    TroopInfo troopInfo = TroopService.instance.getTroopInfo(troop.getValue(), troop.getKey());
                    if (troopInfo == null) {
                        continue;
                    }
                    allAttackerPower += troopInfo.getPreSoldierPower();
                }
                int noticePowerLimit = UserSwitchService.instance.getUserSwitchValWithOpen(defenderId, GlobalType.switchTroopAndBattle2.id());
                if (allAttackerPower < noticePowerLimit) {
                    continue;
                }
            }
            OfflineMsgService.instance.recordMessage(defenderId, t, 0);
        }
    }
    
    public boolean isOnline(WorldUser worldUser, NoticeType noticeType) {
        List<NoticeType> battleNotices = Lists.newArrayList(NoticeType.BeSpyed, NoticeType.PeaceShieldExpired, NoticeType.PeaceShieldWillExpire, NoticeType.AttackBegin, NoticeType.AttackEnd,
                NoticeType.AttackFarmBegin, NoticeType.AttackFarmEnd, NoticeType.AttackAlliBuildBegin, NoticeType.AttackAlliBuildEnd, NoticeType.autoSMOffLineNotice);
        return battleNotices.contains(noticeType) ? Time.nowInt() - worldUser.getLastSyncTime() < 60 : worldUser.isOnline();
    }
}
