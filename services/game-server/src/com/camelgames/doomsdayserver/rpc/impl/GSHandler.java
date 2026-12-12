package com.camelgames.doomsdayserver.rpc.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.UnknownException;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.IconStatus;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.ManualAuditType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GeoIp;
import com.camelgames.doomsdayserver.bean.AllianceAgenda;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.ManualAuditCache;
import com.camelgames.doomsdayserver.bean.UserIcon;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.crossmine.CrossMineLocalService;
import com.camelgames.doomsdayserver.messagepack.messages.gs.RPCGSAddInvitee;
import com.camelgames.doomsdayserver.messagepack.messages.gs.RPCGSCreateNewUser;
import com.camelgames.doomsdayserver.messagepack.messages.gs.RPCGSInviteeLevelUp;
import com.camelgames.doomsdayserver.messagepack.messages.gs.RPCGSInviteePaySuccess;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGSAddAllianceBountyScore;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGSAddAllianceTreasureScore;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGSGetUserBindDevice;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmApproveIcon;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmApproveMessage;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmResetAnnouncement;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmSetTeamRacingMaxScore;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmSyncFlag;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmSyncIcon;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.RefreshCrossMineAllianceEvent;
import com.camelgames.doomsdayserver.schedule.RefreshCrossMineUserBaseEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AllianceAgendaService;
import com.camelgames.doomsdayserver.service.BindPhoneService;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.InviteService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.MessageAuditService;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UserIconService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AllianceTreasureActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;
import com.camelgames.doomsdayserver.service.teamracing.TeamRacingService;
import com.camelgames.doomsdayserver.snap.IconSnap;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.world.BadWordManager;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

@RPCAnnotation
public class GSHandler {

