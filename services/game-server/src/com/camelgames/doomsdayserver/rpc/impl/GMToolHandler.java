package com.camelgames.doomsdayserver.rpc.impl;

import com.alibaba.fastjson.JSON;
import com.camelgames.Assertion;
import com.camelgames.ChannelUtil;
import com.camelgames.GameEnum;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.BanUserOperationType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.PaymentType;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameEnums.ResSlot;
import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.GameEnums.WeekCardConfType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.ServerEnums.ReportType;
import com.camelgames.doomsdayserver.battlechat.BattleChatService;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatComment;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatTopic;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatTopicContentText;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.Fighter;
import com.camelgames.doomsdayserver.bean.FighterSkin;
import com.camelgames.doomsdayserver.bean.MonthCardInfo;
import com.camelgames.doomsdayserver.bean.NpcNodeInfo;
import com.camelgames.doomsdayserver.bean.OfflineMsg;
import com.camelgames.doomsdayserver.bean.PaymentOrder;
import com.camelgames.doomsdayserver.bean.PaymentRecord;
import com.camelgames.doomsdayserver.bean.PushToken;
import com.camelgames.doomsdayserver.bean.ReportBan;
import com.camelgames.doomsdayserver.bean.ReportInfo;
import com.camelgames.doomsdayserver.bean.ResourceNodeInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.Titan;
import com.camelgames.doomsdayserver.bean.UraniumCardInfo;
import com.camelgames.doomsdayserver.bean.UserData;
import com.camelgames.doomsdayserver.bean.UserDonateInfo;
import com.camelgames.doomsdayserver.bean.UserIcon;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.UserResourceDeductRecords;
import com.camelgames.doomsdayserver.bean.UserTask;
import com.camelgames.doomsdayserver.bean.WeekCardInfo;
import com.camelgames.doomsdayserver.bean.activity.common.AccumulateWebActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.BattlePassActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.WebPayBonusActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.WebPaymentInvitationActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.WebPaymentLotteryActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.WebPaymentMonthlyActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.WebPaymentPackActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.WebWelfareCenterActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserAccumulateWebPayActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserBattlePassActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserWebPayBonusLog;
import com.camelgames.doomsdayserver.bean.activity.user.UserWebPaymentInvitationActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserWebPaymentLotteryActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserWebPaymentMonthlyActivity;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.bean.chat.TopicInfo;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.mail.SysMail;
import com.camelgames.doomsdayserver.bean.mail.WelfareMail;
import com.camelgames.doomsdayserver.bean.trans.TopicCommentText;
import com.camelgames.doomsdayserver.bean.trans.TopicContentText;
import com.camelgames.doomsdayserver.configs.BattlePassCardConf;
import com.camelgames.doomsdayserver.configs.BuildingConf.BuildingLevelConf;
import com.camelgames.doomsdayserver.configs.BuildingConfManager;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.MonthCardConf;
import com.camelgames.doomsdayserver.configs.PackagePaymentConf;
import com.camelgames.doomsdayserver.configs.PackagePaymentConf.PackagePaymentConfGroup;
import com.camelgames.doomsdayserver.configs.PaymentConfManager;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.UraniumCardConf;
import com.camelgames.doomsdayserver.configs.WeekCardConf;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarMailManager;
import com.camelgames.doomsdayserver.log.LogItem;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCCheckUserToken;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGMAddPayment;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGMAddUserProtect;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGMDeductUserAozCoin;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGMDeleteById;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGMDeleteIcon;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGMDeleteUserChatMsg;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGMMoveNode;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGMQueryAllianceInfos;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGMQueryTopic;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGMQueryUserInfos;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGMQueryUserOnline;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGMQueryWebPayAccumulate;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGMQueryWebPayBonus;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGMQueryWebPayUser;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGMSendCycleRankReward;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGMSyncCityLevel;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGMWebPayMonthlyActivity;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGMWebPaymentInvitationProgress;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmAddBattlePass;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmAddMonthCard;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmAddSoldiers;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmAddUraniumCard;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmAddWeekCard;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmBanUser;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmBindInvite;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmChageUserTaskTarget;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmChangeAOZCoin;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmChangeAllianceScore;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmChangeCityLevel;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmChangeFighterSkin;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmChangeMojo;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmChangeServer;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmChangeTitanInfo;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmChangeUserDonateInfo;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmCheckNewUserCount;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmClearAllianceDesc;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmClearEndlessScore;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmClearUserApn;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmDeleteBuyResource;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmDeleteBuyResourcePreview;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmDeleteItem;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmDeleteReportBan;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmDeleteTopic;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmDeleteTopicComment;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmGetSnapshot;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmNewSendRewardMail;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmProduceSoldier;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmQueryAllianceBattle;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmQueryBattleChat;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmQueryBattleRecord;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmQueryFighter;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmQueryUserEffect;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmRecycleUserResource;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmRefreshAllianceBoss;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmReloadCurrentKingdomInfo;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmRewardItems;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmRollBackUser;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmSendMail;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmSendNotification;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmSendPaymentPackage;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmSendSpecialItemMail;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmSendWelfareMail;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmSetMod;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmTransferChief;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmVertifyStar;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmWebPaymentLotteryDraw;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmWebPaymentLotteryQuery;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmWebPaymentLotteryRecord;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCGmWebPaymentPackBuyCount;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBossGlobalState;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewGMBattleChat;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTask;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.FinishCityBuffEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ArmyService;
import com.camelgames.doomsdayserver.service.BanService;
import com.camelgames.doomsdayserver.service.BattlePassService;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.FarmService;
import com.camelgames.doomsdayserver.service.FighterService;
import com.camelgames.doomsdayserver.service.InviteService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.OfflineMsgService;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.doomsdayserver.service.PaymentService;
import com.camelgames.doomsdayserver.service.PushNotificationService;
import com.camelgames.doomsdayserver.service.ReportService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.service.TickerNoticeService;
import com.camelgames.doomsdayserver.service.TitanService;
import com.camelgames.doomsdayserver.service.TowerDefenceService;
import com.camelgames.doomsdayserver.service.UraniumCardService;
import com.camelgames.doomsdayserver.service.UserDataService;
import com.camelgames.doomsdayserver.service.UserIconService;
import com.camelgames.doomsdayserver.service.UserStatisticService;
import com.camelgames.doomsdayserver.service.UserTaskService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.WebPayBonusActivityService;
import com.camelgames.doomsdayserver.service.WebPaymentLotteryActivityService;
import com.camelgames.doomsdayserver.service.WebPaymentPackActivityService;
import com.camelgames.doomsdayserver.service.WeekCardService;
import com.camelgames.doomsdayserver.service.activity.common.AccumulateWebActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.BattlePassActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WebPayBonusActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WebPaymentInvitationActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WebPaymentLotteryActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WebPaymentMonthlyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WebPaymentPackActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WebWelfareActivityManager;
import com.camelgames.doomsdayserver.service.activity.cycle.CycleGroupRankActManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceBossService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBossWarManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.service.battle.NpcService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;
import com.camelgames.doomsdayserver.service.mod.ModService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.utils.LocaleUtil;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.AllianceBattle;
import com.camelgames.doomsdayserver.world.AllianceBattleManager;
import com.camelgames.doomsdayserver.world.AllianceMapNode;
import com.camelgames.doomsdayserver.world.CityNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.NpcNode;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.ResourceNode;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldMapRegionManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCError;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.MD5;
import com.camelgames.tools.ServerUtility;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import org.apache.commons.lang.StringUtils;
import org.msgpack.type.Value;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@RPCAnnotation(internal = true)
public class GMToolHandler {

