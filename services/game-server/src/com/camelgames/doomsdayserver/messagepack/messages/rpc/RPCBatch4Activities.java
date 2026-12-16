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
 * AOZ 1.3.885 Phase 3 Batch 4 Quick Activities MessagePack DTOs & Official RPC Definitions.
 *
 * Verified verbatim against official-apk/extracted/lua & client_2022_build/Assets/HotRes/Lua/Activity_BlindBox/:
 *   - 3111 CollectionLimitRecruit: ViewCollectionLimitRecruit DTO (971208/971209 Request/Response stay in batch3p1.RPCCollection)
 *   - 3074 OneWeekSignIn:          830030/830031 Request/Response stay in batch3p0.RPCNewServerSign
 *   - 3090 BlindBoxParty:
 *       971230 MusicFestivalPartyQueryInfo  ({}) -> {c, r, cnt, open_u_l, a_cnt, open_a_l, p_j_id}
 *       971231 MusicFestivalPartyOpen       ({}) -> {pid, cnt, open_u_l, a_cnt, open_a_l}
 *       971232 MusicFestivalPartyReward     ({tuid}) -> {r}
 *       971233 ShareMusicFestivalParty      ({world, pid}) -> {pid, sc}
 *       971234 MusicFestivalGetPartyList    ({}) -> {pt, r_cnt, r_cnt_conf}
 *   - 3091 BlindBoxMusicGame (Rhythm):
 *       971300 RhythmQueryInfo              ({}) -> {f_l, r_r_l, s_l, c_l, c_r, b_l, m_l, p_j_id, m_s, f_r_s}
 *       971301 RhythmStartGame              ({}) -> {b}
 *       971302 RhythmFinishGame             ({s}) -> {n_r, s_r}
 *       971303 RhythmTask                   ({o_t, p}) -> {t_l, s_r}
 *       971304 RhythmRank                   ({}) -> {r_l, m_r}
 *       971305 RhythmAutoGame               ({u_c}) -> {s_r}
 *   - 3092 SelectRedPackage (RedEnvelope):
 *       971320 RedEnvelopeQueryInfo         ({}) -> {r_e_id, c_s, a_s, w_s, p_l, m_l}
 *       971321 RedEnvelopeSetPackage        ({id}) -> {r_e_id}
 *       971322 RedEnvelopeMilestoneReward   ({m_s}) -> {m_l, r}
 */
public class RPCBatch4Activities {

    // Action ID constants (for reference / HTTP servlet JSON metadata)
    public static final int ACTION_LIMIT_RECRUIT_COLLECTION = 971208;
    public static final int ACTION_LIMIT_RECRUIT_INFO = 971209;
    public static final int ACTION_QUERY_NEW_SERVER_SIGN = 830030;
    public static final int ACTION_CLAIM_NEW_SERVER_SIGN = 830031;
    public static final int ACTION_MUSIC_FESTIVAL_PARTY_QUERY_INFO = 971230;
    public static final int ACTION_MUSIC_FESTIVAL_PARTY_OPEN = 971231;
    public static final int ACTION_MUSIC_FESTIVAL_PARTY_REWARD = 971232;
    public static final int ACTION_SHARE_MUSIC_FESTIVAL_PARTY = 971233;
    public static final int ACTION_MUSIC_FESTIVAL_GET_PARTY_LIST = 971234;
    public static final int ACTION_RHYTHM_QUERY_INFO = 971300;
    public static final int ACTION_RHYTHM_START_GAME = 971301;
    public static final int ACTION_RHYTHM_FINISH_GAME = 971302;
    public static final int ACTION_RHYTHM_TASK = 971303;
    public static final int ACTION_RHYTHM_RANK = 971304;
    public static final int ACTION_RHYTHM_AUTO_GAME = 971305;
    public static final int ACTION_RED_ENVELOPE_QUERY_INFO = 971320;
    public static final int ACTION_RED_ENVELOPE_SET_PACKAGE = 971321;
    public static final int ACTION_RED_ENVELOPE_MILESTONE_REWARD = 971322;

    // ==================== 1. 3111 CollectionLimitRecruit View DTO ====================

    /**
     * Matches official Lua Collection/Data/CollectionLimitedData.txt (co_re.l_r / LimitRecruitInfo response.info).
     */
    public static class ViewCollectionLimitRecruit extends MessageBase {
        @MessageField(name = "open")
        public Boolean open;

        @MessageField(name = "et")
        public Long endTime;

        @MessageField(name = "ig")
        public Integer itemGid;

        @MessageField(name = "g")
        public Integer guaranteeCount;

        @MessageField(name = "gm")
        public Integer guaranteeMax;

        @MessageField(name = "d")
        public Integer tier1Count;

