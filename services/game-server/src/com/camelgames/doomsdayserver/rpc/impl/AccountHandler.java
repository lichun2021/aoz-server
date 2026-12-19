package com.camelgames.doomsdayserver.rpc.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.camelgames.Assertion;
import com.camelgames.ChannelUtil;
import com.camelgames.Constants;
import com.camelgames.IdEnum;
import com.camelgames.VerificationCodeConstants;
import com.camelgames.doomsdayserver.CreateNewUserManager;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.BanChatType;
import com.camelgames.doomsdayserver.GameEnums.DestroyIosState;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.StageTaskType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GeoIp;
import com.camelgames.doomsdayserver.ServerEnums.CityMoveType;
import com.camelgames.doomsdayserver.ServerEnums.DailyTaskType;
import com.camelgames.doomsdayserver.ServerEnums.ReportType;
import com.camelgames.doomsdayserver.ServerEnums.ReviewPopType;
import com.camelgames.doomsdayserver.bean.BanUser;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.ClientError;
import com.camelgames.doomsdayserver.bean.ClientErrorNew;
import com.camelgames.doomsdayserver.bean.CodeDevice;
import com.camelgames.doomsdayserver.bean.GlobalBanUser;
import com.camelgames.doomsdayserver.bean.OfflineMsg;
import com.camelgames.doomsdayserver.bean.OnlineReward;
import com.camelgames.doomsdayserver.bean.ReportInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.TutorialInfo;
import com.camelgames.doomsdayserver.bean.UserAchieve;
import com.camelgames.doomsdayserver.bean.UserAppsFlyerConversionData;
import com.camelgames.doomsdayserver.bean.UserBindIDCard;
import com.camelgames.doomsdayserver.bean.UserBindPhone;
import com.camelgames.doomsdayserver.bean.UserDailyTask;
import com.camelgames.doomsdayserver.bean.UserDailyTaskLog;
import com.camelgames.doomsdayserver.bean.UserIcon;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.UserInvitee;
import com.camelgames.doomsdayserver.bean.UserOpenFunction;
import com.camelgames.doomsdayserver.bean.UserOsArchLog;
import com.camelgames.doomsdayserver.bean.UserPushCallback;
import com.camelgames.doomsdayserver.bean.UserPushCallbackLog;
import com.camelgames.doomsdayserver.bean.UserRetentionInfo;
import com.camelgames.doomsdayserver.bean.UserReviewPop;
import com.camelgames.doomsdayserver.bean.UserSwitch;
import com.camelgames.doomsdayserver.bean.UserTag;
import com.camelgames.doomsdayserver.bean.UserTech;
import com.camelgames.doomsdayserver.bean.UserWorldMission;
import com.camelgames.doomsdayserver.bean.activity.ActivityState;
import com.camelgames.doomsdayserver.bean.activity.cycle.CycleGroupRankActivityConf;
import com.camelgames.doomsdayserver.bean.activity.cycle.SubActivityConf;
import com.camelgames.doomsdayserver.bean.oplog.OperationDailyTaskRewardLog;
import com.camelgames.doomsdayserver.bean.safecode.UserLoginCodeErr;
import com.camelgames.doomsdayserver.bean.safecode.UserSafeCode;
import com.camelgames.doomsdayserver.configs.AchieveConf;
import com.camelgames.doomsdayserver.configs.ComebackGameRewardConf;
import com.camelgames.doomsdayserver.configs.CommonPopPanelActivityConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.DailyTaskScoreConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.OnlineRewardConf;
import com.camelgames.doomsdayserver.configs.WorldMissionConf;
import com.camelgames.doomsdayserver.configs.WorldStageConf;
import com.camelgames.doomsdayserver.configs.safecode.SafeCodeConf;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.TypeCount;
import com.camelgames.doomsdayserver.messagepack.messages.gs.RPCGSCreateNewUser;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCCheckCode;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGSGetUserBindDevice;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCTransferServer;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAgreeUserTerm;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAppsFlyerConversionData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBanUser;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBindChannel;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBindChannelPC;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBindPhone;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCheckCaptcha;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCheckSignature;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCommPanelInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCommitClientError;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCommitClientErrorNew;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCConfirmGdpr;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCreateNewUser;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDeleteUserTag;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDoAssistantOp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCFindNodeInTutorial;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGSDestroyIos;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetActivityRankInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetBanUserList;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetCaptcha;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetChAuthKey;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetChAuthKeyPC;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetComebackReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetDailyTask;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetIconBox;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetInviteList;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetLoginReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetNoticeMsg;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetPhoneVerificationCode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetRecommendServer;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCIdCardBindToGSSvr;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCLogin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCModBanChat;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPackageGiftPop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPopPanelRecTimes;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPopPanelRecTimes.Response;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryAchieve;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryComebackReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRecordTutorial;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRefreshNormalUserToken;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRelogin;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRemoveBadWords;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRemoveIconBoxTip;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCReport;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRewardDailyTask;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRewardWorldMission;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRewardWorldStage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSearchUser;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSetAutoTranslateLanguage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSetFinishAllianceMoveCity;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSetIcon;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSetIconBox;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSetMinAlliTowerPower;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSetMinTowerPower;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSetName;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSetOpenFunctionStep;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSetReviewPopType;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSetTutorial;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSetTutorialList;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSetUserLanguage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSetUserSwitch;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSetUserSwitchValue;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSetUserTag;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCShareLink;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSync;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTakeLoginReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUnBindChannel;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateAccount;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateApnToken;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateBanSim;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateGcmToken;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateGeTuiToken;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateHideWar;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateHuaWeiToken;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateIDFA;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateOsArch;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateServerAuthChannels;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateUserAnonymousSendGift;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateUserInfoExt;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpgradeUserTech;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUraniumcardPopup;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUseGiftPackageCode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUseSkill;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUserIdCardCheck;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUserLoginUrl;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUserShorterInviteUrl;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCVNAuthBind;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCVNVerify;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWearAchieve;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.safecode.RPCDoSafeCodeOp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAchieve;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCommonPopPanel;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewIconBox;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLoginReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewNotice;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUser;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUserTag;
import com.camelgames.doomsdayserver.messagepack.messages.view.safecode.ViewSafeCodeText;
import com.camelgames.doomsdayserver.platformbind.channel.PlatformBindChannel;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.getui.UpdatePushGeTuiTokenEvent;
import com.camelgames.doomsdayserver.schedule.huawei.UpdatePushHuaWeiTokenEvent;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.AntiBotCaptchaService;
import com.camelgames.doomsdayserver.service.BanService;
import com.camelgames.doomsdayserver.service.BindPhoneService;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.CheckCodeService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.CommonPopPanelActivityService;
import com.camelgames.doomsdayserver.service.FadeCardService;
import com.camelgames.doomsdayserver.service.FunctionForbiddenManager;
import com.camelgames.doomsdayserver.service.GMService;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.InviteService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.MainCityBPActivityService;
import com.camelgames.doomsdayserver.service.MessageAuditService;
import com.camelgames.doomsdayserver.service.OfflineMsgService;
import com.camelgames.doomsdayserver.service.OfflineUserDetectService;
import com.camelgames.doomsdayserver.service.OfflineUserDetectServiceV2;
import com.camelgames.doomsdayserver.service.OnlineRewardService;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.doomsdayserver.service.PaymentService;
import com.camelgames.doomsdayserver.service.PopPanelActivityService;
import com.camelgames.doomsdayserver.service.PopPanelSuitActivityService;
import com.camelgames.doomsdayserver.service.PushNotificationService;
import com.camelgames.doomsdayserver.service.ReportService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.SSOService;
import com.camelgames.doomsdayserver.service.SurpriseBoxService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.SystemPushNotificationService;
import com.camelgames.doomsdayserver.service.TutorialService;
import com.camelgames.doomsdayserver.service.UserAchieveService;
import com.camelgames.doomsdayserver.service.UserBindIDCardService;
import com.camelgames.doomsdayserver.service.UserDailyTaskService;
import com.camelgames.doomsdayserver.service.UserDataService;
import com.camelgames.doomsdayserver.service.UserIconService;
import com.camelgames.doomsdayserver.service.UserMarketDataService;
import com.camelgames.doomsdayserver.service.UserReviewPopService;
import com.camelgames.doomsdayserver.service.UserStageTaskService;
import com.camelgames.doomsdayserver.service.UserStatisticService;
import com.camelgames.doomsdayserver.service.UserSwitchService;
import com.camelgames.doomsdayserver.service.UserTagService;
import com.camelgames.doomsdayserver.service.UserTaskService;
import com.camelgames.doomsdayserver.service.UserTechService;
import com.camelgames.doomsdayserver.service.UserTermDataManager;
import com.camelgames.doomsdayserver.service.ValveManager;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.WelfareUserDeviceManager;
import com.camelgames.doomsdayserver.service.WorldStageService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.CommonPopPanelActivityManager;
import com.camelgames.doomsdayserver.service.activity.cycle.CycleGroupRankActManager;
import com.camelgames.doomsdayserver.service.activity.cycle.rankborad.CycleRankBoardService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.newminigame.UserNewMiniGameService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.safecode.UserSafeCodeService;
import com.camelgames.doomsdayserver.service.skills.SkillService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.BadWordManager;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldMission;
import com.camelgames.doomsdayserver.world.WorldStage;
import com.camelgames.doomsdayserver.world.WorldStageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.internalrpc.RPCSSOCreateNewUser;
import com.camelgames.messages.internalrpc.RPCSSOGetAuthKey;
import com.camelgames.messages.internalrpc.RPCSSOGetRecommendServer;
import com.camelgames.messages.internalrpc.RPCSSOGetUserInfo;
import com.camelgames.messages.internalrpc.RPCSSOVNAuth;
import com.camelgames.messages.internalrpc.RPCSSOVNAuthCreate;
import com.camelgames.messages.internalrpc.RPCSSOVNVerify;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.messages.view.ViewWhiteList;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

@RPCAnnotation
public class AccountHandler {
    @RPCMethodAnnotation(auth = false)
    public RPCLogin.Response login(RequestContext context, RPCLogin.Request request) {
        if (StringUtils.isEmpty(request.authKey)) {
            throw RPCExceptions.unknow();
        }
        request.authKey = GameUtility.filterSqlComment(request.authKey);
        request.channel = GameUtility.filterSqlComment(request.channel);
        request.countryCode = GameUtility.filterSqlComment(request.countryCode);
        request.deviceId = GameUtility.filterSqlComment(request.deviceId);
        request.deviceModel = GameUtility.filterSqlComment(request.deviceModel);
        Map<String, Object> statusMap = Maps.newHashMap();
        AtomicBoolean newUser = new AtomicBoolean(false);
        UserInfo userInfo = SSOService.instance.authenticate(request, context.getIp(), request.deviceId, newUser, statusMap,
                request.appName != null && request.appName.indexOf("@@") != -1);
        if (newUser.get() == true) {
            MainCityBPActivityService.instance.createNewUser(userInfo);
        }
        RPCLogin.Response response = login(context, request, userInfo, statusMap);
        if (newUser.get() == true) {
            UserInfoExt newExt = AccountExtService.instance.findUserInfoExt(userInfo.getId());
            int tutIdx = (newExt != null) ? newExt.getTutorialIndex() : 0;
            // TLOZ/TLOZHERO (6/10) plays movie_tlous.mp4 inside TLOUS_OpenCG directly, skipping legacy 1.3.673 MovieCG
            response.openingCG = (tutIdx == 6 || tutIdx == 10) ? false : SystemConfigService.instance.isOpeningCG();
        } else {
            response.openingCG = false;
        }
        if (ChannelUtil.isVNChannel(request.channel) || ChannelUtil.isDevChannle(request.channel)) {
            RPCSSOVNAuth.Request vnAURequest = new RPCSSOVNAuth.Request();
            vnAURequest.authKey = request.authKey;
            RPCSSOVNAuth.Response resp = SSOService.instance.callSSO(vnAURequest, RPCSSOVNAuth.Response.class);
            response.vnAuthName = resp.authName;
            response.vnVerify = resp.verify;
        }
        
        return response;
    }

    //    public static void check2019nCov(UserInfo user) {
    //        long now = Time.nowLong();
    //        if (now >= 1585929600000L && now <= 1586016000000L) {
    //            if (user.isCNClient() || "CN".equalsIgnoreCase(user.getCountryCode()) || "HK".equalsIgnoreCase(user.getCountryCode())
    //                    || "CN".equalsIgnoreCase(user.getIpCountry()) || "HK".equalsIgnoreCase(user.getIpCountry())) {
    //                throw RPCExceptions.error(RPCErrorType.ErrorCloseServer);
    //            }
    //        }
    //    }

