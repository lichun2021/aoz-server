package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRankReward;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 Phase 4 Batch 5 GameplayA MessagePack DTOs & Official RPC Definitions.
 *
 * Verified verbatim against official-apk/extracted/lua:
 *   1. 3098 ShootTarget (Activity_ShootTarget / DrawLucky 930300-930305, 930307-930309):
 *       930300 DrawLuckyPanel          ({}) -> {draw_loop, big_r, draw_r, l_reward, p_r, r_loop, r_tip}
 *       930301 DrawLuckyPreview        ({}) -> {r}
 *       930302 DrawLuckyUseItem        ({c, auto, c_id}) -> {draw_loop, big_r, draw_r, p_r, r_tip}
 *       930303 DrawLuckySetting        ({type, c_id}) -> {big_r, d_big, status}
 *       930304 DrawLuckyLoopReward     ({loop}) -> {r}
 *       930305 DrawLuckyClaimReward    ({type}) -> {c_r, r_r, r, u_i, status}
 *       930307 DrawLuckyRank           ({}) -> {r, my}
 *       930308 DrawLuckyPreviewSetting ({type}) -> {status}
 *       930309 DrawLuckyRankReward     ({}) -> {u_t_r}
 *   2. 3079 LockBox (ActivityLockBox 970620-970625):
 *       970620 LockBoxPanel            ({}) -> {b_d, d, c_d, f_g}
 *       970621 LockBoxRank             ({}) -> {r_l}
 *       970622 LockBoxTakeReward       ({d, s}) -> {b_d, d, re}
 *       970623 LockBoxOpenBox          ({}) -> {b_d, re}
 *       970624 LockBoxRankReward       ({}) -> {r_r_l}
 *       970625 LockBoxGuide            ({}) -> {}
 *   3. 3069 FightBossActivity (FightBossActivity 930220-930226, 90228-90229):
 *       930220 AtkBossQueryInfo        ({}) -> {boss1mhp, u_auto_atk_l, air_cnvr_blt, fg_tip, cost_c, boss_r, edr, hgr, bid, boss1hp, tac, air_s, air_blt, lt, ts, myr, okt, okl, b_i, rr}
 *       930221 AtkBossAttack           ({c}) -> {rsl, tac, myr}
 *       930222 AtkBossTakeEverydayReward({}) -> {r, edr}
 *       930223 AtkBossQueryRank        ({}) -> {rms, ranks, myr}
 *       930224 AtkBossQueryAirdropLog  ({}) -> {ad_log}
 *       930225 AtkBossQueryRewardLog   ({}) -> {logs}
 *       930226 AtkBossPaymentGift      ({id}) -> {gr, r}
 *       90228  AtkBossQueryGift        ({}) -> {gift_l}
 *       90229  AtkBossOneKey           ({c}) -> {edr, myr, tac, ts, fr, rl, okrsl}
 */
public class RPCBatch5GameplayA {

    // Action ID reference constants
    public static final int ACTION_DRAW_LUCKY_PANEL = 930300;
    public static final int ACTION_DRAW_LUCKY_PREVIEW = 930301;
    public static final int ACTION_DRAW_LUCKY_USE_ITEM = 930302;
    public static final int ACTION_DRAW_LUCKY_SETTING = 930303;
    public static final int ACTION_DRAW_LUCKY_LOOP_REWARD = 930304;
    public static final int ACTION_DRAW_LUCKY_CLAIM_REWARD = 930305;
    public static final int ACTION_DRAW_LUCKY_RANK = 930307;
    public static final int ACTION_DRAW_LUCKY_PREVIEW_SETTING = 930308;
    public static final int ACTION_DRAW_LUCKY_RANK_REWARD = 930309;

    public static final int ACTION_LOCK_BOX_PANEL = 970620;
    public static final int ACTION_LOCK_BOX_RANK = 970621;
    public static final int ACTION_LOCK_BOX_TAKE_REWARD = 970622;
    public static final int ACTION_LOCK_BOX_OPEN_BOX = 970623;
    public static final int ACTION_LOCK_BOX_RANK_REWARD = 970624;
    public static final int ACTION_LOCK_BOX_GUIDE = 970625;