        @MessageField(name = "dm")
        public Integer tier1Max;

        @MessageField(name = "e")
        public Integer tier2Count;

        @MessageField(name = "em")
        public Integer tier2Max;

        @MessageField(name = "rs")
        public List<Integer> randomShowRates = new ArrayList<Integer>();

        @MessageField(name = "sg")
        public List<Integer> showUpGids = new ArrayList<Integer>();
    }

    // ==================== 3. 3090 BlindBoxParty (971230 - 971234) ====================

    /**
     * Matches Activity_BlindBox/data/viewboxreward.txt & party/dd_mb_pty_reward.txt.
     * id: 1001=豪华奖励, 1002=卓越奖励, 1003=平凡奖励.
     */
    public static class ViewBoxReward extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "c")
        public Integer count;

        @MessageField(name = "prob")
        public List<Integer> probs = new ArrayList<Integer>();

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "res")
        public String res;

        @MessageField(name = "tag")
        public Integer tag;
    }

    /**
     * Matches Activity_BlindBox/data/viewmusicfestivalparty.txt & party/dd_mb_pty_together.txt.
     */
    public static class ViewMusicFestivalParty extends MessageBase {
        @MessageField(name = "id")
        public Long id;

        @MessageField(name = "st")
        public Long startTime;

        @MessageField(name = "et")
        public Long endTime;

        @MessageField(name = "pc")
        public Integer participateCount;

        @MessageField(name = "pcl")
        public Integer participateCountLimit;

        @MessageField(name = "status")
        public Integer status;

        @MessageField(name = "ui")
        public ViewUserSimple userInfo;
    }

    @MessageAction(action = RPCAction.musicFestivalPartyQueryInfo)
    public static class MusicFestivalPartyQueryInfoRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.musicFestivalPartyQueryInfo)
    public static class MusicFestivalPartyQueryInfoResponse extends ResponseMessage {
        @MessageField(name = "c")
        public Reward costReward;

        @MessageField(name = "r")
        public List<ViewBoxReward> rewards = new ArrayList<ViewBoxReward>();

        @MessageField(name = "cnt")
        public Integer openCount;

        @MessageField(name = "open_u_l")
        public Integer openPartyLimit;

        @MessageField(name = "a_cnt")
        public Integer allianceOpenCount;

        @MessageField(name = "open_a_l")
        public Integer openPartyAllianceLimit;

        @MessageField(name = "p_j_id")
        public Integer packageJumpId;
    }

    @MessageAction(action = RPCAction.musicFestivalPartyOpen)
    public static class MusicFestivalPartyOpenRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.musicFestivalPartyOpen)
    public static class MusicFestivalPartyOpenResponse extends ResponseMessage {
        @MessageField(name = "pid")
        public Long partyId;

        @MessageField(name = "cnt")
        public Integer openCount;

        @MessageField(name = "open_u_l")
        public Integer openPartyLimit;

        @MessageField(name = "a_cnt")
        public Integer allianceOpenCount;

        @MessageField(name = "open_a_l")
        public Integer openPartyAllianceLimit;
    }

    @MessageAction(action = RPCAction.musicFestivalPartyReward)
    public static class MusicFestivalPartyRewardRequest extends RequestMessage {
        @MessageField(name = "tuid")
        public Long targetUserId;
    }

    @MessageAction(action = RPCAction.musicFestivalPartyReward)
    public static class MusicFestivalPartyRewardResponse extends ResponseMessage {
        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    @MessageAction(action = RPCAction.shareMusicFestivalParty)
    public static class ShareMusicFestivalPartyRequest extends RequestMessage {
        @MessageField(name = "world")
        public Boolean world;

        @MessageField(name = "pid")
        public Long partyId;
    }

    @MessageAction(action = RPCAction.shareMusicFestivalParty)
    public static class ShareMusicFestivalPartyResponse extends ResponseMessage {
        @MessageField(name = "pid")
        public Long partyId;

        @MessageField(name = "sc")
        public Integer shareCount;
    }

    @MessageAction(action = RPCAction.musicFestivalGetPartyList)
    public static class MusicFestivalGetPartyListRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.musicFestivalGetPartyList)
    public static class MusicFestivalGetPartyListResponse extends ResponseMessage {
        @MessageField(name = "pt")
        public List<ViewMusicFestivalParty> parties = new ArrayList<ViewMusicFestivalParty>();

        @MessageField(name = "r_cnt")
        public Integer rewardCount;

        @MessageField(name = "r_cnt_conf")
        public Integer rewardCountConf;
    }

    // ==================== 4. 3091 BlindBoxMusicGame / Rhythm (971300 - 971305) ====================

    /**
     * Matches Activity_BlindBox/data/viewrhythmfinish.txt & musicgame/bbmgcom.txt (1001=B, 1002=A, 1003=S).
     */
    public static class ViewRhythmFinish extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "p")
        public Integer point;

        @MessageField(name = "r_l")
        public List<Reward> rewards = new ArrayList<Reward>();

        @MessageField(name = "prob")
        public List<Integer> probs = new ArrayList<Integer>();
    }

    /**
     * Matches Activity_BlindBox/data/viewrhythmscore.txt & dd_fp_bb_mg_game.txt:510-525.
     * t: 1=once-Perfect, 2=Common, 3=once-Miss, 4=twice-Perfect, 5=twice-Miss.
     */
    public static class ViewRhythmScore extends MessageBase {
        @MessageField(name = "t")
        public Integer type;

        @MessageField(name = "s")
        public Integer score;
    }

    /**
     * Matches Activity_BlindBox/musicgame/bb_mg_mainmodule.txt:51-62 (rate divided by 100 on client).
     */
    public static class ViewRhythmCombo extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "co")
        public Integer combo;

        @MessageField(name = "r")
        public Integer rate;
    }

    /**
     * Matches Activity_BlindBox/data/viewrhythmbeat.txt.
     * bt: 1=once, 2=twice; ty: music track index (1 or 2).
     */
    public static class ViewRhythmBeat extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "ty")
        public Integer type;

        @MessageField(name = "bt")
        public Integer beatType;

        @MessageField(name = "t")
        public Double time;
    }

    /**
     * Matches Activity_BlindBox/data/viewrhythmmusic.txt.
     */
    public static class ViewRhythmMusic extends MessageBase {
        @MessageField(name = "m_id")
        public Integer musicId;

        @MessageField(name = "m_n")
        public String musicName;

        @MessageField(name = "m_p")
        public Integer maxPoints;

        @MessageField(name = "t")
        public Integer times;

        @MessageField(name = "v")
        public Integer volume;
    }

    /**
     * Matches Activity_BlindBox/data/viewrhythmtask.txt & musicgame/dd_fp_bb_mg_task.txt.
     * t_s: 1=in_progress (goBtn), 2=claimable (rewardsBtn + redDot), 3=claimed (recvBtn).
     */
    public static class ViewRhythmTask extends MessageBase {
        @MessageField(name = "t_id")
        public Integer taskId;

        @MessageField(name = "t_ty")
        public Integer taskType;

        @MessageField(name = "t_c")
        public Integer taskCurrent;

        @MessageField(name = "t_req")
        public Integer taskReq;

        @MessageField(name = "t_d")
        public String taskDesc;

        @MessageField(name = "t_j")
        public Integer taskJump;

        @MessageField(name = "t_s")
        public Integer taskStatus;

        @MessageField(name = "r_l")
        public List<Reward> rewardList = new ArrayList<Reward>();
    }

    @MessageAction(action = RPCAction.rhythmQueryInfo)
    public static class RhythmQueryInfoRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.rhythmQueryInfo)
    public static class RhythmQueryInfoResponse extends ResponseMessage {
        @MessageField(name = "f_l")
        public List<ViewRhythmFinish> finishList = new ArrayList<ViewRhythmFinish>();

        @MessageField(name = "r_r_l")
        public List<ActivityRankReward> rankRewardList = new ArrayList<ActivityRankReward>();

        @MessageField(name = "s_l")
        public List<ViewRhythmScore> scoreList = new ArrayList<ViewRhythmScore>();

        @MessageField(name = "c_l")
        public List<ViewRhythmCombo> comboList = new ArrayList<ViewRhythmCombo>();

        @MessageField(name = "c_r")
        public List<Reward> costRewards = new ArrayList<Reward>();

        @MessageField(name = "b_l")
        public List<ViewRhythmBeat> beatList = new ArrayList<ViewRhythmBeat>();

        @MessageField(name = "m_l")
        public List<ViewRhythmMusic> musicList = new ArrayList<ViewRhythmMusic>();

        @MessageField(name = "p_j_id")
        public Integer packageJumpId;

        @MessageField(name = "m_s")
        public Integer maxScore;

        @MessageField(name = "f_r_s")
        public Integer fastScore;
    }

    @MessageAction(action = RPCAction.rhythmStartGame)
    public static class RhythmStartGameRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.rhythmStartGame)
    public static class RhythmStartGameResponse extends ResponseMessage {
        @MessageField(name = "b")
        public Integer musicIndex;
    }

    @MessageAction(action = RPCAction.rhythmFinishGame)
    public static class RhythmFinishGameRequest extends RequestMessage {
        @MessageField(name = "s")
        public Integer score;
    }

    @MessageAction(action = RPCAction.rhythmFinishGame)
    public static class RhythmFinishGameResponse extends ResponseMessage {
        @MessageField(name = "n_r")
        public Boolean newRecord;

        @MessageField(name = "s_r")
        public List<Reward> showRewards = new ArrayList<Reward>();
    }

    @MessageAction(action = RPCAction.rhythmTask)
    public static class RhythmTaskRequest extends RequestMessage {
        @MessageField(name = "o_t")
        public Integer opType; // 0=query, 1=claim

        @MessageField(name = "p")
        public Integer params; // taskId when opType=1
    }

    @MessageAction(action = RPCAction.rhythmTask)
    public static class RhythmTaskResponse extends ResponseMessage {
        @MessageField(name = "t_l")
        public List<ViewRhythmTask> taskList = new ArrayList<ViewRhythmTask>();

        @MessageField(name = "s_r")
        public List<Reward> showRewards = new ArrayList<Reward>();
    }

    @MessageAction(action = RPCAction.rhythmRank)
    public static class RhythmRankRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.rhythmRank)
    public static class RhythmRankResponse extends ResponseMessage {
        @MessageField(name = "r_l")
        public List<ViewUserSimple> rankList = new ArrayList<ViewUserSimple>();

        @MessageField(name = "m_r")
        public ViewUserSimple myRank;
    }

    @MessageAction(action = RPCAction.rhythmAutoGame)
    public static class RhythmAutoGameRequest extends RequestMessage {
        @MessageField(name = "u_c")
        public Integer useCount;
    }

    @MessageAction(action = RPCAction.rhythmAutoGame)
    public static class RhythmAutoGameResponse extends ResponseMessage {
        @MessageField(name = "s_r")
        public List<Reward> showRewards = new ArrayList<Reward>();
    }

    // ==================== 5. 3092 SelectRedPackage / RedEnvelope (971320 - 971322) ====================

    /**
     * Matches Activity_BlindBox/ui/subactivityui_selectredpackage.txt:25-28.
     */
    public static class ViewRedEnvelopePackage extends MessageBase {
        @MessageField(name = "id")
        public Integer id;

        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "b_c")
        public Integer buyCount;

        @MessageField(name = "t_c")
        public Integer totalCount;
    }

    /**
     * Matches Activity_BlindBox/ui/subactivityui_selectredpackage.txt:4-16 & bb_rp_rewarditem.txt.
     * s: 1=locked, 2=claimable, 3=claimed.
     */
    public static class ViewRedEnvelopeMilestone extends MessageBase {
        @MessageField(name = "p")
        public Integer points;

        @MessageField(name = "s_s")
        public Boolean specialShow;

        @MessageField(name = "s")
        public Integer status;

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }

    @MessageAction(action = RPCAction.redEnvelopeQueryInfo)
    public static class RedEnvelopeQueryInfoRequest extends RequestMessage {
    }

    @MessageAction(action = RPCAction.redEnvelopeQueryInfo)
    public static class RedEnvelopeQueryInfoResponse extends ResponseMessage {
        @MessageField(name = "r_e_id")
        public Integer redEnvelopeId;

        @MessageField(name = "c_s")
        public Integer currentScore;

        @MessageField(name = "a_s")
        public Integer alliScore;

        @MessageField(name = "w_s")
        public Integer worldScore;

        @MessageField(name = "p_l")
        public List<ViewRedEnvelopePackage> packageList = new ArrayList<ViewRedEnvelopePackage>();

        @MessageField(name = "m_l")
        public List<ViewRedEnvelopeMilestone> mileStoneList = new ArrayList<ViewRedEnvelopeMilestone>();
    }

    @MessageAction(action = RPCAction.redEnvelopeSetPackage)
    public static class RedEnvelopeSetPackageRequest extends RequestMessage {
        @MessageField(name = "id")
        public Integer redEnvelopeId;
    }

    @MessageAction(action = RPCAction.redEnvelopeSetPackage)
    public static class RedEnvelopeSetPackageResponse extends ResponseMessage {
        @MessageField(name = "r_e_id")
        public Integer redEnvelopeId;
    }

    @MessageAction(action = RPCAction.redEnvelopeMilestoneReward)
    public static class RedEnvelopeMilestoneRewardRequest extends RequestMessage {
        @MessageField(name = "m_s")
        public Integer mileStoneScore;
    }

    @MessageAction(action = RPCAction.redEnvelopeMilestoneReward)
    public static class RedEnvelopeMilestoneRewardResponse extends ResponseMessage {
        @MessageField(name = "m_l")
        public List<ViewRedEnvelopeMilestone> mileStoneList = new ArrayList<ViewRedEnvelopeMilestone>();

        @MessageField(name = "r")
        public List<Reward> rewards = new ArrayList<Reward>();
    }
}
