package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.configs.UpdateVersionActivityConf;
import com.camelgames.doomsdayserver.expeditionwar.view.ViewEWItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyActivityItem;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWStatus;
import com.camelgames.doomsdayserver.royalwar.view.ViewRoyalWarItem;
import com.camelgames.doomsdayserver.survivalwar.view.ViewSWItem;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewUser extends ViewCreate {

    @MessageField(name = "user")
    public ViewUserSimple userInfo;

    @MessageField(name = "army")
    public ViewArmy army;

    @MessageField(name = "mojo")
    public Integer mojo;
    
    @MessageField(name = "aoz_coin")
    public Integer aozCoin;

    @MessageField(name = "xp")
    public Integer xp;

    @MessageField(name = "x")
    public Integer x;

    @MessageField(name = "y")
    public Integer y;

    @MessageField(name = "food")
    public Long food;

    @MessageField(name = "oil")
    public Long oil;

    @MessageField(name = "rareEarth")
    public Long rareEarth;
    
    @MessageField(name = "magicCrystal")
    public Integer magicCrystal;

    @MessageField(name = "iron")
    public Long iron;

    @MessageField(name = "h_ore")
    public Integer highEnergeOre;

    @MessageField(name = "refugee")
    public Integer refugee;

    @MessageField(name = "pw_stat")
    public ViewUserPowerStat powerStat;

    @MessageField(name = "batl_stat")
    public ViewUserBattleStat battleStat;

    @MessageField(name = "wall")
    public ViewWallInfo wall;

    @MessageField(name = "h_c")
    public Integer helpCount;

    @MessageField(name = "amr_c")
    public Integer memberRequestCount;

    @MessageField(name = "stam")
    public Integer stamina; // 体力

    @MessageField(name = "alli_s")
    public Integer allianceScore; // 联盟荣誉, 针对个人的

    @MessageField(name = "f_t")
    public Integer finishTutorial; // 0:false , 1:true

    @MessageField(name = "tutorial")
    public List<Integer> tutorial;

    @MessageField(name = "rein")
    public Integer reinforced;

    @MessageField(name = "land_list")
    public List<Integer> lands;

    @MessageField(name = "o_sl")
    public List<Integer> openBlocks;

    @MessageField(name = "a_r")
    public List<Long> allianceRelations;

    @MessageField(name = "switches")
    public List<Integer> switches;

    @MessageField(name = "b_l")
    public List<Long> blackList;

    @MessageField(name = "v_xp")
    public Integer vipXp;

    @MessageField(name = "v_t_xp")
    public Integer vipTodayXp;

    @MessageField(name = "sign_d")
    public Integer signInDays;

    @MessageField(name = "sign_sp")
    public Integer signInShowPanel;

    @MessageField(name = "auto_lang")
    public List<Integer> autoLanguage;

    @MessageField(name = "upload_icon_time")
    public Integer uploadIconTime;

    @MessageField(name = "s_p")
    public Integer skillPoints;

    @MessageField(name = "m_lv")
    public Integer monsterLevel;

    @MessageField(name = "r_lc")
    public Integer relicLeftCount;

    @MessageField(name = "ck_d")
    public int checkDiff = 0;

    @MessageField(name = "np")
    public Integer noviceProtect;

    @MessageField(name = "nja")
    public Integer neverJoinAlliance;
    
    @MessageField(name = "f_a_m_c")
    public Integer finishAllianceMoveCity;

    @MessageField(name = "dtb")
    public Integer dailyTaskBox; // 每日任务可以领取的宝箱数量

    @MessageField(name = "iadcd")
    public Integer joinAllianceTime;

    @MessageField(name = "bcf")
    public Boolean banChatForever;

    @MessageField(name = "bcet")
    public Integer banChatEndTime;

    @MessageField(name = "banct")
    public Integer banChatType;

    @MessageField(name = "kw")
    public ViewKingdomWar kingdomWar;
    
    @MessageField(name = "v_c_w")
    public ViewViceCityWar viewViceCityWar;

    @MessageField(name = "a_lang")
    public Boolean openAllLanguage;

    @MessageField(name = "a_p")
    public Integer alliancePoint; // 联盟积分， 针对联盟的

    @MessageField(name = "worship")
    public Integer worship; // 1:可以膜拜，0:不可以膜拜

    @MessageField(name = "s_k")
    public Integer setKing; // 1:可以任命国王 0:不可以任命国王

    @MessageField(name = "kmg")
    public Integer kingdomMemberGid; // 王国成员GID
    
    @MessageField(name = "khg")
    public Integer kingdomHelperGid; // 王国助手GID

    @MessageField(name = "kpn")
    public List<Integer> kingdomPackageNum; // 王国礼包剩余
    
    @MessageField(name = "s_v_c")
    public Integer setViceCityChief; // citygid:可以任命市长 0:不可以任命市长

    @MessageField(name = "v_c_g")
    public Integer viceCityChiefGid; // 市长GID

    @MessageField(name = "fb_inv")
    public Integer fbInviteeCount; // fb邀请人数

    @MessageField(name = "abbn")
    public Integer allianceBuildingBurnNum;

    @MessageField(name = "afn")
    public Integer auditFamilyNum;

    @MessageField(name = "beck")
    public Integer beck;
    
    @MessageField(name = "zcoin")
    public Integer zcoin;
    
    @MessageField(name = "pcoin")
    public Integer pcoin;

    @MessageField(name = "e_c")
    public Integer endlessCoin;


    @MessageField(name = "king_info")
    public ViewUserSimple kingInfo;

    @MessageField(name = "ssr")
    public Integer seaShopRefresh; // 1表示刷新了, 0 表示未刷新
    
    @MessageField(name = "ssr_2")
    public Integer seaShopRefresh2; // 1表示刷新了, 0 表示未刷新
    
    @MessageField(name = "d_c_r")
    public Integer diligenceCanReward;//勤政系统有可领奖励
    
    @MessageField(name ="p_g_c_r")
    public Integer packageGiftCanReward;//联盟礼包有可领奖励
    
    @MessageField(name = "d_t_v")
    public Integer diligenceTotalValue;//天道酬勤总积分值

    @MessageField(name = "aop")
    public Integer activityBoardOpen; // 是否弹活动面板

    @MessageField(name = "login_c")
    public Integer loginCount;

    @MessageField(name = "feedb_c")
    public Integer feedbackCount;

    @MessageField(name = "a_b_wave")
    public Integer allianceBossWave;// null 代表没有开启联盟boss战

    @MessageField(name = "groups")
    public List<Long> groups;

    @MessageField(name = "luck_c")
    public Integer luckCoin;

    @MessageField(name = "crystal_c")
    public Integer crystalCoin;

    @MessageField(name = "draw")
    public Integer drawStatus; // 0:城堡未到10级 1:城堡到了10级，当日未抽取奖励
                               // 2:表示城堡到了10级，当日已经抽取了奖励

    @MessageField(name = "inv_dis")
    public ViewInviteDisplay invDisplay;

    @MessageField(name = "b_d")
    // 已经打过boss不能换联盟打
    public Boolean allianceBossFightBefore;

    @MessageField(name = "mcl")
    public Integer minChatLevel;

    @MessageField(name = "cfo")
    public Integer crossFightOpen; // 1:可以开跨服盟战 0:不可以开跨服盟战

    @MessageField(name = "gm")
    public Integer gm; // 1:聊天屏蔽特权 3:迁服特权

    @MessageField(name = "trs_not")
    public ViewTransferServerNotification transNotification;

    @MessageField(name = "in_ab")
    public Integer inAlliBattle;

    @MessageField(name = "ip_cou")
    public String ipCountry;

    @MessageField(name = "aro")
    public Integer alliRaidOpen; // 1.可以开联盟副本 0.不可以开联盟副本

    @MessageField(name = "in_ar")
    public Integer inAlliRaid; // 1:表示正在参加联盟副本， 0:表示没有参加联盟副本

    @MessageField(name = "l_id")
    public Integer lastPassRaidId;

    @MessageField(name = "l_c")
    public Integer raidLeftCount;

    @MessageField(name = "c_lc")
    public Integer challengeLeftCount; // 王者遗迹挑战次数

    @MessageField(name = "pack_e")
    public Integer packageExhibition;

    @MessageField(name = "gxp")
    public Integer guardianXp;
    
    @MessageField(name = "gxpd")
    public Integer guardianXpDaily;

    @MessageField(name = "hotsa")
    public Integer hasHotSale;

    @MessageField(name = "mmos")
    public Integer maxMilitaryOpenServerId;

    @MessageField(name = "prayer_c")
    public Integer prayerCard;

    @MessageField(name = "rdt")
    public Integer resDonateTimes;

    @MessageField(name = "random_task")
    public ViewUserRandomTask randomTask;

    @MessageField(name = "ckws")
    public ViewCrossKingdomWarStatus crossKingdomWarStatus;

    @MessageField(name = "alli_tech_l")
    public Integer allianceTechLevel;

    @MessageField(name = "ckwsco")
    public Integer crossKingdomWarChatOpen; // 1:打开远征频道, 0:关闭远征频道

    @MessageField(name = "alli_t")
    public Integer allianceTask; // 联盟目标: -1 不显示, 0,1,2完成了N个任务

    @MessageField(name = "n6t")
    public Integer npc6TodayTimes; // npc6当日访问次数

    @MessageField(name = "n6mt")
    public Integer npc6MaxTimes; // npc6每日最大访问次数

    @MessageField(name = "mtp")
    public Long minTowerPower; // 瞭望塔最低战力值

    @MessageField(name = "notice_a_power")
    public Integer noticeAttackerPower;

    //这个字段似乎客户端没用，还需要再确认一下 Zhang Hua 2020.08.28
    @MessageField(name = "sws")
    public ViewSTWarStatus stWarStatus; // 时空之战

    @MessageField(name = "uf_tutorial")
    public List<Integer> unfinishedForceTutorial;

    @MessageField(name = "amt")
    public Integer alliMissionTip;

    @MessageField(name = "sl")
    public Integer shareLink; // 1:分享有奖励 0:分享无奖励

    @MessageField(name = "wmat")
    public Integer waterMonsterTodayTimes; // 水怪当日访问次数

    @MessageField(name = "wmamt")
    public Integer waterMonsterTodayMaxTimes; // 水怪每日最大访问次数

    @MessageField(name = "amat")
    public Integer actMonsterTodayTimes; // 活动怪访问次数

    @MessageField(name = "amamt")
    public Integer actMonsterTodayMaxTimes; // 活动怪每日最大访问次数

    @MessageField(name = "wbat")
    public Integer worldBossTodayTimes; // 世界boss当日访问次数

    @MessageField(name = "wbamt")
    public Integer worldBossTodayMaxTimes; // 世界boss每日最大访问次数

    @MessageField(name = "wbnat")
    public Integer worldBossNewTodayTimes; // 新的世界boss当日访问次数

    @MessageField(name = "wbnamt")
    public Integer worldBossNewTodayMaxTimes; // 新的世界boss每日最大访问次数

    @MessageField(name = "a_tip")
    public List<Long> actTips;

    @MessageField(name = "na_tip")
    public List<Long> newActTips;

    @MessageField(name = "pve")
    public ViewPve pve;

    @MessageField(name = "fst")
    public Integer freeShopinTimes;

    @MessageField(name = "matp")
    public Long minAlliTowerPower; // 瞭望塔最低战力值

    @MessageField(name = "rs")
    public Integer realServerId;
    
    @MessageField(name = "ibt")
    public Integer iconBoxTip; // 1:有新的已解锁头像 0:没有新的已解锁头像
    
    @MessageField(name = "cst")
    public Integer chatSkinTip;

    @MessageField(name = "rx")
    public Integer realX;

    @MessageField(name = "ry")
    public Integer realY;

    @MessageField(name = "h_o")
    public ViewHeroOfficer heroOfficer;

    @MessageField(name = "f_r_count")
    public Integer freeCommonRecruitCount;

    @MessageField(name = "f_r_cd") //当freeCommonRecruitCount > 0的时候，免费招募英雄的CD
    public Integer freeCommonRecruitCD;

    @MessageField(name = "ws")
    public Integer worldStage;

    @MessageField(name = "ws_cd")
    public Integer worldStageCountDown;

    @MessageField(name = "ws_f")
    public Boolean worldStageForceCountDown;
    
    @MessageField(name = "wm_cr")
    public Boolean worldMissionCanReward;
    
    @MessageField(name = "s_t")
    public List<Integer> stageTaskFlag; // -1:全部组奖励都领取完 0:当前有未完成的任务 1:当前有未领取的任务
    
    @MessageField(name = "a_s_t")
    public List<Integer> allianceStageTaskFlag;//-1:全部都完成 当前阶段的是 groupId，finishNum，totalnum
    
    @MessageField(name = "a_s_t_f")
    public List<Integer> allianceStageTaskFinished;
    
    @MessageField(name = "a_s_t_c_r")
    public List<Integer> allianceStageTaskCanReward;
    
    @MessageField(name = "ast")
    public Integer alliShopTarget;// 联盟商店提醒 1:已完成 0:未完成

    @MessageField(name = "wcv")
    public ViewWeekCardVip weekCardVip;
    
    @MessageField(name = "o_gdpr")
    public Boolean openConfirmGdpr;
    
    @MessageField(name = "open_f_s")
    public Integer openFunctionStep;
    
    @MessageField(name = "o_f_s")
    public List<Integer> openFunctionSteps;

    @MessageField(name = "w_s_r")
    public Integer worldStageReward;
    
    @MessageField(name = "acx")
    public Integer allianceCityX;

    @MessageField(name = "acy")
    public Integer allianceCityY;

    @MessageField(name = "alx")
    public Integer allianceLeaderX;

    @MessageField(name = "aly")
    public Integer allianceLeaderY;

    @MessageField(name = "hahc")
    public Integer hospitalAcceptHelpCount;

    @MessageField(name = "wpay", comments = "1:打开微信支付, 0:关闭微信支付")
    public Integer wechatPay;

    @MessageField(name = "vntt")
    public Integer visitNpcTodayTimes; // 访问NPC活动当日访问次数

    @MessageField(name = "vntmt")
    public Integer visitNpcTodayMaxTimes; // 访问NPC活动每日最大访问次数

    @MessageField(name = "m_c")
    public List<String> multiFilterCodes; // 安卓分身多开

    @MessageField(name = "m_c_ios")
    public List<ViewIosFilterCode> iosFilterCodes; // ios多开, IOS按键精灵

    @MessageField(name = "acfc")
    public List<String> androidComputorFilterCodes; // 安卓电脑映射

    @MessageField(name = "ab_s")
    public Integer artifactBossStamina; // 神器怪体力

    @MessageField(name = "ab_t")
    public Integer artifactBossRallyTroop; // 神器怪集结部队数量

    @MessageField(name = "ab_tt")
    public Integer artifactBossCurTimes; // 神器怪今日可打次数

    @MessageField(name = "ab_mt")
    public Integer artifactBossMaxTimes; // 神器怪最大可打次数
    
    @MessageField(name = "hdt")
    public List<Integer> hideWarTypes;

    @MessageField(name = "c_err")
    public Integer clientErr; // 客户端登陆后功能报错开关 1:报错 0:未报错

    @MessageField(name = "smd")
    public Integer summonMonsterDiff;

    @MessageField(name = "adb_tt")
    public Integer allianceDailyBossTodayTimes; //联盟日常boss今天已经进行的挑战次数

    @MessageField(name = "bet")
    public Integer bindEmailTip; // 绑定邮箱标记,0:需要绑定 1:已经绑定

    @MessageField(name = "be_r", comments = "玩家是否领取绑定邮件的提醒，没有领取奖励的返回true,其余为false或者为空")
    public Boolean bindEmailRewardRemind;

    @MessageField(name = "sbm")
    public Integer serverBindEmail;//服务器是否支持邮箱绑定，1表示支持，0表示不支持

    @MessageField(name = "p_p_gid")
    public Integer popPackGid; //礼包弹出的gid
    
    @MessageField(name = "ol")
    public Integer openLive;
    
    @MessageField(name = "mpos")
    public Integer maxPeakOpenServerId;
    
    @MessageField(name = "bct")
    public List<Integer> battleChatTypes;

    @MessageField(name = "td_r") //是否有塔防的提醒气泡
    public Boolean towerDefenceRemind;

    @MessageField(name = "tde_r") //是否有无尽的提醒
    public Boolean tdEndlessRemind;

    @MessageField(name = "tde_r_r") //是否有无尽排名奖励的提醒
    public Boolean tdEndlessRewardRemind;


    @MessageField(name = "td_e_o") //是否开启了无尽塔防
    public Boolean tdEndlessOpen;
    
    @MessageField(name = "sk_r") //是否有皮肤的提醒
    public Boolean skinRemind;

    @MessageField(name = "fvc")
    public Integer farmVertifyCode;

    @MessageField(name = "bvc")
    public Integer buildVertifyCode;
    
    @MessageField(name = "gct")
    public Integer googleCloudTranslate;

    @MessageField(name = "baftl")
    public Integer buildAlliFlagTimeLeft;
    
    @MessageField(name = "ah_l")
    public String aiHelpLabel; //ai help的标签

    @MessageField(name = "z_h_f")
    public Integer zombieHospitalFluid; // 生化医院营养液
    
    @MessageField(name = "z_p_p")
    public Integer zombiePetPoints;
    
    @MessageField(name = "zom_hos")
    public ViewZombieHospital zombieHospital;
    
    @MessageField(name = "z_s_use_ind")
    public Integer zombieSoliderUseInDefence;
    
    @MessageField(name = "z_story")
    public List<Integer> zombieStory;

    @MessageField(name = "clwar_t")
    public Integer cityTDNextStartTime;
    
    @MessageField(name = "clwar_o") //是否开启城内战斗
    public Boolean cityWarOpen;
    
    @MessageField(name = "clwar_l")//当前第几关
    public Integer cityTDCurLevel;
    
    @MessageField(name = "s_o_d")
    public Integer serverOpenDays;//开服第几天

    @MessageField(name = "a_s")
    public Boolean additiveScene;//无缝切场景标志位
    
    @MessageField(name = "cb_r_s")
    public Integer comebackState;//回归有礼状态 1可领取
    
    @MessageField(name = "pup_o") //是否开启宝宝系统
    public Boolean zombiePetOpen;
    
    @MessageField(name = "n_cg_t") //下一次圣诞老人来的时间，如果为-1表示不会有圣诞人，0表示当前已经有圣诞老人了，其余表示圣诞老人要来的秒数
    public Integer nextChristmasGiftTime;
    
    @MessageField(name = "a_m_gid") //活动怪物gid,如果为0表示当前没有活动
    public Integer activityMonsterGid;

    @MessageField(name = "ar_o") //是否开启联盟馈礼
    public Boolean allianceRechargeOpen;
    
    @MessageField(name = "bp_queue") //battlepass额外增加的建筑队列的天数 
    public Integer battlePassBuildQueue;
    
    @MessageField(name = "nbp_queue") //新手BP额外增加的建筑队列的天数 
    public Integer newBattlePassBuildQueue;
    
    @MessageField(name = "m_b_a_c") //抢矿 玩家当天已经购买的次数    
    public Integer mineBuyAttackCount;

    @MessageField(name = "m_f_a_c") //抢矿玩家当天还可以进攻的次数    
    public Integer mineFreeAttackCount;

    @MessageField(name = "m_r") //玩家是否空闲
    public Boolean mineRemind;

    @MessageField(name = "h_w", comments = "玩家是否要收到新服骚扰警告提示")
    public Boolean harassWarning;
    
    @MessageField(name = "a_n_s", comments = "app_name_service,是否检测玩家分身多开")
    public Boolean isAppNameServiceOpen;
    
    @MessageField(name = "d_s", comments = "下载音频文件的开关")
    public Boolean downloadSound;

    @MessageField(name = "wakm", comments = "自动打怪")
    public ViewAutomaticKillMonster viewAutomaticKillMonster;
    
    @MessageField(name = "sakm")
    public Boolean stopAutomaticKillMonster;
    
    @MessageField(name = "oml")
    public Integer openMonsterLevel;
    
    @MessageField(name = "ra_re", comments = "能否领取排行榜的每日奖励")
    public Boolean rankListDailyReward;

    @MessageField(name = "cw_a_r", comments = "城市战活动今天是否有剩余次数")
    public Boolean inCityWarActivityRemind;

    @MessageField(name = "schh", comments = "false:激战医院不打点 true:激战医院打点")
    public Boolean superCarnivalHospitalHint;

    //    @MessageField(name = "scwl", comments = "激战医院伤兵")
    //    public List<Integer> superCarnivalHospitalWoundList;

    @MessageField(name = "scws", comments = "跨服激战")
    public ViewSuperCarnivalWarStatus superCarnivalWarStatus;

    @MessageField(name = "t_s_pp_r", comments = "泰坦皮肤弹窗是否已领奖")
    public Integer titanSkinPopupRewarded;

    @MessageField(name = "f_s_pp_r", comments = "战机皮肤弹窗是否已领奖")
    public Integer fighterSkinPopupRewarded;
    
    @MessageField(name = "t_s_q", comments = "泰坦皮肤女王弹窗")
    public Integer titanSkinQueenPopup;

    @MessageField(name = "i_f_o", comments = "战机功能开关")
    public Boolean isFighterOpen;

    /* TODO:周卡商店暂不移植，暂无weekcard_shop.xml配置
    @MessageField(name = "re_shop", comments = "刷新福利商店红点")
    public Boolean refreshWeekCardShop;
    */
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @MessageField(name = "wx_a_i", comments = "字段有字符串时,是开启微信支付的,如果没有字段值或者字符串长度为0,则不是开启微信支付")
    public String wechatPayAppId;
    
    @MessageField(name = "ant")
    public Integer announcementNextTime;

    @MessageField(name = "mm_gd")
    public Boolean miniMapGuide;
    
    @MessageField(name = "t_a_p", comments = "三周年弹窗")
    public Boolean thirdAnniversaryPop;
    
    @MessageField(name = "gc_user")
    public Boolean isGiftcardUser;
    
    @MessageField(name = "gc_b")
    public Float giftCardBalance;
    
    @MessageField(name = "bidu", comments = "实名认证中心服务器地址")
    public String bindIdCardUrl;

    @MessageField(name = "bidsp", comments = "实名认证状态, 1:未绑定需要弹板 0:已经绑定不需要弹板")
    public Integer bindIdCardShowPanel;
    
    @MessageField(name = "f_o", comments = "节日装饰是否开启")
    public Integer festivalOrnament;

    @MessageField(name = "uc_pop", comments = "铀矿月卡弹窗")
    public Boolean uraniumcardPopup;

    @MessageField(name = "badge_g", comments = "勋章系统引导")
    public Boolean badgeGuide;

    @MessageField(name = "un_alli_h_b")
    public Integer unbuildAllianceHonourBuilding;

    @MessageField(name = "scf", comments = "0,nil:关闭账号锁, 1:开启账号锁 不需要登陆密码 2:开启账号锁,需要登陆密码 3:关闭账号锁, 有密保")
    public Integer safeCodeFlag;
    
    @MessageField(name = "app_sign", comments = "登陆时清空苹果缓存 0,nil:不清理 1:清理")
    public Integer appleSignIn;
    
    @MessageField(name = "b_deco_c_b")
    public Boolean bDecoCanBuild;
    
    @MessageField(name = "b_deco_c_u")
    public Boolean bDecoCanUpgrade;

    @MessageField(name = "b_deco_p_c")
    public List<Integer> bDecoPatchCompose;
    
    @MessageField(name = "deco_g", comments = "装饰系统引导")
    public Integer decoGuide;
    
    @MessageField(name = "u_wp", comments = "使用网页支付开关")
    public Boolean useWebPay;
    
    @MessageField(name = "open_deco", comments = "装饰系统开启倒计时")
    public Integer openDecorate;
    
    @MessageField(name = "u_v_act_url", comments = "版本更新好礼活动跳转商店")
    public UpdateVersionActivityConf.VersionUpdate updateVersionAct;
    
    @MessageField(name = "need_q_pop_p", comments = "是否需要查询弹窗")
    public boolean needQueryPopPanel;

    @MessageField(name = "need_q_pop_s_p", comments = "是否需要查询装饰弹板的弹窗")
    public boolean needQueryPopSuitPanel;

    @MessageField(name = "minihl", comments = "小游戏 高亮,0:没有,1:有奖励,2:有新关卡")
    public Integer miniGameHighLight;

    @MessageField(name = "mgabt", comments = "小游戏AB类型")
    public Integer miniGameABTest;

    @MessageField(name = "sdib", comments = "展示ios删除账号逻辑 true:展示 false:不展示")
    public Boolean showDestroyIosButton;

    @MessageField(name = "sdgb", comments = "展示google删除账号逻辑 true:展示 false:不展示")
    public Boolean showDestoryGoogleButton;

    @MessageField(name = "a_c_p", comments = "活动合集弹窗")
    public Boolean actCollectionPop;

    @MessageField(name="c_l_g_p", comments = "用户等级礼包红点,1:有,0/无下发:没有")
    public Integer cityLvGiftPackage;

    @MessageField(name = "hero_s_a_guide", comments = "副官超凡属性自选引导")
    public Integer heroSelfSelectSuperAttriGuide;

    @MessageField(name = "sw_h")
    public ViewSpaceWarHospital spaceWarHospital;

    @MessageField(name = "cnpayrmb", comments = "cn用户只能支付rmb,nil,0表示开关关闭,1表示开关开启")
    public Integer cnPayRmb;
    
    @MessageField(name = "top_aagen", comments = "置顶聊天的联盟日程")
    public ViewAllianceAgenda topAllianceAgenda;

    @MessageField(name = "u_tt_ad")
    public List<Integer> userTitanAd;
    @MessageField(name = "u_fs_ad")
    public List<Integer> userFighterSkinAd;
    @MessageField(name = "u_hs_ad")
    public List<Integer> userHeroSkinAd;
    @MessageField(name = "d_l")
    public List<Integer> decorateLevels;

    @MessageField(name = "rws", comments = "GVG活动面板数据")
    public ViewRWStatus royalWarStatus;

    @MessageField(name = "v_p_p_s_act")
    public ViewPopPanelSuitAct viewPopPanelSuitAct;
    @MessageField(name = "c_p_panel")
    public List<Integer> commonPopPanel;
    @MessageField(name = "h_l_coin")
    public Integer heroLotteryCoin;
    @MessageField(name = "rw_item")
    public List<ViewRoyalWarItem> rwItems;
    @MessageField(name = "rw_item_buy")
    public List<ViewRoyalWarItem> rwItemBuy;
    @MessageField(name = "rw_item_use")
    public List<ViewRoyalWarItem> rwItemUse;
    @MessageField(name = "s_popu_id", comments = "赛季声望的赛季id")
    public Integer seasonPopularityId;
    @MessageField(name = "s_popu_end_time")
    public Integer seasonPopularityEndTime;
    @MessageField(name = "n_t")
    public String normalUserToken;
    @MessageField(name = "r_n_t")
    public Integer refreshNormalUserTokenInterval;
    @MessageField(name = "u_talent")
    public List<Integer> unrivaledTalents;
    @MessageField(name = "u_hero")
    public List<Integer> unrivaledHeroes;
    @MessageField(name = "u_tpoint")
    public Integer unrivaledPoint;
    @MessageField(name = "os_arch", comments = "客户端判断模拟器的的系统框架, 示例内容:os.arch,i686;")
    public String osArch;

    @MessageField(name = "os_arch_s", comments = "客户端判断模拟器的的系统框架状态, nil,0表示不判断;1表示判断并且只有是模拟器的情况下才上传打点;2表示客户端判断并封禁")
    public Integer osArchStatus;
    @MessageField(name = "ug_f")
    public Integer unrivaledGameFinish;
    @MessageField(name = "et_a_p")
    public Integer etActionPower;
    @MessageField(name = "et_a_p_srt")
    public Integer etStartRecoveryTime;

    @MessageField(name = "n_p_s_b")
    public Boolean needPopSurpriseBox;
    @MessageField(name = "sw_item")
    public List<ViewSWItem> swItems;
    @MessageField(name = "sw_item_buy")
    public List<ViewSWItem> swItemBuy;
    @MessageField(name = "sw_item_use")
    public List<ViewSWItem> swItemUse;

    @MessageField(name = "um_item")
    public List<ViewUnrivaledMonthlyActivityItem> umItems;

    @MessageField(name = "bpu", comments = "手机号不走海外认证服地址")
    public String bindPhoneUrl;

    @MessageField(name = "tsac")
    public Boolean thumbnailShowAllCity;

    @MessageField(name = "s_ratio_lan", comments = "奖励概率公示")
    public List<Integer> showRatioLanList;
    
    @MessageField(name = "ew_items")
    public List<ViewEWItem> ewItems;
    @MessageField(name = "ew_item_use")
    public List<ViewEWItem> ewItemUse;

    @MessageField(name = "hero_rc_gt", comments = "副官保底奖励剩余次数")
    public Integer heroRecruitGuaranteed;

    // AOZ 1.3.885 Phase 2 Worker 3: ForeverGuardian / ForeverCitySkill / ZombiePetPotential
    @MessageField(name = "c_g", comments = "永久戍卫拥有列表")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.ViewCityGuard> cityGuards;

    @MessageField(name = "c_g_g", comments = "永久戍卫引导标记")
    public Boolean cityGuardGuide;

    @MessageField(name = "cs_switch", comments = "永久主堡外显开关")
    public Boolean citySkinSwitch;

    @MessageField(name = "fcs_s", comments = "至臻主堡皮肤主动技能状态")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.ViewForeverCitySkinSkill> foreverCitySkinSkills;

    @MessageField(name = "zom_p_parts", comments = "宝宝潜能部件等级列表")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.ViewZombiePetPotentialPart> zombiePetPotentialParts;

    @MessageField(name = "zom_b_skills", comments = "宝宝潜能战斗技能等级列表")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCForeverGuardian.ViewZombiePetBattleSkill> zombiePetBattleSkills;

    @MessageField(name = "n_z_p", comments = "新版X拯救计划(转化者2.0)开关")
    public Boolean newZombiePet;

    // AOZ 1.3.885 Phase 2: FreeShield / WeekCardFree / AutoJoinRally / GiftPackMilestone
    @MessageField(name = "u_f_s", comments = "玩家免费护盾充能状态")
    public com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase2.ViewFreeShield freeShield;

    @MessageField(name = "wc_f_r", comments = "周卡每日免费奖励是否可领取")
    public Boolean weekCardFreeReward;

    @MessageField(name = "aj_o", comments = "自动加入集结是否开启")
    public Boolean isAutoRally;

    @MessageField(name = "aj_et", comments = "自动加入集结结束时间(秒)")
    public Long autoRallyEndTime;

    @MessageField(name = "giftp_m", comments = "每日礼包里程碑积分")
    public Integer packageMsScore;

    @MessageField(name = "giftp_r", comments = "每日礼包里程碑已领ID列表")
    public List<Integer> packageMsRwdId;

    @MessageField(name = "giftp_ot", comments = "每日礼包里程碑隐藏标记(null表示显示)")
    public Integer packageMsCanShow;

    // AOZ 1.3.885 Phase 3: ExpeditionTrials red-dot tip
    @MessageField(name = "ets_tip", comments = "远征试炼红点提示(>=0表示可挑战)")
    public Integer expeditionTrialsTip;

    // AOZ 1.3.885 Phase 4: AgeVerify, PowerReminderTime, ActivityReminders, PocketTips, ParamountInfo, DrBuLangPackPayment
    @MessageField(name = "o_age", comments = "年龄验证年龄上限(null表示已验证或关闭)")
    public Integer openAgeVerify;

    @MessageField(name = "pwr_rt", comments = "战力提示抑制截止时间戳(毫秒)")
    public Long powerReminderTime;

    @MessageField(name = "a_rem", comments = "活动提醒气泡推送列表(update.actReminders)")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase4.ViewActivityReminder> actReminders;

    @MessageField(name = "p_tips", comments = "活动收纳盒红点计数平铺数组 [actId, count, ...]")
    public List<Long> pocketTipCounts;

    @MessageField(name = "p_i", comments = "王国元首及至高技能状态(ParamountMiscData)")
    public com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase2.ViewParamountInfo paramountInfo;

    @MessageField(name = "v_c_h_n_p", comments = "布朗博士礼包支付项列表(Dr_BuLangPack=91)")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase4.ViewDrBuLangPackPayment> drBuLangPackPayments;

    // AOZ 1.3.885 Phase 5: Dynamic Icon NEW badges (m_f_n), Uncharted/TLOUS/GLevel max stage, TDArena left count
    @MessageField(name = "m_f_n", comments = "动态头像/新移动人物NEW角标GID列表(RemoveMoveFigureNew=810065)")
    public List<Integer> moveFigureNewGids;

    @MessageField(name = "nmmt", comments = "迷境Uncharted最大已通关关卡(-2/-1/1..N)")
    public Integer newMiniGameMaxTask;

    @MessageField(name = "ntmt", comments = "TLOUS/TLOZ最大已通关关卡(-1/1..N)")
    public Integer newTLOUSMaxTask;

    @MessageField(name = "ngmt", comments = "TLOUSUncharted(GLevel)最大已通关关卡(-1/1..N)")
    public Integer newTLOUSUnchartedMaxTask;

    @MessageField(name = "tda_lc", comments = "塔防争霸今日剩余挑战次数")
    public Integer towerDefenseArenaLeftCount;

    @MessageField(name = "superHumans", comments = "SuperHuman(940001~940006)列表")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSuperHuman.ViewSuperHuman> superHumans;
}