    public static RPCLogin.Response login(RequestContext context, RPCLogin.Request request, UserInfo userInfo, Map<String, Object> statusMap) {
        ViewWhiteList white = getWhiteList(userInfo, request);
        String ip = AccountExtService.instance.getUserIp(userInfo.getId());
        RPCLogin.Response loginBanResponse = ViewService.instance.createBanUserLoginResponse(request.deviceId, ip);
        if (white == null && loginBanResponse != null) {
            MapNode cityNode = MapNodeManager.getInstance().getMapNodeWrite(userInfo.getCityNodeId());
            if (cityNode != null && cityNode.isCity() && cityNode.getUserId() == userInfo.getId()) {
                cityNode.delete();
            }
            loginBanResponse.platformBindChannelTypes = ValveManager.instance.getOpenedPlatformBindLoginChannels(request.channel);
            LoggerService.debug("user {} is banned, device {}, authkey {}, ip {}, response {} ", userInfo.getId(), request.deviceId, request.authKey, ip, loginBanResponse);
            return loginBanResponse;
        } else {
            RequestContext.startMonitor(userInfo);
            if (request.clientTouch != null && request.clientTouch / 10 == 1) {
                AccountService.instance.checkGSPackage(userInfo);
            }
            WelfareUserDeviceManager.instance.checkWelfareUserDeviceVaild(userInfo.getId(), request.deviceId);
            AccountService.instance.processLogin(userInfo, request.channel, request.maxMailId == null ? 0L : request.maxMailId);
            SpaceWarService.instance.updateSpaceAlliUserData(userInfo);
            RequestContext.logMonitor("SpaceWarService");
            AccountExtService.instance.updateUserOSVersion(userInfo.getId(), request.os_version);
            AccountExtService.instance.updateUserCurrentDeviceId(userInfo.getId(), request.deviceId);
            AccountExtService.instance.updateUserTouchPower(userInfo.getId(), request.clientTouch, request.clientPower, request.clientMemory);
            RequestContext.logMonitor("AccountExtService3");
            SystemPushNotificationService.instance.setUserClientZeroTime(userInfo, request.clientZeroTime);
            RequestContext.logMonitor("SystemPushNotificationService");

            //LoggerService.error("user_id:"+userInfo.getId()+" channel:"+userInfo.getLoginChannel()+" appName:"+request.appName);
            OperateLogService.instance.logDevice(userInfo.getId(), request.deviceId, request.deviceModel);
            RequestContext.logMonitor("OperateLogService");


            int inheritStatus = (int) statusMap.getOrDefault("inheritStatus", 0);
            String inheritPi = (String) statusMap.getOrDefault("inheritPi", "");
            UserBindIDCardService.instance.checkAndSetBind(userInfo, inheritStatus, inheritPi);
            RPCLogin.Response response = new RPCLogin.Response();
            if (context.getIoSession() != null) {
                String token = (String) context.getIoSession().getAttribute("token");
                if (token != null) {
                    response.token = token;
                } else {
                    response.token = context.createToken(userInfo).getId();
                    context.getIoSession().setAttribute("token", response.token);
                }
            } else {
                response.token = context.createToken(userInfo).getId();
            }
            RequestContext.logMonitor("RPCLogin");

            CommonResponse.getMessage(userInfo.getId()).all = ViewService.instance.createUserAllView(userInfo.getId());
            RequestContext.logMonitor("allView");

            response.auditStatus = ConstantConfig.audit_status;
            response.descriptionUrl = ConstantConfig.descriptionUrl;
            response.feedbackUrl = ConstantConfig.feedback_url + "pl=" + PaymentService.instance.getPaymentLevel(userInfo.getId()) + "&";
            response.forumUrl = ConstantConfig.forum_url;
            response.facebookReferUrl = "http://" + GSService.instance.getServerInfo(ConstantConfig.server_id).getHttpUrl() + "/fb_ref";
            response.googleTransUrl = SystemConfigService.instance.getGoogleTransUrl();
            response.googleCNTransUrl = SystemConfigService.instance.getGoogleCNTransUrl();
            response.baiduTransUrl = SystemConfigService.instance.getBaiduTransUrl();
            response.reviewPopAndroid = ConstantConfig.review_pop_android;
            response.reviewPopIOS = ConstantConfig.review_pop_ios;
            response.translationFeedbackUrl = ConstantConfig.translation_feedback_url;
            response.create_time = userInfo.getCreateTime();
            response.userTermUrl = UserTermDataManager.instance.getTermUrl(userInfo.getLanguage());
            response.activationCode = true;
            if (request.channel != null && request.channel.indexOf("_ios") != -1) {
                if (ConstantConfig.server_id == 0) { //审核服
                    response.activationCode = false;
                } else {
                    response.activationCode = !ConstantConfig.disableIOSActivationCode;
                }
            }

            GlobalBanUser banUser = BanService.instance.getBanUser(userInfo.getId());
            if (banUser != null) {
                response.banUser = 1;
                response.banTime = banUser.getEndTime() == 0 ? Integer.MAX_VALUE - Time.nowInt() : banUser.getEndTime() - Time.nowInt();
            }
            if(ConfigManager.getInstance().getReviewPopConfMap().get(userInfo.getLoginChannel()) != null){
                response.reviewPopUrl = ConfigManager.getInstance().getReviewPopConfMap().get(userInfo.getLoginChannel()).getUrl();
            }

            response.checkEmulator = SystemConfigService.instance.isCheckEmulator();
            if (SystemConfigService.instance.isCheckJumpPrologue()) {
                response.jumpPrologue = userInfo.getId() % 2 == 0;
            }
            RequestContext.addRequestLogExtData("ip", ip);
            RequestContext.addRequestLogExtData("ext", StringUtils.join(new String[] { request.deviceId, request.deviceModel }, "_"));

            AccountService.instance.refreshLastSyncTime(userInfo, true);
            WorldUserManager.getInstance().setOnline(userInfo.getId(), context.getIoSession(), false);
            RequestContext.logMonitor("afterSetOnline");

            response.openBlackUi = SystemConfigService.instance.isBlackUIOpen();
            response.openLargeMapMemoryPool = SystemConfigService.instance.isLargeMapMemeryPoolOpen();
            response.battleReplayGo = SystemConfigService.instance.isBattleReplayGo();
            response.loginCG = SystemConfigService.instance.isLoginCG();
            response.cnPlayer = GSService.instance.isCNGroup(ConstantConfig.server_id);
            response.powerAssess = SystemConfigService.instance.isEnablePowerAssess();
            response.asyncMarchingLine = SystemConfigService.instance.isAsyncMarchingLine();
            response.asyncMarchingSoldier = SystemConfigService.instance.isAsyncMarchingSoldier();
            if(GSService.instance.isCNGroup(ConstantConfig.server_id)) {
            	response.cnServerId = GSService.instance.getCNServerId(ConstantConfig.server_id);
            }
            if (SystemConfigService.instance.getNewHeroRecruitTime() > 0) {
                response.newHeroRecruitTime = SystemConfigService.instance.getNewHeroRecruitTime();
            }
            
            UserSwitchService.instance.synClientOpenPushStatus(userInfo.getId(), request.isClientOpenPush == null ? false : request.isClientOpenPush);
            OperateLogService.instance.logRpc(userInfo, "login");

            long createTimeStartOfDay = Time.startOfDay(userInfo.getCreateTime() * 1000L);
            long nowStartOfDay = Time.startOfDay(Time.nowLong());
            int day = (int) ((nowStartOfDay - createTimeStartOfDay) / Time.Day);
            if (day == 1) {
                UserRetentionInfo retentionInfo = AccountService.instance.getOrCreateRetentionInfo(userInfo.getId());
                if (!retentionInfo.isDay1()) {
                    response.retentionDay1 = true;
                    retentionInfo.setDay1(true);
                    AccountService.instance.update(retentionInfo);
                }
            } else if (day == 7) {
                UserRetentionInfo retentionInfo = AccountService.instance.getOrCreateRetentionInfo(userInfo.getId());
                if (!retentionInfo.isDay7()) {
                    response.retentionDay7 = true;
                    retentionInfo.setDay7(true);
                    AccountService.instance.update(retentionInfo);
                }
            }
            if (BadWordManager.instance.needBanshu(userInfo.getId())) {
                LoggerService.debug("user login need banshu!user={}, ip={}, language={}", userInfo.getId(), ip, userInfo.getLanguage().toString());
            }

            UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(userInfo.getId());
            if (userInfoExt.getTutorialIndex() > 0) {
                response.tutorialIndex = userInfoExt.getTutorialIndex();
            }
            RequestContext.logMonitor("findUserInfoExt");
            response.destroyIosState = userInfo.getDestroyIosState().id();
            response.destroyIosTime = userInfo.getDestroyIosTime();
            response.platformBindChannelTypes = ValveManager.instance.getOpenedPlatformBindLoginChannels(request.channel);
            response.arabResUser = AccountService.instance.getArabResUserIds().getOrDefault(userInfo.getId(), false);
            if (ValveManager.instance.isOpenCheckNormalUser()) {
                OfflineUserDetectService.instance.login(userInfo.getId());
                if (ValveManager.instance.isOpenCheckNormalUserV2()) {
                    OfflineUserDetectServiceV2.instance.recordLogin(userInfo.getId());
                }
                String token = AccountService.instance.genNormalUserToken(userInfo.getId());
                AccountService.instance.setExpireUserToken(userInfo.getId(), token);
                response.normalUserToken = token;
                response.refreshNormalUserTokenInterval = ValveManager.instance.getRefreshNormalUserTime() * 60;
            }
            String ipCountryCode = GeoIp.instance.getCountry(ip);
            response.isDMA = Constants.isDMAForGoogle(ipCountryCode);
            response.isAgreeGdpr = userInfo.isAgreeGdpr();
            RequestContext.stopMonitor();
            return response;
        }
    }

    private static ViewWhiteList getWhiteList(UserInfo userInfo, RPCLogin.Request request) {
        String ip = AccountExtService.instance.getUserIp(userInfo.getId());
        ViewWhiteList white = SSOService.instance.getWhitList(request.deviceId, ip);
        if (!GSService.instance.serverIsValid(ConstantConfig.server_id)) {
            if (white == null) {
                white = SSOService.instance.getWhitList(userInfo, AccountExtService.instance.getUserIp(userInfo.getId()));
            }
            if (white == null || white.status != GSService.instance.getServerStatus(ConstantConfig.server_id)) {
                LoggerService.debug("refuse by white list: id={} name={} deviceId={} ip={}", userInfo.getId(), userInfo.getName(), userInfo.getDeviceId(), ip);
                throw RPCExceptions.error(RPCErrorType.ErrorCloseServer);
            }
            LoggerService.debug("pass by white list: id={} name={} deviceId={} ip={}", userInfo.getId(), userInfo.getName(), userInfo.getDeviceId(), ip);
        }
        return white;
    }

    @RPCMethodAnnotation(auth = true)
    public void refreshNormalUserToken(RequestContext context, RPCRefreshNormalUserToken.Request request) {
        UserInfo user = context.getUser();
        if (ValveManager.instance.isOpenCheckNormalUser()) {
            CommonResponse.getUpdate(user.getId()).normalUserToken = AccountService.instance.refreshNormalUserToken(user.getId(), request.normalUserToken);
            CommonResponse.getUpdate(user.getId()).refreshNormalUserTokenInterval = ValveManager.instance.getRefreshNormalUserTime() * 60;
        }
    }

    @RPCMethodAnnotation(auth = true)
    public void userLoginUrl(RequestContext context, RPCUserLoginUrl.Request request) {
        // 只记录rpc请求信息，无其他功能
    }

    @RPCMethodAnnotation(auth = true)
    public ResponseMessage relogin(RequestContext context, RPCRelogin.Request request) {
        UserInfo user = context.getUser();
        String ip = AccountExtService.instance.getUserIp(user.getId());
        RPCLogin.Response loginBanResponse = ViewService.instance.createBanUserLoginResponse(user.getDeviceId(), ip);
        if (loginBanResponse != null) {
            ViewWhiteList white = SSOService.instance.getWhitList(user, ip);
            if (white == null) {
                MapNode cityNode = MapNodeManager.getInstance().getMapNodeWrite(user.getCityNodeId());
                if (cityNode != null && cityNode.isCity() && cityNode.getUserId() == user.getId()) {
                	LoggerService.debug("relogin delete user cityNode user:{},node:{}",user.getId(),cityNode.getId());
                	WorldMapManager.instance.addMoveCityLog(user.getId(), cityNode.getId(), 0, CityMoveType.BanDeleteCityNode);
                    cityNode.delete();
                }
                return loginBanResponse;
            }
        }
        // LoggerService.trace("relogin user:{},token:{},tokenRaid:{}",
        // user.getId(), user.getToken(),
        // context.getToken().getProperty(ServerProtocol.alli_battle_sync_type));
        // AlliPveTroopService.instance.checkRelogin(user,
        // context.getToken().getProperty(ServerProtocol.alli_battle_sync_type));

        AccountService.instance.processLogin(user, null, request.maxMailId);
        ViewUser all = ViewService.instance.createUserAllView(user.getId());
        all.checkDiff = 1;
        CommonResponse.getMessage(user.getId()).all = all;
        if (ValveManager.instance.isOpenCheckNormalUser()) {
            OfflineUserDetectService.instance.login(user.getId());
            if (ValveManager.instance.isOpenCheckNormalUserV2()) {
                OfflineUserDetectServiceV2.instance.recordLogin(user.getId());
            }
            String token = AccountService.instance.genNormalUserToken(user.getId());
            AccountService.instance.setExpireUserToken(user.getId(), token);
            CommonResponse.getUpdate(user.getId()).normalUserToken = token;
            CommonResponse.getUpdate(user.getId()).refreshNormalUserTokenInterval = ValveManager.instance.getRefreshNormalUserTime() * 60;
        }
        if (StringUtils.equals(request.scene, "BigMap")) {
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(user.getId());
            if (worldUser.getSurvivalWarId() > 0) {
                RPCSWSyncMapData.Request syncMapRequest = new RPCSWSyncMapData.Request();
                syncMapRequest.nodeId = (int) worldUser.getViewportNodeId();
                syncMapRequest.relogin = true;
                LoggerService.debug("AccountHandler relogin userId {} nodeId {}", user.getId(), worldUser.getViewportNodeId());
                return SurvivalWarHandler.instance.syncMapData(context, syncMapRequest);
            } else {
                RPCSyncMapData.Request syncMapRequest = new RPCSyncMapData.Request();
                long viewportNodeId = worldUser.getViewportNodeId();
                if (viewportNodeId == -1) {
                    viewportNodeId = worldUser.getCityNodeId();
                }
                syncMapRequest.x = MapNode.idToX(viewportNodeId);
                syncMapRequest.y = MapNode.idToY(viewportNodeId);
                syncMapRequest.needCastle = true;
                if (worldUser.isJumpedCrossWar()) {
                    syncMapRequest.serverId = worldUser.getJumpedServerId();
                }
                return WorldMapHandler.instance.syncMapData(context, syncMapRequest);
            }
        } else {
            return new RPCSync.Response();
        }
    }

    @RPCMethodAnnotation
    public void setName(RequestContext context, RPCSetName.Request request) {
        ItemService.instance.useItem(context.getUser(), request.useMojo, GlobalType.itemChangeUserName.id(), 0, request.name);
        UserMarketDataService.getInstance().setChangeName(context.getUser().getId());
    }

    @RPCMethodAnnotation
    public void updateAccount(RequestContext context, RPCUpdateAccount.Request request) {
        try {
            UserInfo userInfo = context.getUser();
            String referSource = GameUtility.filterSqlComment(request.referSource);
            if (StringUtils.isNotEmpty(referSource) && StringUtils.isEmpty(userInfo.getReferSource())) {
                userInfo.setReferSource(referSource);
                AccountService.instance.update(userInfo);
            }
            String sourceChannel = GameUtility.filterSqlComment(request.sourceChannel);
            if (StringUtils.isNotEmpty(sourceChannel) && StringUtils.isEmpty(userInfo.getSourceChannel())) {
                userInfo.setSourceChannel(sourceChannel);
                AccountService.instance.update(userInfo);
            }

            if (StringUtils.isNotEmpty(request.fbInviter)) {
                InviteService.instance.inviteSuccess(userInfo.getId(), Long.parseLong(request.fbInviter));
            }
            if (StringUtils.isNotEmpty(request.appFlyerId)) {
                UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(userInfo.getId());
                if (userInfoExt != null) {
                    userInfoExt.setAppflyerId(request.appFlyerId);
                    AccountExtService.instance.update(userInfoExt);
                }
            }
            if (request.iosJailbreak != null) {
                UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(userInfo.getId());
                if (userInfoExt != null) {
                    userInfoExt.setIosJailbreak(request.iosJailbreak);
                    AccountExtService.instance.update(userInfoExt);
                }
            }
            if (request.mailIds != null) {
                MailService.instance.syncMail(userInfo.getId(), -1, request.mailIds);
            }
        } catch (Exception e) {
            LoggerService.error("update account error ", e);
        }
    }

    @RPCMethodAnnotation
    public void setIcon(RequestContext context, RPCSetIcon.Request request) {
        UserIconService.instance.setSystemIcon(context.getUser().getId(), request.icon);
    }

    @RPCMethodAnnotation
    public void banUser(RequestContext context, RPCBanUser.Request request) {
        BanService.instance.ban(context.getUser().getId(), request.blackList, request.whiteList);
    }

    public boolean isTutorialFinish(long userId, Set<Integer> steps) {
        if (steps == null) {
            return false;
        }
        UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(userId);
        if (userInfoExt == null) {
            return false;
        }
        return steps.containsAll(ConfigManager.getInstance().getTutorialConfMapByIndex(userInfoExt.getTutorialIndex()).keySet());
    }

    @RPCMethodAnnotation
    public void setTutorial(RequestContext context, RPCSetTutorial.Request request) {
        UserInfo user = context.getUser();
        TutorialInfo tutorial = TutorialService.instance.findById(user.getId());
        tutorial.getStep().add(request.id);

        if (!tutorial.isFinish()) {
            boolean finished = isTutorialFinish(user.getId(), tutorial.getStep());
            tutorial.setFinish(finished);
        }
        TutorialService.instance.update(tutorial);
    }
    
    @RPCMethodAnnotation
    public void setTutorialList(RequestContext context, RPCSetTutorialList.Request request) {
        UserInfo user = context.getUser();
        TutorialInfo tutorial = TutorialService.instance.findById(user.getId());
        if(request.ids!= null && request.ids.size() > 0) {
        	tutorial.getStep().addAll(request.ids);
        }
        if (!tutorial.isFinish()) {
            boolean finished = isTutorialFinish(user.getId(), tutorial.getStep());
            tutorial.setFinish(finished);
        }
        TutorialService.instance.update(tutorial);
    }
    
    @RPCMethodAnnotation
    public void setFinishAllianceMoveCity(RequestContext context, RPCSetFinishAllianceMoveCity.Request request) {
        UserInfo user = context.getUser();
        user.setFinishAlliancMoveCity(1);
        
        AccountService.instance.update(user);
        
        CommonResponse.getUpdate(user.getId()).finishAllianceMoveCity = 1;
    }
    
    @RPCMethodAnnotation
    public void recordTutorial(RequestContext context, RPCRecordTutorial.Request request){
        UserInfo user = context.getUser();
        UserStatisticService.instance.tutorRecord(user.getId(), request.group, request.step);
    }
    
