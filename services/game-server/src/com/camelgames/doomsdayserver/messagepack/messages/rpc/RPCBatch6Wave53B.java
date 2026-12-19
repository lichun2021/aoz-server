package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRankUserInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 Phase 5 Wave 5.3B MessagePack DTOs, Official RPC Definitions (all 61 MatchWar actions: 930500-930570)
 * & Static Conf DTO (`ConfMatchWar` -> `Conf.java` field `mw_conf`).
 *
 * Verified verbatim against official-apk/extracted/lua/:
 *   - network/serverapi.txt (all 61 MW actions 930500-930570)
 *   - network/commonresponse.txt (MWSyncMapData, MWUpdateUserData, MWSyncTerriScore, MWBattleChannelChat,
 *       MWChatPush, MWPulseTurretAttack, MWAutoMarchSync, MWEmojiPush, MWEnd, MWPvp*)
 *   - configs/configsmanager.txt (data.mw_conf & data.mw_conf.item)
 *   - battleengine/configs/matchwaritemconfigs.txt
 *   - matchwar/config/mw_config.txt, mw_constantconf.txt, mw_emojiconfigs.txt, mw_mapconfs.txt,
 *       mw_neutralconf.txt, mw_rewardconfs.txt
 *   - matchwar/data/mw_data.txt, mw_bpdata.txt, mw_itemdata.txt, mw_mapdata.txt, mw_pvpdata.txt,
 *       mw_troopdata.txt, mw_userdata.txt
 *   - matchwar/mw_global.txt, mw_manager.txt, mw_mapbuilder.txt, mw_battlemanager.txt, unit/mw_building.txt
 *   - matchwar/ui/*.txt (MainUI, BattleMainUI, BattlePass, BpGetScore, BpPayScore, Shop, CoinRecharge,
 *       RankReward, Ranking, PersonalRank, ScoreRank, BattleRecord, Settlement, Evaluation, DefendTroop,
 *       ArmyStartOff, ArmyInfo, TroopManage, NodeSpy, NodeCommand, UseItem, CircleUI, CircleEmojiUI,
 *       MapBuildBase, ChatUI, StateOpen, StateNotOpen, FindPlayer, SearchInput, InviteList, AutoMarch, Rules)
 */
public class RPCBatch6Wave53B {

    // ==================== All 61 MatchWar Action IDs (930500 - 930570) ====================
    public static final int ACTION_MW_SYNC_MAP_DATA = 930500;
    public static final int ACTION_MW_JOIN = 930501;
    public static final int ACTION_MW_MOVE_TROOP = 930502;
    public static final int ACTION_MW_SPY = 930503;
    public static final int ACTION_MW_INSPIRE = 930504;
    public static final int ACTION_MW_USE_ITEM = 930505;
    public static final int ACTION_MW_HEAL_HOSPITAL = 930507;
    public static final int ACTION_MW_HOSPITAL_HARVEST = 930508;
    public static final int ACTION_MW_SPEED_UP_HOSPITAL = 930509;
    public static final int ACTION_MW_QUERY_USER_STAR_RANK = 930510;
    public static final int ACTION_MW_QUERY_USER_RANK = 930511;
    public static final int ACTION_MW_REWARD_STAGE = 930512;
    public static final int ACTION_MW_LEAVE = 930513;
    public static final int ACTION_MW_ENTER = 930514;
    public static final int ACTION_MW_GET_DEFENCE_INFO = 930515;
    public static final int ACTION_MW_SYNC_BATTLE_FIELD = 930516;
    public static final int ACTION_MW_SYNC_BATTLE_TECHS = 930517;
    public static final int ACTION_MW_SET_TROOP = 930518;
    public static final int ACTION_MW_QUIT = 930519;
    public static final int ACTION_MW_BACK_HOME = 930520;
    public static final int ACTION_MW_PVP_ENTER_QUEUE = 930521;
    public static final int ACTION_MW_PVP_LEAVE_QUEUE = 930522;
    public static final int ACTION_MW_PVP_QUERY_STATUS = 930523;
    public static final int ACTION_MW_PVP_CREATE_TEAM = 930524;
    public static final int ACTION_MW_PVP_DISBAND_TEAM = 930525;
    public static final int ACTION_MW_PVP_INVITE_MEMBER = 930526;
    public static final int ACTION_MW_PVP_KICK_MEMBER = 930527;
    public static final int ACTION_MW_PVP_LEAVE_TEAM = 930528;
    public static final int ACTION_MW_PVP_CANCEL_MATCH = 930530;
    public static final int ACTION_MW_PVP_SEARCH_PLAYERS = 930531;
    public static final int ACTION_MW_QUERY_INFO = 930533;
    public static final int ACTION_MW_QUERY_BP = 930534;
    public static final int ACTION_MW_BP_REWARD = 930535;
    public static final int ACTION_MW_QUERY_SHOP = 930538;
    public static final int ACTION_MW_ITEM_BUY = 930539;
    public static final int ACTION_MW_QUERY_PAYMENT_MILESTONE = 930540;
    public static final int ACTION_MW_PAYMENT_MILESTONE_REWARD = 930541;
    public static final int ACTION_MW_PULSE_TURRET_ATTACK = 930542;
    public static final int ACTION_MW_QUERY_SEASON_REWARD = 930543;
    public static final int ACTION_MW_SEASON_REWARD = 930544;
    public static final int ACTION_MW_PVP_ACCEPT_INVITE = 930545;
    public static final int ACTION_MW_PVP_REJECT_INVITE = 930546;
    public static final int ACTION_MW_PVP_QUERY_INVITE_HISTORY = 930547;
    public static final int ACTION_MW_QUERY_TASK = 930548;
    public static final int ACTION_MW_TASK_REWARD = 930549;
    public static final int ACTION_MW_UPDATE_USER_DATA = 930550;
    public static final int ACTION_MW_PRE_SET_TROOP = 930551;
    public static final int ACTION_MW_BUY_BP_SCORE = 930552;
    public static final int ACTION_MW_PVP_MATCH_SUCCESS = 930553;
    public static final int ACTION_MW_QUERY_PVP_RECORDS = 930554;
    public static final int ACTION_MW_QUERY_PVP_RANK = 930555;
    public static final int ACTION_MW_END = 930556;
    public static final int ACTION_MW_PVP_PRE_SEARCH_PLAYERS = 930557;
    public static final int ACTION_MW_SYNC_TERRI_SCORE = 930559;
    public static final int ACTION_MW_BATTLE_CHANNEL_CHAT = 930561;
    public static final int ACTION_MW_CHAT = 930562;
    public static final int ACTION_MW_CHAT_PUSH = 930564;
    public static final int ACTION_MW_TRANSLATE_CHAT = 930565;
    public static final int ACTION_MW_CANCEL_AUTO_MARCH = 930566;
    public static final int ACTION_MW_AUTO_MARCH_SYNC = 930567;
    public static final int ACTION_MW_EMOJI = 930569;
    public static final int ACTION_MW_EMOJI_PUSH = 930570;

    // =========================================================================
    // Shared View DTOs
    // =========================================================================

    public static class ViewMWScheduleSlot extends MessageBase {
        @MessageField(name = "s")
        public Integer stage; // 0=preview, 1=open/match, 2=display/ended

        @MessageField(name = "st")
        public Long startTime; // seconds

        @MessageField(name = "et")
        public Long endTime; // seconds
    }

    public static class ViewMWSchedule extends MessageBase {
        @MessageField(name = "round")
        public Integer round;

        @MessageField(name = "season")
        public Integer season;

        @MessageField(name = "item")
        public List<ViewMWScheduleSlot> items = new ArrayList<ViewMWScheduleSlot>();

        @MessageField(name = "match_t")
        public List<ViewMWScheduleSlot> matchTimes = new ArrayList<ViewMWScheduleSlot>();
    }

    public static class ViewMWTeamMember extends MessageBase {
        @MessageField(name = "uid")
        public Long uid;

        @MessageField(name = "name")
        public String name;

        @MessageField(name = "sid")
        public Integer serverId;

        @MessageField(name = "power")
        public Integer power;

        @MessageField(name = "ps")
        public Integer powerScore;

        @MessageField(name = "leader")
        public Boolean isLeader;

        @MessageField(name = "asn")
        public String allianceShortName;

        @MessageField(name = "cus_icon")
        public Long customIcon;

        @MessageField(name = "icon")
        public Long icon;
    }

    public static class ViewMWPlayerPower extends MessageBase {
        @MessageField(name = "uid")
        public Long uid;

