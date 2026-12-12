package com.camelgames.doomsdayserver.merge.service;

import com.camelgames.doomsdayserver.bean.AllianceAgenda;
import com.camelgames.doomsdayserver.bean.AllianceCarnivalBuilding;
import com.camelgames.doomsdayserver.bean.AllianceDailyBigBossTime;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.AlliancePopularityHistoryRewardLog;
import com.camelgames.doomsdayserver.bean.BuffBuildingNodeInfo;
import com.camelgames.doomsdayserver.bean.CheatResBuyer;
import com.camelgames.doomsdayserver.bean.CheatResSeller;
import com.camelgames.doomsdayserver.bean.CodeDevice;
import com.camelgames.doomsdayserver.bean.CrossUserKingdomWar;
import com.camelgames.doomsdayserver.bean.DecorateChrisTreeActivity;
import com.camelgames.doomsdayserver.bean.DecorateChrisTreeState;
import com.camelgames.doomsdayserver.bean.DecorateChrisTreeUserCross;
import com.camelgames.doomsdayserver.bean.DecorateChrisTreeUserLog;
import com.camelgames.doomsdayserver.bean.DecorateChrisTreeUserOperation;
import com.camelgames.doomsdayserver.bean.ForbidWarChat;
import com.camelgames.doomsdayserver.bean.GameErrorLog;
import com.camelgames.doomsdayserver.bean.HeroActiveSkill;
import com.camelgames.doomsdayserver.bean.HeroInfo;
import com.camelgames.doomsdayserver.bean.HeroSkillEffectCountLog;
import com.camelgames.doomsdayserver.bean.HeroSkillUseLog;
import com.camelgames.doomsdayserver.bean.HeroSuperAttriCrystalSupply;
import com.camelgames.doomsdayserver.bean.HeroSuperAttributeLog;
import com.camelgames.doomsdayserver.bean.HighEnergeOreNodeInfo;
import com.camelgames.doomsdayserver.bean.ManualAudit;
import com.camelgames.doomsdayserver.bean.ManualAuditCache;
import com.camelgames.doomsdayserver.bean.MessageAuditCheckLog;
import com.camelgames.doomsdayserver.bean.PaymentExceptionOrder;
import com.camelgames.doomsdayserver.bean.PaymentPackageFreeRecord;
import com.camelgames.doomsdayserver.bean.PaymentRecord;
import com.camelgames.doomsdayserver.bean.PopularityChangeLog;
import com.camelgames.doomsdayserver.bean.PushToken;
import com.camelgames.doomsdayserver.bean.ReportInfo;
import com.camelgames.doomsdayserver.bean.SimulatorUserLog;
import com.camelgames.doomsdayserver.bean.StageInfo;
import com.camelgames.doomsdayserver.bean.StartupShieldConfig;
import com.camelgames.doomsdayserver.bean.SystemConfig;
import com.camelgames.doomsdayserver.bean.TdEndlessWeekRank;
import com.camelgames.doomsdayserver.bean.TitanLog;
import com.camelgames.doomsdayserver.bean.UserAOZCoinLog;
import com.camelgames.doomsdayserver.bean.UserAllianceDailyBossHistory;
import com.camelgames.doomsdayserver.bean.UserAppsFlyerConversionData;
import com.camelgames.doomsdayserver.bean.UserBindGiftcard;
import com.camelgames.doomsdayserver.bean.UserDailyTransport;
import com.camelgames.doomsdayserver.bean.UserGmMessage;
import com.camelgames.doomsdayserver.bean.UserGmMessageSession;
import com.camelgames.doomsdayserver.bean.UserIdfa;
import com.camelgames.doomsdayserver.bean.UserJailBreakLog;
import com.camelgames.doomsdayserver.bean.UserMergeChangeName;
import com.camelgames.doomsdayserver.bean.UserOsArchLog;
import com.camelgames.doomsdayserver.bean.UserPlatformBind;
import com.camelgames.doomsdayserver.bean.UserPowerAssess;
import com.camelgames.doomsdayserver.bean.UserPowerImproveActInfo;
import com.camelgames.doomsdayserver.bean.UserResourceDeductRecords;
import com.camelgames.doomsdayserver.bean.UserTdEndlessLog;
import com.camelgames.doomsdayserver.bean.UserTech;
import com.camelgames.doomsdayserver.bean.UserTitanAd;
import com.camelgames.doomsdayserver.bean.UserTowerDefenceLog;
import com.camelgames.doomsdayserver.bean.UserTransportLimit;
import com.camelgames.doomsdayserver.bean.WorldMissionInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityAccumulateConsumeState;
import com.camelgames.doomsdayserver.bean.activity.ActivityAccumulatePaymentState;
import com.camelgames.doomsdayserver.bean.activity.ActivityAuctionItem;
import com.camelgames.doomsdayserver.bean.activity.ActivityAuctionState;
import com.camelgames.doomsdayserver.bean.activity.ActivityBattlePassState;
import com.camelgames.doomsdayserver.bean.activity.ActivityEmergencyTrainingState;
import com.camelgames.doomsdayserver.bean.activity.ActivityInCitywarState;
import com.camelgames.doomsdayserver.bean.activity.ActivityLuckyDrawSelectStat;
import com.camelgames.doomsdayserver.bean.activity.ActivityLuckyDrawState;
import com.camelgames.doomsdayserver.bean.activity.ActivityNewLotteryState;
import com.camelgames.doomsdayserver.bean.activity.ActivityState;
import com.camelgames.doomsdayserver.bean.activity.ActivitySurpriseBoxState;
import com.camelgames.doomsdayserver.bean.activity.alliance.AllianceTreasureEventStatus;
import com.camelgames.doomsdayserver.bean.activity.blackfriday.BigHitBroadcastS;
import com.camelgames.doomsdayserver.bean.activity.common.AllianceBountyEventStatus;
import com.camelgames.doomsdayserver.bean.activity.common.MonopolyActInfo;
import com.camelgames.doomsdayserver.bean.activity.cycle.CycleGroupActRankBoard;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.DungeonExplorerActivityState;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.UserDungeonExplorerBattleReport;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.UserDungeonExplorerLayerData;
import com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingActivityState;
import com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingBroadcastS;
import com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingJoinRequest;
import com.camelgames.doomsdayserver.bean.activity.teamracing.TeamRacingTeamInfo;
import com.camelgames.doomsdayserver.bean.activity.teamracing.UserTeamRacingAct;
import com.camelgames.doomsdayserver.bean.activity.teamracing.UserTeamRacingMotor;
import com.camelgames.doomsdayserver.bean.activity.teamracing.UserTeamRacingScoreLog;
import com.camelgames.doomsdayserver.bean.activity.user.UserAuctionActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserAuctionHistory;
import com.camelgames.doomsdayserver.bean.activity.user.UserBattlePassBuyScoreLog;
import com.camelgames.doomsdayserver.bean.activity.user.UserBattlePassTaskLog;
import com.camelgames.doomsdayserver.bean.activity.user.UserExpireNotificationActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserFifthAnniversaryGiveFlowerLog;
import com.camelgames.doomsdayserver.bean.activity.user.UserInCityWarActivityBattleData;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenPowerActInfo;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaid;
import com.camelgames.doomsdayserver.bean.chat.AllianceMarchSpeedPackage;
import com.camelgames.doomsdayserver.bean.chat.AllianceRedPackage;
import com.camelgames.doomsdayserver.bean.chat.KingdomPresidentPackage;
import com.camelgames.doomsdayserver.bean.chat.TopicSurvivalShare;
import com.camelgames.doomsdayserver.bean.items.EquipInfo;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomBuff;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomInfoExpedition;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomInfoMerge;
import com.camelgames.doomsdayserver.bean.mail.BroadcastMail;
import com.camelgames.doomsdayserver.bean.mail.GroupChatAuditMail;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.bean.mail.MailCo;
import com.camelgames.doomsdayserver.bean.mail.MailLanguageText;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.newminigame.UserUnrivaledMonthlyLog;
import com.camelgames.doomsdayserver.bean.oplog.BrowsePackageLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateAllianceRank;
import com.camelgames.doomsdayserver.bean.oplog.OperateDungeonAttackItemStat;
import com.camelgames.doomsdayserver.bean.oplog.OperateDungeonHpItemStat;
import com.camelgames.doomsdayserver.bean.oplog.OperateEtActivityLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateEtMapLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateEtTaskLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateMailLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateOpenPowerImproveLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateRPCLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateRepeatChatLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateTkWarLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateValleyItemLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateValleyItemUseLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateValleyWarLog;
import com.camelgames.doomsdayserver.bean.oplog.OperateWorldBossItemStat;
import com.camelgames.doomsdayserver.bean.oplog.OperateWorldBossNewItemStat;
import com.camelgames.doomsdayserver.bean.oplog.OperateZombieLog;
import com.camelgames.doomsdayserver.bean.royalwar.RoyalWarFirstJoin;
import com.camelgames.doomsdayserver.bean.royalwar.RoyalWarItemBuy;
import com.camelgames.doomsdayserver.bean.royalwar.RoyalWarPassOut;
import com.camelgames.doomsdayserver.bean.royalwar.RoyalWarUserPayScore;
import com.camelgames.doomsdayserver.bean.safecode.UserLoginCodeErr;
import com.camelgames.doomsdayserver.bean.safecode.UserSafeCodeLog;
import com.camelgames.doomsdayserver.bean.trans.AllianceAgendaCommentText;
import com.camelgames.doomsdayserver.bean.trans.AllianceAgendaTitleText;
import com.camelgames.doomsdayserver.bean.vicecitywar.ViceCityPackageLog;
import com.camelgames.doomsdayserver.cross.bean.dungeonexplorer.DungeonExplorerAttackZombieMosterGlobalScore;
import com.camelgames.doomsdayserver.cross.bean.dungeonexplorer.DungeonExplorerAttackZombieMosterMaxGlobalScore;
import com.camelgames.doomsdayserver.cross.bean.dungeonexplorer.DungeonExplorerGlobalScore;
import com.camelgames.doomsdayserver.cross.bean.teamracing.TeamRacingGlobalScore;
import com.camelgames.doomsdayserver.crossmine.bean.CrossMineLocalMsgLog;
import com.camelgames.doomsdayserver.merge.bean.MergeParams;
import com.camelgames.doomsdayserver.merge.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.merge.schedule.impl.MergeTaskEvent;
import com.camelgames.doomsdayserver.merge.tools.PackageUtil;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarJoinLog;
import com.camelgames.doomsdayserver.service.mod.ModUserOnline;
import com.camelgames.doomsdayserver.supercycle.bean.gamedb.SuperCycleBatchOperationUUID;
import com.camelgames.doomsdayserver.bean.SurvivalWarUserScore;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.jdbc.core.RowCallbackHandler;