    @RPCMethodAnnotation(auth = false, internal = true)
    public RPCGmSetTeamRacingMaxScore.Response setTeamRacingMaxScore(RequestContext context, RPCGmSetTeamRacingMaxScore.Request request) {

        RPCGmSetTeamRacingMaxScore.Response response = new RPCGmSetTeamRacingMaxScore.Response();
        long userId = request.userId;
        if (WorldUserManager.getInstance().isLocalUser(userId)) {
            response = TeamRacingService.instance.setUserMxoScore(userId, request.score);
            return response;
        }
        response.success = false;

        response.message = " 系统错误";

        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGmSyncIcon.Response gmSyncIcon(RequestContext context, RPCGmSyncIcon.Request request) {
        List<IconSnap> iconList = JSON.parseObject(request.iconList, new TypeReference<List<IconSnap>>() {
        });
        for (IconSnap snap : iconList) {
            if (snap.getStatus() != IconStatus.ApproveSuccess.id())
                throw new UnknownException();
            UserInfo user = AccountService.instance.getUserInfo(snap.getUserId());
            UserIcon userIcon = UserIconService.instance.findUserIcon(user.getId());
            if (userIcon.isNeedApprove()) {
                sendWaittingApproveError(user.getId());
                continue;
            }

            boolean needApprove = false;
            ItemService.instance.costItemWithDefaultStrategy(user, GlobalType.itemChangeUserAvatar.id(), 0);

            userIcon.setNextUploadTime(Time.nowInt() + 2 * ((int) Time.Hour / 1000));
            needApprove = needApprove(user.getId());
            userIcon.setNeedApprove(needApprove);

            if (needApprove) {
                userIcon.setApproveIcon(snap.getId());
                Mails.sendUserIconMail(userIcon, IconStatus.WaittingApprove);
                OperateLogService.instance.recordIconLog(userIcon.getUserId(), 4, userIcon.getApproveIcon(), 0, 0);
            } else {
                userIcon.setCustomIcon(snap.getId());
                userIcon.setApproveIcon(UserIcon.NO_ICON);
                Mails.sendUserIconMail(userIcon, IconStatus.ApproveSuccess);
                OperateLogService.instance.recordIconLog(userIcon.getUserId(), 5, userIcon.getCustomIcon(), 0, 0);
            }
            UserIconService.instance.update(userIcon);

            WorldUserManager.getInstance().refreshUser(user.getId());

            CommonResponse.getUpdate(user.getId()).userInfo = ViewService.instance.createUserInfoView(user.getId());
            CommonResponse.getUpdate(user.getId()).uploadIconTime = userIcon.getNextUploadTime();
            UserIconService.instance.createIllegalIcon(user.getId(), snap.getId(),
                    ItemConfManager.getInstance().getItemLevelConf(GlobalType.itemChangeUserAvatar.id(), 0).getMojo());
            long userId = user.getId();
            if (CrossMineLocalService.instance.checkFarmCrossMineCityLevel(userId)) {
                ScheduleEventManager.instance.submit(new RefreshCrossMineUserBaseEvent(userId));
            }

        }

        RPCGmSyncIcon.Response msg = new RPCGmSyncIcon.Response();
        return msg;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGmSyncFlag.Response gmSyncFlag(RequestContext context, RPCGmSyncFlag.Request request) {
        List<IconSnap> iconList = JSON.parseObject(request.iconList, new TypeReference<List<IconSnap>>() {
        });
        for (IconSnap snap : iconList) {
            if (snap.getStatus() != IconStatus.ApproveSuccess.id())
                throw new UnknownException();
            long allianceId = snap.getUserId();
            long flag = snap.getId();
            AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
            if (alliance != null) {
                AllianceMember chiefMember = AllianceService.instance.getAllianceChief(allianceId);
                UserInfo user = AccountService.instance.getUserInfo(chiefMember.getUserId());
                if (alliance.isNeedApprove()) {
                    sendWaittingApproveError(user.getId());
                    continue;
                }

                boolean needApprove = needApprove(user.getId());
                if (needApprove) {
                    alliance.setApproveFlag(flag);
                    alliance.setNeedApprove(true);
                    alliance.setUploadUser(user.getId());
                    AllianceService.instance.update(alliance);

                    Mails.sendUploadAllianceFlagMail(alliance, user, IconStatus.WaittingApprove);
                } else {
                    alliance.setCustomFlag(flag);
                    alliance.setApproveFlag(AllianceInfo.NoCustomFlag);
                    alliance.setNeedApprove(false);
                    alliance.setUploadUser(UserInfo.NO_USER);
                    AllianceService.instance.update(alliance);

                    Mails.sendUploadAllianceFlagMail(alliance, user, IconStatus.ApproveSuccess);
                }

                WorldAllianceManager.getInstance().refreshAlliance(alliance.getId());

                RewardService.getInstance().pay(user, GlobalType.mojo.id(), GlobalConf.instance.getSetCustomFlagCost());
                CommonResponse.getUpdate(user.getId()).userInfo = ViewService.instance.createUserInfoView(user.getId());
                UserIconService.instance.createIllegalIcon(user.getId(), snap.getId(), GlobalConf.instance.getSetCustomFlagCost());
                KingdomWarService.instance.tryBroadcastWarStatus(alliance.getId());
            }
        }

        RPCGmSyncFlag.Response msg = new RPCGmSyncFlag.Response();
        return msg;
    }

    @RPCMethodAnnotation(auth = false)
    public void addInvitee(RequestContext context, RPCGSAddInvitee.Request request) {
        InviteService.instance.addInvitee(request.inviter, request.invitee, request.deviceId);
    }

    @RPCMethodAnnotation(auth = false)
    public void levelupInvitee(RequestContext context, RPCGSInviteeLevelUp.Request request) {
        InviteService.instance.levelUpInvitee(request.inviter, request.invitee, request.level);

    }

    @RPCMethodAnnotation(auth = false)
    public RPCGSGetUserBindDevice.Response getBindDevice(RequestContext context, RPCGSGetUserBindDevice.Request request) {
        return BindPhoneService.instance.getBindDeviceResponse(request.userId);
    }

    @RPCMethodAnnotation(auth = false)
    public void paySuccessInvitee(RequestContext context, RPCGSInviteePaySuccess.Request request) {
        InviteService.instance.giveInviteePaymentReward(request.inviter, request.invitee, request.mojo);
    }

    @RPCMethodAnnotation(auth = false, internal = true)
    public RPCGmApproveIcon.Response gmApproveIcon(RequestContext context, RPCGmApproveIcon.Request request) {
        Map<Long, IconStatus> map = Maps.newHashMap();
        for (long iconId : request.successList) {
            map.put(iconId, IconStatus.ApproveSuccess);
        }
        for (long iconId : request.failList) {
            map.put(iconId, IconStatus.ApproveFailed);
        }

        if (request.type == 0) { // 头像
            for (Entry<Long, IconStatus> ent : map.entrySet()) {
                UserIcon userIcon = UserIconService.instance.findUserIcon(ent.getKey());
                if (userIcon == null || !userIcon.isNeedApprove() || userIcon.getApproveIcon() == UserIcon.NO_ICON)
                    continue;
                if (ent.getValue() == IconStatus.ApproveSuccess) {
                    userIcon.setCustomIcon(userIcon.getApproveIcon());
                    OperateLogService.instance.recordIconLog(userIcon.getUserId(), 2, userIcon.getApproveIcon(), 0, 0);
                } else {
                    OperateLogService.instance.recordIconLog(userIcon.getUserId(), 3, userIcon.getApproveIcon(), 0, 0);
                }
                userIcon.setApproveIcon(UserIcon.NO_ICON);
                userIcon.setNeedApprove(false);
                UserIconService.instance.update(userIcon);

                WorldUserManager.getInstance().refreshUser(userIcon.getUserId());

                CommonResponse.getUpdate(userIcon.getUserId()).userInfo = ViewService.instance.createUserInfoView(userIcon.getUserId());
                CommonResponse.getUpdate(userIcon.getUserId()).uploadIconTime = userIcon.getNextUploadTime();

                Mails.sendUserIconMail(userIcon, ent.getValue());
                long userId = userIcon.getUserId();
                if (CrossMineLocalService.instance.checkFarmCrossMineCityLevel(userId)) {
                    ScheduleEventManager.instance.submit(new RefreshCrossMineUserBaseEvent(userId));
                }

            }
        } else if (request.type == 1) { // 旗帜
            for (Entry<Long, IconStatus> ent : map.entrySet()) {
                AllianceInfo alliance = AllianceService.instance.getAllianceInfo(ent.getKey());
                if (alliance != null && alliance.getUploadUser() != UserInfo.NO_USER && alliance.isNeedApprove()) {
                    UserInfo uploader = AccountService.instance.getUserInfo(alliance.getUploadUser());
                    if (uploader != null) {
                        long customFlag = alliance.getApproveFlag();

                        alliance.setNeedApprove(false);
                        alliance.setUploadUser(UserInfo.NO_USER);
                        alliance.setApproveFlag(AllianceInfo.NoCustomFlag);
                        if (ent.getValue() == IconStatus.ApproveSuccess) {
                            alliance.setCustomFlag(customFlag);
                        }
                        AllianceService.instance.update(alliance);

                        WorldAllianceManager.getInstance().refreshAlliance(alliance.getId());
                        CommonResponse.getUpdate(uploader.getId()).userInfo = ViewService.instance.createUserInfoView(uploader.getId());

                        Mails.sendUploadAllianceFlagMail(alliance, uploader, ent.getValue());
                    }
                    KingdomWarService.instance.tryBroadcastWarStatus(alliance.getId());
                }
            }
        }

        RPCGmApproveIcon.Response resp = new RPCGmApproveIcon.Response();
        return resp;
    }

    /**
     * 设置旗帜的玩家是camel_zh_ios,camel_cn_ios这两个渠道的，或者ip是中国的满足之一就审核
     */
    private boolean needApprove(long userId) {
        boolean needApprove = false;

        UserInfo user = AccountService.instance.getUserInfo(userId);
        if(user != null && user.getLoginChannel() != null && user.isRMBClient()) {
        	needApprove = true;
        }
        if(GSService.instance.isCNGroup(ConstantConfig.server_id)) {
        	needApprove = true;
        }

        if (!needApprove) {
            UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
            needApprove = ext != null && GeoIp.instance.isFromCountry(ext.getIp(), "CN");
        }

        return needApprove;
    }

    private void sendWaittingApproveError(long userId) {
        RPCSync.Response response = new RPCSync.Response();
        response.success = false;
        response.sid = 0;
        response.error = RPCErrorType.ErrorWaittingApprove.id();
        WorldMessageManager.instance.send(userId, response);
    }
    
    public static void approveIcon(long userId, IconStatus iconStatus, boolean needApprove) {
        UserIcon userIcon = UserIconService.instance.findUserIcon(userId);
        if (userIcon == null || (needApprove && !userIcon.isNeedApprove()) || userIcon.getApproveIcon() == UserIcon.NO_ICON)
            return;
        if (iconStatus == IconStatus.ApproveSuccess) {
            userIcon.setCustomIcon(userIcon.getApproveIcon());
            OperateLogService.instance.recordIconLog(userIcon.getUserId(), 2, userIcon.getApproveIcon(), 0, 0);
        } else {
            OperateLogService.instance.recordIconLog(userIcon.getUserId(), 3, userIcon.getApproveIcon(), 0, 0);
        }
        userIcon.setApproveIcon(UserIcon.NO_ICON);
        userIcon.setNeedApprove(false);
        UserIconService.instance.update(userIcon);

        WorldUserManager.getInstance().refreshUser(userIcon.getUserId());

        CommonResponse.getUpdate(userIcon.getUserId()).userInfo = ViewService.instance.createUserInfoView(userIcon.getUserId());
        CommonResponse.getUpdate(userIcon.getUserId()).uploadIconTime = userIcon.getNextUploadTime();
        if (CrossMineLocalService.instance.checkFarmCrossMineCityLevel(userId)) {
            ScheduleEventManager.instance.submit(new RefreshCrossMineUserBaseEvent(userId));
        }

        Mails.sendUserIconMail(userIcon, iconStatus);
    }

    public static void approveFlag(long allianceId, IconStatus iconStatus, boolean needApprove) {
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
        if (alliance != null && alliance.getUploadUser() != UserInfo.NO_USER && (needApprove && !alliance.isNeedApprove())) {
            UserInfo uploader = AccountService.instance.getUserInfo(alliance.getUploadUser());
            if (uploader != null) {
                long customFlag = alliance.getApproveFlag();

                alliance.setNeedApprove(false);
                alliance.setUploadUser(UserInfo.NO_USER);
                alliance.setApproveFlag(AllianceInfo.NoCustomFlag);
                if (iconStatus == IconStatus.ApproveSuccess) {
                    alliance.setCustomFlag(customFlag);
                }
                AllianceService.instance.update(alliance);

                WorldAllianceManager.getInstance().refreshAlliance(alliance.getId());
                CommonResponse.getUpdate(uploader.getId()).userInfo = ViewService.instance.createUserInfoView(uploader.getId());
 //               CommonResponse.getUpdate(uploader.getId()).uploadFlagTime = AllianceService.instance.getNextUploadTime(uploader.getId());

                Mails.sendUploadAllianceFlagMail(alliance, uploader, iconStatus);
            }
            KingdomWarService.instance.tryBroadcastWarStatus(alliance.getId());
        }
    }
    
    @RPCMethodAnnotation(auth = false, internal = true)
    public void gmApproveMessage(RequestContext context, RPCGmApproveMessage.Request request) {
        int auditType = request.type;
        if (auditType == ManualAuditType.Signature.id()) {
            for (long userId: request.successList) {
                approveSignature(userId, auditType);
            }
            for (long userId: request.failList) {
                vetoSignature(userId, auditType);
            }
        }
        else if (auditType == ManualAuditType.AllianceInfo.id()) {
            for (long userId: request.successList) {
                approveAllianceInfo(userId, auditType);
            }
            for (long userId: request.failList) {
                vetoAllianceInfo(userId, auditType);
            }
        }
    }
    
    private void approveSignature(long userId, int auditType) {  // 个人签名审核通过
        ManualAuditCache mac = MessageAuditService.instance.getManualAuditCacheByUserId(userId, auditType);
        if (mac == null) return;
        UserInfo user = AccountService.instance.getUserInfo(mac.getUserId());
        AccountExtService.instance.updateSignature(user, mac.getContentStr(), false);
    }
    
    private void vetoSignature(long userId, int auditType) { // 个人签名审核不通过
        ManualAuditCache mac = MessageAuditService.instance.getManualAuditCacheByUserId(userId, auditType);
        if (mac == null) return;
        Mails.sendAuditFailedMail(mac.getUserId(), MailType.AuditFailed, ManualAuditType.Signature, mac.getContentStr());
    }
    
    private void approveAllianceInfo(long userId, int auditType) { // 联盟宣言审核通过
        ManualAuditCache mac = MessageAuditService.instance.getManualAuditCacheByUserId(userId, auditType);
        if (mac == null) return;
        UserInfo user = AccountService.instance.getUserInfo(mac.getUserId());
        AllianceMember member = AllianceService.instance.getAllianceMember(mac.getAllianceId(), mac.getUserId());
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(user);
        if (member == null || allianceInfo == null) return;
        if (mac.getRequestLanguage() != 0) 
            allianceInfo.setLanguage(IdEnum.get(GameLanguage.class, mac.getRequestLanguage()));
        if (!mac.getRequestAnnoucement().isEmpty())
            allianceInfo.setAnnouncement(mac.getRequestAnnoucement());
        boolean needCostMojo = false;
        boolean needUpdateCrossMine = false;
        if (mac.getRequestName() != null && !mac.getRequestName().equals(allianceInfo.getName())) {
            String fullName = GameUtility.removeChar(mac.getRequestName());
            BadWordManager.instance.checkInvalidName(user.getId(), fullName);
            Assertion.isTrue(member.getRank() == ConstantConfig.alliance_member_rank5, RPCErrorType.ErrorDataError, "user %d rank not enough in alliance %d", user.getId(), allianceInfo.getId());
            AllianceService.instance.checkAllianceFullName(user.getId(), fullName);
            
            needCostMojo = true;
            allianceInfo.setName(fullName);
            needUpdateCrossMine = true;
            CrossKingdomWarService.instance.checkAllianceOpLimitInWarTime(user.getAllianceId());
            SpaceWarService.instance.checkAllianceOpLimitInWarTime(user.getAllianceId());
        }
        if (mac.getRequestShortName() != null && !mac.getRequestShortName().equals(allianceInfo.getShortName())) {
            String shortName = GameUtility.removeChar(mac.getRequestShortName());
            BadWordManager.instance.checkInvalidName(user.getId(), shortName);
            Assertion.isTrue(member.getRank() == ConstantConfig.alliance_member_rank5, RPCErrorType.ErrorDataError, "user %d rank not enough in alliance %d", user.getId(), allianceInfo.getId());
            AllianceService.instance.checkAllianceShortName(user.getId(), shortName);
            allianceInfo.setShortName(shortName);

            needCostMojo = true;
            needUpdateCrossMine = true;
            CrossKingdomWarService.instance.checkAllianceOpLimitInWarTime(user.getAllianceId());
            SpaceWarService.instance.checkAllianceOpLimitInWarTime(user.getAllianceId());
        }
        if (needUpdateCrossMine && CrossMineLocalService.instance.needUpdateAlliance(allianceInfo.getId())) {
            ScheduleEventManager.instance.submit(new RefreshCrossMineAllianceEvent(allianceInfo.getId()));
        }
        if (mac.getRequestNeedVerify() != false) {
            Assertion.isTrue(member.getRank() >= ConstantConfig.alliance_member_rank4, RPCErrorType.ErrorDataError, "user %d rank not enough in alliance %d", user.getId(), allianceInfo.getId());
            allianceInfo.setNeedVerify(mac.getRequestNeedVerify());
        }
        if (mac.getRequestMinPower() != 0) {
            Assertion.isTrue(member.getRank() >= ConstantConfig.alliance_member_rank4, RPCErrorType.ErrorDataError, "user %d rank not enough in alliance %d", user.getId(), allianceInfo.getId());
            allianceInfo.setMinPower(mac.getRequestMinPower());
        }
        if (mac.getRequestMinUserLevel() != 0) {
            Assertion.isTrue(member.getRank() >= ConstantConfig.alliance_member_rank4, RPCErrorType.ErrorDataError, "user %d rank not enough in alliance %d", user.getId(), allianceInfo.getId());
            allianceInfo.setMinUserLevel(mac.getRequestMinUserLevel());
        }
        if (mac.getRequestMinCityLevel() != 0) {
            Assertion.isTrue(member.getRank() >= ConstantConfig.alliance_member_rank4, RPCErrorType.ErrorDataError, "user %d rank not enough in alliance %d", user.getId(), allianceInfo.getId());
            allianceInfo.setMinCityLevel(mac.getRequestMinUserLevel());
        }
        AllianceService.instance.update(allianceInfo);

        if (needCostMojo) {
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), GlobalConf.instance.getChangeAllianceNameCost());
            Mails.sendAllianceChangeName(user.getAllianceId());
        }
        KingdomWarService.instance.tryBroadcastWarStatus(allianceInfo.getId());
    }
    
