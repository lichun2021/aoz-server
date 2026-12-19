package com.camelgames.doomsdayserver.rpc.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService;
import com.camelgames.doomsdayserver.gameplay13885.Stage2GameplayService;
import com.camelgames.doomsdayserver.gameplay13885.Stage2GameplayService.AdjutantLotteryResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage2GameplayService.AdjutantRankRow;
import com.camelgames.doomsdayserver.gameplay13885.Stage2GameplayService.CollectionItemView;
import com.camelgames.doomsdayserver.gameplay13885.Stage2GameplayService.CollectionResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage2GameplayService.HeroBondView;
import com.camelgames.doomsdayserver.gameplay13885.Stage2GameplayService.HeroBondsResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage2GameplayService.MagicBoardCellView;
import com.camelgames.doomsdayserver.gameplay13885.Stage2GameplayService.MagicHandbookView;
import com.camelgames.doomsdayserver.gameplay13885.Stage2GameplayService.MagicOrderView;
import com.camelgames.doomsdayserver.gameplay13885.Stage2GameplayService.MagicScoreRewardView;
import com.camelgames.doomsdayserver.gameplay13885.Stage2GameplayService.MagicWorkshopResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage2GameplayService.WarplaneEquipView;
import com.camelgames.doomsdayserver.gameplay13885.Stage2GameplayService.WarplaneResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage2GameplayService.WarplaneSkillView;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p1.RPCCollection;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p1.RPCHeroBonds;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p1.RPCHeroLotteryRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p1.RPCMagicWorkshop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p1.RPCWarplaneWingman;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;

/**
 * AOZ 1.3.885 Stage 2 (Batch 3 P1) Official RPC Handler.
 * Registers ONLY the 23 newly added action IDs:
 *   - Collection: 971201 - 971209
 *   - Warplane Wingman: 62012 - 62013
 *   - Hero Bonds: 970700 - 970701
 *   - Adjutant Lottery Rank: 930133
 *   - Magic Workshop: 971350 - 971358
 *
 * Existing IDs (62000-06, 62010-11, 930130-32) remain in FighterHandler /
 * HeroLotteryActivityHandler to prevent duplicate @RPCMethodAnnotation startup crash.
 */
@RPCAnnotation
public class Batch3P1Handler {

    // ==================== 6. Collection (971201 - 971209) ====================

