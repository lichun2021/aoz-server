package com.camelgames.doomsdayserver.rpc.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService.AllianceRechargeRankRow;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService.AllianceRechargeResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService.AllianceRechargeTierView;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService.BlindBoxBoxView;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService.BlindBoxCellView;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService.BlindBoxEliminateView;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService.BlindBoxMilestoneView;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService.BlindBoxRankRow;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService.BlindBoxResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService.GiveFlowerMilestoneView;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService.GiveFlowerResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService.RecallDayView;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService.RecallUsersResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService.SignInBpDayView;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService.SignInBpResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p0.RPCAllianceCumulativeRecharge;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p0.RPCBlindBox;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p0.RPCGiveFlowerMileStone;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p0.RPCNewServerSign;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p0.RPCReturnUser;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.rpc.RPCErrorType;

/**
 * AOZ 1.3.885 Stage 1 (Batch 3 P0) Official RPC Handler.
 * Registers ONLY the 17 newly added action IDs:
 *   - NewServerSign: 830030, 830031
 *   - BlindBox: 971221 - 971227 (971226 blindBoxUpdateCrossScore registered to reject public calls cleanly with err=1002)
 *   - ReturnUser: 971001 - 971003
 *   - GiveFlower MileStone Query: 63101
 *   - AllianceCumulativeRecharge: 971600 - 971603
 *
 * Existing IDs (63000-01, 63100, 63102-12, 71030-31, 830522, 860303-04, 890003) remain
 * in their original handlers to avoid duplicate @RPCMethodAnnotation startup crash.
 */
@RPCAnnotation
public class Batch3P0Handler {

    // ==================== 1. SignInBP / NewServerSign (830030 - 830031) ====================

    private List<RPCNewServerSign.ViewNewServerSignDay> toSignDayViews(SignInBpResult res) {
        List<RPCNewServerSign.ViewNewServerSignDay> list = new ArrayList<RPCNewServerSign.ViewNewServerSignDay>();
        for (SignInBpDayView dv : res.days) {
            RPCNewServerSign.ViewNewServerSignDay v = new RPCNewServerSign.ViewNewServerSignDay();
            v.day = dv.day;
            v.freeRewards = dv.freeRewards;
            v.freeRewardState = dv.freeClaimed ? 3 : (dv.canClaimFree ? 2 : 1);
            v.paidRewards = dv.paidRewards;
            v.paidRewardState = dv.paidClaimed ? 3 : (dv.canClaimPaid ? 2 : 1);
            list.add(v);
        }
        return list;
    }