    private void vetoAllianceInfo(long userId, int auditType) { // 联盟宣言审核不通过
        ManualAuditCache mac = MessageAuditService.instance.getManualAuditCacheByUserId(userId, auditType);
        if (mac == null) return;
        Mails.sendAuditFailedMail(mac.getUserId(), MailType.AuditFailed, ManualAuditType.AllianceInfo, mac.getContentStr());
    }
    
    private void approveCreateAllianceAgenda(long userId, int auditType) { // 新建联盟日程审核通过
        ManualAuditCache mac = MessageAuditService.instance.getManualAuditCacheByUserId(userId, auditType);
        if (mac == null) return;
        AllianceMember member = AllianceService.instance.getAllianceMember(mac.getAllianceId(), mac.getUserId());
        
        AllianceAgendaService.instance.createAgenda(mac.getAllianceId(), mac.getRequestTitle(), mac.getContentStr(), mac.getRequestTime(), mac.getRequestNeedOfflineMsg(), mac.getSendTime());
        member.setLastViewAgendaTime(mac.getSendTime());
        AllianceService.instance.update(member);
        AllianceAgendaService.instance.updateAllianceLastModifyTime(mac.getAllianceId());
    }
    
    private void vetoCreateAllianceAgenda(long userId, int auditType) { // 新建联盟日程审核不通过
        ManualAuditCache mac = MessageAuditService.instance.getManualAuditCacheByUserId(userId, auditType);
        if (mac == null) return;
        Mails.sendAuditFailedMail(mac.getUserId(), MailType.AuditFailed, ManualAuditType.AllianceAgenda, mac.getContentStr());
    }
    
