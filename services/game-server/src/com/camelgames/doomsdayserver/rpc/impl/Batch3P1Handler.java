package com.camelgames.doomsdayserver.rpc.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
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
        CollectionResult res = Stage2GameplayService.instance.recruitCollection(user, 3, isMulti ? 10 : 1);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCCollection.LimitRecruitResponse resp = new RPCCollection.LimitRecruitResponse();
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCCollection.LimitRecruitInfoResponse limitRecruitInfo(RequestContext context, RPCCollection.LimitRecruitInfoRequest request) {
        UserInfo user = context.getUser();
        CollectionResult res = Stage2GameplayService.instance.queryCollection(user);
        RPCCollection.LimitRecruitInfoResponse resp = new RPCCollection.LimitRecruitInfoResponse();
        resp.open = Boolean.TRUE;
        resp.endTime = Long.valueOf(System.currentTimeMillis() / 1000L + 7L * 86400L);
        resp.itemGid = Integer.valueOf(Stage2GameplayService.ITEM_COLLECTION_HIGH);
        resp.guaranteeCount = Integer.valueOf(res.recruitCount % 50);
        resp.guaranteeMax = Integer.valueOf(50);
        resp.itemCount = Integer.valueOf(0);
        return resp;
    }

    // ==================== 7. Warplane Wingman (62012 - 62013 ONLY) ====================

    @RPCMethodAnnotation
    public RPCWarplaneWingman.EquipUpgradeResponse fighterEquipUpgrade(RequestContext context, RPCWarplaneWingman.EquipUpgradeRequest request) {
        UserInfo user = context.getUser();
        int eid = (request != null && request.equipId != null) ? request.equipId.intValue() : 0;
        WarplaneResult res = Stage2GameplayService.instance.upgradeWarplaneEquip(user, eid);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCWarplaneWingman.EquipUpgradeResponse resp = new RPCWarplaneWingman.EquipUpgradeResponse();
        resp.equipId = eid;
        resp.power = res.wingmanPower;
        resp.level = 1;
        for (WarplaneEquipView ev : res.equips) {
            if (ev.equipId == eid) {
                resp.level = ev.level;
                break;
            }
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCWarplaneWingman.SkillUpgradeResponse fighterEquipSkillUpgrade(RequestContext context, RPCWarplaneWingman.SkillUpgradeRequest request) {
        UserInfo user = context.getUser();
        int sgid = (request != null && request.skillGid != null) ? request.skillGid.intValue() : 0;
        WarplaneResult res = Stage2GameplayService.instance.upgradeWarplaneSkill(user, sgid);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCWarplaneWingman.SkillUpgradeResponse resp = new RPCWarplaneWingman.SkillUpgradeResponse();
        resp.skillGid = sgid;
        resp.power = res.wingmanPower;
        resp.level = 1;
        for (WarplaneSkillView sv : res.skills) {
            if (sv.skillGid == sgid) {
                resp.level = sv.level;
                break;
            }
        }
        return resp;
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
        for (HeroBondView bv : res.bonds) {
            if (!bv.rewardClaimed) allClaimed = false;
            if (resp.showRewards.isEmpty() && bv.rewards != null) {
                resp.showRewards.addAll(bv.rewards);
            }
            for (Integer hgid : bv.heroGids) {
                RPCHeroBonds.ViewStarHeroDetail d = new RPCHeroBonds.ViewStarHeroDetail();
                d.heroGid = hgid;
                d.jumpType = Integer.valueOf(1);
                d.requireFulfill = Boolean.valueOf(bv.activated);
                d.requireStar = Integer.valueOf(Math.max(1, bv.star));
                resp.starHeroList.add(d);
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
        t1.add(67240703); t1.add(67240704);
        List<Integer> t2 = new ArrayList<Integer>();
        t2.add(67240705); t2.add(67240706);
        resp.type1 = t1;
        resp.type2 = t2;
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

    @RPCMethodAnnotation
    public RPCMagicWorkshop.OpResponse mergeGameOp(RequestContext context, RPCMagicWorkshop.OpRequest request) {
        UserInfo user = context.getUser();
        MagicWorkshopResult res = Stage2GameplayService.instance.queryMagicWorkshop(user, 0L);
        if (request != null && request.operations != null) {
            for (RPCMagicWorkshop.ViewMergeGameOp op : request.operations) {
                if (op == null || op.opType == null) continue;
                int ot = op.opType.intValue();
                List<Integer> vals = op.values != null ? op.values : Collections.<Integer> emptyList();
                if (ot == 1 && vals.size() >= 4) {
                    int fromCell = vals.get(1) * 4 + vals.get(0);
                    int toCell = vals.get(3) * 4 + vals.get(2);
                    res = Stage2GameplayService.instance.mergeMagicCells(user, 0L, fromCell, toCell);
                } else if (ot == 3) {
                    res = Stage2GameplayService.instance.spawnMagicItem(user, 0L);
                } else if (ot == 5 && !vals.isEmpty()) {
                    res = Stage2GameplayService.instance.deliverMagicOrder(user, 0L, vals.get(0));
                }
                Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
            }
        }
        RPCMagicWorkshop.OpResponse resp = new RPCMagicWorkshop.OpResponse();
        resp.success = true;
        resp.error = 0;
        resp.detail = toMagicDetail(res);
        resp.level = toMagicLevel(res);
        resp.opResults = Collections.<RPCMagicWorkshop.ViewMergeGameOpResult> emptyList();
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
