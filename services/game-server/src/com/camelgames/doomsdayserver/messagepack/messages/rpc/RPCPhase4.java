package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 Phase 4 MessagePack Config, View & RPC DTO Definitions (15 NEW RPC actions).
 *
 * All wire field names verified verbatim against official-apk/extracted/lua/:
 *   1.  61559  CollectHeroPackageReward       ({i}) -> {s_r}
 *   2.  71033  WorldBossMilestoneReward       ({t, s}) -> {miles}
 *   3.  72306  GVGRankInfo                    ({a_t}) -> {ranks}
 *   4.  73033  SyncDungeonExplorerLayerData   ({d}) -> {ok, synced}
 *   5.  91024  UseParamountSkill              ({server_id}) -> {pi}
 *   6.  100067 ConfirmAgeVerify               ({}) -> {ok}
 *   7.  730202 QueryCommonActivityPocketPanel ({}) -> {items}
 *   8.  730203 QueryHotActivityPocketPanel    ({}) -> {items}
 *   9.  800026 AWQueryRule                    ({}) -> {ss, ms}
 *   10. 840009 RewardDiligenceOneKey          ({}) -> {cu_val, gr, r, step}
 *   11. 860251 DecorateChrisTreeItemLog       ({act_id}) -> {i_l}
 *   12. 892506 ThirdAnniversaryShowAnimation  ({aid}) -> {ok}
 *   13. 920021 GroupPurchasingIndividualPopup ({}) -> {i_p}
 *   14. 971154 ADWarCrossJoinInternal         ({x, y, server_id, um}) -> {x, y, server_id, joined}
 *   15. 972001 PowerReminderTime              ({}) -> {pwr_rt}
 */
public class RPCPhase4 {

    // =========================================================================
    // Shared Static Conf & View DTOs (ViewUser / ActivityExhibitionItem / Conf)
    // =========================================================================