    private void approveUpdateAllianceAgenda(long userId, int auditType) { // 更新联盟日程审核通过
        ManualAuditCache mac = MessageAuditService.instance.getManualAuditCacheByUserId(userId, auditType);
        if (mac == null) return;
        AllianceMember member = AllianceService.instance.getAllianceMember(mac.getAllianceId(), mac.getUserId());
        AllianceAgenda agenda = AllianceAgendaService.instance.getAllianceAgenda(mac.getAllianceId(), mac.getRequestId());
        
        member.setLastViewAgendaTime(mac.getSendTime());
        AllianceService.instance.update(member);
        if (agenda != null) {
            if (!StringUtils.isEmpty(mac.getContentStr())) agenda.setContent(mac.getContentStr());
            if (!StringUtils.isEmpty(mac.getRequestTitle())) agenda.setTitle(mac.getRequestTitle());
            if (mac.getRequestTime() != 0) agenda.setExpireTime(mac.getRequestTime());
            if (mac.getRequestNeedOfflineMsg() != false) agenda.setNeedOfflineMessage(mac.getRequestNeedOfflineMsg());
            agenda.setModifyTime(mac.getSendTime());
            AllianceAgendaService.instance.update(agenda);
            AllianceAgendaService.instance.updateAllianceLastModifyTime(mac.getAllianceId());
        }
    }
    