    public static final int ACTION_ATK_BOSS_QUERY_INFO = 930220;
    public static final int ACTION_ATK_BOSS_ATTACK = 930221;
    public static final int ACTION_ATK_BOSS_TAKE_EVERYDAY_REWARD = 930222;
    public static final int ACTION_ATK_BOSS_QUERY_RANK = 930223;
    public static final int ACTION_ATK_BOSS_QUERY_AIRDROP_LOG = 930224;
    public static final int ACTION_ATK_BOSS_QUERY_REWARD_LOG = 930225;
    public static final int ACTION_ATK_BOSS_PAYMENT_GIFT = 930226;
    public static final int ACTION_ATK_BOSS_QUERY_GIFT = 90228;
    public static final int ACTION_ATK_BOSS_ONE_KEY = 90229;

    // ==================== 1. 3098 ShootTarget (DrawLucky 930300-930305, 930307-930309) ====================

    public static class ViewDrawLuckyBigReward extends MessageBase {
        @MessageField(name = "c_id")
        public Integer confId;

        @MessageField(name = "d_c")
        public Integer drawCount;

        @MessageField(name = "l_c")
        public Integer limitCount;

        @MessageField(name = "r")
        public Reward reward;

        @MessageField(name = "r_t")
        public Integer rewardType; // 0=Normal, 1=Treasure

        @MessageField(name = "recom")
        public Integer recommend; // 0 or 1
    }

    public static class ViewDrawLuckyCellReward extends MessageBase {
        @MessageField(name = "b_r")
        public Integer bigReward; // 0 or 1

        @MessageField(name = "c_id")
        public Integer cellId; // 1..15 (1=BigReward cell)

        @MessageField(name = "conf_id")
        public Integer confId;

        @MessageField(name = "loop")
        public Integer loop;

        @MessageField(name = "r")
        public Reward reward;
    }

    public static class ViewDrawLuckyLoop extends MessageBase {
        @MessageField(name = "loop")
        public Integer loop;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class ViewDrawLuckyRankItem extends MessageBase {
        @MessageField(name = "u")
        public ViewUserSimple user;

        @MessageField(name = "score")
        public Long score;

        @MessageField(name = "r")
        public Integer rank;
    }

    public static class ViewDrawLuckyRankReward extends MessageBase {
        @MessageField(name = "st_r")
        public Integer startRank;

        @MessageField(name = "end_r")
        public Integer endRank;

        @MessageField(name = "rwds")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    @MessageAction(action = RPCAction.drawLuckyPanel)
    public static class DrawLuckyPanelRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.drawLuckyPanel)
    public static class DrawLuckyPanelResponse extends ResponseMessage {
        @MessageField(name = "draw_loop")
        public Integer drawLoop;

        @MessageField(name = "big_r")
        public Reward bigReward;

        @MessageField(name = "draw_r")
        public List<ViewDrawLuckyCellReward> cellRewards = new ArrayList<ViewDrawLuckyCellReward>();

        @MessageField(name = "l_reward")
        public List<ViewDrawLuckyLoop> loopRewards = new ArrayList<ViewDrawLuckyLoop>();

        @MessageField(name = "p_r")
        public List<ViewDrawLuckyCellReward> previewRewards = new ArrayList<ViewDrawLuckyCellReward>();

        @MessageField(name = "r_loop")
        public List<Integer> rewardLoopList = new ArrayList<Integer>();

        @MessageField(name = "r_tip")
        public Boolean rewardTip;
    }

