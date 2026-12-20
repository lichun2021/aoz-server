package com.camelgames.doomsdayserver.rpc.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.alibaba.fastjson.JSON;
import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.gameplay13885.Stage3GameplayService;
import com.camelgames.doomsdayserver.gameplay13885.Stage3GameplayService.DigBpRewardView;
import com.camelgames.doomsdayserver.gameplay13885.Stage3GameplayService.DigCellView;
import com.camelgames.doomsdayserver.gameplay13885.Stage3GameplayService.DigDepthRewardView;
import com.camelgames.doomsdayserver.gameplay13885.Stage3GameplayService.DigOresResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage3GameplayService.DigScoreRewardView;
import com.camelgames.doomsdayserver.gameplay13885.Stage3GameplayService.DtCellView;
import com.camelgames.doomsdayserver.gameplay13885.Stage3GameplayService.DtStageView;
import com.camelgames.doomsdayserver.gameplay13885.Stage3GameplayService.PinballBpRewardView;
import com.camelgames.doomsdayserver.gameplay13885.Stage3GameplayService.PinballResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage3GameplayService.PinballScoreRewardView;
import com.camelgames.doomsdayserver.gameplay13885.Stage3GameplayService.PinballShopItemView;
import com.camelgames.doomsdayserver.gameplay13885.Stage3GameplayService.SheepLevelView;
import com.camelgames.doomsdayserver.gameplay13885.Stage3GameplayService.SheepQuestView;
import com.camelgames.doomsdayserver.gameplay13885.Stage3GameplayService.SheepResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage3GameplayService.Stage3RankRow;
import com.camelgames.doomsdayserver.gameplay13885.Stage3GameplayService.TlousGroupView;
import com.camelgames.doomsdayserver.gameplay13885.Stage3GameplayService.TlousResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage3GameplayService.TlousStageView;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p2.RPCDigOres;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p2.RPCDt;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p2.RPCPinball;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p2.RPCTLOUS;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p2.RPCThreeTiles;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;

/**
 * AOZ 1.3.885 Stage 3 (Batch 3 P2) Official RPC Handler.
 * Registers ONLY the 46 newly added action IDs:
 *   - ActSheep / ThreeTiles:   970100-970103, 970105-970108, 971009-971010
 *   - ActPinballMachine:       970610-970619
 *   - DigOres / DigMaster:     970001-970007
 *   - TreasureDiggingGame / Dt:930200-930204, 930210
 *   - TLOUS / Challenge / GL:  940070-940073, 940080-940084, 940090-940093
 */
@RPCAnnotation
public class Batch3P2Handler {

    // ==================== 11. ActSheep / ThreeTiles ====================

    private RPCThreeTiles.ViewDetail toSheepDetail(SheepResult res) {
        RPCThreeTiles.ViewDetail d = new RPCThreeTiles.ViewDetail();
        d.curPower = Integer.valueOf(res.power);
        d.maxPower = Integer.valueOf(res.maxPower);
        int recoverInterval = 1800;
        d.phyRecoverInterval = Integer.valueOf(recoverInterval);
        d.phyRecoverTime = Long.valueOf(res.power < res.maxPower
                ? (System.currentTimeMillis() / 1000L + recoverInterval)
                : 0L);
        d.buyPhyCount = Integer.valueOf(res.dailyAttempts);
        d.buyPhyMoney = Arrays.asList(
                Integer.valueOf(1), Integer.valueOf(100),
                Integer.valueOf(2), Integer.valueOf(200),
                Integer.valueOf(3), Integer.valueOf(300));
        d.curLevel = Integer.valueOf(res.currentLevel);
        List<Integer> passed = new ArrayList<Integer>();
        List<Integer> all = new ArrayList<Integer>();
        for (SheepLevelView lv : res.levels) {
            all.add(Integer.valueOf(lv.levelId));
            if (lv.passed) passed.add(Integer.valueOf(lv.levelId));
        }
        d.passedLevelIds = passed;
        d.allLevelIds = all;
        d.finishTimes = Integer.valueOf(passed.size());
        return d;
    }

    private List<RPCThreeTiles.ViewTask> toSheepTasks(SheepResult res) {
        List<RPCThreeTiles.ViewTask> list = new ArrayList<RPCThreeTiles.ViewTask>();
        for (SheepQuestView qv : res.quests) {
            RPCThreeTiles.ViewTask vt = new RPCThreeTiles.ViewTask();
            vt.taskId = Integer.valueOf(qv.taskId);
            vt.taskType = Integer.valueOf(1);
            vt.needNum = Integer.valueOf(qv.target);
            vt.completeNum = Integer.valueOf(qv.progress);
            vt.status = Integer.valueOf(qv.claimed ? 3 : (qv.canClaim ? 2 : 1));
            vt.desc = qv.name;
            vt.rewards = qv.rewards;
            list.add(vt);
        }
        return list;
    }

    private List<RPCThreeTiles.ViewStep> toSheepSteps(SheepResult res) {
        List<RPCThreeTiles.ViewStep> list = new ArrayList<RPCThreeTiles.ViewStep>();
        for (SheepLevelView lv : res.levels) {
            RPCThreeTiles.ViewStep vs = new RPCThreeTiles.ViewStep();
            vs.levelId = Integer.valueOf(lv.levelId);
            vs.status = Integer.valueOf(lv.claimed ? 3 : (lv.canClaim ? 2 : 1));
            vs.isNew = Boolean.valueOf(lv.canClaim);
            vs.rewards = lv.rewards;
            list.add(vs);
        }
        return list;
    }

    private String encodeSheepLevelData(SheepResult res) {
        int levelId = (res != null && res.currentLevel > 0) ? res.currentLevel : 1;
        // 36 tiles = 12 exact triples using iconIds 1..10 (100% playable & solvable)
        int[] baseTriples = new int[] { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 1, 2 };
        List<Integer> iconPool = new ArrayList<Integer>(36);
        for (int t = 0; t < baseTriples.length; t++) {
            int iconId = baseTriples[(t + levelId - 1) % baseTriples.length];
            iconPool.add(Integer.valueOf(iconId));
            iconPool.add(Integer.valueOf(iconId));
            iconPool.add(Integer.valueOf(iconId));
        }
        // Interleave deterministically so stacked layers have varied playable icons
        List<Integer> orderedIcons = new ArrayList<Integer>(36);
        for (int stride = 0; stride < 3; stride++) {
            for (int k = 0; k < 12; k++) {
                orderedIcons.add(iconPool.get(((k * 5 + stride + levelId) % 12) * 3 + stride));
            }
        }

        // 3 stacked layers within 7x8 grid (width=7 -> y in 0..6, height=8 -> x in 0..7):
        // Layer 0 (16 tiles): x=1..4, y=1..4, halfX=false, halfY=false
        // Layer 1 (12 tiles): x=1..3, y=1..4, halfX=true,  halfY=true
        // Layer 2 (8 tiles):  x=2..3, y=1..4, halfX=false, halfY=false
        int[][] layerBounds = new int[][] {
                { 0, 0, 0, 1, 4, 1, 4 },
                { 1, 1, 1, 1, 3, 1, 4 },
                { 2, 0, 0, 2, 3, 1, 4 }
        };
        List<String> layersJson = new ArrayList<String>();
        int poolIdx = 0;
        for (int[] lb : layerBounds) {
            List<String> blocksJson = new ArrayList<String>();
            for (int bx = lb[3]; bx <= lb[4]; bx++) {
                for (int by = lb[5]; by <= lb[6]; by++) {
                    int iconId = orderedIcons.get(poolIdx++ % orderedIcons.size()).intValue();
                    Map<String, Object> blk = new LinkedHashMap<String, Object>();
                    blk.put("x", Integer.valueOf(bx));
                    blk.put("y", Integer.valueOf(by));
                    blk.put("num", Integer.valueOf(1));
                    blk.put("type", Integer.valueOf(0));
                    blk.put("numLists", Collections.singletonList(Integer.valueOf(iconId)));
                    blocksJson.add(JSON.toJSONString(blk));
                }
            }
            Map<String, Object> layerObj = new LinkedHashMap<String, Object>();
            layerObj.put("layer", Integer.valueOf(lb[0]));
            layerObj.put("halfX", Boolean.valueOf(lb[1] != 0));
            layerObj.put("halfY", Boolean.valueOf(lb[2] != 0));
            layerObj.put("blocksJson", blocksJson);
            layersJson.add(JSON.toJSONString(layerObj));
        }

        Map<String, Object> payload = new LinkedHashMap<String, Object>();
        payload.put("levelId", Integer.valueOf(levelId));
        payload.put("width", Integer.valueOf(7));
        payload.put("height", Integer.valueOf(8));
        payload.put("layersJson", layersJson);
        payload.put("extraAreaJson", new LinkedHashMap<String, Object>());
        payload.put("eliminateAreaJson", new ArrayList<String>());
        payload.put("items", Arrays.asList(
                Integer.valueOf(Stage3GameplayService.ITEM_SHEEP_POP),
                Integer.valueOf(Stage3GameplayService.ITEM_SHEEP_UNDO),
                Integer.valueOf(Stage3GameplayService.ITEM_SHEEP_SHUFFLE)));
        payload.put("operationHistoryJson", new ArrayList<String>());
        byte[] bytes = JSON.toJSONString(payload).getBytes(java.nio.charset.StandardCharsets.UTF_8);
        return Base64.getEncoder().encodeToString(bytes);
    }