    private void vetoUpdateAllianceAgenda(long userId, int auditType) {     // 更新联盟日程审核不通过
        ManualAuditCache mac = MessageAuditService.instance.getManualAuditCacheByUserId(userId, auditType);
        if (mac == null) return;
        Mails.sendAuditFailedMail(mac.getUserId(), MailType.AuditFailed, ManualAuditType.AllianceAgenda, mac.getContentStr());
    }
    
    @RPCMethodAnnotation(auth = false, internal = true)
    public RPCGSAddAllianceTreasureScore.Response setAlliancceTreausreScore(RequestContext context, RPCGSAddAllianceTreasureScore.Request request) {
        RPCGSAddAllianceTreasureScore.Response response = new RPCGSAddAllianceTreasureScore.Response();
        if (request.userId == null || request.addScore == null) {
            response.success = false;
            response.message = "出错了，userId或积分字段为空";
            return response;
        }
        if (request.userId == 0 || request.addScore <= 0) {
            response.success = false;
            response.message = "出错了，userId等于0或积分小于等于0";
            return response;
        }
        String result = AllianceTreasureActivityManager.instance.testUserAddMojo(request.userId, request.addScore);
        if (result.compareTo("succeed") == 0) {
            response.success = true;
            response.message = "增加积分成功";
        }
        else {
            response.success = false;
            response.message = result;
        }
        return response;
    }
    