    @RPCMethodAnnotation
    public RPCFindNodeInTutorial.Response findNodeInTutorial(RequestContext context, RPCFindNodeInTutorial.Request request) {
        RPCFindNodeInTutorial.Response response = new RPCFindNodeInTutorial.Response();
        UserInfo user = context.getUser();

        MapNode woodNode = WorldMapManager.instance.findNearestNode(user.getCityNodeId(), GlobalType.mapOilMine, 0, 5, 1);
        MapNode foodNode = WorldMapManager.instance.findNearestNode(user.getCityNodeId(), GlobalType.mapFoodMine, 0, 5, 1);

        long distinceWood = woodNode == null ? 0 : Math.abs(user.getCityNodeId() - woodNode.getId());
        long distinceFood = foodNode == null ? 0 : Math.abs(user.getCityNodeId() - foodNode.getId());

        if (distinceWood == 0 && distinceFood == 0) {
            throw RPCExceptions.error(RPCErrorType.ErrorFindNodeInTutorial);
        } else {
            if (distinceFood < distinceWood) {
                response.gid = GlobalType.mapFoodMine.id();
                response.x = MapNode.idToX(foodNode.getId());
                response.y = MapNode.idToY(foodNode.getId());
                response.node = ViewService.instance.createMapNodeView(user.getId(), foodNode);
            } else {
                response.gid = GlobalType.mapOilMine.id();
                response.x = MapNode.idToX(woodNode.getId());
                response.y = MapNode.idToY(woodNode.getId());
                response.node = ViewService.instance.createMapNodeView(user.getId(), woodNode);
            }
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCGetBanUserList.Response getBanUserList(RequestContext context, RPCGetBanUserList.Request request) {
        UserInfo user = context.getUser();

        RPCGetBanUserList.Response msg = new RPCGetBanUserList.Response();

        List<BanUser> banList = BanService.instance.findByOwnerId(BanUser.class, user.getId());
        for (BanUser banUser : banList) {
            if (WorldUserManager.getInstance().isLocalUser(banUser.getBanUserId())) {
                ViewUserSimple vus = ViewService.instance.createSimpleUserInfoView(banUser.getBanUserId());
                if (vus != null)
                    msg.bans.add(vus);
            }
        }

        return msg;
    }

    @RPCMethodAnnotation
    public void setUserLanguage(RequestContext context, RPCSetUserLanguage.Request request) {
        if (request.language != null) {
            UserInfo user = context.getUser();
            GameLanguage lan = IdEnum.get(GameLanguage.class, request.language);
            user.setLanguage(lan);
            AccountService.instance.update(user);
        }
    }

    @RPCMethodAnnotation
    public void setUserSwitch(RequestContext context, RPCSetUserSwitch.Request request) {
        if (request.switches == null)
            return;

        UserInfo user = context.getUser();

        UserSwitch userSwitch = UserSwitchService.instance.findByUserId(user.getId());
        for (int index = 0; index < request.switches.size(); index += 2) {
            int gid = request.switches.get(index);
            int open = request.switches.get(index + 1);
            Assertion.isTrue(GlobalType.isSwitch(gid), RPCErrorType.ErrorDataError, "switch id %d not exists in xml config", gid);

            userSwitch.getSwitches().put(gid, open);
        }
        UserSwitchService.instance.update(userSwitch);

        CommonResponse.getUpdate(user.getId()).switches = UserSwitchService.instance.getUserSwithList(user.getId());
    }

    /**
     * 需求:每次推送的时候, 只推送最小的一条消息, 同时id必须为OfflineMsg.DefaultAndroidPushId(覆盖之前的推送消息)
     */
    @RPCMethodAnnotation(auth = false)
    public RPCGetNoticeMsg.Response getNoticeMsg(RequestContext context, RPCGetNoticeMsg.Request request) {
        List<ViewNotice> notices = Lists.newArrayList();
        if (request.userId != null && WorldUserManager.getInstance().isLocalUser(request.userId)) {
            UserInfo user = AccountService.instance.getUserInfo(request.userId);
            if (user != null) {
                OfflineMsgService.instance.checkAndDelete(user.getId());

                UserSwitch userSwitch = UserSwitchService.instance.findByUserId(user.getId());
                if (userSwitch != null) {
                    // 找到最小的通知消息, id存库
                    long minNoticeId = Long.MIN_VALUE;
                    Map<Long, ViewNotice> noticeMap = Maps.newHashMap();
                    List<OfflineMsg> noticeInfo = OfflineMsgService.instance.findByUserId(user.getId());
                    for (OfflineMsg temp : noticeInfo) {
                        if (userSwitch.getLast() > temp.getId()) {
                            continue;
                        }
                        ViewNotice view = OfflineMsgService.instance.toViewNotice(userSwitch, temp);

                        if (view == null)
                            continue;
                        noticeMap.put(temp.getId(), view);
                        minNoticeId = Math.max(temp.getId(), minNoticeId);
                    }

                    if (minNoticeId != Long.MIN_VALUE) {
                        ViewNotice vt = noticeMap.get(minNoticeId);
                        vt.id = OfflineMsg.DefaultAndroidPushId;

                        userSwitch.setLast(minNoticeId);
                        UserSwitchService.instance.update(userSwitch);

                        notices.add(vt);
                    }
                }
            }
        }

        RPCGetNoticeMsg.Response response = new RPCGetNoticeMsg.Response();
        response.notices = notices;
        return response;
    }

    @RPCMethodAnnotation
    public RPCSearchUser.Response searchUser(RequestContext context, RPCSearchUser.Request request) {
        List<ViewUserSimple> list = AccountService.instance.searchUser(request.searchKey, request.startNum);
        RPCSearchUser.Response response = new RPCSearchUser.Response();
        response.userList = list;
        return response;
    }

    @RPCMethodAnnotation
    public RPCGetLoginReward.Response getLoginReward(RequestContext context, RPCGetLoginReward.Request request) {
        OnlineReward online = OnlineRewardService.instance.findByUserId(context.getUser().getId());

        List<ViewLoginReward> list = Lists.newArrayList();

        for (OnlineRewardConf conf : ConfigManager.getInstance().getOnlineRewardConfMap().values()) {
            ViewLoginReward reward = new ViewLoginReward();
            reward.times = conf.getId();
            reward.rewards = conf.getRewards();
            list.add(reward);
        }

        RPCGetLoginReward.Response response = new RPCGetLoginReward.Response();
        response.rewards = list;
        response.signInDays = online.getSignInDays();
        response.signInShowPanel = online.showPanel();
        return response;
    }

    @RPCMethodAnnotation
    public void takeLoginReward(RequestContext context, RPCTakeLoginReward.Request request) {
        UserInfo user = context.getUser();
        OnlineReward online = OnlineRewardService.instance.findByUserId(user.getId());

        long now = Time.nowLong();
        if (online.getSignInRewardTime() != 0)
            Assertion.isTrue(!Time.isSameDay(now, online.getSignInRewardTime()), RPCErrorType.ErrorDataError, "user %d cannot reward login twice a day", user.getId());

        int signDays = online.getSignInDays() + 1;
        Assertion.isTrue(ConfigManager.getInstance().getOnlineRewardConfMap().containsKey(signDays), RPCErrorType.ErrorDataError, "user %d signDays %d error", user.getId(), signDays);
        List<Reward> rewards = ConfigManager.getInstance().getOnlineRewardConfMap().get(signDays).getRewards();
        for (Reward reward : rewards) {
            RewardService.getInstance().giveReward(user, reward);
        }
        online.setSignInDays(signDays);
        online.setSignInRewardTime(now);

        OnlineRewardService.instance.update(online);

        UserDailyTaskService.instance.record(user, DailyTaskType.DailySignIn, UserDailyTaskLog.DefaultTimes);

        CommonResponse.getUpdate(user.getId()).signInDays = online.getSignInDays();
        CommonResponse.getUpdate(user.getId()).signInShowPanel = online.showPanel();
    }

    @RPCMethodAnnotation
    public void setAutoTransLanguageLanguage(RequestContext context, RPCSetAutoTranslateLanguage.Request request) {
        if (request.languages == null)
            return;
        UserInfo user = context.getUser();
        UserSwitch userSwitch = UserSwitchService.instance.findByUserId(user.getId());

        List<Integer> lans = GameLanguage.getIds();
        GameUtility.removeListElements(lans, request.languages);
        userSwitch.setUntransLanguages(lans);
        UserSwitchService.instance.update(userSwitch);

        WorldUserManager.getInstance().refreshUser(user.getId());

        CommonResponse.getUpdate(user.getId()).autoLanguage = request.languages;
    }

    @RPCMethodAnnotation
    public void upgradeUserTech(RequestContext context, RPCUpgradeUserTech.Request request) {
        UserInfo user = context.getUser();
        UserTech userTech = UserTechService.instance.findById(user.getId());

        int skillLeftPoint = UserTechService.instance.calcLeftTechPoint(user.getId());

        // 判断玩家科技需要的等级
        int curTechLvl = userTech.getTechLevel(request.gid);
        skillLeftPoint -= (request.level - curTechLvl);
        Assertion.isTrue(skillLeftPoint >= 0, RPCErrorType.ErrorDataError, "user %d Tech point already used up", user.getId());

        int maxTechLevel = ConfigManager.getInstance().getUserTechConfMap().get(request.gid).getMaxLevel();
        Assertion.isTrue(maxTechLevel >= request.level, RPCErrorType.ErrorDataError, "user %d tech %d max conf level is %d", user.getId(), request.gid, maxTechLevel);
        Assertion.isTrue(curTechLvl < maxTechLevel, RPCErrorType.ErrorDataError, "user tech level is the max level : %d", maxTechLevel);

        // 判断前置条件
        Assertion.isTrue(UserTechService.instance.canUpgradeTech(user.getId(), request.gid), "pre tech can't satify");

        userTech.getTechs().put(request.gid, request.level);
        UserTechService.instance.update(userTech);
        
        UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.ActiveUserTech, 0);

        SkillService.instance.checkIsOpen(user.getId(), request.gid);

        UserTaskService.instance.recordResourceProductionByUpgradeUserTech(user.getId(), request.gid, request.level);

        CommonResponse.getUpdate(user.getId()).userTech = UserTechService.instance.getTech(user.getId());
        CommonResponse.getUpdate(user.getId()).skillPoints = UserTechService.instance.calcLeftTechPoint(user.getId());

        CityService.instance.refreshUserEffects(user);
    }

    @RPCMethodAnnotation
    public RPCUseGiftPackageCode.Response useGiftPackageCode(RequestContext context, RPCUseGiftPackageCode.Request request) {
        UserInfo user = context.getUser();

        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
        List<CodeDevice> devices = CheckCodeService.instance.findDevices(request.code);
        for (CodeDevice device : devices) {
            Assertion.isFalse(device.getDeviceId().equals(ext.getCurrentDeviceId()), RPCErrorType.ErrorCheckCodeInvalid,
                    "user %d device %s use same code %s", user.getId(), device.getDeviceId(), request.code);
        }

        RPCCheckCode.Response checkResp = CheckCodeService.instance.checkCode(user, request.code);

        CodeDevice device = new CodeDevice();
        device.setGiftCode(request.code);
        device.setDeviceId(ext.getCurrentDeviceId());
        CheckCodeService.instance.create(device);

        RPCUseGiftPackageCode.Response response = new RPCUseGiftPackageCode.Response();
        List<Integer> rewardStr = JSON.parseObject(checkResp.rewards, new TypeReference<List<Integer>>() {
        });
        List<Reward> rewards = Lists.newArrayList();
        for (int i = 0; i < rewardStr.size(); i += 3) {
            int gid = rewardStr.get(i);
            int level = ConfUtil.getDataLevel(rewardStr.get(i + 1));
            int count = rewardStr.get(i + 2);
            rewards.add(new Reward(gid, level, count));
        }

        RewardService.getInstance().giveRewards(user, rewards);
        response.rewards = rewards;

        return response;
    }

    @RPCMethodAnnotation
    public void bindPhone(RequestContext context, RPCBindPhone.Request request) throws Exception {
        String phone = request.phone;
        VerificationCodeConstants.checkPhone(phone);
        UserInfo user = context.getUser();

        if (VerificationCodeConstants.isPhoneCN(request.phone)) {
            phone = VerificationCodeConstants.phoneSvr_get_channel_user_id(ValveManager.instance.getBindPhoneUrl(), request.phone);
            Assertion.isFalse(StringUtils.isEmpty(phone), RPCErrorType.ErrorDataError, "user {} bind phoen {} code error", user.getId(), request.phone);
        }

        UserBindPhone bindPhone = BindPhoneService.instance.getOrCreateUserBindPhone(user.getId());
        // Assertion
        // .isTrue(bindPhone.getBindPhoneCount() < 5,
        // RPCErrorType.ErrorChannelPhoneBindError,
        // "userId:%s,phone:%s,newPhone:%s bind phone too much", user.getId(),
        // user.getChannelUserId(), phone);

        long lastSendVCodeTime = bindPhone.getLastSendVerificationCodeTime();
        long nowLong = Time.nowLong();
        if (lastSendVCodeTime + 60 * 1000L > nowLong) {
            return;
        }

        Assertion.isTrue(bindPhone.getTotalSendCount() < 5, RPCErrorType.ErrorChannelPhoneCodeNum,
                "userId:%s,phone:%s,newPhone:%s,totalCount:%d has bind phone", user.getId(), AccountService.instance.getBindPhone(user.getId()), phone,
                bindPhone.getTotalSendCount());

        BindPhoneService.instance.checkServerBindPhone(user, phone);

        bindPhone.setPhone(phone);
        bindPhone.setLastSendVerificationCodeTime(nowLong);
        bindPhone.clearVerificationCode();
        bindPhone.addVerificationCode(VerificationCodeConstants.getRandomCode());
        BindPhoneService.instance.update(bindPhone);
        BindPhoneService.instance.addSendVerificationCodeTask(bindPhone.getUserId());
    }

    @RPCMethodAnnotation
    public RPCBindChannelPC.Response bindChannelPC(RequestContext context, RPCBindChannelPC.Request request) throws Exception {
        UserInfo user = context.getUser();
        Assertion.isTrue(request.channel.equals("appsi") || request.channel.equals("fb"), RPCErrorType.ErrorDataError, "this function only for pc apple or fb sign in");
        String idToken = SSOService.instance.getUserAppsiToken(user.getId(), request.channel);
        Assertion.isFalse(StringUtils.isEmpty(idToken), RPCErrorType.ErrorInvalidUserToken, "user %d not sign in", user.getId());
        StringBuilder plog = new StringBuilder();
        String channelUserId = PlatformBindChannel.getChannelUId(user.getId(), user.getLoginChannel(), request.channel, idToken, plog);
        LoggerService.debug(plog.toString());
        AccountService.instance.createUserPlatformBind(user.getId(), idToken, request.channel, channelUserId, plog.toString());
        Assertion.isTrue(StringUtils.isNotBlank(request.channel), RPCErrorType.ErrorDataError, "the user={} bind channel is blank", user.getId());
        Assertion.isTrue(StringUtils.isNotBlank(channelUserId), RPCErrorType.ErrorDataError, "the user={} bind channelUid is blank", user.getId());

        SSOService.instance.bindChannel(user, request.channel, channelUserId);
        RPCBindChannelPC.Response response = new RPCBindChannelPC.Response();
        ViewUserSimple view = ViewService.instance.createUserInfoView(user.getId(), true);
        ViewService.instance.fillBindInfo(user.getId(), view);
        CommonResponse.getUpdate(user.getId()).userInfo = view;
        return response;
    }

    @RPCMethodAnnotation
    public RPCBindChannel.Response bindChannel(RequestContext context, RPCBindChannel.Request request) throws Exception {
        UserInfo user = context.getUser();
        String channel = request.channel;
        String channelUserId = request.channelUId;
        String channelToken = request.channelToken;

        if (BindPhoneService.instance.isPhoneChannel(channel) && VerificationCodeConstants.isPhoneCN(request.channelUId)) {
            channelUserId = VerificationCodeConstants.phoneSvr_get_channel_user_id(ValveManager.instance.getBindPhoneUrl(), request.channelUId);
            Assertion.isFalse(StringUtils.isEmpty(channelUserId), RPCErrorType.ErrorDataError, "user {} bind phoen {} code error", user.getId(), request.channelUId);
        }

        UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(user.getId());
        boolean bPlatformBind = ValveManager.instance.isPlatformBindLoginChannelOpen(user.getLoginChannel(),
                channel, userInfoExt.getOpenServerAuthChannels());
        if (bPlatformBind) {
            if (!Strings.isNullOrEmpty(channelToken)) {
                StringBuilder plog = new StringBuilder();
                channelUserId = PlatformBindChannel.getChannelUId(user.getId(), user.getLoginChannel(), request.channel, channelToken, plog);
                LoggerService.debug(plog.toString());
                AccountService.instance.createUserPlatformBind(user.getId(), request.channelToken, request.channel, channelUserId, plog.toString());
            }
        }
        // 设置绑定手机
        if (BindPhoneService.instance.isPhoneChannel(channel)) {
            /*
            boolean isCNUser = AccountService.instance.isCNUser(user.getId());
            boolean isVNUser = AccountService.instance.isVNUser(user.getId());
            if (isCNUser || isVNUser) {
                int sourceGroupId = GSService.instance.getGroup(ConstantConfig.server_id);
                if (sourceGroupId == 0 && PaymentService.instance.getPaidAmount(user.getId()) < 99.99f) {
                    throw RPCExceptions.error(RPCErrorType.ErrorCNBindingPhone);
                }
            }
            */
            BindPhoneService.instance.checkCode(user.getId(), request.verificationCode);
            UserBindPhone bindPhone = BindPhoneService.instance.getOrCreateUserBindPhone(user.getId());
            BindPhoneService.instance.assertionSamePhone(bindPhone.getPhone(), channelUserId);
            UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
            String currentDeviceId = getCurrentDeviceId(user, ext);
            bindPhone.setBindDeviceId(currentDeviceId);
            BindPhoneService.instance.update(bindPhone);
        }
        
        Assertion.isTrue(StringUtils.isNotBlank(channel), RPCErrorType.ErrorDataError, "the user={} bind channel is blank", user.getId());
        Assertion.isTrue(StringUtils.isNotBlank(channelUserId), RPCErrorType.ErrorDataError, "the user={} bind channelUid is blank", user.getId());

        SSOService.instance.bindChannel(user, channel, channelUserId);
        RPCBindChannel.Response response = new RPCBindChannel.Response();
        ViewUserSimple view = ViewService.instance.createUserInfoView(user.getId(), true);
        ViewService.instance.fillBindInfo(user.getId(), view);
        CommonResponse.getUpdate(user.getId()).userInfo = view;
        return response;
    }

    @RPCMethodAnnotation
    public void getPhoneVerCode(RequestContext context, RPCGetPhoneVerificationCode.Request request) throws Exception {

        UserInfo user = context.getUser();
        UserBindPhone bindPhone = BindPhoneService.instance.getOrCreateUserBindPhone(user.getId());

        long lastSendVCodeTime = bindPhone.getLastSendVerificationCodeTime();
        long nowLong = Time.nowLong();
        if (lastSendVCodeTime + 60 * 1000L > nowLong) {
            return;
        }
        Assertion.isTrue(bindPhone.getTotalSendCount() < 5, RPCErrorType.ErrorChannelPhoneCodeNum,
                "userId:%s,phone:%s,newPhone:%s,totalCount:%d has bind phone", user.getId(), AccountService.instance.getBindPhone(user.getId()),
                bindPhone.getPhone(), bindPhone.getTotalSendCount());

        bindPhone.setLastSendVerificationCodeTime(nowLong);
        bindPhone.clearVerificationCode();
        bindPhone.addVerificationCode(VerificationCodeConstants.getRandomCode());
        BindPhoneService.instance.update(bindPhone);
        BindPhoneService.instance.addSendVerificationCodeTask(bindPhone.getUserId());
    }

    @RPCMethodAnnotation
    public RPCUnBindChannel.Response unbindChannel(RequestContext context, RPCUnBindChannel.Request request) throws Exception {
        UserInfo user = context.getUser();
        if (BindPhoneService.instance.isPhoneChannel(request.channelName) && request.verificationCode != null) {
            BindPhoneService.instance.checkCode(user.getId(), request.verificationCode);
        }

        SSOService.instance.unBindChannel(user, request.channelName);
        RPCUnBindChannel.Response response = new RPCUnBindChannel.Response();
        ViewUserSimple view = ViewService.instance.createUserInfoView(user.getId(), true);
        ViewService.instance.fillBindInfo(user.getId(), view);
        CommonResponse.getUpdate(user.getId()).userInfo = view;
        return response;
    }

    @RPCMethodAnnotation()
    public RPCGetChAuthKeyPC.Response getChAuthKeyPC(RequestContext context, RPCGetChAuthKeyPC.Request request) {
        UserInfo user = context.getUser();
        Assertion.notNull(user, RPCErrorType.ErrorDataError, "user not exists");
        Assertion.isTrue(request.channel.equals("appsi") || request.channel.equals("fb"), RPCErrorType.ErrorDataError, "this function only for pc apple or fb sign in");
        String idToken = SSOService.instance.getUserAppsiToken(user.getId(), request.channel);
        Assertion.isFalse(StringUtils.isEmpty(idToken), RPCErrorType.ErrorInvalidUserToken, "user %d not sign in", user.getId());
        StringBuilder plog = new StringBuilder();
        String channelUserId = PlatformBindChannel.getChannelUId(user.getId(), user.getLoginChannel(), request.channel, idToken, plog);
        String logStr = plog.toString();
        LoggerService.debug(logStr);
        AccountService.instance.createUserPlatformBind(user.getId(), idToken, request.channel, channelUserId, plog.toString());
        RPCSSOGetAuthKey.Response ssoResponse = SSOService.instance.getUserAuthKey(context.getUser() == null ? -1 : context.getUser().getId(), request.channel, channelUserId, null, null, null);

        RPCGetChAuthKeyPC.Response response = new RPCGetChAuthKeyPC.Response();
        response.users = ssoResponse.users;
        for (ViewUserSimple viewUserSimple : response.users) {
            if (viewUserSimple.serverId != null) {
                int serverId = viewUserSimple.serverId;
                if (GSService.instance.isCNGroup(serverId)) {
                    viewUserSimple.cnServerId = GSService.instance.getCNServerId(serverId);
                }
            }
        }

        OperateLogService.instance.logRpc(context.getUser(), "getChAuthKeyPC");
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGetChAuthKey.Response getChAuthKey(RequestContext context, RPCGetChAuthKey.Request request) {
        String channelUserId = request.channelUId;
        String channelToken = request.channelToken;
        UserInfo user = context.getUser();
        Assertion.notNull(user, RPCErrorType.ErrorDataError, "user %s not exists",channelUserId);
        UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(user.getId());
        boolean bPlatformBind = ValveManager.instance.isPlatformBindLoginChannelOpen(user.getLoginChannel(),
                request.channel, userInfoExt.getOpenServerAuthChannels());
        if (bPlatformBind) {
            if (!Strings.isNullOrEmpty(channelToken)) {
                StringBuilder plog = new StringBuilder();
                channelUserId = PlatformBindChannel.getChannelUId(user.getId(), user.getLoginChannel(), request.channel, channelToken, plog);
                String logStr = plog.toString();
                LoggerService.debug(logStr);
                AccountService.instance.createUserPlatformBind(user.getId(), request.channelUId, request.channel, channelUserId, plog.toString());

                if (request.channel.equalsIgnoreCase("ggplus") && Strings.isNullOrEmpty(channelUserId) && logStr.contains("invalid_token") && logStr.contains("Invalid Value")) {
                    // ggplus token过期额外处理
                    // 062851- PlatformBind ggplus succ userId=63496674,
                    // token=eyJhbGciOiJSUzI1NiIsImtpZCI6IjE3MjdiNmI0OTQwMmI5Y2Y5NWJlNGU4ZmQzOGFhN2U3YzExNjQ0YjEiLCJ0eXAiOiJKV1QifQ.eyJpc3MiOiJodHRwczovL2FjY291bnRzLmdvb2dsZS5jb20iLCJhenAiOiIzMjM2ODI0MDg1OTAtMjlmOHJiamFsc3ZwbWxlYzBlbWY4ZXJvcnVwMmJ0aGouYXBwcy5nb29nbGV1c2VyY29udGVudC5jb20iLCJhdWQiOiIzMjM2ODI0MDg1OTAtOW9kNjhoaWdkN2l2Y3Ezb2doMGc0Mm41a3MzbWZocnMuYXBwcy5nb29nbGV1c2VyY29udGVudC5jb20iLCJzdWIiOiIxMTUyMjQ3NzMzMzYxMjY5MDk3NjIiLCJlbWFpbCI6ImJla21hc2hhcmlwb3YxQGdtYWlsLmNvbSIsImVtYWlsX3ZlcmlmaWVkIjp0cnVlLCJuYW1lIjoiQkVLIE1hc2hhcmlwb3YxOTc2IiwicGljdHVyZSI6Imh0dHBzOi8vbGgzLmdvb2dsZXVzZXJjb250ZW50LmNvbS9hL0FJdGJ2bW4zMmFoZmwtVF9CanpFTTdaWjRGX3F6eEVfRWNZUTFfQzNfX2NuPXM5Ni1jIiwiZ2l2ZW5fbmFtZSI6IkJFSyIsImZhbWlseV9uYW1lIjoiTWFzaGFyaXBvdjE5NzYiLCJsb2NhbGUiOiJydSIsImlhdCI6MTY2MDYxNTg2OSwiZXhwIjoxNjYwNjE5NDY5fQ.hCX0MTUB_0WOi5Jj3twibJdxGhAOW8k0VEaXD8knefZWwpEb-diCkMhkhlgkETSQSC8jAPq2W8BRKkFvUizvocCYQSGnk7jevScN5iUh6l5cvF01zlX_gw2IUjFPVii4cK_GgZ6Qr_2yA-5hRIWHGfEQ8FLpSejoyhQ8TS8tGM7ypD1e8jNsRQMdzsYArwicIiy2hK8wdLqZjzyDIk9YxhEAiW0a9ot-WTJq0XBES_dY9u5kVcLYp1L1ah41a1z1bm8xlBookNRPU9h_X1eNz1eadYpgWILA3jbgPjyVn1t1gUKszDMIvbtq5Wqbabpz2dM53IruB97FcX4CskA6Cg,
                    // channelUserId=, resp={ "error": "invalid_token",
                    // "error_description": "Invalid Value" }
                    throw RPCExceptions.error(RPCErrorType.ErrorGetChAuthKeyRestartGame, "user {} ggplus bind error, must restart game", user.getId());
                }
            } else {
                LoggerService.debug("user {} channel token is null, use old function", user.getId());
            }
        }
        if (BindPhoneService.instance.isPhoneChannel(request.channel) && VerificationCodeConstants.isPhoneCN(request.channelUId)) {
            channelUserId = VerificationCodeConstants.phoneSvr_get_channel_user_id(ValveManager.instance.getBindPhoneUrl(), request.channelUId);
            Assertion.isFalse(StringUtils.isEmpty(channelUserId), RPCErrorType.ErrorDataError, "user {} bind phoen {} code error", user.getId(), request.channelUId);
        }

        Assertion.isFalse(Strings.isNullOrEmpty(channelUserId), RPCErrorType.ErrorDataError, "user {} channel {} use Server check {} channelUserId error",
                user.getId(), request.channel, bPlatformBind);
        
        String channelAppId = null;
        List<String> oldChannelAppIds = null;
        if ("fb".equalsIgnoreCase(request.channel) && ConstantConfig.fbAppIdMap.containsKey(request.packageName)) {
            List<String> fbAppIds = ConstantConfig.fbAppIdMap.get(request.packageName);
            channelAppId = fbAppIds.get(0);
            oldChannelAppIds = fbAppIds.subList(1, fbAppIds.size());
        }
        
        RPCSSOGetAuthKey.Response ssoResponse = SSOService.instance.getUserAuthKey(context.getUser() == null ? -1 : context.getUser().getId(), request.channel, channelUserId, null, channelAppId, oldChannelAppIds);

        RPCGetChAuthKey.Response response = new RPCGetChAuthKey.Response();
        response.users = ssoResponse.users;
        for (ViewUserSimple viewUserSimple : response.users) {
            if (viewUserSimple.serverId != null) {
                int serverId = viewUserSimple.serverId;
                if (GSService.instance.isCNGroup(serverId)) {
                    viewUserSimple.cnServerId = GSService.instance.getCNServerId(serverId);
                }
            }
        }

        OperateLogService.instance.logRpc(context.getUser(), "getChAuthKey");

        if (BindPhoneService.instance.isPhoneChannel(request.channel)) {
            UserBindPhone bindPhone = BindPhoneService.instance.getOrCreateUserBindPhone(user.getId());
            // 每个游戏ID记录两个设备， 一个是绑定设备， 另一个是最近一次手机验证过的设备。
            // 两个满足一个，都不再需要发送验证码,只针对当前的账号
            UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
            String currentDeviceId = getCurrentDeviceId(user, ext);
            Assertion.isTrue(StringUtils.isNotBlank(currentDeviceId), RPCErrorType.ErrorChannelPhoneBindError, "RPCGetChAuthKey-userId:{} currentDevice is null", user.getId());

            if (StringUtils.isNotBlank(request.verificationCode)) {
                String verifiedCode = request.verificationCode;

                RPCGSGetUserBindDevice.Response bindDeviceRes = getBindDeviceResponse(user, channelUserId, ssoResponse.users);
                Assertion.isTrue(bindDeviceRes != null && StringUtils.isNotBlank(bindDeviceRes.bindDevice), RPCErrorType.ErrorChannelPhoneBindError, "RPCGetChAuthKey-userId:{} bindDevice is null",
                        user.getId());

                // 验证手机号相同,最后一次验证码收到手机和当前手机要一致
                BindPhoneService.instance.assertionSamePhone(bindPhone.getPhone(), channelUserId);
                BindPhoneService.instance.checkCode(user.getId(), verifiedCode);
                LoggerService.debug("userId:{},phone:{},code:{},verifiedDevice:{} change account by verified code", user.getId(), channelUserId, request.verificationCode, bindDeviceRes.bindDevice);

                bindPhone.setVerifiedDevice(bindDeviceRes.bindDevice);
                BindPhoneService.instance.update(bindPhone);
            } else {
                // 检查用户账号设备是否和当前设备一致
                VerificationCodeConstants.checkPhone(channelUserId);
                RPCGSGetUserBindDevice.Response bindDeviceRes = getBindDeviceResponse(user, channelUserId, ssoResponse.users);

                Assertion.isTrue(bindDeviceRes != null && StringUtils.isNotBlank(bindDeviceRes.bindDevice), RPCErrorType.ErrorChannelPhoneBindError,
                        "userId:%s,phone:%s,channelUserId:%s", user.getId(), channelUserId, AccountService.instance.getBindPhone(user.getId()));

                String verifiedDevice = bindPhone.getVerifiedDeviceId();
                boolean deviceValid = StringUtils.equalsIgnoreCase(bindDeviceRes.bindDevice, currentDeviceId) || StringUtils.equalsIgnoreCase(bindDeviceRes.bindDevice, verifiedDevice);
                Assertion.isTrue(deviceValid, RPCErrorType.ErrorBindNoValidDevice, "currentDevice:%s,bindDevice:%s,verifiedDevice:%s", currentDeviceId, bindDeviceRes.bindDevice,
                        bindDeviceRes.registerDevice);
            }
        }

        return response;
    }

    private RPCGSGetUserBindDevice.Response getBindDeviceResponse(UserInfo user, String requestChUid, List<ViewUserSimple> simpleList) {
        RPCGSGetUserBindDevice.Response bindDeviceRes = null;
        if (StringUtils.equalsIgnoreCase(AccountService.instance.getBindPhone(user.getId()), requestChUid)) {
            bindDeviceRes = BindPhoneService.instance.getBindDeviceResponse(user.getId());
        } else {
            Assertion.isTrue(simpleList != null && simpleList.size() > 0, RPCErrorType.ErrorChannelPhoneBindError, "userId:%d no bind account", user.getId());
            for (ViewUserSimple simple : simpleList) {
                if (simple.serverId == ConstantConfig.server_id) {
                    bindDeviceRes = BindPhoneService.instance.getBindDeviceResponse(simple.id);
                    break;
                }
            }

            if (bindDeviceRes == null) {
                ViewUserSimple first = simpleList.get(0);
                RPCGSGetUserBindDevice.Request bindRequest = new RPCGSGetUserBindDevice.Request();
                bindRequest.userId = first.id;
                bindDeviceRes = GSService.instance.tryForwardRequest(first.serverId, bindRequest, RPCGSGetUserBindDevice.Response.class);
            }
        }
        return bindDeviceRes;
    }

    protected String getCurrentDeviceId(UserInfo user, UserInfoExt ext) {
        String currentDeviceId = ext.getCurrentDeviceId();
        currentDeviceId = StringUtils.isBlank(currentDeviceId) ? user.getDeviceId() : currentDeviceId;
        return currentDeviceId;
    }

    @RPCMethodAnnotation
    public RPCGetActivityRankInfo.Response getActivityRankInfo(RequestContext context, RPCGetActivityRankInfo.Request request) {
        UserInfo user = context.getUser();
        RPCGetActivityRankInfo.Response response = new RPCGetActivityRankInfo.Response();

        CycleGroupRankActivityConf activity = CycleGroupRankActManager.instance.getCurrentActivity();
        Assertion.notNull(activity, "activity %d not exist", request.activityId);
        ActivityState state = ActivityService.instance.getActivityStatus(request.activityId);
        if (activity.isGroupValid()) {
            if (request.rankList) {
                List<RankUnit> units = CycleRankBoardService.instance.totalTopN(state.getValue1(), GlobalConf.instance.getMaxCommonRankInfoNum());
                for (RankUnit unit : units) {
                    if (unit.getScore() == 0) {
                        break;
                    }
                    ViewUserSimple view = ViewService.instance.createUserRank(unit, false);
                    if (view != null)
                        response.ranks.add(view);
                }
            }
            RankUnit unit = CycleRankBoardService.instance.findTotalRankById(state.getValue1(), user.getId());
            if (unit.getScore() > 0) {
                response.selfRank = ViewService.instance.createUserRank(unit, true);
            }

            if (request.subActivityId > 0) {
                SubActivityConf subActivity = activity.getSubActivity(request.subActivityId);

                if (subActivity != null) {

                    if (request.rankList) {
                        List<RankUnit> subunits = CycleRankBoardService.instance.topN(state.getValue1(), subActivity.getTargetType(), GlobalConf.instance.getMaxCommonRankInfoNum());
                        for (RankUnit subunit : subunits) {
                            if (unit.getScore() == 0) {
                                break;
                            }
                            ViewUserSimple view = ViewService.instance.createUserRank(subunit, false);
                            if (view != null)
                                response.subRanks.add(view);
                        }
                    }
                    RankUnit subUnit = CycleRankBoardService.instance.findById(state.getValue1(), subActivity.getTargetType(), user.getId());
                    if (subUnit.getScore() > 0) {
                        response.selfSubRank = ViewService.instance.createUserRank(subUnit, true);
                    }
                }
            }
        }
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public void transferServer(RequestContext context, RPCTransferServer.Request request) {
        UserDataService.instance.transferInServer(request.dataStr);
    }

    @RPCMethodAnnotation
    public RPCGetDailyTask.Response getDailyTask(RequestContext context, RPCGetDailyTask.Request request) {
        UserInfo user = context.getUser();
        UserDailyTaskService.instance.refreshAllDailyTask(user);

        UserDailyTask dailyTask = UserDailyTaskService.instance.findById(UserDailyTask.class, user.getId());

        long now = Time.nowLong();

        List<Integer> process = Lists.newArrayList();
        List<UserDailyTaskLog> logs = UserDailyTaskService.instance.findByOwnerId(UserDailyTaskLog.class, user.getId());
        for (UserDailyTaskLog temp : logs) {
            process.add(temp.getIndex());
            process.add(temp.getFinishTimes());
        }

        List<Integer> rewardIndex = Lists.newArrayList(); // 所有已经领取的奖励
        for (int index : dailyTask.getIndexList()) {
            DailyTaskScoreConf conf = ConfigManager.getInstance().getDailyTaskScoreConfMap().get(index);
            for (DailyTaskScoreConf temp : ConfigManager.getInstance().getDailyTaskScoreConfMap().values()) {
                if (temp.getScoreGear() == conf.getScoreGear())
                    rewardIndex.add(temp.getId());
            }
        }
        RPCGetDailyTask.Response response = new RPCGetDailyTask.Response();
        response.timeLeft = (int) ((Time.startOfDay(now + Time.Day) - now) / 1000);
        response.currentScore = UserDailyTaskService.instance.getDailyScore(user);
        response.rewardIndex = rewardIndex;
        response.process = process;
        return response;
    }

    @RPCMethodAnnotation
    public void rewardDailyTask(RequestContext context, RPCRewardDailyTask.Request request) {
        UserInfo user = context.getUser();
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        int targetId = 0;

        DailyTaskScoreConf conf = ConfigManager.getInstance().getDailyTaskScoreConfMap().get(request.id);
        Assertion.isTrue(conf != null, RPCErrorType.ErrorDataError, "DailyTaskScoreConf %d not exists", request.id);
        
        UserDailyTaskService.instance.refreshAllDailyTask(user);

        UserDailyTask dailyTask = UserDailyTaskService.instance.findById(UserDailyTask.class, user.getId());
        int oldScoreGearCount = UserDailyTaskService.instance.computeRewardScoreGearCount(dailyTask.getIndexList());

        Assertion.isFalse(dailyTask.getIndexList().contains(conf.getId()), RPCErrorType.ErrorDataError, "user %d index %d already reward", user.getId(), conf.getId());

        int currentScore = UserDailyTaskService.instance.getDailyScore(user);

        Assertion.isTrue(conf.getScoreGear() <= currentScore, RPCErrorType.ErrorDataError, "user %d current score %d not enough to take box : %d", user.getId(), currentScore, conf.getId());

        for (DailyTaskScoreConf temp : ConfigManager.getInstance().getDailyTaskScoreConfMap().values()) {
            if (temp.getLevel() <= cityLevel && temp.getScoreGear() == conf.getScoreGear())
                targetId = temp.getId();
            if (temp.getScoreGear() == conf.getScoreGear())
                dailyTask.addFinishIndex(temp.getId());
        }
        Assertion.isTrue(targetId == request.id, RPCErrorType.ErrorDataError, "user %d request.id %d should be targetId %d", user.getId(), request.id, targetId);
        UserDailyTaskService.instance.update(dailyTask);
        int newScoreGearCount = UserDailyTaskService.instance.computeRewardScoreGearCount(dailyTask.getIndexList());
        UserNewMiniGameService.instance.processUnrivaledEmergencyEventAddTimes(user.getId(), oldScoreGearCount, newScoreGearCount);

        OperationDailyTaskRewardLog reward = UserDailyTaskService.instance.findOrCreatOperationDailyTaskReward(user.getId());
        reward.setIndexList(dailyTask.getIndexList());
        UserDailyTaskService.instance.update(reward);


        List<Reward> rewards = ConfigManager.getInstance().getDailyTaskScoreConfMap().get(conf.getId()).getRewards();
        RewardService.getInstance().giveRewards(user, rewards);

        CommonResponse.getUpdate(user.getId()).dailyTaskBox = UserDailyTaskService.instance.getUnRewardBoxSize(user);
    }

    @RPCMethodAnnotation
    public void updateApnToken(RequestContext context, RPCUpdateApnToken.Request request) {
        UserInfo user = context.getUser();
        if (!StringUtils.isEmpty(request.apn)) {
            PushNotificationService.instance.updateApnToken(user.getId(), request.apn);
        }
    }

    @RPCMethodAnnotation(auth = false)
    public void updateGcmToken(RequestContext context, RPCUpdateGcmToken.Request request) {
        if(request.userId == null){
            return;
        }
        UserInfo user = AccountService.instance.getUserInfo(request.userId);
        if (user != null && !StringUtils.isEmpty(request.gcm)) {
            PushNotificationService.instance.updateGcmToken(user.getId(), request.gcm);
        }
    }

    @RPCMethodAnnotation(auth = false)
    public void updateHuaWeiToken(RequestContext context, RPCUpdateHuaWeiToken.Request request) {
        if (request.userId == null) {
            return;
        }
        UserInfo user = AccountService.instance.getUserInfo(request.userId);
        if (user != null && !StringUtils.isEmpty(request.huaWeiToken)) {
            UpdatePushHuaWeiTokenEvent.submitEvent(user.getId(), request.huaWeiToken);
        }
    }

    @RPCMethodAnnotation(auth = false)
    public void updateGeTuiToken(RequestContext context, RPCUpdateGeTuiToken.Request request) {
        if (request.userId == null) {
            return;
        }
        UserInfo user = AccountService.instance.getUserInfo(request.userId);
        if (user != null && !StringUtils.isEmpty(request.geTuiToken)) {
            UpdatePushGeTuiTokenEvent.submitEvent(user.getId(), request.geTuiToken);
        }
    }

    @RPCMethodAnnotation
    public RPCUseSkill.Response useSkill(RequestContext context, RPCUseSkill.Request request) {
        RPCUseSkill.Response response = new RPCUseSkill.Response();
        response.extData = SkillService.instance.useSkill(context.getUser().getId(), request.gid);
        return response;
    }

    @RPCMethodAnnotation
    public RPCUpdateUserInfoExt.Response updateUserInfoExt(RequestContext context, RPCUpdateUserInfoExt.Request request) {
        UserInfo user = context.getUser();
        FunctionForbiddenManager.instance.check(user.getId(), FunctionForbiddenManager.USER_SIGNATURE);
        ChatService.instance.isValidToPush(user, RPCErrorType.ErrorCityLevelLimit);
        RPCUpdateUserInfoExt.Response response = new RPCUpdateUserInfoExt.Response();

        if (MessageAuditService.instance.needManualAudit() && MessageAuditService.instance.needAudit(user.getRegisterChannel(), user.getLoginChannel(), request.signature)) {
            if (!MessageAuditService.instance.checkContent(user.getId(), "userSignature", request.signature)) {
                    MessageAuditService.instance.addSignatureAudit(user, request.signature, true); // blocked
                    response.status = false;
                    return response;
            }
            else {
                MessageAuditService.instance.addSignatureAudit(user, request.signature, false); // pass        
            }
        }
        AccountExtService.instance.updateSignature(user, request.signature, true);
        response.status = true;
        return response;
    }

    @RPCMethodAnnotation
    public RPCCheckSignature.Response checkSignature(RequestContext context, RPCCheckSignature.Request request) {
        UserInfo user = context.getUser();
        RPCCheckSignature.Response msg = new RPCCheckSignature.Response();
        msg.invalidWords = BadWordManager.instance.getInvalidWords(user.getId(), request.signature);
        return msg;
    }
    
    @RPCMethodAnnotation
    public void updateUserAnonymousSendGift(RequestContext context, RPCUpdateUserAnonymousSendGift.Request request){
        UserInfo user = context.getUser();
        Assertion.isTrue(request.anonymous == 0 || request.anonymous == 1, RPCErrorType.ErrorDataError, "anonymous must be 0 or 1");
        AccountExtService.instance.updateAnonymousSendGift(user.getId(), request.anonymous);
    }

    @RPCMethodAnnotation
    public RPCCreateNewUser.Response createNewUser(RequestContext context, RPCCreateNewUser.Request request) {
        UserInfo user = context.getUser();
        
        if (ConstantConfig.audit_status == 1 || GSService.instance.isCNAuditServer(ConstantConfig.server_id)) {
            //审核服和国内包审核服都不做新用户限制
        } else {
            UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
            if (CreateNewUserManager.instance.isDeviceInWhitelist(ext)) {

            } else {
                List<Integer> lastCreateTimes = Lists.newArrayList(0);
                List<Long> ids = AccountService.instance.searchUserByDeviceId(user.getDeviceId());
                for (long userId : ids) {
                    UserInfo uInfo = AccountService.instance.getUserInfo(userId);
                    lastCreateTimes.add(uInfo.getCreateTime());
                }
                if (request.chooseServerId != null && request.chooseServerId != user.getFromServerId()) {
                    RPCGSCreateNewUser.Request gsReq = new RPCGSCreateNewUser.Request();
                    try {
                        RPCGSCreateNewUser.Response gsRsp = GSService.instance.tryForwardRequest(request.chooseServerId, gsReq, RPCGSCreateNewUser.Response.class);
                        lastCreateTimes.addAll(gsRsp.createTimeList);
                    } catch (Exception e) {

                    }
                }
                
                int lastCreateTime = GameUtility.max(lastCreateTimes);
                Assertion.isFalse(Time.nowInt() - lastCreateTime <= Time.Hour / 1000, RPCErrorType.ErrorCreateUserTimeLimit,
                        "create new user failed, current user create time < one hour");
            }
        }
        UserBindIDCard idcard = UserBindIDCardService.instance.getUserBindIDCard(user.getId());
        int inheritStatus = idcard == null ? 0 : idcard.getBind();
        String inheritPi = user.getPi();
        RPCSSOCreateNewUser.Response ssoResponse = SSOService.instance.createNewUser(user.getId(), request.chooseServerId, inheritStatus, inheritPi);
        Assertion.isFalse(StringUtils.isEmpty(ssoResponse.authKey), RPCErrorType.ErrorLoginFailed, "create new user from sso result error.");
        RPCCreateNewUser.Response response = new RPCCreateNewUser.Response();
        response.authKey = ssoResponse.authKey;
        response.userId = ssoResponse.userId;
        return response;
    }

    @RPCMethodAnnotation
    public void setUserTag(RequestContext context, RPCSetUserTag.Request request) {
        if (request.tags == null)
            return;
        UserInfo user = context.getUser();

        List<UserTag> tags = UserTagService.instance.findUserTags(user.getId());
        int maxTagNum = GlobalConf.instance.getMaxUserTagNum();
        if (FadeCardService.instance.hasFadeCard(user.getId())) {
            maxTagNum = GlobalConf.instance.getFadeCardUserTagNum();
        }
        if (PaymentService.instance.hasMonthCard(user.getId())) {
            maxTagNum = GlobalConf.instance.getMonthCardUserTagNum();
        }
        Assertion.isTrue(tags.size() <= maxTagNum, RPCErrorType.ErrorDataError, "user %d current tag size is %d ", tags.size());
        Map<Long, UserTag> tagsMap = Maps.newHashMap();
        for (UserTag tag : tags) {
            tagsMap.put(tag.getNodeId(), tag);
        }

        Assertion.isFalse(user.isJumpedCrossWar(), RPCErrorType.ErrorSTWarTag, "user %d join cross kingdom war or stwar", user.getId());

        for (ViewUserTag view : request.tags) {
            long nodeId = MapNode.toId(view.x, view.y);
            if (tagsMap.containsKey(nodeId)) {
                UserTag tag = tagsMap.get(nodeId);
                if (view.name != null)
                    tag.setName(GameUtility.filterSql(view.name));
                if (view.desc != null)
                    tag.setDescription(GameUtility.filterSql(view.desc));
                if (view.tag != null)
                    tag.setTag(view.tag);

                UserTagService.instance.update(tag);
            } else {
                UserTag tag = new UserTag();
                tag.setUserId(user.getId());
                tag.setNodeId(nodeId);
                if (view.name != null)
                    tag.setName(GameUtility.filterSql(view.name));
                if (view.desc != null)
                    tag.setDescription(GameUtility.filterSql(view.desc));
                if (view.tag != null)
                    tag.setTag(view.tag);
                UserTagService.instance.create(tag);

                tagsMap.put(nodeId, tag);
            }
        }
    }

    @RPCMethodAnnotation
    public void deleteUserTag(RequestContext context, RPCDeleteUserTag.Request request) {
        UserInfo user = context.getUser();

        List<UserTag> tags = UserTagService.instance.findUserTags(user.getId());
        Map<Long, UserTag> tagsMap = Maps.newHashMap();
        for (UserTag tag : tags) {
            tagsMap.put(tag.getId(), tag);
        }

        if (request.tags != null) {
            for (long id : request.tags) {
                UserTag tag = tagsMap.get(id);
                if (tag != null) {
                    UserTagService.instance.delete(tag);
                }

                CommonResponse.get(user.getId()).addDeleteView(ViewUserTag.class, id);
            }
        }
    }

    @RPCMethodAnnotation
    public RPCGetInviteList.Response getInviteList(RequestContext context, RPCGetInviteList.Request request) {
        UserInfo user = context.getUser();
        List<UserInvitee> inviteUsers = InviteService.instance.getUserInviteList(user.getId());
        RPCGetInviteList.Response response = new RPCGetInviteList.Response();
        List<Long> userIds = new ArrayList<Long>();
        for (UserInvitee invite : inviteUsers) {
            userIds.add(invite.getInviteeId());
        }
        RPCSSOGetUserInfo.Response userInfoResponse = SSOService.instance.getUserInfo(userIds);
        if (userInfoResponse != null) {
            response.users = userInfoResponse.users;
            for (ViewUserSimple userView : response.users) {
                for (UserInvitee userInvite : inviteUsers) {
                    if (userView.id == userInvite.getInviteeId()) {
                        userView.cityLevel = userInvite.getCityLevel();
                    }
                }
            }
        }
        return response;
    }

    @RPCMethodAnnotation
    public void setReviewPopType(RequestContext context, RPCSetReviewPopType.Request request) {
        UserInfo user = context.getUser();

        ReviewPopType popType = IdEnum.get(ReviewPopType.class, request.reviewPopType);

        UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(user.getId());
        if (userInfoExt != null) {
            userInfoExt.setReviewPopType(popType);
            userInfoExt.setReviewPopTime(Time.nowLong());
            AccountExtService.instance.update(userInfoExt);
        }

        if (popType == ReviewPopType.Vote) {
            SSOService.instance.updateReviewPop(user.getId());
        }

        UserReviewPop pop = UserReviewPopService.instance.findUserReviewPop(user.getId(), request.gid);
        if (pop != null && popType != ReviewPopType.Vote) {
            pop.setReviewPopType(popType);
            UserReviewPopService.instance.update(pop);
        }
    }

    @RPCMethodAnnotation
    public RPCReport.Response report(RequestContext context, RPCReport.Request request) {
        if (request.type == null || request.id == null || request.userId == null) {
            RPCReport.Response response = new RPCReport.Response();
            response.ok = 0;
            return response;
        }
        UserInfo user = context.getUser();

        ReportType reportType = IdEnum.get(ReportType.class, request.type);

        boolean exists = false;
        List<ReportInfo> reports = ReportService.instance.findByOwnerId(ReportInfo.class, user.getId());
        for (ReportInfo report : reports) {
            if (report.getReportId() == request.id && report.getReportType() == reportType && report.getReportedUserId() == request.userId) {
                exists = true;
                break;
            }
        }

        if (!exists) {
            if (reportType == ReportType.UserIcon) {
                OperateLogService.instance.recordIconLog(request.userId, 7, request.id, user.getId(), user.getAllianceId());
            }

            ReportInfo reportInfo = new ReportInfo();
            reportInfo.setUserId(user.getId());
            reportInfo.setReportId(request.id);
            reportInfo.setReportType(reportType);
            reportInfo.setReportedUserId(request.userId);

            ReportService.instance.create(reportInfo);

            ReportService.instance.checkOverLimit(reportType, request.id, request.userId);
        }

        RPCReport.Response response = new RPCReport.Response();
        response.ok = exists ? 0 : 1;
        return response;
    }

    @RPCMethodAnnotation
    public RPCUserShorterInviteUrl.Response getInviteUrl(RequestContext context, RPCUserShorterInviteUrl.Request request) {
        UserInfo user = context.getUser();
        RPCUserShorterInviteUrl.Response response = new RPCUserShorterInviteUrl.Response();
        response.shortUrl = InviteService.instance.createShorterInviteUrl(user.getId());
        return response;
    }

    @RPCMethodAnnotation
    public void updateUserIdfa(RequestContext context, RPCUpdateIDFA.Request request) {
        UserInfo user = context.getUser();
        SSOService.instance.bindIdfa(user.getId(), request.idfa, request.googleId);
    }

    @RPCMethodAnnotation
    public void modUserBanChat(RequestContext context, RPCModBanChat.Request request) {
        UserInfo user = context.getUser();
        if (GMService.instance.isChatWhiteUser(user)) {
            BanService.instance.SystemBanChat(request.userId, Time.nowInt() + GMService.instance.getGMBanChatTime(), BanChatType.All);
        }
    }

    @RPCMethodAnnotation
    public RPCGetCaptcha.Response getCaptcha(RequestContext context, RPCGetCaptcha.Request request) {
        Long lastRefreshCaptchaTime = (Long) context.getToken().getProperty("last_refresh_captcha_time");
        if (lastRefreshCaptchaTime != null && lastRefreshCaptchaTime > Time.nowLong() - GlobalConf.instance.getAntiBotCaptchaRefreshCD()) {
            throw RPCExceptions.error(RPCErrorType.ErrorFrequentOperation);
        }
        context.getToken().setProperty("last_refresh_captcha_time", Time.nowLong());
        UserInfo user = context.getUser();
        return AntiBotCaptchaService.instance.refreshCaptcha(user.getId());
    }

    @RPCMethodAnnotation
    public RPCCheckCaptcha.Response checkCaptcha(RequestContext context, RPCCheckCaptcha.Request request) {
        RPCCheckCaptcha.Response response = new RPCCheckCaptcha.Response();
        response.ok = AntiBotCaptchaService.instance.checkCaptcha(context.getUser().getId(), request.captchaToken);
        //        if (!response.ok) {
        //            Integer failedTime = (Integer) context.getToken().getProperty("captcha_fail_time");
        //            if (failedTime == null) {
        //                failedTime = 0;
        //            }
        //            if (failedTime > 10) {
        //                RPCTokenManager tokenManager = GameStorageManager.getInstance().getTokenManager();
        //                tokenManager.removeToken(context.getToken().getId());
        //                throw RPCExceptions.error(RPCErrorType.ErrorTokenInvalid, "captcha failed time limit " + context.getUser().getId() + " token " + context.getToken());
        //            }
        //            failedTime++;
        //            context.getToken().setProperty("captcha_fail_time", failedTime);
        //        }
        return response;
    }

    @RPCMethodAnnotation
    public void setMinTowerPower(RequestContext context, RPCSetMinTowerPower.Request request) {
        UserInfo user = context.getUser();
        int towerLevel = CityService.instance.getTowerLevel(user.getId());
        Assertion.isTrue(towerLevel >= GlobalConf.instance.getMinTowerLevel(), RPCErrorType.ErrorDataError, "user %d tower level %d", user.getId(), towerLevel);
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
        ext.setMinTowerPower(Math.min(GlobalConf.instance.getMaxTowerPower(), request.power));
        AccountExtService.instance.update(ext);
        CommonResponse.getUpdate(user.getId()).minTowerPower = ext.getMinTowerPower();
    }

    @RPCMethodAnnotation
    public void agreeUserTerm(RequestContext context, RPCAgreeUserTerm.Request request) {
        TutorialInfo tutorial = TutorialService.instance.findById(context.getUser().getId());
//        tutorial.setAgreeUserTerm(Time.nowInt());
        TutorialService.instance.update(tutorial);
    }

    @RPCMethodAnnotation
    public void shareLink(RequestContext context, RPCShareLink.Request request) {
        UserInfo user = context.getUser();
        int now = Time.nowInt();
        boolean needReward = AccountExtService.instance.hasShareLinkReward(user.getId());
        if (needReward) {
            Mails.sendShareLinkMail(user);

            Set<Long> all = Sets.newHashSet(AccountService.instance.searchUserByDeviceId(user.getDeviceId()));
            all.add(user.getId());
            for (long uid : all) {
                UserInfoExt ext = AccountExtService.instance.findUserInfoExt(uid);
                if (ext != null) {
                    ext.setShareLinkTime(now);
                    AccountExtService.instance.update(ext);
                }
                CommonResponse.getUpdate(uid).shareLink = AccountExtService.instance.hasShareLinkReward(uid) ? 1 : 0;
            }
        }

        try {
            RewardLog log = new RewardLog(0, 0, 0, String.valueOf(request.gid), String.valueOf(request.facebook ? 1 : 0), String.valueOf(needReward ? 1 : 0));
            log.setLogName("share_link");
            RequestContext.addRewardLog(user.getId(), log);
        } catch (Exception e) {
            LoggerService.error("add share link log error");
        }
    }

    @RPCMethodAnnotation
    public RPCUserIdCardCheck.Response bindIDCard(RequestContext context, RPCUserIdCardCheck.Request request) throws Exception {
        UserInfo user = context.getUser();
        RPCUserIdCardCheck.Response response = UserBindIDCardService.instance.bindIDCardNumber(user, request.name, request.IDNumber);
        return response;
    }

    @RPCMethodAnnotation
    public RPCGetIconBox.Response getIconBox(RequestContext context, RPCGetIconBox.Request request) {
        UserInfo user = context.getUser();
        //        UserAchieveService.instance.clearIconBoxTip(user.getId());
        RPCGetIconBox.Response resp = new RPCGetIconBox.Response();
        resp.iconBoxs = UserAchieveService.instance.getIconBoxs(user.getId());
        return resp;
    }

    @RPCMethodAnnotation
    public void removeIconBoxTip(RequestContext context, RPCRemoveIconBoxTip.Request request) {
        UserInfo user = context.getUser();
        UserIconService.instance.removeIconBoxTip(user.getId(), request.gid);
    }

    @RPCMethodAnnotation
    public void setIconBox(RequestContext context, RPCSetIconBox.Request request) {
        UserInfo user = context.getUser();
        int ib = request.iconBox == null ? 0 : request.iconBox;
        if (ib == 0) {
            UserIcon icon = UserIconService.instance.findUserIcon(user.getId());
            icon.setIconBox(ib);
            UserIconService.instance.update(icon);
            UserIconService.instance.clearIconBoxSkinBuff(user.getId());
        } else if (GlobalType.isIconBoxSkin(ib)) {
            List<CityBuff> buffs = CityBuffService.instance.findByOwnerId(CityBuff.class, user.getId());

            boolean setDefault = false;
            for (CityBuff buff : buffs) {
                if (GlobalType.isIconBoxSkin(buff.getGid()) && buff.getGid() == ib) {
                    buff.setDefaultSkin(true);
                    setDefault = true;
                    CityBuffService.instance.update(buff);
                    UserIconService.instance.removeIconBoxTip(user.getId(), ib);
                }
            }
            if (setDefault) {
                for (CityBuff buff : buffs) {
                    if (GlobalType.isIconBoxSkin(buff.getGid()) && buff.getGid() != ib && buff.isDefaultSkin()) {
                        buff.setDefaultSkin(false);
                        CityBuffService.instance.update(buff);
                    }
                }
            }
        } else {
            List<ViewIconBox> boxs = UserAchieveService.instance.getIconBoxs(user.getId());
            boolean unlock = false;
            for (ViewIconBox box : boxs) {
                if (box.iconBox == request.iconBox && box.unlock == 1) {
                    unlock = true;
                }
            }
            Assertion.isTrue(unlock, RPCErrorType.ErrorDataError, "user %d icon box %d is locked", user.getId(), request.iconBox);

            UserIcon icon = UserIconService.instance.findUserIcon(user.getId());
            icon.setIconBox(ib);
            UserIconService.instance.removeIconBoxTip(user.getId(), ib);
            UserIconService.instance.update(icon);
            UserIconService.instance.clearIconBoxSkinBuff(user.getId());
        }
        WorldUserManager.getInstance().refreshUser(user.getId());
        CommonResponse.updateUserSimpleView(user.getId());
        CommonResponse.getUpdate(user.getId()).iconBoxList = UserAchieveService.instance.getIconBoxs(user.getId());
    }

    @RPCMethodAnnotation
    public RPCQueryAchieve.Response queryAchieve(RequestContext context, RPCQueryAchieve.Request request) {
        UserInfo user = context.getUser();
        RPCQueryAchieve.Response resp = new RPCQueryAchieve.Response();
        resp.achieves = UserAchieveService.instance.createAchieveViewList(user.getId(), false);
        resp.totalStar = 0;
        resp.curStar = 0;
        for (ViewAchieve view : resp.achieves) {
            resp.totalStar += 5;
            resp.curStar += view.star;
        }
        return resp;
    }

    @RPCMethodAnnotation
    public void setMinAlliTowerPower(RequestContext context, RPCSetMinAlliTowerPower.Request request) {
        UserInfo user = context.getUser();
        int towerLevel = CityService.instance.getTowerLevel(user.getId());
        Assertion.isTrue(towerLevel >= GlobalConf.instance.getMinTowerLevel(), RPCErrorType.ErrorDataError, "user %d tower level %d", user.getId(), towerLevel);
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
        ext.setMinAlliTowerPower(Math.min(GlobalConf.instance.getMaxAlliTowerPower(), request.power));
        AccountExtService.instance.update(ext);
        CommonResponse.getUpdate(user.getId()).minAlliTowerPower = ext.getMinAlliTowerPower();
    }
    
    @RPCMethodAnnotation
    public void wearAchieve(RequestContext context, RPCWearAchieve.Request request) {
        UserInfo user = context.getUser();

        UserAchieve achieve = UserAchieveService.instance.findAchieve(user.getId(), IdEnum.get(GameEnums.AchieveCate.class, request.gid));
        Assertion.notNull(achieve, RPCErrorType.ErrorDataError, "error no this achieve. gid: %d", request.gid);
        AchieveConf conf = ConfigManager.getInstance().getAchieveConfMap().get(request.gid);
        int serverDay = Time.getDaysToNow(ActivityConfManager.instance.getServerLoopOpenTime());
        Assertion.isTrue(conf.getShowDay() <= serverDay, RPCErrorType.ErrorDataError, "achieve not show, can not wear.");
        boolean wear = request.wear == 1;

        if (achieve.getCate() == GameEnums.AchieveCate.GoldIsland) {
            if (wear) {
                UserAchieve silverIsland = UserAchieveService.instance.findAchieve(user.getId(), GameEnums.AchieveCate.SilverIsland);
                Assertion.isTrue(silverIsland.getStarCount() == 5, RPCErrorType.ErrorDataError, "can not wear goldIsland.");
                achieve.setWear(true);
                silverIsland.setWear(false);
                UserAchieveService.instance.update(achieve);
                UserAchieveService.instance.update(silverIsland);
            } else {
                achieve.setWear(false);
                UserAchieveService.instance.update(achieve);
            }
        } else if (achieve.getCate() == GameEnums.AchieveCate.SilverIsland) {
            if (wear && achieve.getStarCount() == 5) {
                UserAchieve goldAchieve = UserAchieveService.instance.findAchieve(user.getId(), GameEnums.AchieveCate.GoldIsland);
                goldAchieve.setWear(true);
                achieve.setWear(false);
                UserAchieveService.instance.update(achieve);
                UserAchieveService.instance.update(goldAchieve);
            } else {
                achieve.setWear(wear);
                UserAchieveService.instance.update(achieve);
            }
        } else {
            if (wear) {
                Assertion.isTrue(achieve.getStarCount() >= conf.getWearStar(), RPCErrorType.ErrorDataError, "user %d achieve %d wear error, start num less than 1", user.getId(), request.gid);
            }
            achieve.setWear(wear);
            UserAchieveService.instance.update(achieve);
        }

        List<UserAchieve> achs = UserAchieveService.instance.findAchieves(user.getId());

        int wearNum = 0;
        for (UserAchieve ach : achs) {
            wearNum += ach.isWear() ? 1 : 0;
        }
        Assertion.isTrue(wearNum <= GlobalConf.instance.getMaxWearAchieveNum(), RPCErrorType.ErrorMaxWearAchieveNum, "user %d wear achieve %d in max num", user.getId(), request.gid);
    }
    
    @RPCMethodAnnotation
    public RPCConfirmGdpr.Response confirmGdpr(RequestContext context, RPCConfirmGdpr.Request request) {
        boolean agree = request.agree;
        UserInfo user = context.getUser();
        if (agree) {
            user.setAgreeGdpr(true);
            AccountService.instance.update(user);
            CommonResponse.getUpdate(user.getId()).openConfirmGdpr = false;
            return new RPCConfirmGdpr.Response();
        } else {
            user.setAgreeGdpr(false);
            AccountService.instance.update(user);
            RPCConfirmGdpr.Response response = new RPCConfirmGdpr.Response();
            response.closeClient = true;
            return response;
        }
    }
    
    @RPCMethodAnnotation
    public RPCSetOpenFunctionStep.Response setOpenFunctionStep(RequestContext context, RPCSetOpenFunctionStep.Request request) {
        int step = request.step;
        UserInfo user = context.getUser();
        UserOpenFunction openFunction = AccountService.instance.findUserOpenFunction(user.getId());
        openFunction.addStep(step);
        AccountService.instance.update(openFunction, true);
        RPCSetOpenFunctionStep.Response response = new RPCSetOpenFunctionStep.Response();
        response.step = step;
        return response;
    }
    
    @RPCMethodAnnotation
    public RPCRewardWorldStage.Response rewardWorldStage(RequestContext context, RPCRewardWorldStage.Request request){
        int stage = request.stage;
        UserInfo user = context.getUser();
       
        Assertion.isTrue(user.getWorldStageReward() < stage, RPCErrorType.ErrorDataError, "user %d has reward world stage %d", user.getId(),stage);
        WorldStage worldStage = WorldStageManager.getInstance().getStageRead();
        Assertion.isTrue((stage-1) == worldStage.getStageLevel(), RPCErrorType.ErrorDataError, "stage not right current stage %d reward stage {}",worldStage.getStageLevel(), stage);
        
        WorldStageConf worldStageConf = ConfigManager.getInstance().getWorldStageConf(stage-1);
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(user.getId());
        Assertion.isTrue(worldUser.getCityLevel()+1 >= worldStageConf.getRewardLevelLimit(), RPCErrorType.ErrorDataError, "cityLevel not enough");
        RewardService.getInstance().giveRewards(user, worldStageConf.getWorldStageReward());
        
        user.setWorldStageReward(stage);
        AccountService.instance.update(user);
        
        CommonResponse.getUpdate(user.getId()).worldStageReward = stage;
        
        RPCRewardWorldStage.Response response = new RPCRewardWorldStage.Response();
        response.success = true;
        response.items = worldStageConf.getWorldStageReward();
        
        
        return response;
    }

    @RPCMethodAnnotation
    public void rewardWorldMission(RequestContext context, RPCRewardWorldMission.Request request) {
        int stage = request.stage;
        UserInfo user = context.getUser();
        WorldStage worldStage = WorldStageManager.getInstance().getStageRead();
        Assertion.isTrue(stage == worldStage.getStageLevel(), RPCErrorType.ErrorDataError, "stage not right current stage %d reward stage %d",worldStage.getStageLevel(), stage);

        List<WorldMission> missionList = WorldStageService.instance.getAllWorldMissions(worldStage);
        Map<Long, UserWorldMission> userWorldMissions = WorldStageService.instance.findOrCreateUserWorldMissions(user.getId(), user.getCreateTime(), missionList);
        UserWorldMission userWorldMission = userWorldMissions.getOrDefault(request.gid, null);
        Assertion.notNull(userWorldMission, RPCErrorType.ErrorDataError, "rewardWorldMission user %d world mission gid %d return null db entry", user.getId(), request.gid);
        
        Map<Long, WorldMission> missionMap = WorldStageService.instance.getAllWorldMissionsMap(worldStage);
        WorldMission mission = missionMap.getOrDefault(request.gid, null);
        Assertion.notNull(mission, RPCErrorType.ErrorDataError, "rewardWorldMission user %d world mission gid %d null entity", user.getId(), request.gid);
        WorldMissionConf missionConf = ConfigManager.getInstance().getWorldMissionConfMap().get((int)request.gid);
        Assertion.notNull(missionConf, RPCErrorType.ErrorDataError, "rewardWorldMission user %d world mission gid %d null conf", user.getId(), request.gid);
        Assertion.notNull(request.indices, RPCErrorType.ErrorDataError, "rewardWorldMission user %d request indices == null", user.getId());
        List<TypeCount> rewardConditions = missionConf.getRewardConditions();
        
        for (int index : request.indices) {
            Assertion.isTrue(index >= 1 && index <= 5, RPCErrorType.ErrorDataError, "rewardWorldMission user %d index %d invalid", user.getId(), index);
            TypeCount typeCount= rewardConditions.get(index -1);
            Assertion.isTrue(typeCount.type == 1, "only support reward user type 1!");
            int rewardCityLevel = typeCount.count - 1;
            
            int curStatus;
            List<Reward> rewards;
            switch (index) {
            case 1:
                curStatus = WorldStageService.instance.getRewardStatus(user.getId(), mission.getTarget1FinishTime(), rewardCityLevel, userWorldMission.getTarget1Rewarded());
                rewards = RewardUtil.multiRewards(missionConf.getReward1(), mission.getRewardRatio());
                Assertion.isTrue(curStatus == GameEnums.RewardStatus.notReceived.id(), RPCErrorType.ErrorDataError, "rewardWorldMission user %d reward gid %d status %d", user.getId(), request.gid, curStatus);
                RewardService.getInstance().giveRewards(user, rewards);
                userWorldMission.setTarget1Rewarded(true);
                WorldStageService.instance.update(userWorldMission);
                break;
            case 2:
                curStatus = WorldStageService.instance.getRewardStatus(user.getId(), mission.getTarget2FinishTime(), rewardCityLevel, userWorldMission.getTarget2Rewarded());
                rewards = RewardUtil.multiRewards(missionConf.getReward2(), mission.getRewardRatio());
                Assertion.isTrue(curStatus == GameEnums.RewardStatus.notReceived.id(), RPCErrorType.ErrorDataError, "rewardWorldMission user %d reward gid %d status %d", user.getId(), request.gid, curStatus);
                RewardService.getInstance().giveRewards(user, rewards);
                userWorldMission.setTarget2Rewarded(true);
                WorldStageService.instance.update(userWorldMission);
                break;
            case 3:
                curStatus = WorldStageService.instance.getRewardStatus(user.getId(), mission.getTarget3FinishTime(), rewardCityLevel, userWorldMission.getTarget3Rewarded());
                Assertion.isTrue(curStatus == GameEnums.RewardStatus.notReceived.id(), RPCErrorType.ErrorDataError, "rewardWorldMission user %d reward gid %d status %d", user.getId(), request.gid, curStatus);
                rewards = RewardUtil.multiRewards(missionConf.getReward3(), mission.getRewardRatio());
                RewardService.getInstance().giveRewards(user, rewards);
                userWorldMission.setTarget3Rewarded(true);
                WorldStageService.instance.update(userWorldMission);
                break;
            case 4:
                curStatus = WorldStageService.instance.getRewardStatus(user.getId(), mission.getTarget4FinishTime(), rewardCityLevel, userWorldMission.getTarget4Rewarded());
                rewards = RewardUtil.multiRewards(missionConf.getReward4(), mission.getRewardRatio());
                Assertion.isTrue(curStatus == GameEnums.RewardStatus.notReceived.id(), RPCErrorType.ErrorDataError, "rewardWorldMission user %d reward gid %d status %d", user.getId(), request.gid, curStatus);
                RewardService.getInstance().giveRewards(user, rewards);
                userWorldMission.setTarget4Rewarded(true);
                WorldStageService.instance.update(userWorldMission);
                break;
            case 5:
                curStatus = WorldStageService.instance.getRewardStatus(user.getId(), mission.getTarget5FinishTime(), rewardCityLevel, userWorldMission.getTarget5Rewarded());
                rewards = RewardUtil.multiRewards(missionConf.getReward5(), mission.getRewardRatio());
                Assertion.isTrue(curStatus == GameEnums.RewardStatus.notReceived.id(), RPCErrorType.ErrorDataError, "rewardWorldMission user %d reward gid %d status %d", user.getId(), request.gid, curStatus);
                RewardService.getInstance().giveRewards(user, rewards);
                userWorldMission.setTarget5Rewarded(true);
                WorldStageService.instance.update(userWorldMission);
                break;
            default:
                LoggerService.error("rewardWorldMission user {} world mission reward error! index error! index {}", user.getId(), index);
                break;
            }
        }
        WorldStageService.instance.checkWorldMissionCanReward(user.getId());
    }
    
    @RPCMethodAnnotation
    public RPCCommitClientError.Response saveClientError(RequestContext context, RPCCommitClientError.Request request) {
        UserInfo user = context.getUser();
        if (!StringUtils.isEmpty(request.errStr)) {
            ClientError ce = new ClientError();
            ce.setUserId(user.getId());
            ce.setData(request.errStr);
            ce.setTime(Time.nowInt());
            AccountService.instance.createClientError(ce);
        }
        return new RPCCommitClientError.Response();
    }

    @RPCMethodAnnotation
    public RPCCommitClientErrorNew.Response saveClientError(RequestContext context, RPCCommitClientErrorNew.Request request) {
        UserInfo user = context.getUser();
        if (!StringUtils.isEmpty(request.errStr)) {
            ClientErrorNew ce = new ClientErrorNew();
            ce.setUserId(user.getId());
            ce.setData(request.errStr);
            ce.setType(request.type);
            ce.setTime(Time.nowInt());
            AccountService.instance.createClientErrorNew(ce);
        }
        return new RPCCommitClientErrorNew.Response();
    }

    @RPCMethodAnnotation
    public void updateBanSim(RequestContext context, RPCUpdateBanSim.Request request) {
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(context.getUser().getId());
        if (ext != null) {
            ext.setBanSim(request.banSim);
            AccountExtService.instance.update(ext);
        }
        if (ext != null && request.banComputer != null) {
            ext.setBanComputer(request.banComputer);
            AccountExtService.instance.update(ext);
        }
        if (ext != null && request.licu1 != null) {
            ext.setLicu1(request.licu1);
            AccountExtService.instance.update(ext);
        }
    }
    
    @RPCMethodAnnotation
    public void updateHideWar(RequestContext context, RPCUpdateHideWar.Request request) {
        UserInfo user = context.getUser();
        UserSwitch userSwitch = UserSwitchService.instance.findByUserId(user.getId());
        userSwitch.setHideWarTypes(request.list);
        UserSwitchService.instance.update(userSwitch);
        CommonResponse.getUpdate(user.getId()).hideWarTypes = userSwitch.getHideWarTypes();
    }

    @RPCMethodAnnotation
    public RPCQueryComebackReward.Response queryComebackReward(RequestContext context, RPCQueryComebackReward.Request request) {
        UserInfo user = context.getUser();
        UserPushCallback pushCallback = SystemPushNotificationService.instance.getUserPushCallback(user.getId());
        Assertion.isTrue(pushCallback != null, RPCErrorType.ErrorDataError, "UserPushCallback %d not exists", user.getId());
        if(pushCallback.getComebackState() != 1){
            RPCQueryComebackReward.Response response = new RPCQueryComebackReward.Response();
            response.rewards = new ArrayList<Reward>();
            return response;
        }
        int cityLevel = pushCallback.getComebackCityLevel();
        ComebackGameRewardConf conf = ConfigManager.getInstance().getComebackGameRewardConfMap().get(cityLevel);
        if(conf == null){
            RPCQueryComebackReward.Response response = new RPCQueryComebackReward.Response();
            response.rewards = new ArrayList<Reward>();
            return response;
        }
        
        RPCQueryComebackReward.Response response = new RPCQueryComebackReward.Response();
        response.rewards = conf.getRewards();
        
        return response;
    }
    
    @RPCMethodAnnotation
    public RPCGetComebackReward.Response getComebackReward(RequestContext context, RPCGetComebackReward.Request request) {
        UserInfo user = context.getUser();
        UserPushCallback pushCallback = SystemPushNotificationService.instance.getUserPushCallback(user.getId());
        Assertion.isTrue(pushCallback != null, RPCErrorType.ErrorDataError, "UserPushCallback %d not exists", user.getId());
        Assertion.isTrue(pushCallback.getComebackState() == 1, RPCErrorType.ErrorDataError, "comebackState  %d not 1", user.getId());
        
        int cityLevel = pushCallback.getComebackCityLevel();
        ComebackGameRewardConf conf = ConfigManager.getInstance().getComebackGameRewardConfMap().get(cityLevel);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError,"ComebackGameRewardConf is null citylevel=%d",cityLevel);
        RewardService.getInstance().giveRewards(user, conf.getRewards());
        pushCallback.setComebackState(2);
        SystemPushNotificationService.instance.update(pushCallback);
        
        UserPushCallbackLog log = SystemPushNotificationService.instance.getLastUserPushCallbackLog(user.getId());
        if(log != null && log.getRewardState() == 1){
            log.setRewardState(2);
            SystemPushNotificationService.instance.update(log);
        }
                
        RPCGetComebackReward.Response response = new RPCGetComebackReward.Response();
        response.comebackState = pushCallback.getComebackState();
        response.rewards = conf.getRewards();
        
        return response;
    }
    
    
    @RPCMethodAnnotation
    public RPCDoAssistantOp.Response doAssistantOp(RequestContext context, RPCDoAssistantOp.Request request) {
        UserInfo user = context.getUser();
        UserSwitch userSwitch = UserSwitchService.instance.findByUserId(user.getId());
        if (request.opType == 2) {
            userSwitch.setAssistantList(request.assistantList);
            UserSwitchService.instance.update(userSwitch);
        }
        RPCDoAssistantOp.Response resp = new RPCDoAssistantOp.Response();
        resp.assistantList = userSwitch.getAssistantList();
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCGetRecommendServer.Response getRecommendServer(RequestContext context, RPCGetRecommendServer.Request request) {
        UserInfo user = context.getUser();
        RPCSSOGetRecommendServer.Response ssoRsp = SSOService.instance.getRecommendServer(user.getId());
        RPCGetRecommendServer.Response resp = new RPCGetRecommendServer.Response();
        resp.list = ssoRsp.list;
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCIdCardBindToGSSvr.Response idCardBindToGSSvr(RequestContext context, RPCIdCardBindToGSSvr.Request request) throws Exception {
        UserInfo user = context.getUser();
        String pi = GameUtility.filterSqlComment(request.pi);
        RPCIdCardBindToGSSvr.Response response = new RPCIdCardBindToGSSvr.Response();
        UserBindIDCardService.instance.checkAndSetBind(user, request.status, pi);
        return response;
    }

    @RPCMethodAnnotation
    public void uraniumcardPopup(RequestContext context, RPCUraniumcardPopup.Request request) {
        UserInfo user = context.getUser();
        UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(user.getId());
        userInfoExt.setUraniumcardPopup(true);
        AccountExtService.instance.update(userInfoExt);
        CommonResponse.getUpdate(user.getId()).uraniumcardPopup = userInfoExt.isUraniumcardPopup();
    }

    @RPCMethodAnnotation
    public RPCDoSafeCodeOp.Response doSafeCodeOp(RequestContext context, RPCDoSafeCodeOp.Request request) {
        RPCDoSafeCodeOp.Response resp = new RPCDoSafeCodeOp.Response();
        UserInfo user = context.getUser();
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
        UserSafeCode safeCode = UserSafeCodeService.instance.findSafeCode(user.getId());

        String tagDesc = "";
        //1:查询
        if (request.opType == 1) {

        } else if (request.opType == 2) {
            //2:修改登陆密码,安全密码
            int safeCodeId = request.safeCodeId == null ? 0 : request.safeCodeId;
            String safeCodeStr = request.safeCodeStr == null ? "" : request.safeCodeStr.trim().toLowerCase();
            String loginCodeStr = request.loginCodeStr == null ? "" : request.loginCodeStr.trim().toLowerCase();
            String oldSafeCodeStr = request.oldSafeCodeStr == null ? "" : request.oldSafeCodeStr.trim().toLowerCase();

            if (safeCode.getSafeCodeId() == 0) {
                Assertion.isTrue(ConfigManager.getInstance().getSafeCodeConfMap().containsKey(safeCodeId), "user %d safe code id error", user.getId());
                Assertion.isFalse(Strings.isNullOrEmpty(safeCodeStr), RPCErrorType.ErrorDataError, "user %d safe code error", user.getId());
                Assertion.isTrue(UserSafeCodeService.instance.isValidAZ09(loginCodeStr), RPCErrorType.ErrorDataError, "user %d login code error", user.getId());
                safeCode.setSafeCodeId(safeCodeId);
                safeCode.setSafeCode(safeCodeStr);
                safeCode.setLoginCode(loginCodeStr);
                safeCode.setSafeDevice(ext.getCurrentDeviceId());
                safeCode.setUseSafeCode(true);
            } else {
                Assertion.isTrue(safeCode.getSafeCode().equalsIgnoreCase(oldSafeCodeStr), RPCErrorType.ErrorOldSafeCodeNotSame, "user %d old safe code error", user.getId());
                if (!Strings.isNullOrEmpty(safeCodeStr)) {// 设置新问题密码
                    Assertion.isTrue(ConfigManager.getInstance().getSafeCodeConfMap().containsKey(safeCodeId), RPCErrorType.ErrorDataError, "user %d safe code id error", user.getId());
                    safeCode.setSafeCodeId(safeCodeId);
                    safeCode.setSafeCode(safeCodeStr);
                }
                if (!Strings.isNullOrEmpty(loginCodeStr)) {// 设置新登陆密码
                    safeCode.setLoginCode(loginCodeStr);
                }
                safeCode.setSafeDevice(ext.getCurrentDeviceId());
                safeCode.setUseSafeCode(true);
            }
            tagDesc = "open";
        } else if (request.opType == 3) {
            //3:验证登陆密码
            int dateId = OperateLogService.instance.getDateId(Time.nowLong());
            String loginDevice = AccountExtService.instance.getCurrentDeviceId(user.getId());
            UserLoginCodeErr loginErr = UserSafeCodeService.instance.findLoginCodeErr(user.getId(), dateId, loginDevice);
            if (loginErr == null) {
                loginErr = new UserLoginCodeErr();
                loginErr.setUserId(user.getId());
                loginErr.setDeviceId(loginDevice);
                loginErr.setDateId(dateId);
                loginErr.setErrNum(0);
                UserSafeCodeService.instance.createLoginCodeErr(loginErr);
            }
            String loginCodeStr = request.loginCodeStr.trim().toLowerCase();
            if (loginErr.getErrNum() >= GlobalConf.instance.getLoginCodeErrNum()) {
                WorldMessageManager.instance.send(user.getId(), AlliBattleService.instance.getTcpForwardErrorResponse(request.commonRequest.sid, request.getAction(), Time.nowLong(),
                        RPCErrorType.ErrorLoginCodeVertifyLimit));
                resp.dropResp = true;
            } else {
                if (safeCode.getLoginCode().equals(loginCodeStr)) {
                    safeCode.setSafeDevice(ext.getCurrentDeviceId());
                    safeCode.setUseSafeCode(true);
                    loginErr.clearErr();
                    UserSafeCodeService.instance.updateLoginCodeErr(loginErr);
                    tagDesc = "open";
                } else {
                    loginErr.logErr();
                    UserSafeCodeService.instance.updateLoginCodeErr(loginErr);
                    WorldMessageManager.instance.send(user.getId(), AlliBattleService.instance.getTcpForwardErrorResponse(request.commonRequest.sid, request.getAction(), Time.nowLong(),
                            RPCErrorType.ErrorLoginCodeNotSame));
                    resp.dropResp = true;
                }
            }
        } else if (request.opType == 4) {
            //4:打开或关闭登陆密码
            String oldSafeCodeStr = request.oldSafeCodeStr == null ? "" : request.oldSafeCodeStr.trim().toLowerCase();
            String loginCodeStr = request.loginCodeStr == null ? "" : request.loginCodeStr.trim().toLowerCase();
            Assertion.isTrue(safeCode.getSafeCode().equalsIgnoreCase(oldSafeCodeStr), RPCErrorType.ErrorOldSafeCodeNotSame, "user %d old safe code error", user.getId());

            if (safeCode.isUseSafeCode()) {
                safeCode.setUseSafeCode(false);
                tagDesc = "close";
            } else {
                Assertion.isTrue(UserSafeCodeService.instance.isValidAZ09(loginCodeStr), RPCErrorType.ErrorDataError, "user %d login code error", user.getId());
                Assertion.isTrue(safeCode.getSafeCode().length() > 0, RPCErrorType.ErrorDataError, "user %d safe code is empty", user.getId());
                Assertion.isTrue(safeCode.getLoginCode().length() > 0, RPCErrorType.ErrorDataError, "user %d login code is empty", user.getId());
                safeCode.setUseSafeCode(true);
                safeCode.setLoginCode(loginCodeStr);
                safeCode.setSafeDevice(ext.getCurrentDeviceId());
                tagDesc = "open";
            }
        } else if (request.opType == 5) {
            //5,使用和平守护8小时
            CityBuff protectBuff = CityBuffService.instance.findBuff(user.getId(), GlobalType.itemProtect);
            if (protectBuff != null) {
                Assertion.isTrue(protectBuff.getExpireTime() <= Time.nowLong() + 4 * Time.Hour, RPCErrorType.ErrorSafeCodeProtectLimit, "user %d safe code protect limit err", user.getId());
            }
            int protectCount = ItemService.instance.getItemCount(user.getId(), GlobalType.itemProtect.id(), 1);
            ItemService.instance.useItem(user, protectCount == 0, GlobalType.itemProtect.id(), 1);
            tagDesc = "shield";
        }
        UserSafeCodeService.instance.update(safeCode);
        CommonResponse.getUpdate(user.getId()).safeCodeFlag = UserSafeCodeService.instance.getSafeCodeFlag(user.getId());
        UserSafeCodeService.instance.addOperateLog(safeCode, tagDesc);
        resp.safeCodeId = safeCode.getSafeCodeId();
        resp.safeCodeList = Lists.newArrayList();
        for (SafeCodeConf conf : ConfigManager.getInstance().getSafeCodeConfMap().values()) {
            ViewSafeCodeText view = new ViewSafeCodeText();
            view.safeCodeId = conf.getId();
            view.safeCodeStr = conf.getText(user.getLanguage());
            resp.safeCodeList.add(view);
        }
        return resp;
    }
    
    @RPCMethodAnnotation
    public void checkBadWords(RequestContext context, RPCRemoveBadWords.Request request) {
        List<String> badWords = BadWordManager.instance.getInvalidWords(context.getUser().getId(), request.str);
        Assertion.isTrue(badWords.size() == 0, RPCErrorType.ErrorSignatureInvalid, "find bad word in title! content=%s, badWords=%s", request.str, JsonUtils.toString(badWords));
    }
    
    @RPCMethodAnnotation
    public void vnAuthBind(RequestContext context, RPCVNAuthBind.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(ChannelUtil.isVNChannel(user.getLoginChannel()) || ChannelUtil.isDevChannle(user.getLoginChannel()), RPCErrorType.ErrorDataError, "user %d not vn user", user.getId());
        RPCSSOVNAuthCreate.Request req = new RPCSSOVNAuthCreate.Request();
        if (request.userId != null) {
            req.userId = request.userId;
        } else {
            req.userId = user.getId();
        }
        req.name = request.name;
        req.password = request.password;
        req.email = request.email;
        req.phone = request.phone;
        SSOService.instance.callSSO(req, RPCSSOVNAuthCreate.Response.class);
    }

    @RPCMethodAnnotation
    public RPCVNVerify.Response vnVerify(RequestContext context, RPCVNVerify.Request request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(ChannelUtil.isVNChannel(user.getLoginChannel()) || ChannelUtil.isDevChannle(user.getLoginChannel()), RPCErrorType.ErrorDataError, "user %d not vn user", user.getId());
        RPCSSOVNVerify.Request req = new RPCSSOVNVerify.Request();
        req.userId = user.getId();
        req.verify = request.verify;
        RPCSSOVNVerify.Response response = SSOService.instance.callSSO(req, RPCSSOVNVerify.Response.class);
        RPCVNVerify.Response resp = new RPCVNVerify.Response();
        resp.verifySuccess = response.verifySucc;
        return resp;
    }
    
    @RPCMethodAnnotation
    public void appsFlyerConversionData(RequestContext context, RPCAppsFlyerConversionData.Request request) {
        UserInfo user = context.getUser();
        GameStorageManager storageManager = AccountService.instance.getStorageManager();
        
        String str = request.conversionData;
        if (str.contains("\"af_ad\"=\"ad_name\"")) {
            str = str.replace("\"af_ad\"=\"ad_name\"", "\"af_ad\":\"ad_name\"");
        }
        UserAppsFlyerConversionData data = storageManager.getCross(UserAppsFlyerConversionData.class, user.getId());
        if (data == null) {
            data = new UserAppsFlyerConversionData();
            data.setUserId(user.getId());
            data.setData(str);
            storageManager.create(data);
        } else {
            data.setData(str);
            storageManager.update(data);
        }
    }
    
    @RPCMethodAnnotation
    public RPCCommPanelInfo.Response queryPanelInfo(RequestContext context, RPCCommPanelInfo.Request request) {
        UserInfo user = context.getUser();
        CommonPopPanelActivityConf activityConf = CommonPopPanelActivityManager.instance.getCurrentConf(request.subType);
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user %d CommonPopPanelActivityConf is null.", user.getId());
        ViewCommonPopPanel panelView = null;
        boolean popPanel = false;
        switch (IdEnum.get(GameEnums.PanelType.class, request.subType)) {
            case City: {
                popPanel = true;
                break;
            }
            case Celebration:
            case HeroSkin: {
                popPanel = CommonPopPanelActivityService.instance.recordTimes(user, request.subType);
                break;
            }
        }
        if (popPanel) {
            panelView = CommonPopPanelActivityService.instance.getPanelView(user, request.subType);
        }
        Assertion.notNull(panelView, RPCErrorType.ErrorDataError, "user %d ViewCommonPopPanel is null.", user.getId());
        RPCCommPanelInfo.Response response = new RPCCommPanelInfo.Response();
        response.viewCommonPopPanel = panelView;
        return response;
    }

    @RPCMethodAnnotation
    public RPCPopPanelRecTimes.Response popPanelRecTimes(RequestContext context, RPCPopPanelRecTimes.Request request) {
        UserInfo user = context.getUser();
        int type = request.type == null ? 0 : request.type;
        Response response = new RPCPopPanelRecTimes.Response();
        GameEnums.ActivityType actType = (GameEnums.ActivityType) IdEnum.tryGet(GameEnums.ActivityType.class, type);
        if (actType != null) {
            switch (actType) {
                case PopPanel:
                    response.popPanelList = PopPanelActivityService.instance.popPanelTimes(user, request.click);
                    break;
                case PopPanelSuit:
                    PopPanelSuitActivityService.instance.popWindow(user);
                    break;
                case SurpriseBox:
                    SurpriseBoxService.getInstance().popSurpriseBox(user.getId());
                    break;
                default:
                    LoggerService.debug("user %d popPanelRecTimes type %d.", user.getId(), type);
            }
        } else {
            LoggerService.debug("user %d popPanelRecTimes 1.3.885 type %d ok.", user.getId(), type);
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCGSDestroyIos.Response gsDestroy(RequestContext context, RPCGSDestroyIos.Request request) {
        UserInfo user = context.getUser();
        Assertion.notNull(request.destroyType, RPCErrorType.ErrorDataError, "user {} destroy account type param error", user.getId());
        if (request.destroyType == 1) { // 1:确定注销
            Assertion.isFalse(user.hasAlliance(), RPCErrorType.ErrorDataError, "user {} destroy account must not join alliance", user.getId());
            Assertion.isTrue(ValveManager.instance.isOpenDestoryIos(user) || ValveManager.instance.isOpenDestoryGoogle(user), RPCErrorType.ErrorDataError, "user {} destroy account function not open", user.getId());
            Assertion.isTrue(user.getDestroyIosState() == DestroyIosState.None, RPCErrorType.ErrorDataError, "user {} destroy account already", user.getId());

            user.setDestroyIosState(DestroyIosState.WaitDestroy);
            user.setDestroyIosTime(Time.nowInt());
            AccountService.instance.updateOnly(user);
        } else if (request.destroyType == 2) { // 2:取消注销
            Assertion.isTrue(user.getDestroyIosState() == DestroyIosState.WaitDestroy, RPCErrorType.ErrorDataError, "user {} destroy account already", user.getId());
            user.setDestroyIosState(DestroyIosState.None);
            user.setDestroyIosTime(0);
            AccountService.instance.updateOnly(user);
        }

        RPCGSDestroyIos.Response response = new RPCGSDestroyIos.Response();
        response.destroyIosState = user.getDestroyIosState().id();
        response.destroyIosTime = user.getDestroyIosTime();
        return response;
    }
    
    @RPCMethodAnnotation
    public void updateServerAuthChannels(RequestContext context, RPCUpdateServerAuthChannels.Request request) {
    	UserInfo user = context.getUser();
        if (user != null && !StringUtils.isEmpty(request.channels)) {
            UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(user.getId());
            if(userInfoExt != null) {
            	userInfoExt.setOpenServerAuthChannels(request.channels);
            	AccountExtService.instance.update(userInfoExt);
            }
        }
    }

    @RPCMethodAnnotation
    public void setUserSwitchValue(RequestContext context, RPCSetUserSwitchValue.Request request) {
        List<Integer> switchList = request.switches;
        if (switchList == null || switchList.isEmpty()) {
            return;
        }
        UserInfo user = context.getUser();
        UserSwitch userSwitch = UserSwitchService.instance.findByUserId(user.getId());
        for (int idx = 0; idx < switchList.size(); idx += 3) {
            int gid = switchList.get(idx);
            Assertion.isTrue(GlobalType.isSwitch(gid), RPCErrorType.ErrorDataError, "user %d switch id %d not exists in xml config", user.getId(), gid);
            int open = switchList.get(idx + 1);
            int val = switchList.get(idx + 2);
            if (gid == GlobalType.switchTroopAndBattle2.id()) {
                UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(user.getId());
                userInfoExt.setAttackerPowerLimit(Math.min(val, GlobalConf.instance.getNoticeAttackerPower()));
                AccountExtService.instance.update(userInfoExt);
                CommonResponse.getUpdate(user.getId()).noticeAttackerPower = userInfoExt.getAttackerPowerLimit();
            }
            userSwitch.getSwitches().put(gid, open);
        }
        UserSwitchService.instance.update(userSwitch);
        CommonResponse.getUpdate(user.getId()).switches = UserSwitchService.instance.getUserSwithList(user.getId());
    }

    @RPCMethodAnnotation
    public void packageGiftPopup(RequestContext context, RPCPackageGiftPop.Request request) {
        UserInfo user = context.getUser();
        UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(user.getId());
        userInfoExt.setLastPackagePopTime(Time.nowLong());
        AccountExtService.instance.update(userInfoExt);
    }

    @RPCMethodAnnotation
    public void updateOsArch(RequestContext context, RPCUpdateOsArch.Request request) {
        UserInfo user = context.getUser();
        UserOsArchLog log = new UserOsArchLog();
        log.setUserId(user.getId());
        log.setStateIdx(request.osArch);
        log.setStateStr(request.osArchStr);
        AccountService.instance.getStorageManager().create(log);
    }
}