    @MessageAction(action = RPCAction.drawLuckyPreview)
    public static class DrawLuckyPreviewRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.drawLuckyPreview)
    public static class DrawLuckyPreviewResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<ViewDrawLuckyCellReward> previewDrawList = new ArrayList<ViewDrawLuckyCellReward>();
    }

    @MessageAction(action = RPCAction.drawLuckyUseItem)
    public static class DrawLuckyUseItemRequest extends RequestMessage {
        @MessageField(name = "c")
        public Integer count;

        @MessageField(name = "auto")
        public Integer auto; // 0=manual, 1=auto settle

        @MessageField(name = "c_id")
        public Integer cellId;
    }

    @MessageAction(action = RPCAction.drawLuckyUseItem)
    public static class DrawLuckyUseItemResponse extends ResponseMessage {
        @MessageField(name = "draw_loop")
        public Integer drawLoop;

        @MessageField(name = "big_r")
        public Reward bigReward;

        @MessageField(name = "draw_r")
        public List<ViewDrawLuckyCellReward> cellRewards = new ArrayList<ViewDrawLuckyCellReward>();

        @MessageField(name = "p_r")
        public List<ViewDrawLuckyCellReward> previewRewards = new ArrayList<ViewDrawLuckyCellReward>();

        @MessageField(name = "r_tip")
        public Boolean rewardTip;
    }

    @MessageAction(action = RPCAction.drawLuckySetting)
    public static class DrawLuckySettingRequest extends RequestMessage {
        @MessageField(name = "type")
        public Integer type; // 0=query list, 1=select/change big reward

        @MessageField(name = "c_id")
        public Integer confId;
    }

    @MessageAction(action = RPCAction.drawLuckySetting)
    public static class DrawLuckySettingResponse extends ResponseMessage {
        @MessageField(name = "big_r")
        public Reward bigReward;

        @MessageField(name = "d_big")
        public List<ViewDrawLuckyBigReward> bigRewardList = new ArrayList<ViewDrawLuckyBigReward>();

        @MessageField(name = "status")
        public Integer status; // 0=not preset, 1=preset enabled
    }

    @MessageAction(action = RPCAction.drawLuckyLoopReward)
    public static class DrawLuckyLoopRewardRequest extends RequestMessage {
        @MessageField(name = "loop")
        public Integer loop;
    }

    @MessageAction(action = RPCAction.drawLuckyLoopReward)
    public static class DrawLuckyLoopRewardResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    @MessageAction(action = RPCAction.drawLuckyClaimReward)
    public static class DrawLuckyClaimRewardRequest extends RequestMessage {
        @MessageField(name = "type")
        public Integer type; // 0=view, 1=claim pending
    }

    @MessageAction(action = RPCAction.drawLuckyClaimReward)
    public static class DrawLuckyClaimRewardResponse extends ResponseMessage {
        @MessageField(name = "c_r")
        public List<Reward> pendingRewards = new ArrayList<Reward>();

        @MessageField(name = "r_r")
        public List<Reward> claimedRewards = new ArrayList<Reward>();

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "u_i")
        public Integer usedItem;

        @MessageField(name = "status")
        public Integer status;
    }

    @MessageAction(action = RPCAction.drawLuckyRank)
    public static class DrawLuckyRankRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.drawLuckyRank)
    public static class DrawLuckyRankResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<ViewDrawLuckyRankItem> ranks = new ArrayList<ViewDrawLuckyRankItem>();

        @MessageField(name = "my")
        public ViewDrawLuckyRankItem myRank;
    }

    @MessageAction(action = RPCAction.drawLuckyPreviewSetting)
    public static class DrawLuckyPreviewSettingRequest extends RequestMessage {
        @MessageField(name = "type")
        public Integer type; // 0=unset, 1=set preset
    }

    @MessageAction(action = RPCAction.drawLuckyPreviewSetting)
    public static class DrawLuckyPreviewSettingResponse extends ResponseMessage {
        @MessageField(name = "status")
        public Integer status;
    }

    @MessageAction(action = RPCAction.drawLuckyRankReward)
    public static class DrawLuckyRankRewardRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.drawLuckyRankReward)
    public static class DrawLuckyRankRewardResponse extends ResponseMessage {
        @MessageField(name = "u_t_r")
        public List<ViewDrawLuckyRankReward> rankRewards = new ArrayList<ViewDrawLuckyRankReward>();
    }

    // ==================== 2. 3079 LockBox (970620-970625) ====================

    public static class ViewLockBoxScoreReward extends MessageBase {
        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "rs")
        public Integer rewardStatus; // 1=not_reached, 2=claimable, 3=claimed

        @MessageField(name = "s")
        public Integer score;
    }

    public static class ViewLockBoxTask extends MessageBase {
        @MessageField(name = "g_p")
        public Integer getPoints;

        @MessageField(name = "j_id")
        public Integer jumpId;

        @MessageField(name = "p")
        public Integer points;

        @MessageField(name = "t_desc")
        public String taskDesc;

        @MessageField(name = "t_id")
        public Integer taskId;
    }

    public static class ViewLockBoxDayDetail extends MessageBase {
        @MessageField(name = "c_d_t")
        public Long countDownTimestamp;

        @MessageField(name = "c_s")
        public Integer currentScore;

        @MessageField(name = "d")
        public Integer day;

        @MessageField(name = "desc")
        public String desc;

        @MessageField(name = "m_p")
        public String mainPage;

        @MessageField(name = "r")
        public Integer rank;

        @MessageField(name = "s_r")
        public List<ViewLockBoxScoreReward> scoreRewards = new ArrayList<ViewLockBoxScoreReward>();

        @MessageField(name = "t")
        public String title;

        @MessageField(name = "t_p")
        public String taskPage;

        @MessageField(name = "task")
        public List<ViewLockBoxTask> tasks = new ArrayList<ViewLockBoxTask>();

        @MessageField(name = "d_s")
        public Integer dayExpireStatus; // 0=ended, 1=in_progress, 2=not_started

        @MessageField(name = "d_r_s")
        public Integer dayRewardStatus; // 0=incomplete, 1=all_claimed
    }

    public static class ViewLockBoxBoxDetail extends MessageBase {
        @MessageField(name = "b_r")
        public List<Reward> boxRewards = new ArrayList<Reward>();

        @MessageField(name = "b_s")
        public Integer boxStatus; // 0=locked, 1=unlocked, 2=received

        @MessageField(name = "c_k_c")
        public Integer currentKeyCount;
    }

    public static class ViewLockBoxRank extends MessageBase {
        @MessageField(name = "d")
        public Integer day; // 0=total, 1..7=daily

        @MessageField(name = "m_r")
        public ViewUserSimple myRank;

        @MessageField(name = "r_l")
        public List<ViewUserSimple> rankList = new ArrayList<ViewUserSimple>();
    }

    public static class ViewLockBoxRankRewardDetail extends MessageBase {
        @MessageField(name = "s_i")
        public Integer startIndex;

        @MessageField(name = "e_i")
        public Integer endIndex;

        @MessageField(name = "r_l")
        public List<Reward> rewardList = new ArrayList<Reward>();
    }

    public static class ViewLockBoxRankReward extends MessageBase {
        @MessageField(name = "d")
        public Integer day; // 0=total, 1..7=daily

        @MessageField(name = "r_r")
        public List<ViewLockBoxRankRewardDetail> details = new ArrayList<ViewLockBoxRankRewardDetail>();
    }

    @MessageAction(action = RPCAction.lockBoxPanel)
    public static class LockBoxPanelRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.lockBoxPanel)
    public static class LockBoxPanelResponse extends ResponseMessage {
        @MessageField(name = "b_d")
        public ViewLockBoxBoxDetail boxDetail;

        @MessageField(name = "d")
        public List<ViewLockBoxDayDetail> dayDetails = new ArrayList<ViewLockBoxDayDetail>();

        @MessageField(name = "c_d")
        public Integer currentDay;

        @MessageField(name = "f_g")
        public Boolean finishGuide;
    }

    @MessageAction(action = RPCAction.lockBoxRank)
    public static class LockBoxRankRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.lockBoxRank)
    public static class LockBoxRankResponse extends ResponseMessage {
        @MessageField(name = "r_l")
        public List<ViewLockBoxRank> rankList = new ArrayList<ViewLockBoxRank>();
    }

    @MessageAction(action = RPCAction.lockBoxTakeReward)
    public static class LockBoxTakeRewardRequest extends RequestMessage {
        @MessageField(name = "d")
        public Integer day;

        @MessageField(name = "s")
        public Integer score;
    }

    @MessageAction(action = RPCAction.lockBoxTakeReward)
    public static class LockBoxTakeRewardResponse extends ResponseMessage {
        @MessageField(name = "b_d")
        public ViewLockBoxBoxDetail boxDetail;

        @MessageField(name = "d")
        public List<ViewLockBoxDayDetail> dayDetails = new ArrayList<ViewLockBoxDayDetail>();

        @MessageField(name = "re")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    @MessageAction(action = RPCAction.lockBoxOpenBox)
    public static class LockBoxOpenBoxRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.lockBoxOpenBox)
    public static class LockBoxOpenBoxResponse extends ResponseMessage {
        @MessageField(name = "b_d")
        public ViewLockBoxBoxDetail boxDetail;

        @MessageField(name = "re")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    @MessageAction(action = RPCAction.lockBoxRankReward)
    public static class LockBoxRankRewardRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.lockBoxRankReward)
    public static class LockBoxRankRewardResponse extends ResponseMessage {
        @MessageField(name = "r_r_l")
        public List<ViewLockBoxRankReward> rankRewardList = new ArrayList<ViewLockBoxRankReward>();
    }

    @MessageAction(action = RPCAction.lockBoxGuide)
    public static class LockBoxGuideRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.lockBoxGuide)
    public static class LockBoxGuideResponse extends ResponseMessage {
    }

    // ==================== 3. 3069 FightBossActivity (930220-930226 & 90228-90229) ====================

    public static class ViewAtkBossReward extends MessageBase {
        @MessageField(name = "bid")
        public Integer bossId; // 1=Normal, 2=Super

        @MessageField(name = "t")
        public Integer type; // 1=attack reward, 2=defeat reward

        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "sr")
        public Integer ratio;

        @MessageField(name = "max")
        public Integer maxCount;

        @MessageField(name = "ntip")
        public Boolean newTip;

        @MessageField(name = "stip")
        public Boolean shineTip;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class ViewAtkBossDailyReward extends MessageBase {
        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "s_id")
        public Integer stageId;

        @MessageField(name = "s")
        public Integer state; // 0=locked, 1=claimable, 2=claimed

        @MessageField(name = "p2")
        public Integer points;

        @MessageField(name = "nt")
        public Boolean hasDailyTip;

        @MessageField(name = "id")
        public Integer id;
    }

    public static class ViewAtkBossDiscountGift extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "s")
        public Integer state; // 0=locked, 1=can_get, 2=received

        @MessageField(name = "s_id")
        public Integer payConfigId; // -1=free, >0=payment icon id

        @MessageField(name = "nt")
        public Boolean newTip;

        @MessageField(name = "stip")
        public Boolean shineTip;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class ViewAtkBossAttackResult extends MessageBase {
        @MessageField(name = "id")
        public Integer bossId;

        @MessageField(name = "lt")
        public Integer leftFreeTime;

        @MessageField(name = "fr")
        public Boolean isFreeAttack;

        @MessageField(name = "b1_r_hp")
        public Integer boss1LeftHp;

        @MessageField(name = "b1_d")
        public Boolean boss1Dead;

        @MessageField(name = "b2_ar")
        public Boolean boss2Show;

        @MessageField(name = "b2_es")
        public Boolean boss2Dead;

        @MessageField(name = "air_d")
        public Boolean showGetAirDrop;

        @MessageField(name = "air_s")
        public Integer airDropScore;

        @MessageField(name = "aird_bul")
        public Integer airDropBulletCount;

        @MessageField(name = "ds")
        public Integer dayScore;

        @MessageField(name = "s")
        public Long personalScore;

        @MessageField(name = "r")
        public List<Reward> attackReward = new ArrayList<Reward>();
    }

    public static class ViewAtkBossOneKeyResult extends MessageBase {
        @MessageField(name = "cost")
        public Integer allCount;

        @MessageField(name = "fatk")
        public Integer freeCount;

        @MessageField(name = "tad")
        public Boolean getAirDrop;

        @MessageField(name = "adr")
        public List<Reward> airDropRewards = new ArrayList<Reward>();

        @MessageField(name = "atk_b2_r")
        public List<Reward> atkBoss2Rewards = new ArrayList<Reward>();

        @MessageField(name = "atk_b1_r")
        public List<Reward> atkBoss1Rewards = new ArrayList<Reward>();

        @MessageField(name = "kil_b1_r")
        public List<Reward> killBoss1Rewards = new ArrayList<Reward>();
    }

    public static class ViewAtkBossRewardLog extends MessageBase {
        @MessageField(name = "t")
        public Integer type; // 1=atk boss1, 2=kill boss1, 3=atk boss2, 4=airdrop

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class ViewAtkBossAirdropLog extends MessageBase {
        @MessageField(name = "vus")
        public ViewUserSimple vus;
    }

    @MessageAction(action = RPCAction.atkBossQueryInfo)
    public static class AtkBossQueryInfoRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.atkBossQueryInfo)
    public static class AtkBossQueryInfoResponse extends ResponseMessage {
        @MessageField(name = "boss1mhp")
        public Integer boss1MaxHp;

        @MessageField(name = "u_auto_atk_l")
        public Integer unlockAutoAttackTimes;

        @MessageField(name = "air_cnvr_blt")
        public Integer conversionRatio;

        @MessageField(name = "fg_tip")
        public Boolean rwdTip;

        @MessageField(name = "cost_c")
        public Integer costPerAttack;

        @MessageField(name = "boss_r")
        public List<ViewAtkBossReward> bossRewardList = new ArrayList<ViewAtkBossReward>();

        @MessageField(name = "edr")
        public ViewAtkBossDailyReward dailyReward;

        @MessageField(name = "hgr")
        public Boolean isSellOut;

        @MessageField(name = "bid")
        public Integer bossId;

        @MessageField(name = "boss1hp")
        public Integer boss1LeftHp;

        @MessageField(name = "tac")
        public Integer totalAtkTimes;

        @MessageField(name = "air_s")
        public Integer airDropScore;

        @MessageField(name = "air_blt")
        public Integer airDropBulletCount;

        @MessageField(name = "lt")
        public Integer leftFreeTime;

        @MessageField(name = "ts")
        public Long personalScore;

        @MessageField(name = "myr")
        public Integer myRank;

        @MessageField(name = "okt")
        public Integer oneKeyTipCount;

        @MessageField(name = "okl")
        public Integer oneKeyUseLimit;

        @MessageField(name = "b_i")
        public String boxIcon;

        @MessageField(name = "rr")
        public List<ActivityRankReward> rankRewardList = new ArrayList<ActivityRankReward>();
    }

    @MessageAction(action = RPCAction.atkBossAttack)
    public static class AtkBossAttackRequest extends RequestMessage {
        @MessageField(name = "c")
        public Integer count;
    }

    @MessageAction(action = RPCAction.atkBossAttack)
    public static class AtkBossAttackResponse extends ResponseMessage {
        @MessageField(name = "rsl")
        public List<ViewAtkBossAttackResult> results = new ArrayList<ViewAtkBossAttackResult>();

        @MessageField(name = "tac")
        public Integer totalAtkTimes;

        @MessageField(name = "myr")
        public Integer myRank;
    }

    @MessageAction(action = RPCAction.atkBossTakeEverydayReward)
    public static class AtkBossTakeEverydayRewardRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.atkBossTakeEverydayReward)
    public static class AtkBossTakeEverydayRewardResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "edr")
        public ViewAtkBossDailyReward dailyReward;
    }

    @MessageAction(action = RPCAction.atkBossQueryRank)
    public static class AtkBossQueryRankRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.atkBossQueryRank)
    public static class AtkBossQueryRankResponse extends ResponseMessage {
        @MessageField(name = "rms")
        public Integer rankMinScore;

        @MessageField(name = "ranks")
        public List<ViewUserSimple> ranks = new ArrayList<ViewUserSimple>();

        @MessageField(name = "myr")
        public ViewUserSimple myRank;
    }

    @MessageAction(action = RPCAction.atkBossQueryAirdropLog)
    public static class AtkBossQueryAirdropLogRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.atkBossQueryAirdropLog)
    public static class AtkBossQueryAirdropLogResponse extends ResponseMessage {
        @MessageField(name = "ad_log")
        public List<ViewAtkBossAirdropLog> airdropLogs = new ArrayList<ViewAtkBossAirdropLog>();
    }

    @MessageAction(action = RPCAction.atkBossQueryRewardLog)
    public static class AtkBossQueryRewardLogRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.atkBossQueryRewardLog)
    public static class AtkBossQueryRewardLogResponse extends ResponseMessage {
        @MessageField(name = "logs")
        public List<ViewAtkBossRewardLog> logs = new ArrayList<ViewAtkBossRewardLog>();
    }

    @MessageAction(action = RPCAction.atkBossPaymentGift)
    public static class AtkBossPaymentGiftRequest extends RequestMessage {
        @MessageField(name = "id")
        public Integer giftId;
    }

    @MessageAction(action = RPCAction.atkBossPaymentGift)
    public static class AtkBossPaymentGiftResponse extends ResponseMessage {
        @MessageField(name = "gr")
        public ViewAtkBossDiscountGift gift;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    @MessageAction(action = RPCAction.atkBossQueryGift)
    public static class AtkBossQueryGiftRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.atkBossQueryGift)
    public static class AtkBossQueryGiftResponse extends ResponseMessage {
        @MessageField(name = "gift_l")
        public List<ViewAtkBossDiscountGift> giftList = new ArrayList<ViewAtkBossDiscountGift>();
    }

    @MessageAction(action = RPCAction.atkBossOneKey)
    public static class AtkBossOneKeyRequest extends RequestMessage {
        @MessageField(name = "c")
        public Integer count;
    }

    @MessageAction(action = RPCAction.atkBossOneKey)
    public static class AtkBossOneKeyResponse extends ResponseMessage {
        @MessageField(name = "edr")
        public ViewAtkBossDailyReward dailyReward;

        @MessageField(name = "myr")
        public Integer myRank;

        @MessageField(name = "tac")
        public Integer totalAtkTimes;

        @MessageField(name = "ts")
        public Long personalScore;

        @MessageField(name = "fr")
        public ViewAtkBossAttackResult finalResult;

        @MessageField(name = "rl")
        public List<Reward> latestRewards = new ArrayList<Reward>();

        @MessageField(name = "okrsl")
        public ViewAtkBossOneKeyResult oneKeyResult;
    }
}