import java.io.File;
import java.io.FileWriter;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class MergeServiceManager {
    public static MergeServiceManager instance;
    private MergeTask currentTask = null;

    JdbcDBTool dbTool;

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    private static final List<Class> excludeClass = new ArrayList<Class>();
    private static final List<String> excludeTable = new ArrayList<String>();
    private static final List<Class> clearKeys = new ArrayList<Class>();
    private static final List<Class> unClearKeys = new ArrayList<Class>();

    static {
        {
            excludeClass.add(MailBasic.class);
            excludeClass.add(ActivityState.class);
            //            excludeClass.add(CrossCycleActUserInfo.class);
            //            excludeClass.add(CrossCycleGroupActRankBoard.class);
            //            excludeClass.add(CrossRemoteCycleActServer.class);
            //            excludeClass.add(CrossRemoteCycleActServerGroup.class);
            //            excludeClass.add(CrossRemoteCycleActState.class);
            excludeClass.add(CycleGroupActRankBoard.class);
            excludeClass.add(CrossUserKingdomWar.class);
            excludeClass.add(SystemConfig.class);
            excludeClass.add(BroadcastMail.class);
            excludeClass.add(AllianceRaid.class);
            excludeClass.add(PaymentRecord.class);
            excludeClass.add(ModUserOnline.class);
        }

        {
            excludeTable.add("activity_monster_state");
            excludeTable.add("activity_npc_node");
            excludeTable.add("activity_state");
            excludeTable.add("alli_battle_share_report");
            excludeTable.add("alli_battle_spy");
            excludeTable.add("alli_pve_battle_report_result");
            excludeTable.add("alli_pve_battle_reprot");
            excludeTable.add("alli_pve_troop_basic");
            excludeTable.add("alli_pve_troop_extra");
            excludeTable.add("alliance_boss_flag_bak");
            excludeTable.add("alliance_boss_global_state");
            excludeTable.add("alliance_boss_npc");
            excludeTable.add("alliance_chat");
            excludeTable.add("alliance_chat_text");
            excludeTable.add("alliance_donate_log");
            excludeTable.add("alliance_group");
            excludeTable.add("alliance_item_target");
            excludeTable.add("alliance_log");
            excludeTable.add("alliance_raid");
            excludeTable.add("alliance_raid_army");
            excludeTable.add("alliance_raid_flag_user");
            excludeTable.add("alliance_share");
            excludeTable.add("alliance_tax_log");
            excludeTable.add("allivs_flag_alliance");
            excludeTable.add("allivs_flag_bet");
            excludeTable.add("allivs_flag_user");
            excludeTable.add("allivs_flag_war");
            excludeTable.add("battle_field_replay");
            excludeTable.add("battle_field_replay_record");
            excludeTable.add("battle_field_replay_scene");
            excludeTable.add("battle_report");
            excludeTable.add("camp");
            excludeTable.add("client_error");
            excludeTable.add("con_test");
            excludeTable.add("cross_cycle_group_act_rank_board");
            excludeTable.add("cross_cycle_group_act_user");
            excludeTable.add("cross_kingdom_war_clear_blackland_flag");
            excludeTable.add("cross_kingdom_war_user_flag");
            excludeTable.add("cycle_activity");
            excludeTable.add("cycle_group_act_rank_board");
            excludeTable.add("draw_share");
            excludeTable.add("help_request");
            excludeTable.add("kill_npc6_activity");
            excludeTable.add("kingdom_info");
            excludeTable.add("kingdom_log");
            excludeTable.add("kingdom_member");
            excludeTable.add("kingdom_member_request");
            excludeTable.add("kingdom_package_log");
            excludeTable.add("kingdom_war");
            excludeTable.add("laba_activity");
            excludeTable.add("legend_war_first_join");
            excludeTable.add("legend_war_free_join");
            excludeTable.add("npc_6_node");
            excludeTable.add("npc_node");
            excludeTable.add("offline_msg");
            excludeTable.add("pve_chapter_node_info");
            excludeTable.add("report_ban");
            excludeTable.add("resource_node");
            excludeTable.add("summon_monster_node");
            excludeTable.add("ticker_notification");
            excludeTable.add("topic_comment_text");
            excludeTable.add("topic_content_text");
            excludeTable.add("topic_follow");
            excludeTable.add("topic_info");
            excludeTable.add("topic_title_text");
            excludeTable.add("treasure_node");
            excludeTable.add("treasure_node_extra");
            excludeTable.add("troop_info");
            excludeTable.add("user_act_mons_activity");
            excludeTable.add("user_alliance_boss");            
            excludeTable.add("user_donate_log");
            excludeTable.add("user_exchange_act");
            excludeTable.add("user_laba_activity");
            excludeTable.add("user_npc6_activity");
            excludeTable.add("user_prayer_donate_log");
            excludeTable.add("user_pre_queue");
            excludeTable.add("user_protect_log");
            excludeTable.add("user_push_noti");
            excludeTable.add("user_question");
            excludeTable.add("user_tag");
            excludeTable.add("user_visitnpc_activity");
            excludeTable.add("user_water_mons_activity");
            excludeTable.add("visit_npc_node");
            excludeTable.add("water_monster_node");
            excludeTable.add("worship_user");
            excludeTable.add("spring_boss_act");
            excludeTable.add("user_login_app_name");
            excludeTable.add("user_plunder_log");
            excludeTable.add("alliance_boss_state");
            excludeTable.add("operate_single_mail_log");
            excludeTable.add("cycle_group_act_kill_record");
            excludeTable.add("mail_badge_open");
            excludeTable.add("server_shield_log");
            excludeTable.add("city_mine_extra_time");
            excludeTable.add("operate_aimsg_log");
            excludeTable.add("gs_ban_user");
            excludeTable.add("recall_act_code");
            excludeTable.add("user_realm_task_act");
            excludeTable.add("expedition_server_config");
            excludeTable.add("expedition_server_info");
            excludeTable.add("expedition_server_info_ext");
            excludeTable.add("expedition_star;");
            excludeTable.add("expedition_user_info");
            excludeTable.add("expedition_war");
            excludeTable.add("expedition_war_army");
            excludeTable.add("expedition_war_bet");
            excludeTable.add("expedition_war_buff");
            excludeTable.add("expedition_war_flag_alliance");
            excludeTable.add("expedition_war_flag_season");
            excludeTable.add("expedition_war_flag_server");
            excludeTable.add("expedition_war_node_act");
            excludeTable.add("expedition_war_flag_user");
            excludeTable.add("expedition_war_node_base");
            excludeTable.add("expedition_war_node_city");
            excludeTable.add("expedition_war_node_mine");
            excludeTable.add("expedition_war_node_npc1");
            excludeTable.add("expedition_war_node_npc9");
            excludeTable.add("expedition_war_troop");
            excludeTable.add("expedition_alli_info");
            excludeTable.add("user_farm_captcha");
            excludeTable.add("user_survey_ans_act");
            excludeTable.add("user_survey_que_act");
            
            excludeTable.add("mail_payment_cancel_sub");
            excludeTable.add("operation_cheater_monitor");
            //20180808添加
            excludeTable.add("battle_chat_comment");
            excludeTable.add("battle_chat_flag");
            excludeTable.add("battle_chat_like");
            excludeTable.add("battle_chat_share");
            excludeTable.add("battlechat_server_config");
            excludeTable.add("battle_chat_topic");
            excludeTable.add("battle_chat_tip");
            excludeTable.add("user_mystery_disc_item");
            excludeTable.add("user_mystery_shop");
            excludeTable.add("user_mystery_smug_item");
            //20180817添加
            excludeTable.add("operate_mystery_shop_log");
            //20180824添加
            excludeTable.add("operate_chat_log");
            excludeTable.add("operate_yun_clean_log");
            //20180831添加
            excludeTable.add("operate_jail_break_log");
            //20180907添加
            excludeTable.add("topic_comment_text_translate");
            excludeTable.add("topic_content_text_translate");
            //20180928添加，没有需要排除的表
            //20181023添加，
            excludeTable.add("alli_battle_fighter");
            excludeTable.add("alli_battle_best_war");
            excludeTable.add("alli_battle_recomment_war");
            excludeTable.add("alli_battle_match_flag");
            excludeTable.add("user_story");
            excludeTable.add("server_wechat_pay");
            //20181106没有需要排除的表
            excludeTable.add("transfer_resource_log");
            //20181130添加
            excludeTable.add("artifact_boss_node");
            excludeTable.add("artifact_boss_act");
            excludeTable.add("artifact_boss_user");
            excludeTable.add("gold_farmer_alli");
            excludeTable.add("gold_farmer_collect");
            excludeTable.add("gold_farmer_locate");
            excludeTable.add("gold_farmer_name");
            excludeTable.add("gold_farmer_rob");
            excludeTable.add("operate_artifact_buff_log");
            excludeTable.add("operate_artifact_item_log");
            excludeTable.add("operate_artifact_pve_log");
            excludeTable.add("operate_artifact_recruit_log");
            //20181214添加
            excludeTable.add("gold_farmer_march");
            //20181221添加
            excludeTable.add("user_show_order_act");
            //20181228添加
            excludeTable.add("operate_obsidian_log");
            //20190104没有需要排除的表
            //20190111添加
            excludeTable.add("user_realm_excite_act");
            excludeTable.add("user_realm_excite_user");
            excludeTable.add("user_realm_excite_alli");
            excludeTable.add("operate_pet_log");
            excludeTable.add("user_realm_excite_contribute");
            excludeTable.add("space_war_kill_flag");
            excludeTable.add("user_artifact_recruit");
            //20190117没有需要排除的表
            //20190125添加
            excludeTable.add("remind_activity");
            //excludeTable.add("user_world_boss_activity");
            excludeTable.add("world_boss_activity_info");
            excludeTable.add("space_war_battle_log");
            excludeTable.add("legend_war_battle_log");
            excludeTable.add("expedition_war_battle_log");
            excludeTable.add("alliance_war_battle_log");
            //20190128添加，本周不合服
            excludeTable.add("operate_recruit_soldier_log");
            //20190222添加
            excludeTable.add("user_ticker_act_info");
            excludeTable.add("user_ticker_warn_info");
            //20190320添加
            excludeTable.add("user_gif_log");
            //20190404本次更新没有不合的新表
            //20190412本周更新没有不合的新表
            //20190419本周没有不合的新表
            //20190503本周没有新增的不合的表
            //20190517添加
            excludeTable.add("kingdom_info_expedition");
            //20190523添加
            excludeTable.add("user_device_xp_troop");//数据量超过限度
            //20190614添加
            excludeTable.add("server_bind_phone");
            //20190621添加
            excludeTable.add("activity_slaughter_carnival_state");
            //20190628添加
            excludeTable.add("space_war_user_score_log");
            excludeTable.add("space_war_alliance_score_log");
            //20190705添加
            excludeTable.add("water_monster_activity_info");
            //20190712没有不合的表
            //20190719添加
            excludeTable.add("user_translate_log");
            excludeTable.add("user_alliance_daily_boss_history");
            //20190726添加
            excludeTable.add("user_google_cloud_translate");
            //20190809添加
            excludeTable.add("user_duel_battle");
            excludeTable.add("user_duel_battle_log");
            //20190816没有不合的表
            
            //aoz特殊
            excludeTable.add("vice_city_war");
            excludeTable.add("vice_city_chief");

            excludeTable.add("operation_daily_task");
            excludeTable.add("operation_daily_task_reward");

            excludeClass.add(ViceCityPackageLog.class);

            excludeClass.add(ActivityAuctionItem.class);
            excludeClass.add(ActivityAuctionState.class);
            excludeClass.add(UserAuctionHistory.class);
            excludeClass.add(UserAuctionActivity.class);

            excludeClass.add(ActivityLuckyDrawState.class);
            excludeClass.add(ActivityLuckyDrawSelectStat.class);

            excludeClass.add(CheatResBuyer.class);
            excludeClass.add(CheatResSeller.class);

            excludeClass.add(HeroSkillEffectCountLog.class);
            excludeClass.add(HeroSkillUseLog.class);

            excludeClass.add(UserOpenPowerActInfo.class);
            excludeClass.add(BuffBuildingNodeInfo.class);
            excludeClass.add(HighEnergeOreNodeInfo.class);
            excludeClass.add(GameErrorLog.class);
            excludeClass.add(ReportInfo.class);

            excludeClass.add(StageInfo.class);
            excludeClass.add(WorldMissionInfo.class);
            excludeClass.add(TdEndlessWeekRank.class);
            excludeClass.add(UserTdEndlessLog.class);
            excludeClass.add(UserTowerDefenceLog.class);
            excludeClass.add(ViceCityPackageLog.class);
            excludeClass.add(OperateWorldBossItemStat.class);
            excludeClass.add(OperateWorldBossNewItemStat.class);
            excludeClass.add(StartupShieldConfig.class);
            excludeClass.add(ActivityBattlePassState.class);
            excludeClass.add(UserBattlePassBuyScoreLog.class);
            excludeClass.add(UserBattlePassTaskLog.class);
            excludeClass.add(OperateMailLog.class);
            excludeClass.add(DecorateChrisTreeActivity.class);
            excludeClass.add(DecorateChrisTreeUserLog.class);
            excludeClass.add(OperateRepeatChatLog.class);
            excludeClass.add(MessageAuditCheckLog.class);
            excludeClass.add(GroupChatAuditMail.class);
            excludeClass.add(ActivityAccumulateConsumeState.class);
            excludeClass.add(DecorateChrisTreeState.class);
            
            excludeClass.add(ForbidWarChat.class);
            excludeClass.add(KingdomInfoExpedition.class);

            excludeClass.add(ActivityInCitywarState.class);
            excludeClass.add(UserInCityWarActivityBattleData.class);
            excludeClass.add(ManualAudit.class);
            excludeClass.add(ActivityAccumulatePaymentState.class);

            excludeClass.add(AllianceAgenda.class);
            excludeClass.add(AllianceAgendaTitleText.class);
            excludeClass.add(AllianceAgendaCommentText.class);

            excludeClass.add(BrowsePackageLog.class); //临时先去掉
            //excludeClass.add(AllianceTreasureUserMojoLog.class); 这个好像是原来的实现有bug，修好以后就可以合并了

            excludeClass.add(AllianceTreasureEventStatus.class);

            excludeClass.add(DungeonExplorerActivityState.class);
            excludeClass.add(OperateDungeonAttackItemStat.class);
            excludeClass.add(OperateDungeonHpItemStat.class);
            excludeClass.add(UserDungeonExplorerBattleReport.class);
            excludeClass.add(DungeonExplorerGlobalScore.class);
            excludeClass.add(DungeonExplorerAttackZombieMosterMaxGlobalScore.class);
            excludeClass.add(DungeonExplorerAttackZombieMosterGlobalScore.class);


            excludeTable.add("dungeon_explorer_server_group");
            excludeTable.add("dungeon_explorer_global_score");
            excludeTable.add("dungeon_explorer_auto_group_flag");


            //排除表：联盟巨兽不需要合并的战斗历史和全局的时间控制表数据
            excludeClass.add(UserAllianceDailyBossHistory.class);
            excludeClass.add(AllianceDailyBigBossTime.class);

            excludeClass.add(TitanLog.class);
            excludeClass.add(ActivityNewLotteryState.class);

            excludeClass.add(DecorateChrisTreeUserOperation.class);
            excludeClass.add(OperateRPCLog.class);
            excludeClass.add(DecorateChrisTreeUserCross.class);

            // 20210520更新添加
            excludeClass.add(AllianceBountyEventStatus.class);
            // excludeClass.add(AllianceBountyTaskStatistic.class); 
            excludeTable.add("alliance_bounty_task_statistic");

            //2021.05.25 更新排除地牢用户分层数据
            excludeClass.add(UserDungeonExplorerLayerData.class);
            
            //2021.07.15 排除宝宝经验值记录
            excludeClass.add(OperateZombieLog.class);
            
            // 2021.08.05 排除战力提升
            excludeClass.add(UserPowerImproveActInfo.class);
            excludeClass.add(OperateOpenPowerImproveLog.class);
            
            // 2021.08.26 排除模拟支付
            excludeClass.add(UserBindGiftcard.class);
            
            excludeClass.add(UserMergeChangeName.class);
            
            excludeClass.add(TeamRacingGlobalScore.class);
            excludeClass.add(TeamRacingActivityState.class);
            excludeClass.add(TeamRacingTeamInfo.class);
            excludeClass.add(UserTeamRacingScoreLog.class);
            excludeClass.add(UserTeamRacingMotor.class);
            excludeClass.add(UserTeamRacingAct.class);
            excludeClass.add(TeamRacingJoinRequest.class);

            // 2021.09.16 排除战力评价
            excludeClass.add(UserPowerAssess.class);

            // 2021.10.20 黑五活动数据
            excludeClass.add(TeamRacingBroadcastS.class);
            excludeClass.add(UserAOZCoinLog.class);
            
            // 2021.12.9
            excludeClass.add(OperateAllianceRank.class);
            
            // 2021.12.16
            excludeClass.add(BigHitBroadcastS.class);
            excludeClass.add(OperateValleyItemLog.class);
            excludeClass.add(OperateValleyItemUseLog.class);
            excludeClass.add(OperateValleyWarLog.class);
            
            // 2022.01.06
            excludeClass.add(UserLoginCodeErr.class);
            excludeClass.add(UserSafeCodeLog.class);
            
            excludeClass.add(UserDailyTransport.class);
            excludeClass.add(UserTransportLimit.class);
            // 2022.04.14
            excludeClass.add(UserAppsFlyerConversionData.class);
            excludeClass.add(KingdomBuff.class);
            // 2022.05.26
            excludeClass.add(UserGmMessage.class);
            excludeClass.add(UserGmMessageSession.class);
            // 2022.08.02
            excludeClass.add(OperateTkWarLog.class);
            // 2022.10.27
            excludeClass.add(HeroSuperAttributeLog.class);
            excludeClass.add(MonopolyActInfo.class);
            excludeClass.add(UserPlatformBind.class);
            // 2023.02.01
            excludeClass.add(PaymentExceptionOrder.class);
            excludeClass.add(UserTitanAd.class);
            excludeClass.add(AlliancePopularityHistoryRewardLog.class);
            // 2023.03.02
            excludeClass.add(CodeDevice.class);
            // 2023.04.21
            excludeClass.add(RoyalWarFirstJoin.class);
            excludeClass.add(RoyalWarPassOut.class);
            excludeClass.add(RoyalWarUserPayScore.class);
            excludeClass.add(RoyalWarItemBuy.class);
            // 2023.07.06
            excludeClass.add(AllianceCarnivalBuilding.class);
            excludeClass.add(UserExpireNotificationActivity.class);
            excludeClass.add(UserJailBreakLog.class);
            excludeClass.add(UserResourceDeductRecords.class);
            // 2023.08.03
            excludeClass.add(SimulatorUserLog.class);
            // 2023.08.31
            excludeClass.add(UserOsArchLog.class);
            excludeClass.add(RoyalWarJoinLog.class);
            excludeClass.add(ActivitySurpriseBoxState.class);
            excludeClass.add(ActivityEmergencyTrainingState.class);
            excludeClass.add(OperateEtActivityLog.class);
            excludeClass.add(OperateEtMapLog.class);
            excludeClass.add(OperateEtTaskLog.class);
            // 2023.11.09
            excludeClass.add(UserFifthAnniversaryGiveFlowerLog.class);
            // 2024.03.14
            excludeClass.add(TopicSurvivalShare.class);
            excludeClass.add(UserUnrivaledMonthlyLog.class);
            
        }
        //清空id,主要是非 array对象需要清id的
        {
            clearKeys.add(EquipInfo.class);
            clearKeys.add(MailText.class);
            clearKeys.add(MailLanguageText.class);
            clearKeys.add(AllianceRedPackage.class);
            clearKeys.add(AllianceMarchSpeedPackage.class);
            clearKeys.add(KingdomPresidentPackage.class);
            clearKeys.add(KingdomInfoMerge.class);
            clearKeys.add(CrossMineLocalMsgLog.class);
            clearKeys.add(PaymentPackageFreeRecord.class);
            clearKeys.add(ManualAuditCache.class);
            clearKeys.add(SuperCycleBatchOperationUUID.class);
            clearKeys.add(HeroSuperAttriCrystalSupply.class);
            clearKeys.add(PopularityChangeLog.class);
            clearKeys.add(SurvivalWarUserScore.class);
        }
        //不清空id
        {
           
            unClearKeys.add(AllianceMember.class);
            unClearKeys.add(UserIdfa.class);
            unClearKeys.add(MailBasic.class);

            //使用新的id生成算法，不需要清空id
            unClearKeys.add(MailCo.class);
        }
    }

    public MergeServiceManager() {
        instance = this;
    }

    public synchronized Map addMergeTask(MergeParams params) {
        if (currentTask != null && !currentTask.isFinished()) {
            Map m = new HashMap();
            m.put("success", false);
            m.put("msg", "有其他合服任务正在执行，现阶段不支持多个任务同时执行!");
            return m;
        } else {
            currentTask = createMergeTask(params);
            LoggerService.debug("handler add task success");
            logTaskTables(currentTask);
            ScheduleEventManager.instance.exeuteEventWithComplate(new MergeTaskEvent(currentTask));
            Map m = new HashMap();
            m.put("msg", "任务创建成功");
            return m;
        }
    }
   
    private void logTaskTables(MergeTask currentTask) {
        try {
            String dateString = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
            File path = new File("mergetask/" + dateString + "/");
            path.mkdirs();
            FileWriter fw = new FileWriter(new File(path, new Long(System.currentTimeMillis()) + ".txt"));
            fw.write(currentTask.getAllClassRecordDebugStr());
            fw.close();
            Thread.sleep(5000);
        } catch (Exception e) {
            LoggerService.error("lot task tables error!", e);
        }
    }

    public Map<OwnerType, List<EntryObject>> getAllExportClass() {
        List<String> classNames = PackageUtil.getClassName("com.camelgames.doomsdayserver.bean", true);
        Map<OwnerType, List<EntryObject>> classMap = new HashMap<OwnerType, List<EntryObject>>();
        classMap.put(OwnerType.User, new ArrayList<EntryObject>());
        classMap.put(OwnerType.Alliance, new ArrayList<EntryObject>());
        classMap.put(OwnerType.None, new ArrayList<EntryObject>());

        for (String className : classNames) {
            if (className.contains("$")) {
                continue;
            }
            try {
                Class onwClass = Class.forName(className);
                if (onwClass.isInterface()) {
                    continue;
                }
                Object o = onwClass.newInstance();
                if (o instanceof EntryObject) {
                    classMap.get(((EntryObject) o).getOwnerType()).add((EntryObject) o);
                } else {
                    LoggerService.debug("init all class exclude " + className);
                    // classMap.get("other").add((EntryObject) o);
                }
            } catch (Exception e) {
                LoggerService.debug("init all class error. exclude class " + className+" :"+e.getMessage());

            }
        }
        System.out.println(JsonUtils.toString(classMap));
        return classMap;
    }

    private MergeTask createMergeTask(MergeParams params) {
        MergeTask mergeTask = new MergeTask(params);
        Map<OwnerType, List<EntryObject>> allClass = getAllExportClass();
        for (Entry<OwnerType, List<EntryObject>> entry : allClass.entrySet()) {
            List<EntryObject> objList = entry.getValue();
            for (EntryObject classObj : objList) {                
                if (excludeClass.contains(classObj.getClass())) {
                  continue;                    
                }
                if (excludeTable.contains(classObj.getEntryTableName())) {
                    continue;
                }
                if (classObj.getClass().getName().startsWith("com.camelgames.doomsdayserver.bean.oplog")) {
                    continue;
                }
                addClassToMergeTask(mergeTask, classObj);
            }
        }
        addTables(mergeTask);
        return mergeTask;
    }

    private void addClassToMergeTask(MergeTask mergeTask, EntryObject classObj) {
        List<Class> frontClass = new ArrayList<Class>();
        boolean supportBatch = true;
        
        if (classObj instanceof EquipInfo) {
            supportBatch = false;
        } else if (classObj instanceof UserTech) {
            frontClass.add(EquipInfo.class);
        } else if (classObj instanceof MailBasic) {
            frontClass.add(MailLanguageText.class);
            frontClass.add(MailCo.class);
            supportBatch = false;
        } else if (classObj instanceof MailCo) {
            supportBatch = true;
        } else if (classObj instanceof MailText) {
            supportBatch = false;
        } else if (classObj instanceof MailLanguageText) {
            frontClass.add(MailText.class);
        } else if (classObj instanceof HeroInfo) {
            frontClass.add(HeroActiveSkill.class);
        } else if (classObj instanceof HeroActiveSkill) {
            supportBatch = false;
        }
        mergeTask.addClass(classObj.getClass(), classObj.getOwnerType(), classObj.isArrayElement(), isClearKey(classObj), frontClass, supportBatch);
    }

    private boolean isClearKey(EntryObject classObj){
        boolean isclear = classObj.isArrayElement();
        if(classObj.getOwnerType()==OwnerType.User || classObj.getOwnerType() == OwnerType.Alliance){
            if(classObj instanceof SqlObject){
                String idName = ((SqlObject)classObj).getEntryObjectIdColunm();
                String[] owners = ((SqlObject)classObj).getSqlOwnerFields();              
                boolean contains = false;
                for(String owner:owners){
                    if(StringUtils.equals(owner, idName)){
                    	contains = true;
                        break;
                    }
                }               
                if(!classObj.isArrayElement() & !contains && !clearKeys.contains(classObj.getClass()) && !unClearKeys.contains(classObj.getClass())) {
                	throw new RuntimeException("初始化任务，非List对象的Id 和 ownerId 不匹配  " + classObj.getClass());
 	    	   }   
               //检查array的对象 id是ownerID的  
//               if(classObj.isArrayElement()&& contains && !clearKeys.contains(classObj.getClass()) && !unClearKeys.contains(classObj.getClass())) {
//            	     throw new RuntimeException("初始化任务，List对象的Id 包含 ownerId  " + classObj.getClass());
//               }
                //当前合服存在array的对象 id是ownerID的，所以屏蔽上面代码，用下面代码临时放行
               if(contains) {
             	   isclear = false;
                }
                
            }
        }
        if(clearKeys.contains(classObj.getClass())){
            isclear = true;
        }
        if(unClearKeys.contains(classObj.getClass())){
            isclear = false;
        }
        //mail这个必须保留
        if (classObj instanceof MailBasic) {
            isclear = false;
            }
      
       return isclear;
    }
    /**
     * 
     * 数据库table 表， 只能做批量插入操作
     *  
     * */
    protected void addTables(MergeTask mergeTask) {
        //这个类的ownerField 是id不符合正常逻辑
        mergeTask.addTable("payment_record", OwnerType.User, "id", new String[] { "user_id" }, true, true);
       
    }

    public MergeTask getCurrentTask() {
        return currentTask;
    }

    public Map getMergeStatus(boolean detail) {
        if (this.currentTask == null) {
            Map m = new HashMap();
            m.put("task_status", "没有任务执行");
            return m;
        } else {
            return this.currentTask.getStatusMap(detail);
        }

    }

    private Map<OwnerType, List<EntryObject>> getAllTestTransExportClass() {     
        Map<OwnerType, List<EntryObject>> classMap = new HashMap<OwnerType, List<EntryObject>>();
        classMap.put(OwnerType.User, new ArrayList<EntryObject>());
        classMap.put(OwnerType.Alliance, new ArrayList<EntryObject>());
        classMap.put(OwnerType.None, new ArrayList<EntryObject>());
        List<String> classNames = PackageUtil.getClassName("com.camelgames.doomsdayserver.bean", true);
        for (String className : classNames) {
            if (className.contains("$")) {
                continue;
            }
            try {
                Class onwClass = Class.forName(className);
                if (onwClass.isInterface()) {
                    continue;
                }
                Object o = onwClass.newInstance();
                if (o instanceof EntryObject) {
                    if(o.getClass()== PushToken.class || o.getClass() == MailCo.class ||o.getClass() == MailText.class|| o.getClass() == MailLanguageText.class|| o instanceof MailBasic){
                    classMap.get(((EntryObject) o).getOwnerType()).add((EntryObject) o);
                    }
                } else {
                    LoggerService.debug("init all class exclude " + className);
                    // classMap.get("other").add((EntryObject) o);
                }
            } catch (Exception e) {
                LoggerService.error("init all class error. exclude " + className+" :"+ e.getMessage());
            }
        }
        System.out.println(JsonUtils.toString(classMap));
        return classMap;
    }
    
    public  Map<Long,Integer> getSSOUserServerMap(List<Long> userIds){
        String idsStr = JoinListToString(userIds,",");
       final Map<Long,Integer> idMap = new HashMap<Long,Integer>();
        this.dbTool.getJdbcTemplate().query("select id, server_id  from user_account where id in (" + idsStr + ")", new RowCallbackHandler() {
            @Override
            public void processRow(ResultSet rs) throws SQLException {
                idMap.put(rs.getLong("id"), rs.getInt("server_id"));
            }
        });
        Map<Long,Integer> reMap = new HashMap<Long,Integer>();
        reMap.putAll(idMap);
        return reMap;
    }
    
    public static String JoinListToString(List list,String split){
        String str = "";
        for(Object obj:list){
            if(str.length()>0){
                str =str+",";
             }
            str = str + obj.toString();
        }
        return str;
    }
    
    public  Map<Long,Integer> getSSOAllianceServerMap(List<Long> allianceIds){
        String idsStr = JoinListToString(allianceIds,",");
       final Map<Long,Integer> idMap = new HashMap<Long,Integer>();
        this.dbTool.getJdbcTemplate().query("select id, server_id  from alliance_info where id in (" + idsStr + ")", new RowCallbackHandler() {
            @Override
            public void processRow(ResultSet rs) throws SQLException {
                idMap.put(rs.getLong("id"), rs.getInt("server_id"));
            }
        });
        Map<Long,Integer> reMap = new HashMap<Long,Integer>();
        reMap.putAll(idMap);
        return reMap;
    }
    
    public void testClass() {
  	  Map<OwnerType, List<EntryObject>> allClass = getAllExportClass();
  	 for (Entry<OwnerType, List<EntryObject>> entry : allClass.entrySet()) {
           List<EntryObject> objList = entry.getValue();
           for (EntryObject classObj : objList) {                
               if (excludeClass.contains(classObj.getClass())) {
                 continue;                    
               }
               if (excludeTable.contains(classObj.getEntryTableName())) {
                   continue;
               }
               if (classObj.getClass().getName().startsWith("com.camelgames.doomsdayserver.bean.oplog")) {
                   continue;
               }
               if(classObj.getOwnerType()==OwnerType.User || classObj.getOwnerType() == OwnerType.Alliance){
                   if(classObj instanceof SqlObject){
                       String idName = ((SqlObject)classObj).getEntryObjectIdColunm();
                       String[] owners = ((SqlObject)classObj).getSqlOwnerFields();              
                       boolean contains = false;
                       for(String owner:owners){
                           if(StringUtils.equals(owner, idName)){
                           	contains = true;
                               break;
                           }
                       }               
                       if(!classObj.isArrayElement() & !contains && !clearKeys.contains(classObj.getClass()) && !unClearKeys.contains(classObj.getClass())) {
                      	 System.out.println("初始化任务，非List对象的Id 和 ownerId 不匹配  " + classObj.getClass());
        	    	   }
                      if(classObj.isArrayElement()&& contains && !clearKeys.contains(classObj.getClass()) && !unClearKeys.contains(classObj.getClass())) {
                   	   System.out.println("初始化任务，List对象的Id 包含 ownerId  " + classObj.getClass());
                   	 //  throw new RuntimeException("初始化任务，List对象的Id 包含 ownerId  " + classObj.getClass());
                      }
                       
                   }
               }
           }
       }
    }
    public static void main(String[] args) {
    	MergeServiceManager manager  = new MergeServiceManager();
    	manager.testClass();
    }
    

}