    @RPCMethodAnnotation(internal = true)
    public void gmSetMod(RequestContext context, RPCGmClearEndlessScore.Request request) {
        List<Long> userIds = GameUtility.convertStringToList(request.userIds, Long.class);
        TowerDefenceService.instance.clearUserScore(userIds);
    }
    @RPCMethodAnnotation(internal = true)
    public void gmSetMod(RequestContext context, RPCGmSetMod.Request request) {
        long userId = request.userId;
        if (WorldUserManager.getInstance().isLocalUser(userId)) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            boolean beforeMod = user.isMod();
            user.setMod(request.mod);
            AccountService.instance.update(user);
            ModService.instance.tryToAddModUser(user, beforeMod);
        }
    }

    @RPCMethodAnnotation(internal = true)
    public void allianceBossRefresh(RequestContext context, RPCGmRefreshAllianceBoss.Request request) {
        AllianceBossWarManager.instance.markRefresh();
    }

    @RPCMethodAnnotation(internal = true)
    public RPCGmSendMail.Response gmSendMail(RequestContext context, RPCGmSendMail.Request request) {
        Set<Long> userIds = Sets.newHashSet();
        for (long uid : request.userIds) {
            if (WorldUserManager.getInstance().isLocalUser(uid)) {
                userIds.add(uid);
            }
        }

        RPCGmSendMail.Response response = new RPCGmSendMail.Response();
        for (long allianceId : request.allianceIds) {
            List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
            for (AllianceMember member : members) {
                if (WorldUserManager.getInstance().isLocalUser(member.getUserId())) {
                    userIds.add(member.getUserId());
                }
            }
        }

        for (String name : request.userNames) {
            UserInfo user = AccountService.instance.getUserByName(name);
            if (user != null)
                userIds.add(user.getId());
        }

        List<Reward> rewards = Lists.newArrayList();
        if (request.rewards != null && request.rewards.size() > 0) {
            for (int index = 0; index < request.rewards.size(); index += 3) {
                int gid = request.rewards.get(index);
                int level = ConfUtil.getDataLevel(request.rewards.get(index + 1));
                int count = request.rewards.get(index + 2);

                rewards.add(new Reward(gid, level, count));
            }
        }

        for (long userId : userIds) {
            UserInfo user = AccountService.instance.getUserInfo(userId);

            Locale locale = user.getLanguage().locale();
            String title = LocaleUtil.getL10nString(locale, request.titleMap);
            String content = LocaleUtil.getL10nString(locale, request.contentMap);
            if (request.isPay && StringUtils.isEmpty(title) && StringUtils.isEmpty(content)) {
                if (request.backBuilding) {
                    long buyRes = parseResourceToBuyValue(rewards);
                    LoggerService.debug("gmSendMail delete building from pay resouse 1 buyRes=" + buyRes);
                    StringBuilder builder = new StringBuilder();
                    deleteResWithLog(user.getId(), buyRes, builder, false, rewardContainsMojo(rewards));
                    response.result = builder.toString();
                } else {
                    RewardService.getInstance().pay(user, rewards);
                }

                // 不发邮件直接返回
                continue;
            }
            content = content.replaceAll("\\r", "\n");
            content = content.replaceAll("\\n", "\n");
            SysMail mail = new SysMail();
            mail.setSender(request.sender);
            mail.setReceiver(userId);
            mail.setUserId(userId);
            mail.setMailType(IdEnum.get(MailType.class, request.mailType));

            MailText titleText = TextService.instance.createMailText(MailTextType.Title, user.getLanguage(), title);
            mail.setTitle(titleText.getId());

            MailText contentText = TextService.instance.createMailText(MailTextType.Content, user.getLanguage(), content);
            mail.setContent(contentText.getId());

            mail.setStart(0);
            mail.setEnd(0);
            if (request.isPay) {
                if (request.backBuilding) {
                    long buyRes = parseResourceToBuyValue(rewards);
                    LoggerService.debug("gmSendMail delete building from pay resouse 2 buyRes=" + buyRes);
                    StringBuilder builder = new StringBuilder();
                    deleteResWithLog(user.getId(), buyRes, builder, false, rewardContainsMojo(rewards));
                    response.result = builder.toString();
                } else {
                    try {
                        RewardService.getInstance().pay(user, rewards);
                    } catch (RPCError e) {
                        response.result = (e.getMessage() == null ? "" : e.getMessage()) + " " + (e.getDetails() == null ? "" : e.getDetails());
                        throw e;
                    }
                }
                MailService.instance.createNewMail(mail);
            } else {
                // 设置过期时间和登录弹出
                if (rewards.size() > 0) {
                    mail.setReward(RewardUtil.toList(rewards));
                    MailService.instance.createRewardMail(mail);
                } else {
                    MailService.instance.createNewMail(mail);
                }
            }
        }
        if (response.result == null) {
            response.result = "success";
        }
        return response;
    }

    private long parseResourceToBuyValue(List<Reward> rewards) {
        if (rewards == null) {
            return 0;
        }
        long buyRes = 0;
        for (Reward reward : rewards) {
            if (reward.getId() == GlobalType.mojo.id() || reward.getId() == GlobalType.freeMojo.id()) {
                long buyResTemp = ((long) reward.getCount()) * GlobalConf.instance.getResChangeRateMap().get(GlobalType.mojo.id());
                buyRes = buyRes + buyResTemp;
            }
            if (reward.getId() == GlobalType.food.id()) {
                long buyResTemp = ((long) reward.getCount()) * GlobalConf.instance.getResChangeRateMap().get(reward.getId());
                buyRes = buyRes + buyResTemp;
            } else if (reward.getId() == GlobalType.oil.id()) {
                long buyResTemp = ((long) reward.getCount()) * GlobalConf.instance.getResChangeRateMap().get(reward.getId());
                buyRes = buyRes + buyResTemp;
            } else if (reward.getId() == GlobalType.rareEarth.id()) {
                long buyResTemp = ((long) reward.getCount()) * GlobalConf.instance.getResChangeRateMap().get(reward.getId());
                buyRes = buyRes + buyResTemp;
            } else if (reward.getId() == GlobalType.iron.id()) {
                long buyResTemp = ((long) reward.getCount()) * GlobalConf.instance.getResChangeRateMap().get(reward.getId());
                buyRes = buyRes + buyResTemp;
            }
        }
        return buyRes;

    }

    private boolean rewardContainsMojo(List<Reward> rewards) {
        if (rewards == null) {
            return false;
        }
        for (Reward reward : rewards) {
            if (reward.getId() == GlobalType.mojo.id() || reward.getId() == GlobalType.freeMojo.id()) {
                return true;
            }
        }
        return false;

    }

    @RPCMethodAnnotation(auth = false)
    public RPCGmQueryBattleRecord.Response gmQueryBattleRecord(RequestContext context, RPCGmQueryBattleRecord.Request request) {
        RPCGmQueryBattleRecord.Response response = new RPCGmQueryBattleRecord.Response();
        if (!ConstantConfig.is_allow_gm_api) {
            return response;
        }
        for (long battleId : request.battleIds) {
            BattleReport report = BattleService.instance.getBattleReport(battleId);
            if (report == null)
                continue;
            Value v = null;
            try {
                v = MyMessagePack.getInstance().read(report.getData());
            } catch (IOException e) {
                e.printStackTrace();
            }
            if (v == null) {
                response.reports.put(battleId, "");
            } else {
                response.reports.put(battleId, v.toString());
            }
        }
        return response;
    }

    // @RPCMethodAnnotation()
    // public void gmBanUser(RequestContext context, RPCGmBanUser.Request
    // request) {
    // BanService.instance.ban(UserInfo.ADMIN_USER, request.blackList,
    // request.whiteList);
    // }

    @RPCMethodAnnotation(auth = false)
    public void gmRewardItems(RequestContext context, RPCGmRewardItems.Request request) {
        if (!ConstantConfig.is_allow_gm_api) {
            return;
        }
        UserInfo user = AccountService.instance.getUserByName(request.name);
        Assertion.notNull(user, "user %s not exists", request.name);
        List<Integer> items = GameUtility.convertStringToList(request.items.replace("_", ","), Integer.class);
        for (int i = 0; i < items.size(); i += 3) {
            int gid = items.get(i);
            int level = ConfUtil.getDataLevel(items.get(i + 1));
            int count = items.get(i + 2);

            RewardService.getInstance().giveReward(user, gid, count, level);
        }
    }

    @RPCMethodAnnotation(auth = false)
    public void gmChangeAllianceScore(RequestContext context, RPCGmChangeAllianceScore.Request request) {
        if (!ConstantConfig.is_allow_gm_api) {
            return;
        }

        if (!WorldAllianceManager.getInstance().hasAlliance(request.allianceId))
            return;
        AllianceService.instance.changeAlliancePoint(request.allianceId, request.score);
    }

    @RPCMethodAnnotation(auth = false)
    public void gmChangeUserDonateInfo(RequestContext context, RPCGmChangeUserDonateInfo.Request request) {
        if (!ConstantConfig.is_allow_gm_api) {
            return;
        }
        if (!WorldUserManager.getInstance().isLocalUser(request.userId))
            return;
        UserDonateInfo donateInfo = AllianceService.instance.getUserDonate(request.userId);
        Assertion.notNull(donateInfo, "user %d not exist", request.userId);
        donateInfo.setScore(request.score);
        AllianceService.instance.update(donateInfo);
    }

    @RPCMethodAnnotation(auth = false)
    public void gmChangeMojo(RequestContext context, RPCGmChangeMojo.Request request) {
        if (!ConstantConfig.is_allow_gm_api) {
            return;
        }
        UserInfo user = AccountService.instance.getUserByName(request.name);
        Assertion.notNull(user, "user %s not exists", request.name);
        RewardService.getInstance().giveReward(user, GlobalType.freeMojo.id(), request.mojo);
    }
    
    @RPCMethodAnnotation(auth = false)
    public void gmChangeAOZCoin(RequestContext context, RPCGmChangeAOZCoin.Request request) {
    
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGMQueryUserInfos.Response gmQueryUsers(RequestContext context, RPCGMQueryUserInfos.Request request) {
        RPCGMQueryUserInfos.Response response = new RPCGMQueryUserInfos.Response();
        response.users.addAll(AccountService.instance.searchUser(request.userIds, request.names));
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGMQueryAllianceInfos.Response gmQueryAlliances(RequestContext context, RPCGMQueryAllianceInfos.Request request) {
        RPCGMQueryAllianceInfos.Response response = new RPCGMQueryAllianceInfos.Response();
        List<ViewAlliance> ret = new ArrayList<ViewAlliance>();
        String sql = null;
        Object[] values = null;
        if (request.ids != null && request.ids.size() > 0) {
            sql = "select id from alliance where id in (";
            values = new Long[request.ids.size()];
            for (int i = 0; i < request.ids.size(); i++) {
                values[i] = request.ids.get(i);
                sql = sql + "?";
                if (i != request.ids.size() - 1) {
                    sql = sql + ",";
                }
            }
            sql = sql + ")";
        } else if (request.names != null && request.names.size() > 0) {
            sql = "select id from alliance where name in (";
            values = new String[request.names.size()];
            for (int i = 0; i < request.names.size(); i++) {
                values[i] = request.names.get(i);
                sql = sql + "?";
                if (i != request.names.size() - 1) {
                    sql = sql + ",";
                }
            }
            sql = sql + ")";

        }
        if (!StringUtils.isEmpty(sql)) {
            @SuppressWarnings("unchecked")
            List<Long> idList = AllianceService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList(sql, values, Long.class);
            for (long id : idList) {
                WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(id);
                ret.add(ViewService.instance.createAllianceSimplestView(worldAlliance));
            }
        }
        response.alliances.addAll(ret);

        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public void gmMoveNode(RequestContext context, RPCGMMoveNode.Request request) {
        long fromNodeId = MapNode.toId(request.fromX, request.fromY);
        long toNodeId = MapNode.toId(request.toX, request.toY);
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeWrite(fromNodeId);
        if (mapNode.isInBattle()) {
            throw RPCExceptions.unknow();
        }
        if (mapNode.isCity()) {
            CityNode cityNode = (CityNode) mapNode;
            UserInfo userInfo = AccountService.instance.getUserInfo(cityNode.getUserId());
            userInfo.setCityNodeId(toNodeId);
            AccountService.instance.update(userInfo);
        } else if (mapNode.isNpc()) {
            if (mapNode.isNpc4()) {
                NpcNode npcNode = (NpcNode) mapNode;
                ViewAllianceBossGlobalState globalState = AllianceBossWarManager.instance.getViewGlobalState();
                if (globalState != null && globalState.isViewValidTime()) {
                    if (AllianceBossService.instance.getAllianceBossQuarterSet(-1).contains((npcNode.getId()))) {
                        throw RPCExceptions.error(RPCErrorType.ErrorAllianceBoss);
                    }
                }
            }
            NpcNode npcNode = (NpcNode) mapNode;
            NpcNodeInfo npcNodeInfo = NpcService.instance.getNpcNodeInfoByNodeId(npcNode.getId());
            npcNodeInfo.setNodeId(toNodeId);
            NpcService.instance.update(npcNodeInfo);
        } else if (mapNode.isResourceNode()) {
            ResourceNode resNode = (ResourceNode) mapNode;
            ResourceNodeInfo resNodeInfo = FarmService.instance.getResourceNodeInfoByNodeId(resNode.getId());
            resNodeInfo.setNodeId(toNodeId);
            FarmService.instance.update(resNodeInfo);
        } else if (mapNode.isAllianceNode()) {
            AllianceMapNode allianceNode = (AllianceMapNode) mapNode;
            AllianceBuildingInfo allianceBuildingInfo = AllianceBuildingService.instance.getAllianceBuilding(allianceNode.getAllianceId(), allianceNode.getBuildingId());
            allianceBuildingInfo.setNodeId(toNodeId);
            AllianceBuildingService.instance.update(allianceBuildingInfo);
        } else {
            throw RPCExceptions.unknow();
        }
        mapNode.delete();
        mapNode.unSync();
        MapNode newNode = mapNode.copyWithId(toNodeId);
        newNode.create();
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGMDeleteIcon.Response gmDeleteIcon(RequestContext context, RPCGMDeleteIcon.Request request) {
        RPCGMDeleteIcon.Response response = new RPCGMDeleteIcon.Response();
        if (request.ids != null && request.ids.size() > 0) {
            for (long id : request.ids) {
                if (request.type == 1) { // 联盟旗帜
                    if (!WorldAllianceManager.getInstance().hasAlliance(id))
                        continue;
                    ReportService.instance.createReportBan(ReportType.AllianceFlag, id);

                    AllianceMember chiefMember = AllianceService.instance.getAllianceChief(id);
                    if (chiefMember != null) {
                        UserInfo user = AccountService.instance.getUserInfo(chiefMember.getUserId());
                        CommonResponse.getUpdate(user.getId()).userInfo = ViewService.instance.createUserInfoView(user.getId());
                    }

                    KingdomWarService.instance.tryBroadcastWarStatus(id);
                } else { // 头像
                    ReportService.instance.createReportBan(ReportType.UserIcon, id);
                    OperateLogService.instance.recordIconLog(-1, 9, id, 0, 0);
                }
            }
        }
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public void gmChageUserTaskTarget(RequestContext context, RPCGmChageUserTaskTarget.Request request) {
        if (!ConstantConfig.is_allow_gm_api) {
            return;
        }
        UserInfo user = AccountService.instance.getUserByName(request.name);

        UserTask task = UserTaskService.instance.findLine(user.getId(), request.line);
        task.setTarget(request.target);
        UserTaskService.instance.update(task);

        Set<ViewTask> newTasks = UserTaskService.instance.getNotifyTask(user.getId());
        for (ViewTask vt : newTasks) {
            CommonResponse.addUpdateView(user.getId(), vt);
        }

        UserTaskService.instance.updateRecommendTask(user.getId());
    }

    @RPCMethodAnnotation(internal = true)
    public void gmSendNotification(RequestContext context, RPCGmSendNotification.Request request) {
        if (request.type == TickerNoticeType.ResourceOpen.id()) {
            TickerNoticeService.instance.addResourceOpenNotice(GlobalType.oil);
        } else if (request.type == TickerNoticeType.ActiviceStart.id()) {
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.ActiviceStart.id();
            ticker.value1 = "测试活动开始";
            ticker.value2 = String.valueOf(System.currentTimeMillis() / 1000 + 60 * 60);
            TickerNoticeService.instance.addToNoticeTail(ticker);
        } else if (request.type == TickerNoticeType.ActiviceStart.id()) {
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.ActiviceEnd.id();
            ticker.value1 = "测试活动结束";
            ticker.value2 = String.valueOf(System.currentTimeMillis() / 1000 + 60 * 60);
            TickerNoticeService.instance.addToNoticeTail(ticker);
        } else if (request.type == TickerNoticeType.KillMonster.id()) {
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.KillMonster.id();
            ticker.value1 = "国王";
            ticker.value2 = String.valueOf(10);
            TickerNoticeService.instance.addToNoticeTail(ticker);
        } else if (request.type == TickerNoticeType.System.id()) {
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.System.id();
            ticker.value1 = "测试通知";
            TickerNoticeService.instance.addToNoticeTail(ticker);
        } else if (request.type == TickerNoticeType.Maintain.id()) {
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.Maintain.id();
            ticker.value1 = String.valueOf(System.currentTimeMillis() / 1000 + 60 * 60);
            TickerNoticeService.instance.addToNoticeTail(ticker);
        } else if (request.type == TickerNoticeType.ServerMerge.id()) {
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.ServerMerge.id();
            ticker.value1 = String.valueOf(System.currentTimeMillis() / 1000 + 60 * 60);
            TickerNoticeService.instance.addToNoticeTail(ticker);
        } else if (request.type == 123) {
            if (request.userIds != null) {
                for (long userId : request.userIds) {
                    OfflineMsg noticeInfo = new OfflineMsg();
                    noticeInfo.setUserId(userId);
                    noticeInfo.setNoticeId(NoticeType.FinishRecurit.id());
                    noticeInfo.setContent1("aaaaafsdfsdfsdf");
                    OfflineMsgService.instance.create(noticeInfo);
                }
            }
        }

    }

    @RPCMethodAnnotation(internal = true)
    public void gmChangeCityLevel(RequestContext context, RPCGmChangeCityLevel.Request request) {
        if (!ConstantConfig.is_allow_gm_api) {
            return;
        }
        UserInfo user = AccountService.instance.getUserByName(request.name);

        Building majorCity = CityService.instance.getBuilding(user, GlobalType.cityMajorCity.id());
        majorCity.setLevel(ConfUtil.getDataLevel(request.level));
        CityService.instance.update(majorCity);

        CityNode cityNode = (CityNode) MapNodeManager.getInstance().getMapNodeWrite(user.getCityNodeId());
        cityNode.setLevel(majorCity.getLevel());
        cityNode.update();
        CityService.instance.subCityLevel(request.level - 1);
        CityService.instance.addCityLevel(request.level);
    }

    @RPCMethodAnnotation(internal = true)
    public void gmProduceSoldier(RequestContext context, RPCGmProduceSoldier.Request request) {
        if (!ConstantConfig.is_allow_gm_api) {
            return;
        }
        UserInfo user = AccountService.instance.getUserByName(request.name);

        Map<Integer, Integer> map = Maps.newHashMap();
        map.put(request.gid, request.count);
        ArmyService.instance.addSoldiers(user, map, "gmProduceSoldier");
    }

    @RPCMethodAnnotation(internal = true)
    public RPCGmBanUser.Response gmBanUser(RequestContext context, RPCGmBanUser.Request request) {
        Set<Long> userIds = Sets.newHashSet();
        userIds.addAll(request.blackList);
        List<ViewUserSimple> ret = new ArrayList<ViewUserSimple>();

        for (long userId : userIds) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            if (user != null) {
                if (request.titleMap != null && request.titleMap.size() > 0 && request.contentMap != null && request.contentMap.size() > 0) {
                    sentMain(userId, request.titleMap, request.contentMap);
                }

                if (request.type == BanUserOperationType.unban.id()) {
                    BanService.instance.SystemUnBanChat(user.getId(), request.forever ? 0 : request.endTime);
                } else if (request.type == BanUserOperationType.banuser.id()) {
                    ChatService.instance.deleteTopicByUserId(userId);
                } else if (request.type == BanUserOperationType.banchat.id()) {

                    ret.add(ViewService.instance.createSimplestUserInfoView(user.getId()));

                    CommonResponse.getUpdate(user.getId()).banChatForever = BanService.instance.isBanChatForver(user.getId());
                    CommonResponse.getUpdate(user.getId()).banChatEndTime = BanService.instance.getBanChatEndTime(user.getId());
                    CommonResponse.getUpdate(user.getId()).banChatType = BanService.instance.getBanChatType(user.getId()).id();
                }
            }

        }
        RPCGmBanUser.Response response = new RPCGmBanUser.Response();
        response.users.addAll(ret);
        return response;
    }

    @RPCMethodAnnotation(internal = true)
    public RPCGmGetSnapshot.Response gmGetSnapshot(RequestContext context, RPCGmGetSnapshot.Request request) {
        RPCGmGetSnapshot.Response response = new RPCGmGetSnapshot.Response();
        List<LogItem> data = LoggerService.getUserSnapshots(request.userId, new Date(request.time));
        response.data.addAll(data);
        return response;
    }

    @RPCMethodAnnotation(internal = true)
    public RPCGmRollBackUser.Response rollbackUserData(RequestContext context, RPCGmRollBackUser.Request request) {
        RPCGmRollBackUser.Response response = new RPCGmRollBackUser.Response();
        if (request.userIds.size() > 0) {
            long userId = request.userIds.get(0);
            UserData userData = LoggerService.getUserSnapshot(userId, new Date(request.time));
            if (userData != null) {
                UserDataService.instance.importData(userData, false);
                response.users.add(userId);
            }

        }

        return response;
    }

    @RPCMethodAnnotation(internal = true)
    public void gmDeleteReportBan(RequestContext context, RPCGmDeleteReportBan.Request request) {
        ReportType reportType = IdEnum.get(ReportType.class, request.reportType);
        ReportBan reportBan = ReportService.instance.findReportBan(reportType, request.reportId);
        if (reportBan != null) {
            ReportService.instance.delete(reportBan);
            if (reportType == ReportType.UserIcon) {
                OperateLogService.instance.recordIconLog(-1, 10, reportBan.getReportId(), 0, 0);
            }

        }

        List<ReportInfo> reportInfoList = ReportService.instance.findReportList(reportType, request.reportId);
        for (ReportInfo reportInfo : reportInfoList) {
            ReportService.instance.delete(reportInfo);
        }
    }

    @RPCMethodAnnotation(internal = true)
    public void bindInvite(RequestContext context, RPCGmBindInvite.Request request) {
        if (WorldUserManager.getInstance().isLocalUser(request.userId)) {
            UserInfo user = AccountService.instance.getUserInfo(request.userId);
            Assertion.isTrue(user != null, RPCErrorType.ErrorUserNotExist, "user %d is not exist", request.userId);
            InviteService.instance.gmInviteSuccess(request.userId, request.invotor);
        }
    }

    @RPCMethodAnnotation(internal = true)
    public void gmDeleteTopic(RequestContext context, RPCGMDeleteById.Request request) {
        if (request.type == null || StringUtils.isEmpty(request.id))
            return;
        String[] ids = request.id.split(",");
        for (String idstr : ids) {
            Long id = Long.parseLong(idstr);
            if (request.type == ReportType.Topic.id()) {
                TopicInfo topic = ChatService.instance.findById(TopicInfo.class, id);
                if (topic != null) {
                    ChatService.instance.deleteTopic(UserInfo.ADMIN_USER, id);
                    sentMain(topic.getUserId(), request.titleMap, request.contentMap);
                }
            }

            if (request.type == ReportType.AllianceFlag.id()) {
                AllianceInfo alliance = AllianceService.instance.getAllianceInfo(id);
                if (alliance != null) {
                    alliance.setCustomFlag(AllianceInfo.NoCustomFlag);
                    alliance.setCustomFlagEffect(AllianceInfo.NoCustomFlagEffect);

                    AllianceService.instance.update(alliance);

                    WorldAllianceManager.getInstance().refreshAlliance(id);

                    AllianceMember chiefMember = AllianceService.instance.getAllianceChief(id);
                    if (chiefMember != null) {
                        UserInfo user = AccountService.instance.getUserInfo(chiefMember.getUserId());
                        CommonResponse.getUpdate(user.getId()).userInfo = ViewService.instance.createUserInfoView(user.getId());
                        sentMain(user.getId(), request.titleMap, request.contentMap);
                    }

                    KingdomWarService.instance.tryBroadcastWarStatus(id);
                }
            }

            if (request.type == ReportType.UserIcon.id()) {
                UserIcon icon = UserIconService.instance.findUserIcon(id);
                if (icon != null) {
                    OperateLogService.instance.recordIconLog(id, 1, icon.getCustomIcon(), 0, 0);
                    UserIconService.instance.setSystemIcon(id, icon.getSystemIcon());
                    sentMain(icon.getUserId(), request.titleMap, request.contentMap);
                }
            }

            if (request.type == ReportType.UserName.id()) {
                UserInfo user = AccountService.instance.getUserInfo(id);
                if (user != null && !user.getName().startsWith("Lord") && !user.getName().startsWith("Commander")) {
                    if (request.cd > 0) {
                        UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(id);
                        userInfoExt.setUserNameCD(Time.nowInt() + request.cd * (int)TimeUnit.HOURS.toSeconds(1));
                        AccountExtService.instance.update(userInfoExt);
                    }
                    AccountService.instance.setName(user, ServerUtility.createDefaultUserName(user.getId()), false, true);
                    sentMain(user.getId(), request.titleMap, request.contentMap);
                }
            }

            if (request.type == ReportType.UserSignature.id()) {
                UserInfo user = AccountService.instance.getUserInfo(id);
                if (user != null) {
                    AccountExtService.instance.updateSignature(user, "", false);
                    sentMain(user.getId(), request.titleMap, request.contentMap);
                }
            }

            if (request.type == ReportType.allianceName.id()) {
                AllianceInfo alliance = AllianceService.instance.getAllianceInfo(id);
                if (alliance != null) {
                    alliance.setName("alliance" + alliance.getId());
                    AllianceService.instance.update(alliance);

                    WorldAllianceManager.getInstance().refreshAlliance(id);

                    AllianceMember chiefMember = AllianceService.instance.getAllianceChief(id);
                    if (chiefMember != null) {
                        UserInfo user = AccountService.instance.getUserInfo(chiefMember.getUserId());
                        CommonResponse.getUpdate(user.getId()).userInfo = ViewService.instance.createUserInfoView(user.getId());
                        sentMain(user.getId(), request.titleMap, request.contentMap);
                    }

                }
            }

            if (request.type == ReportType.allianceShortName.id()) {

                AllianceInfo alliance = AllianceService.instance.getAllianceInfo(id);
                if (alliance != null) {
                    alliance.setShortName("a" + alliance.getId());
                    AllianceService.instance.update(alliance);

                    WorldAllianceManager.getInstance().refreshAlliance(id);

                    AllianceMember chiefMember = AllianceService.instance.getAllianceChief(id);
                    if (chiefMember != null) {
                        UserInfo user = AccountService.instance.getUserInfo(chiefMember.getUserId());
                        CommonResponse.getUpdate(user.getId()).userInfo = ViewService.instance.createUserInfoView(user.getId());
                        sentMain(user.getId(), request.titleMap, request.contentMap);
                    }
                }
            }
            
            if (request.type == ReportType.allianceAnnouncement.id()) {

                AllianceInfo alliance = AllianceService.instance.getAllianceInfo(id);
                if (alliance != null) {
                    alliance.setAnnouncement(""); //联盟公告设置为空
                    AllianceService.instance.update(alliance);

                    WorldAllianceManager.getInstance().refreshAlliance(id);

                    AllianceMember chiefMember = AllianceService.instance.getAllianceChief(id);
                    if (chiefMember != null) {
                        UserInfo user = AccountService.instance.getUserInfo(chiefMember.getUserId());
                        CommonResponse.getUpdate(user.getId()).userInfo = ViewService.instance.createUserInfoView(user.getId());
                        sentMain(user.getId(), request.titleMap, request.contentMap);
                    }
                }
            }
            
            if(request.type == ReportType.AllianceChat.id()) {
            	AllianceChat allianceChat = ChatService.instance.findById(AllianceChat.class, id);
            	if(allianceChat != null) {
            		ChatService.instance.delete(allianceChat);
            	}
            }
        }
    }

    private void sentMain(long userId, Map<String, String> titleMap, Map<String, String> contentMap) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user == null) {
            return;
        }
        if (titleMap != null && titleMap.size() > 0 && contentMap != null && contentMap.size() > 0) {
            Locale locale = user.getLanguage().locale();
            String title = LocaleUtil.getL10nString(locale, titleMap);
            String content = LocaleUtil.getL10nString(locale, contentMap);
            content = content.replaceAll("\\r", "\n");
            content = content.replaceAll("\\n", "\n");
            SysMail mail = new SysMail();
            // mail.setSender(request.sender);
            mail.setReceiver(userId);
            mail.setUserId(userId);
            mail.setMailType(MailType.SysAnno);

            MailText titleText = TextService.instance.createMailText(MailTextType.Title, user.getLanguage(), title);
            mail.setTitle(titleText.getId());

            MailText contentText = TextService.instance.createMailText(MailTextType.Content, user.getLanguage(), content);
            mail.setContent(contentText.getId());

            mail.setStart(0);
            mail.setEnd(0);
            MailService.instance.createNewMail(mail);

        }
    }

    @SuppressWarnings("rawtypes")
    @RPCMethodAnnotation(internal = true)
    public void gmAddSoldiers(RequestContext context, RPCGmAddSoldiers.Request request) {
        if (request.soldiers == null) {
            return;
        }
        Map userMap = JsonUtils.fromStringToMap(request.soldiers);
        @SuppressWarnings("unchecked")
        Set<Entry> set = userMap.entrySet();
        for (Entry entry : set) {
            long userId = Long.parseLong(entry.getKey().toString());
            if (!WorldUserManager.getInstance().isLocalUser(userId))
                continue;
            Map solidersMap = (Map) entry.getValue();
            Map<Integer, Integer> addSoliders = new HashMap<Integer, Integer>();
            for (Object soldierId : solidersMap.keySet()) {
                addSoliders.put(Integer.parseInt(soldierId.toString()), Integer.parseInt(solidersMap.get(soldierId).toString()));
            }

            UserInfo user = AccountService.instance.getUserInfo(userId);
            ArmyService.instance.addSoldiers(user, addSoliders, "gmAdd");

        }
    }

    @RPCMethodAnnotation(internal = true)
    public RPCGMQueryTopic.Response gmQueryTopic(RequestContext context, RPCGMQueryTopic.Request request) {
        long maxId = request.startId == null || request.startId == 0 ? Long.MAX_VALUE : request.startId;
        String sql = "select id, text_id from " + TopicInfo.EntryTableName + " where user_id=" + request.userId + " and id<" + maxId + " order by id desc limit 100;";

        Map<Long, Map<String, String>> map = Maps.newHashMap();
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        List<Map> resultMap = dbTool.getList(sql, new Object[] {});
        for (Map row : resultMap) {
            long topic_id = ((Number) row.get("id")).longValue();
            long content_id = ((Number) row.get("text_id")).longValue();

            TopicContentText content = dbTool.get(TopicContentText.class, content_id);
            if (content != null) {
                Map<String, String> langMap = Maps.newHashMap();
                for (GameLanguage lang : GameLanguage.values()) {
                    langMap.put(lang.name(), content.getText(lang));
                }

                map.put(topic_id, langMap);
            }
        }

        RPCGMQueryTopic.Response response = new RPCGMQueryTopic.Response();
        response.topics = JSON.toJSONString(map);
        return response;
    }

    @RPCMethodAnnotation(internal = true)
    public RPCGmCheckNewUserCount.Response gmCheckNewUserCount(RequestContext context, RPCGmCheckNewUserCount.Request request) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        int totalCount = dbTool.getJdbcTemplate().queryForInt("select count(id) from user_info;");
        int validCount = dbTool.getJdbcTemplate().queryForInt(
                "select count(distinct ip) from user_info_ext,user_info where user_info.id=user_info_ext.id and (user_info.login_channel='camel_google' " +
                        "or user_info.login_channel='camel_appgallery' or user_info.login_channel='camel_ios' or user_info.login_channel='camel_amazon' or " +
                        "user_info.login_channel='camel_jk_ios');");
        int advCount = dbTool.getJdbcTemplate().queryForInt("select count(user_id) from user_idfa where source is not null;");
        int totalValidCount = dbTool.getJdbcTemplate().queryForInt("select count(distinct ip) from user_info_ext,user_info where user_info.id=user_info_ext.id ;");
        RPCGmCheckNewUserCount.Response response = new RPCGmCheckNewUserCount.Response();
        response.totalCount = totalCount;
        response.validCount = validCount;
        response.advert = advCount;
        response.allValidCount = totalValidCount;
        if (request.checkTime > 0 && request.checkCount > 0) {
            int newCount = dbTool.getJdbcTemplate().queryForInt("select count(id) from user_info where create_time>=?", new Object[] { Time.nowInt() - request.checkTime });
            response.newUsers = newCount;
            response.checkStataus = (newCount > request.checkCount);
        } else {
            response.checkStataus = true;
        }
        return response;
    }

    @RPCMethodAnnotation(internal = true)
    public RPCGmClearUserApn.Response gmClearUserApn(RequestContext context, RPCGmClearUserApn.Request request) {
        for (Long userId : request.ids) {
            PushToken token = PushNotificationService.instance.getIosApn(userId);
            if (token != null) {
                PushNotificationService.instance.delete(token);
            }

        }
        RPCGmClearUserApn.Response response = new RPCGmClearUserApn.Response();
        return response;
    }

    @RPCMethodAnnotation(internal = true)
    public RPCGmDeleteBuyResource.Response gmDeleteBuyResource(RequestContext context, RPCGmDeleteBuyResource.Request request) {
        StringBuilder sb = new StringBuilder();
        if (WorldUserManager.getInstance().isLocalUser(request.userId)) {
            List<Reward> rewards = Lists.newArrayList();
            if (request.rewards != null && request.rewards.size() > 0) {
                for (int index = 0; index < request.rewards.size(); index += 3) {
                    int gid = request.rewards.get(index);
                    int level = ConfUtil.getDataLevel(request.rewards.get(index + 1));
                    int count = request.rewards.get(index + 2);

                    rewards.add(new Reward(gid, level, count));
                }
            }
            deleteResWithLog(request.userId, parseResourceToBuyValue(rewards), sb, request.preview, this.rewardContainsMojo(rewards));
            if (!request.preview && request.titleMap != null && request.titleMap.size() > 0 && request.contentMap != null && request.contentMap.size() > 0) {
                sentMain(request.userId, request.titleMap, request.contentMap);
            }
        }

        RPCGmDeleteBuyResource.Response response = new RPCGmDeleteBuyResource.Response();
        response.result = sb.toString();
        return response;
    }

    @RPCMethodAnnotation(internal = true)
    public RPCGmDeleteBuyResourcePreview.Response gmDeleteBuyResourcePreview(RequestContext context, RPCGmDeleteBuyResourcePreview.Request request) {
        StringBuilder sb = new StringBuilder();
        if (WorldUserManager.getInstance().isLocalUser(request.userId)) {
            deleteResWithLog(request.userId, request.buyRes, sb, true, false);
        }
        RPCGmDeleteBuyResourcePreview.Response resp = new RPCGmDeleteBuyResourcePreview.Response();
        resp.result = sb.toString();
        return resp;
    }

    private void deleteResWithLog(long userId, long buyRes, StringBuilder sb, boolean preview, boolean firstMojo) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        sb.append("gmDeleteBuyResource user:" + user.getId() + "  cost: " + buyRes);

        buyRes = deleteRes(user, buyRes, sb, preview, firstMojo);

        List<Building> oldBuilds = CityService.instance.getBuildings(user.getId());
        Map<Long, Integer> oldLevel = Maps.newHashMap();
        for (Building build : oldBuilds) {
            oldLevel.put(build.getId(), build.getLevel());
        }
        deleteBuildLevel(userId, buyRes, sb, preview);
        List<Building> newBuilds = CityService.instance.getBuildings(user.getId());

        for (Entry<Long, Integer> ent : oldLevel.entrySet()) {
            for (Building n : newBuilds) {
                if (ent.getKey() == n.getId() && ent.getValue() != n.getLevel()) {
                    try {
                        sb.append("gmDeleteBuyResource user:" + user.getId() + "  buildingId:" + n.getId() + "  gid:" + n.getGid() + "  old_level:" + (ent.getValue() + 1) + "  new_level:" + (n
                                .getLevel() + 1) + "\r\n");
                        RewardLog log = new RewardLog(n.getGid(), ent.getValue(), 0, String.valueOf(n.getLevel()), String.valueOf(n.getId()));
                        if (preview) {
                            log.setLogName("gmDeleteBuyResource_citylvl_preview");
                        } else {
                            log.setLogName("gmDeleteBuyResource_citylvl");
                        }
                        RequestContext.addRewardLog(n.getUserId(), log);
                    } catch (Exception e) {
                        LoggerService.error("add delete by resource log error");
                    }
                }
            }
        }

        if (!preview) {
            UserStatisticService.instance.refreshBuilding(user);
        }
        LoggerService.debug("gmDeleteBuyResource:" + sb.toString());
    }

    private void deleteBuildLevel(long userId, long buyRes, StringBuilder sb, boolean preview) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        Building majorCity = CityService.instance.getBuilding(user, GlobalType.cityMajorCity.id());
        int oldCityLevel = majorCity.getLevel();
        List<Building> builds = CityService.instance.getBuildings(user.getId());
        for (Building build : builds) {
            if (build.getGid() != GlobalType.cityMajorCity.id() && build.getGid() != GlobalType.cityWarHall.id() && build.getLevel() > 0 && build.getLevel() == oldCityLevel) {
                int weight = calcUpgradeWeight(build.getGid(), build.getLevel());
                if (buyRes >= weight && weight > 0) {
                    buyRes -= weight;
                    build.setLevel(build.getLevel() - 1);
                    if (!preview) {
                        CityService.instance.update(build);
                    }
                }
            }
        }
        if (majorCity.getLevel() > 0) {
            int upgradeRes = calcUpgradeWeight(majorCity.getGid(), majorCity.getLevel());
            if (buyRes >= upgradeRes) {
                buyRes -= upgradeRes;
                majorCity.setLevel(majorCity.getLevel() - 1);
                if (!preview) {
                    CityService.instance.update(majorCity);

                    MapNode node = MapNodeManager.getInstance().getMapNodeWrite(user.getCityNodeId());
                    if (node.isCity()) {
                        CityNode cityNode = (CityNode) node;
                        cityNode.setLevel(majorCity.getLevel());
                        cityNode.update();
                    }
                }
            }
        }

        int newCityLevel = majorCity.getLevel();
        if (newCityLevel == oldCityLevel) {
            deleteOtherBuildLevel(user, buyRes, sb, preview);
        } else {
            deleteBuildLevel(user.getId(), buyRes, sb, preview);
        }
    }

    private int calcUpgradeWeight(int gid, int level) {
        int weight = 0;
        BuildingLevelConf levelConf = BuildingConfManager.getInstance().getBuildingLvConfByGid(gid, level);
        if (levelConf != null) {
            List<Reward> cost = levelConf.getBuildCostRes();
            for (Reward c : cost) {
                Integer changeRate = GlobalConf.instance.getResChangeRateMap().get(c.getId());
                if (changeRate != null) {
                    weight += c.getCount() * changeRate;
                }
            }
        }
        return weight;
    }

    private void deleteOtherBuildLevel(UserInfo user, long buyRes, StringBuilder sb, boolean preview) {
        List<Building> builds = CityService.instance.getBuildings(user.getId());
        for (int level = 100; level > 1; level--) {
            for (Building build : builds) {
                if (build.getGid() == GlobalType.cityWarHall.id())
                    continue;
                if (build.getLevel() == level) {
                    int weight = calcUpgradeWeight(build.getGid(), build.getLevel());
                    if (buyRes > weight && weight > 0) {
                        buyRes -= weight;
                        build.setLevel(build.getLevel() - 1);
                        if (!preview) {
                            CityService.instance.update(build);
                        }
                    }
                }
            }
        }
    }

    private static final int MaxIntLimit = 2000000000;

    private long deleteRes(UserInfo user, long buyRes, StringBuilder sb, boolean preview, boolean firstMojo) {
        Map<Integer, Long> cost = Maps.newHashMap();
        List<Integer> list = Lists.newArrayList(GlobalType.rareEarth.id(), GlobalType.iron.id(), GlobalType.oil.id(), GlobalType.food.id());
        Map<Integer, Long> currentResMap = CityService.instance.getUserResources(user);
        if (firstMojo) {
            list = Lists.newArrayList(GlobalType.mojo.id(), GlobalType.rareEarth.id(), GlobalType.iron.id(), GlobalType.oil.id(), GlobalType.food.id());
            currentResMap.put(GlobalType.mojo.id(), (long)user.getMojoAndFreeMojo());
        }

        for (int gid : list) {
            if (buyRes > 0) {
                long currentRes = currentResMap.get(gid);
                long changeRate = GlobalConf.instance.getResChangeRateMap().get(gid);
                if (currentRes > buyRes / changeRate) {
                    cost.put(gid, buyRes / changeRate);
                    buyRes = 0;
                } else {
                    cost.put(gid, currentRes);
                    buyRes -= currentRes * changeRate;
                }
            }
        }
        if (sb != null)
            sb.append("gmDeleteBuyResource current:" + JSON.toJSONString(currentResMap) + "cost resource : " + JSON.toJSONString(cost) + "\n");
        for (Entry<Integer, Long> costEnt : cost.entrySet()) {
            long c = costEnt.getValue();
            while (c >= MaxIntLimit) {
                if (!preview) {
                    RewardService.getInstance().pay(user, costEnt.getKey(), MaxIntLimit, 0);
                }
                c -= MaxIntLimit;
            }
            if (!preview) {
                RewardService.getInstance().pay(user, costEnt.getKey(), (int) c, 0);
            }
        }
        return buyRes;
    }

    @RPCMethodAnnotation(internal = true)
    public RPCGMSyncCityLevel.Response gmSyncCityLevel(RequestContext context, RPCGMSyncCityLevel.Request request) {
        if (WorldUserManager.getInstance().isLocalUser(request.userId)) {
            UserInfo user = AccountService.instance.getUserInfo(request.userId);
            MapNode node = MapNodeManager.getInstance().getMapNodeWrite(user.getCityNodeId());
            if (node.isCity()) {
                Building build = CityService.instance.getBuilding(user, GlobalType.cityMajorCity.id());
                CityNode cityNode = (CityNode) node;
                cityNode.setLevel(build.getLevel());
                cityNode.update();
            }
            RankingManager.instance.recordRanking(RankInfoType.UserMajorCityLevel, user.getId());
        }
        RPCGMSyncCityLevel.Response response = new RPCGMSyncCityLevel.Response();
        return response;
    }

    @RPCMethodAnnotation(internal = true)
    public RPCGMSendCycleRankReward.Response gmSendCycleRankReward(RequestContext context, RPCGMSendCycleRankReward.Request request) {
        if (request.isGroupReward) {
            if (request.userId > 0 && request.rank > 0 && request.score > 0) {
                if (WorldUserManager.getInstance().isLocalUser(request.userId)) {
                    CycleGroupRankActManager.instance.gmSendFinishedctivity(request.userId, request.rank - 1, request.score);
                }
            } else {
                Assertion.isTrue(request.userId > 0 || request.rank > 0 || request.score > 0, RPCErrorType.ErrorDataError, "send group finished reward userId or rank or score value is invalid");
                if (WorldUserManager.getInstance().isLocalUser(request.userId)) {
                    CycleGroupRankActManager.instance.gmSendFinishedctivity();
                }
            }

        } else {
            Assertion.isTrue(request.subTaskType <= 0, RPCErrorType.ErrorDataError, "send group finished sub task reward task type is invalid");
            if (request.userId > 0 && request.rank > 0 && request.score > 0) {
                if (WorldUserManager.getInstance().isLocalUser(request.userId)) {
                    CycleGroupRankActManager.instance.gmSendFinishedSubActivity(request.subTaskType, request.userId, request.rank - 1, request.score);
                }
            } else {
                Assertion.isTrue(request.userId > 0 || request.rank > 0 || request.score > 0, RPCErrorType.ErrorDataError,
                        "send group finished subTask reward userId or rank or score value is invalid");
                if (WorldUserManager.getInstance().isLocalUser(request.userId)) {
                    CycleGroupRankActManager.instance.gmSendFinishedSubActivity(request.subTaskType);
                }
            }

        }
        RPCGMSendCycleRankReward.Response response = new RPCGMSendCycleRankReward.Response();
        return response;
    }

    @RPCMethodAnnotation(internal = true)
    public void gmDeleteUserChatMsg(RequestContext context, RPCGMDeleteUserChatMsg.Request request) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        for (long userId : request.users) {
            List<TopicInfo> topics = dbTool.queryList("select * from " + TopicInfo.EntryTableName + " where user_id=" + userId, TopicInfo.class, new Object[] {});
            for (TopicInfo topic : topics) {
                ChatService.instance.delete(topic);
            }

            List<TopicCommentText> comments = dbTool.queryList("select * from " + TopicCommentText.EntryTableName + " where user_id=" + userId, TopicCommentText.class, new Object[] {});
            for (TopicCommentText comment : comments) {
                TextService.instance.delete(comment);
            }

            List<AllianceChat> chats = dbTool.queryList("select * from " + AllianceChat.EntryTableName + " where user_id=" + userId, AllianceChat.class, new Object[] {});
            for (AllianceChat chat : chats) {
                ChatService.instance.delete(chat);
            }
        }
    }

    public static void main(String[] args) {
        int i = 974468418 + 841180541 + 143365476 * 5 + 52105552 * 10;
        int j = 1124318223 + 1563309763 + 225674441 * 5 + 95748628 * 10;
        System.out.println(i);
        System.out.println(j);

        System.out.println(Integer.MAX_VALUE);
    }

    @RPCMethodAnnotation(internal = true)
    public void gmReloadCurrentKingdomInfo(RequestContext context, RPCGmReloadCurrentKingdomInfo.Request request) {
        KingdomService.instance.finishWar();
    }

    @RPCMethodAnnotation(internal = true)
    public void gmSendPaymentPackage(RequestContext context, RPCGmSendPaymentPackage.Request request) {
        int packageGid = request.gid;
        for (long uid : request.userIds) {
            UserInfo user = AccountService.instance.getUserInfo(uid);
            PaymentOrder order = PaymentService.instance.createOrder(uid, packageGid);

            PackagePaymentConf conf = PaymentConfManager.instance.getPackagePaymentConf(order.getConfKey());
            int groupId = order.getGid() / 10;
            PackagePaymentConfGroup confGroup = PaymentConfManager.instance.getPackagePaymentConfsByChannel(conf.getPaymentChannel()).get(groupId);
            RewardService.getInstance().giveReward(user, GlobalType.freeMojo.id(), conf.getMojo());
            List<Reward> configRewards = new ArrayList<Reward>();
            for (Reward r : conf.getRewards()) {
                int rgid = r.getId();
                if (rgid == GlobalType.mojo.getId()) {
                    rgid = GlobalType.freeMojo.getId();
                }
                configRewards.add(new Reward(rgid, r.getLevel(), r.getCount()));
            }
            RewardService.getInstance().giveRewards(user, configRewards);
            int itemMojo = PaymentService.instance.addPackageRewardLogs(user, configRewards);
            PaymentRecord record = new PaymentRecord();
            record.setGameOrderId(order.getOrderId());
            record.setCreateTime(Time.nowLong());
            record.setSource(order.getSource());
            record.setPaymentChannel(conf.getPaymentChannel());
            record.setSourceOrderId(order.getSourceOrderId());
            record.setCurrencyAmmount(conf.getPrice());
            record.setUserId(order.getUserId());
            record.setGid(order.getGid());
            record.setOrderCreateTime(order.getCreateTime());
            record.setServerId(ConstantConfig.server_id);
            record.setRedeemOrder(order.isRedeemOrder());
            record.setMojo(conf.getMojo());
            record.setPackageActivityId(confGroup.getActivityId());
            record.setPackageRewards(configRewards);
            record.setItemMojo(itemMojo);
            record.setCityLevel(CityService.instance.getCityLevel(order.getUserId()));
            record.setUserLevel(user.getLevel());
            if (conf.getCastleLevel() != null) {
                PaymentService.instance.checkPaymentBuyPoint(user.getId(), conf.getGid(), conf.getSubIndex());
            }

            //添加cn服渠道支持
            if (ChannelUtil.isMaJiaChannel(order.getPaymentChannel())) {
                record.setPaymentChannel(user.getLoginChannel());
            }
            record.setGroupId(conf.getGroupId());

            String text = PaymentConfManager.instance.getText(confGroup.getActivityId(), conf.getTextId(), user.getLanguage());
            Mails.sendPaymentRecordMail(PaymentType.pack, record, text);

            // InviteService.instance.paymentSuccess2(user.getId(),
            // conf.getMojo());
            if (!conf.getAllianceRewards().isEmpty() && user.hasAlliance()) {
                List<AllianceMember> members = AllianceService.instance.getAllianceMembers(user.getAllianceId());
                for (AllianceMember member : members) {
                    WorldUser worldUser = WorldUserManager.getInstance().getUserRead(member.getUserId());
                    String packageName = PaymentConfManager.instance.getText(confGroup.getActivityId(), conf.getTextId(), worldUser.getLanguage());
                    List<Reward> randomReward = conf.getAllianceRandomRewards();
                    randomReward.addAll(conf.getAllianceRewards());
                    List<Reward> allianceRewards = new ArrayList<Reward>();
                    for (Reward r : randomReward) {
                        int rgid = r.getId();
                        if (rgid == GlobalType.mojo.getId()) {
                            rgid = GlobalType.freeMojo.getId();
                        }
                        allianceRewards.add(new Reward(rgid, r.getLevel(), r.getCount()));
                    }
                    Mails.sendAlliancePackageRewards(user.getAllianceId(), member.getUserId(), Reward.getCombineRewards(allianceRewards), packageName);
                }
            }

        }
    }

    @RPCMethodAnnotation(internal = true)
    public void gmAddUraniumCard(RequestContext context, RPCGmAddUraniumCard.Request request) {
        Assertion.isTrue(request.userIds != null && request.userIds.size() > 0, RPCErrorType.ErrorDataError, "send uranium card userIds is null");

        for (Long userId : request.userIds) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            Assertion.isTrue(user != null, RPCErrorType.ErrorDataError, "send uranium user is null  uid=" + userId);
            UraniumCardConf conf = PaymentConfManager.instance.getUraniumCardConfByChannel(user.getLoginChannel());
            UraniumCardInfo cardInfo = UraniumCardService.instance.getUraniumCardInfo(user.getId());
            if (cardInfo == null) {
                cardInfo = UraniumCardService.instance.createUraniumCardInfo(user.getId());
            }
            if (cardInfo.getLeftDays() > 0) {
                cardInfo.setEndTime(cardInfo.getEndTime() + 30 * 24 * 3600 * Time.Second);
            } else {
                cardInfo.setStartTime(Time.nowLong());
                cardInfo.setEndTime(cardInfo.getStartTime() + 30 * 24 * 3600 * Time.Second);
                cardInfo.setLastRewardTime(0);
            }
            UraniumCardService.instance.update(cardInfo);
            //ScheduleEventManager.instance.submit(new FinishUraniumCardBuffEvent(cardInfo.getUserId(), cardInfo.getEndTime()));
            //CityService.instance.refreshUserEffects(user);
            PaymentOrder order = new PaymentOrder();
            order.setUserId(userId);
            order.setGid(conf.getGid());
            order.setPaymentType(PaymentType.uraniumcard);
            order.setCreateTime(Time.nowLong());
            order.setStatus(0);
            order.setAmmount(conf.getPrice());
            order.setPaymentChannel(conf.getPaymentChannel());
            order.setOldAOZCoinMap(user.getAOZCoinMap());
            order.setSource("gmt_month_card");
            PaymentRecord record = PaymentService.instance.buildCommonPaymentRecord(order);
            Mails.sendPaymentRecordMail(PaymentType.uraniumcard, record, "");
        }

    }

    @RPCMethodAnnotation(internal = true)
    public void gmAddMonthCard(RequestContext context, RPCGmAddMonthCard.Request request) {
        Assertion.isTrue(request.userIds != null && request.userIds.size() > 0, RPCErrorType.ErrorDataError, "send month card userIds is null");

        for (Long userId : request.userIds) {
            UserInfo user = AccountService.instance.getUserInfo(userId);

            Assertion.isTrue(user != null, RPCErrorType.ErrorDataError, "send month user is null  uid=" + userId);
            MonthCardConf conf = PaymentConfManager.instance.getMonthCardConfByChannel(user.getLoginChannel());
            MonthCardInfo monthCardInfo = PaymentService.instance.getMonthCardInfo(userId);
            if (monthCardInfo == null) {
                monthCardInfo = PaymentService.instance.createMonthCardInfo(userId);
            }
            if (monthCardInfo.getLeftDays() > 0) {
                monthCardInfo.setEndTime(monthCardInfo.getEndTime() + 30 * 24 * 3600 * Time.Second);
            } else {
                monthCardInfo.setStartTime(Time.nowLong());
                monthCardInfo.setEndTime(monthCardInfo.getStartTime() + 30 * 24 * 3600 * Time.Second);
                monthCardInfo.setLastRewardTime(0);
            }
            PaymentService.instance.updateMonthCardInfo(monthCardInfo);

            PaymentOrder order = new PaymentOrder();
            order.setUserId(userId);
            order.setGid(conf.getGid());
            order.setPaymentType(PaymentType.monthcard);
            order.setCreateTime(System.currentTimeMillis());
            order.setStatus(0);
            order.setAmmount(conf.getPrice());
            order.setPaymentChannel(conf.getPaymentChannel());
            order.setOldAOZCoinMap(user.getAOZCoinMap());
            order.setSource("gmt_month_card");
            PaymentRecord record = PaymentService.instance.buildCommonPaymentRecord(order);
            Mails.sendPaymentRecordMail(PaymentType.monthcard, record, "");
        }

    }

    @RPCMethodAnnotation(internal = true)
    public void gmAddWeekCard(RequestContext context, RPCGmAddWeekCard.Request request) {
        for (long userId : request.users) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            if (user != null && user.isLocalUser()) {
                WeekCardConf conf = PaymentConfManager.instance.getWeekCardConfByType(request.weekCardType, user.getLoginChannel());
                if (conf != null) {
                    WeekCardInfo info = WeekCardService.instance.getWeekCardInfo(user.getId(), conf.getGid());
                    if (info == null) {
                        info = WeekCardService.instance.createWeekCardInfo(user.getId(), conf.getGid());
                    }
                    if (info.getLeftDays() > 0) {
                        if (conf.getType() == WeekCardConfType.autoKM.id()) {
                            info.setEndTimeSpecial(info.getEndTime() + Time.Week);
                        } else {
                            info.setEndTime(info.getEndTime() + Time.Week);
                        }
                    } else {
                        info.setStartTime(Time.nowLong());
                        if (conf.getType() == WeekCardConfType.autoKM.id()) {
                            info.setEndTimeSpecial(Time.nowLong() + Time.Week);
                        } else {
                            info.setEndTime(info.getStartTime() + Time.Week);
                        }
                        
                        info.setLastRewardTime(0);
                    }
                    WeekCardService.instance.update(info);

                    RewardService.getInstance().giveRewards(user, conf.getExtraRewards());

                    PaymentOrder order = new PaymentOrder();
                    order.setUserId(user.getId());
                    order.setGid(conf.getGid());
                    order.setPaymentType(PaymentType.weekcard);
                    order.setCreateTime(Time.nowLong());
                    order.setStatus(0);
                    order.setAmmount(conf.getPrice());
                    order.setPaymentChannel(conf.getPaymentChannel());
                    order.setOldAOZCoinMap(user.getAOZCoinMap());
                    PaymentRecord record = PaymentService.instance.buildCommonPaymentRecord(order);

                    Mails.sendPaymentRecordMail(PaymentType.weekcard, record, "");
                }
            }
        }
    }

    @RPCMethodAnnotation(internal = true)
    public void gmChangeServer(RequestContext context, RPCGmChangeServer.Request request) {
        long randomNodeId = WorldMapRegionManager.instance.getRandomScrollCityNodeId();
        UserDataService.instance.transferToServer(request.userId, request.server, randomNodeId, true);
    }

    @RPCMethodAnnotation(internal = true)
    public RPCGMAddPayment.Response addPaymentMojo(RequestContext context, RPCGMAddPayment.Request request) throws Exception {
        String localSign = getPayResultSign(request.currencyAmount, request.source, request.sourceOrderId, request.gameOrderId);
        RPCGMAddPayment.Response response = new RPCGMAddPayment.Response();
        if (!localSign.equals(request.sign)) {
            response.message = "check sign error";
            response.status = 0;
        } else {
            String gameOrderId = request.gameOrderId;
            if (request.gid != null && request.gid > 0 && StringUtils.isEmpty(gameOrderId)) {
                gameOrderId = PaymentService.instance.createOrder(request.userId, request.gid).getOrderId();
            }
            UserInfo user = AccountService.instance.getUserInfo(request.userId);
            if (user == null) {
                response.message = "user is not exist";
                response.status = 0;
                return response;
            }
            response = PaymentService.instance.gmAddPaymend(user, request.source, request.currencyAmount, request.sourceOrderId, gameOrderId);
        }
        return response;
    }

    protected String getPayResultSign(float currencyAmount, String source, String sourceOrderId, String gameOrderId) {
        String key = "scfoodforthought";
        BigDecimal b = new BigDecimal(currencyAmount);
        float amount = b.setScale(2, BigDecimal.ROUND_HALF_UP).floatValue();
        String str = amount + source + sourceOrderId + gameOrderId + key;
        return MD5.Encoder(str);
    }

    @RPCMethodAnnotation(internal = true)
    public RPCGmDeleteTopic.Response gmDeleteTopic(RequestContext context, RPCGmDeleteTopic.Request request) {
        String resultStr = "success";
        TopicInfo topic = ChatService.instance.findTopic(request.topicId);
        ChatService.instance.delete(topic);

        RPCGmDeleteTopic.Response resp = new RPCGmDeleteTopic.Response();
        resp.result = resultStr;
        return resp;
    }

    @RPCMethodAnnotation(internal = true)
    public RPCGmDeleteTopicComment.Response gmDeleteTopicComment(RequestContext context, RPCGmDeleteTopicComment.Request request) {
        String resultStr = "success";
        TopicInfo topic = ChatService.instance.findTopic(request.topicId);
        if (topic != null) {
            topic.getComments().remove(request.commentId);
            ChatService.instance.update(topic);
        }
        TextService.instance.delete(TopicCommentText.class, request.commentId);

        RPCGmDeleteTopicComment.Response resp = new RPCGmDeleteTopicComment.Response();
        resp.result = resultStr;
        return resp;
    }
    
    
    @RPCMethodAnnotation(internal = true)
    public RPCGmDeleteItem.Response gmDeleteItem(RequestContext context, RPCGmDeleteItem.Request request) {
        UserInfo user = AccountService.instance.getUserInfo(request.userId);
        Assertion.isTrue(user.isLocalUser(), RPCErrorType.ErrorDataError, "user %d not local user", request.userId);
        List<Integer> costs = Lists.newArrayList(request.rewards);
        Assertion.isTrue(costs.size() % 3 == 0, RPCErrorType.ErrorDataError, "user %d cost item error", user.getId());
        StringBuilder sb = new StringBuilder();
        for (int idx = 0; idx < costs.size(); idx += 3) {
            int gid = costs.get(idx);
            int origionLvl = costs.get(idx + 1);
            int dbLvl = ConfUtil.getDataLevel(origionLvl);
            int cnt = costs.get(idx + 2);
            sb.append("gmDeleteItem user " + user.getId() + " :");
            ItemInfo item = ItemService.instance.getItem(user.getId(), gid, dbLvl);
            if (item == null) {
                sb.append("old[" + gid + "," + dbLvl + "," + 0 + "]");
                sb.append("sub[" + gid + "," + dbLvl + "," + cnt + "]");
                sb.append("new[" + gid + "," + dbLvl + "," + 0 + "]");
                continue;
            } else {
                sb.append("old[" + gid + "," + dbLvl + "," + item.getCount() + "]");
                sb.append("sub[" + gid + "," + dbLvl + "," + cnt + "]");
                int newCnt = item.getCount() - cnt;
                if (newCnt > 0) {
                    item.setCount(newCnt);
                    ItemService.instance.update(item);
                    sb.append("new[" + gid + "," + dbLvl + "," + item.getCount() + "]");
                } else {
                    sb.append("new[" + gid + "," + dbLvl + "," + 0 + "]");
                    ItemService.instance.delete(item);
                }
            }
            sb.append("\n");
        }
        LoggerService.debug(sb.toString());
        RPCGmDeleteItem.Response resp = new RPCGmDeleteItem.Response();
        resp.result = "success:" + sb.toString();
        return resp;
    }

    @RPCMethodAnnotation(internal = true)
    public RPCGmDeleteItem.Response gmClearAllianceDesc(RequestContext context, RPCGmClearAllianceDesc.Request request) {
        RPCGmDeleteItem.Response resp = new RPCGmDeleteItem.Response();
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(request.allianceId);
        if(alliance == null){
            resp.result = "alliance not exist";
            return resp;
        }
        Assertion.isTrue(alliance.isLocalAlliance(), RPCErrorType.ErrorDataError, "user %d not local user", request.allianceId);
        StringBuilder sb = new StringBuilder();
        
        LoggerService.debug(sb.toString());
        sb.append("old[" +alliance.getAnnouncement() + "]");
        alliance.setAnnouncement("");
        AllianceService.instance.update(alliance);
        resp.result = "success:" + sb.toString();
        return resp;
    }
    
    @RPCMethodAnnotation(internal = true)
    public RPCGmQueryUserEffect.Response queryUserEffect(RequestContext context, RPCGmQueryUserEffect.Request request) {
        UserInfo user = AccountService.instance.getUserInfo(request.userId);
        if (user == null) {
            RPCGmQueryUserEffect.Response response = new RPCGmQueryUserEffect.Response();
            response.resultList.add("没有找到用户!");
            return response;
        } else {
            RPCGmQueryUserEffect.Response response = new RPCGmQueryUserEffect.Response();
            response.resultList.addAll(request.type == 0 ? listUserSourceEffect(user) : listUserEffectBySource(user));
            return response;
        }
    }

    private String getTechEffectString(int gid) {
        GameEnum enumValue = IdEnum.tryGet(TechEffectType.class, gid);
        return enumValue != null ? enumValue.toString() : new Integer(gid).toString();
    }

    private List<String> listUserSourceEffect(UserInfo user) { //列出用户每一个数据来源的属性值
        Map<String, Map<Integer, Integer>> mapBySource = CityService.instance.getUserEffectMapBySource(user);
        List<String> result = Lists.newArrayList();
        for (Entry<String, Map<Integer, Integer>> entry : mapBySource.entrySet()) {
            result.add("效果来源: " + entry.getKey());
            for (Entry<Integer, Integer> gidAndValue : entry.getValue().entrySet()) {
                int gid = gidAndValue.getKey();
                int value = gidAndValue.getValue();
                result.add("---------效果 " + getTechEffectString(gid) + "(" + gid + ")=" + value);
            }
            result.add("-----------------------------");
        }
        return result;
    }

    private List<String> listUserEffectBySource(UserInfo user) {
        Map<String, Map<Integer, Integer>> mapBySource = CityService.instance.getUserEffectMapBySource(user);
        Map<Integer, Integer> newEffectMap = CityService.instance.getUserEffectMapNew(user);

        Set<Integer> gidSets = new HashSet<Integer>();
        for (Map<Integer, Integer> effectMap : mapBySource.values()) {
            gidSets.addAll(effectMap.keySet());
        }

        List<String> result = Lists.newArrayList();
        for (Integer gid : gidSets) {
            int totalValue = newEffectMap.containsKey(gid) ? newEffectMap.get(gid) : 0;
            result.add("效果 " + getTechEffectString(gid) + "(" + gid + ")最终取值=" + totalValue);
            for (Entry<String, Map<Integer, Integer>> sourceEntry : mapBySource.entrySet()) {
                if (sourceEntry.getValue().containsKey(gid)) {
                    result.add("-----来自 " + sourceEntry.getKey() + " 值=" + sourceEntry.getValue().get(gid));
                }
            }
            result.add("-----------------------------");
        }
        return result;
    }
    
    @RPCMethodAnnotation(internal = true)
    public void gmAddBattlePass(RequestContext context, RPCGmAddBattlePass.Request request) {
        Assertion.isTrue(request.userIds != null && request.userIds.size() > 0, RPCErrorType.ErrorDataError, "send battle pass userIds is null");

        long activityId = request.activityId;
        for (Long userId : request.userIds) {
            UserInfo user = AccountService.instance.getUserInfo(userId);

            Assertion.isTrue(user != null, RPCErrorType.ErrorDataError, "send battle pass user is null  uid=" + userId);

            BattlePassCardConf conf = PaymentConfManager.instance.getBattlePassConfByChannel(user.getLoginChannel());
            if (conf != null) {
                BattlePassActivityConf activityConf = BattlePassActivityManager.instance.getActivity(activityId);
                if (activityConf != null) {
                    UserBattlePassActivity userBattlePass = BattlePassService.instance.findUserBattlePass(user.getId(), activityConf.getId());
                    Assertion.isTrue(activityConf.isValid(), RPCErrorType.ErrorDataError, "send battle pass conf is valid  activityId=" + activityId);
                    Assertion.isTrue(!userBattlePass.isBuyBattlePass(), RPCErrorType.ErrorDataError, "send battle pass user already buy  uid=" + userId+" activityId="+activityId);

                    userBattlePass.setBuyBattlePass(true);
                    BattlePassService.instance.update(userBattlePass);
                    //BattlePassService.instance.addBuildQueue(userId, activityConf);
                    
                    /**BattlePassService.instance.update(userBattlePass);
                    PaymentOrder order = new PaymentOrder();
                    order.setUserId(userId);
                    order.setGid(conf.getGid());
                    order.setPaymentType(PaymentType.battlePass);
                    order.setCreateTime(System.currentTimeMillis());
                    order.setStatus(0);
                    order.setAmmount(conf.getPrice());
                    order.setPaymentChannel(conf.getPaymentChannel());
                    PaymentRecord record = PaymentService.instance.buildCommonPaymentRecord(order);
                    record.setActName("battlepass");
                    record.setIp(AccountExtService.instance.getUserIp(user.getId()));
                    record.setDeviceId(user.getDeviceId());
                    record.setPackageActivityId(activityConf.getId());
                    PaymentService.instance.createPaymentRecord(record);*/
                    
                } 
            }
        }
    }
    
    @RPCMethodAnnotation(internal = true)
    public RPCGmNewSendRewardMail.Response gmNewSendRewardMail(RequestContext context, RPCGmNewSendRewardMail.Request request) {
        Set<Long> userIds = Sets.newHashSet();
        for (long uid : request.userIds) {
            if (WorldUserManager.getInstance().isLocalUser(uid)) {
                userIds.add(uid);
            }
        }

        RPCGmNewSendRewardMail.Response response = new RPCGmNewSendRewardMail.Response();
        for (long allianceId : request.allianceIds) {
            List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
            for (AllianceMember member : members) {
                if (WorldUserManager.getInstance().isLocalUser(member.getUserId())) {
                    userIds.add(member.getUserId());
                }
            }
        }

        List<Reward> rewards = Lists.newArrayList();
        if (request.rewards != null && request.rewards.size() > 0) {
            for (int index = 0; index < request.rewards.size(); index += 3) {
                int gid = request.rewards.get(index);
                int level = ConfUtil.getDataLevel(request.rewards.get(index + 1));
                int count = request.rewards.get(index + 2);

                rewards.add(new Reward(gid, level, count));
            }
        }

        for (long userId : userIds) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            Locale locale = user.getLanguage().locale();
            String title = LocaleUtil.getL10nString(locale, request.titleMap);
            String content = LocaleUtil.getL10nString(locale, request.contentMap);
            String url = LocaleUtil.getL10nString(locale, request.urls);

            boolean isEmailReward = false;
            if (!StringUtils.isEmpty(title) && !StringUtils.isEmpty(content)) {
                content = content.replaceAll("\\r", "\n");
                content = content.replaceAll("\\n", "\n");
                SysMail mail = new SysMail();
                mail.setSender(request.sender);
                mail.setReceiver(userId);
                mail.setUserId(userId);
                mail.setMailType(IdEnum.get(MailType.class, request.mailType));
                if (!StringUtils.isEmpty(url)) {
                    mail.setUrl(url);
                }
                MailText titleText = TextService.instance.createMailText(MailTextType.Title, user.getLanguage(), title);
                mail.setTitle(titleText.getId());

                MailText contentText = TextService.instance.createMailText(MailTextType.Content, user.getLanguage(), content);
                mail.setContent(contentText.getId());

                mail.setStart(0);
                mail.setEnd(0);

                if (!request.isPay && rewards.size() > 0) {
                    mail.setReward(RewardUtil.toList(rewards));
                    MailService.instance.createRewardMail(mail);
                    isEmailReward = true;
                } else {
                    MailService.instance.createNewMail(mail);
                }

            }

            if (!request.isPay) {
                if (!isEmailReward) {
                    RewardService.getInstance().giveRewards(user, rewards);
                }
            } else {
                if (request.payType == 0) {
                    RewardService.getInstance().pay(user, rewards);
                } else if (request.payType == 1) {
                    long buyRes = parseResourceToBuyValue(rewards);
                    LoggerService.debug("gmSendMail delete building from pay resouse 2 buyRes=" + buyRes);
                    StringBuilder builder = new StringBuilder();
                    deleteResWithLog(user.getId(), buyRes, builder, false, rewardContainsMojo(rewards));
                    response.result = builder.toString();
                } else if (request.payType == 2) {
                    for (Reward reward : rewards) {
                        RewardService.getInstance().removeOrClearReward(user, reward.getId(), reward.getCount(), reward.getLevel());
                    }

                }
            }

        }
        if (response.result == null) {
            response.result = "success";
        }
        return response;
    }
    
    @RPCMethodAnnotation(internal = true)
    public void transferChief(RequestContext context, RPCGmTransferChief.Request request) {

        List<Long> list = GameUtility.splitAsLongList(request.userIds, ",");

        for (int i = 0; i < list.size(); i += 2) {
            long chiefId = list.get(i);
            long newChiefId = list.get(i + 1);

            Assertion.isTrue(AllianceService.instance.isAllianceChief(chiefId), RPCErrorType.ErrorDataError, "user %d is not chief", chiefId);
            UserInfo userInfo = AccountService.instance.getUserInfo(chiefId);
            SpaceWarService.instance.checkAllianceOpLimitInWarTime(userInfo.getAllianceId());
//            SuperCarnivalService.instance.checkAllianceOpLimitInWarTime(userInfo.getAllianceId());
//            Assertion.isFalse(SurvialWarService.instance.isAllianceJoinWar(userInfo.getAllianceId()), RPCErrorType.ErrorLegendWarLimit, "user %d is join survial war", userInfo.getId());

            UserInfo targetUserInfo = AccountService.instance.getUserInfo(newChiefId);
            Assertion.isTrue(userInfo.getId() != targetUserInfo.getId(), RPCErrorType.ErrorDataError, "user %d and user %d is same user", userInfo.getId(), targetUserInfo.getId());
            Assertion.isTrue(userInfo.getAllianceId() == targetUserInfo.getAllianceId(), RPCErrorType.ErrorDataError, "user %d and user %d not in the same alliance", userInfo.getId(), targetUserInfo
                    .getId());

            AllianceService.instance.setRank(newChiefId, ConstantConfig.alliance_member_rank5, "transferChief");
            AllianceService.instance.setRank(chiefId, ConstantConfig.alliance_member_rank1, "transferChief");
            WorldAllianceManager.getInstance().refreshAlliance(userInfo.getAllianceId());
            RankingManager.instance.refreshAllAllianceRanks(userInfo.getAllianceId());
            WorldAllianceManager.getInstance().getAllianceLogger(userInfo.getAllianceId()).addChangeChiefEvent(newChiefId);

            KingdomService.instance.pushSetKingMsg(Lists.newArrayList(userInfo.getId(), targetUserInfo.getId()));
        }

    }
    
    @RPCMethodAnnotation(internal = true)
    public void gmVertifyStar(RequestContext context, RPCGmVertifyStar.Request request) {
        if (request.vertifyUser == 0) {
            return;
        }
        ExpeditionWarMailManager.tryCreateSetStarMail(request.vertifyUser, request.vertifyStatus);
    }
    
    @RPCMethodAnnotation(internal = true)
    public RPCGmSendWelfareMail.Response gmSendWelfareMail(RequestContext context, RPCGmSendWelfareMail.Request request) {
        Set<Long> userIds = Sets.newHashSet();
        for (long uid : request.userIds) {
            if (WorldUserManager.getInstance().isLocalUser(uid)) {
                userIds.add(uid);
            }
        }
        List<Reward> rewards = Lists.newArrayList();
        if (request.rewards != null && request.rewards.size() > 0) {
            for (int index = 0; index < request.rewards.size(); index += 3) {
                int gid = request.rewards.get(index);
                int level = ConfUtil.getDataLevel(request.rewards.get(index + 1));
                int count = request.rewards.get(index + 2);

                rewards.add(new Reward(gid, level, count));
            }
        }
        if (request.isSendMail == null || request.isSendMail) {
            for (long userId : userIds) {
                UserInfo user = AccountService.instance.getUserInfo(userId);
                if (user.isLocalUser()) {
                    WelfareMail mail = new WelfareMail();
                    mail.setUserId(user.getId());
                    mail.setReceiver(user.getId());
                    mail.setMailType(MailType.Welfare);
                    mail.setReward(RewardUtil.toList(rewards));
                    if (mail.getReward().isEmpty()) {
                        MailService.instance.createNewMail(mail);
                    } else {
                        MailService.instance.createRewardMail(mail);
                    }
                    LoggerService.debug("welfare mail to user {} , rewards {} ", user.getId(), JSON.toJSONString(mail.getReward()));
                }
            }
        } else {
            for (long userId : userIds) {
                UserInfo user = AccountService.instance.getUserInfo(userId);
                if (user.isLocalUser()) {
                    Map<GlobalType, Integer> oldFlameMap = user.getAOZCoinMap();
                    RewardService.getInstance().giveRewards(user, rewards, false);
                    LoggerService.debug("welfare reward to user {} , rewards {} ", user.getId(), Reward.toStringFromList(rewards));
                    PaymentService.instance.addUserAOZCoinLog(user, "gmSendWelfareMail", oldFlameMap);
                }
            }
        }

        RPCGmSendWelfareMail.Response resp = new RPCGmSendWelfareMail.Response();
        resp.result = "success";
        return resp;
    }

    @RPCMethodAnnotation(internal = true)
    public RPCGmQueryAllianceBattle.Response gmQueryAllianceBattle(RequestContext context, RPCGmQueryAllianceBattle.Request request) {
        AllianceBattle allianceBattle = AllianceBattleManager.getInstance().getAllianceBattle(request.allianceId);
        RPCGmQueryAllianceBattle.Response response = new RPCGmQueryAllianceBattle.Response();
        response.resultList = new ArrayList<>();
        if (allianceBattle == null) {
            response.resultList.add("can not find allianceBattle!");
        } else {
            String s = allianceBattle.toString();
            for (String part : s.split("\n")) {
                response.resultList.add(part);
            }
        }
        return response;
    }
    
    @RPCMethodAnnotation(internal = true)
    public void gmRecycleUserResource(RequestContext context, RPCGmRecycleUserResource.Request request) {
        Set<Long> userIds = Sets.newHashSet();
        for (long uid : request.userIds) {
            if (WorldUserManager.getInstance().isLocalUser(uid)) {
                userIds.add(uid);
            }
        }
        for (long userId : userIds) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            user.setRes(GlobalType.food, 0);
            user.setRes(GlobalType.oil, 0);
            user.setRes(GlobalType.iron, 0);
            user.setRes(GlobalType.rareEarth, 0);
            AccountService.instance.update(user);
            
            SysMail mail = new SysMail();
            mail.setReceiver(userId);
            mail.setUserId(userId);
            mail.setMailType(MailType.RecycleResource);
            MailService.instance.createNewMail(mail);
        }
    }
    
    @RPCMethodAnnotation(internal = true)
    public RPCCheckUserToken.Response gmUserToken(RequestContext context, RPCCheckUserToken.Request request) {
        RPCCheckUserToken.Response res = new RPCCheckUserToken.Response();
        LoggerService.debug("gmUserToken userId {} token {} alli {}", request.userId, request.token, request.allianceId);
        if (request.userId != 0) {
            UserInfo user = AccountService.instance.getUserInfo(request.userId);
            if (user != null && user.getToken().equals(request.token)) {
                res.state = true;
            }
        } else {
            AllianceMember member = AllianceService.instance.getAllianceChief(request.allianceId);
            if (member != null) {
                UserInfo user = AccountService.instance.getUserInfo(member.getUserId());
                if (user != null && user.getToken().equals(request.token)) {
                    res.state = true;
                }
            }
        }
        return res;
    }
    
    @RPCMethodAnnotation(auth = false)
    public RPCGMQueryUserOnline.Response gmQueryUserOnline(RequestContext context, RPCGMQueryUserOnline.Request request) {
    	RPCGMQueryUserOnline.Response response = new RPCGMQueryUserOnline.Response();
    	boolean isOnline = WorldUserManager.getInstance().isOnline(request.userId);
    	response.online = isOnline;
        return response;
    }

    @RPCMethodAnnotation(internal = true)
    public void gmChangeTitanInfo(RequestContext context, RPCGmChangeTitanInfo.Request request) {
        if (StringUtils.isBlank(request.userIds)) {
            LoggerService.debug("gmChangeInfo userIds is null");
            return;
        }
        // 给玩家设置一个修改名字的cd(接口传来的单位H)，服务器用秒判断
        int cd = 0;
        if (request.cd > 0) {
            cd = request.cd * (int) TimeUnit.HOURS.toSeconds(1) + Time.nowInt();
        }
        String[] idArr = request.userIds.split(",");
        StringBuilder idsLog = new StringBuilder();
        Set<Integer> typeSet = Sets.newHashSet(1,2,3,4,5);
        if (typeSet.contains(request.type)) {
            for (String userIds : idArr) {
                Long userId = Long.parseLong(userIds);
                UserInfo user = AccountService.instance.getUserInfo(userId);
                if (user == null) {
                    continue;
                }
                Fighter fighter = FighterService.instance.getFighter(userId, request.type);
                if (fighter == null) {
                    continue;
                }
                Fighter mainFighter;
                boolean needUpdateMainFighter = false;
                if (fighter.getNumber() == 1) {
                    mainFighter = fighter;
                } else {
                    needUpdateMainFighter = true;
                    mainFighter = FighterService.instance.getMainFighter(user.getId());
                }
                fighter.setName("");
                if (needUpdateMainFighter) {
                    mainFighter.setNextNameResetTime(cd);
                    FighterService.instance.updateFighter(mainFighter);
                } else {
                    fighter.setNextNameResetTime(cd);
                }
                FighterService.instance.updateFighter(fighter);
                idsLog.append(userId).append(",").append(fighter.getNumber()).append(".");
            }
        } else {
            typeSet = Sets.newHashSet(0, 20, 21);
            if (typeSet.contains(request.type)) {
                if (request.type == 0) {
                    typeSet.remove(0);
                } else if (request.type == 20) {
                    typeSet.remove(0);
                    typeSet.remove(21);
                } else {
                    typeSet.remove(0);
                    typeSet.remove(20);
                }
                for (String userIds : idArr) {
                    Long userId = Long.parseLong(userIds);
                    UserInfo user = AccountService.instance.getUserInfo(userId);
                    if (user == null) {
                        continue;
                    }
                    List<Titan> titans = TitanService.instance.getTitans(userId);
                    if (titans == null || titans.isEmpty()) {
                        continue;
                    }
                    for (Integer titanType : typeSet) {
                        Titan titan = TitanService.instance.getTitan(userId, titanType);
                        if (titan == null) {
                            continue;
                        }
                        titan.setName("");
                        titan.setNameCD(cd);
                        TitanService.instance.updateTitan(titan);
                        idsLog.append(userId).append(",").append(titanType).append(".");
                    }
                }
            }
        }
        idsLog.append(" end change info.");
        LoggerService.debug("gmChangeInfo reset name. ids: {}", idsLog.toString());
    }
    
    @SuppressWarnings("rawtypes")
    @RPCMethodAnnotation(internal = true)
    public RPCGmQueryBattleChat.Response gmQueryBattleChat(RequestContext context, RPCGmQueryBattleChat.Request request) {
        RPCGmQueryBattleChat.Response resp = new RPCGmQueryBattleChat.Response();
        JdbcDBTool readDbTool = BattleChatService.instance.getReadDbTool();
        String sql = "select id, user_id, create_time, emoji, text_id from " + BattleChatTopic.EntryTableName + " where user_id=?;";
        List<Map> resultMap = readDbTool.getList(sql, new Object[] { request.userId });
        for (Map row : resultMap) {
            ViewGMBattleChat view = new ViewGMBattleChat();
            view.id = ((Number) row.get("id")).longValue();
            view.time = ((Number) row.get("create_time")).longValue();
            int emoji = ((Number) row.get("emoji")).intValue();
            long textId = ((Number) row.get("text_id")).longValue();
            if (textId > 0) {
                BattleChatTopicContentText content = readDbTool.get(BattleChatTopicContentText.class, textId);
                GameLanguage fromLan = content.getDefaultLan();
                String text = content.getText(fromLan);
                view.text = text;
                resp.topics.add(view);
            } else if (emoji > 0) {
                view.emoji = emoji;
                resp.topics.add(view);
            }
        }
        sql = "select id, user_id, create_time, emoji, text_id from " + BattleChatComment.EntryTableName + " where user_id=?;";
        resultMap = readDbTool.getList(sql, new Object[] { request.userId });
        for (Map row : resultMap) {
            ViewGMBattleChat view = new ViewGMBattleChat();
            view.id = ((Number) row.get("id")).longValue();
            view.time = ((Number) row.get("create_time")).longValue();
            int emoji = ((Number) row.get("emoji")).intValue();
            long textId = ((Number) row.get("text_id")).longValue();
            if (textId > 0) {
                BattleChatTopicContentText content = readDbTool.get(BattleChatTopicContentText.class, textId);
                GameLanguage fromLan = content.getDefaultLan();
                String text = content.getText(fromLan);
                view.text = text;
                resp.comments.add(view);
            } else if (emoji > 0) {
                view.emoji = emoji;
                resp.comments.add(view);
            }
        }
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGMQueryWebPayBonus.Response gmQueryWebPayBonus(RequestContext context, RPCGMQueryWebPayBonus.Request request) {
        RPCGMQueryWebPayBonus.Response resp = new RPCGMQueryWebPayBonus.Response();
        WebPayBonusActivityConf conf = WebPayBonusActivityManager.instance.getCurrentActivityConf();
        if (conf == null) {
            return resp;
        }
        UserWebPayBonusLog log = WebPayBonusActivityService.instance.getOrCreateLog(request.userId, conf.getBase().getId());
        for (int gid : conf.getBonuses().keySet()) {
            if (!log.getPaid().contains(gid)) {
                resp.gids.add(gid);
            }
        }
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGMQueryWebPayAccumulate.Response gmQueryWebPayAccumulate(RequestContext context, RPCGMQueryWebPayAccumulate.Request request) {
        RPCGMQueryWebPayAccumulate.Response resp = new RPCGMQueryWebPayAccumulate.Response();
        AccumulateWebActivityConf conf = AccumulateWebActivityManager.instance.getCurrentActConf();
        if (conf != null) {
            resp.accumulateWebList = conf.toViewWeb();
            resp.accumulateWebItemList = conf.toViewWebItem();
        }
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGMQueryWebPayUser.Response gmQueryWebPayUser(RequestContext context, RPCGMQueryWebPayUser.Request request) {
        RPCGMQueryWebPayUser.Response resp = new RPCGMQueryWebPayUser.Response();
        AccumulateWebActivityConf webPaymentConf = AccumulateWebActivityManager.instance.getCurrentActConf();
        if (webPaymentConf != null) {
            UserAccumulateWebPayActivity activity = AccumulateWebActivityManager.instance.getUserAccumulateWebActivity(request.userId, webPaymentConf.id());
            if (activity != null) {
                resp.payAmount = activity.getPayAmount();
            } else {
                resp.payAmount = 0;
            }
        }
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGMWebPayMonthlyActivity.Response gmWebPayMonthlyActivity(RequestContext context, RPCGMWebPayMonthlyActivity.Request request) {
        WebPaymentMonthlyActivityConf conf = WebPaymentMonthlyActivityManager.instance.getCurrentActConf();
        RPCGMWebPayMonthlyActivity.Response response = new RPCGMWebPayMonthlyActivity.Response();
        if (conf != null) {
            UserInfo user = AccountService.instance.getUserInfo(request.userId);
            if (user != null && user.isLocalUser()) {
                if (request.opType == 1) {
                    UserWebPaymentMonthlyActivity activity = WebPaymentMonthlyActivityManager.instance.getUserWebPaymentMonthlyActivity(user.getId(), conf.id());
                    response.loginReward = activity.isWebLoginReward();
                    response.purchaseReward = activity.isWebPurchaseReward();
                } else if (request.opType == 2) {
                    WebPaymentMonthlyActivityManager.instance.processWebPay(user, true, null);
                    response.loginReward = true;
                    UserWebPaymentMonthlyActivity activity = WebPaymentMonthlyActivityManager.instance.getUserWebPaymentMonthlyActivity(user.getId(), conf.id());
                    response.purchaseReward = activity.isWebPurchaseReward();
                }
            }
        }
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGMWebPaymentInvitationProgress.Response gmWebPaymentInvitationProgress(RequestContext context, RPCGMWebPaymentInvitationProgress.Request request) {
        RPCGMWebPaymentInvitationProgress.Response response = new RPCGMWebPaymentInvitationProgress.Response();
        WebPaymentInvitationActivityConf conf = WebPaymentInvitationActivityManager.instance.getCurrentActConf();
        if (conf != null) {
            UserWebPaymentInvitationActivity activity = WebPaymentInvitationActivityManager.instance.getUserWebPaymentInvitationActivity(request.userId, conf.getBase().getId());
            if (activity != null) {
                response.progress = activity.getCurrentPoint();
            } else {
                response.progress = 0;
            }
        }
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGMAddUserProtect.Response gmAddUserProtect(RequestContext context, RPCGMAddUserProtect.Request request) {
        RPCGMAddUserProtect.Response resp = new RPCGMAddUserProtect.Response();
        long userId = request.userId;
        long time = request.duration * Time.Minute;
        CityBuff shieldBuff = CityBuffService.instance.findBuff(userId, GlobalType.itemProtect);
        if (shieldBuff == null) {
            shieldBuff = CityBuffService.instance.createBuff(userId, GlobalType.itemProtect.id(), 0, Time.nowLong() + time);
        } else {
            shieldBuff.setExpireTime(shieldBuff.getExpireTime() + time);
            CityBuffService.instance.update(shieldBuff);
        }
        ScheduleEventManager.instance.submit(new FinishCityBuffEvent(userId, GlobalType.itemProtect.id(), shieldBuff.getExpireTime()));

        UserInfo user = AccountService.instance.getUserInfo(userId);
        CityService.instance.refreshUserEffects(user);
        MapNodeManager.getInstance().syncCityNodeView(user);
        return resp;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGMDeductUserAozCoin.Response gmDeductUserAozCoin(RequestContext context, RPCGMDeductUserAozCoin.Request request) {
        RPCGMDeductUserAozCoin.Response response = new RPCGMDeductUserAozCoin.Response();
        List<Long> userCoin = request.userCoin;
        Assertion.isTrue(userCoin.size() % 2 == 0, RPCErrorType.ErrorDataError, "param error");
        List<Long> userIds = new ArrayList<>();
        List<Integer> coins = new ArrayList<>();
        for (int i = 0; i < userCoin.size(); i += 2) {
            userIds.add(userCoin.get(i));
            coins.add(userCoin.get(i + 1).intValue());
        }
        double mojoRate = 20.0d;
        double rareEarthRate = 833.33d;
        double ironRate = 1666.67d;
        double oilRate = 10000d;
        double foodRate = 10000d;
        for (int i = 0; i < userIds.size(); i++) {
            long userId = userIds.get(i);
            if (!WorldUserManager.getInstance().isLocalUser(userId)) {
                continue;
            }
            int coin = coins.get(i);
            UserInfo user = AccountService.instance.getUserInfo(userId);
            int oriCoin = user.getAozCoin();
            int oriMojo = user.getMojoAndFreeMojo();
            long oriRareEarth = user.getTotalRes(GlobalType.rareEarth);
            long oriIron = user.getTotalRes(GlobalType.iron);
            long oriOil = user.getTotalRes(GlobalType.oil);
            long oriFood = user.getTotalRes(GlobalType.food);
            int changeCoin = 0;
            int changeMojo = 0;
            int changeRareEarth2 = 0;
            int changeRareEarth = 0;
            int changeIron2 = 0;
            int changeIron = 0;
            int changeOil2 = 0;
            int changeOil = 0;
            int changeFood2 = 0;
            int changeFood = 0;
            if (coin > oriCoin) {
                changeCoin = oriCoin;
                RewardService.getInstance().pay(user, GlobalType.aozCoin.id(), oriCoin);
                coin -= oriCoin;
            } else {
                changeCoin = coin;
                RewardService.getInstance().pay(user, GlobalType.aozCoin.id(), coin);
                coin = 0;
            }
            if (coin > 0) {
                int deductMojo = (int) Math.floor(coin * mojoRate);
                if (deductMojo > oriMojo) {
                    changeMojo = oriMojo;
                    RewardService.getInstance().pay(user, GlobalType.mojo.id(), oriMojo);
                    coin -= ((int) Math.floor(oriMojo / mojoRate));
                } else {
                    changeMojo = deductMojo;
                    RewardService.getInstance().pay(user, GlobalType.mojo.id(), deductMojo);
                    coin = 0;
                }
            }
            if (coin > 0) {
                long deductRareEarth = (long) Math.floor(coin * rareEarthRate);
                int rareEarth2 = user.getRes(ResSlot.Second, GlobalType.rareEarth);
                int rareEarth = user.getRes(ResSlot.First, GlobalType.rareEarth);
                if (deductRareEarth > oriRareEarth) {
                    changeRareEarth2 = rareEarth2;
                    changeRareEarth = rareEarth;
                    RewardService.getInstance().pay(user, GlobalType.rareEarth.id(), rareEarth2);
                    RewardService.getInstance().pay(user, GlobalType.rareEarth.id(), rareEarth);
                    coin -= ((int) Math.floor(oriRareEarth / rareEarthRate));
                } else {
                    if (deductRareEarth > rareEarth2) {
                        changeRareEarth2 = rareEarth2;
                        RewardService.getInstance().pay(user, GlobalType.rareEarth.id(), rareEarth2);
                        deductRareEarth -= rareEarth2;
                    }
                    if (deductRareEarth > 0) {
                        changeRareEarth = (int) deductRareEarth;
                        RewardService.getInstance().pay(user, GlobalType.rareEarth.id(), (int) deductRareEarth);
                    }
                    coin = 0;
                }
            }
            if (coin > 0) {
                long deductIron = (long) Math.floor(coin * ironRate);
                int iron2 = user.getRes(ResSlot.Second, GlobalType.iron);
                int iron = user.getRes(ResSlot.First, GlobalType.iron);
                if (deductIron > oriIron) {
                    changeIron2 = iron2;
                    changeIron = iron;
                    RewardService.getInstance().pay(user, GlobalType.iron.id(), iron2);
                    RewardService.getInstance().pay(user, GlobalType.iron.id(), iron);
                    coin -= ((int) Math.floor(coin / ironRate));
                } else {
                    if (deductIron > iron2) {
                        changeIron2 = iron2;
                        RewardService.getInstance().pay(user, GlobalType.iron.id(), iron2);
                        deductIron -= iron2;
                    }
                    if (deductIron > 0) {
                        changeIron = (int) deductIron;
                        RewardService.getInstance().pay(user, GlobalType.iron.id(), (int) deductIron);
                    }
                    coin = 0;
                }
            }
            if (coin > 0) {
                long deductOil = (long) Math.floor(coin * oilRate);
                int oil2 = user.getRes(ResSlot.Second, GlobalType.oil);
                int oil = user.getRes(ResSlot.First, GlobalType.oil);
                if (deductOil > oriOil) {
                    changeOil2 = oil2;
                    changeOil = oil;
                    RewardService.getInstance().pay(user, GlobalType.oil.id(), oil2);
                    RewardService.getInstance().pay(user, GlobalType.oil.id(), oil);
                    coin -= ((int) Math.floor(coin / oilRate));
                } else {
                    if (deductOil > oil2) {
                        changeOil2 = oil2;
                        RewardService.getInstance().pay(user, GlobalType.oil.id(), oil2);
                        deductOil -= oil2;
                    }
                    if (deductOil > 0) {
                        changeOil = (int) deductOil;
                        RewardService.getInstance().pay(user, GlobalType.oil.id(), (int) deductOil);
                    }
                    coin = 0;
                }
            }
            if (coin > 0) {
                long deductFood = (long) Math.floor(coin * foodRate);
                int food2 = user.getRes(ResSlot.Second, GlobalType.food);
                int food = user.getRes(ResSlot.First, GlobalType.food);
                if (deductFood > food2) {
                    changeFood2 = food2;
                    RewardService.getInstance().pay(user, GlobalType.food.id(), food2);
                    deductFood -= food2;
                }
                if (deductFood > food) {
                    changeFood = food;
                    RewardService.getInstance().pay(user, GlobalType.food.id(), food);
                } else {
                    changeFood = (int) deductFood;
                    RewardService.getInstance().pay(user, GlobalType.food.id(), (int) deductFood);
                }
            }

            UserResourceDeductRecords record = new UserResourceDeductRecords(Time.nowInt(), userId, changeCoin, changeMojo, changeFood, changeFood2, changeOil, changeOil2, changeIron,
                    changeIron2, changeRareEarth, changeRareEarth2);
            AccountService.instance.create(record);
            response.users.add(userId);
        }
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGmWebPaymentLotteryQuery.Response gmWebPaymentLotteryQuery(RequestContext context, RPCGmWebPaymentLotteryQuery.Request request) {
        RPCGmWebPaymentLotteryQuery.Response response = new RPCGmWebPaymentLotteryQuery.Response();
        WebPaymentLotteryActivityConf conf = WebPaymentLotteryActivityManager.instance.getCurrentActConf();
        if (conf != null) {
            UserInfo user = AccountService.instance.getUserInfo(request.userId);
            Assertion.isTrue(user != null && user.isLocalUser(), RPCErrorType.ErrorDataError, "web payment draw userId error!");
            UserWebPaymentLotteryActivity activity = WebPaymentLotteryActivityService.instance.getUserWebPaymentLotteryActivity(user.getId(), conf.id());
            if (activity != null) {
                boolean jackPotTag = activity.getDrawCount().containsKey(conf.getSpecialReward().getId());
                response.jackPot = jackPotTag;
                response.leftCount = (activity.getCurrentPurchaseScore() - activity.getCurrentDrawScore()) / conf.getDrawPerPurchase();
                if (!jackPotTag) {
                    response.luckPoint = activity.getCurrentDrawCount() * conf.getPoint();
                }
            } else {
                response.jackPot = false;
                response.luckPoint = 0;
                response.leftCount = 0;
            }
        }
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGmWebPaymentLotteryDraw.Response gmWebPaymentLotteryDraw(RequestContext context, RPCGmWebPaymentLotteryDraw.Request request) {
        RPCGmWebPaymentLotteryDraw.Response response = new RPCGmWebPaymentLotteryDraw.Response();
        WebPaymentLotteryActivityConf conf = WebPaymentLotteryActivityManager.instance.getCurrentActConf();
        if (conf != null) {
            UserInfo user = AccountService.instance.getUserInfo(request.userId);
            Assertion.isTrue(user != null && user.isLocalUser(), RPCErrorType.ErrorDataError, "web payment draw userId error!");
            MapNodeManager.getInstance().lockUser(user.getId());
            List<Reward> rewards = WebPaymentLotteryActivityService.instance.processDraw(user, request.ten);
            UserWebPaymentLotteryActivity activity = WebPaymentLotteryActivityService.instance.getUserWebPaymentLotteryActivity(user.getId(), conf.id());
            boolean jackPotTag = activity.getDrawCount().containsKey(conf.getSpecialReward().getId());
            response.rewards = rewards;
            response.jackPot = jackPotTag;
            response.leftCount = (activity.getCurrentPurchaseScore() - activity.getCurrentDrawScore()) / conf.getDrawPerPurchase();
            if (!jackPotTag) {
                response.luckPoint = activity.getCurrentDrawCount() * conf.getPoint();
            }
        }
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGmWebPaymentLotteryRecord.Response gmWebPaymentLotteryRecord(RequestContext context, RPCGmWebPaymentLotteryRecord.Request request) {
        RPCGmWebPaymentLotteryRecord.Response response = new RPCGmWebPaymentLotteryRecord.Response();
        WebPaymentLotteryActivityConf conf = WebPaymentLotteryActivityManager.instance.getCurrentActConf();
        if (conf != null) {
            UserInfo user = AccountService.instance.getUserInfo(request.userId);
            Assertion.isTrue(user != null && user.isLocalUser(), RPCErrorType.ErrorDataError, "web payment draw userId error!");
            response.viewLottery = WebPaymentLotteryActivityService.instance.getUserViewLottery(user.getId());
        }
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGmWebPaymentPackBuyCount.Response gmWebPaymentPackBuyCount(RequestContext context, RPCGmWebPaymentPackBuyCount.Request request) {
        RPCGmWebPaymentPackBuyCount.Response response = new RPCGmWebPaymentPackBuyCount.Response();
        WebPaymentPackActivityConf conf = WebPaymentPackActivityManager.instance.getCurrentActConf();
        if (conf != null) {
            UserInfo user = AccountService.instance.getUserInfo(request.userId);
            Assertion.isTrue(user != null && user.isLocalUser(), RPCErrorType.ErrorDataError, "web payment pack userId error!");
            response.viewPack = WebPaymentPackActivityService.instance.getUserViewWebPaymentPack(user.getId(), conf.getBase().getId());
        }
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGmQueryFighter.Response gmQueryFighter(RequestContext context, RPCGmQueryFighter.Request request) {
        RPCGmQueryFighter.Response response = new RPCGmQueryFighter.Response();
        response.fighters = ViewService.instance.createAllFighterView(request.userId);
        response.fighterSkins = ViewService.instance.createAllFighterSkinView(request.userId);
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGmChangeFighterSkin.Response gmChangeFigherSkin(RequestContext context, RPCGmChangeFighterSkin.Request request) {
        RPCGmChangeFighterSkin.Response response = new RPCGmChangeFighterSkin.Response();
        FighterSkin fighterSkin = FighterService.instance.getFighterSkin(request.userId, request.fromFighterId, request.skinGid);
        Assertion.notNull(fighterSkin, RPCErrorType.ErrorDataError, "user %d has no fighter %d, fighter skin %d.", request.userId, request.fromFighterId, request.skinGid);
        Fighter toFighter = FighterService.instance.getFighter(request.userId, request.toFighterId);
        Assertion.notNull(toFighter, RPCErrorType.ErrorDataError, "user %d has no to fighter %d", request.userId, request.toFighterId);
        FighterSkin toFighterSkin = FighterService.instance.getFighterSkin(request.userId, request.toFighterId, request.skinGid);
        Assertion.isNull(toFighterSkin, RPCErrorType.ErrorDataError, "user %d fighter %d already has skin. gid %d", request.userId, request.toFighterId, request.skinGid);
        Fighter fromFighter = FighterService.instance.getFighter(request.userId, request.fromFighterId);
        Assertion.notNull(fromFighter, RPCErrorType.ErrorDataError, "user %d has no from fighter %d", request.userId, request.fromFighterId);
        fighterSkin.setFighterId(request.toFighterId);
        FighterService.instance.updateFighterSkin(fighterSkin);
        toFighter.setWearSkinGid(fighterSkin.getSkinGid());
        FighterService.instance.updateFighter(toFighter);
        fromFighter.setWearSkinGid(0);
        FighterService.instance.updateFighter(fromFighter);
        CommonResponse.getUpdate(request.userId).fighters = ViewService.instance.createAllFighterView(request.userId);
        CommonResponse.getUpdate(request.userId).fighterSkins = ViewService.instance.createAllFighterSkinView(request.userId);
        return new RPCGmChangeFighterSkin.Response();
    }

    @RPCMethodAnnotation(auth = false)
    public void gmSendSpecialItemMail(RequestContext context, RPCGmSendSpecialItemMail.Request request) {
        WebWelfareCenterActivityConf conf = WebWelfareActivityManager.instance.getCurrentActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "webwelfarecenter activity not exist");
        if (request.type == null || request.type == 0) {
            Set<Long> userIds = request.userIds.stream().collect(Collectors.toSet());
            for (long userId : userIds) {
                UserInfo user = AccountService.instance.getUserInfo(userId);
                if (user == null || !user.isLocalUser()) {
                    continue;
                }
                UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(userId);
                if (userInfoExt == null) {
                    continue;
                }
                if (userInfoExt.getWebWelfareCenterUniqueRewardTime() <= 0) {
                    userInfoExt.setWebWelfareCenterUniqueRewardTime(Time.nowLong());
                    AccountExtService.instance.update(userInfoExt);
                    WebWelfareActivityManager.instance.sendWebWelfareCenterMail(conf.getBase().getTitle(user.getLanguage()), conf.getBase().getDesc(user.getLanguage()), conf.getDownloadReward(), user);
                    WebWelfareActivityManager.instance.logWebWelfareCenterTakeReward(userId, 0, conf.getDownloadReward());
                }
            }
        } else if (request.type == 1) {
            Set<Long> userIds = request.userIds.stream().collect(Collectors.toSet());
            for (long userId : userIds) {
                UserInfo user = AccountService.instance.getUserInfo(userId);
                if (user == null || !user.isLocalUser()) {
                    continue;
                }
                UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(userId);
                if (userInfoExt == null) {
                    continue;
                }
                long now = Time.nowLong();
                if (!Time.isSameDay(userInfoExt.getWebWelfareCenterDailyRewardTime(), now)) {
                    userInfoExt.setWebWelfareCenterDailyRewardTime(now);
                    AccountExtService.instance.update(userInfoExt);
                    WebWelfareActivityManager.instance.sendWebWelfareCenterMail(conf.getBase().getTitle(user.getLanguage()), conf.getBase().getDesc(user.getLanguage()), conf.getDailyReward(), user);
                    WebWelfareActivityManager.instance.logWebWelfareCenterTakeReward(userId, 1, conf.getDailyReward());
                }
            }
        }
    }
}