    @RPCMethodAnnotation(auth = false, internal = true)
    public RPCGSAddAllianceBountyScore.Response addAllianceBountyScore(RequestContext context, RPCGSAddAllianceBountyScore.Request request) {
        RPCGSAddAllianceBountyScore.Response response = new RPCGSAddAllianceBountyScore.Response();
        if (request.userId == null || request.addScore == null) {
            response.success = false;
            response.message = "出错了，userId或积分字段为空";
            return response;
        }
        if (request.userId == 0 || request.addScore <= 0) {
            response.success = false;
            response.message = "出错了，userId等于0或积分小于等于0";
            return response;
        }
        String result = AllianceBountyActivityManager.instance.gmtAddScore(request.userId, request.addScore);
        if (result.compareTo("succeed") == 0) {
            response.success = true;
            response.message = "增加积分成功";
        }
        else {
            response.success = false;
            response.message = result;
        }
        return response;
    }
    
    
    @RPCMethodAnnotation(auth = false)
    public RPCGmResetAnnouncement.Response gmResetAnnouncement(RequestContext context, RPCGmResetAnnouncement.Request request) {
        if (request.allianceId > 0) {
            AllianceInfo alli = AllianceService.instance.getAllianceInfo(request.allianceId);
            if (alli != null && alli.isLocalAlliance()) {
                int nextTime = request.hour == 0 ? 0 : (int) ((Time.nowLong() + Time.Hour * request.hour) / Time.Second);
                alli.setAnnouncement("");
                alli.setAnnouncementNextTime(nextTime);
                AllianceService.instance.update(alli);

                Set<Long> userIds = AllianceService.instance.getAllianceMemberIdList(alli.getId());
                for (long userId : userIds) {
                    CommonResponse.getUpdate(userId).announcementNextTime = alli.getAnnouncementNextTime();
                }
            }
        }
        RPCGmResetAnnouncement.Response resp = new RPCGmResetAnnouncement.Response();
        return resp;
    }
    
    @RPCMethodAnnotation(auth = false)
    public RPCGSCreateNewUser.Response gsCreateNewUser(RequestContext context, RPCGSCreateNewUser.Request request) {
        List<Integer> lastCreateTimes = Lists.newArrayList();
        List<Long> ids = AccountService.instance.searchUserByDeviceId(request.device_id);
        for (long userId : ids) {
            UserInfo uInfo = AccountService.instance.getUserInfo(userId);
            lastCreateTimes.add(uInfo.getCreateTime());
        }
        RPCGSCreateNewUser.Response resp = new RPCGSCreateNewUser.Response();
        resp.createTimeList = lastCreateTimes;
        return resp;
    }
}