    @RPCMethodAnnotation
    public RPCNewServerSign.QueryResponse queryNewServerSign(RequestContext context, RPCNewServerSign.QueryRequest request) {
        UserInfo user = context.getUser();
        SignInBpResult res = Stage1GameplayService.instance.querySignInBp(user, 0L);
        RPCNewServerSign.QueryResponse resp = new RPCNewServerSign.QueryResponse();
        resp.unlockPayment = res.bpUnlocked;
        resp.resignDays = res.resignDays;
        resp.viewList = toSignDayViews(res);
        resp.payRewards = res.days.isEmpty() ? Collections.<Reward> emptyList() : res.days.get(res.days.size() - 1).paidRewards;
        resp.signRewards = res.days.isEmpty() ? Collections.<Reward> emptyList() : res.days.get(0).freeRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCNewServerSign.ClaimResponse claimNewServerSign(RequestContext context, RPCNewServerSign.ClaimRequest request) {
        UserInfo user = context.getUser();
        int day = (request != null && request.signDay != null) ? request.signDay.intValue() : 0;
        SignInBpResult res = Stage1GameplayService.instance.claimNewServerSignRpc(user, day);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCNewServerSign.ClaimResponse resp = new RPCNewServerSign.ClaimResponse();
        resp.unlockPayment = res.bpUnlocked;
        resp.resignDays = res.resignDays;
        resp.viewList = toSignDayViews(res);
        resp.showRewards = res.grantedRewards;
        resp.rewardList = res.grantedRewards;
        return resp;
    }

    // ==================== 2. BlindBox (971221 - 971227) ====================

    private List<RPCBlindBox.ViewBlindBoxGrid> toGridViews(List<BlindBoxCellView> cells) {
        List<RPCBlindBox.ViewBlindBoxGrid> list = new ArrayList<RPCBlindBox.ViewBlindBoxGrid>();
        for (BlindBoxCellView c : cells) {
            RPCBlindBox.ViewBlindBoxGrid v = new RPCBlindBox.ViewBlindBoxGrid();
            v.id = c.pos;
            v.x = c.x;
            v.y = c.y;
            v.color = c.color;
            v.status = c.status;
            v.effectType = 0;
            list.add(v);
        }
        return list;
    }

    private List<RPCBlindBox.ViewBlindBoxMilestone> toMilestoneViews(BlindBoxResult res) {
        List<RPCBlindBox.ViewBlindBoxMilestone> list = new ArrayList<RPCBlindBox.ViewBlindBoxMilestone>();
        for (BlindBoxMilestoneView mv : res.milestones) {
            RPCBlindBox.ViewBlindBoxMilestone v = new RPCBlindBox.ViewBlindBoxMilestone();
            v.id = mv.idx;
            v.scoreId = mv.idx;
            v.point = mv.point;
            v.status = mv.claimed ? 2 : (mv.canClaim ? 1 : 0);
            v.rewards = mv.rewards;
            v.specialTip = (mv.idx == res.milestones.size());
            list.add(v);
        }
        return list;
    }

    private List<RPCBlindBox.ViewBlindBoxBox> toBoxViews(List<BlindBoxBoxView> boxes) {
        List<RPCBlindBox.ViewBlindBoxBox> list = new ArrayList<RPCBlindBox.ViewBlindBoxBox>();
        for (BlindBoxBoxView bv : boxes) {
            RPCBlindBox.ViewBlindBoxBox v = new RPCBlindBox.ViewBlindBoxBox();
            v.id = bv.id;
            v.count = bv.count;
            v.iconRes = "BlindBox_box0" + bv.id;
            v.rewards = bv.rewards;
            v.tag = 0;
            v.prob = 25;
            list.add(v);
        }
        return list;
    }

    @RPCMethodAnnotation
    public RPCBlindBox.QueryResponse blindBoxQueryInfo(RequestContext context, RPCBlindBox.QueryRequest request) {
        UserInfo user = context.getUser();
        BlindBoxResult res = Stage1GameplayService.instance.queryBlindBox(user, 0L);
        RPCBlindBox.QueryResponse resp = new RPCBlindBox.QueryResponse();
        resp.luckyColor = res.luckyColor;
        resp.totalScore = res.score;
        resp.minCostCount = 1;
        resp.rankMinScore = 100;
        resp.grids = toGridViews(res.grid);
        resp.milestones = toMilestoneViews(res);
        resp.boxes = toBoxViews(res.boxes);
        resp.boxRewardRecord = new ArrayList<Reward>();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBlindBox.SetColorResponse blindBoxSetColor(RequestContext context, RPCBlindBox.SetColorRequest request) {
        UserInfo user = context.getUser();
        Integer c = (request != null) ? request.color : null;
        BlindBoxResult res = Stage1GameplayService.instance.setBlindBoxColor(user, 0L, c);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCBlindBox.SetColorResponse resp = new RPCBlindBox.SetColorResponse();
        resp.luckyColor = res.luckyColor;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBlindBox.FillGridResponse blindBoxFillGrid(RequestContext context, RPCBlindBox.FillGridRequest request) {
        UserInfo user = context.getUser();
        int num = (request != null && request.num != null) ? request.num.intValue() : 0;
        if (num <= 0) {
            BlindBoxResult cur = Stage1GameplayService.instance.queryBlindBox(user, 0L);
            int emptyCount = 0;
            for (BlindBoxCellView c : cur.grid) {
                if (c.status == 0) emptyCount++;
            }
            num = (emptyCount > 0) ? emptyCount : 9;
        }
        BlindBoxResult res = Stage1GameplayService.instance.fillBlindBoxGrid(user, 0L, num);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCBlindBox.FillGridResponse resp = new RPCBlindBox.FillGridResponse();
        resp.luckyColor = res.luckyColor;
        resp.totalScore = res.score;
        resp.addScore = res.addScore;
        resp.minCostCount = 1;
        resp.grids = toGridViews(res.grid);
        resp.filled = toGridViews(res.filled);
        resp.eliminates = new ArrayList<RPCBlindBox.ViewBlindBoxEliminate>();
        for (BlindBoxEliminateView ev : res.eliminates) {
            RPCBlindBox.ViewBlindBoxEliminate ve = new RPCBlindBox.ViewBlindBoxEliminate();
            ve.resultType = ev.resultType;
            ve.score = ev.score;
            ve.boxId = ev.boxId;
            ve.group = toGridViews(ev.group);
            resp.eliminates.add(ve);
        }
        resp.milestones = toMilestoneViews(res);
        resp.boxes = toBoxViews(res.boxes);
        resp.addBoxes = toBoxViews(res.addBoxes);
        resp.boxRewardRecord = new ArrayList<Reward>();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBlindBox.MilestoneRewardResponse blindBoxMilestoneReward(RequestContext context, RPCBlindBox.MilestoneRewardRequest request) {
        UserInfo user = context.getUser();
        int pt = (request != null && request.point != null) ? request.point.intValue() : 0;
        BlindBoxResult res = Stage1GameplayService.instance.claimBlindBoxMilestone(user, 0L, pt);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCBlindBox.MilestoneRewardResponse resp = new RPCBlindBox.MilestoneRewardResponse();
        resp.milestones = toMilestoneViews(res);
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBlindBox.CrossRankResponse blindBoxCrossRank(RequestContext context, RPCBlindBox.CrossRankRequest request) {
        UserInfo user = context.getUser();
        BlindBoxResult res = Stage1GameplayService.instance.queryBlindBoxRank(user, 0L);
        RPCBlindBox.ViewBlindBoxCrossRank cr = new RPCBlindBox.ViewBlindBoxCrossRank();
        cr.list = new ArrayList<RPCBlindBox.ViewBlindBoxRankUser>();
        for (BlindBoxRankRow rr : res.ranks) {
            RPCBlindBox.ViewBlindBoxRankUser u = new RPCBlindBox.ViewBlindBoxRankUser();
            u.uid = rr.uid;
            u.id = rr.uid;
            u.nick = rr.name;
            u.serverId = ConstantConfig.server_id;
            u.rankIndex = rr.rank;
            u.score = rr.score;
            cr.list.add(u);
        }
        if (res.selfRank != null) {
            RPCBlindBox.ViewBlindBoxRankUser su = new RPCBlindBox.ViewBlindBoxRankUser();
            su.uid = res.selfRank.uid;
            su.id = res.selfRank.uid;
            su.nick = res.selfRank.name;
            su.serverId = ConstantConfig.server_id;
            su.rankIndex = res.selfRank.rank;
            su.score = res.selfRank.score;
            cr.self = su;
        }
        RPCBlindBox.CrossRankResponse resp = new RPCBlindBox.CrossRankResponse();
        resp.rank = cr;
        return resp;
    }

    // 971226 (blindBoxUpdateCrossScore) is internal-only per serverapi.txt:1507; reject public calls cleanly via ErrorDataError (1002) without NPE/ThreadLocal leak.
    @RPCMethodAnnotation
    public RPCBlindBox.UpdateCrossScoreResponse blindBoxUpdateCrossScore(RequestContext context, RPCBlindBox.UpdateCrossScoreRequest request) {
        Assertion.isTrue(false, RPCErrorType.ErrorDataError, "blindBoxUpdateCrossScore is internal only");
        return new RPCBlindBox.UpdateCrossScoreResponse();
    }

    @RPCMethodAnnotation
    public RPCBlindBox.OpenRewardBoxResponse blindBoxOpenRewardBox(RequestContext context, RPCBlindBox.OpenRewardBoxRequest request) {
        UserInfo user = context.getUser();
        int id = (request != null && request.id != null) ? request.id.intValue() : 0;
        BlindBoxResult res = Stage1GameplayService.instance.openBlindBoxRewardBox(user, 0L, id);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCBlindBox.OpenRewardBoxResponse resp = new RPCBlindBox.OpenRewardBoxResponse();
        resp.rewards = res.grantedRewards;
        resp.boxes = toBoxViews(res.boxes);
        resp.boxRewardRecord = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCBlindBox.MultipleConsumeBpPanelResponse multipleConsumeBpPanel(
            RequestContext context, RPCBlindBox.MultipleConsumeBpPanelRequest request) {
        UserInfo user = context.getUser();
        BlindBoxResult bb = Stage1GameplayService.instance.queryBlindBox(user, 0L);
        int bpMask = Stage1GameplayService.instance.getBlindBoxMultipleConsumeBpMask(user.getId());
        boolean hasBp1 = (bpMask & 1) != 0;
        boolean hasBp2 = (bpMask & 2) != 0;
        int exp = (bb != null) ? Math.max(0, bb.score) : 0;
        int curLvl = Math.min(10, Math.max(1, 1 + (exp / 100)));

        List<RPCBlindBox.ViewMultipleConsumeBpLevel> levels = new ArrayList<RPCBlindBox.ViewMultipleConsumeBpLevel>();
        for (int lv = 1; lv <= 10; lv++) {
            int needExp = lv * 100;
            boolean reached = (lv <= curLvl);
            RPCBlindBox.ViewMultipleConsumeBpLevel row = new RPCBlindBox.ViewMultipleConsumeBpLevel();
            row.level = Integer.valueOf(lv);
            row.needExp = Integer.valueOf(needExp);
            row.freeState = Integer.valueOf(reached ? 2 : 1);
            row.bp1State = Integer.valueOf((hasBp1 && reached) ? 2 : 1);
            row.bp2State = Integer.valueOf((hasBp2 && reached) ? 2 : 1);
            row.freeRewards = Arrays.asList(
                    new Reward(GlobalType.freeMojo.id(), 0, 50 + lv * 20),
                    new Reward(67240022, 1, 1 + (lv / 3)));
            row.bp1Rewards = Arrays.asList(
                    new Reward(Stage1GameplayService.ITEM_BLINDBOX_COIN, 0, 2 + (lv / 2)),
                    new Reward(67240179, 0, 1 + (lv / 4)));
            row.bp2Rewards = Arrays.asList(
                    new Reward(Stage1GameplayService.ITEM_BLINDBOX_COIN, 0, 5 + lv),
                    new Reward(67240179, 0, 2 + (lv / 3)),
                    new Reward(GlobalType.freeMojo.id(), 0, 100 * lv));
            levels.add(row);
        }

        RPCBlindBox.MultipleConsumeBpPanelResponse resp = new RPCBlindBox.MultipleConsumeBpPanelResponse();
        resp.exp = Integer.valueOf(exp);
        resp.curLevel = Integer.valueOf(curLvl);
        resp.hasBuyBp1 = Boolean.valueOf(hasBp1);
        resp.hasBuyBp2 = Boolean.valueOf(hasBp2);
        resp.cultivateItemGid = Integer.valueOf(Stage1GameplayService.ITEM_BLINDBOX_COIN);
        resp.jumpActivityData = Collections.<RPCBlindBox.ViewMultipleConsumeJump> emptyList();
        resp.levels = levels;
        return resp;
    }

    // ==================== 3. RecallUsers / ReturnUser (971001 - 971003) ====================

    @RPCMethodAnnotation
    public RPCReturnUser.AcceptResponse returnUserAccept(RequestContext context, RPCReturnUser.AcceptRequest request) {
        UserInfo user = context.getUser();
        RecallUsersResult res = Stage1GameplayService.instance.acceptRecall(user, 0L);
        RPCReturnUser.AcceptResponse resp = new RPCReturnUser.AcceptResponse();
        resp.accepted = res.accepted;
        resp.currentIndex = res.currentIndex;
        resp.canGetReward = res.canClaim;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCReturnUser.QueryResponse returnUserQueryInfo(RequestContext context, RPCReturnUser.QueryRequest request) {
        UserInfo user = context.getUser();
        RecallUsersResult res = Stage1GameplayService.instance.queryRecall(user, 0L);
        RPCReturnUser.ViewRecallRewards vr = new RPCReturnUser.ViewRecallRewards();
        vr.rewards = new ArrayList<Reward>();
        vr.newRewards = new ArrayList<Reward>();
        for (RecallDayView dv : res.days) {
            if (!dv.rewards.isEmpty()) {
                vr.rewards.add(dv.rewards.get(0));
                vr.newRewards.add(dv.rewards.get(0));
            }
        }
        RPCReturnUser.QueryResponse resp = new RPCReturnUser.QueryResponse();
        resp.rewards = vr;
        resp.oldUserId = user.getId();
        resp.newUserId = user.getId();
        resp.currentIndex = res.currentIndex;
        resp.otherIndex = 0;
        resp.newServerId = (res.newServerId > 0) ? res.newServerId : ConstantConfig.server_id;
        resp.oldServerId = ConstantConfig.server_id;
        resp.canGetReward = res.canClaim;
        resp.desc = "老战友归来，连续7天领取丰厚回归补给！";
        return resp;
    }

    @RPCMethodAnnotation
    public RPCReturnUser.SignRewardResponse returnUserSignReward(RequestContext context, RPCReturnUser.SignRewardRequest request) {
        UserInfo user = context.getUser();
        RecallUsersResult res = Stage1GameplayService.instance.signRecall(user, 0L, null);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCReturnUser.SignRewardResponse resp = new RPCReturnUser.SignRewardResponse();
        resp.currentIndex = res.currentIndex;
        resp.canGetReward = res.canClaim;
        resp.grantedRewards = res.grantedRewards;
        return resp;
    }

    // ==================== 4. GiveFlower MileStone Query (63101 ONLY) ====================

    @RPCMethodAnnotation
    public RPCGiveFlowerMileStone.Response fifthAnniversaryGiveFlowerMileStone(RequestContext context,
            RPCGiveFlowerMileStone.Request request) {
        UserInfo user = context.getUser();
        GiveFlowerResult res = Stage1GameplayService.instance.queryGiveFlower(user, 0L);
        RPCGiveFlowerMileStone.ViewLevelReward vlr = new RPCGiveFlowerMileStone.ViewLevelReward();
        int curLv = 0;
        int nextFull = 0;
        vlr.list = new ArrayList<RPCGiveFlowerMileStone.ViewMilestoneItem>();
        for (GiveFlowerMilestoneView mv : res.milestones) {
            if (res.sendScore >= mv.threshold) {
                curLv = mv.level;
            } else if (nextFull == 0) {
                nextFull = mv.threshold;
            }
            RPCGiveFlowerMileStone.ViewMilestoneItem item = new RPCGiveFlowerMileStone.ViewMilestoneItem();
            item.level = mv.level;
            item.status = mv.claimed ? 2 : (mv.canClaim ? 1 : 3);
            item.rewards = mv.rewards;
            item.isNew = false;
            item.shineRewards = Collections.<Reward> emptyList();
            vlr.list.add(item);
        }
        vlr.currentLevel = curLv;
        vlr.currentFullExp = nextFull;
        vlr.currentExp = res.sendScore;

        RPCGiveFlowerMileStone.Response resp = new RPCGiveFlowerMileStone.Response();
        resp.mileStone = vlr;
        return resp;
    }

    // ==================== 5. AllianceCumulativeRecharge (971600 - 971603) ====================

    @RPCMethodAnnotation
    public RPCAllianceCumulativeRecharge.QueryResponse queryAllianceCumulativeRecharge(RequestContext context,
            RPCAllianceCumulativeRecharge.QueryRequest request) {
        UserInfo user = context.getUser();
        AllianceRechargeResult res = Stage1GameplayService.instance.queryAllianceRecharge(user, 0L);
        RPCAllianceCumulativeRecharge.QueryResponse resp = new RPCAllianceCumulativeRecharge.QueryResponse();
        resp.allianceLevel = res.allianceLevel;
        resp.allianceScore = res.allianceScore;
        resp.personalScore = res.personalScore;
        resp.allianceTotalScore = res.allianceScore;
        resp.rate = 10;
        resp.openLevel = 1;
        resp.cityGid = 68091907;
        resp.flagGid = 68157443;
        resp.allianceRewards = new ArrayList<RPCAllianceCumulativeRecharge.ViewAllianceReward>();
        for (AllianceRechargeTierView tv : res.allianceRewards) {
            RPCAllianceCumulativeRecharge.ViewAllianceReward v = new RPCAllianceCumulativeRecharge.ViewAllianceReward();
            v.level = tv.lv;
            v.alliancePoints = tv.threshold;
            v.boostGid = 68091907;
            v.status = tv.claimed ? 2 : (tv.canClaim ? 1 : 0);
            v.isNew = false;
            v.show = true;
            v.rewards = tv.rewards;
            resp.allianceRewards.add(v);
        }
        resp.userRewards = new ArrayList<RPCAllianceCumulativeRecharge.ViewUserReward>();
        for (AllianceRechargeTierView tv : res.personalRewards) {
            RPCAllianceCumulativeRecharge.ViewUserReward v = new RPCAllianceCumulativeRecharge.ViewUserReward();
            v.userPoints = tv.threshold;
            v.status = tv.claimed ? 2 : (tv.canClaim ? 1 : 0);
            v.isNew = false;
            v.show = true;
            v.rewards = tv.rewards;
            resp.userRewards.add(v);
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCAllianceCumulativeRecharge.ClaimResponse claimAllianceCumulativeRechargeReward(RequestContext context,
            RPCAllianceCumulativeRecharge.ClaimRequest request) {
        UserInfo user = context.getUser();
        int lv = (request != null && request.level != null) ? request.level.intValue() : 0;
        int pa = (request != null && request.param != null) ? request.param.intValue() : 0;
        AllianceRechargeResult res = Stage1GameplayService.instance.claimAllianceRechargeReward(user, 0L, lv, pa);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCAllianceCumulativeRecharge.ClaimResponse resp = new RPCAllianceCumulativeRecharge.ClaimResponse();
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCAllianceCumulativeRecharge.RankResponse queryAllianceCumulativeRechargeRank(RequestContext context,
            RPCAllianceCumulativeRecharge.RankRequest request) {
        UserInfo user = context.getUser();
        AllianceRechargeResult res = Stage1GameplayService.instance.queryAllianceRechargeRank(user, 0L);
        RPCAllianceCumulativeRecharge.RankResponse resp = new RPCAllianceCumulativeRecharge.RankResponse();
        resp.ranks = new ArrayList<RPCAllianceCumulativeRecharge.ViewRankUser>();
        resp.thumbStatuses = new ArrayList<Boolean>();
        resp.thumbCounts = new ArrayList<Integer>();
        for (AllianceRechargeRankRow rr : res.ranks) {
            RPCAllianceCumulativeRecharge.ViewRankUser vu = new RPCAllianceCumulativeRecharge.ViewRankUser();
            vu.id = rr.uid;
            vu.uid = rr.uid;
            vu.nick = rr.name;
            vu.score = rr.score;
            vu.nameEffect = 0;
            vu.likesCount = rr.thumbCount;
            resp.ranks.add(vu);
            resp.thumbStatuses.add(rr.thumbedByMe);
            resp.thumbCounts.add(rr.thumbCount);
            if (rr.uid == user.getId()) {
                resp.self = vu;
            }
        }
        resp.buffBonus = 0.05;
        resp.count = resp.ranks.size();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCAllianceCumulativeRecharge.ThumbResponse allianceCumulativeRechargeRankThumb(RequestContext context,
            RPCAllianceCumulativeRecharge.ThumbRequest request) {
        UserInfo user = context.getUser();
        long tid = (request != null && request.thumbUserId != null) ? request.thumbUserId.longValue() : 0L;
        AllianceRechargeResult res = Stage1GameplayService.instance.thumbAllianceRechargeRank(user, 0L, tid);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCAllianceCumulativeRecharge.ThumbResponse resp = new RPCAllianceCumulativeRecharge.ThumbResponse();
        resp.rewards = res.grantedRewards;
        return resp;
    }
}