    @RPCMethodAnnotation
    public RPCThreeTiles.PanelResponse threeTilesPanel(RequestContext context, RPCThreeTiles.PanelRequest request) {
        UserInfo user = context.getUser();
        SheepResult res = Stage3GameplayService.instance.querySheep(user, 0L);
        RPCThreeTiles.PanelResponse resp = new RPCThreeTiles.PanelResponse();
        resp.detail = toSheepDetail(res);
        resp.tasks = toSheepTasks(res);
        resp.steps = toSheepSteps(res);
        // Default needGuide=false so entering 末日消消 lands cleanly on the main screen
        resp.needGuide = Boolean.FALSE;
        resp.guideStep = Integer.valueOf(99);
        resp.nextTaskRefreshTime = Long.valueOf(System.currentTimeMillis() / 1000L + 86400L);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCThreeTiles.StartLevelResponse threeTilesStartLevel(RequestContext context, RPCThreeTiles.StartLevelRequest request) {
        UserInfo user = context.getUser();
        int levelId = (request != null && request.levelId != null) ? request.levelId.intValue() : 1;
        SheepResult res = Stage3GameplayService.instance.startSheepLevel(user, 0L, levelId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCThreeTiles.StartLevelResponse resp = new RPCThreeTiles.StartLevelResponse();
        resp.levelData = encodeSheepLevelData(res);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCThreeTiles.OperateResponse threeTilesOperate(RequestContext context, RPCThreeTiles.OperateRequest request) {
        UserInfo user = context.getUser();
        Assertion.isTrue(request != null && request.operations != null && !request.operations.isEmpty(),
                RPCErrorType.ErrorDataError, "empty operations");
        SheepResult res = Stage3GameplayService.instance.querySheep(user, 0L);
        for (RPCThreeTiles.ViewOpt op : request.operations) {
            if (op == null) continue;
            if (op.opType != null && op.opType.intValue() == 2 && op.itemGid != null) {
                int ig = op.itemGid.intValue();
                int itype = (ig == Stage3GameplayService.ITEM_SHEEP_UNDO) ? 1
                        : (ig == Stage3GameplayService.ITEM_SHEEP_SHUFFLE ? 2 : 3);
                SheepResult itemRes = Stage3GameplayService.instance.useSheepItem(user, 0L, itype);
                if (itemRes.ok) {
                    res = itemRes;
                } else {
                    // Client may be reviving from 7/7 full tray using a free or bag prop while simplified server state ended.
                    // Consume 1 bag item if owned (never block/crash the client board).
                    try {
                        com.camelgames.doomsdayserver.service.RewardService.getInstance().pay(user, ig, 1, 0);
                    } catch (Exception ignored) {
                    }
                    res = Stage3GameplayService.instance.querySheep(user, 0L);
                }
            } else {
                SheepResult cur = Stage3GameplayService.instance.querySheep(user, 0L);
                Integer targetTileId = null;
                if (cur.currentLevel > 0 && cur.board != null) {
                    int rawX = (op.x != null) ? op.x.intValue() : -1;
                    for (Stage3GameplayService.SheepTileView tv : cur.board) {
                        if (!tv.removed && tv.tileId == rawX) {
                            targetTileId = Integer.valueOf(tv.tileId);
                            break;
                        }
                    }
                    if (targetTileId == null) {
                        for (Stage3GameplayService.SheepTileView tv : cur.board) {
                            if (!tv.removed) {
                                targetTileId = Integer.valueOf(tv.tileId);
                                break;
                            }
                        }
                    }
                }
                if (targetTileId != null) {
                    SheepResult opRes = Stage3GameplayService.instance.operateSheep(user, 0L, targetTileId, 0);
                    res = opRes.ok ? opRes : cur;
                } else {
                    res = cur;
                }
            }
        }
        RPCThreeTiles.OperateResponse resp = new RPCThreeTiles.OperateResponse();
        resp.win = Boolean.valueOf(res.currentLevel == 0 && res.eliminatedCount > 0);
        resp.eliminateBlocksCount = Integer.valueOf(res.eliminatedCount);
        resp.rewards = res.grantedRewards != null ? res.grantedRewards : Collections.<Reward> emptyList();
        resp.levelData = encodeSheepLevelData(res);
        resp.error = 0;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCThreeTiles.UseItemResponse threeTilesUseItem(RequestContext context, RPCThreeTiles.UseItemRequest request) {
        UserInfo user = context.getUser();
        int ig = (request != null && request.itemGid != null) ? request.itemGid.intValue() : Stage3GameplayService.ITEM_SHEEP_SHUFFLE;
        int itype = (ig == Stage3GameplayService.ITEM_SHEEP_UNDO) ? 1
                : (ig == Stage3GameplayService.ITEM_SHEEP_SHUFFLE ? 2 : 3);
        SheepResult res = Stage3GameplayService.instance.useSheepItem(user, 0L, itype);
        if (!res.ok) {
            try {
                com.camelgames.doomsdayserver.service.RewardService.getInstance().pay(user, ig, 1, 0);
            } catch (Exception ignored) {
            }
            res = Stage3GameplayService.instance.querySheep(user, 0L);
        }
        RPCThreeTiles.UseItemResponse resp = new RPCThreeTiles.UseItemResponse();
        resp.levelData = encodeSheepLevelData(res);
        resp.error = 0;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCThreeTiles.TakeQuestRewardResponse threeTilesTakeQuestReward(RequestContext context, RPCThreeTiles.TakeQuestRewardRequest request) {
        UserInfo user = context.getUser();
        int taskId = (request != null && request.taskId != null) ? request.taskId.intValue() : 0;
        SheepResult res = Stage3GameplayService.instance.claimSheepQuest(user, 0L, taskId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCThreeTiles.TakeQuestRewardResponse resp = new RPCThreeTiles.TakeQuestRewardResponse();
        for (RPCThreeTiles.ViewTask vt : toSheepTasks(res)) {
            if (vt.taskId != null && vt.taskId.intValue() == taskId) {
                resp.task = vt;
                break;
            }
        }
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCThreeTiles.TakeStageRewardResponse threeTilesTakeStageReward(RequestContext context, RPCThreeTiles.TakeStageRewardRequest request) {
        UserInfo user = context.getUser();
        int levelId = (request != null && request.levelId != null) ? request.levelId.intValue() : 0;
        SheepResult res = Stage3GameplayService.instance.claimSheepStageReward(user, 0L, levelId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCThreeTiles.TakeStageRewardResponse resp = new RPCThreeTiles.TakeStageRewardResponse();
        resp.steps = toSheepSteps(res);
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCThreeTiles.ShareResponse threeTilesShare(RequestContext context, RPCThreeTiles.ShareRequest request) {
        RPCThreeTiles.ShareResponse resp = new RPCThreeTiles.ShareResponse();
        resp.rewards = Collections.<Reward> emptyList();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCThreeTiles.BuyPowerResponse threeTilesBuyPower(RequestContext context, RPCThreeTiles.BuyPowerRequest request) {
        UserInfo user = context.getUser();
        SheepResult res = Stage3GameplayService.instance.buySheepPower(user, 0L, 1);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCThreeTiles.BuyPowerResponse resp = new RPCThreeTiles.BuyPowerResponse();
        resp.detail = toSheepDetail(res);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCThreeTiles.GuideResponse threeTilesGuide(RequestContext context, RPCThreeTiles.GuideRequest request) {
        UserInfo user = context.getUser();
        Stage3GameplayService.instance.finishSheepGuide(user, 0L);
        RPCThreeTiles.GuideResponse resp = new RPCThreeTiles.GuideResponse();
        resp.needGuide = Boolean.FALSE;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCThreeTiles.ExitResponse threeTilesExit(RequestContext context, RPCThreeTiles.ExitRequest request) {
        UserInfo user = context.getUser();
        SheepResult res = Stage3GameplayService.instance.exitSheepLevel(user, 0L);
        RPCThreeTiles.ExitResponse resp = new RPCThreeTiles.ExitResponse();
        resp.detail = toSheepDetail(res);
        return resp;
    }

    // ==================== 12. ActPinballMachine & CommExchange ====================

    private RPCPinball.ViewPinballDetail toPinballDetail(PinballResult res) {
        RPCPinball.ViewPinballDetail d = new RPCPinball.ViewPinballDetail();
        d.freeDraw = Integer.valueOf(res.tickets > 0 ? 1 : 0);
        d.point = Integer.valueOf(res.score);
        d.drawCount = Integer.valueOf(res.drawCount);
        d.bpTip = Integer.valueOf(0);
        d.taskTip = Integer.valueOf(0);
        d.scoreTip = Integer.valueOf(0);
        d.pointTip = Integer.valueOf(0);
        d.shopTip = Integer.valueOf(0);
        d.hitList = Arrays.asList(Integer.valueOf(1), Integer.valueOf(0), Integer.valueOf(2), Integer.valueOf(0));

        List<RPCPinball.ViewScoreReward> slist = new ArrayList<RPCPinball.ViewScoreReward>();
        int idx = 1;
        for (PinballScoreRewardView sv : res.scoreRewards) {
            RPCPinball.ViewScoreReward vr = new RPCPinball.ViewScoreReward();
            vr.id = Integer.valueOf(idx++);
            vr.score = Integer.valueOf(sv.threshold);
            vr.status = Integer.valueOf(sv.claimed ? 2 : (sv.canClaim ? 1 : 0));
            vr.isNew = sv.canClaim ? "1" : "";
            vr.rewards = sv.rewards;
            slist.add(vr);
            if (sv.canClaim) d.pointTip = Integer.valueOf(1);
        }
        d.scoreList = slist;

        List<RPCPinball.ViewTimesReward> tlist = new ArrayList<RPCPinball.ViewTimesReward>();
        int[] timeThresholds = Stage3GameplayService.PINBALL_TIMES_THRESHOLDS;
        for (int i = 0; i < timeThresholds.length; i++) {
            int needTimes = timeThresholds[i];
            boolean claimed = ((res.pinballTimesClaimedMask & (1 << i)) != 0);
            boolean canClaim = (res.drawCount >= needTimes) && !claimed;
            RPCPinball.ViewTimesReward tr = new RPCPinball.ViewTimesReward();
            tr.id = Integer.valueOf(i + 1);
            tr.time = Integer.valueOf(needTimes);
            tr.status = Integer.valueOf(claimed ? 2 : (canClaim ? 1 : 0));
            tr.isNew = Boolean.valueOf(canClaim);
            tr.rewards = Arrays.asList(
                    new Reward(GlobalType.freeMojo.id(), 0, 50 + i * 40),
                    new Reward(67240078, 0, 2 + i));
            tlist.add(tr);
            if (canClaim) d.scoreTip = Integer.valueOf(1);
        }
        d.timesList = tlist;

        for (PinballBpRewardView bv : res.bpRewards) {
            if (bv.canClaim) {
                d.bpTip = Integer.valueOf(1);
                break;
            }
        }

        Map<Integer, Integer> bought = new LinkedHashMap<Integer, Integer>();
        for (PinballShopItemView iv : res.shopItems) {
            bought.put(Integer.valueOf(iv.id), Integer.valueOf(iv.bought));
        }
        d.shopBought = bought;
        return d;
    }

    private List<RPCPinball.ViewBpTier> toPinballBpTiers(PinballResult res) {
        List<RPCPinball.ViewBpTier> list = new ArrayList<RPCPinball.ViewBpTier>();
        for (PinballBpRewardView bv : res.bpRewards) {
            RPCPinball.ViewBpTier vt = new RPCPinball.ViewBpTier();
            vt.exp = Integer.valueOf(bv.threshold);
            vt.rewards = bv.rewards;
            vt.advRewards = bv.rewards;
            int st = bv.claimed ? 2 : (bv.canClaim ? 1 : 0);
            vt.status = Integer.valueOf(st);
            vt.advStatus = Integer.valueOf(st);
            vt.gachaReward = Integer.valueOf(0);
            list.add(vt);
        }
        return list;
    }

    private List<RPCPinball.ViewBpTask> toPinballBpTasks(PinballResult res) {
        List<RPCPinball.ViewBpTask> list = new ArrayList<RPCPinball.ViewBpTask>();
        Object[][] defs = new Object[][] {
            { 1, 1, "累计发射弹珠 5 次", 5, Math.min(5, res.drawCount), 50, 67502365, 1 },
            { 2, 2, "累计发射弹珠 15 次", 15, Math.min(15, res.drawCount), 100, 67502365, 2 },
            { 3, 3, "累计获得弹珠积分 300 分", 300, Math.min(300, res.score), 120, 67240078, 3 },
            { 4, 4, "累计获得弹珠积分 800 分", 800, Math.min(800, res.score), 200, 67240179, 1 }
        };
        for (Object[] def : defs) {
            RPCPinball.ViewBpTask vt = new RPCPinball.ViewBpTask();
            vt.taskId = (Integer) def[0];
            vt.taskType = (Integer) def[1];
            vt.jumpId = Integer.valueOf(0);
            vt.desc = (String) def[2];
            vt.targetCount = (Integer) def[3];
            vt.targetLevel = Integer.valueOf(0);
            vt.curCount = (Integer) def[4];
            vt.status = Integer.valueOf(vt.curCount.intValue() >= vt.targetCount.intValue() ? 1 : 0);
            vt.score = (Integer) def[5];
            vt.rewards = Collections.singletonList(new Reward(((Integer) def[6]).intValue(), 0, ((Integer) def[7]).intValue()));
            list.add(vt);
        }
        return list;
    }

    private ViewUserSimple toSimpleUser(Stage3RankRow rr) {
        ViewUserSimple vus = ViewService.instance.createSimplestUserInfoView(rr.uid);
        if (vus == null) {
            vus = new ViewUserSimple();
            vus.id = rr.uid;
            vus.name = rr.name;
        }
        return vus;
    }

    @RPCMethodAnnotation
    public RPCPinball.PanelResponse pinballPanel(RequestContext context, RPCPinball.PanelRequest request) {
        UserInfo user = context.getUser();
        PinballResult res = Stage3GameplayService.instance.queryPinball(user, 0L);
        RPCPinball.PanelResponse resp = new RPCPinball.PanelResponse();
        RPCPinball.ViewPinballDetail detail = toPinballDetail(res);
        long nowSec = System.currentTimeMillis() / 1000L;
        resp.detail = detail;
        resp.detailObj = detail;
        resp.drawEndTime = Long.valueOf(nowSec + 86400L * 5L);
        resp.endTime = Long.valueOf(nowSec + 86400L * 7L);
        // 7 bottom drop slots (i=1..7, p=score)
        int[] slotPoints = new int[] { 20, 50, 100, 300, 100, 50, 20 };
        resp.scoreConfs = new ArrayList<RPCPinball.ViewPointConf>();
        for (int i = 0; i < slotPoints.length; i++) {
            RPCPinball.ViewPointConf pc = new RPCPinball.ViewPointConf();
            pc.id = Integer.valueOf(i + 1);
            pc.point = Integer.valueOf(slotPoints[i]);
            resp.scoreConfs.add(pc);
        }
        // Center left (t=0) and right (t=1) collision rewards matching detail.hitList=[1,0,2,0]
        resp.hitRewards = new ArrayList<RPCPinball.ViewHitRewardConf>();
        int[][] hitDefs = new int[][] {
                { 1, 0, 67240179, 0, 1 },
                { 3, 0, 67240142, 1, 5 },
                { 5, 0, 67240022, 1, 5 },
                { 2, 1, 67240220, 1, 1 },
                { 4, 1, 67240368, 0, 5 },
                { 6, 1, 67240178, 0, 3 }
        };
        for (int[] hd : hitDefs) {
            RPCPinball.ViewHitRewardConf hr = new RPCPinball.ViewHitRewardConf();
            hr.id = Integer.valueOf(hd[0]);
            hr.type = Integer.valueOf(hd[1]);
            hr.rewards = Collections.singletonList(new Reward(hd[2], hd[3], hd[4]));
            resp.hitRewards.add(hr);
        }
        resp.hitTarget = Integer.valueOf(10);
        resp.rankScoreLimit = Integer.valueOf(100);
        resp.shopItems = new ArrayList<RPCPinball.ViewShopItem>();
        for (PinballShopItemView iv : res.shopItems) {
            RPCPinball.ViewShopItem si = new RPCPinball.ViewShopItem();
            si.id = Integer.valueOf(iv.id);
            si.limitBuy = Integer.valueOf(iv.maxStock);
            si.bought = Integer.valueOf(iv.bought);
            si.costScore = Integer.valueOf(iv.costScore);
            si.rewards = iv.rewards;
            resp.shopItems.add(si);
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCPinball.RankResponse pinballRank(RequestContext context, RPCPinball.RankRequest request) {
        UserInfo user = context.getUser();
        PinballResult res = Stage3GameplayService.instance.queryPinballRank(user, 0L);
        RPCPinball.RankResponse resp = new RPCPinball.RankResponse();
        resp.top100 = new ArrayList<ViewUserSimple>();
        for (Stage3RankRow rr : res.ranks) {
            ViewUserSimple vus = toSimpleUser(rr);
            resp.top100.add(vus);
            if (rr.uid == user.getId()) resp.selfRank = vus;
        }
        if (resp.selfRank == null) {
            resp.selfRank = ViewService.instance.createSimplestUserInfoView(user.getId());
        }
        resp.confs = new ArrayList<RPCPinball.ViewRankReward>();
        int[][] rankRanges = new int[][] { { 1, 1 }, { 2, 3 }, { 4, 10 }, { 11, 50 } };
        for (int i = 0; i < rankRanges.length; i++) {
            RPCPinball.ViewRankReward rr = new RPCPinball.ViewRankReward();
            rr.min = Integer.valueOf(rankRanges[i][0]);
            rr.max = Integer.valueOf(rankRanges[i][1]);
            rr.isNew = Boolean.FALSE;
            rr.rewards = new ArrayList<Reward>();
            rr.rewards.add(new Reward(67240142, 1, Math.max(1, 5 - i) * 2));
            rr.rewards.add(new Reward(67240179, 0, Math.max(1, 4 - i)));
            resp.confs.add(rr);
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCPinball.DrawResponse pinballDraw(RequestContext context, RPCPinball.DrawRequest request) {
        UserInfo user = context.getUser();
        int count = (request != null && request.count != null) ? request.count.intValue() : 1;
        PinballResult res = Stage3GameplayService.instance.drawPinball(user, 0L, count);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCPinball.DrawResponse resp = new RPCPinball.DrawResponse();
        resp.detail = toPinballDetail(res);
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCPinball.BpResponse pinballBp(RequestContext context, RPCPinball.BpRequest request) {
        UserInfo user = context.getUser();
        int opType = (request != null && request.opType != null) ? request.opType.intValue() : 0;
        int gid = (request != null && request.gid != null) ? request.gid.intValue() : 0;
        PinballResult res = Stage3GameplayService.instance.operatePinballBp(user, 0L, opType, gid);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCPinball.BpResponse resp = new RPCPinball.BpResponse();
        RPCPinball.ViewPinballDetail detail = toPinballDetail(res);
        resp.buy = Boolean.valueOf(res.bpUnlocked);
        resp.exp = Integer.valueOf(res.score);
        resp.confs = toPinballBpTiers(res);
        resp.tasks = toPinballBpTasks(res);
        resp.taskEndTime = Long.valueOf(System.currentTimeMillis() / 1000L + 86400L);
        resp.gachaRewardCount = Integer.valueOf(0);
        resp.gachaRewards = Arrays.asList(
                new Reward(67240179, 0, 2),
                new Reward(67240142, 1, 5),
                new Reward(67240078, 0, 5));
        resp.specialShowIcon = Arrays.asList(
                new Reward(67502365, 0, 5),
                new Reward(67240078, 0, 5));
        resp.specialShowTop = Collections.singletonList(new Reward(67240179, 0, 3));
        resp.doubleShow = Collections.singletonList(new Reward(67502365, 0, 2));
        resp.rewards = res.grantedRewards;
        resp.detail = detail;
        resp.detailObj = detail;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCPinball.ScoreRewardResponse pinballScoreReward(RequestContext context, RPCPinball.ScoreRewardRequest request) {
        UserInfo user = context.getUser();
        int score = (request != null && request.score != null) ? request.score.intValue() : 0;
        int opType = (request != null && request.opType != null) ? request.opType.intValue() : 1;
        PinballResult res = Stage3GameplayService.instance.claimPinballScoreReward(user, 0L, score, opType);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCPinball.ScoreRewardResponse resp = new RPCPinball.ScoreRewardResponse();
        resp.detail = toPinballDetail(res);
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCPinball.BuyItemResponse pinballBuyItem(RequestContext context, RPCPinball.BuyItemRequest request) {
        UserInfo user = context.getUser();
        int id = (request != null && request.id != null) ? request.id.intValue() : 0;
        int num = (request != null && request.num != null) ? request.num.intValue() : 1;
        PinballResult res = Stage3GameplayService.instance.buyPinballShopItem(user, 0L, id, num);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCPinball.BuyItemResponse resp = new RPCPinball.BuyItemResponse();
        resp.detail = toPinballDetail(res);
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCPinball.ClearShopTipResponse pinballClearShopTip(RequestContext context, RPCPinball.ClearShopTipRequest request) {
        UserInfo user = context.getUser();
        PinballResult res = Stage3GameplayService.instance.queryPinball(user, 0L);
        RPCPinball.ClearShopTipResponse resp = new RPCPinball.ClearShopTipResponse();
        resp.detail = toPinballDetail(res);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCPinball.TutorialRewardsResponse pinballTutorialRewards(RequestContext context, RPCPinball.TutorialRewardsRequest request) {
        UserInfo user = context.getUser();
        PinballResult res = Stage3GameplayService.instance.claimPinballTutorial(user, 0L);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCPinball.TutorialRewardsResponse resp = new RPCPinball.TutorialRewardsResponse();
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCPinball.CommExchangePanelResponse commExchangePanel(RequestContext context, RPCPinball.CommExchangePanelRequest request) {
        UserInfo user = context.getUser();
        PinballResult res = Stage3GameplayService.instance.queryPinball(user, 0L);
        RPCPinball.CommExchangePanelResponse resp = new RPCPinball.CommExchangePanelResponse();
        resp.score = Integer.valueOf(res.score);
        resp.items = new ArrayList<RPCPinball.ViewShopItem>();
        for (PinballShopItemView iv : res.shopItems) {
            RPCPinball.ViewShopItem vi = new RPCPinball.ViewShopItem();
            vi.id = Integer.valueOf(iv.id);
            vi.limitBuy = Integer.valueOf(iv.maxStock);
            vi.bought = Integer.valueOf(iv.bought);
            vi.costScore = Integer.valueOf(iv.costScore);
            vi.rewards = iv.rewards;
            resp.items.add(vi);
        }
        com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.CommExchangeResult ceRes =
                com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.queryCommExchange(user);
        com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch4Shops.CommExchangePanelPayload cePayload =
                com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.toCommExchangePanelPayload(ceRes);
        resp.shopItems = cePayload.shopItems;
        resp.limits = cePayload.limits;
        resp.drawEndTime = cePayload.drawEndTime;
        resp.endTime = cePayload.endTime;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCPinball.CommExchangeBuyResponse commExchangeBuy(RequestContext context, RPCPinball.CommExchangeBuyRequest request) {
        UserInfo user = context.getUser();
        int id = (request != null && request.id != null) ? request.id.intValue() : 0;
        int num = (request != null && request.num != null) ? request.num.intValue() : 1;
        if (id >= 310800) {
            com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.CommExchangeResult ceRes =
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.buyCommExchange(user, id, num);
            Assertion.isTrue(ceRes.ok, ceRes.errorType, ceRes.message);
            com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBatch4Shops.CommExchangeBuyPayload cePayload =
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.toCommExchangeBuyPayload(ceRes);
            RPCPinball.CommExchangeBuyResponse resp = new RPCPinball.CommExchangeBuyResponse();
            resp.rewards = cePayload.rewards;
            resp.limits = cePayload.limits;
            resp.score = Integer.valueOf(0);
            return resp;
        }
        PinballResult res = Stage3GameplayService.instance.buyPinballShopItem(user, 0L, id, num);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCPinball.CommExchangeBuyResponse resp = new RPCPinball.CommExchangeBuyResponse();
        resp.rewards = res.grantedRewards;
        resp.score = Integer.valueOf(res.score);
        return resp;
    }

    // ==================== 13. DigOres / DigMaster & TreasureDiggingGame ====================

    private RPCDigOres.ViewDigDetail toDigDetail(DigOresResult res) {
        RPCDigOres.ViewDigDetail d = new RPCDigOres.ViewDigDetail();
        d.score = Integer.valueOf(res.score);
        d.depth = Integer.valueOf(res.depth);
        d.bpTip = Integer.valueOf(0);
        d.scoreTip = Integer.valueOf(0);
        d.taskTip = Integer.valueOf(0);
        d.depthTip = Integer.valueOf(0);
        d.isBpNew = Boolean.FALSE;
        d.isScNew = Boolean.FALSE;
        d.boxDepthList = new ArrayList<Integer>();

        List<RPCDigOres.ViewDigScoreReward> sList = new ArrayList<RPCDigOres.ViewDigScoreReward>();
        for (DigScoreRewardView sv : res.scoreRewards) {
            RPCDigOres.ViewDigScoreReward vs = new RPCDigOres.ViewDigScoreReward();
            vs.score = Integer.valueOf(sv.threshold);
            vs.showType = Integer.valueOf(0);
            vs.status = Integer.valueOf(sv.claimed ? 2 : (sv.canClaim ? 1 : 0));
            vs.isNew = Boolean.valueOf(sv.canClaim);
            vs.rewards = sv.rewards;
            sList.add(vs);
            if (sv.canClaim) d.scoreTip = Integer.valueOf(1);
        }
        d.scoreRewards = sList;

        List<RPCDigOres.ViewDigDepthReward> dList = new ArrayList<RPCDigOres.ViewDigDepthReward>();
        for (DigDepthRewardView dv : res.depthRewards) {
            RPCDigOres.ViewDigDepthReward vd = new RPCDigOres.ViewDigDepthReward();
            vd.depth = Integer.valueOf(dv.threshold);
            vd.status = Integer.valueOf(dv.claimed ? 2 : (dv.canClaim ? 1 : 0));
            vd.rewards = dv.rewards;
            dList.add(vd);
            d.boxDepthList.add(Integer.valueOf(dv.threshold));
            if (dv.canClaim) d.depthTip = Integer.valueOf(1);
        }
        d.depthRewards = dList;
        return d;
    }

    private List<RPCDigOres.ViewDigNode> toDigNodes(DigOresResult res) {
        List<RPCDigOres.ViewDigNode> list = new ArrayList<RPCDigOres.ViewDigNode>();
        for (DigCellView cv : res.grid) {
            RPCDigOres.ViewDigNode n = new RPCDigOres.ViewDigNode();
            // DigOresPropType: 1=Space, 2=Soil, 3=Stone, 5=Box, 6=Treasure (avoid 4=Prop which requires reward[1])
            int gid = cv.opened ? 1 : (cv.oreType == 1 ? 2 : (cv.oreType == 2 ? 3 : (cv.oreType == 3 ? 5 : 6)));
            n.gid = Integer.valueOf(gid);
            n.x = Integer.valueOf(cv.x);
            n.y = Integer.valueOf(cv.y);
            n.maxHp = Integer.valueOf(1);
            n.curHp = Integer.valueOf(cv.opened ? 0 : 1);
            n.canClick = Boolean.valueOf(!cv.opened);
            n.reward = Collections.<Reward> emptyList();
            list.add(n);
        }
        return list;
    }

    private List<RPCDigOres.ViewDigBpTier> toDigBpTiers(DigOresResult res) {
        List<RPCDigOres.ViewDigBpTier> list = new ArrayList<RPCDigOres.ViewDigBpTier>();
        for (DigBpRewardView bv : res.bpRewards) {
            RPCDigOres.ViewDigBpTier vt = new RPCDigOres.ViewDigBpTier();
            vt.exp = Integer.valueOf(bv.threshold);
            vt.rewards = bv.rewards;
            vt.advRewards = Arrays.asList(
                    new Reward(67502357, 0, 2),
                    new Reward(67240179, 0, 1));
            int freeStatus = bv.claimed ? 2 : (res.score >= bv.threshold ? 1 : 0);
            int advStatus = bv.claimed ? 2 : (bv.canClaim ? 1 : 0);
            vt.status = Integer.valueOf(freeStatus);
            vt.advStatus = Integer.valueOf(advStatus);
            vt.isNew = Boolean.valueOf(bv.canClaim);
            list.add(vt);
        }
        return list;
    }

    private List<RPCDigOres.ViewDigBpTask> toDigBpTasks(DigOresResult res) {
        List<RPCDigOres.ViewDigBpTask> list = new ArrayList<RPCDigOres.ViewDigBpTask>();
        Object[][] defs = new Object[][] {
            { 1, 1, "累计挖掘深度达到 5 米", 5, Math.min(5, res.depth), 50, 67502357, 2 },
            { 2, 2, "累计挖掘深度达到 12 米", 12, Math.min(12, res.depth), 100, 67502357, 3 },
            { 3, 3, "累计获得挖矿积分 300 分", 300, Math.min(300, res.score), 120, 67240078, 3 },
            { 4, 4, "累计获得挖矿积分 800 分", 800, Math.min(800, res.score), 200, 67240179, 1 }
        };
        for (Object[] def : defs) {
            RPCDigOres.ViewDigBpTask vt = new RPCDigOres.ViewDigBpTask();
            vt.taskId = (Integer) def[0];
            vt.taskType = (Integer) def[1];
            vt.jumpId = Integer.valueOf(0);
            vt.desc = (String) def[2];
            vt.targetCount = (Integer) def[3];
            vt.curCount = (Integer) def[4];
            vt.status = Integer.valueOf(vt.curCount.intValue() >= vt.targetCount.intValue() ? 1 : 0);
            vt.score = (Integer) def[5];
            vt.rewards = Collections.singletonList(new Reward(((Integer) def[6]).intValue(), 0, ((Integer) def[7]).intValue()));
            list.add(vt);
        }
        return list;
    }

    @RPCMethodAnnotation
    public RPCDigOres.PanelResponse digMasterPanel(RequestContext context, RPCDigOres.PanelRequest request) {
        UserInfo user = context.getUser();
        DigOresResult res = Stage3GameplayService.instance.queryDigOres(user, 0L);
        RPCDigOres.PanelResponse resp = new RPCDigOres.PanelResponse();
        resp.detail = toDigDetail(res);
        resp.needGuide = Boolean.valueOf(!res.guideDone);
        resp.fastDigCost = Integer.valueOf(5);
        resp.fastDigDepth = Integer.valueOf(10);
        resp.fastDigScore = Integer.valueOf(100);
        resp.fastDigMaxCount = Integer.valueOf(500);
        resp.fastDigMinCount = Integer.valueOf(5);
        resp.pickaxeScore = Integer.valueOf(20);
        resp.nodes = toDigNodes(res);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCDigOres.RankResponse digMasterRank(RequestContext context, RPCDigOres.RankRequest request) {
        UserInfo user = context.getUser();
        DigOresResult res = Stage3GameplayService.instance.queryDigRank(user, 0L);
        RPCDigOres.RankResponse resp = new RPCDigOres.RankResponse();
        resp.top100 = new ArrayList<ViewUserSimple>();
        for (Stage3RankRow rr : res.ranks) {
            ViewUserSimple vus = toSimpleUser(rr);
            resp.top100.add(vus);
            if (rr.uid == user.getId()) resp.selfRank = vus;
        }
        if (resp.selfRank == null) {
            resp.selfRank = ViewService.instance.createSimplestUserInfoView(user.getId());
        }
        resp.rankMinScore = Integer.valueOf(100);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCDigOres.ClickResponse digMasterClick(RequestContext context, RPCDigOres.ClickRequest request) {
        UserInfo user = context.getUser();
        int x = (request != null && request.x != null) ? request.x.intValue() : 0;
        int y = (request != null && request.y != null) ? request.y.intValue() : 0;
        DigOresResult res = Stage3GameplayService.instance.clickDigCell(user, 0L, x, y, 1);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCDigOres.ClickResponse resp = new RPCDigOres.ClickResponse();
        resp.detail = toDigDetail(res);
        resp.nodes = toDigNodes(res);
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCDigOres.BpResponse digMasterBp(RequestContext context, RPCDigOres.BpRequest request) {
        UserInfo user = context.getUser();
        int opType = (request != null && request.opType != null) ? request.opType.intValue() : 0;
        int gid = (request != null && request.gid != null) ? request.gid.intValue() : 0;
        DigOresResult res = Stage3GameplayService.instance.operateDigBp(user, 0L, opType, gid);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCDigOres.BpResponse resp = new RPCDigOres.BpResponse();
        RPCDigOres.ViewDigDetail detail = toDigDetail(res);
        resp.buy = Boolean.valueOf(res.bpUnlocked);
        resp.hasRefund = Boolean.FALSE;
        resp.exp = Integer.valueOf(res.score);
        resp.confs = toDigBpTiers(res);
        resp.tasks = toDigBpTasks(res);
        resp.taskTimeLeft = Long.valueOf(86400L);
        resp.specialShowIcon = Arrays.asList(
                new Reward(67502357, 0, 5),
                new Reward(67240078, 0, 5));
        resp.specialShowTop = Collections.singletonList(new Reward(67240179, 0, 3));
        resp.rewards = res.grantedRewards;
        resp.rewardsList = res.grantedRewards;
        resp.detail = detail;
        resp.detailObj = detail;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCDigOres.ScoreRewardResponse digMasterScoreReward(RequestContext context, RPCDigOres.ScoreRewardRequest request) {
        UserInfo user = context.getUser();
        int score = (request != null && request.score != null) ? request.score.intValue() : 0;
        DigOresResult res = Stage3GameplayService.instance.claimDigScoreReward(user, 0L, score);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCDigOres.ScoreRewardResponse resp = new RPCDigOres.ScoreRewardResponse();
        resp.detail = toDigDetail(res);
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCDigOres.DepthRewardResponse digMasterDepthReward(RequestContext context, RPCDigOres.DepthRewardRequest request) {
        UserInfo user = context.getUser();
        int depth = (request != null && request.depth != null) ? request.depth.intValue() : 0;
        DigOresResult res = Stage3GameplayService.instance.claimDigDepthReward(user, 0L, depth);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCDigOres.DepthRewardResponse resp = new RPCDigOres.DepthRewardResponse();
        resp.detail = toDigDetail(res);
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCDigOres.RecordGuideResponse digMasterRecordGuide(RequestContext context, RPCDigOres.RecordGuideRequest request) {
        UserInfo user = context.getUser();
        Stage3GameplayService.instance.finishDigGuide(user, 0L);
        RPCDigOres.RecordGuideResponse resp = new RPCDigOres.RecordGuideResponse();
        resp.needGuide = Boolean.FALSE;
        return resp;
    }

    // ==================== 13b. TreasureDiggingGame / Dt (930200-930204, 930210) ====================

    private int dtLinearToRpcIdx(int linear) {
        int x = linear / 4;
        int y = linear % 4;
        return x * 100 + y;
    }

    private int dtRpcIdxToLinear(int rpcIdx) {
        if (rpcIdx >= 4 && rpcIdx < Stage3GameplayService.DT_GRID_CELLS) {
            return rpcIdx;
        }
        int x = rpcIdx / 100;
        int y = rpcIdx % 100;
        return x * 4 + y;
    }

    private List<Integer> openedDtIndexes(DigOresResult res) {
        List<Integer> out = new ArrayList<Integer>();
        for (DtCellView cv : res.dtCells) {
            if (cv.opened) out.add(Integer.valueOf(dtLinearToRpcIdx(cv.idx)));
        }
        return out;
    }

    private List<RPCDt.ViewDtTreasure> buildDtTreasures() {
        List<RPCDt.ViewDtTreasure> list = new ArrayList<RPCDt.ViewDtTreasure>();
        // 3 non-overlapping hidden treasures on the 4x4 grid (x=0..3, y=0..3; base_id = x*100 + y)
        RPCDt.ViewDtTreasure t1 = new RPCDt.ViewDtTreasure();
        t1.id = Integer.valueOf(1);
        t1.typeId = Integer.valueOf(1);
        t1.size = Arrays.asList(Integer.valueOf(1), Integer.valueOf(1));
        t1.baseId = Integer.valueOf(0);
        t1.res = "TDG_Treasure_Clock";
        t1.isRotate = Boolean.FALSE;
        list.add(t1);

        RPCDt.ViewDtTreasure t2 = new RPCDt.ViewDtTreasure();
        t2.id = Integer.valueOf(2);
        t2.typeId = Integer.valueOf(2);
        t2.size = Arrays.asList(Integer.valueOf(1), Integer.valueOf(2));
        t2.baseId = Integer.valueOf(101);
        t2.res = "TDG_Treasure_Cup";
        t2.isRotate = Boolean.FALSE;
        list.add(t2);

        RPCDt.ViewDtTreasure t3 = new RPCDt.ViewDtTreasure();
        t3.id = Integer.valueOf(3);
        t3.typeId = Integer.valueOf(5);
        t3.size = Arrays.asList(Integer.valueOf(2), Integer.valueOf(2));
        t3.baseId = Integer.valueOf(200);
        t3.res = "TDG_Treasure_Cap";
        t3.isRotate = Boolean.FALSE;
        list.add(t3);
        return list;
    }

    @RPCMethodAnnotation
    public RPCDt.QueryInfoResponse dtQueryInfo(RequestContext context, RPCDt.QueryInfoRequest request) {
        UserInfo user = context.getUser();
        DigOresResult res = Stage3GameplayService.instance.queryDigOres(user, 0L);
        RPCDt.QueryInfoResponse resp = new RPCDt.QueryInfoResponse();
        resp.level = Integer.valueOf(res.dtLevel);
        resp.maxLevel = Integer.valueOf(res.dtStages.size());
        resp.pass = Boolean.FALSE;
        resp.hadShowGuide = Boolean.valueOf(res.guideDone);
        List<Integer> hi = new ArrayList<Integer>();
        hi.add(2); hi.add(1); hi.add(2);
        resp.helpConfig = hi;
        RPCDt.ViewDtMap map = new RPCDt.ViewDtMap();
        map.height = Integer.valueOf(4);
        map.width = Integer.valueOf(4);
        List<Integer> opened = openedDtIndexes(res);
        map.openedIndexes = opened;
        map.treasures = buildDtTreasures();
        resp.map = map;

        RPCDt.ViewDtTask task = new RPCDt.ViewDtTask();
        task.id = Integer.valueOf(1);
        task.type = Integer.valueOf(1);
        task.desc = "完成遗迹寻宝挖掘任务";
        task.target = Integer.valueOf(5);
        task.current = Integer.valueOf(Math.min(5, opened.size()));
        task.jumpId = Integer.valueOf(0);
        task.state = Integer.valueOf(opened.size() >= 5 ? 2 : 1);
        task.rewards = Collections.singletonList(new Reward(Stage3GameplayService.ITEM_DIG_NORMAL_SHOVEL, 0, 2));
        resp.tasks = task;
        resp.taskTip = Boolean.valueOf(opened.size() >= 5);

        List<RPCDt.ViewDtStageReward> srs = new ArrayList<RPCDt.ViewDtStageReward>();
        for (DtStageView sv : res.dtStages) {
            RPCDt.ViewDtStageReward sr = new RPCDt.ViewDtStageReward();
            sr.stageId = Integer.valueOf(sv.level);
            sr.state = Integer.valueOf(sv.claimed ? 2 : (sv.canClaim ? 1 : 0));
            sr.isNew = Boolean.valueOf(sv.canClaim);
            sr.rewards = sv.rewards;
            srs.add(sr);
        }
        resp.stageRewards = srs;
        resp.top1 = res.ranks.isEmpty() ? ViewService.instance.createSimplestUserInfoView(user.getId())
                : toSimpleUser(res.ranks.get(0));
        return resp;
    }

    @RPCMethodAnnotation
    public RPCDt.DiggingResponse dtDigging(RequestContext context, RPCDt.DiggingRequest request) {
        UserInfo user = context.getUser();
        int rawIdx = (request != null && request.index != null) ? request.index.intValue() : 0;
        int linearIdx = dtRpcIdxToLinear(rawIdx);
        DigOresResult res = Stage3GameplayService.instance.digDtCell(user, 0L, linearIdx);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCDt.DiggingResponse resp = new RPCDt.DiggingResponse();
        resp.openedIndexes = openedDtIndexes(res);
        resp.pass = Boolean.valueOf(resp.openedIndexes.size() >= Stage3GameplayService.DT_GRID_CELLS);
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCDt.QueryUserRankResponse dtQueryUserRank(RequestContext context, RPCDt.QueryUserRankRequest request) {
        UserInfo user = context.getUser();
        DigOresResult res = Stage3GameplayService.instance.queryDigRank(user, 0L);
        RPCDt.QueryUserRankResponse resp = new RPCDt.QueryUserRankResponse();
        resp.rank = new ArrayList<ViewUserSimple>();
        for (Stage3RankRow rr : res.ranks) {
            resp.rank.add(toSimpleUser(rr));
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCDt.StageRewardResponse dtStageReward(RequestContext context, RPCDt.StageRewardRequest request) {
        UserInfo user = context.getUser();
        int lvl = (request != null && request.digLevel != null) ? request.digLevel.intValue() : 1;
        DigOresResult res = Stage3GameplayService.instance.claimDtStageReward(user, 0L, lvl);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCDt.StageRewardResponse resp = new RPCDt.StageRewardResponse();
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCDt.TaskRewardResponse dtTaskReward(RequestContext context, RPCDt.TaskRewardRequest request) {
        UserInfo user = context.getUser();
        int lvl = (request != null && request.digLevel != null) ? request.digLevel.intValue() : 1;
        DigOresResult res = Stage3GameplayService.instance.claimDtStageReward(user, 0L, lvl);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCDt.TaskRewardResponse resp = new RPCDt.TaskRewardResponse();
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCDt.ShareResponse dtShare(RequestContext context, RPCDt.ShareRequest request) {
        RPCDt.ShareResponse resp = new RPCDt.ShareResponse();
        resp.rewards = Collections.<Reward> emptyList();
        return resp;
    }

    // ==================== 14. TLOUS / TLOUSChallenge / GLevel ====================

    private List<Integer> passedStagesList(List<TlousStageView> stages) {
        List<Integer> out = new ArrayList<Integer>();
        for (TlousStageView sv : stages) {
            if (sv.passed) out.add(Integer.valueOf(sv.stage));
        }
        return out;
    }

    private List<Integer> rewardedStagesList(List<TlousStageView> stages) {
        List<Integer> out = new ArrayList<Integer>();
        for (TlousStageView sv : stages) {
            if (sv.rewarded) out.add(Integer.valueOf(sv.stage));
        }
        return out;
    }

    private List<Integer> enteredStagesList(List<TlousStageView> stages, int activeStage) {
        List<Integer> out = new ArrayList<Integer>();
        for (TlousStageView sv : stages) {
            if (sv.passed || sv.stage == activeStage) out.add(Integer.valueOf(sv.stage));
        }
        return out;
    }

    @RPCMethodAnnotation
    public RPCTLOUS.QueryTLOUSResponse queryTLOUS(RequestContext context, RPCTLOUS.QueryTLOUSRequest request) {
        UserInfo user = context.getUser();
        TlousResult res = Stage3GameplayService.instance.queryTlous(user);
        RPCTLOUS.QueryTLOUSResponse resp = new RPCTLOUS.QueryTLOUSResponse();
        resp.entered = enteredStagesList(res.mainStages, res.activeMode == 0 ? res.activeStage : 0);
        resp.passed = passedStagesList(res.mainStages);
        resp.rewarded = rewardedStagesList(res.mainStages);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCTLOUS.StartTLOUSResponse startTLOUS(RequestContext context, RPCTLOUS.StartTLOUSRequest request) {
        UserInfo user = context.getUser();
        int task = (request != null && request.task != null) ? request.task.intValue() : 1;
        TlousResult res = (task < -1 || task == 0)
                ? Stage3GameplayService.instance.queryTlous(user)
                : Stage3GameplayService.instance.startTlous(user, 0, task);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCTLOUS.StartTLOUSResponse resp = new RPCTLOUS.StartTLOUSResponse();
        resp.entered = enteredStagesList(res.mainStages, res.activeMode == 0 ? res.activeStage : 0);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCTLOUS.PassTLOUSResponse passTLOUS(RequestContext context, RPCTLOUS.PassTLOUSRequest request) {
        UserInfo user = context.getUser();
        int task = (request != null && request.task != null) ? request.task.intValue() : 1;
        TlousResult res = Stage3GameplayService.instance.passTlous(user, 0, task);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        com.camelgames.doomsdayserver.rpc.CommonResponse.getUpdate(user.getId()).newTLOUSMaxTask =
                Integer.valueOf(Math.max(res.mainMaxStage, -1));
        RPCTLOUS.PassTLOUSResponse resp = new RPCTLOUS.PassTLOUSResponse();
        resp.passed = passedStagesList(res.mainStages);
        resp.rewarded = rewardedStagesList(res.mainStages);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCTLOUS.RewardTLOUSResponse rewardTLOUS(RequestContext context, RPCTLOUS.RewardTLOUSRequest request) {
        UserInfo user = context.getUser();
        int task = (request != null && request.task != null) ? request.task.intValue() : 1;
        TlousResult res = Stage3GameplayService.instance.rewardTlous(user, 0, task);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCTLOUS.RewardTLOUSResponse resp = new RPCTLOUS.RewardTLOUSResponse();
        resp.rewarded = rewardedStagesList(res.mainStages);
        resp.rewards = res.grantedRewards;
        resp.hasReward = Boolean.valueOf(res.grantedRewards != null && !res.grantedRewards.isEmpty());
        return resp;
    }

    @RPCMethodAnnotation
    public RPCTLOUS.QueryChallengeResponse queryTLOUSChallenge(RequestContext context, RPCTLOUS.QueryChallengeRequest request) {
        UserInfo user = context.getUser();
        TlousResult res = Stage3GameplayService.instance.queryTlous(user);
        RPCTLOUS.QueryChallengeResponse resp = new RPCTLOUS.QueryChallengeResponse();
        resp.passed = passedStagesList(res.challStages);
        resp.rewarded = rewardedStagesList(res.challStages);
        List<Integer> gre = new ArrayList<Integer>();
        for (TlousGroupView gv : res.challGroups) {
            if (gv.claimed) gre.add(Integer.valueOf(gv.groupId));
        }
        resp.groupRewarded = gre;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCTLOUS.StartChallengeResponse startTLOUSChallenge(RequestContext context, RPCTLOUS.StartChallengeRequest request) {
        UserInfo user = context.getUser();
        int task = (request != null && request.task != null) ? request.task.intValue() : 1;
        TlousResult res = Stage3GameplayService.instance.startTlous(user, 1, task);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCTLOUS.StartChallengeResponse resp = new RPCTLOUS.StartChallengeResponse();
        resp.passed = passedStagesList(res.challStages);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCTLOUS.PassChallengeResponse passTLOUSChallenge(RequestContext context, RPCTLOUS.PassChallengeRequest request) {
        UserInfo user = context.getUser();
        int task = (request != null && request.task != null) ? request.task.intValue() : 1;
        TlousResult res = Stage3GameplayService.instance.passTlous(user, 1, task);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCTLOUS.PassChallengeResponse resp = new RPCTLOUS.PassChallengeResponse();
        resp.passed = passedStagesList(res.challStages);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCTLOUS.RewardChallengeResponse rewardTLOUSChallenge(RequestContext context, RPCTLOUS.RewardChallengeRequest request) {
        UserInfo user = context.getUser();
        int task = (request != null && request.task != null) ? request.task.intValue() : 1;
        TlousResult res = Stage3GameplayService.instance.rewardTlous(user, 1, task);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCTLOUS.RewardChallengeResponse resp = new RPCTLOUS.RewardChallengeResponse();
        resp.rewarded = rewardedStagesList(res.challStages);
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCTLOUS.RewardChallengeGroupResponse rewardTLOUSChallengeGroup(RequestContext context, RPCTLOUS.RewardChallengeGroupRequest request) {
        UserInfo user = context.getUser();
        int groupId = (request != null && request.task != null) ? request.task.intValue() : 1;
        TlousResult res = Stage3GameplayService.instance.rewardTlousChallengeGroup(user, groupId);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCTLOUS.RewardChallengeGroupResponse resp = new RPCTLOUS.RewardChallengeGroupResponse();
        List<Integer> gre = new ArrayList<Integer>();
        for (TlousGroupView gv : res.challGroups) {
            if (gv.claimed) gre.add(Integer.valueOf(gv.groupId));
        }
        resp.groupRewarded = gre;
        resp.rewards = res.grantedRewards;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCTLOUS.QueryGLevelResponse queryGLevel(RequestContext context, RPCTLOUS.QueryGLevelRequest request) {
        UserInfo user = context.getUser();
        TlousResult res = Stage3GameplayService.instance.queryTlous(user);
        RPCTLOUS.QueryGLevelResponse resp = new RPCTLOUS.QueryGLevelResponse();
        resp.entered = enteredStagesList(res.glevelStages, res.activeMode == 2 ? res.activeStage : 0);
        resp.passed = passedStagesList(res.glevelStages);
        resp.rewarded = rewardedStagesList(res.glevelStages);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCTLOUS.StartGLevelResponse startGLevel(RequestContext context, RPCTLOUS.StartGLevelRequest request) {
        UserInfo user = context.getUser();
        int task = (request != null && request.task != null) ? request.task.intValue() : 1;
        TlousResult res = (task <= 0)
                ? Stage3GameplayService.instance.queryTlous(user)
                : Stage3GameplayService.instance.startTlous(user, 2, task);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCTLOUS.StartGLevelResponse resp = new RPCTLOUS.StartGLevelResponse();
        resp.entered = enteredStagesList(res.glevelStages, res.activeMode == 2 ? res.activeStage : 0);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCTLOUS.PassGLevelResponse passGLevel(RequestContext context, RPCTLOUS.PassGLevelRequest request) {
        UserInfo user = context.getUser();
        int task = (request != null && request.task != null) ? request.task.intValue() : 1;
        TlousResult res = Stage3GameplayService.instance.passTlous(user, 2, task);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCTLOUS.PassGLevelResponse resp = new RPCTLOUS.PassGLevelResponse();
        resp.passed = passedStagesList(res.glevelStages);
        int maxG = -1;
        for (Integer lv : resp.passed) {
            if (lv != null && lv.intValue() > maxG) maxG = lv.intValue();
        }
        com.camelgames.doomsdayserver.rpc.CommonResponse.getUpdate(user.getId()).newTLOUSUnchartedMaxTask = Integer.valueOf(maxG);
        return resp;
    }

    @RPCMethodAnnotation
    public RPCTLOUS.RewardGLevelResponse rewardGLevel(RequestContext context, RPCTLOUS.RewardGLevelRequest request) {
        UserInfo user = context.getUser();
        int task = (request != null && request.task != null) ? request.task.intValue() : 1;
        TlousResult res = Stage3GameplayService.instance.rewardTlous(user, 2, task);
        Assertion.isTrue(res.ok, RPCErrorType.ErrorDataError, res.message);
        RPCTLOUS.RewardGLevelResponse resp = new RPCTLOUS.RewardGLevelResponse();
        resp.rewarded = rewardedStagesList(res.glevelStages);
        resp.rewards = res.grantedRewards;
        resp.hasReward = Boolean.valueOf(res.grantedRewards != null && !res.grantedRewards.isEmpty());
        return resp;
    }

    // ==================== 15. TimeLimitGroupTask (810100 泰坦计划限时任务) ====================

    @RPCMethodAnnotation
    public com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTimeLimitTaskOperate.Response timeLimitTaskOperate(
            RequestContext context,
            com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTimeLimitTaskOperate.Request request) {
        UserInfo user = context.getUser();
        Integer taskType = request != null ? request.taskType : null;
        Integer taskId = request != null ? request.taskId : null;
        Integer op = request != null ? request.operate : null;
        com.camelgames.doomsdayserver.gameplay13885.TimeLimitTaskService.instance.operate(user, taskType, taskId, op);
        return new com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTimeLimitTaskOperate.Response();
    }
}