    /**
     * Parsed by official Lua: ui/activity/worldbossrankconfig.txt
     * Conf wire keys: wrd_bs_q_m_c (Queen), wrd_bs_i_m_c (IronFist)
     */
    public static class ConfWorldBossMilestone extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "t")
        public Long targetDamage;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    /**
     * Parsed by official Lua:
     *   - ui/activity/fullpanel_activityworldboss.txt:114 (v.id, v.s)
     *   - ui/activity/dd_mb_wordboss_damagerank.txt:48-56 (v.id, v.s)
     * status: 0=cannot claim, 1=can claim, 2=claimed
     */
    public static class ViewWorldBossMilestone extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "s")
        public Integer status;
    }

    /**
     * Parsed by official Lua:
     *   - data/servergen/activityreminderdata.txt ({ id = activityId, txt = reminderText })
     *   - data/datamanager.txt:2430 (changes.a_rem)
     */
    public static class ViewActivityReminder extends MessageBase {
        @MessageField(name = "id")
        public Long id;

        @MessageField(name = "txt")
        public String txt;
    }

    /**
     * Parsed by official Lua:
     *   - data/activitydatas.txt:463-477 (ActivityExhibitionItem.n_cpp)
     */
    public static class ViewCommonWindowPop extends MessageBase {
        @MessageField(name = "n_num")
        public Integer num;

        @MessageField(name = "n_lvl")
        public Integer level;

        @MessageField(name = "n_res")
        public String res;

        @MessageField(name = "n_jump")
        public Integer jump;

        @MessageField(name = "n_gid")
        public Integer gid;

        @MessageField(name = "n_icon")
        public String icon;

        @MessageField(name = "n_show_txt")
        public String showText;

        @MessageField(name = "n_theme")
        public Integer theme;

        @MessageField(name = "n_type")
        public Integer resType;

        @MessageField(name = "n_pop_cnt")
        public Integer todayPopCount;
    }

    /**
     * Parsed by official Lua:
     *   - activity_entryhub/ui/dd_fp_activityentryhub.txt:32 (act_type/aid/et/icon/id/st/weight)
     *   - ui/mainuiright/buttonright_hotactivity.txt:82
     *   - ui/mainuiright/buttonright_activitycenter.txt:82
     */
    public static class ViewActivityPocketItem extends MessageBase {
        @MessageField(name = "act_type")
        public Integer actType;

        @MessageField(name = "aid")
        public Long activityId;

        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "icon")
        public String icon;

        @MessageField(name = "st")
        public Long startTime;

        @MessageField(name = "et")
        public Long endTime;

        @MessageField(name = "weight")
        public Integer weight;
    }

    /**
     * Parsed by official Lua:
     *   - data/activitydatas.txt:123-127 (ActivityExhibitionItem.c_h_n_p)
     *   - ui/activity/adjutantevolution/dd_mb_herotopup.txt:4-9,79 ({i, s, r, p_g})
     */
    public static class ViewHeroPackItem extends MessageBase {
        @MessageField(name = "i")
        public Integer index;

        @MessageField(name = "s")
        public Integer status; // 1=unclaimed/unsold, 2=claimed/sold

        @MessageField(name = "r")
        public List<Reward> rewards;

        @MessageField(name = "p_g")
        public Integer payGid;
    }

    /**
     * Parsed by official Lua:
     *   - configs/paymentconfigs.txt:2187-2211 (BuLangPackPayment:FromMp)
     *   - data/datamanager.txt:765,1532,2208 (v_c_h_n_p)
     */
    public static class ViewDrBuLangPackPayment extends MessageBase {
        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "pr")
        public Float price;

        @MessageField(name = "aoz_coin_p")
        public Integer aozCoinPrice;

        @MessageField(name = "p_ch")
        public Integer paymentChannel;

        @MessageField(name = "pid")
        public String productId;

        @MessageField(name = "l_co")
        public Integer leftCount;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    /**
     * Unified Honor Rank entry compatible with UserInfoData, ViewAlliance, and WorldServer rank entries
     * consumed by ui/rankboard/honortypeitem.txt, dd_fp_dg_mainrank.txt, dd_fp_wd_mainrank.txt.
     */
    public static class ViewHonorRankEntry extends MessageBase {
        @MessageField(name = "id")
        public Long id;

        @MessageField(name = "server_id")
        public Integer serverId;

        @MessageField(name = "cri")
        public Integer commonRankIndex;

        @MessageField(name = "crs")
        public Long commonRankScore;

        // UserInfoData wire fields
        @MessageField(name = "nick")
        public String nickName;

        @MessageField(name = "lvl")
        public Integer level;

        @MessageField(name = "ct_lvl")
        public Integer cityLevel;

        @MessageField(name = "power")
        public Long power;

        @MessageField(name = "icon")
        public Long icon;

        @MessageField(name = "aid")
        public Long allianceId;

        @MessageField(name = "afn")
        public String allianceFullName;

        @MessageField(name = "asn")
        public String allianceShortName;

        @MessageField(name = "v_lv")
        public Integer vip;

        // ViewAlliance wire fields
        @MessageField(name = "name")
        public String name;

        @MessageField(name = "s_name")
        public String shortName;

        @MessageField(name = "flag")
        public String flag;

        @MessageField(name = "f_ib")
        public String flagIconBox;

        @MessageField(name = "sw_ladder_xp")
        public Integer swLadderXp;

        // World/Server wire fields (2006 / 2007 / 2008 / 2012)
        @MessageField(name = "s_id")
        public Integer worldServerId;

        @MessageField(name = "s_f")
        public Integer worldServerFlag;

        @MessageField(name = "kd_n")
        public String kingdomName;

        @MessageField(name = "f_i")
        public Integer flagId;
    }

    /**
     * Parsed by ui/rankboard/honortypeitem.txt, dd_fp_dg_mainrank.txt, dd_fp_wd_mainrank.txt
     */
    public static class ViewGVGRankInfo extends MessageBase {
        @MessageField(name = "l_r")
        public List<ViewHonorRankEntry> list1 = new ArrayList<ViewHonorRankEntry>();

        @MessageField(name = "l_r2")
        public List<ViewHonorRankEntry> list2 = new ArrayList<ViewHonorRankEntry>();

        @MessageField(name = "l_r3")
        public List<ViewHonorRankEntry> list3 = new ArrayList<ViewHonorRankEntry>();

        @MessageField(name = "l_r4")
        public List<ViewHonorRankEntry> list4 = new ArrayList<ViewHonorRankEntry>();

        @MessageField(name = "r")
        public ViewHonorRankEntry self1;

        @MessageField(name = "r2")
        public ViewHonorRankEntry self2;

        @MessageField(name = "r3")
        public ViewHonorRankEntry self3;

        @MessageField(name = "r4")
        public ViewHonorRankEntry self4;
    }

    // =========================================================================
    // 1. CollectHeroPackageReward (61559)
    // =========================================================================

    @MessageAction(action = RPCAction.collectHeroPackageReward)
    public static class CollectHeroPackageRewardRequest extends RequestMessage {
        @MessageField(name = "i")
        public Integer index;
    }

    @MessageAction(action = RPCAction.collectHeroPackageReward)
    public static class CollectHeroPackageRewardResponse extends ResponseMessage {
        @MessageField(name = "s_r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    // =========================================================================
    // 2. WorldBossMilestoneReward (71033)
    // =========================================================================

    @MessageAction(action = RPCAction.worldBossMilestoneReward)
    public static class WorldBossMilestoneRewardRequest extends RequestMessage {
        @MessageField(name = "t")
        public Integer activityType;

        @MessageField(name = "s")
        public Integer score;
    }

    @MessageAction(action = RPCAction.worldBossMilestoneReward)
    public static class WorldBossMilestoneRewardResponse extends ResponseMessage {
        @MessageField(name = "miles")
        public List<ViewWorldBossMilestone> miles = new ArrayList<ViewWorldBossMilestone>();
    }

    // =========================================================================
    // 3. GVGRankInfo (72306)
    // =========================================================================

    @MessageAction(action = RPCAction.gvgRankInfo)
    public static class GVGRankInfoRequest extends RequestMessage {
        @MessageField(name = "a_t")
        public Integer actType;
    }

    @MessageAction(action = RPCAction.gvgRankInfo)
    public static class GVGRankInfoResponse extends ResponseMessage {
        @MessageField(name = "ranks")
        public ViewGVGRankInfo ranks;
    }

    // =========================================================================
    // 4. SyncDungeonExplorerLayerData (73033)
    // =========================================================================

    @MessageAction(action = RPCAction.syncDungeonExplorerLayerData)
    public static class SyncDungeonExplorerLayerDataRequest extends RequestMessage {
        @MessageField(name = "d")
        public List<Integer> data;
    }

    @MessageAction(action = RPCAction.syncDungeonExplorerLayerData)
    public static class SyncDungeonExplorerLayerDataResponse extends ResponseMessage {
        @MessageField(name = "ok")
        public Boolean ok;

        @MessageField(name = "synced")
        public Integer synced;
    }

    // =========================================================================
    // 5. UseParamountSkill (91024)
    // =========================================================================

    @MessageAction(action = RPCAction.useParamountSkill)
    public static class UseParamountSkillRequest extends RequestMessage {
        @MessageField(name = "server_id")
        public Integer serverId;
    }

    @MessageAction(action = RPCAction.useParamountSkill)
    public static class UseParamountSkillResponse extends ResponseMessage {
        @MessageField(name = "pi")
        public RPCPhase2.ViewParamountInfo paramountInfo;
    }

    // =========================================================================
    // 6. ConfirmAgeVerify (100067)
    // =========================================================================

    @MessageAction(action = RPCAction.confirmAgeVerify)
    public static class ConfirmAgeVerifyRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.confirmAgeVerify)
    public static class ConfirmAgeVerifyResponse extends ResponseMessage {
        @MessageField(name = "ok")
        public Boolean ok;
    }

    // =========================================================================
    // 7. QueryCommonActivityPocketPanel (730202) — HotActivity (3101)
    // =========================================================================

    @MessageAction(action = RPCAction.queryCommonActivityPocketPanel)
    public static class QueryCommonActivityPocketPanelRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.queryCommonActivityPocketPanel)
    public static class QueryCommonActivityPocketPanelResponse extends ResponseMessage {
        @MessageField(name = "items")
        public List<ViewActivityPocketItem> items = new ArrayList<ViewActivityPocketItem>();
    }

    // =========================================================================
    // 8. QueryHotActivityPocketPanel (730203) — ActivityCenter (3102)
    // =========================================================================

    @MessageAction(action = RPCAction.queryHotActivityPocketPanel)
    public static class QueryHotActivityPocketPanelRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.queryHotActivityPocketPanel)
    public static class QueryHotActivityPocketPanelResponse extends ResponseMessage {
        @MessageField(name = "items")
        public List<ViewActivityPocketItem> items = new ArrayList<ViewActivityPocketItem>();
    }

    // =========================================================================
    // 9. AWQueryRule (800026)
    // =========================================================================

    @MessageAction(action = RPCAction.awQueryRule)
    public static class AWQueryRuleRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.awQueryRule)
    public static class AWQueryRuleResponse extends ResponseMessage {
        @MessageField(name = "ss")
        public List<Integer> soldierScore = new ArrayList<Integer>();

        @MessageField(name = "ms")
        public List<Integer> monsterScore = new ArrayList<Integer>();
    }

    // =========================================================================
    // 10. RewardDiligenceOneKey (840009)
    // =========================================================================

    @MessageAction(action = RPCAction.rewardDiligenceOneKey)
    public static class RewardDiligenceOneKeyRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.rewardDiligenceOneKey)
    public static class RewardDiligenceOneKeyResponse extends ResponseMessage {
        @MessageField(name = "cu_val")
        public Integer currentValue;

        @MessageField(name = "gr")
        public List<Reward> godRewards = new ArrayList<Reward>();

        @MessageField(name = "r")
        public Reward zcoinReward;

        @MessageField(name = "step")
        public List<Integer> stepStatus = new ArrayList<Integer>();
    }

    // =========================================================================
    // 11. DecorateChrisTreeItemLog (860251)
    // =========================================================================

    @MessageAction(action = RPCAction.decorateChrisTreeItemLog)
    public static class DecorateChrisTreeItemLogRequest extends RequestMessage {
        @MessageField(name = "act_id")
        public Long activityId;
    }

    @MessageAction(action = RPCAction.decorateChrisTreeItemLog)
    public static class DecorateChrisTreeItemLogResponse extends ResponseMessage {
        @MessageField(name = "i_l")
        public Map<Integer, List<Reward>> itemLogs = new LinkedHashMap<Integer, List<Reward>>();
    }

    // =========================================================================
    // 12. ThirdAnniversaryShowAnimation (892506)
    // =========================================================================

    @MessageAction(action = RPCAction.thirdAnniversaryShowAnimation)
    public static class ThirdAnniversaryShowAnimationRequest extends RequestMessage {
        @MessageField(name = "aid")
        public Long activityId;
    }

    @MessageAction(action = RPCAction.thirdAnniversaryShowAnimation)
    public static class ThirdAnniversaryShowAnimationResponse extends ResponseMessage {
        @MessageField(name = "ok")
        public Boolean ok;
    }

    // =========================================================================
    // 13. GroupPurchasingIndividualPopup (920021)
    // =========================================================================

    @MessageAction(action = RPCAction.groupPurchasingIndividualPopup)
    public static class GroupPurchasingIndividualPopupRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.groupPurchasingIndividualPopup)
    public static class GroupPurchasingIndividualPopupResponse extends ResponseMessage {
        @MessageField(name = "i_p")
        public Boolean isPersonShowed;
    }

    // =========================================================================
    // 14. ADWarCrossJoinInternal (971154)
    // =========================================================================

    @MessageAction(action = RPCAction.adWarCrossJoinInternal)
    public static class ADWarCrossJoinInternalRequest extends RequestMessage {
        @MessageField(name = "x")
        public Integer x;

        @MessageField(name = "y")
        public Integer y;

        @MessageField(name = "server_id")
        public Integer serverId;

        @MessageField(name = "um")
        public Boolean useMojo;
    }

    @MessageAction(action = RPCAction.adWarCrossJoinInternal)
    public static class ADWarCrossJoinInternalResponse extends ResponseMessage {
        @MessageField(name = "x")
        public Integer x;

        @MessageField(name = "y")
        public Integer y;

        @MessageField(name = "server_id")
        public Integer serverId;

        @MessageField(name = "joined")
        public Boolean joined;
    }

    // =========================================================================
    // 15. PowerReminderTime (972001)
    // =========================================================================

    @MessageAction(action = RPCAction.powerReminderTime)
    public static class PowerReminderTimeRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.powerReminderTime)
    public static class PowerReminderTimeResponse extends ResponseMessage {
        @MessageField(name = "pwr_rt")
        public Long powerReminderTime;
    }
}