        @MessageField(name = "name")
        public String name;

        @MessageField(name = "sid")
        public Integer serverId;

        @MessageField(name = "lp")
        public Long heroPower;

        @MessageField(name = "tp")
        public Long titanPower;

        @MessageField(name = "fp")
        public Long fighterPower;

        @MessageField(name = "dp")
        public Long equipPower;

        @MessageField(name = "cp")
        public Long collectionPower;

        @MessageField(name = "wlc")
        public Double winLoseCoeff;

        @MessageField(name = "pws")
        public Integer powerScore;

        @MessageField(name = "icon")
        public Long icon;

        @MessageField(name = "cus_icon")
        public Long customIcon;

        @MessageField(name = "asn")
        public String allianceShortName;
    }

    public static class ViewMWInviteRecord extends MessageBase {
        @MessageField(name = "iid")
        public Long inviteId;

        @MessageField(name = "irid")
        public Long inviterId;

        @MessageField(name = "irname")
        public String inviterName;

        @MessageField(name = "irsc")
        public Integer inviterPower;

        @MessageField(name = "irsid")
        public Integer inviterServerId;

        @MessageField(name = "ct")
        public Long createTime; // milliseconds (Lua divides by 1000)

        @MessageField(name = "st")
        public Integer status; // 0=pending, 1=accepted, 2=rejected, 3=expired
    }