    @RPCMethodAnnotation
    public RPCCollection.RecruitResponse recruitCollection(RequestContext context, RPCCollection.RecruitRequest request) {
        UserInfo user = context.getUser();
        boolean isCommon = (request != null && request.commonRecruit != null) ? request.commonRecruit.booleanValue() : true;
        boolean isMulti = (request != null && request.multiRecruit != null) && request.multiRecruit.booleanValue();
        CollectionResult res = Stage2GameplayService.instance.recruitCollection(
                user, isCommon ? 1 : 2, isMulti ? 10 : 1);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCCollection.RecruitResponse resp = new RPCCollection.RecruitResponse();
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCCollection.StarUpResponse starUpCollection(RequestContext context, RPCCollection.StarUpRequest request) {
        UserInfo user = context.getUser();
        int gid = (request != null && request.collectionGid != null) ? request.collectionGid.intValue() : 0;
        CollectionResult res = Stage2GameplayService.instance.starUpCollection(user, gid);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCCollection.StarUpResponse resp = new RPCCollection.StarUpResponse();
        resp.gid = gid;
        resp.star = 1;
        resp.starStage = 0;
        for (CollectionItemView iv : res.items) {
            if (iv.gid == gid) {
                resp.star = iv.star;
                break;
            }
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCCollection.SelectWishResponse selectCollectionWish(RequestContext context, RPCCollection.SelectWishRequest request) {
        UserInfo user = context.getUser();
        int wgid = (request != null && request.wishGid != null) ? request.wishGid.intValue() : 0;
        CollectionResult res = Stage2GameplayService.instance.selectCollectionWish(user, wgid);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCCollection.SelectWishResponse resp = new RPCCollection.SelectWishResponse();
        resp.wishGid = res.wishGid;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCCollection.RewardWishResponse rewardCollectionWish(RequestContext context, RPCCollection.RewardWishRequest request) {
        UserInfo user = context.getUser();
        int wgid = (request != null && request.wishGid != null) ? request.wishGid.intValue() : 0;
        CollectionResult res = Stage2GameplayService.instance.claimCollectionWishReward(user, wgid);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCCollection.RewardWishResponse resp = new RPCCollection.RewardWishResponse();
        resp.rewards = res.grantedRewards;
        resp.wishCount = res.wishProgress;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCCollection.SelectSkinResponse selectCollectionSkin(RequestContext context, RPCCollection.SelectSkinRequest request) {
        UserInfo user = context.getUser();
        int sgid = (request != null && request.skinGid != null) ? request.skinGid.intValue() : 0;
        int wtype = (request != null && request.warriorType != null) ? request.warriorType.intValue() : 1;
        CollectionResult res = Stage2GameplayService.instance.setCollectionSkin(user, sgid, 0);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCCollection.SelectSkinResponse resp = new RPCCollection.SelectSkinResponse();
        resp.warriorType = wtype;
        resp.skinGid = sgid;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCCollection.SetSkinInBattleResponse setCollectionSkinInBattle(RequestContext context, RPCCollection.SetSkinInBattleRequest request) {
        UserInfo user = context.getUser();
        int sgid = (request != null && request.skinGid != null) ? request.skinGid.intValue() : 0;
        int wtype = (request != null && request.warriorType != null) ? request.warriorType.intValue() : 1;
        int tp = (request != null && request.type != null) ? request.type.intValue() : 1;
        CollectionResult res = Stage2GameplayService.instance.setCollectionSkin(user, sgid, tp);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCCollection.SetSkinInBattleResponse resp = new RPCCollection.SetSkinInBattleResponse();
        resp.warriorType = wtype;
        resp.skinGid = sgid;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCCollection.ShareResponse shareCollection(RequestContext context, RPCCollection.ShareRequest request) {
        RPCCollection.ShareResponse resp = new RPCCollection.ShareResponse();
        resp.rewards = Collections.<Reward> emptyList();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCCollection.LimitRecruitResponse limitRecruitCollection(RequestContext context, RPCCollection.LimitRecruitRequest request) {
        UserInfo user = context.getUser();
        boolean isMulti = (request != null && request.multiRecruit != null) && request.multiRecruit.booleanValue();
        com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.LimitRecruitResult res =
                com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.limitRecruitCollection(user, isMulti);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCCollection.LimitRecruitResponse resp = new RPCCollection.LimitRecruitResponse();
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCCollection.LimitRecruitInfoResponse limitRecruitInfo(RequestContext context, RPCCollection.LimitRecruitInfoRequest request) {
        UserInfo user = context.getUser();
        com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.LimitRecruitResult res =
                com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.limitRecruitInfo(user);
        RPCCollection.LimitRecruitInfoResponse resp = new RPCCollection.LimitRecruitInfoResponse();
        resp.open = Boolean.valueOf(res.open);
        resp.endTime = Long.valueOf(res.endTime);
        resp.itemGid = Integer.valueOf(res.itemGid);
        resp.guaranteeCount = Integer.valueOf(res.guaranteeCount);
        resp.guaranteeMax = Integer.valueOf(res.guaranteeMax);
        resp.itemCount = Integer.valueOf(res.itemCount);
        resp.info = com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.toLimitRecruitView(res);
        return resp;
    }

    // ==================== 7. Warplane Wingman (62012 - 62013 ONLY) ====================

    @RPCMethodAnnotation
    public RPCWarplaneWingman.EquipUpgradeResponse fighterEquipUpgrade(RequestContext context, RPCWarplaneWingman.EquipUpgradeRequest request) {
        return WarplaneExtHandler.instance.fighterEquipUpgrade(context, request);
    }

    @RPCMethodAnnotation
    public RPCWarplaneWingman.SkillUpgradeResponse fighterEquipSkillUpgrade(RequestContext context, RPCWarplaneWingman.SkillUpgradeRequest request) {
        return WarplaneExtHandler.instance.fighterEquipSkillUpgrade(context, request);
    }

    // ==================== 8. Hero Bonds (970700 - 970701) ====================

    @RPCMethodAnnotation
    public RPCHeroBonds.PanelResponse collectStarHeroPanel(RequestContext context, RPCHeroBonds.PanelRequest request) {
        UserInfo user = context.getUser();
        HeroBondsResult res = Stage2GameplayService.instance.queryHeroBonds(user, 0L);
        RPCHeroBonds.PanelResponse resp = new RPCHeroBonds.PanelResponse();
        boolean allClaimed = true;
        resp.starHeroList = new ArrayList<RPCHeroBonds.ViewStarHeroDetail>();
        resp.showRewards = new ArrayList<Reward>();
        HeroBondView featured = null;
        for (HeroBondView bv : res.bonds) {
            if (!bv.rewardClaimed) allClaimed = false;
            if (resp.showRewards.isEmpty() && bv.rewards != null) {
                resp.showRewards.addAll(bv.rewards);
            }
            if (bv.heroGids != null && bv.heroGids.size() == 3) {
                featured = bv;
            }
        }
        // Return exactly 3 featured heroes matching DD_FP_HeroBonds Refresh3Hero spotlight
        java.util.LinkedHashSet<Integer> seen = new java.util.LinkedHashSet<Integer>();
        if (featured != null) {
            for (Integer hgid : featured.heroGids) {
                if (resp.starHeroList.size() >= 3) break;
                if (seen.add(hgid)) {
                    RPCHeroBonds.ViewStarHeroDetail d = new RPCHeroBonds.ViewStarHeroDetail();
                    d.heroGid = hgid;
                    d.jumpType = Integer.valueOf(1);
                    d.requireFulfill = Boolean.valueOf(featured.activated);
                    d.requireStar = Integer.valueOf(Math.max(1, featured.star));
                    resp.starHeroList.add(d);
                }
            }
        }
        for (HeroBondView bv : res.bonds) {
            if (resp.starHeroList.size() >= 3) break;
            for (Integer hgid : bv.heroGids) {
                if (resp.starHeroList.size() >= 3) break;
                if (seen.add(hgid)) {
                    RPCHeroBonds.ViewStarHeroDetail d = new RPCHeroBonds.ViewStarHeroDetail();
                    d.heroGid = hgid;
                    d.jumpType = Integer.valueOf(1);
                    d.requireFulfill = Boolean.valueOf(bv.activated);
                    d.requireStar = Integer.valueOf(Math.max(1, bv.star));
                    resp.starHeroList.add(d);
                }
            }
        }
        resp.takeReward = Boolean.valueOf(allClaimed);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCHeroBonds.TakeRewardResponse collectStarHeroTakeReward(RequestContext context, RPCHeroBonds.TakeRewardRequest request) {
        UserInfo user = context.getUser();
        HeroBondsResult res = Stage2GameplayService.instance.takeHeroBondReward(user, 0L, 0);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCHeroBonds.TakeRewardResponse resp = new RPCHeroBonds.TakeRewardResponse();
        resp.showRewards = res.grantedRewards;
        resp.takeReward = Boolean.TRUE;
        return resp;
    }

    // ==================== 9. Adjutant Lottery Rank (930133 ONLY) ====================

    @RPCMethodAnnotation
    public RPCHeroLotteryRank.RankResponse heroLotteryRank(RequestContext context, RPCHeroLotteryRank.RankRequest request) {
        UserInfo user = context.getUser();
        AdjutantLotteryResult res = Stage2GameplayService.instance.queryAdjutantRank(user, 0L);
        RPCHeroLotteryRank.RankResponse resp = new RPCHeroLotteryRank.RankResponse();
        resp.ranks = new ArrayList<ViewUserSimple>();
        for (AdjutantRankRow rr : res.ranks) {
            ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(rr.uid);
            if (vus == null) {
                vus = new ViewUserSimple();
                vus.id = rr.uid;
                vus.name = rr.name;
            }
            resp.ranks.add(vus);
            if (rr.uid == user.getId()) {
                resp.selfRank = vus;
            }
        }
        if (resp.selfRank == null) {
            resp.selfRank = ViewService.instance.createSimplestUserInfoView(user.getId());
        }
        return resp;
    }

    // ==================== 10. Magic Workshop (971350 - 971358) ====================

    private RPCMagicWorkshop.ViewMergeGameDetail toMagicDetail(MagicWorkshopResult res) {
        RPCMagicWorkshop.ViewMergeGameDetail d = new RPCMagicWorkshop.ViewMergeGameDetail();
        d.bpTip = Integer.valueOf(0);
        d.nextStaminaTime = Long.valueOf(0L);
        d.score = Integer.valueOf(res.score);
        d.scoreTip = Integer.valueOf(0);
        d.stamina = Integer.valueOf(res.stamina);
        d.leftDailyStamina = Integer.valueOf(100);
        d.itemRewards = new ArrayList<RPCMagicWorkshop.ViewMergeGameItemReward>();
        for (MagicHandbookView hv : res.handbook) {
            RPCMagicWorkshop.ViewMergeGameItemReward ir = new RPCMagicWorkshop.ViewMergeGameItemReward();
            ir.gid = Integer.valueOf(hv.gid);
            ir.level = Integer.valueOf(hv.level);
            ir.status = Integer.valueOf(hv.claimed ? 2 : (hv.unlocked ? 1 : 0));
            d.itemRewards.add(ir);
        }
        d.scoreList = new ArrayList<RPCMagicWorkshop.ViewMergeGameScoreReward>();
        for (MagicScoreRewardView sv : res.scoreRewards) {
            RPCMagicWorkshop.ViewMergeGameScoreReward sr = new RPCMagicWorkshop.ViewMergeGameScoreReward();
            sr.dNew = "";
            sr.score = Integer.valueOf(sv.score);
            sr.status = Integer.valueOf(sv.claimed ? 2 : (sv.canClaim ? 1 : 0));
            sr.rewards = sv.rewards;
            d.scoreList.add(sr);
        }
        return d;
    }

    private RPCMagicWorkshop.ViewMergeGameLevel toMagicLevel(MagicWorkshopResult res) {
        RPCMagicWorkshop.ViewMergeGameLevel lvl = new RPCMagicWorkshop.ViewMergeGameLevel();
        lvl.level = Integer.valueOf(res.masteryLv + 1);
        lvl.allCells = new ArrayList<RPCMagicWorkshop.ViewMergeGameCell>();
        for (MagicBoardCellView cv : res.board) {
            RPCMagicWorkshop.ViewMergeGameCell cell = new RPCMagicWorkshop.ViewMergeGameCell();
            cell.gid = Integer.valueOf(cv.gid);
            cell.lvl = Integer.valueOf(cv.level);
            cell.status = Integer.valueOf(1);
            cell.x = Integer.valueOf(cv.cell % 4);
            cell.y = Integer.valueOf(cv.cell / 4);
            cell.rewards = Collections.<Reward> emptyList();
            lvl.allCells.add(cell);
        }
        lvl.orders = new ArrayList<RPCMagicWorkshop.ViewMergeGameOrder>();
        for (MagicOrderView ov : res.orders) {
            if (!ov.completed) {
                RPCMagicWorkshop.ViewMergeGameOrder ord = new RPCMagicWorkshop.ViewMergeGameOrder();
                ord.id = Integer.valueOf(ov.orderId);
                ord.quality = Integer.valueOf(1);
                ord.score = Integer.valueOf(ov.rewardScore);
                ord.status = Integer.valueOf(ov.canDeliver ? 1 : 0);
                List<Integer> tar = new ArrayList<Integer>();
                tar.add(Integer.valueOf(ov.reqGid));
                tar.add(Integer.valueOf(ov.reqLevel));
                ord.target = tar;
                lvl.orders.add(ord);
            }
        }
        return lvl;
    }

    @RPCMethodAnnotation
    public RPCMagicWorkshop.PanelResponse mergeGamePanel(RequestContext context, RPCMagicWorkshop.PanelRequest request) {
        UserInfo user = context.getUser();
        MagicWorkshopResult res = Stage2GameplayService.instance.queryMagicWorkshop(user, 0L);
        RPCMagicWorkshop.PanelResponse resp = new RPCMagicWorkshop.PanelResponse();
        resp.success = true;
        resp.error = 0;
        resp.detail = toMagicDetail(res);
        resp.level = toMagicLevel(res);
        resp.staminaCost = Integer.valueOf(res.staminaMult);
        resp.guideFinished = Boolean.valueOf(res.guideDone);
        resp.restoreSpeed = Integer.valueOf(5);
        resp.dailyStaminaLimit = Integer.valueOf(100);
        resp.multipleCostOpenLevel = Integer.valueOf(1);
        List<Integer> t1 = new ArrayList<Integer>();
        t1.add(67240491); t1.add(67240492);
        List<Integer> t2 = new ArrayList<Integer>();
        t2.add(67240493); t2.add(67240494);
        resp.type1 = t1;
        resp.type2 = t2;
        resp.itemConfs = new ArrayList<RPCMagicWorkshop.ViewMergeGameItemConf>();
        for (int gid : Stage2GameplayService.MAGIC_ITEM_GIDS) {
            int maxLv = Stage2GameplayService.magicMaxLevel(gid);
            for (int lv = 1; lv <= maxLv; lv++) {
                RPCMagicWorkshop.ViewMergeGameItemConf ic = new RPCMagicWorkshop.ViewMergeGameItemConf();
                ic.gid = Integer.valueOf(gid);
                ic.level = Integer.valueOf(lv);
                ic.score = Integer.valueOf(lv * 5);
                ic.stamina = Integer.valueOf(lv);
                ic.name = Stage2GameplayService.instance.magicItemName(gid, lv);
                resp.itemConfs.add(ic);
            }
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCMagicWorkshop.BpResponse mergeGameBp(RequestContext context, RPCMagicWorkshop.BpRequest request) {
        UserInfo user = context.getUser();
        int opType = (request != null && request.opType != null) ? request.opType.intValue() : 0;
        int target = (request != null && request.target != null) ? request.target.intValue() : 0;
        MagicWorkshopResult res = Stage2GameplayService.instance.operateMagicBp(user, 0L, opType, target);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCMagicWorkshop.BpResponse resp = new RPCMagicWorkshop.BpResponse();
        resp.success = true;
        resp.error = 0;
        resp.buy = Boolean.valueOf(Stage2GameplayService.instance.isMagicBpUnlocked(user.getId(), res.bpLevel));
        resp.exp = Integer.valueOf(res.score);
        resp.taskTimeLeft = Long.valueOf(86400L);
        resp.gachaRewardCount = Integer.valueOf(0);
        resp.rebate = Integer.valueOf(800);
        resp.fixedRewards = Collections.singletonList(new Reward(Stage2GameplayService.ITEM_MAGIC_STAMINA_LARGE, 0, 2));
        resp.gachaRewards = Collections.singletonList(new Reward(Batch2GameplayService.ITEM_SENIOR_RECRUIT, 0, 2));
        resp.optionalRewards = Collections.singletonList(new Reward(Batch2GameplayService.ITEM_COMMON_SPEED_5M, 0, 5));
        resp.showIcon = Collections.singletonList(new Reward(Batch2GameplayService.ITEM_SENIOR_RECRUIT, 0, 3));

        resp.confs = new ArrayList<RPCMagicWorkshop.ViewMergeGameBpItem>();
        for (int lv = 1; lv <= 10; lv++) {
            int reqExp = lv * 20;
            boolean claimed = (res.bpClaimedMask & (1 << (lv - 1))) != 0;
            int st = claimed ? 2 : (res.score >= reqExp ? 1 : 0);
            RPCMagicWorkshop.ViewMergeGameBpItem item = new RPCMagicWorkshop.ViewMergeGameBpItem();
            item.exp = Integer.valueOf(reqExp);
            item.gachaReward = Integer.valueOf(0);
            item.status = Integer.valueOf(st);
            item.rewards = Collections.singletonList(new Reward(GlobalType.freeMojo, 30 + lv * 15));
            List<Reward> adv = new ArrayList<Reward>();
            adv.add(new Reward(Batch2GameplayService.ITEM_SENIOR_RECRUIT, 0, (lv >= 5) ? 2 : 1));
            adv.add(new Reward(Stage2GameplayService.ITEM_MAGIC_STAMINA_SMALL, 0, 1 + (lv / 3)));
            item.advancedRewards = adv;
            resp.confs.add(item);
        }

        resp.tasks = new ArrayList<RPCMagicWorkshop.ViewMergeGameBpTask>();
        String[] taskDescs = new String[] {
            "在魔法工坊中进行调配合成",
            "在魔法工坊中交付魔药订单",
            "在魔法工坊中累计获得积分",
            "解锁任意魔法工坊图鉴条目"
        };
        int[] taskTargets = new int[] { 5, 2, 30, 3 };
        int[] taskCur = new int[] {
            Math.min(5, Math.max(0, 100 - res.stamina)),
            Math.min(2, res.masteryLv),
            Math.min(30, res.score),
            Math.min(3, res.masteryLv + 2)
        };
        int[] taskScores = new int[] { 15, 20, 25, 20 };
        for (int i = 0; i < taskDescs.length; i++) {
            RPCMagicWorkshop.ViewMergeGameBpTask t = new RPCMagicWorkshop.ViewMergeGameBpTask();
            t.taskId = Integer.valueOf(i + 1);
            t.taskType = Integer.valueOf(1);
            t.desc = taskDescs[i];
            t.targetCount = Integer.valueOf(taskTargets[i]);
            t.curCount = Integer.valueOf(taskCur[i]);
            t.targetLv = Integer.valueOf(0);
            t.score = Integer.valueOf(taskScores[i]);
            t.status = Integer.valueOf(taskCur[i] >= taskTargets[i] ? 1 : 0);
            t.jumpId = Integer.valueOf(117440755);
            t.rewards = Collections.singletonList(new Reward(Stage2GameplayService.ITEM_MAGIC_STAMINA_SMALL, 0, 1));
            resp.tasks.add(t);
        }

        resp.rewards = res.grantedRewards;
        resp.bpLevel = Integer.valueOf(res.bpLevel);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCMagicWorkshop.ScoreRewardResponse mergeGameScoreReward(RequestContext context, RPCMagicWorkshop.ScoreRewardRequest request) {
        UserInfo user = context.getUser();
        int score = (request != null && request.score != null) ? request.score.intValue() : 0;
        MagicWorkshopResult res = Stage2GameplayService.instance.claimMagicScoreReward(user, 0L, score);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCMagicWorkshop.ScoreRewardResponse resp = new RPCMagicWorkshop.ScoreRewardResponse();
        resp.success = true;
        resp.error = 0;
        resp.detail = toMagicDetail(res);
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCMagicWorkshop.ItemRewardResponse mergeGameItemReward(RequestContext context, RPCMagicWorkshop.ItemRewardRequest request) {
        UserInfo user = context.getUser();
        int gid = (request != null && request.gid != null) ? request.gid.intValue() : 0;
        int lvl = (request != null && request.level != null) ? request.level.intValue() : 0;
        MagicWorkshopResult res = Stage2GameplayService.instance.claimMagicHandbook(user, 0L, gid, lvl);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCMagicWorkshop.ItemRewardResponse resp = new RPCMagicWorkshop.ItemRewardResponse();
        resp.success = true;
        resp.error = 0;
        resp.detail = toMagicDetail(res);
        resp.rewards = res.grantedRewards;
        return resp;
    }

    private RPCMagicWorkshop.ViewMergeGameCell makeOpCell(int cellIdx, int gid, int lvl) {
        RPCMagicWorkshop.ViewMergeGameCell cell = new RPCMagicWorkshop.ViewMergeGameCell();
        cell.gid = Integer.valueOf(gid);
        cell.lvl = Integer.valueOf(lvl);
        cell.status = Integer.valueOf(1);
        cell.x = Integer.valueOf(cellIdx % 4);
        cell.y = Integer.valueOf(cellIdx / 4);
        cell.rewards = Collections.<Reward> emptyList();
        return cell;
    }

    @RPCMethodAnnotation
    public RPCMagicWorkshop.OpResponse mergeGameOp(RequestContext context, RPCMagicWorkshop.OpRequest request) {
        UserInfo user = context.getUser();
        MagicWorkshopResult res = Stage2GameplayService.instance.queryMagicWorkshop(user, 0L);
        List<RPCMagicWorkshop.ViewMergeGameOpResult> opResults = new ArrayList<RPCMagicWorkshop.ViewMergeGameOpResult>();
        if (request != null && request.operations != null) {
            for (RPCMagicWorkshop.ViewMergeGameOp op : request.operations) {
                if (op == null || op.opType == null) continue;
                int ot = op.opType.intValue();
                List<Integer> vals = op.values != null ? op.values : Collections.<Integer> emptyList();
                if (ot == 1 && vals.size() >= 4) {
                    int fromCell = vals.get(1) * 4 + vals.get(0);
                    int toCell = vals.get(3) * 4 + vals.get(2);
                    res = Stage2GameplayService.instance.moveOrMergeMagicCells(user, 0L, fromCell, toCell);
                } else if (ot == 3) {
                    int spawnType = !vals.isEmpty() ? vals.get(0).intValue() : 1;
                    res = Stage2GameplayService.instance.spawnMagicItem(user, 0L, spawnType);
                    if (res.ok && res.lastOpCell >= 0) {
                        RPCMagicWorkshop.ViewMergeGameOpResult r = new RPCMagicWorkshop.ViewMergeGameOpResult();
                        r.opType = Integer.valueOf(3);
                        r.orderId = Integer.valueOf(0);
                        r.before = makeOpCell(res.lastOpCell, res.lastOpBeforeGid, res.lastOpBeforeLevel);
                        r.after = makeOpCell(res.lastOpCell, res.lastOpAfterGid, res.lastOpAfterLevel);
                        opResults.add(r);
                    }
                } else if (ot == 4 && vals.size() >= 2) {
                    int cellIdx = vals.get(1) * 4 + vals.get(0);
                    res = Stage2GameplayService.instance.deleteMagicCell(user, 0L, cellIdx);
                    if (res.ok && res.lastOpCell >= 0) {
                        RPCMagicWorkshop.ViewMergeGameOpResult r = new RPCMagicWorkshop.ViewMergeGameOpResult();
                        r.opType = Integer.valueOf(4);
                        r.orderId = Integer.valueOf(0);
                        r.before = makeOpCell(res.lastOpCell, res.lastOpBeforeGid, res.lastOpBeforeLevel);
                        r.after = makeOpCell(res.lastOpCell, res.lastOpAfterGid, res.lastOpAfterLevel);
                        opResults.add(r);
                    }
                } else if (ot == 5 && !vals.isEmpty()) {
                    int orderId = vals.get(0).intValue();
                    res = Stage2GameplayService.instance.deliverMagicOrder(user, 0L, orderId);
                    if (res.ok && res.lastOpCell >= 0) {
                        RPCMagicWorkshop.ViewMergeGameOpResult r = new RPCMagicWorkshop.ViewMergeGameOpResult();
                        r.opType = Integer.valueOf(5);
                        r.orderId = Integer.valueOf(orderId);
                        r.before = makeOpCell(res.lastOpCell, res.lastOpBeforeGid, res.lastOpBeforeLevel);
                        r.after = makeOpCell(res.lastOpCell, res.lastOpAfterGid, res.lastOpAfterLevel);
                        opResults.add(r);
                    }
                }
                Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
            }
        }
        RPCMagicWorkshop.OpResponse resp = new RPCMagicWorkshop.OpResponse();
        resp.success = true;
        resp.error = 0;
        resp.detail = toMagicDetail(res);
        resp.level = toMagicLevel(res);
        resp.opResults = opResults;
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCMagicWorkshop.UseStaminaItemResponse mergeGameUseStaminaItem(RequestContext context, RPCMagicWorkshop.UseStaminaItemRequest request) {
        UserInfo user = context.getUser();
        int gid = (request != null && request.gid != null) ? request.gid.intValue() : 0;
        int lvl = (request != null && request.level != null) ? request.level.intValue() : 0;
        int cnt = (request != null && request.count != null) ? request.count.intValue() : 0;
        MagicWorkshopResult res = Stage2GameplayService.instance.useMagicStaminaItem(user, 0L, gid, lvl, cnt);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCMagicWorkshop.UseStaminaItemResponse resp = new RPCMagicWorkshop.UseStaminaItemResponse();
        resp.success = true;
        resp.error = 0;
        resp.detail = toMagicDetail(res);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCMagicWorkshop.RefreshStaminaResponse mergeGameRefreshStamina(RequestContext context, RPCMagicWorkshop.RefreshStaminaRequest request) {
        UserInfo user = context.getUser();
        MagicWorkshopResult res = Stage2GameplayService.instance.queryMagicWorkshop(user, 0L);
        RPCMagicWorkshop.RefreshStaminaResponse resp = new RPCMagicWorkshop.RefreshStaminaResponse();
        resp.success = true;
        resp.error = 0;
        resp.detail = toMagicDetail(res);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCMagicWorkshop.AdjustStaminaCostResponse mergeGameAdjustStaminaCost(RequestContext context, RPCMagicWorkshop.AdjustStaminaCostRequest request) {
        UserInfo user = context.getUser();
        int sc = (request != null && request.staminaCost != null) ? request.staminaCost.intValue() : 1;
        MagicWorkshopResult res = Stage2GameplayService.instance.adjustMagicStamina(user, 0L, sc);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCMagicWorkshop.AdjustStaminaCostResponse resp = new RPCMagicWorkshop.AdjustStaminaCostResponse();
        resp.success = true;
        resp.error = 0;
        resp.staminaCost = Integer.valueOf(res.staminaMult);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCMagicWorkshop.SkipGuideResponse mergeGameSkipGuide(RequestContext context, RPCMagicWorkshop.SkipGuideRequest request) {
        UserInfo user = context.getUser();
        MagicWorkshopResult res = Stage2GameplayService.instance.skipMagicGuide(user, 0L);
        RPCMagicWorkshop.SkipGuideResponse resp = new RPCMagicWorkshop.SkipGuideResponse();
        resp.success = true;
        resp.error = 0;
        resp.guideFinished = Boolean.valueOf(res.guideDone);
        return resp;
    }
}