    public static class ViewMWStageReward extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "s_id")
        public Integer stageId;

        @MessageField(name = "p")
        public Integer point;

        @MessageField(name = "p2")
        public Integer point2;

        @MessageField(name = "s")
        public Integer state; // 0=not reached, 1=claimable, 2=claimed

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "sr")
        public List<Reward> shineRewards = new ArrayList<Reward>();

        @MessageField(name = "nt")
        public Boolean newTip;

        @MessageField(name = "stip")
        public Boolean shineTip;

        @MessageField(name = "un")
        public Integer locked; // 0=unlocked, 1=locked
    }

    public static class ViewMWCommonTask extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "prog")
        public Integer progress;

        @MessageField(name = "s")
        public Integer state; // 0=not reached, 1=claimable, 2=claimed

        @MessageField(name = "t")
        public Integer target;

        @MessageField(name = "ty")
        public Integer type;
    }

    public static class ViewMWCampWarGoal extends MessageBase {
        @MessageField(name = "i")
        public Integer index;

        @MessageField(name = "c")
        public Integer cur;

        @MessageField(name = "m")
        public Integer max;

        @MessageField(name = "s")
        public Integer status; // 0=not reached, 1=claimable, 2=claimed

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class ViewMWItem extends MessageBase {
        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "count")
        public Integer count;

        @MessageField(name = "buy_count")
        public Integer buyCount;

        @MessageField(name = "use_count")
        public Integer useCount;
    }

    public static class ViewMWPvpRecord extends MessageBase {
        @MessageField(name = "w_id")
        public Long warId;

        @MessageField(name = "s")
        public Integer scoreDelta;

        @MessageField(name = "t")
        public Long time; // seconds

        @MessageField(name = "win")
        public Integer win; // 1=win, 0=lose

        @MessageField(name = "amp")
        public Integer managePunish; // 0 or negative penalty
    }

    public static class ViewMWAward extends MessageBase {
        @MessageField(name = "a_t")
        public Integer awardType; // 1=MVP, 2=SVP, 3=Assault, 4=Guard, 5=ItemMaster

        @MessageField(name = "user")
        public ViewUserSimple user;

        @MessageField(name = "lxp")
        public Integer ladderXp;

        @MessageField(name = "tm")
        public Integer team; // 1 or 2
    }

    public static class ViewMWMapNode extends MessageBase {
        @MessageField(name = "id")
        public Long id;

        @MessageField(name = "lv")
        public Integer level;

        @MessageField(name = "alli")
        public Long alliance; // 1=blue camp, 2=red camp, 0=neutral

        @MessageField(name = "bid")
        public Long battleId;

        @MessageField(name = "ib")
        public Boolean inBattle;

        @MessageField(name = "aib")
        public Boolean allianceInBattle;

        @MessageField(name = "h_d")
        public Boolean hasDefend;

        @MessageField(name = "def")
        public Integer defenders;

        @MessageField(name = "a_c")
        public Integer attackMarchingCount;

        @MessageField(name = "d_c")
        public Integer defenceMarchingCount;

        @MessageField(name = "buff")
        public List<Integer> buffs = new ArrayList<Integer>(); // flat [gid, expireSec, ...]

        @MessageField(name = "s_t")
        public Long spyTime; // expire timestamp sec

        @MessageField(name = "b_s")
        public Integer bountyScore;

        @MessageField(name = "b_sc")
        public Integer baseScore;
    }

    public static class ViewMWMapMarchTroop extends MessageBase {
        @MessageField(name = "id")
        public Long id;

        @MessageField(name = "from")
        public Long from;

        @MessageField(name = "to")
        public Long to;

        @MessageField(name = "from_a")
        public Long fromAllianceId;

        @MessageField(name = "from_u")
        public Long fromUserId;

        @MessageField(name = "from_u_n")
        public String fromUserName;

        @MessageField(name = "to_a")
        public Long toAllianceId;

        @MessageField(name = "to_u")
        public Long toUserId;

        @MessageField(name = "m_t")
        public Integer marchingType;

        @MessageField(name = "tot")
        public Integer totalTime;

        @MessageField(name = "tl")
        public Integer timeleft;

        @MessageField(name = "power")
        public Integer power;

        @MessageField(name = "spup")
        public Integer isSpeedup;

        @MessageField(name = "wd")
        public Boolean withdraw;

        @MessageField(name = "item_gids")
        public List<Integer> itemGids = new ArrayList<Integer>();

        @MessageField(name = "f_a_l")
        public Integer fighterAdvanceLevel;

        @MessageField(name = "f_s_g")
        public Integer fighterSkinGid;

        @MessageField(name = "titan_a_i")
        public List<Integer> titanAdvanceInfo = new ArrayList<Integer>();
    }

    public static class ViewMWPulseAttack extends MessageBase {
        @MessageField(name = "from")
        public Long from;

        @MessageField(name = "to")
        public Long to;

        @MessageField(name = "dmg")
        public Integer damage;
    }

    public static class ViewMWMapData extends MessageBase {
        @MessageField(name = "id")
        public Integer serverId;

        @MessageField(name = "nid")
        public Long nodeId;

        @MessageField(name = "adtv")
        public Boolean additive;

        @MessageField(name = "nds")
        public List<ViewMWMapNode> nodes = new ArrayList<ViewMWMapNode>();

        @MessageField(name = "trps")
        public List<ViewMWMapMarchTroop> troops = new ArrayList<ViewMWMapMarchTroop>();

        @MessageField(name = "rm_trps")
        public List<Long> removedTroopIds = new ArrayList<Long>();

        @MessageField(name = "pulse_attacks")
        public List<ViewMWPulseAttack> pulseAttacks = new ArrayList<ViewMWPulseAttack>();
    }

    public static class ViewMWTitanState extends MessageBase {
        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "idle")
        public Boolean idle;

        @MessageField(name = "sta")
        public Integer stamina;

        @MessageField(name = "ty")
        public Integer type;
    }

    public static class ViewMWFighterState extends MessageBase {
        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "id")
        public Long id;

        @MessageField(name = "idle")
        public Boolean idle;
    }

    public static class ViewMWTroop extends MessageBase {
        @MessageField(name = "id")
        public Long id;

        @MessageField(name = "from")
        public Long from;

        @MessageField(name = "to")
        public Long to;

        @MessageField(name = "from_x")
        public Integer fromX;

        @MessageField(name = "from_y")
        public Integer fromY;

        @MessageField(name = "to_x")
        public Integer toX;

        @MessageField(name = "to_y")
        public Integer toY;

        @MessageField(name = "slds")
        public List<Integer> soldiers = new ArrayList<Integer>();

        @MessageField(name = "power")
        public Integer power;

        @MessageField(name = "mt")
        public Integer marchType;

        @MessageField(name = "sta")
        public Integer state; // 0=NoArmy, 1=InMarch, 2=InNode, 3=InBattle, 4=WaitEnd, 5=WaitAttack

        @MessageField(name = "tleft")
        public Integer timeleft;

        @MessageField(name = "t_t")
        public Integer totalTime;

        @MessageField(name = "st_t")
        public Integer stayTime;

        @MessageField(name = "f_id")
        public Long fighterId;

        @MessageField(name = "items")
        public List<Integer> items = new ArrayList<Integer>();

        @MessageField(name = "p_n")
        public List<Long> pathNodes = new ArrayList<Long>();

        @MessageField(name = "wdr")
        public Boolean withdraw;

        @MessageField(name = "tn_gid")
        public Integer targetNodeGid;

        @MessageField(name = "l_id")
        public Long leaderTroopId;

        @MessageField(name = "n_s")
        public Integer nodeSize;

        @MessageField(name = "scn")
        public Integer scene;

        @MessageField(name = "res")
        public List<Integer> resource = new ArrayList<Integer>();

        @MessageField(name = "bl")
        public Integer blackLand;

        @MessageField(name = "akmi")
        public Integer automaticKillMonsterIndex;

        @MessageField(name = "spup")
        public Integer isSpeedup;

        @MessageField(name = "fusr")
        public ViewUserSimple fromUser;

        @MessageField(name = "tusr")
        public ViewUserSimple toUser;
    }

    public static class ViewMWNpcTroop extends MessageBase {
        @MessageField(name = "id")
        public Long id;

        @MessageField(name = "name")
        public String name;

        @MessageField(name = "icon")
        public Integer icon;

        @MessageField(name = "slds")
        public List<Integer> soldiers = new ArrayList<Integer>();

        @MessageField(name = "eff")
        public List<Integer> effect = new ArrayList<Integer>();

        @MessageField(name = "t_g")
        public List<Integer> titanGid = new ArrayList<Integer>();

        @MessageField(name = "w_g")
        public Integer warplaneGid;
    }

    public static class ViewMWUserData extends MessageBase {
        @MessageField(name = "all_army")
        public List<Integer> allArmy = new ArrayList<Integer>();

        @MessageField(name = "army")
        public List<Integer> army = new ArrayList<Integer>();

        @MessageField(name = "wd")
        public List<Integer> wounded = new ArrayList<Integer>();

        @MessageField(name = "trm")
        public List<Integer> treatment = new ArrayList<Integer>();

        @MessageField(name = "tr_t")
        public Integer treatmentTime;

        @MessageField(name = "ins_a_tl")
        public Integer inspireAddTroopLimit;

        @MessageField(name = "ins_c")
        public Integer inspireCount;

        @MessageField(name = "u_rank_idx")
        public Integer rankIndex;

        @MessageField(name = "u_stage_r_tip")
        public Boolean stageRewardTip;

        @MessageField(name = "u_stage_r_f")
        public Boolean stageRewardFinished;

        @MessageField(name = "rbp")
        public Integer backHomeCostMojo;

        @MessageField(name = "t_st")
        public List<ViewMWTitanState> titanStates = new ArrayList<ViewMWTitanState>();

        @MessageField(name = "f_st")
        public List<ViewMWFighterState> fighterStates = new ArrayList<ViewMWFighterState>();

        @MessageField(name = "tr")
        public ViewMWTroop myTroop;
    }

    public static class ViewMWChatSender extends MessageBase {
        @MessageField(name = "id")
        public Long id;

        @MessageField(name = "nick")
        public String nick;

        @MessageField(name = "server_id")
        public Integer serverId;

        @MessageField(name = "icon")
        public Long icon;

        @MessageField(name = "cus_icon")
        public Long customIcon;

        @MessageField(name = "i_b")
        public Integer iconBox;

        @MessageField(name = "i_b_l")
        public Integer iconBoxLevel;

        @MessageField(name = "a_r")
        public Integer allianceRank;

        @MessageField(name = "lang")
        public Integer language;
    }

    public static class ViewMWChat extends MessageBase {
        @MessageField(name = "id")
        public Long id;

        @MessageField(name = "mt")
        public Integer msgType; // 0=player, 1=system

        @MessageField(name = "ct")
        public Integer chatType;

        @MessageField(name = "scope")
        public Integer scope; // 0=team, 1=world

        @MessageField(name = "team_id")
        public Integer teamId;

        @MessageField(name = "at_uid")
        public Long atUid;

        @MessageField(name = "gif")
        public Integer gif;

        @MessageField(name = "t")
        public Long time; // seconds

        @MessageField(name = "om")
        public String originalMessage;

        @MessageField(name = "m")
        public String translatedMessage;

        @MessageField(name = "cmd")
        public Integer commandType;

        @MessageField(name = "s1")
        public String s1;

        @MessageField(name = "s2")
        public String s2;

        @MessageField(name = "s3")
        public String s3;

        @MessageField(name = "s4")
        public String s4;

        @MessageField(name = "v_s")
        public ViewMWChatSender sender;
    }

    // =========================================================================
    // 61 MatchWar RPC Request & Response Classes (930500 - 930570)
    // =========================================================================

    // 1. mWSyncMapData (930500)
    @MessageAction(action = RPCAction.mWSyncMapData)
    public static class MWSyncMapDataRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWSyncMapData)
    public static class MWSyncMapDataResponse extends ResponseMessage {
        @MessageField(name = "mapData")
        public ViewMWMapData mapData;

        @MessageField(name = "u_d")
        public ViewMWUserData userData;
    }

    // 2. mWJoin (930501)
    @MessageAction(action = RPCAction.mWJoin)
    public static class MWJoinRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWJoin)
    public static class MWJoinResponse extends ResponseMessage {
        @MessageField(name = "s_t")
        public Long startTime; // ms

        @MessageField(name = "e_t")
        public Long endTime; // ms

        @MessageField(name = "cw_alli_nid")
        public Long alliNodeId;

        @MessageField(name = "user_data")
        public ViewMWUserData userData;

        @MessageField(name = "u_top3")
        public List<ViewUserSimple> userTop3 = new ArrayList<ViewUserSimple>();

        @MessageField(name = "cmd_uids")
        public List<Long> commandUserIds = new ArrayList<Long>();

        @MessageField(name = "cmd_names")
        public List<String> commandNames = new ArrayList<String>();

        @MessageField(name = "allis")
        public List<ViewAlliance> alliances = new ArrayList<ViewAlliance>();

        @MessageField(name = "v_alli")
        public List<ViewAlliance> allianceScores = new ArrayList<ViewAlliance>();

        @MessageField(name = "auto")
        public Boolean autoMarching;

        @MessageField(name = "enter_t")
        public Long autoMarchEnterTime; // ms

        @MessageField(name = "total")
        public Long autoMarchTotalTime; // ms

        @MessageField(name = "emoji")
        public List<Integer> unlockedEmojis = new ArrayList<Integer>();
    }

    // 3. mWMoveTroop (930502)
    @MessageAction(action = RPCAction.mWMoveTroop)
    public static class MWMoveTroopRequest extends RequestMessage {
        @MessageField(name = "to_node")
        public Long toNodeId;
    }

    @MessageAction(action = RPCAction.mWMoveTroop)
    public static class MWMoveTroopResponse extends ResponseMessage {
        @MessageField(name = "mapData")
        public ViewMWMapData mapData;

        @MessageField(name = "u_d")
        public ViewMWUserData userData;
    }

    // 4. mWSpy (930503)
    @MessageAction(action = RPCAction.mWSpy)
    public static class MWSpyRequest extends RequestMessage {
        @MessageField(name = "n")
        public Long nodeId;
    }

    @MessageAction(action = RPCAction.mWSpy)
    public static class MWSpyResponse extends ResponseMessage {
        @MessageField(name = "node")
        public ViewMWMapNode node;
    }

    // 5. mWUseItem (930505)
    @MessageAction(action = RPCAction.mWUseItem)
    public static class MWUseItemRequest extends RequestMessage {
        @MessageField(name = "um")
        public Boolean useMojo;

        @MessageField(name = "g")
        public Integer gid;

        @MessageField(name = "l")
        public Integer level;

        @MessageField(name = "c")
        public Integer count;

        @MessageField(name = "e")
        public String extData;

        @MessageField(name = "t_nid")
        public Long targetNodeId;

        @MessageField(name = "tid")
        public Long troopId;
    }

    @MessageAction(action = RPCAction.mWUseItem)
    public static class MWUseItemResponse extends ResponseMessage {
        @MessageField(name = "user_data")
        public ViewMWUserData userData;

        @MessageField(name = "mapData")
        public ViewMWMapData mapData;

        @MessageField(name = "mw_item")
        public List<ViewMWItem> items = new ArrayList<ViewMWItem>();
    }

    // 6. mWHealHospital (930507)
    @MessageAction(action = RPCAction.mWHealHospital)
    public static class MWHealHospitalRequest extends RequestMessage {
        @MessageField(name = "soldiers")
        public List<Integer> soldiers = new ArrayList<Integer>();

        @MessageField(name = "directComplete")
        public Boolean directComplete;

        @MessageField(name = "useMojo")
        public Boolean useMojo;
    }

    @MessageAction(action = RPCAction.mWHealHospital)
    public static class MWHealHospitalResponse extends ResponseMessage {
        @MessageField(name = "rtsut")
        public Integer speedUpTime;

        @MessageField(name = "rths")
        public List<Integer> healedSoldiers = new ArrayList<Integer>();

        @MessageField(name = "user_data")
        public ViewMWUserData userData;
    }

    // 7. mWHospitalHarvest (930508)
    @MessageAction(action = RPCAction.mWHospitalHarvest)
    public static class MWHospitalHarvestRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWHospitalHarvest)
    public static class MWHospitalHarvestResponse extends ResponseMessage {
        @MessageField(name = "user_data")
        public ViewMWUserData userData;
    }

    // 8. mWSpeedUpHospital (930509)
    @MessageAction(action = RPCAction.mWSpeedUpHospital)
    public static class MWSpeedUpHospitalRequest extends RequestMessage {
        @MessageField(name = "sui")
        public List<Integer> speedUpItems = new ArrayList<Integer>();

        @MessageField(name = "mojo")
        public Boolean useMojo;
    }

    @MessageAction(action = RPCAction.mWSpeedUpHospital)
    public static class MWSpeedUpHospitalResponse extends ResponseMessage {
        @MessageField(name = "rtsut")
        public Integer speedUpTime;

        @MessageField(name = "user_data")
        public ViewMWUserData userData;
    }

    // 9. mWQueryUserStarRank (930510)
    @MessageAction(action = RPCAction.mWQueryUserStarRank)
    public static class MWQueryUserStarRankRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWQueryUserStarRank)
    public static class MWQueryUserStarRankResponse extends ResponseMessage {
        @MessageField(name = "rank")
        public ViewRankUserInfo rank;
    }

    // 10. mWQueryUserRank (930511)
    @MessageAction(action = RPCAction.mWQueryUserRank)
    public static class MWQueryUserRankRequest extends RequestMessage {
        @MessageField(name = "id")
        public Long warId;
    }

    @MessageAction(action = RPCAction.mWQueryUserRank)
    public static class MWQueryUserRankResponse extends ResponseMessage {
        @MessageField(name = "rank")
        public ViewRankUserInfo rank;
    }

    // 11. mWRewardStage (930512)
    @MessageAction(action = RPCAction.mWRewardStage)
    public static class MWRewardStageRequest extends RequestMessage {
        @MessageField(name = "g")
        public Integer goal;
    }

    @MessageAction(action = RPCAction.mWRewardStage)
    public static class MWRewardStageResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "goals")
        public List<ViewMWCampWarGoal> goals = new ArrayList<ViewMWCampWarGoal>();
    }

    // 12. mWLeave (930513)
    @MessageAction(action = RPCAction.mWLeave)
    public static class MWLeaveRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWLeave)
    public static class MWLeaveResponse extends ResponseMessage {
        @MessageField(name = "left")
        public Boolean left;
    }

    // 13. mWEnter (930514)
    @MessageAction(action = RPCAction.mWEnter)
    public static class MWEnterRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWEnter)
    public static class MWEnterResponse extends ResponseMessage {
        @MessageField(name = "s_t")
        public Long startTime; // ms

        @MessageField(name = "e_t")
        public Long endTime; // ms

        @MessageField(name = "cw_alli_nid")
        public Long alliNodeId;

        @MessageField(name = "user_data")
        public ViewMWUserData userData;

        @MessageField(name = "u_top3")
        public List<ViewUserSimple> userTop3 = new ArrayList<ViewUserSimple>();

        @MessageField(name = "cmd_uids")
        public List<Long> commandUserIds = new ArrayList<Long>();

        @MessageField(name = "cmd_names")
        public List<String> commandNames = new ArrayList<String>();

        @MessageField(name = "allis")
        public List<ViewAlliance> alliances = new ArrayList<ViewAlliance>();

        @MessageField(name = "v_alli")
        public List<ViewAlliance> allianceScores = new ArrayList<ViewAlliance>();

        @MessageField(name = "auto")
        public Boolean autoMarching;

        @MessageField(name = "enter_t")
        public Long autoMarchEnterTime; // ms

        @MessageField(name = "total")
        public Long autoMarchTotalTime; // ms

        @MessageField(name = "emoji")
        public List<Integer> unlockedEmojis = new ArrayList<Integer>();
    }

    // 14. mWGetDefenceInfo (930515)
    @MessageAction(action = RPCAction.mWGetDefenceInfo)
    public static class MWGetDefenceInfoRequest extends RequestMessage {
        @MessageField(name = "nid")
        public Long nodeId;
    }

    @MessageAction(action = RPCAction.mWGetDefenceInfo)
    public static class MWGetDefenceInfoResponse extends ResponseMessage {
        @MessageField(name = "t")
        public List<ViewMWTroop> userTroops = new ArrayList<ViewMWTroop>();

        @MessageField(name = "nt")
        public List<ViewMWNpcTroop> npcTroops = new ArrayList<ViewMWNpcTroop>();
    }

    // 15. mWSyncBattleField (930516)
    @MessageAction(action = RPCAction.mWSyncBattleField)
    public static class MWSyncBattleFieldRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWSyncBattleField)
    public static class MWSyncBattleFieldResponse extends ResponseMessage {
        @MessageField(name = "u_d")
        public ViewMWUserData userData;
    }

    // 16. mWSyncBattleTechs (930517)
    @MessageAction(action = RPCAction.mWSyncBattleTechs)
    public static class MWSyncBattleTechsRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWSyncBattleTechs)
    public static class MWSyncBattleTechsResponse extends ResponseMessage {
        @MessageField(name = "techs")
        public List<Integer> techs = new ArrayList<Integer>();
    }

    // 17. mWSetTroop (930518)
    @MessageAction(action = RPCAction.mWSetTroop)
    public static class MWSetTroopRequest extends RequestMessage {
        @MessageField(name = "soldiers")
        public List<Integer> soldiers = new ArrayList<Integer>();

        @MessageField(name = "fighter_id")
        public Long fighterId;

        @MessageField(name = "item_gid")
        public List<Integer> itemGids = new ArrayList<Integer>();
    }

    @MessageAction(action = RPCAction.mWSetTroop)
    public static class MWSetTroopResponse extends ResponseMessage {
        @MessageField(name = "user_data")
        public ViewMWUserData userData;
    }

    // 18. mWQuit (930519)
    @MessageAction(action = RPCAction.mWQuit)
    public static class MWQuitRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWQuit)
    public static class MWQuitResponse extends ResponseMessage {
        @MessageField(name = "quit")
        public Boolean quit;
    }

    // 19. mWBackHome (930520)
    @MessageAction(action = RPCAction.mWBackHome)
    public static class MWBackHomeRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWBackHome)
    public static class MWBackHomeResponse extends ResponseMessage {
        @MessageField(name = "user_data")
        public ViewMWUserData userData;

        @MessageField(name = "mapData")
        public ViewMWMapData mapData;
    }

    // 20. mWPvpEnterQueue (930521)
    @MessageAction(action = RPCAction.mWPvpEnterQueue)
    public static class MWPvpEnterQueueRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWPvpEnterQueue)
    public static class MWPvpEnterQueueResponse extends ResponseMessage {
        @MessageField(name = "qc")
        public Integer queueCount;

        @MessageField(name = "inQ")
        public Boolean inQueue;

        @MessageField(name = "isM")
        public Boolean isMatching;

        @MessageField(name = "hW")
        public Boolean hasWar;

        @MessageField(name = "w_id")
        public Long warId;

        @MessageField(name = "e_t")
        public Long endTimeMs;
    }

    // 21. mWPvpLeaveQueue (930522)
    @MessageAction(action = RPCAction.mWPvpLeaveQueue)
    public static class MWPvpLeaveQueueRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWPvpLeaveQueue)
    public static class MWPvpLeaveQueueResponse extends ResponseMessage {
        @MessageField(name = "inQ")
        public Boolean inQueue;
    }

    // 22. mWPvpQueryStatus (930523)
    @MessageAction(action = RPCAction.mWPvpQueryStatus)
    public static class MWPvpQueryStatusRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWPvpQueryStatus)
    public static class MWPvpQueryStatusResponse extends ResponseMessage {
        @MessageField(name = "inQ")
        public Boolean inQueue;

        @MessageField(name = "wMs")
        public Long waitMs;

        @MessageField(name = "tid")
        public Long teamId;

        @MessageField(name = "ldr")
        public Boolean isLeader;

        @MessageField(name = "isM")
        public Boolean isMatching;

        @MessageField(name = "hW")
        public Boolean hasWar;

        @MessageField(name = "mbs")
        public List<ViewMWTeamMember> members = new ArrayList<ViewMWTeamMember>();

        @MessageField(name = "pws")
        public Integer myPowerScore;

        @MessageField(name = "invU")
        public Boolean hasUnread;

        @MessageField(name = "wet")
        public Long warEndTime;
    }

    // 23. mWPvpCreateTeam (930524)
    @MessageAction(action = RPCAction.mWPvpCreateTeam)
    public static class MWPvpCreateTeamRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWPvpCreateTeam)
    public static class MWPvpCreateTeamResponse extends ResponseMessage {
        @MessageField(name = "tid")
        public Long teamId;

        @MessageField(name = "lid")
        public Long leaderId;

        @MessageField(name = "mbs")
        public List<ViewMWTeamMember> members = new ArrayList<ViewMWTeamMember>();
    }

    // 24. mWPvpDisbandTeam (930525)
    @MessageAction(action = RPCAction.mWPvpDisbandTeam)
    public static class MWPvpDisbandTeamRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWPvpDisbandTeam)
    public static class MWPvpDisbandTeamResponse extends ResponseMessage {
        @MessageField(name = "tid")
        public Long teamId;
    }

    // 25. mWPvpInviteMember (930526)
    @MessageAction(action = RPCAction.mWPvpInviteMember)
    public static class MWPvpInviteMemberRequest extends RequestMessage {
        @MessageField(name = "iid")
        public Long inviteeId;

        @MessageField(name = "isid")
        public Integer inviteeServerId;
    }

    @MessageAction(action = RPCAction.mWPvpInviteMember)
    public static class MWPvpInviteMemberResponse extends ResponseMessage {
        @MessageField(name = "ec")
        public String errorCode;

        @MessageField(name = "iid")
        public Long inviteId;

        @MessageField(name = "tid")
        public Long teamId;

        @MessageField(name = "exp")
        public Long expireTime;

        @MessageField(name = "irpp")
        public ViewMWPlayerPower inviterPower;
    }

    // 26. mWPvpKickMember (930527)
    @MessageAction(action = RPCAction.mWPvpKickMember)
    public static class MWPvpKickMemberRequest extends RequestMessage {
        @MessageField(name = "kid")
        public Long kickUserId;
    }

    @MessageAction(action = RPCAction.mWPvpKickMember)
    public static class MWPvpKickMemberResponse extends ResponseMessage {
        @MessageField(name = "kid")
        public Long kickUserId;
    }

    // 27. mWPvpLeaveTeam (930528)
    @MessageAction(action = RPCAction.mWPvpLeaveTeam)
    public static class MWPvpLeaveTeamRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWPvpLeaveTeam)
    public static class MWPvpLeaveTeamResponse extends ResponseMessage {
        @MessageField(name = "lid")
        public Long leaveUserId;
    }

    // 28. mWPvpCancelMatch (930530)
    @MessageAction(action = RPCAction.mWPvpCancelMatch)
    public static class MWPvpCancelMatchRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWPvpCancelMatch)
    public static class MWPvpCancelMatchResponse extends ResponseMessage {
        @MessageField(name = "opid")
        public Long operatorUserId;
    }

    // 29. mWPvpSearchPlayers (930531)
    @MessageAction(action = RPCAction.mWPvpSearchPlayers)
    public static class MWPvpSearchPlayersRequest extends RequestMessage {
        @MessageField(name = "sid")
        public Integer serverId;

        @MessageField(name = "sn")
        public String searchName;

        @MessageField(name = "suid")
        public Long searchUserId;
    }

    @MessageAction(action = RPCAction.mWPvpSearchPlayers)
    public static class MWPvpSearchPlayersResponse extends ResponseMessage {
        @MessageField(name = "players")
        public List<ViewMWTeamMember> players = new ArrayList<ViewMWTeamMember>();
    }

    // 30. mWQueryInfo (930533)
    @MessageAction(action = RPCAction.mWQueryInfo)
    public static class MWQueryInfoRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWQueryInfo)
    public static class MWQueryInfoResponse extends ResponseMessage {
        @MessageField(name = "ls")
        public Integer ladderScore;

        @MessageField(name = "mls")
        public Integer maxLadderScore;

        @MessageField(name = "pre_s")
        public List<Integer> preSoldiers = new ArrayList<Integer>();

        @MessageField(name = "pre_f")
        public Long preFighterId;

        @MessageField(name = "inQ")
        public Boolean pvpInQueue;

        @MessageField(name = "wMs")
        public Long pvpWaitMs;

        @MessageField(name = "tid")
        public Long pvpTeamId;

        @MessageField(name = "ldr")
        public Boolean pvpIsLeader;

        @MessageField(name = "isM")
        public Boolean pvpTeamMatching;

        @MessageField(name = "hW")
        public Boolean hasWar;

        @MessageField(name = "mbs")
        public List<ViewMWTeamMember> members = new ArrayList<ViewMWTeamMember>();

        @MessageField(name = "pws")
        public Integer myPowerScore;

        @MessageField(name = "sche")
        public ViewMWSchedule schedule;

        @MessageField(name = "all_sche")
        public List<ViewMWSchedule> allSchedule = new ArrayList<ViewMWSchedule>();

        @MessageField(name = "invU")
        public Boolean hasUnread;

        @MessageField(name = "tip_bp")
        public Boolean bpHasTip;

        @MessageField(name = "tip_t")
        public Boolean taskHasTip;

        @MessageField(name = "wet")
        public Long warEndTime; // seconds
    }

    // 31. mWQueryBp (930534)
    @MessageAction(action = RPCAction.mWQueryBp)
    public static class MWQueryBpRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWQueryBp)
    public static class MWQueryBpResponse extends ResponseMessage {
        @MessageField(name = "s")
        public Integer score;

        @MessageField(name = "buy_s")
        public Integer buyScore;

        @MessageField(name = "ul")
        public Integer unlocked; // 0=free only, 1=premium unlocked

        @MessageField(name = "s2")
        public Integer matchScore;

        @MessageField(name = "s3")
        public Integer fightScore;

        @MessageField(name = "bp_s")
        public List<ViewMWStageReward> bpStages = new ArrayList<ViewMWStageReward>();
    }

    // 32. mWBpReward (930535)
    @MessageAction(action = RPCAction.mWBpReward)
    public static class MWBpRewardRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWBpReward)
    public static class MWBpRewardResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "n_e")
        public List<Integer> newEmojiIds = new ArrayList<Integer>();

        @MessageField(name = "tip")
        public Boolean tip;

        @MessageField(name = "bp_s")
        public List<ViewMWStageReward> bpStages = new ArrayList<ViewMWStageReward>();
    }

    // 33. mWQueryShop (930538)
    @MessageAction(action = RPCAction.mWQueryShop)
    public static class MWQueryShopRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWQueryShop)
    public static class MWQueryShopResponse extends ResponseMessage {
        @MessageField(name = "mw_item")
        public List<ViewMWItem> items = new ArrayList<ViewMWItem>();

        @MessageField(name = "coins")
        public Integer coins;
    }

    // 34. mWItemBuy (930539)
    @MessageAction(action = RPCAction.mWItemBuy)
    public static class MWItemBuyRequest extends RequestMessage {
        @MessageField(name = "g")
        public Integer gid;

        @MessageField(name = "c")
        public Integer count;
    }

    @MessageAction(action = RPCAction.mWItemBuy)
    public static class MWItemBuyResponse extends ResponseMessage {
        @MessageField(name = "mw_item")
        public List<ViewMWItem> items = new ArrayList<ViewMWItem>();

        @MessageField(name = "coins")
        public Integer coins;
    }

    // 35. mWQueryPaymentMilestone (930540)
    @MessageAction(action = RPCAction.mWQueryPaymentMilestone)
    public static class MWQueryPaymentMilestoneRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWQueryPaymentMilestone)
    public static class MWQueryPaymentMilestoneResponse extends ResponseMessage {
        @MessageField(name = "p_s")
        public Integer payMileScore;

        @MessageField(name = "p_ms_r")
        public List<ViewMWStageReward> milestones = new ArrayList<ViewMWStageReward>();
    }

    // 36. mWPaymentMilestoneReward (930541)
    @MessageAction(action = RPCAction.mWPaymentMilestoneReward)
    public static class MWPaymentMilestoneRewardRequest extends RequestMessage {
        @MessageField(name = "s")
        public Integer stageId;
    }

    @MessageAction(action = RPCAction.mWPaymentMilestoneReward)
    public static class MWPaymentMilestoneRewardResponse extends ResponseMessage {
        @MessageField(name = "bp_s")
        public List<ViewMWStageReward> milestones = new ArrayList<ViewMWStageReward>();

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    // 37. mWPulseTurretAttack (930542)
    @MessageAction(action = RPCAction.mWPulseTurretAttack)
    public static class MWPulseTurretAttackRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWPulseTurretAttack)
    public static class MWPulseTurretAttackResponse extends ResponseMessage {
        @MessageField(name = "t_id")
        public Long turretNodeId;

        @MessageField(name = "tgt_id")
        public Long targetNodeId;
    }

    // 38. mWQuerySeasonReward (930543)
    @MessageAction(action = RPCAction.mWQuerySeasonReward)
    public static class MWQuerySeasonRewardRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWQuerySeasonReward)
    public static class MWQuerySeasonRewardResponse extends ResponseMessage {
        @MessageField(name = "s_r")
        public List<ViewMWStageReward> seasonRewards = new ArrayList<ViewMWStageReward>();
    }

    // 39. mWSeasonReward (930544)
    @MessageAction(action = RPCAction.mWSeasonReward)
    public static class MWSeasonRewardRequest extends RequestMessage {
        @MessageField(name = "s")
        public Integer stageId;
    }

    @MessageAction(action = RPCAction.mWSeasonReward)
    public static class MWSeasonRewardResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "s_r")
        public List<ViewMWStageReward> seasonRewards = new ArrayList<ViewMWStageReward>();

        @MessageField(name = "n_e")
        public List<Integer> newEmojiIds = new ArrayList<Integer>();

        @MessageField(name = "tip")
        public Boolean tip;
    }

    // 40. mWPvpAcceptInvite (930545)
    @MessageAction(action = RPCAction.mWPvpAcceptInvite)
    public static class MWPvpAcceptInviteRequest extends RequestMessage {
        @MessageField(name = "iid")
        public Long inviteId;
    }

    @MessageAction(action = RPCAction.mWPvpAcceptInvite)
    public static class MWPvpAcceptInviteResponse extends ResponseMessage {
        @MessageField(name = "ec")
        public String errorCode;

        @MessageField(name = "tid")
        public Long teamId;

        @MessageField(name = "lid")
        public Long leaderId;

        @MessageField(name = "mbs")
        public List<ViewMWTeamMember> members = new ArrayList<ViewMWTeamMember>();
    }

    // 41. mWPvpRejectInvite (930546)
    @MessageAction(action = RPCAction.mWPvpRejectInvite)
    public static class MWPvpRejectInviteRequest extends RequestMessage {
        @MessageField(name = "iid")
        public Long inviteId;
    }

    @MessageAction(action = RPCAction.mWPvpRejectInvite)
    public static class MWPvpRejectInviteResponse extends ResponseMessage {
        @MessageField(name = "iid")
        public Long inviteId;
    }

    // 42. mWPvpQueryInviteHistory (930547)
    @MessageAction(action = RPCAction.mWPvpQueryInviteHistory)
    public static class MWPvpQueryInviteHistoryRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWPvpQueryInviteHistory)
    public static class MWPvpQueryInviteHistoryResponse extends ResponseMessage {
        @MessageField(name = "recs")
        public List<ViewMWInviteRecord> records = new ArrayList<ViewMWInviteRecord>();

        @MessageField(name = "unread")
        public Boolean unread;
    }

    // 43. mWQueryTask (930548)
    @MessageAction(action = RPCAction.mWQueryTask)
    public static class MWQueryTaskRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWQueryTask)
    public static class MWQueryTaskResponse extends ResponseMessage {
        @MessageField(name = "tasks")
        public List<ViewMWCommonTask> tasks = new ArrayList<ViewMWCommonTask>();
    }

    // 44. mWTaskReward (930549)
    @MessageAction(action = RPCAction.mWTaskReward)
    public static class MWTaskRewardRequest extends RequestMessage {
        @MessageField(name = "t_id")
        public Integer taskId;
    }

    @MessageAction(action = RPCAction.mWTaskReward)
    public static class MWTaskRewardResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "tip")
        public Boolean tip;
    }

    // 45. mWUpdateUserData (930550)
    @MessageAction(action = RPCAction.mWUpdateUserData)
    public static class MWUpdateUserDataRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWUpdateUserData)
    public static class MWUpdateUserDataResponse extends ResponseMessage {
        @MessageField(name = "user_data")
        public ViewMWUserData userData;
    }

    // 46. mWPreSetTroop (930551)
    @MessageAction(action = RPCAction.mWPreSetTroop)
    public static class MWPreSetTroopRequest extends RequestMessage {
        @MessageField(name = "soldiers")
        public List<Integer> soldiers = new ArrayList<Integer>();

        @MessageField(name = "fighter_id")
        public Long fighterId;
    }

    @MessageAction(action = RPCAction.mWPreSetTroop)
    public static class MWPreSetTroopResponse extends ResponseMessage {
        @MessageField(name = "pre_s")
        public List<Integer> preSoldiers = new ArrayList<Integer>();

        @MessageField(name = "pre_f")
        public Long preFighterId;
    }

    // 47. mWBuyBpScore (930552)
    @MessageAction(action = RPCAction.mWBuyBpScore)
    public static class MWBuyBpScoreRequest extends RequestMessage {
        @MessageField(name = "lv")
        public Integer level;
    }

    @MessageAction(action = RPCAction.mWBuyBpScore)
    public static class MWBuyBpScoreResponse extends ResponseMessage {
        @MessageField(name = "s")
        public Integer score;

        @MessageField(name = "buy_s")
        public Integer buyScore;

        @MessageField(name = "lv")
        public Integer level;
    }

    // 48. mWPvpMatchSuccess (930553) - server push + safe response
    @MessageAction(action = RPCAction.mWPvpMatchSuccess)
    public static class MWPvpMatchSuccessRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWPvpMatchSuccess)
    public static class MWPvpMatchSuccessResponse extends ResponseMessage {
        @MessageField(name = "e_t")
        public Long endTimeMs;

        @MessageField(name = "w_id")
        public Long warId;
    }

    // 49. mWQueryPvpRecords (930554)
    @MessageAction(action = RPCAction.mWQueryPvpRecords)
    public static class MWQueryPvpRecordsRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWQueryPvpRecords)
    public static class MWQueryPvpRecordsResponse extends ResponseMessage {
        @MessageField(name = "rec")
        public List<ViewMWPvpRecord> records = new ArrayList<ViewMWPvpRecord>();
    }

    // 50. mWQueryPvpRank (930555)
    @MessageAction(action = RPCAction.mWQueryPvpRank)
    public static class MWQueryPvpRankRequest extends RequestMessage {
        @MessageField(name = "w_id")
        public Long warId;
    }

    @MessageAction(action = RPCAction.mWQueryPvpRank)
    public static class MWQueryPvpRankResponse extends ResponseMessage {
        @MessageField(name = "rank")
        public ViewRankUserInfo rank;
    }

    // 51. mWEnd (930556)
    @MessageAction(action = RPCAction.mWEnd)
    public static class MWEndRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWEnd)
    public static class MWEndResponse extends ResponseMessage {
        @MessageField(name = "t1_s")
        public Integer team1Score;

        @MessageField(name = "t2_s")
        public Integer team2Score;

        @MessageField(name = "u_b_s")
        public Integer userBeforeScore;

        @MessageField(name = "u_s")
        public Integer userAfterScore;

        @MessageField(name = "u_t")
        public Integer userTeam; // 1 or 2

        @MessageField(name = "w_t")
        public Integer winTeam; // 0=draw, 1 or 2

        @MessageField(name = "a_p")
        public Integer autoPunish; // MUST be non-null (0 or negative)

        @MessageField(name = "awards")
        public List<ViewMWAward> awards = new ArrayList<ViewMWAward>();
    }

    // 52. mWPvpPreSearchPlayers (930557)
    @MessageAction(action = RPCAction.mWPvpPreSearchPlayers)
    public static class MWPvpPreSearchPlayersRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWPvpPreSearchPlayers)
    public static class MWPvpPreSearchPlayersResponse extends ResponseMessage {
        @MessageField(name = "recent")
        public List<ViewMWTeamMember> recent = new ArrayList<ViewMWTeamMember>();

        @MessageField(name = "alliance")
        public List<ViewMWTeamMember> alliance = new ArrayList<ViewMWTeamMember>();

        @MessageField(name = "s_g")
        public List<Integer> serverGroup = new ArrayList<Integer>();
    }

    // 53. mWSyncTerriScore (930559)
    @MessageAction(action = RPCAction.mWSyncTerriScore)
    public static class MWSyncTerriScoreRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWSyncTerriScore)
    public static class MWSyncTerriScoreResponse extends ResponseMessage {
        @MessageField(name = "u_top3")
        public List<ViewUserSimple> userTop3 = new ArrayList<ViewUserSimple>();

        @MessageField(name = "myr")
        public Integer myRank;

        @MessageField(name = "v_alli")
        public List<ViewAlliance> allianceScores = new ArrayList<ViewAlliance>();
    }

    // 54. mWBattleChannelChat (930561)
    @MessageAction(action = RPCAction.mWBattleChannelChat)
    public static class MWBattleChannelChatRequest extends RequestMessage {
        @MessageField(name = "m")
        public String message;
    }

    @MessageAction(action = RPCAction.mWBattleChannelChat)
    public static class MWBattleChannelChatResponse extends ResponseMessage {
        @MessageField(name = "vc")
        public ViewMWChat chat;
    }

    // 55. mWChat (930562)
    @MessageAction(action = RPCAction.mWChat)
    public static class MWChatRequest extends RequestMessage {
        @MessageField(name = "scope")
        public Integer scope; // 0=team, 1=world

        @MessageField(name = "m")
        public String message;

        @MessageField(name = "cmd")
        public Integer commandType;

        @MessageField(name = "at_uid")
        public Long atUserId;

        @MessageField(name = "gif")
        public Integer gif;
    }

    @MessageAction(action = RPCAction.mWChat)
    public static class MWChatResponse extends ResponseMessage {
        @MessageField(name = "team_id")
        public Integer teamId;

        @MessageField(name = "vc")
        public ViewMWChat chat;
    }

    // 56. mWChatPush (930564) - server push + safe response
    @MessageAction(action = RPCAction.mWChatPush)
    public static class MWChatPushRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWChatPush)
    public static class MWChatPushResponse extends ResponseMessage {
        @MessageField(name = "vc")
        public ViewMWChat chat;
    }

    // 57. mWTranslateChat (930565)
    @MessageAction(action = RPCAction.mWTranslateChat)
    public static class MWTranslateChatRequest extends RequestMessage {
        @MessageField(name = "chat_id")
        public Long chatId;

        @MessageField(name = "lan")
        public String language;
    }

    @MessageAction(action = RPCAction.mWTranslateChat)
    public static class MWTranslateChatResponse extends ResponseMessage {
        @MessageField(name = "ok")
        public Boolean ok;

        @MessageField(name = "vc")
        public ViewMWChat chat;
    }

    // 58. mWCancelAutoMarch (930566)
    @MessageAction(action = RPCAction.mWCancelAutoMarch)
    public static class MWCancelAutoMarchRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWCancelAutoMarch)
    public static class MWCancelAutoMarchResponse extends ResponseMessage {
        @MessageField(name = "auto")
        public Boolean autoMarching;

        @MessageField(name = "enter_t")
        public Long enterTimeMs;

        @MessageField(name = "total")
        public Long totalTimeMs;
    }

    // 59. mWAutoMarchSync (930567) - server push + safe response
    @MessageAction(action = RPCAction.mWAutoMarchSync)
    public static class MWAutoMarchSyncRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWAutoMarchSync)
    public static class MWAutoMarchSyncResponse extends ResponseMessage {
        @MessageField(name = "auto")
        public Boolean autoMarching;

        @MessageField(name = "enter_t")
        public Long enterTimeMs;

        @MessageField(name = "total")
        public Long totalTimeMs;
    }

    // 60. mWEmoji (930569)
    @MessageAction(action = RPCAction.mWEmoji)
    public static class MWEmojiRequest extends RequestMessage {
        @MessageField(name = "node_id")
        public Long nodeId;

        @MessageField(name = "e_id")
        public Integer emojiId;
    }

    @MessageAction(action = RPCAction.mWEmoji)
    public static class MWEmojiResponse extends ResponseMessage {
        @MessageField(name = "s_n")
        public String senderName;

        @MessageField(name = "team_id")
        public Integer teamId;

        @MessageField(name = "e_id")
        public Integer emojiId;

        @MessageField(name = "node_id")
        public Long nodeId;
    }

    // 61. mWEmojiPush (930570) - server push + safe response
    @MessageAction(action = RPCAction.mWEmojiPush)
    public static class MWEmojiPushRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWEmojiPush)
    public static class MWEmojiPushResponse extends ResponseMessage {
        @MessageField(name = "s_n")
        public String senderName;

        @MessageField(name = "team_id")
        public Integer teamId;

        @MessageField(name = "e_id")
        public Integer emojiId;

        @MessageField(name = "node_id")
        public Long nodeId;
    }

    // =========================================================================
    // Static Conf DTOs for Conf.java (`mw_conf` -> MWWarConfig:FromMp & FromMpItems)
    // =========================================================================

    public static class ConfMatchWarConstant extends MessageBase {
        @MessageField(name = "ali_b")
        public List<Integer> alliBase = new ArrayList<Integer>();

        @MessageField(name = "ap_t")
        public Integer appearTime;

        @MessageField(name = "b_r")
        public Integer bountyRate;

        @MessageField(name = "bp_p")
        public Integer bpPrice;

        @MessageField(name = "bp_ss1")
        public String bpSpecialShow1;

        @MessageField(name = "d_ef")
        public List<Integer> domainEffect = new ArrayList<Integer>();

        @MessageField(name = "end_sc")
        public Integer endScore;

        @MessageField(name = "end_sc_e")
        public Integer endScoreEffect;

        @MessageField(name = "f_r")
        public Integer failureReward;

        @MessageField(name = "f_t")
        public List<Integer> fightTime = new ArrayList<Integer>();

        @MessageField(name = "f_t_tq")
        public List<Integer> fightTimeTaiQi = new ArrayList<Integer>();

        @MessageField(name = "inv_p")
        public Integer investigatePrice;

        @MessageField(name = "inv_t")
        public Integer investigateTime;

        @MessageField(name = "j_lv")
        public Integer joinLv;

        @MessageField(name = "j_max")
        public Integer joinMax;

        @MessageField(name = "j_min")
        public Integer joinMin;

        @MessageField(name = "l_r")
        public Integer lostRate;

        @MessageField(name = "m_t")
        public List<Integer> marchTime = new ArrayList<Integer>();

        @MessageField(name = "r_b_p")
        public List<Integer> returnBasePrice = new ArrayList<Integer>();

        @MessageField(name = "r_c_p")
        public Integer royaleCureTimePercent;

        @MessageField(name = "sv_f_t")
        public Integer survivalWarFightTime;

        @MessageField(name = "t_num")
        public Integer teamNumber;

        @MessageField(name = "v_r")
        public Integer victoryReward;

        @MessageField(name = "warr")
        public List<Integer> warriors = new ArrayList<Integer>();

        @MessageField(name = "warr_max")
        public Integer warriorMax;

        @MessageField(name = "w_r")
        public Integer woundRate;

        @MessageField(name = "zomb_max")
        public Integer zombieLimit;

        @MessageField(name = "m_dur")
        public Integer matchDuration;

        @MessageField(name = "t_ipd_h")
        public Double teamInvitePowerDiffHigh;

        @MessageField(name = "t_ipd_l")
        public Double teamInvitePowerDiffLow;

        @MessageField(name = "mng_pr")
        public Integer managerPunishRank;

        @MessageField(name = "mng_pt")
        public Integer managerPunishTime;
    }

    public static class ConfMatchWarEmoji extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "sort")
        public Integer sort;

        @MessageField(name = "tid")
        public String tid;

        @MessageField(name = "res")
        public Integer res;

        @MessageField(name = "src")
        public Integer src; // 1=default, 2=ladder rank, 3=BP paid

        @MessageField(name = "desc")
        public String desc;
    }

    public static class ConfMatchWarItem extends MessageBase {
        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "c_b")
        public Boolean canBuy;

        @MessageField(name = "ef")
        public List<Integer> effect = new ArrayList<Integer>();

        @MessageField(name = "ef1")
        public List<Integer> effect1 = new ArrayList<Integer>();

        @MessageField(name = "gold")
        public List<Integer> goldPrice = new ArrayList<Integer>();

        @MessageField(name = "min")
        public Integer duration;

        @MessageField(name = "p")
        public List<Integer> coinPrice = new ArrayList<Integer>();

        @MessageField(name = "pts")
        public Integer points;

        @MessageField(name = "q")
        public Integer quality;

        @MessageField(name = "sort")
        public Integer sort;

        @MessageField(name = "t")
        public Integer type;

        @MessageField(name = "u_lim")
        public Integer useLimit;
    }

    public static class ConfMatchWarMapCoordinate extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "n")
        public String name;

        @MessageField(name = "t")
        public Integer type; // 1=normal, 2=neutral, 3=alliance base

        @MessageField(name = "lv")
        public Integer level; // 0=base, 1..3=strongholds

        @MessageField(name = "co")
        public String coordinate; // "x,y"
    }

    public static class ConfMatchWarMapRoad extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "dis")
        public Integer distance;

        @MessageField(name = "r_co")
        public List<Integer> roadCoordinate = new ArrayList<Integer>(); // [nodeId1, nodeId2]
    }

    public static class ConfMatchWarMapDomain extends MessageBase {
        @MessageField(name = "b_id")
        public Integer baseId;

        @MessageField(name = "d_id")
        public Integer domainId;
    }

    public static class ConfMatchWarMapLevel extends MessageBase {
        @MessageField(name = "lv")
        public Integer lv;

        @MessageField(name = "so")
        public List<Integer> soldiers = new ArrayList<Integer>();

        @MessageField(name = "t_p")
        public Integer timePoint; // score per 10 sec
    }

    public static class ConfMatchWarNeutral extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "n")
        public String name;

        @MessageField(name = "cnt")
        public Integer count;

        @MessageField(name = "mon")
        public String monster;

        @MessageField(name = "pic")
        public Integer picture;

        @MessageField(name = "titan")
        public List<Integer> titan = new ArrayList<Integer>();

        @MessageField(name = "w_p")
        public Integer warPlane;

        @MessageField(name = "ef")
        public String effect;

        @MessageField(name = "ef1")
        public String effect1;

        @MessageField(name = "ef2")
        public String effect2;

        @MessageField(name = "ef3")
        public String effect3;
    }

    public static class ConfMatchWarStage extends MessageBase {
        @MessageField(name = "lv")
        public Integer lv;

        @MessageField(name = "s_sec")
        public Integer stageSecond;

        @MessageField(name = "stg")
        public Integer stage; // 1=prepare, 2=combat unlock
    }

    public static class ConfMatchWarKillPoints extends MessageBase {
        @MessageField(name = "lv")
        public Integer lv;

        @MessageField(name = "pts")
        public Double points;
    }

    public static class ConfMatchWarEvaluate extends MessageBase {
        @MessageField(name = "id")
        public Integer id; // 1..5

        @MessageField(name = "arp")
        public Integer addRankPoint;

        @MessageField(name = "name")
        public String name;
    }

    public static class ConfMatchWarBpReward extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "lv")
        public Integer lv;

        @MessageField(name = "rk")
        public Integer rank; // 0=free, 1=paid

        @MessageField(name = "rwd")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "sc")
        public Integer score;

        @MessageField(name = "sp")
        public Integer special;

        @MessageField(name = "e_rwd")
        public Integer emojiReward;
    }

    public static class ConfMatchWarBpScore extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "sc")
        public Integer score;

        @MessageField(name = "sc_lim")
        public Integer scoreLimit;

        @MessageField(name = "tgt")
        public Integer target;
    }

    public static class ConfMatchWarPayStageReward extends MessageBase {
        @MessageField(name = "idx")
        public Integer index;

        @MessageField(name = "pts")
        public Integer points;

        @MessageField(name = "rwd")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "ulk")
        public Integer unlock;
    }

    public static class ConfMatchWarUserReward extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "desc")
        public String desc;

        @MessageField(name = "j_id")
        public Integer jumpId;

        @MessageField(name = "rwd")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "t")
        public Integer type;

        @MessageField(name = "t_id")
        public Integer taskId;

        @MessageField(name = "tgt")
        public Integer targetCount;
    }

    public static class ConfMatchWarUserLadderReward extends MessageBase {
        @MessageField(name = "b_rk")
        public Integer bigRank; // 1..7

        @MessageField(name = "ind")
        public List<Integer> ind = new ArrayList<Integer>(); // [minScore, maxScore]

        @MessageField(name = "rk")
        public Integer rank;

        @MessageField(name = "rwd")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "star")
        public Integer stars; // 1..3

        @MessageField(name = "e_rwd")
        public Integer emojiReward;
    }

    public static class ConfMatchWarRankReward extends MessageBase {
        @MessageField(name = "ind")
        public List<Integer> ind = new ArrayList<Integer>(); // [startRank, endRank]

        @MessageField(name = "rwd")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    public static class ConfMatchWar extends MessageBase {
        @MessageField(name = "co")
        public ConfMatchWarConstant constant;

        @MessageField(name = "emoji")
        public List<ConfMatchWarEmoji> emoji = new ArrayList<ConfMatchWarEmoji>();

        @MessageField(name = "item")
        public List<ConfMatchWarItem> item = new ArrayList<ConfMatchWarItem>();

        @MessageField(name = "map_co")
        public List<ConfMatchWarMapCoordinate> mapCoordinates = new ArrayList<ConfMatchWarMapCoordinate>();

        @MessageField(name = "map_rd")
        public List<ConfMatchWarMapRoad> mapRoads = new ArrayList<ConfMatchWarMapRoad>();

        @MessageField(name = "map_dm")
        public List<ConfMatchWarMapDomain> mapDomains = new ArrayList<ConfMatchWarMapDomain>();

        @MessageField(name = "map")
        public Map<Integer, ConfMatchWarMapLevel> mapLevels = new LinkedHashMap<Integer, ConfMatchWarMapLevel>();

        @MessageField(name = "neutral")
        public Map<Integer, ConfMatchWarNeutral> neutral = new LinkedHashMap<Integer, ConfMatchWarNeutral>();

        @MessageField(name = "stage")
        public Map<Integer, ConfMatchWarStage> stage = new LinkedHashMap<Integer, ConfMatchWarStage>();

        @MessageField(name = "kill_pts")
        public Map<Integer, ConfMatchWarKillPoints> killPoints = new LinkedHashMap<Integer, ConfMatchWarKillPoints>();

        @MessageField(name = "evaluate")
        public Map<Integer, ConfMatchWarEvaluate> evaluate = new LinkedHashMap<Integer, ConfMatchWarEvaluate>();

        @MessageField(name = "bp_rwd")
        public List<ConfMatchWarBpReward> bpRewards = new ArrayList<ConfMatchWarBpReward>();

        @MessageField(name = "bp_sc")
        public Map<Integer, ConfMatchWarBpScore> bpScores = new LinkedHashMap<Integer, ConfMatchWarBpScore>();

        @MessageField(name = "rwd1")
        public Map<Integer, ConfMatchWarPayStageReward> payStageRewards = new LinkedHashMap<Integer, ConfMatchWarPayStageReward>();

        @MessageField(name = "rwd2")
        public Map<Integer, ConfMatchWarUserReward> userRewards = new LinkedHashMap<Integer, ConfMatchWarUserReward>();

        @MessageField(name = "rwd3")
        public Map<Integer, ConfMatchWarUserLadderReward> userLadderRewards = new LinkedHashMap<Integer, ConfMatchWarUserLadderReward>();

        @MessageField(name = "rk_rwd")
        public Map<Integer, ConfMatchWarRankReward> rankRewards = new LinkedHashMap<Integer, ConfMatchWarRankReward>();
    }

    // 62. mWInspire (930504)
    @MessageAction(action = RPCAction.mWInspire)
    public static class MWInspireRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.mWInspire)
    public static class MWInspireResponse extends ResponseMessage {
        @MessageField(name = "c")
        public Integer inspireCount;
    }
}
