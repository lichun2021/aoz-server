package com.camelgames.doomsdayserver.servlet;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.jdbc.core.JdbcTemplate;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService.ArmsRaceResult;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService.CosmeticResult;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService.RisingSunStoreResult;
import com.camelgames.doomsdayserver.gameplay13885.Batch2GameplayService.SevenDayPlanResult;
import com.camelgames.doomsdayserver.gameplay13885.Gameplay13885Service;
import com.camelgames.doomsdayserver.gameplay13885.Gameplay13885Service.MonthPayResult;
import com.camelgames.doomsdayserver.gameplay13885.Gameplay13885Service.TitanPlanResult;
import com.camelgames.doomsdayserver.gameplay13885.OpeningGunService;
import com.camelgames.doomsdayserver.gameplay13885.OpeningGunService.OpeningGunResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService.AllianceRechargeResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService.BlindBoxResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService.GiveFlowerResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService.RecallUsersResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage1GameplayService.SignInBpResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage2GameplayService;
import com.camelgames.doomsdayserver.gameplay13885.Stage2GameplayService.AdjutantLotteryResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage2GameplayService.CollectionResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage2GameplayService.HeroBondsResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage2GameplayService.MagicWorkshopResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage2GameplayService.WarplaneResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage3GameplayService;
import com.camelgames.doomsdayserver.gameplay13885.Stage3GameplayService.DigOresResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage3GameplayService.PinballResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage3GameplayService.SheepResult;
import com.camelgames.doomsdayserver.gameplay13885.Stage3GameplayService.TlousResult;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.ApplicationBeanFactory;

/**
 * AOZ 1.3.885 Gameplay JSON Bridge Servlet (/gameplay_13885).
 * Executes Batch 1 (MonthPay 930241-930243, TitanPlan 730210-730213) and
 * Batch 2 (SevenDayPlan 971700-971703, ArmsRace 971020-971023,
 * RisingSunStore 930340-930342, Cosmetic 60044-60047) through transactional RequestContext
 * serialized per-user via Batch2GameplayService.instance.lockFor(uid) outside ctx.begin()
 * to guarantee InnoDB/memory lock ordering and strict read-committed consistency.
 */
public class Gameplay13885Servlet extends HttpServlet {
    private static final long serialVersionUID = 138850003L;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }

    private Long parseLongStrict(HttpServletRequest req, String name) {
        String s = req.getParameter(name);
        if (s == null || s.trim().isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(s.trim());
        } catch (Exception e) {
            return null;
        }
    }

    private Integer parseIntStrict(HttpServletRequest req, String name) {
        Long val = parseLongStrict(req, name);
        if (val == null || val.longValue() < Integer.MIN_VALUE || val.longValue() > Integer.MAX_VALUE) {
            return null;
        }
        return val.intValue();
    }

    private long parseOptionalLongStrict(HttpServletRequest req, String name, long defVal) {
        String s = req.getParameter(name);
        if (s == null || s.trim().isEmpty()) {
            return defVal;
        }
        try {
            return Long.parseLong(s.trim());
        } catch (Exception e) {
            return -1L;
        }
    }

    private long resolveLatestUid() {
        try {
            JdbcTemplate tpl = (JdbcTemplate) ApplicationBeanFactory.getBean("jdbcTemplate");
            if (tpl != null) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> rows = tpl.queryForList("SELECT id FROM user_info ORDER BY id DESC LIMIT 1");
                if (rows != null && !rows.isEmpty()) {
                    return ((Number) rows.get(0).get("id")).longValue();
                }
            }
        } catch (Exception e) {
            LoggerService.error("[Gameplay13885Servlet] resolveLatestUid error", e);
        }
        return 0L;
    }

    private Map<String, Object> packMonthPay(MonthPayResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("actId", r.actId);
        m.put("d", r.signDays);
        m.put("can_d", r.canSignDay);
        m.put("p", r.processDay);
        m.put("g", r.rewardIndex);
        m.put("tl", r.leftTime);
        m.put("fc", r.freeChestClaimed);
        m.put("days", r.daySchedule);
        m.put("rw", Gameplay13885Service.instance.toRewardMaps(r.grantedRewards));
        m.put("rwSummary", Gameplay13885Service.instance.formatRewardSummary(r.grantedRewards));
        return m;
    }

    private Map<String, Object> packTitanPlan(TitanPlanResult r) {
        Map<String, Object> m = new LinkedHashMap<String, Object>();
        m.put("actId", r.actId);
        m.put("sg", r.selectGid);
        m.put("lg", r.lockGid);
        m.put("bought", r.bought);
        m.put("frc", r.freeClaimed);
        m.put("refunded", r.refunded);
        m.put("unlockedDays", r.unlockedDays);
        m.put("claimedDaysMask", r.claimedDaysMask);
        m.put("packs", r.packs);
        m.put("days", r.days);
        m.put("fre", Gameplay13885Service.instance.toRewardMaps(r.freeChestRewards));
        m.put("r", Gameplay13885Service.instance.toRewardMaps(r.grantedRewards));
        m.put("rSummary", Gameplay13885Service.instance.formatRewardSummary(r.grantedRewards));
        return m;
    }

    private void writeJson(HttpServletResponse resp, Map<String, Object> out) throws IOException {
        resp.getOutputStream().write(JSON.toJSONString(out).getBytes("UTF-8"));
    }

    private Map<String, Object> buildFullEntryHub(UserInfo user, MonthPayResult mp, TitanPlanResult tp,
            SevenDayPlanResult sd, ArmsRaceResult ar, RisingSunStoreResult rs, CosmeticResult cos,
            SignInBpResult sb, BlindBoxResult bb, RecallUsersResult rc, GiveFlowerResult gf, AllianceRechargeResult ar1) {
        return buildFullEntryHub(user, mp, tp, sd, ar, rs, cos, sb, bb, rc, gf, ar1, null, null, null, null, null, null, null, null, null);
    }

    private Map<String, Object> buildFullEntryHub(UserInfo user, MonthPayResult mp, TitanPlanResult tp,
            SevenDayPlanResult sd, ArmsRaceResult ar, RisingSunStoreResult rs, CosmeticResult cos,
            SignInBpResult sb, BlindBoxResult bb, RecallUsersResult rc, GiveFlowerResult gf, AllianceRechargeResult ar1,
            CollectionResult col, WarplaneResult wp, HeroBondsResult hb, AdjutantLotteryResult adj, MagicWorkshopResult mw) {
        return buildFullEntryHub(user, mp, tp, sd, ar, rs, cos, sb, bb, rc, gf, ar1, col, wp, hb, adj, mw, null, null, null, null);
    }

    private Map<String, Object> buildFullEntryHub(UserInfo user, MonthPayResult mp, TitanPlanResult tp,
            SevenDayPlanResult sd, ArmsRaceResult ar, RisingSunStoreResult rs, CosmeticResult cos,
            SignInBpResult sb, BlindBoxResult bb, RecallUsersResult rc, GiveFlowerResult gf, AllianceRechargeResult ar1,
            CollectionResult col, WarplaneResult wp, HeroBondsResult hb, AdjutantLotteryResult adj, MagicWorkshopResult mw,
            SheepResult sh, PinballResult pb, DigOresResult dg, TlousResult tl) {
        Map<String, Object> hub = Batch2GameplayService.instance.buildEntryHub(user, mp, tp, sd, ar, rs, cos);
        Map<String, Object> s1 = Stage1GameplayService.instance.buildStage1RedCounts(user, sb, bb, rc, gf, ar1);
        Map<String, Object> s2 = Stage2GameplayService.instance.buildStage2RedCounts(user, col, wp, hb, adj, mw);
        Map<String, Object> s3 = Stage3GameplayService.instance.buildStage3RedCounts(user, sh, pb, dg, tl);
        int baseRed = (hub.get("redCount") instanceof Number) ? ((Number) hub.get("redCount")).intValue() : 0;
        int s1Red = (s1.get("redStage1") instanceof Number) ? ((Number) s1.get("redStage1")).intValue() : 0;
        int s2Red = (s2.get("redStage2") instanceof Number) ? ((Number) s2.get("redStage2")).intValue() : 0;
        int s3Red = (s3.get("redStage3") instanceof Number) ? ((Number) s3.get("redStage3")).intValue() : 0;
        hub.putAll(s1);
        hub.putAll(s2);
        hub.putAll(s3);
        hub.put("redCount", baseRed + s1Red + s2Red + s3Red);
        return hub;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("Cache-Control", "no-store");

        String op = req.getParameter("op");
        if (op == null || op.trim().isEmpty()) op = "status";
        op = op.trim();

        Map<String, Object> out = new LinkedHashMap<String, Object>();
        out.put("op", op);

        String rawUid = req.getParameter("uid");
        if ("status".equals(op) && (rawUid == null || rawUid.trim().isEmpty())) {
            out.put("ok", true);
            out.put("message", "AOZ 1.3.885 Gameplay Service Ready (Batch1: MonthPay/TitanPlan, Batch2: SevenDays/ArmsRace/RisingSunStore/Cosmetic, Stage1: SignInBP/BlindBox/Recall/GiveFlower/AllianceRecharge, Stage2: Collection/Warplane/HeroBonds/Adjutant/MagicWorkshop, Stage3: Sheep/Pinball/DigOres/TLOUS)");
            out.put("latestUid", resolveLatestUid());
            writeJson(resp, out);
            return;
        }

        Long parsedUid = parseLongStrict(req, "uid");
        if (parsedUid == null || parsedUid.longValue() <= 0L) {
            out.put("ok", false);
            out.put("message", "缺少或非法的 uid 参数");
            writeJson(resp, out);
            return;
        }
        long uid = parsedUid.longValue();
        long actId = parseOptionalLongStrict(req, "aid", 0L);
        if (actId < 0L) {
            out.put("ok", false);
            out.put("message", "非法的 aid 参数");
            writeJson(resp, out);
            return;
        }

        synchronized (Batch2GameplayService.instance.lockFor(uid)) {
            RequestContext ctx = RequestContext.newInstance();
            ctx.begin();
            boolean committed = false;
            try {
                UserInfo user = AccountService.instance.getUserInfo(uid);
                if (user == null) {
                    out.put("ok", false);
                    out.put("message", "找不到玩家 uid=" + uid);
                } else if ("status".equals(op)) {
                    out.put("ok", true);
                    out.put("message", "AOZ 1.3.885 Gameplay Service Ready");
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("monthpay_panel".equals(op)) {
                    MonthPayResult r = Gameplay13885Service.instance.queryMonthPayPanel(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 930241);
                    out.put("message", r.message);
                    out.put("monthPay", packMonthPay(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, r, null, null, null, null, null, null, null, null, null, null));
                } else if ("monthpay_sign".equals(op)) {
                    MonthPayResult r = Gameplay13885Service.instance.doMonthPaySign(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 930242);
                    out.put("message", r.message);
                    out.put("monthPay", packMonthPay(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, r, null, null, null, null, null, null, null, null, null, null));
                } else if ("monthpay_freechest".equals(op)) {
                    MonthPayResult r = Gameplay13885Service.instance.doMonthPayFreeChest(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 930243);
                    out.put("message", r.message);
                    out.put("monthPay", packMonthPay(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, r, null, null, null, null, null, null, null, null, null, null));
                } else if ("titan_query".equals(op)) {
                    TitanPlanResult r = Gameplay13885Service.instance.queryTitanPlan(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 730210);
                    out.put("message", r.message);
                    out.put("titanPlan", packTitanPlan(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, r, null, null, null, null, null, null, null, null, null));
                } else if ("titan_select".equals(op)) {
                    Integer gid = parseIntStrict(req, "gid");
                    if (gid == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 gid 参数");
                    } else {
                        TitanPlanResult r = Gameplay13885Service.instance.selectTitanPlan(user, actId, gid);
                        out.put("ok", r.ok);
                        out.put("action", 730211);
                        out.put("message", r.message);
                        out.put("titanPlan", packTitanPlan(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, r, null, null, null, null, null, null, null, null, null));
                    }
                } else if ("titan_take".equals(op)) {
                    Long allRaw = parseLongStrict(req, "all");
                    if (req.getParameter("all") != null && allRaw == null) {
                        out.put("ok", false);
                        out.put("message", "非法的 all 参数");
                    } else {
                        boolean all = (allRaw != null && allRaw.longValue() != 0L);
                        Integer dayObj = parseIntStrict(req, "day");
                        if (!all && dayObj == null) {
                            out.put("ok", false);
                            out.put("message", "缺少或非法的 day 参数");
                        } else {
                            int day = (dayObj != null) ? dayObj.intValue() : 1;
                            TitanPlanResult r = Gameplay13885Service.instance.takeTitanPlanReward(user, actId, all, day);
                            out.put("ok", r.ok);
                            out.put("action", 730212);
                            out.put("message", r.message);
                            out.put("titanPlan", packTitanPlan(r));
                            out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                            out.put("entryHub", buildFullEntryHub(user, null, r, null, null, null, null, null, null, null, null, null));
                        }
                    }
                } else if ("titan_onetime".equals(op)) {
                    TitanPlanResult r = Gameplay13885Service.instance.takeTitanPlanOneTimeReward(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 730213);
                    out.put("message", r.message);
                    out.put("titanPlan", packTitanPlan(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, r, null, null, null, null, null, null, null, null, null));
                } else if ("sevendays_query".equals(op)) {
                    SevenDayPlanResult r = Batch2GameplayService.instance.querySevenDayPlan(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971700);
                    out.put("message", r.message);
                    out.put("sevenDays", Batch2GameplayService.instance.packSevenDayPlan(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, r, null, null, null, null, null, null, null, null));
                } else if ("sevendays_progress".equals(op)) {
                    Integer day = parseIntStrict(req, "day");
                    Integer idx = parseIntStrict(req, "idx");
                    if (day == null || idx == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 day/idx 参数");
                    } else {
                        SevenDayPlanResult r = Batch2GameplayService.instance.advanceSevenDayTask(user, actId, day, idx);
                        out.put("ok", r.ok);
                        out.put("action", 971700);
                        out.put("message", r.message);
                        out.put("sevenDays", Batch2GameplayService.instance.packSevenDayPlan(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, r, null, null, null, null, null, null, null, null));
                    }
                } else if ("sevendays_reward".equals(op)) {
                    Integer type = parseIntStrict(req, "type");
                    Integer p1 = parseIntStrict(req, "p1");
                    Integer p2 = parseIntStrict(req, "p2");
                    if (type == null || p1 == null || (type.intValue() == 1 && p2 == null)) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 type/p1/p2 参数");
                    } else {
                        List<Integer> param = new ArrayList<Integer>();
                        param.add(p1);
                        if (type.intValue() == 1) {
                            param.add(p2);
                        }
                        SevenDayPlanResult r = Batch2GameplayService.instance.claimSevenDayReward(user, actId, type, param);
                        out.put("ok", r.ok);
                        out.put("action", 971701);
                        out.put("message", r.message);
                        out.put("sevenDays", Batch2GameplayService.instance.packSevenDayPlan(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, r, null, null, null, null, null, null, null, null));
                    }
                } else if ("sevendays_challenge".equals(op)) {
                    Integer lv = parseIntStrict(req, "lv");
                    if (lv == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 lv 参数");
                    } else {
                        SevenDayPlanResult r = Batch2GameplayService.instance.challengeSevenDayBoss(user, actId, lv);
                        out.put("ok", r.ok);
                        out.put("action", 971702);
                        out.put("message", r.message);
                        out.put("sevenDays", Batch2GameplayService.instance.packSevenDayPlan(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, r, null, null, null, null, null, null, null, null));
                    }
                } else if ("armsrace_query".equals(op)) {
                    ArmsRaceResult r = Batch2GameplayService.instance.queryArmsRace(user);
                    out.put("ok", r.ok);
                    out.put("action", 971020);
                    out.put("message", r.message);
                    out.put("armsRace", Batch2GameplayService.instance.packArmsRace(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, r, null, null, null, null, null, null, null));
                } else if ("armsrace_train".equals(op)) {
                    Integer delta = parseIntStrict(req, "delta");
                    if (delta == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 delta 参数");
                    } else {
                        ArmsRaceResult r = Batch2GameplayService.instance.trainArmsRaceScore(user, delta);
                        out.put("ok", r.ok);
                        out.put("action", 971020);
                        out.put("message", r.message);
                        out.put("armsRace", Batch2GameplayService.instance.packArmsRace(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, r, null, null, null, null, null, null, null));
                    }
                } else if ("armsrace_scorereward".equals(op)) {
                    Integer score = parseIntStrict(req, "score");
                    if (score == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 score 参数");
                    } else {
                        ArmsRaceResult r = Batch2GameplayService.instance.claimArmsRaceScoreReward(user, score);
                        out.put("ok", r.ok);
                        out.put("action", 971021);
                        out.put("message", r.message);
                        out.put("armsRace", Batch2GameplayService.instance.packArmsRace(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, r, null, null, null, null, null, null, null));
                    }
                } else if ("armsrace_badgebox".equals(op)) {
                    Integer badge = parseIntStrict(req, "badge");
                    if (badge == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 badge 参数");
                    } else {
                        ArmsRaceResult r = Batch2GameplayService.instance.claimArmsRaceBadgeBox(user, badge);
                        out.put("ok", r.ok);
                        out.put("action", 971022);
                        out.put("message", r.message);
                        out.put("armsRace", Batch2GameplayService.instance.packArmsRace(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, r, null, null, null, null, null, null, null));
                    }
                } else if ("armsrace_switchday".equals(op)) {
                    Integer day = parseIntStrict(req, "day");
                    if (day == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 day 参数");
                    } else {
                        ArmsRaceResult r = Batch2GameplayService.instance.switchArmsRaceDay(user, day);
                        out.put("ok", r.ok);
                        out.put("action", 971023);
                        out.put("message", r.message);
                        out.put("armsRace", Batch2GameplayService.instance.packArmsRace(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, r, null, null, null, null, null, null, null));
                    }
                } else if ("rsstore_query".equals(op)) {
                    RisingSunStoreResult r = Batch2GameplayService.instance.queryRisingSunStore(user);
                    out.put("ok", r.ok);
                    out.put("action", 930340);
                    out.put("message", r.message);
                    out.put("risingSunStore", Batch2GameplayService.instance.packRisingSunStore(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, null, r, null, null, null, null, null, null));
                } else if ("rsstore_take".equals(op)) {
                    Integer gt = parseIntStrict(req, "gt");
                    Integer gid = parseIntStrict(req, "gid");
                    if (gt == null || gid == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 gt/gid 参数");
                    } else {
                        RisingSunStoreResult r = Batch2GameplayService.instance.takeRisingSunReward(user, gt, gid);
                        out.put("ok", r.ok);
                        out.put("action", 930341);
                        out.put("message", r.message);
                        out.put("risingSunStore", Batch2GameplayService.instance.packRisingSunStore(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, r, null, null, null, null, null, null));
                    }
                } else if ("rsstore_ack".equals(op)) {
                    RisingSunStoreResult r = Batch2GameplayService.instance.ackRisingSunChange(user);
                    out.put("ok", r.ok);
                    out.put("action", 930342);
                    out.put("message", r.message);
                    out.put("risingSunStore", Batch2GameplayService.instance.packRisingSunStore(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, null, r, null, null, null, null, null, null));
                } else if ("cosmetic_query".equals(op)) {
                    CosmeticResult r = Batch2GameplayService.instance.queryCosmetic(user, null);
                    out.put("ok", r.ok);
                    out.put("action", 60044);
                    out.put("message", r.message);
                    out.put("cosmetic", Batch2GameplayService.instance.packCosmetic(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, r, null, null, null, null, null));
                } else if ("cosmetic_claim".equals(op)) {
                    Integer stage = parseIntStrict(req, "stage");
                    if (stage == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 stage 参数");
                    } else {
                        CosmeticResult r = Batch2GameplayService.instance.claimCosmeticReward(user, stage);
                        out.put("ok", r.ok);
                        out.put("action", 60045);
                        out.put("message", r.message);
                        out.put("cosmetic", Batch2GameplayService.instance.packCosmetic(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, r, null, null, null, null, null));
                    }
                } else if ("cosmetic_visible".equals(op)) {
                    Integer visVal = parseIntStrict(req, "visible");
                    if (visVal == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 visible 参数");
                    } else {
                        boolean vis = visVal.intValue() != 0;
                        CosmeticResult r = Batch2GameplayService.instance.switchCosmeticVisible(user, vis);
                        out.put("ok", r.ok);
                        out.put("action", 60046);
                        out.put("message", r.message);
                        out.put("cosmetic", Batch2GameplayService.instance.packCosmetic(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, r, null, null, null, null, null));
                    }
                } else if ("cosmetic_wearbg".equals(op)) {
                    Integer gid = parseIntStrict(req, "gid");
                    if (gid == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 gid 参数");
                    } else {
                        CosmeticResult r = Batch2GameplayService.instance.wearCosmeticProfileBg(user, gid);
                        out.put("ok", r.ok);
                        out.put("action", 60047);
                        out.put("message", r.message);
                        out.put("cosmetic", Batch2GameplayService.instance.packCosmetic(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, r, null, null, null, null, null));
                    }
                } else if ("cosmetic_addpt".equals(op)) {
                    Integer pt = parseIntStrict(req, "pt");
                    if (pt == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 pt 参数");
                    } else {
                        CosmeticResult r = Batch2GameplayService.instance.addCosmeticPoints(user, pt);
                        out.put("ok", r.ok);
                        out.put("action", 60044);
                        out.put("message", r.message);
                        out.put("cosmetic", Batch2GameplayService.instance.packCosmetic(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, r, null, null, null, null, null));
                    }
                } else if ("signinbp_query".equals(op)) {
                    SignInBpResult r = Stage1GameplayService.instance.querySignInBp(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 830030);
                    out.put("message", r.message);
                    out.put("signinBp", Stage1GameplayService.instance.packSignInBp(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, r, null, null, null, null));
                } else if ("signinbp_claim".equals(op)) {
                    Integer day = parseIntStrict(req, "day");
                    Integer paid = parseIntStrict(req, "paid");
                    Integer resign = parseIntStrict(req, "resign");
                    if (day == null || (req.getParameter("paid") != null && paid == null)
                            || (req.getParameter("resign") != null && resign == null)) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 day/paid/resign 参数");
                    } else {
                        int p = (paid != null) ? paid.intValue() : 0;
                        int rsVal = (resign != null) ? resign.intValue() : 0;
                        SignInBpResult r = Stage1GameplayService.instance.claimSignInBp(user, actId, day.intValue(), p, rsVal);
                        out.put("ok", r.ok);
                        out.put("action", 830031);
                        out.put("message", r.message);
                        out.put("signinBp", Stage1GameplayService.instance.packSignInBp(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, r, null, null, null, null));
                    }
                } else if ("signinbp_unlock_bp".equals(op)) {
                    SignInBpResult r = Stage1GameplayService.instance.unlockSignInBp(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 830031);
                    out.put("message", r.message);
                    out.put("signinBp", Stage1GameplayService.instance.packSignInBp(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, r, null, null, null, null));
                } else if ("blindbox_query".equals(op)) {
                    BlindBoxResult r = Stage1GameplayService.instance.queryBlindBox(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971221);
                    out.put("message", r.message);
                    out.put("blindBox", Stage1GameplayService.instance.packBlindBox(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, r, null, null, null));
                } else if ("blindbox_setcolor".equals(op)) {
                    Integer color = parseIntStrict(req, "color");
                    if (req.getParameter("color") != null && color == null) {
                        out.put("ok", false);
                        out.put("message", "非法的 color 参数");
                    } else {
                        BlindBoxResult r = Stage1GameplayService.instance.setBlindBoxColor(user, actId, color);
                        out.put("ok", r.ok);
                        out.put("action", 971222);
                        out.put("message", r.message);
                        out.put("blindBox", Stage1GameplayService.instance.packBlindBox(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, r, null, null, null));
                    }
                } else if ("blindbox_fill".equals(op)) {
                    Integer num = parseIntStrict(req, "num");
                    if (num == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 num 参数");
                    } else {
                        BlindBoxResult r = Stage1GameplayService.instance.fillBlindBoxGrid(user, actId, num.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 971223);
                        out.put("message", r.message);
                        out.put("blindBox", Stage1GameplayService.instance.packBlindBox(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, r, null, null, null));
                    }
                } else if ("blindbox_openbox".equals(op)) {
                    Integer id = parseIntStrict(req, "id");
                    if (id == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 id 参数");
                    } else {
                        BlindBoxResult r = Stage1GameplayService.instance.openBlindBoxRewardBox(user, actId, id.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 971227);
                        out.put("message", r.message);
                        out.put("blindBox", Stage1GameplayService.instance.packBlindBox(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, r, null, null, null));
                    }
                } else if ("blindbox_milestone".equals(op)) {
                    Integer point = parseIntStrict(req, "point");
                    if (point == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 point 参数");
                    } else {
                        BlindBoxResult r = Stage1GameplayService.instance.claimBlindBoxMilestone(user, actId, point.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 971224);
                        out.put("message", r.message);
                        out.put("blindBox", Stage1GameplayService.instance.packBlindBox(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, r, null, null, null));
                    }
                } else if ("blindbox_rank".equals(op)) {
                    BlindBoxResult r = Stage1GameplayService.instance.queryBlindBoxRank(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971225);
                    out.put("message", r.message);
                    out.put("blindBox", Stage1GameplayService.instance.packBlindBox(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, r, null, null, null));
                } else if ("recall_query".equals(op)) {
                    RecallUsersResult r = Stage1GameplayService.instance.queryRecall(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971002);
                    out.put("message", r.message);
                    out.put("recallUsers", Stage1GameplayService.instance.packRecallUsers(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, r, null, null));
                } else if ("recall_accept".equals(op)) {
                    RecallUsersResult r = Stage1GameplayService.instance.acceptRecall(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971001);
                    out.put("message", r.message);
                    out.put("recallUsers", Stage1GameplayService.instance.packRecallUsers(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, r, null, null));
                } else if ("recall_sign".equals(op)) {
                    Integer day = parseIntStrict(req, "day");
                    if (req.getParameter("day") != null && day == null) {
                        out.put("ok", false);
                        out.put("message", "非法的 day 参数");
                    } else {
                        RecallUsersResult r = Stage1GameplayService.instance.signRecall(user, actId, day);
                        out.put("ok", r.ok);
                        out.put("action", 971003);
                        out.put("message", r.message);
                        out.put("recallUsers", Stage1GameplayService.instance.packRecallUsers(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, r, null, null));
                    }
                } else if ("recall_recommend".equals(op)) {
                    Integer serverId = parseIntStrict(req, "serverId");
                    if (req.getParameter("serverId") != null && serverId == null) {
                        out.put("ok", false);
                        out.put("message", "非法的 serverId 参数");
                    } else {
                        RecallUsersResult r = Stage1GameplayService.instance.recommendRecallServer(user, actId, serverId);
                        out.put("ok", r.ok);
                        out.put("action", 890003);
                        out.put("message", r.message);
                        out.put("recallUsers", Stage1GameplayService.instance.packRecallUsers(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, r, null, null));
                    }
                } else if ("giveflower_query".equals(op)) {
                    GiveFlowerResult r = Stage1GameplayService.instance.queryGiveFlower(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 63100);
                    out.put("message", r.message);
                    out.put("giveFlower", Stage1GameplayService.instance.packGiveFlower(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, r, null));
                } else if ("giveflower_search".equals(op)) {
                    String q = req.getParameter("q");
                    GiveFlowerResult r = Stage1GameplayService.instance.searchGiveFlowerUsers(user, actId, q);
                    out.put("ok", r.ok);
                    out.put("action", 63102);
                    out.put("message", r.message);
                    out.put("giveFlower", Stage1GameplayService.instance.packGiveFlower(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, r, null));
                } else if ("giveflower_send".equals(op)) {
                    Long targetUid = parseLongStrict(req, "targetUid");
                    Integer effectId = parseIntStrict(req, "effectId");
                    Integer count = parseIntStrict(req, "count");
                    if (targetUid == null || effectId == null || count == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 targetUid/effectId/count 参数");
                    } else {
                        GiveFlowerResult r = Stage1GameplayService.instance.sendGiveFlower(
                                user, actId, targetUid.longValue(), effectId.intValue(), count.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 63105);
                        out.put("message", r.message);
                        out.put("giveFlower", Stage1GameplayService.instance.packGiveFlower(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, r, null));
                    }
                } else if ("giveflower_milestone".equals(op)) {
                    Integer level = parseIntStrict(req, "level");
                    if (level == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 level 参数");
                    } else {
                        GiveFlowerResult r = Stage1GameplayService.instance.claimGiveFlowerMilestone(user, actId, level.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 63104);
                        out.put("message", r.message);
                        out.put("giveFlower", Stage1GameplayService.instance.packGiveFlower(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, r, null));
                    }
                } else if ("giveflower_charm".equals(op)) {
                    Integer level = parseIntStrict(req, "level");
                    if (level == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 level 参数");
                    } else {
                        GiveFlowerResult r = Stage1GameplayService.instance.claimGiveFlowerCharm(user, actId, level.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 63111);
                        out.put("message", r.message);
                        out.put("giveFlower", Stage1GameplayService.instance.packGiveFlower(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, r, null));
                    }
                } else if ("giveflower_records".equals(op)) {
                    GiveFlowerResult r = Stage1GameplayService.instance.queryGiveFlowerRecords(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 63108);
                    out.put("message", r.message);
                    out.put("giveFlower", Stage1GameplayService.instance.packGiveFlower(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, r, null));
                } else if ("alliancerecharge_query".equals(op)) {
                    AllianceRechargeResult r = Stage1GameplayService.instance.queryAllianceRecharge(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971600);
                    out.put("message", r.message);
                    out.put("allianceRecharge", Stage1GameplayService.instance.packAllianceRecharge(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, r));
                } else if ("alliancerecharge_claim".equals(op)) {
                    Integer lv = parseIntStrict(req, "lv");
                    Integer pa = parseIntStrict(req, "pa");
                    if (lv == null || pa == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 lv/pa 参数");
                    } else {
                        AllianceRechargeResult r = Stage1GameplayService.instance.claimAllianceRechargeReward(
                                user, actId, lv.intValue(), pa.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 971601);
                        out.put("message", r.message);
                        out.put("allianceRecharge", Stage1GameplayService.instance.packAllianceRecharge(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, r));
                    }
                } else if ("alliancerecharge_rank".equals(op)) {
                    AllianceRechargeResult r = Stage1GameplayService.instance.queryAllianceRechargeRank(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971602);
                    out.put("message", r.message);
                    out.put("allianceRecharge", Stage1GameplayService.instance.packAllianceRecharge(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, r));
                } else if ("alliancerecharge_thumb".equals(op)) {
                    Long tid = parseLongStrict(req, "tid");
                    if (tid == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 tid 参数");
                    } else {
                        AllianceRechargeResult r = Stage1GameplayService.instance.thumbAllianceRechargeRank(user, actId, tid.longValue());
                        out.put("ok", r.ok);
                        out.put("action", 971603);
                        out.put("message", r.message);
                        out.put("allianceRecharge", Stage1GameplayService.instance.packAllianceRecharge(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, r));
                    }
                } else if ("alliancerecharge_addscore".equals(op)) {
                    Integer delta = parseIntStrict(req, "delta");
                    if (delta == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 delta 参数");
                    } else {
                        AllianceRechargeResult r = Stage1GameplayService.instance.addAllianceRechargeScore(user, actId, delta.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 971600);
                        out.put("message", r.message);
                        out.put("allianceRecharge", Stage1GameplayService.instance.packAllianceRecharge(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, r));
                    }
                } else if ("collection_query".equals(op)) {
                    CollectionResult r = Stage2GameplayService.instance.queryCollection(user);
                    out.put("ok", r.ok);
                    out.put("action", 971201);
                    out.put("message", r.message);
                    out.put("collection", Stage2GameplayService.instance.packCollection(r));
                    out.put("effectBonus", Stage2GameplayService.instance.buildEffectBonus(user));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, r, null, null, null, null));
                } else if ("collection_recruit".equals(op)) {
                    Integer mode = parseIntStrict(req, "mode");
                    Integer count = parseIntStrict(req, "count");
                    if (mode == null || count == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 mode/count 参数");
                    } else {
                        CollectionResult r = Stage2GameplayService.instance.recruitCollection(user, mode.intValue(), count.intValue());
                        out.put("ok", r.ok);
                        out.put("action", (mode.intValue() == 3) ? 971208 : 971201);
                        out.put("message", r.message);
                        out.put("collection", Stage2GameplayService.instance.packCollection(r));
                        out.put("effectBonus", Stage2GameplayService.instance.buildEffectBonus(user));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, r, null, null, null, null));
                    }
                } else if ("collection_starup".equals(op)) {
                    Integer gid = parseIntStrict(req, "gid");
                    if (gid == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 gid 参数");
                    } else {
                        CollectionResult r = Stage2GameplayService.instance.starUpCollection(user, gid.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 971202);
                        out.put("message", r.message);
                        out.put("collection", Stage2GameplayService.instance.packCollection(r));
                        out.put("effectBonus", Stage2GameplayService.instance.buildEffectBonus(user));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, r, null, null, null, null));
                    }
                } else if ("collection_wish".equals(op)) {
                    Integer gid = parseIntStrict(req, "gid");
                    if (gid == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 gid 参数");
                    } else {
                        CollectionResult r = Stage2GameplayService.instance.selectCollectionWish(user, gid.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 971203);
                        out.put("message", r.message);
                        out.put("collection", Stage2GameplayService.instance.packCollection(r));
                        out.put("effectBonus", Stage2GameplayService.instance.buildEffectBonus(user));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, r, null, null, null, null));
                    }
                } else if ("collection_wish_reward".equals(op)) {
                    Integer gid = parseIntStrict(req, "gid");
                    if (gid == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 gid 参数");
                    } else {
                        CollectionResult r = Stage2GameplayService.instance.claimCollectionWishReward(user, gid.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 971204);
                        out.put("message", r.message);
                        out.put("collection", Stage2GameplayService.instance.packCollection(r));
                        out.put("effectBonus", Stage2GameplayService.instance.buildEffectBonus(user));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, r, null, null, null, null));
                    }
                } else if ("collection_skin".equals(op)) {
                    Integer gid = parseIntStrict(req, "gid");
                    Integer inBattle = parseIntStrict(req, "inBattle");
                    if (gid == null || (req.getParameter("inBattle") != null && inBattle == null)) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 gid/inBattle 参数");
                    } else {
                        int ib = (inBattle != null) ? inBattle.intValue() : 0;
                        CollectionResult r = Stage2GameplayService.instance.setCollectionSkin(user, gid.intValue(), ib);
                        out.put("ok", r.ok);
                        out.put("action", (ib != 0) ? 971206 : 971205);
                        out.put("message", r.message);
                        out.put("collection", Stage2GameplayService.instance.packCollection(r));
                        out.put("effectBonus", Stage2GameplayService.instance.buildEffectBonus(user));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, r, null, null, null, null));
                    }
                } else if ("warplane_query".equals(op)) {
                    WarplaneResult r = Stage2GameplayService.instance.queryWarplane(user);
                    out.put("ok", r.ok);
                    out.put("action", 62012);
                    out.put("message", r.message);
                    out.put("warplane", Stage2GameplayService.instance.packWarplane(r));
                    out.put("effectBonus", Stage2GameplayService.instance.buildEffectBonus(user));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, r, null, null, null));
                } else if ("warplane_equip_upgrade".equals(op)) {
                    Integer equipId = parseIntStrict(req, "equipId");
                    if (equipId == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 equipId 参数");
                    } else {
                        WarplaneResult r = Stage2GameplayService.instance.upgradeWarplaneEquip(user, equipId.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 62012);
                        out.put("message", r.message);
                        out.put("warplane", Stage2GameplayService.instance.packWarplane(r));
                        out.put("effectBonus", Stage2GameplayService.instance.buildEffectBonus(user));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, r, null, null, null));
                    }
                } else if ("warplane_skill_upgrade".equals(op)) {
                    Integer skillGid = parseIntStrict(req, "skillGid");
                    if (skillGid == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 skillGid 参数");
                    } else {
                        WarplaneResult r = Stage2GameplayService.instance.upgradeWarplaneSkill(user, skillGid.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 62013);
                        out.put("message", r.message);
                        out.put("warplane", Stage2GameplayService.instance.packWarplane(r));
                        out.put("effectBonus", Stage2GameplayService.instance.buildEffectBonus(user));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, r, null, null, null));
                    }
                } else if ("warplane_wingman_slot".equals(op)) {
                    Integer slot = parseIntStrict(req, "slot");
                    Integer equipId = parseIntStrict(req, "equipId");
                    if (slot == null || equipId == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 slot/equipId 参数");
                    } else {
                        WarplaneResult r = Stage2GameplayService.instance.equipWingmanSlot(user, slot.intValue(), equipId.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 62012);
                        out.put("message", r.message);
                        out.put("warplane", Stage2GameplayService.instance.packWarplane(r));
                        out.put("effectBonus", Stage2GameplayService.instance.buildEffectBonus(user));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, r, null, null, null));
                    }
                } else if ("herobonds_query".equals(op)) {
                    HeroBondsResult r = Stage2GameplayService.instance.queryHeroBonds(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 970700);
                    out.put("message", r.message);
                    out.put("heroBonds", Stage2GameplayService.instance.packHeroBonds(r));
                    out.put("effectBonus", Stage2GameplayService.instance.buildEffectBonus(user));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null, null));
                } else if ("herobonds_activate".equals(op)) {
                    Integer bondId = parseIntStrict(req, "bondId");
                    if (bondId == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 bondId 参数");
                    } else {
                        HeroBondsResult r = Stage2GameplayService.instance.activateHeroBond(user, actId, bondId.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 970700);
                        out.put("message", r.message);
                        out.put("heroBonds", Stage2GameplayService.instance.packHeroBonds(r));
                        out.put("effectBonus", Stage2GameplayService.instance.buildEffectBonus(user));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null, null));
                    }
                } else if ("herobonds_upgrade".equals(op)) {
                    Integer bondId = parseIntStrict(req, "bondId");
                    if (bondId == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 bondId 参数");
                    } else {
                        HeroBondsResult r = Stage2GameplayService.instance.upgradeHeroBond(user, actId, bondId.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 970700);
                        out.put("message", r.message);
                        out.put("heroBonds", Stage2GameplayService.instance.packHeroBonds(r));
                        out.put("effectBonus", Stage2GameplayService.instance.buildEffectBonus(user));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null, null));
                    }
                } else if ("herobonds_takereward".equals(op)) {
                    Integer bondId = parseIntStrict(req, "bondId");
                    if (req.getParameter("bondId") != null && bondId == null) {
                        out.put("ok", false);
                        out.put("message", "非法的 bondId 参数");
                    } else {
                        int bid = (bondId != null) ? bondId.intValue() : 0;
                        HeroBondsResult r = Stage2GameplayService.instance.takeHeroBondReward(user, actId, bid);
                        out.put("ok", r.ok);
                        out.put("action", 970701);
                        out.put("message", r.message);
                        out.put("heroBonds", Stage2GameplayService.instance.packHeroBonds(r));
                        out.put("effectBonus", Stage2GameplayService.instance.buildEffectBonus(user));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null, null));
                    }
                } else if ("adjutant_query".equals(op)) {
                    AdjutantLotteryResult r = Stage2GameplayService.instance.queryAdjutantLottery(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 930130);
                    out.put("message", r.message);
                    out.put("adjutantLottery", Stage2GameplayService.instance.packAdjutantLottery(r));
                    out.put("effectBonus", Stage2GameplayService.instance.buildEffectBonus(user));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null));
                } else if ("adjutant_draw".equals(op)) {
                    Integer num = parseIntStrict(req, "num");
                    if (num == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 num 参数");
                    } else {
                        AdjutantLotteryResult r = Stage2GameplayService.instance.drawAdjutantLottery(user, actId, num.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 930132);
                        out.put("message", r.message);
                        out.put("adjutantLottery", Stage2GameplayService.instance.packAdjutantLottery(r));
                        out.put("effectBonus", Stage2GameplayService.instance.buildEffectBonus(user));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null));
                    }
                } else if ("adjutant_stage_reward".equals(op)) {
                    Integer stage = parseIntStrict(req, "stage");
                    if (stage == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 stage 参数");
                    } else {
                        AdjutantLotteryResult r = Stage2GameplayService.instance.claimAdjutantStageReward(user, actId, stage.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 930131);
                        out.put("message", r.message);
                        out.put("adjutantLottery", Stage2GameplayService.instance.packAdjutantLottery(r));
                        out.put("effectBonus", Stage2GameplayService.instance.buildEffectBonus(user));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null));
                    }
                } else if ("adjutant_rank".equals(op)) {
                    AdjutantLotteryResult r = Stage2GameplayService.instance.queryAdjutantRank(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 930133);
                    out.put("message", r.message);
                    out.put("adjutantLottery", Stage2GameplayService.instance.packAdjutantLottery(r));
                    out.put("effectBonus", Stage2GameplayService.instance.buildEffectBonus(user));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null));
                } else if ("magic_query".equals(op)) {
                    MagicWorkshopResult r = Stage2GameplayService.instance.queryMagicWorkshop(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971350);
                    out.put("message", r.message);
                    out.put("magicWorkshop", Stage2GameplayService.instance.packMagicWorkshop(r));
                    out.put("effectBonus", Stage2GameplayService.instance.buildEffectBonus(user));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r));
                } else if ("magic_spawn".equals(op)) {
                    MagicWorkshopResult r = Stage2GameplayService.instance.spawnMagicItem(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971354);
                    out.put("message", r.message);
                    out.put("magicWorkshop", Stage2GameplayService.instance.packMagicWorkshop(r));
                    out.put("effectBonus", Stage2GameplayService.instance.buildEffectBonus(user));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r));
                } else if ("magic_merge".equals(op)) {
                    Integer fromCell = parseIntStrict(req, "fromCell");
                    Integer toCell = parseIntStrict(req, "toCell");
                    if (fromCell == null || toCell == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 fromCell/toCell 参数");
                    } else {
                        MagicWorkshopResult r = Stage2GameplayService.instance.mergeMagicCells(user, actId, fromCell.intValue(), toCell.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 971354);
                        out.put("message", r.message);
                        out.put("magicWorkshop", Stage2GameplayService.instance.packMagicWorkshop(r));
                        out.put("effectBonus", Stage2GameplayService.instance.buildEffectBonus(user));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r));
                    }
                } else if ("magic_deliver".equals(op)) {
                    Integer orderId = parseIntStrict(req, "orderId");
                    if (orderId == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 orderId 参数");
                    } else {
                        MagicWorkshopResult r = Stage2GameplayService.instance.deliverMagicOrder(user, actId, orderId.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 971354);
                        out.put("message", r.message);
                        out.put("magicWorkshop", Stage2GameplayService.instance.packMagicWorkshop(r));
                        out.put("effectBonus", Stage2GameplayService.instance.buildEffectBonus(user));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r));
                    }
                } else if ("magic_stamina".equals(op)) {
                    Integer cost = parseIntStrict(req, "cost");
                    if (cost == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 cost 参数");
                    } else {
                        MagicWorkshopResult r = Stage2GameplayService.instance.adjustMagicStamina(user, actId, cost.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 971357);
                        out.put("message", r.message);
                        out.put("magicWorkshop", Stage2GameplayService.instance.packMagicWorkshop(r));
                        out.put("effectBonus", Stage2GameplayService.instance.buildEffectBonus(user));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r));
                    }
                } else if ("magic_handbook".equals(op)) {
                    Integer gid = parseIntStrict(req, "gid");
                    Integer lvl = parseIntStrict(req, "lvl");
                    if (gid == null || lvl == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 gid/lvl 参数");
                    } else {
                        MagicWorkshopResult r = Stage2GameplayService.instance.claimMagicHandbook(user, actId, gid.intValue(), lvl.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 971353);
                        out.put("message", r.message);
                        out.put("magicWorkshop", Stage2GameplayService.instance.packMagicWorkshop(r));
                        out.put("effectBonus", Stage2GameplayService.instance.buildEffectBonus(user));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r));
                    }
                } else if ("magic_score_reward".equals(op)) {
                    Integer score = parseIntStrict(req, "score");
                    if (score == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 score 参数");
                    } else {
                        MagicWorkshopResult r = Stage2GameplayService.instance.claimMagicScoreReward(user, actId, score.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 971352);
                        out.put("message", r.message);
                        out.put("magicWorkshop", Stage2GameplayService.instance.packMagicWorkshop(r));
                        out.put("effectBonus", Stage2GameplayService.instance.buildEffectBonus(user));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r));
                    }
                } else if ("magic_bp".equals(op)) {
                    Integer opType = parseIntStrict(req, "opType");
                    Integer target = parseIntStrict(req, "target");
                    if (opType == null || (req.getParameter("target") != null && target == null)) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 opType/target 参数");
                    } else {
                        int tgt = (target != null) ? target.intValue() : 0;
                        MagicWorkshopResult r = Stage2GameplayService.instance.operateMagicBp(user, actId, opType.intValue(), tgt);
                        out.put("ok", r.ok);
                        out.put("action", 971351);
                        out.put("message", r.message);
                        out.put("magicWorkshop", Stage2GameplayService.instance.packMagicWorkshop(r));
                        out.put("effectBonus", Stage2GameplayService.instance.buildEffectBonus(user));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r));
                    }
                } else if ("sheep_query".equals(op)) {
                    SheepResult r = Stage3GameplayService.instance.querySheep(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 970100);
                    out.put("message", r.message);
                    out.put("sheep", Stage3GameplayService.instance.packSheep(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null, null, null));
                } else if ("sheep_start".equals(op)) {
                    Integer levelId = parseIntStrict(req, "levelId");
                    if (levelId == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 levelId 参数");
                    } else {
                        SheepResult r = Stage3GameplayService.instance.startSheepLevel(user, actId, levelId.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 970101);
                        out.put("message", r.message);
                        out.put("sheep", Stage3GameplayService.instance.packSheep(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null, null, null));
                    }
                } else if ("sheep_operate".equals(op)) {
                    Integer tileId = parseIntStrict(req, "tileId");
                    Integer pass = parseIntStrict(req, "pass");
                    if ((req.getParameter("tileId") != null && tileId == null)
                            || (req.getParameter("pass") != null && pass == null)
                            || (tileId == null && pass == null)) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 tileId/pass 参数");
                    } else {
                        int passVal = (pass != null) ? pass.intValue() : 0;
                        SheepResult r = Stage3GameplayService.instance.operateSheep(user, actId, tileId, passVal);
                        out.put("ok", r.ok);
                        out.put("action", 970102);
                        out.put("message", r.message);
                        out.put("sheep", Stage3GameplayService.instance.packSheep(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null, null, null));
                    }
                } else if ("sheep_useitem".equals(op)) {
                    Integer itemType = parseIntStrict(req, "itemType");
                    if (itemType == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 itemType 参数");
                    } else {
                        SheepResult r = Stage3GameplayService.instance.useSheepItem(user, actId, itemType.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 970103);
                        out.put("message", r.message);
                        out.put("sheep", Stage3GameplayService.instance.packSheep(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null, null, null));
                    }
                } else if ("sheep_quest".equals(op)) {
                    Integer taskId = parseIntStrict(req, "taskId");
                    if (taskId == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 taskId 参数");
                    } else {
                        SheepResult r = Stage3GameplayService.instance.claimSheepQuest(user, actId, taskId.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 970105);
                        out.put("message", r.message);
                        out.put("sheep", Stage3GameplayService.instance.packSheep(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null, null, null));
                    }
                } else if ("sheep_stagereward".equals(op)) {
                    Integer levelId = parseIntStrict(req, "levelId");
                    if (levelId == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 levelId 参数");
                    } else {
                        SheepResult r = Stage3GameplayService.instance.claimSheepStageReward(user, actId, levelId.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 970106);
                        out.put("message", r.message);
                        out.put("sheep", Stage3GameplayService.instance.packSheep(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null, null, null));
                    }
                } else if ("sheep_buypower".equals(op)) {
                    Integer count = parseIntStrict(req, "count");
                    if (req.getParameter("count") != null && count == null) {
                        out.put("ok", false);
                        out.put("message", "非法的 count 参数");
                    } else {
                        int cnt = (count != null) ? count.intValue() : 1;
                        SheepResult r = Stage3GameplayService.instance.buySheepPower(user, actId, cnt);
                        out.put("ok", r.ok);
                        out.put("action", 970108);
                        out.put("message", r.message);
                        out.put("sheep", Stage3GameplayService.instance.packSheep(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null, null, null));
                    }
                } else if ("pinball_query".equals(op)) {
                    PinballResult r = Stage3GameplayService.instance.queryPinball(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 970610);
                    out.put("message", r.message);
                    out.put("pinball", Stage3GameplayService.instance.packPinball(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null, null));
                } else if ("pinball_draw".equals(op)) {
                    Integer count = parseIntStrict(req, "count");
                    if (count == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 count 参数");
                    } else {
                        PinballResult r = Stage3GameplayService.instance.drawPinball(user, actId, count.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 970612);
                        out.put("message", r.message);
                        out.put("pinball", Stage3GameplayService.instance.packPinball(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null, null));
                    }
                } else if ("pinball_score_reward".equals(op)) {
                    Integer score = parseIntStrict(req, "score");
                    Integer opType = parseIntStrict(req, "opType");
                    if (score == null || (req.getParameter("opType") != null && opType == null)) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 score/opType 参数");
                    } else {
                        int ot = (opType != null) ? opType.intValue() : 1;
                        PinballResult r = Stage3GameplayService.instance.claimPinballScoreReward(user, actId, score.intValue(), ot);
                        out.put("ok", r.ok);
                        out.put("action", 970614);
                        out.put("message", r.message);
                        out.put("pinball", Stage3GameplayService.instance.packPinball(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null, null));
                    }
                } else if ("pinball_bp".equals(op)) {
                    Integer opType = parseIntStrict(req, "opType");
                    Integer gid = parseIntStrict(req, "gid");
                    if (opType == null || (req.getParameter("gid") != null && gid == null)) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 opType/gid 参数");
                    } else {
                        int g = (gid != null) ? gid.intValue() : 0;
                        PinballResult r = Stage3GameplayService.instance.operatePinballBp(user, actId, opType.intValue(), g);
                        out.put("ok", r.ok);
                        out.put("action", 970613);
                        out.put("message", r.message);
                        out.put("pinball", Stage3GameplayService.instance.packPinball(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null, null));
                    }
                } else if ("pinball_buy".equals(op)) {
                    Integer id = parseIntStrict(req, "id");
                    Integer num = parseIntStrict(req, "num");
                    if (id == null || num == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 id/num 参数");
                    } else {
                        PinballResult r = Stage3GameplayService.instance.buyPinballShopItem(user, actId, id.intValue(), num.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 970615);
                        out.put("message", r.message);
                        out.put("pinball", Stage3GameplayService.instance.packPinball(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null, null));
                    }
                } else if ("pinball_tutorial".equals(op)) {
                    PinballResult r = Stage3GameplayService.instance.claimPinballTutorial(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 970617);
                    out.put("message", r.message);
                    out.put("pinball", Stage3GameplayService.instance.packPinball(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null, null));
                } else if ("pinball_rank".equals(op)) {
                    PinballResult r = Stage3GameplayService.instance.queryPinballRank(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 970611);
                    out.put("message", r.message);
                    out.put("pinball", Stage3GameplayService.instance.packPinball(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null, null));
                } else if ("dig_query".equals(op)) {
                    DigOresResult r = Stage3GameplayService.instance.queryDigOres(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 970001);
                    out.put("message", r.message);
                    out.put("digOres", Stage3GameplayService.instance.packDigOres(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null));
                } else if ("dig_click".equals(op)) {
                    Integer x = parseIntStrict(req, "x");
                    Integer y = parseIntStrict(req, "y");
                    Integer mode = parseIntStrict(req, "mode");
                    if (x == null || y == null || (req.getParameter("mode") != null && mode == null)) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 x/y/mode 参数");
                    } else {
                        int md = (mode != null) ? mode.intValue() : 1;
                        DigOresResult r = Stage3GameplayService.instance.clickDigCell(user, actId, x.intValue(), y.intValue(), md);
                        out.put("ok", r.ok);
                        out.put("action", 970003);
                        out.put("message", r.message);
                        out.put("digOres", Stage3GameplayService.instance.packDigOres(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null));
                    }
                } else if ("dig_depth_reward".equals(op)) {
                    Integer depth = parseIntStrict(req, "depth");
                    if (depth == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 depth 参数");
                    } else {
                        DigOresResult r = Stage3GameplayService.instance.claimDigDepthReward(user, actId, depth.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 970006);
                        out.put("message", r.message);
                        out.put("digOres", Stage3GameplayService.instance.packDigOres(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null));
                    }
                } else if ("dig_score_reward".equals(op)) {
                    Integer score = parseIntStrict(req, "score");
                    if (score == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 score 参数");
                    } else {
                        DigOresResult r = Stage3GameplayService.instance.claimDigScoreReward(user, actId, score.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 970005);
                        out.put("message", r.message);
                        out.put("digOres", Stage3GameplayService.instance.packDigOres(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null));
                    }
                } else if ("dig_bp".equals(op)) {
                    Integer opType = parseIntStrict(req, "opType");
                    Integer gid = parseIntStrict(req, "gid");
                    if (opType == null || (req.getParameter("gid") != null && gid == null)) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 opType/gid 参数");
                    } else {
                        int g = (gid != null) ? gid.intValue() : 0;
                        DigOresResult r = Stage3GameplayService.instance.operateDigBp(user, actId, opType.intValue(), g);
                        out.put("ok", r.ok);
                        out.put("action", 970004);
                        out.put("message", r.message);
                        out.put("digOres", Stage3GameplayService.instance.packDigOres(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null));
                    }
                } else if ("dig_dt_dig".equals(op)) {
                    Integer idx = parseIntStrict(req, "idx");
                    if (idx == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 idx 参数");
                    } else {
                        DigOresResult r = Stage3GameplayService.instance.digDtCell(user, actId, idx.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 930201);
                        out.put("message", r.message);
                        out.put("digOres", Stage3GameplayService.instance.packDigOres(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null));
                    }
                } else if ("dig_dt_stage".equals(op)) {
                    Integer level = parseIntStrict(req, "level");
                    if (level == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 level 参数");
                    } else {
                        DigOresResult r = Stage3GameplayService.instance.claimDtStageReward(user, actId, level.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 930203);
                        out.put("message", r.message);
                        out.put("digOres", Stage3GameplayService.instance.packDigOres(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null));
                    }
                } else if ("dig_rank".equals(op)) {
                    DigOresResult r = Stage3GameplayService.instance.queryDigRank(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 970002);
                    out.put("message", r.message);
                    out.put("digOres", Stage3GameplayService.instance.packDigOres(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r, null));
                } else if ("tlous_query".equals(op)) {
                    TlousResult r = Stage3GameplayService.instance.queryTlous(user);
                    out.put("ok", r.ok);
                    out.put("action", 940070);
                    out.put("message", r.message);
                    out.put("tlous", Stage3GameplayService.instance.packTlous(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r));
                } else if ("tlous_start".equals(op)) {
                    Integer mode = parseIntStrict(req, "mode");
                    Integer stage = parseIntStrict(req, "stage");
                    if (mode == null || stage == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 mode/stage 参数");
                    } else {
                        TlousResult r = Stage3GameplayService.instance.startTlous(user, mode.intValue(), stage.intValue());
                        out.put("ok", r.ok);
                        out.put("action", mode.intValue() == 1 ? 940081 : (mode.intValue() == 2 ? 940091 : 940071));
                        out.put("message", r.message);
                        out.put("tlous", Stage3GameplayService.instance.packTlous(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r));
                    }
                } else if ("tlous_pass".equals(op)) {
                    Integer mode = parseIntStrict(req, "mode");
                    Integer stage = parseIntStrict(req, "stage");
                    if (mode == null || stage == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 mode/stage 参数");
                    } else {
                        TlousResult r = Stage3GameplayService.instance.passTlous(user, mode.intValue(), stage.intValue());
                        out.put("ok", r.ok);
                        out.put("action", mode.intValue() == 1 ? 940082 : (mode.intValue() == 2 ? 940092 : 940072));
                        out.put("message", r.message);
                        out.put("tlous", Stage3GameplayService.instance.packTlous(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r));
                    }
                } else if ("tlous_reward".equals(op)) {
                    Integer mode = parseIntStrict(req, "mode");
                    Integer stage = parseIntStrict(req, "stage");
                    if (mode == null || stage == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 mode/stage 参数");
                    } else {
                        TlousResult r = Stage3GameplayService.instance.rewardTlous(user, mode.intValue(), stage.intValue());
                        out.put("ok", r.ok);
                        out.put("action", mode.intValue() == 1 ? 940083 : (mode.intValue() == 2 ? 940093 : 940073));
                        out.put("message", r.message);
                        out.put("tlous", Stage3GameplayService.instance.packTlous(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r));
                    }
                } else if ("tlous_group_reward".equals(op)) {
                    Integer groupId = parseIntStrict(req, "groupId");
                    if (groupId == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 groupId 参数");
                    } else {
                        TlousResult r = Stage3GameplayService.instance.rewardTlousChallengeGroup(user, groupId.intValue());
                        out.put("ok", r.ok);
                        out.put("action", 940084);
                        out.put("message", r.message);
                        out.put("tlous", Stage3GameplayService.instance.packTlous(r));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                        out.put("entryHub", buildFullEntryHub(user, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, r));
                    }
                } else if ("opening_gun_status".equals(op)) {
                    OpeningGunResult og = OpeningGunService.instance.queryStatus(user);
                    out.put("ok", og.ok);
                    out.put("message", og.message);
                    out.put("openingGun", OpeningGunService.instance.packResult(og));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("opening_gun_finish".equals(op)) {
                    Integer kills = parseIntStrict(req, "kills");
                    Integer score = parseIntStrict(req, "score");
                    Integer wonInt = parseIntStrict(req, "won");
                    Integer weaponLv = parseIntStrict(req, "weaponLv");
                    if (kills == null || score == null || wonInt == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 kills/score/won 参数");
                    } else {
                        int wLv = (weaponLv != null) ? weaponLv.intValue() : 1;
                        OpeningGunResult og = OpeningGunService.instance.finishBattle(user, kills.intValue(), score.intValue(), wonInt.intValue() != 0, wLv);
                        out.put("ok", og.ok);
                        out.put("message", og.message);
                        out.put("openingGun", OpeningGunService.instance.packResult(og));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    }
                } else if ("opening_gun_skip".equals(op)) {
                    OpeningGunResult og = OpeningGunService.instance.skipOpening(user);
                    out.put("ok", og.ok);
                    out.put("message", og.message);
                    out.put("openingGun", OpeningGunService.instance.packResult(og));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("warplane_ext_status".equals(op)) {
                    out.put("ok", true);
                    out.put("warplaneExt", com.camelgames.doomsdayserver.gameplay13885.WarplaneExtService.instance.buildStatusSnapshot(user));
                } else if ("warplane_skin_levelup".equals(op)) {
                    long fid = parseOptionalLongStrict(req, "fid", 0L);
                    Integer sgid = parseIntStrict(req, "sgid");
                    com.camelgames.doomsdayserver.gameplay13885.WarplaneExtService.SkinOpResult r =
                            com.camelgames.doomsdayserver.gameplay13885.WarplaneExtService.instance.skinLevelUp(user, fid, sgid != null ? sgid : 68616195);
                    out.put("ok", r.ok);
                    out.put("action", 62010);
                    out.put("message", r.message);
                    out.put("warplaneExt", com.camelgames.doomsdayserver.gameplay13885.WarplaneExtService.instance.buildStatusSnapshot(user));
                } else if ("warplane_skin_wear".equals(op)) {
                    long fid = parseOptionalLongStrict(req, "fid", 0L);
                    Integer sgid = parseIntStrict(req, "sgid");
                    com.camelgames.doomsdayserver.gameplay13885.WarplaneExtService.SkinOpResult r =
                            com.camelgames.doomsdayserver.gameplay13885.WarplaneExtService.instance.skinWear(user, fid, sgid != null ? sgid : 0);
                    out.put("ok", r.ok);
                    out.put("action", 62011);
                    out.put("message", r.message);
                    out.put("warplaneExt", com.camelgames.doomsdayserver.gameplay13885.WarplaneExtService.instance.buildStatusSnapshot(user));
                } else if ("warplane_ext_equip_up".equals(op)) {
                    Long eid = parseLongStrict(req, "id");
                    com.camelgames.doomsdayserver.gameplay13885.WarplaneExtService.EquipOpResult r =
                            com.camelgames.doomsdayserver.gameplay13885.WarplaneExtService.instance.upgradeEquip(user, eid != null ? eid : 0L);
                    out.put("ok", r.ok);
                    out.put("action", 62012);
                    out.put("message", r.message);
                    out.put("warplaneExt", com.camelgames.doomsdayserver.gameplay13885.WarplaneExtService.instance.buildStatusSnapshot(user));
                } else if ("warplane_ext_skill_up".equals(op)) {
                    Integer gid = parseIntStrict(req, "gid");
                    com.camelgames.doomsdayserver.gameplay13885.WarplaneExtService.SkillOpResult r =
                            com.camelgames.doomsdayserver.gameplay13885.WarplaneExtService.instance.upgradeEquipSkill(user, gid != null ? gid : 0);
                    out.put("ok", r.ok);
                    out.put("action", 62013);
                    out.put("message", r.message);
                    out.put("warplaneExt", com.camelgames.doomsdayserver.gameplay13885.WarplaneExtService.instance.buildStatusSnapshot(user));
                } else if ("forever_guardian_status".equals(op)) {
                    out.put("ok", true);
                    out.put("foreverGuardian", com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.instance.buildSnapshot(user));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("forever_skill_query".equals(op)) {
                    long tuid = parseOptionalLongStrict(req, "tuid", uid);
                    out.put("ok", true);
                    out.put("action", 971236);
                    out.put("skillInfo", com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.instance.packCitySkillQuery(
                            com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.instance.queryForeverCitySkillInfo(user, tuid)));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("forever_skill_use".equals(op)) {
                    Integer gid = parseIntStrict(req, "gid");
                    int skillGid = (gid != null) ? gid.intValue() : com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.SKILL_WINTER_QUEEN_GIFT;
                    out.put("ok", true);
                    out.put("action", 971237);
                    out.put("skillUse", com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.instance.useForeverCitySkill(user, skillGid));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("forever_skill_claim".equals(op)) {
                    long tuid = parseOptionalLongStrict(req, "tuid", uid);
                    out.put("ok", true);
                    out.put("action", 971235);
                    out.put("skillClaim", com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.instance.packCitySkillClaim(
                            com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.instance.claimForeverCitySkill(user, tuid)));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("pet_potential_levelup".equals(op)) {
                    Integer gid = parseIntStrict(req, "gid");
                    Integer type = parseIntStrict(req, "type");
                    if (gid == null || type == null) {
                        out.put("ok", false);
                        out.put("message", "缺少或非法的 gid/type 参数");
                    } else {
                        out.put("ok", true);
                        out.put("action", 870020);
                        out.put("petPotential", com.camelgames.doomsdayserver.gameplay13885.ForeverGuardianService.instance.levelUpZombiePetPotential(user, gid.intValue(), type.intValue()));
                        out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    }
                } else if ("batch4_status".equals(op)) {
                    out.put("ok", true);
                    out.put("batch4Activities", com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.buildSnapshot(user));
                    out.put("mysteryShop", com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.packMysteryShop(
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.queryMysteryShop(user)));
                    out.put("commExchange", com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.packCommExchange(
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.queryCommExchange(user)));
                    out.put("storedValue", com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.packStoredValue(
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.queryStoredValue(user)));
                    out.put("redPacket", com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.queryRedPacketStatus(user));
                    out.put("commonWindow", com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.queryCommonWindowStatus(user));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("col_limit_info".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.LimitRecruitResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.limitRecruitInfo(user);
                    out.put("ok", r.ok);
                    out.put("action", 971209);
                    out.put("message", r.message);
                    out.put("collectionLimitRecruit", com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.packLimitRecruit(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("col_limit_recruit".equals(op)) {
                    Integer multiInt = parseIntStrict(req, "multi");
                    boolean multi = (multiInt != null && multiInt.intValue() != 0);
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.LimitRecruitResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.limitRecruitCollection(user, multi);
                    out.put("ok", r.ok);
                    out.put("action", 971208);
                    out.put("message", r.message);
                    out.put("collectionLimitRecruit", com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.packLimitRecruit(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("oneweek_signin_query".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.OneWeekSignInResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.queryOneWeekSignIn(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 830030);
                    out.put("message", r.message);
                    out.put("oneWeekSignIn", com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.packOneWeekSignIn(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("oneweek_signin_claim".equals(op)) {
                    Integer day = parseIntStrict(req, "day");
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.OneWeekSignInResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.claimOneWeekSignIn(user, actId, day);
                    out.put("ok", r.ok);
                    out.put("action", 830031);
                    out.put("message", r.message);
                    out.put("oneWeekSignIn", com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.packOneWeekSignIn(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("oneweek_signin_unlock".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.OneWeekSignInResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.unlockOneWeekSignInBp(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 830031);
                    out.put("message", r.message);
                    out.put("oneWeekSignIn", com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.packOneWeekSignIn(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("bb_party_query".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.BlindBoxPartyResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.queryBlindBoxPartyInfo(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971230);
                    out.put("message", r.message);
                    out.put("blindBoxParty", com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.packBlindBoxParty(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("bb_party_open".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.BlindBoxPartyResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.openBlindBoxParty(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971231);
                    out.put("message", r.message);
                    out.put("blindBoxParty", com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.packBlindBoxParty(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("bb_party_reward".equals(op)) {
                    long tuid = parseOptionalLongStrict(req, "tuid", uid);
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.BlindBoxPartyResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.claimBlindBoxPartyReward(user, actId, tuid);
                    out.put("ok", r.ok);
                    out.put("action", 971232);
                    out.put("message", r.message);
                    out.put("blindBoxParty", com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.packBlindBoxParty(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("bb_party_share".equals(op)) {
                    Integer worldInt = parseIntStrict(req, "world");
                    long pid = parseOptionalLongStrict(req, "pid", 0L);
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.BlindBoxPartyResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.shareBlindBoxParty(
                                    user, actId, worldInt != null && worldInt.intValue() != 0, pid);
                    out.put("ok", r.ok);
                    out.put("action", 971233);
                    out.put("message", r.message);
                    out.put("blindBoxParty", com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.packBlindBoxParty(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("bb_party_list".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.BlindBoxPartyResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.getBlindBoxPartyList(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971234);
                    out.put("message", r.message);
                    out.put("blindBoxParty", com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.packBlindBoxParty(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("bb_rhythm_query".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.RhythmResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.rhythmQueryInfo(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971300);
                    out.put("message", r.message);
                    out.put("blindBoxRhythm", com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.packRhythm(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("bb_rhythm_start".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.RhythmResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.rhythmStartGame(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971301);
                    out.put("message", r.message);
                    out.put("blindBoxRhythm", com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.packRhythm(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("bb_rhythm_finish".equals(op)) {
                    Integer score = parseIntStrict(req, "score");
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.RhythmResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.rhythmFinishGame(
                                    user, actId, score != null ? score.intValue() : 1000);
                    out.put("ok", r.ok);
                    out.put("action", 971302);
                    out.put("message", r.message);
                    out.put("blindBoxRhythm", com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.packRhythm(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("bb_rhythm_task".equals(op)) {
                    Integer opType = parseIntStrict(req, "opType");
                    Integer taskId = parseIntStrict(req, "taskId");
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.RhythmResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.rhythmTask(
                                    user, actId, opType != null ? opType.intValue() : 0, taskId);
                    out.put("ok", r.ok);
                    out.put("action", 971303);
                    out.put("message", r.message);
                    out.put("blindBoxRhythm", com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.packRhythm(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("bb_rhythm_rank".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.RhythmResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.rhythmRank(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971304);
                    out.put("message", r.message);
                    out.put("blindBoxRhythm", com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.packRhythm(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("bb_rhythm_auto".equals(op)) {
                    Integer useCount = parseIntStrict(req, "useCount");
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.RhythmResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.rhythmAutoGame(
                                    user, actId, useCount != null ? useCount.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 971305);
                    out.put("message", r.message);
                    out.put("blindBoxRhythm", com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.packRhythm(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("bb_redenv_query".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.RedEnvelopeResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.queryRedEnvelope(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971320);
                    out.put("message", r.message);
                    out.put("selectRedPackage", com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.packRedEnvelope(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("bb_redenv_set".equals(op)) {
                    Integer id = parseIntStrict(req, "id");
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.RedEnvelopeResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.setRedEnvelopePackage(
                                    user, actId, id != null ? id.intValue() : com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.RED_ENVELOPE_DEFAULT_ID);
                    out.put("ok", r.ok);
                    out.put("action", 971321);
                    out.put("message", r.message);
                    out.put("selectRedPackage", com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.packRedEnvelope(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("bb_redenv_milestone".equals(op)) {
                    Integer score = parseIntStrict(req, "score");
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.RedEnvelopeResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.claimRedEnvelopeMilestone(
                                    user, actId, score != null ? score.intValue() : 0);
                    out.put("ok", r.ok);
                    out.put("action", 971322);
                    out.put("message", r.message);
                    out.put("selectRedPackage", com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.packRedEnvelope(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("bb_redenv_send".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.RedEnvelopeResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.sendSelectedRedEnvelope(user, actId, true);
                    out.put("ok", r.ok);
                    out.put("action", 971320);
                    out.put("message", r.message);
                    out.put("selectRedPackage", com.camelgames.doomsdayserver.gameplay13885.Batch4ActivityService.instance.packRedEnvelope(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("mystery_shop_query".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.MysteryShopResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.queryMysteryShop(user);
                    out.put("ok", r.ok);
                    out.put("action", 930330);
                    out.put("message", r.message);
                    out.put("mysteryShop", com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.packMysteryShop(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("mystery_shop_buy".equals(op)) {
                    Integer id = parseIntStrict(req, "id");
                    Integer c = parseIntStrict(req, "c");
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.MysteryShopResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.buyMysteryShop(
                                    user, id != null ? id.intValue() : 0, c != null ? c.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 930331);
                    out.put("message", r.message);
                    out.put("mysteryShop", com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.packMysteryShop(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("mystery_shop_stage".equals(op)) {
                    Integer id = parseIntStrict(req, "id");
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.MysteryShopResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.claimMysteryStageReward(
                                    user, id != null ? id.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 930333);
                    out.put("message", r.message);
                    out.put("mysteryShop", com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.packMysteryShop(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("mystery_shop_add_spend".equals(op)) {
                    Integer delta = parseIntStrict(req, "delta");
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.MysteryShopResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.addMysteryShopSpend(
                                    user, delta != null ? delta.intValue() : 100);
                    out.put("ok", r.ok);
                    out.put("message", r.message);
                    out.put("mysteryShop", com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.packMysteryShop(r));
                } else if ("comm_exchange_query".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.CommExchangeResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.queryCommExchange(user);
                    out.put("ok", r.ok);
                    out.put("action", 970618);
                    out.put("message", r.message);
                    out.put("commExchange", com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.packCommExchange(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("comm_exchange_buy".equals(op)) {
                    Integer id = parseIntStrict(req, "id");
                    Integer num = parseIntStrict(req, "num");
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.CommExchangeResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.buyCommExchange(
                                    user, id != null ? id.intValue() : 0, num != null ? num.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 970619);
                    out.put("message", r.message);
                    out.put("commExchange", com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.packCommExchange(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("stored_value_query".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.StoredValueResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.queryStoredValue(user);
                    out.put("ok", r.ok);
                    out.put("action", 830011);
                    out.put("message", r.message);
                    out.put("storedValue", com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.packStoredValue(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("stored_value_recharge".equals(op)) {
                    Integer gold = parseIntStrict(req, "gold");
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.StoredValueResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.addStoredValueRecharge(
                                    user, gold != null ? gold.intValue() : 100);
                    out.put("ok", r.ok);
                    out.put("message", r.message);
                    out.put("storedValue", com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.packStoredValue(r));
                } else if ("stored_value_claim".equals(op)) {
                    Integer ord = parseIntStrict(req, "o");
                    if (ord == null) ord = parseIntStrict(req, "order");
                    com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.StoredValueResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.claimStoredValue(
                                    user, ord != null ? ord.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 830012);
                    out.put("message", r.message);
                    out.put("storedValue", com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.packStoredValue(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("red_packet_status".equals(op)) {
                    out.put("ok", true);
                    out.put("redPacket", com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.queryRedPacketStatus(user));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("common_window_status".equals(op)) {
                    out.put("ok", true);
                    out.put("commonWindow", com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.queryCommonWindowStatus(user));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("pop_panel_record".equals(op)) {
                    Integer actType = parseIntStrict(req, "actType");
                    Integer clicked = parseIntStrict(req, "clicked");
                    out.put("ok", true);
                    out.put("action", 892206);
                    out.put("popRecord", com.camelgames.doomsdayserver.gameplay13885.Batch4ShopService.instance.recordPopPanel(
                            user, actType != null ? actType.intValue() : 3099, actId, clicked != null && clicked.intValue() != 0));
                } else if ("shoot_target_panel".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.ShootTargetResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.queryShootTargetPanel(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 930300);
                    out.put("message", r.message);
                    out.put("shootTarget", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.packShootTarget(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("shoot_target_preview".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.ShootTargetResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.previewShootTarget(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 930301);
                    out.put("message", r.message);
                    out.put("shootTarget", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.packShootTarget(r));
                } else if ("shoot_target_shoot".equals(op)) {
                    Integer count = parseIntStrict(req, "c");
                    if (count == null) count = parseIntStrict(req, "count");
                    Integer auto = parseIntStrict(req, "auto");
                    Integer cellId = parseIntStrict(req, "c_id");
                    if (cellId == null) cellId = parseIntStrict(req, "cellId");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.ShootTargetResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.shootTarget(
                                    user, actId, count != null ? count.intValue() : 1,
                                    auto != null ? auto.intValue() : 0, cellId != null ? cellId.intValue() : 0);
                    out.put("ok", r.ok);
                    out.put("action", 930302);
                    out.put("message", r.message);
                    out.put("shootTarget", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.packShootTarget(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("shoot_target_setting".equals(op)) {
                    Integer type = parseIntStrict(req, "type");
                    Integer confId = parseIntStrict(req, "c_id");
                    if (confId == null) confId = parseIntStrict(req, "confId");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.ShootTargetResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.settingShootTarget(
                                    user, actId, type != null ? type.intValue() : 0, confId);
                    out.put("ok", r.ok);
                    out.put("action", 930303);
                    out.put("message", r.message);
                    out.put("shootTarget", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.packShootTarget(r));
                } else if ("shoot_target_loop_reward".equals(op)) {
                    Integer loop = parseIntStrict(req, "loop");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.ShootTargetResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.claimShootTargetLoopReward(
                                    user, actId, loop != null ? loop.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 930304);
                    out.put("message", r.message);
                    out.put("shootTarget", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.packShootTarget(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("shoot_target_claim".equals(op)) {
                    Integer type = parseIntStrict(req, "type");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.ShootTargetResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.claimShootTargetRewards(
                                    user, actId, type != null ? type.intValue() : 0);
                    out.put("ok", r.ok);
                    out.put("action", 930305);
                    out.put("message", r.message);
                    out.put("shootTarget", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.packShootTarget(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("shoot_target_rank".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.ShootTargetResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.queryShootTargetRank(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 930307);
                    out.put("message", r.message);
                    out.put("shootTarget", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.packShootTarget(r));
                } else if ("shoot_target_preview_setting".equals(op)) {
                    Integer type = parseIntStrict(req, "type");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.ShootTargetResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.previewSettingShootTarget(
                                    user, actId, type != null ? type.intValue() : 0);
                    out.put("ok", r.ok);
                    out.put("action", 930308);
                    out.put("message", r.message);
                    out.put("shootTarget", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.packShootTarget(r));
                } else if ("shoot_target_rank_reward".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.ShootTargetResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.queryShootTargetRankReward(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 930309);
                    out.put("message", r.message);
                    out.put("shootTarget", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.packShootTarget(r));
                } else if ("lockbox_panel".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.LockBoxResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.queryLockBoxPanel(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 970620);
                    out.put("message", r.message);
                    out.put("lockBox", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.packLockBox(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("lockbox_add_score".equals(op)) {
                    Integer day = parseIntStrict(req, "day");
                    Integer delta = parseIntStrict(req, "delta");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.LockBoxResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.addLockBoxScore(
                                    user, actId, day != null ? day.intValue() : 1, delta != null ? delta.intValue() : 100);
                    out.put("ok", r.ok);
                    out.put("message", r.message);
                    out.put("lockBox", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.packLockBox(r));
                } else if ("lockbox_rank".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.LockBoxResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.queryLockBoxRank(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 970621);
                    out.put("message", r.message);
                    out.put("lockBox", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.packLockBox(r));
                } else if ("lockbox_take_reward".equals(op)) {
                    Integer day = parseIntStrict(req, "d");
                    if (day == null) day = parseIntStrict(req, "day");
                    Integer score = parseIntStrict(req, "s");
                    if (score == null) score = parseIntStrict(req, "score");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.LockBoxResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.takeLockBoxReward(
                                    user, actId, day != null ? day.intValue() : 1, score != null ? score.intValue() : 0);
                    out.put("ok", r.ok);
                    out.put("action", 970622);
                    out.put("message", r.message);
                    out.put("lockBox", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.packLockBox(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("lockbox_open_box".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.LockBoxResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.openLockBox(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 970623);
                    out.put("message", r.message);
                    out.put("lockBox", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.packLockBox(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("lockbox_rank_reward".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.LockBoxResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.queryLockBoxRankReward(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 970624);
                    out.put("message", r.message);
                    out.put("lockBox", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.packLockBox(r));
                } else if ("lockbox_guide".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.LockBoxResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.finishLockBoxGuide(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 970625);
                    out.put("message", r.message);
                    out.put("lockBox", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.packLockBox(r));
                } else if ("fight_boss_info".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.FightBossResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.queryFightBossInfo(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 930220);
                    out.put("message", r.message);
                    out.put("fightBoss", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.packFightBoss(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("fight_boss_attack".equals(op)) {
                    Integer count = parseIntStrict(req, "c");
                    if (count == null) count = parseIntStrict(req, "count");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.FightBossResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.attackFightBoss(
                                    user, actId, count != null ? count.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 930221);
                    out.put("message", r.message);
                    out.put("fightBoss", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.packFightBoss(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("fight_boss_daily".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.FightBossResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.takeFightBossEverydayReward(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 930222);
                    out.put("message", r.message);
                    out.put("fightBoss", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.packFightBoss(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("fight_boss_rank".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.FightBossResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.queryFightBossRank(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 930223);
                    out.put("message", r.message);
                    out.put("fightBoss", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.packFightBoss(r));
                } else if ("fight_boss_airdrop_log".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.FightBossResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.queryFightBossAirdropLog(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 930224);
                    out.put("message", r.message);
                    out.put("fightBoss", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.packFightBoss(r));
                } else if ("fight_boss_reward_log".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.FightBossResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.queryFightBossRewardLog(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 930225);
                    out.put("message", r.message);
                    out.put("fightBoss", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.packFightBoss(r));
                } else if ("fight_boss_gift".equals(op)) {
                    Integer giftId = parseIntStrict(req, "id");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.FightBossResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.claimFightBossGift(
                                    user, actId, giftId != null ? giftId.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 930226);
                    out.put("message", r.message);
                    out.put("fightBoss", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.packFightBoss(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("fight_boss_gifts".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.FightBossResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.queryFightBossGifts(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 90228);
                    out.put("message", r.message);
                    out.put("fightBoss", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.packFightBoss(r));
                } else if ("fight_boss_onekey".equals(op)) {
                    Integer count = parseIntStrict(req, "c");
                    if (count == null) count = parseIntStrict(req, "count");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.FightBossResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.oneKeyFightBoss(
                                    user, actId, count != null ? count.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 90229);
                    out.put("message", r.message);
                    out.put("fightBoss", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayAService.instance.packFightBoss(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("hurrop_info".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.HurrOpResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.queryHurrOpInfo(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971100);
                    out.put("message", r.message);
                    out.put("hurrOp", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packHurrOp(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("hurrop_tasks".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.HurrOpResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.queryHurrOpTasks(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971101);
                    out.put("message", r.message);
                    out.put("hurrOp", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packHurrOp(r));
                } else if ("hurrop_bp".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.HurrOpResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.queryHurrOpBp(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971102);
                    out.put("message", r.message);
                    out.put("hurrOp", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packHurrOp(r));
                } else if ("hurrop_award".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.HurrOpResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.queryHurrOpAward(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971103);
                    out.put("message", r.message);
                    out.put("hurrOp", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packHurrOp(r));
                } else if ("hurrop_info_reward".equals(op)) {
                    Integer phase = parseIntStrict(req, "phase");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.HurrOpResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.claimHurrOpInfoReward(
                                    user, actId, phase != null ? phase.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 971104);
                    out.put("message", r.message);
                    out.put("hurrOp", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packHurrOp(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("hurrop_user_reward".equals(op)) {
                    Integer day = parseIntStrict(req, "day");
                    Integer score = parseIntStrict(req, "score");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.HurrOpResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.claimHurrOpUserReward(
                                    user, actId, day != null ? day.intValue() : 1, score != null ? score.intValue() : 0);
                    out.put("ok", r.ok);
                    out.put("action", 971105);
                    out.put("message", r.message);
                    out.put("hurrOp", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packHurrOp(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("hurrop_bp_reward".equals(op)) {
                    Integer type = parseIntStrict(req, "type");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.HurrOpResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.claimHurrOpBpReward(
                                    user, actId, type != null ? type.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 971106);
                    out.put("message", r.message);
                    out.put("hurrOp", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packHurrOp(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("hurrop_award_reward".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.HurrOpResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.claimHurrOpAwardReward(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971107);
                    out.put("message", r.message);
                    out.put("hurrOp", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packHurrOp(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("hurrop_day_rank".equals(op)) {
                    Integer day = parseIntStrict(req, "day");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.HurrOpResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.queryHurrOpDayRank(
                                    user, actId, day != null ? day.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 971108);
                    out.put("message", r.message);
                    out.put("hurrOp", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packHurrOp(r));
                } else if ("hurrop_donate_rank".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.HurrOpResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.queryHurrOpDonateRank(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971109);
                    out.put("message", r.message);
                    out.put("hurrOp", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packHurrOp(r));
                } else if ("hurrop_share".equals(op)) {
                    Integer world = parseIntStrict(req, "world");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.HurrOpResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.shareHurrOp(
                                    user, actId, world == null || world.intValue() != 0);
                    out.put("ok", r.ok);
                    out.put("action", 971110);
                    out.put("message", r.message);
                    out.put("hurrOp", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packHurrOp(r));
                } else if ("hurrop_thumb".equals(op)) {
                    Integer rank = parseIntStrict(req, "rank");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.HurrOpResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.thumbHurrOp(
                                    user, actId, rank != null ? rank.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 971111);
                    out.put("message", r.message);
                    out.put("hurrOp", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packHurrOp(r));
                } else if ("hurrop_add_score".equals(op)) {
                    Long delta = parseLongStrict(req, "delta");
                    Integer day = parseIntStrict(req, "day");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.HurrOpResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.addHurrOpScore(
                                    user, actId, delta != null ? delta.longValue() : 500L, day != null ? day.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("message", r.message);
                    out.put("hurrOp", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packHurrOp(r));
                } else if ("hurrop_unlock_bp".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.HurrOpResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.unlockHurrOpBp(user, actId);
                    out.put("ok", r.ok);
                    out.put("message", r.message);
                    out.put("hurrOp", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packHurrOp(r));
                } else if ("hurrop_lottery_info".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.HurrOpLotteryResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.queryHurrOpLotteryInfo(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971130);
                    out.put("message", r.message);
                    out.put("hurrOpLottery", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packHurrOpLottery(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("hurrop_lottery_draw".equals(op)) {
                    Integer type = parseIntStrict(req, "type");
                    Integer count = parseIntStrict(req, "count");
                    if (count == null) count = parseIntStrict(req, "drawCount");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.HurrOpLotteryResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.drawHurrOpLottery(
                                    user, actId, type != null ? type.intValue() : 1, count != null ? count.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 971131);
                    out.put("message", r.message);
                    out.put("hurrOpLottery", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packHurrOpLottery(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("hurrop_lottery_logs".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.HurrOpLotteryResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.queryHurrOpLotteryLogs(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971132);
                    out.put("message", r.message);
                    out.put("hurrOpLottery", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packHurrOpLottery(r));
                } else if ("hurrop_lottery_day_reward".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.HurrOpLotteryResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.takeHurrOpLotteryDayReward(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971133);
                    out.put("message", r.message);
                    out.put("hurrOpLottery", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packHurrOpLottery(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("bingo_panel".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.NumberFormationResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.queryCombinedActPanel(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 970026);
                    out.put("message", r.message);
                    out.put("numberFormation", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packNumberFormation(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("bingo_draw".equals(op)) {
                    Integer cnt = parseIntStrict(req, "cnt");
                    if (cnt == null) cnt = parseIntStrict(req, "count");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.NumberFormationResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.bingoDraw(
                                    user, actId, cnt != null ? cnt.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 970009);
                    out.put("message", r.message);
                    out.put("numberFormation", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packNumberFormation(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("bingo_next_round".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.NumberFormationResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.bingoNextRound(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 970010);
                    out.put("message", r.message);
                    out.put("numberFormation", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packNumberFormation(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("bingo_reward".equals(op)) {
                    Integer bOp = parseIntStrict(req, "bop");
                    if (bOp == null) bOp = parseIntStrict(req, "type");
                    Integer gid = parseIntStrict(req, "gid");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.NumberFormationResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.bingoReward(
                                    user, actId, bOp != null ? bOp.intValue() : 1, gid != null ? gid.intValue() : 0);
                    out.put("ok", r.ok);
                    out.put("action", 970011);
                    out.put("message", r.message);
                    out.put("numberFormation", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packNumberFormation(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("bingo_rank".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.NumberFormationResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.bingoRank(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 970012);
                    out.put("message", r.message);
                    out.put("numberFormation", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packNumberFormation(r));
                } else if ("bingo_record".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.NumberFormationResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.bingoKingdomRecord(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 970013);
                    out.put("message", r.message);
                    out.put("numberFormation", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packNumberFormation(r));
                } else if ("bingo_personal_record".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.NumberFormationResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.bingoPersonalRecord(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 970014);
                    out.put("message", r.message);
                    out.put("numberFormation", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packNumberFormation(r));
                } else if ("bingo_auto".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.NumberFormationResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.bingoAuto(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 970015);
                    out.put("message", r.message);
                    out.put("numberFormation", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packNumberFormation(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("bingo_maybe_numbers".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.NumberFormationResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.bingoMaybeNumbers(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 970016);
                    out.put("message", r.message);
                    out.put("numberFormation", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packNumberFormation(r));
                } else if ("bingo_tutorial".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.NumberFormationResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.bingoTutorialRewards(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 970018);
                    out.put("message", r.message);
                    out.put("numberFormation", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packNumberFormation(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("bingo_upgrade_card".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.NumberFormationResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.bingoActivateUpgradeCard(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 970019);
                    out.put("message", r.message);
                    out.put("numberFormation", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packNumberFormation(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("bingo_double_bp_reward".equals(op)) {
                    Integer opType = parseIntStrict(req, "opType");
                    if (opType == null) opType = parseIntStrict(req, "type");
                    Integer gid = parseIntStrict(req, "gid");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.NumberFormationResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.doubleBpReward(
                                    user, actId, opType != null ? opType.intValue() : 1, gid != null ? gid.intValue() : 0);
                    out.put("ok", r.ok);
                    out.put("action", 970021);
                    out.put("message", r.message);
                    out.put("numberFormation", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packNumberFormation(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("bingo_shop_buy".equals(op)) {
                    Integer id = parseIntStrict(req, "id");
                    Integer num = parseIntStrict(req, "num");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.NumberFormationResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.exchangeShopBuy(
                                    user, actId, id != null ? id.intValue() : 1, num != null ? num.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 970023);
                    out.put("message", r.message);
                    out.put("numberFormation", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packNumberFormation(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("bingo_lattice_reward".equals(op)) {
                    Integer gridIndex = parseIntStrict(req, "gridIndex");
                    Integer boxGid = parseIntStrict(req, "boxGid");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.NumberFormationResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.takeLatticeRewards(
                                    user, actId, gridIndex, boxGid);
                    out.put("ok", r.ok);
                    out.put("action", 970025);
                    out.put("message", r.message);
                    out.put("numberFormation", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packNumberFormation(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("bingo_unlock_bp".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.NumberFormationResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.unlockNumberFormationBp(user, actId);
                    out.put("ok", r.ok);
                    out.put("message", r.message);
                    out.put("numberFormation", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packNumberFormation(r));
                } else if ("td_arena_query".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.TDArenaResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.queryTdArenaUserData(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 830416);
                    out.put("message", r.message);
                    out.put("tdArena", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packTDArena(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("td_arena_start".equals(op)) {
                    Integer cont = parseIntStrict(req, "continue");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.TDArenaResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.startTdArenaWave(
                                    user, actId, cont != null && cont.intValue() != 0, null);
                    out.put("ok", r.ok);
                    out.put("action", 830417);
                    out.put("message", r.message);
                    out.put("tdArena", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packTDArena(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("td_arena_finish".equals(op)) {
                    String key = req.getParameter("key");
                    String summary = req.getParameter("summary");
                    Integer win = parseIntStrict(req, "win");
                    Integer hasRefresh = parseIntStrict(req, "hasRefresh");
                    String checksum = req.getParameter("checksum");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.TDArenaResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.finishTdArenaWave(
                                    user, actId, key, summary, win == null || win.intValue() != 0,
                                    hasRefresh != null && hasRefresh.intValue() != 0, checksum);
                    out.put("ok", r.ok);
                    out.put("action", 830418);
                    out.put("message", r.message);
                    out.put("tdArena", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packTDArena(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("td_arena_revive".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.TDArenaResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.reviveTdArena(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 830419);
                    out.put("message", r.message);
                    out.put("tdArena", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packTDArena(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("td_arena_bp".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.TDArenaResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.queryTdArenaBp(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 830420);
                    out.put("message", r.message);
                    out.put("tdArena", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packTDArena(r));
                } else if ("td_arena_bp_reward".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.TDArenaResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.claimTdArenaBpReward(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 830421);
                    out.put("message", r.message);
                    out.put("tdArena", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packTDArena(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("td_arena_task".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.TDArenaResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.queryTdArenaTask(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 830422);
                    out.put("message", r.message);
                    out.put("tdArena", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packTDArena(r));
                } else if ("td_arena_task_reward".equals(op)) {
                    Integer taskId = parseIntStrict(req, "taskId");
                    if (taskId == null) taskId = parseIntStrict(req, "id");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.TDArenaResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.claimTdArenaTaskReward(
                                    user, actId, taskId != null ? taskId.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 830423);
                    out.put("message", r.message);
                    out.put("tdArena", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packTDArena(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("td_arena_shop_query".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.TDArenaResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.queryTdArenaOrdnanceShop(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 830424);
                    out.put("message", r.message);
                    out.put("tdArena", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packTDArena(r));
                } else if ("td_arena_shop_refresh".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.TDArenaResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.refreshTdArenaOrdnanceShop(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 830425);
                    out.put("message", r.message);
                    out.put("tdArena", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packTDArena(r));
                } else if ("td_arena_shop_buy".equals(op)) {
                    Integer index = parseIntStrict(req, "index");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.TDArenaResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.buyTdArenaOrdnanceShop(
                                    user, actId, index != null ? index.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 830426);
                    out.put("message", r.message);
                    out.put("tdArena", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packTDArena(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("td_arena_buy_challenge".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.TDArenaResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.buyTdArenaChallenge(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 830427);
                    out.put("message", r.message);
                    out.put("tdArena", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packTDArena(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("td_arena_rank".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.TDArenaResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.queryTdArenaRank(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 830428);
                    out.put("message", r.message);
                    out.put("tdArena", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packTDArena(r));
                } else if ("td_arena_frame_upload".equals(op)) {
                    Integer wave = parseIntStrict(req, "wave");
                    Integer hp = parseIntStrict(req, "hp");
                    Integer money = parseIntStrict(req, "money");
                    Integer killTotal = parseIntStrict(req, "killTotal");
                    Integer bombUsed = parseIntStrict(req, "bombUsed");
                    Integer score = parseIntStrict(req, "score");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.TDArenaResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.uploadTdArenaFrame(
                                    user, actId, wave != null ? wave.intValue() : 1, hp != null ? hp.intValue() : 10,
                                    money != null ? money.intValue() : 100, killTotal != null ? killTotal.intValue() : 10,
                                    bombUsed != null ? bombUsed.intValue() : 0, score != null ? score.intValue() : 150);
                    out.put("ok", r.ok);
                    out.put("action", 830429);
                    out.put("message", r.message);
                    out.put("tdArena", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packTDArena(r));
                } else if ("td_arena_op_upload".equals(op)) {
                    Integer wave = parseIntStrict(req, "wave");
                    String tdOp = req.getParameter("tdOp");
                    if (tdOp == null) tdOp = "build";
                    Integer type = parseIntStrict(req, "type");
                    Integer level = parseIntStrict(req, "level");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.TDArenaResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.uploadTdArenaOp(
                                    user, actId, wave != null ? wave.intValue() : 1, tdOp,
                                    type != null ? type.intValue() : 1, level != null ? level.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 830430);
                    out.put("message", r.message);
                    out.put("tdArena", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packTDArena(r));
                } else if ("td_arena_predict_rank".equals(op)) {
                    Integer score = parseIntStrict(req, "score");
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.TDArenaResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.queryTdArenaPredictRank(
                                    user, actId, score != null ? score.intValue() : 500);
                    out.put("ok", r.ok);
                    out.put("action", 830431);
                    out.put("message", r.message);
                    out.put("tdArena", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packTDArena(r));
                } else if ("td_arena_unlock_bp".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.TDArenaResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.unlockTdArenaBp(user, actId);
                    out.put("ok", r.ok);
                    out.put("message", r.message);
                    out.put("tdArena", com.camelgames.doomsdayserver.gameplay13885.Batch5GameplayBService.instance.packTDArena(r));
                } else if ("ad_info".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AllianceDuelResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.queryAllianceDuelInfo(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971150);
                    out.put("message", r.message);
                    out.put("allianceDuel", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packAllianceDuel(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("ad_rank".equals(op)) {
                    Integer type = parseIntStrict(req, "type");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AllianceDuelResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.queryAllianceDuelRank(
                                    user, actId, type != null ? type.intValue() : 0);
                    out.put("ok", r.ok);
                    out.put("action", 971151);
                    out.put("message", r.message);
                    out.put("allianceDuel", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packAllianceDuel(r));
                } else if ("ad_box_reward".equals(op)) {
                    Integer type = parseIntStrict(req, "type");
                    Integer boxId = parseIntStrict(req, "boxId");
                    if (boxId == null) boxId = parseIntStrict(req, "bid");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AllianceDuelResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.claimAllianceDuelBox(
                                    user, actId, type != null ? type.intValue() : 1, boxId != null ? boxId.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 971152);
                    out.put("message", r.message);
                    out.put("allianceDuel", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packAllianceDuel(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("ad_cross_join".equals(op)) {
                    Integer x = parseIntStrict(req, "x");
                    Integer y = parseIntStrict(req, "y");
                    Integer sid = parseIntStrict(req, "serverId");
                    Integer um = parseIntStrict(req, "useMojo");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AllianceDuelResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.adWarCrossJoin(
                                    user, actId, x != null ? x.intValue() : 100, y != null ? y.intValue() : 100,
                                    sid != null ? sid.intValue() : 2, um != null && um.intValue() != 0);
                    out.put("ok", r.ok);
                    out.put("action", 971153);
                    out.put("message", r.message);
                    out.put("allianceDuel", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packAllianceDuel(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("ad_cross_leave".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AllianceDuelResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.adWarCrossLeave(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971155);
                    out.put("message", r.message);
                    out.put("allianceDuel", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packAllianceDuel(r));
                } else if ("ad_hosp_harvest".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AllianceDuelResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.adWarHospitalHarvest(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971159);
                    out.put("message", r.message);
                    out.put("allianceDuel", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packAllianceDuel(r));
                } else if ("ad_hosp_heal".equals(op)) {
                    Integer direct = parseIntStrict(req, "direct");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AllianceDuelResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.adWarHospitalHeal(
                                    user, actId, null, direct != null && direct.intValue() != 0);
                    out.put("ok", r.ok);
                    out.put("action", 971160);
                    out.put("message", r.message);
                    out.put("allianceDuel", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packAllianceDuel(r));
                } else if ("ad_hosp_speedup".equals(op)) {
                    Integer um = parseIntStrict(req, "useMojo");
                    Integer gid = parseIntStrict(req, "gid");
                    Integer lvl = parseIntStrict(req, "level");
                    Integer cnt = parseIntStrict(req, "count");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AllianceDuelResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.adWarHospitalSpeedup(
                                    user, actId, um == null || um.intValue() != 0,
                                    gid != null ? gid.intValue() : 0, lvl != null ? lvl.intValue() : 0,
                                    cnt != null ? cnt.intValue() : 1, null);
                    out.put("ok", r.ok);
                    out.put("action", 971161);
                    out.put("message", r.message);
                    out.put("allianceDuel", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packAllianceDuel(r));
                } else if ("ad_week_reward".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AllianceDuelResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.claimAllianceDuelWeekReward(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971162);
                    out.put("message", r.message);
                    out.put("allianceDuel", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packAllianceDuel(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("ad_milestone".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AllianceDuelResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.queryAllianceDuelMilestone(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971163);
                    out.put("message", r.message);
                    out.put("allianceDuel", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packAllianceDuel(r));
                } else if ("ad_add_score".equals(op)) {
                    Long delta = parseLongStrict(req, "delta");
                    Integer addWound = parseIntStrict(req, "addWound");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AllianceDuelResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.addAllianceDuelScore(
                                    user, actId, delta != null ? delta.longValue() : 5000L, addWound != null && addWound.intValue() != 0);
                    out.put("ok", r.ok);
                    out.put("message", r.message);
                    out.put("allianceDuel", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packAllianceDuel(r));
                } else if ("ad_advance_day".equals(op)) {
                    Integer targetDay = parseIntStrict(req, "day");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AllianceDuelResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.advanceAllianceDuelDay(user, actId, targetDay);
                    out.put("ok", r.ok);
                    out.put("message", r.message);
                    out.put("allianceDuel", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packAllianceDuel(r));
                } else if ("ow_query".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.OccupiedWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.queryOccupiedWarInfo(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 930145);
                    out.put("message", r.message);
                    out.put("occupiedWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packOccupiedWar(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("ow_choose_time".equals(op)) {
                    Integer timeIdx = parseIntStrict(req, "timeIdx");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.OccupiedWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.chooseOccupiedWarTime(
                                    user, actId, java.util.Collections.singletonList(timeIdx != null ? timeIdx : Integer.valueOf(0)));
                    out.put("ok", r.ok);
                    out.put("action", 930141);
                    out.put("message", r.message);
                    out.put("occupiedWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packOccupiedWar(r));
                } else if ("ow_join".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.OccupiedWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.joinOccupiedWar(user, actId, null);
                    out.put("ok", r.ok);
                    out.put("action", 930144);
                    out.put("message", r.message);
                    out.put("occupiedWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packOccupiedWar(r));
                } else if ("ow_occupy".equals(op)) {
                    Integer nodeId = parseIntStrict(req, "nodeId");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.OccupiedWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.occupyOccupiedWarNode(
                                    user, actId, nodeId != null ? nodeId.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 930169);
                    out.put("message", r.message);
                    out.put("occupiedWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packOccupiedWar(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("ow_inspire".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.OccupiedWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.inspireOccupiedWar(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 930155);
                    out.put("message", r.message);
                    out.put("occupiedWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packOccupiedWar(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("ow_shop_buy".equals(op)) {
                    Integer gid = parseIntStrict(req, "gid");
                    Integer count = parseIntStrict(req, "count");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.OccupiedWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.buyOccupiedWarShopItem(
                                    user, actId, gid != null ? gid.intValue() : 0, count != null ? count.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 930153);
                    out.put("message", r.message);
                    out.put("occupiedWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packOccupiedWar(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("ow_airdrop_buy".equals(op)) {
                    Integer idx = parseIntStrict(req, "idx");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.OccupiedWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.buyOccupiedWarAirdrop(
                                    user, actId, idx != null ? idx.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 930152);
                    out.put("message", r.message);
                    out.put("occupiedWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packOccupiedWar(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("ow_hosp_heal".equals(op)) {
                    Integer direct = parseIntStrict(req, "direct");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.OccupiedWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.healOccupiedWarHospital(
                                    user, actId, null, direct != null && direct.intValue() != 0);
                    out.put("ok", r.ok);
                    out.put("action", 930160);
                    out.put("message", r.message);
                    out.put("occupiedWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packOccupiedWar(r));
                } else if ("ow_stage_reward".equals(op)) {
                    Integer tier = parseIntStrict(req, "tier");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.OccupiedWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.claimOccupiedWarStageReward(
                                    user, actId, tier != null ? tier.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 930164);
                    out.put("message", r.message);
                    out.put("occupiedWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packOccupiedWar(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("ow_pay_reward".equals(op)) {
                    Integer stage = parseIntStrict(req, "stage");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.OccupiedWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.claimOccupiedWarPayReward(
                                    user, actId, stage != null ? stage.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 930167);
                    out.put("message", r.message);
                    out.put("occupiedWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packOccupiedWar(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("ow_rank".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.OccupiedWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.queryOccupiedWarRank(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 930171);
                    out.put("message", r.message);
                    out.put("occupiedWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packOccupiedWar(r));
                } else if ("ow_end".equals(op)) {
                    Integer advance = parseIntStrict(req, "advance");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.OccupiedWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.settleOccupiedWarRound(
                                    user, actId, advance != null && advance.intValue() != 0);
                    out.put("ok", r.ok);
                    out.put("action", 930174);
                    out.put("message", r.message);
                    out.put("occupiedWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packOccupiedWar(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("ow_leave".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.OccupiedWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.leaveOccupiedWar(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 930172);
                    out.put("message", r.message);
                    out.put("occupiedWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packOccupiedWar(r));
                } else if ("caw_query".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AncientWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.queryAncientWar(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 500004);
                    out.put("message", r.message);
                    out.put("carnivalAncientWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packCarnivalAncientWar(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("caw_join".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AncientWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.joinAncientWar(user, actId, null);
                    out.put("ok", r.ok);
                    out.put("action", 500002);
                    out.put("message", r.message);
                    out.put("carnivalAncientWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packCarnivalAncientWar(r));
                } else if ("caw_enter_map".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AncientWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.enterAncientWarWildMap(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 500013);
                    out.put("message", r.message);
                    out.put("carnivalAncientWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packCarnivalAncientWar(r));
                } else if ("caw_leave".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AncientWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.leaveAncientWar(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 500003);
                    out.put("message", r.message);
                    out.put("carnivalAncientWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packCarnivalAncientWar(r));
                } else if ("caw_sync".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AncientWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.syncAncientWarBattleField(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 500034);
                    out.put("message", r.message);
                    out.put("carnivalAncientWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packCarnivalAncientWar(r));
                } else if ("caw_march".equals(op)) {
                    Integer bonusScore = parseIntStrict(req, "bonusScore");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AncientWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.startAncientWarMarch(
                                    user, actId, bonusScore != null ? bonusScore.intValue() : 200);
                    out.put("ok", r.ok);
                    out.put("action", 500014);
                    out.put("message", r.message);
                    out.put("carnivalAncientWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packCarnivalAncientWar(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("caw_task_reward".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AncientWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.rewardAncientWarTask(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 500007);
                    out.put("message", r.message);
                    out.put("carnivalAncientWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packCarnivalAncientWar(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                } else if ("caw_hosp_heal".equals(op)) {
                    Integer direct = parseIntStrict(req, "direct");
                    Integer um = parseIntStrict(req, "useMojo");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AncientWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.healAncientWarHospital(
                                    user, actId, null, direct != null && direct.intValue() != 0, um != null && um.intValue() != 0);
                    out.put("ok", r.ok);
                    out.put("action", 500016);
                    out.put("message", r.message);
                    out.put("carnivalAncientWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packCarnivalAncientWar(r));
                } else if ("caw_hosp_speedup".equals(op)) {
                    Integer um = parseIntStrict(req, "useMojo");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AncientWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.speedUpAncientWarHospital(
                                    user, actId, null, um == null || um.intValue() != 0);
                    out.put("ok", r.ok);
                    out.put("action", 500017);
                    out.put("message", r.message);
                    out.put("carnivalAncientWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packCarnivalAncientWar(r));
                } else if ("caw_wall_hp".equals(op)) {
                    Integer um = parseIntStrict(req, "useMojo");
                    Integer gid = parseIntStrict(req, "gid");
                    Integer lvl = parseIntStrict(req, "level");
                    Integer cnt = parseIntStrict(req, "count");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AncientWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.addAncientWarWallHp(
                                    user, actId, um == null || um.intValue() != 0,
                                    gid != null ? gid.intValue() : 0, lvl != null ? lvl.intValue() : 0,
                                    cnt != null ? cnt.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 500019);
                    out.put("message", r.message);
                    out.put("carnivalAncientWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packCarnivalAncientWar(r));
                } else if ("caw_rank".equals(op)) {
                    Integer rankType = parseIntStrict(req, "rankType");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AncientWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.queryAncientWarRank(
                                    user, actId, rankType != null ? rankType.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 500033);
                    out.put("message", r.message);
                    out.put("carnivalAncientWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packCarnivalAncientWar(r));
                } else if ("caw_end".equals(op)) {
                    Integer advance = parseIntStrict(req, "advance");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.AncientWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.endAncientWarStage(
                                    user, actId, advance != null && advance.intValue() != 0);
                    out.put("ok", r.ok);
                    out.put("action", 500023);
                    out.put("message", r.message);
                    out.put("carnivalAncientWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave51Service.instance.packCarnivalAncientWar(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                // ==================== Phase 5 Wave 5.2: 3077 SoloFight/LordWar ====================
                } else if ("lw_panel".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LordWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.queryLordWarPanel(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 970500);
                    out.put("message", r.message);
                    out.put("lordWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.packLordWar(r));
                } else if ("lw_signup".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LordWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.signUpLordWar(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 970514);
                    out.put("message", r.message);
                    out.put("lordWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.packLordWar(r));
                } else if ("lw_troop_set".equals(op)) {
                    Integer sb = parseIntStrict(req, "syncBuff");
                    Integer fid = parseIntStrict(req, "fighterId");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LordWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.setLordWarTroops(
                                    user, actId, sb != null ? sb.intValue() : 1, null, fid != null ? fid.intValue() : 0);
                    out.put("ok", r.ok);
                    out.put("action", 970505);
                    out.put("message", r.message);
                    out.put("lordWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.packLordWar(r));
                } else if ("lw_pve".equals(op)) {
                    Integer ot = parseIntStrict(req, "opType");
                    Integer gid = parseIntStrict(req, "gid");
                    Integer cgid = parseIntStrict(req, "costGid");
                    Integer cnum = parseIntStrict(req, "costNum");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LordWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.executeLordWarPve(
                                    user, actId, ot != null ? ot.intValue() : 1,
                                    gid != null ? gid.intValue() : 0,
                                    cgid != null ? cgid.intValue() : 0,
                                    cnum != null ? cnum.intValue() : 0);
                    out.put("ok", r.ok);
                    out.put("action", 970506);
                    out.put("message", r.message);
                    out.put("lordWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.packLordWar(r));
                } else if ("lw_cure".equals(op)) {
                    Integer gid = parseIntStrict(req, "itemGid");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LordWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.cureLordWarTroops(
                                    user, actId, gid != null ? gid.intValue() : 0);
                    out.put("ok", r.ok);
                    out.put("action", 970513);
                    out.put("message", r.message);
                    out.put("lordWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.packLordWar(r));
                } else if ("lw_bet".equals(op)) {
                    long mid = parseOptionalLongStrict(req, "matchupId", 1L);
                    long tuid = parseOptionalLongStrict(req, "tarUserId", 991001L);
                    Integer mojo = parseIntStrict(req, "mojo");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LordWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.betLordWar(
                                    user, actId, mid, tuid, mojo != null ? mojo.intValue() : 100);
                    out.put("ok", r.ok);
                    out.put("action", 970508);
                    out.put("message", r.message);
                    out.put("lordWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.packLordWar(r));
                } else if ("lw_bp".equals(op)) {
                    Integer ot = parseIntStrict(req, "opType");
                    Integer target = parseIntStrict(req, "target");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LordWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.handleLordWarBp(
                                    user, actId, ot != null ? ot.intValue() : 0, target != null ? target.intValue() : 0);
                    out.put("ok", r.ok);
                    out.put("action", 970502);
                    out.put("message", r.message);
                    out.put("lordWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.packLordWar(r));
                } else if ("lw_level_reward".equals(op)) {
                    Integer target = parseIntStrict(req, "target");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LordWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.claimLordWarLevelReward(
                                    user, actId, target != null ? target.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 970503);
                    out.put("message", r.message);
                    out.put("lordWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.packLordWar(r));
                } else if ("lw_buy_item".equals(op)) {
                    Integer gid = parseIntStrict(req, "gid");
                    Integer cnt = parseIntStrict(req, "count");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LordWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.buyLordWarItem(
                                    user, actId, gid != null ? gid.intValue() : 67240461, cnt != null ? cnt.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 970518);
                    out.put("message", r.message);
                    out.put("lordWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.packLordWar(r));
                } else if ("lw_tech_tip".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LordWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.ackLordWarTechChangeTip(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 970519);
                    out.put("message", r.message);
                    out.put("lordWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.packLordWar(r));
                } else if ("lw_stage".equals(op)) {
                    Integer st = parseIntStrict(req, "stage");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LordWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.advanceLordWarStage(
                                    user, actId, st != null ? st.intValue() : 4);
                    out.put("ok", r.ok);
                    out.put("action", 970500);
                    out.put("message", r.message);
                    out.put("lordWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.packLordWar(r));
                // ==================== Phase 5 Wave 5.2: 3095 AllianceChampion/LeagueWar ====================
                } else if ("ac_panel".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LeagueWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.queryLeagueWarPanel(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971500);
                    out.put("message", r.message);
                    out.put("allianceChampion", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.packLeagueWar(r));
                } else if ("ac_lineup".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LeagueWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.queryLeagueWarLineup(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971504);
                    out.put("message", r.message);
                    out.put("allianceChampion", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.packLeagueWar(r));
                } else if ("ac_adjust".equals(op)) {
                    long tuid = parseOptionalLongStrict(req, "tarUserId", uid);
                    Integer sl = parseIntStrict(req, "srcLane");
                    Integer si = parseIntStrict(req, "srcIdx");
                    Integer tl = parseIntStrict(req, "tgtLane");
                    Integer ti = parseIntStrict(req, "tgtIdx");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LeagueWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.adjustLeagueWarLineup(
                                    user, actId, tuid,
                                    sl != null ? sl.intValue() : 1, si != null ? si.intValue() : 0,
                                    tl != null ? tl.intValue() : 2, ti != null ? ti.intValue() : 0);
                    out.put("ok", r.ok);
                    out.put("action", 971502);
                    out.put("message", r.message);
                    out.put("allianceChampion", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.packLeagueWar(r));
                } else if ("ac_lane_swap".equals(op)) {
                    Integer l1 = parseIntStrict(req, "lane1");
                    Integer l2 = parseIntStrict(req, "lane2");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LeagueWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.swapLeagueWarLanes(
                                    user, actId, l1 != null ? l1.intValue() : 1, l2 != null ? l2.intValue() : 2);
                    out.put("ok", r.ok);
                    out.put("action", 971503);
                    out.put("message", r.message);
                    out.put("allianceChampion", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.packLeagueWar(r));
                } else if ("ac_item".equals(op)) {
                    Integer ot = parseIntStrict(req, "opType");
                    Integer gid = parseIntStrict(req, "itemGid");
                    long tuid = parseOptionalLongStrict(req, "tarUserId", uid);
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LeagueWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.operateLeagueWarItem(
                                    user, actId, ot != null ? ot.intValue() : 1,
                                    gid != null ? gid.intValue() : 637534210, tuid);
                    out.put("ok", r.ok);
                    out.put("action", 971506);
                    out.put("message", r.message);
                    out.put("allianceChampion", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.packLeagueWar(r));
                } else if ("ac_troop_set".equals(op)) {
                    Integer sb = parseIntStrict(req, "syncBuff");
                    Integer fid = parseIntStrict(req, "fighterId");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LeagueWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.setLeagueWarTroops(
                                    user, actId, sb != null ? sb.intValue() : 1, null,
                                    fid != null ? fid.intValue() : 0, 1, 1);
                    out.put("ok", r.ok);
                    out.put("action", 971507);
                    out.put("message", r.message);
                    out.put("allianceChampion", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.packLeagueWar(r));
                } else if ("ac_bet".equals(op)) {
                    long mid = parseOptionalLongStrict(req, "matchupId", 1L);
                    long taid = parseOptionalLongStrict(req, "tarAlliId", 990201L);
                    Integer mojo = parseIntStrict(req, "mojo");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LeagueWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.betLeagueWar(
                                    user, actId, mid, taid, mojo != null ? mojo.intValue() : 100);
                    out.put("ok", r.ok);
                    out.put("action", 971509);
                    out.put("message", r.message);
                    out.put("allianceChampion", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.packLeagueWar(r));
                } else if ("ac_bp".equals(op)) {
                    Integer ot = parseIntStrict(req, "opType");
                    Integer target = parseIntStrict(req, "target");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LeagueWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.handleLeagueWarBp(
                                    user, actId, ot != null ? ot.intValue() : 0, target != null ? target.intValue() : 0);
                    out.put("ok", r.ok);
                    out.put("action", 971515);
                    out.put("message", r.message);
                    out.put("allianceChampion", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.packLeagueWar(r));
                } else if ("ac_buy_item".equals(op)) {
                    Integer gid = parseIntStrict(req, "gid");
                    Integer cnt = parseIntStrict(req, "count");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LeagueWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.buyLeagueWarItem(
                                    user, actId, gid != null ? gid.intValue() : 637534210, cnt != null ? cnt.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 971517);
                    out.put("message", r.message);
                    out.put("allianceChampion", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.packLeagueWar(r));
                } else if ("ac_recharge_panel".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LeagueWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.queryLeagueWarRechargePanel(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971518);
                    out.put("message", r.message);
                    out.put("allianceChampion", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.packLeagueWar(r));
                } else if ("ac_recharge_reward".equals(op)) {
                    Integer mojo = parseIntStrict(req, "mojo");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LeagueWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.claimLeagueWarRechargeReward(
                                    user, actId, mojo != null ? mojo.intValue() : 100);
                    out.put("ok", r.ok);
                    out.put("action", 971519);
                    out.put("message", r.message);
                    out.put("allianceChampion", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.packLeagueWar(r));
                } else if ("ac_buff_panel".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LeagueWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.queryLeagueWarSoldierBuffPanel(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971523);
                    out.put("message", r.message);
                    out.put("allianceChampion", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.packLeagueWar(r));
                } else if ("ac_buff_upgrade".equals(op)) {
                    Integer lv = parseIntStrict(req, "level");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LeagueWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.upgradeLeagueWarSoldierBuff(
                                    user, actId, lv != null ? lv.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 971524);
                    out.put("message", r.message);
                    out.put("allianceChampion", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.packLeagueWar(r));
                } else if ("ac_call_ally".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.LeagueWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.callLeagueWarAlly(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971525);
                    out.put("message", r.message);
                    out.put("allianceChampion", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave52Service.instance.packLeagueWar(r));
                // ==================== Phase 5 Wave 5.3A: 3087 WorldDuel & 3075 CampaignFight ====================
                } else if ("wd_panel".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.WorldDuelResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.queryWorldDuelPanel(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971180);
                    out.put("message", r.message);
                    out.put("worldDuel", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.packWorldDuel(r));
                } else if ("wd_bp".equals(op)) {
                    Integer ot = parseIntStrict(req, "opType");
                    Integer target = parseIntStrict(req, "target");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.WorldDuelResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.handleWorldDuelBp(
                                    user, actId, ot != null ? ot.intValue() : 0, target != null ? target.intValue() : 0);
                    out.put("ok", r.ok);
                    out.put("action", 971182);
                    out.put("message", r.message);
                    out.put("worldDuel", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.packWorldDuel(r));
                } else if ("wd_buff".equals(op)) {
                    Integer ot = parseIntStrict(req, "opType");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.WorldDuelResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.operateWorldDuelBuff(
                                    user, actId, ot != null ? ot.intValue() : 1, null);
                    out.put("ok", r.ok);
                    out.put("action", 971183);
                    out.put("message", r.message);
                    out.put("worldDuel", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.packWorldDuel(r));
                } else if ("wd_troop_set".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.WorldDuelResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.setWorldDuelTroops(user, actId, null, 0L);
                    out.put("ok", r.ok);
                    out.put("action", 971184);
                    out.put("message", r.message);
                    out.put("worldDuel", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.packWorldDuel(r));
                } else if ("wd_pve".equals(op)) {
                    Integer cs = parseIntStrict(req, "status");
                    Integer ot = parseIntStrict(req, "opType");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.WorldDuelResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.executeWorldDuelPve(
                                    user, actId, cs != null ? cs.intValue() : 3, ot != null ? ot.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 971185);
                    out.put("message", r.message);
                    out.put("worldDuel", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.packWorldDuel(r));
                } else if ("wd_status_reward".equals(op)) {
                    Integer ot = parseIntStrict(req, "opType");
                    Integer param = parseIntStrict(req, "param");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.WorldDuelResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.handleWorldDuelStatusReward(
                                    user, actId, ot != null ? ot.intValue() : 1, param != null ? param.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 971189);
                    out.put("message", r.message);
                    out.put("worldDuel", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.packWorldDuel(r));
                } else if ("wd_acc_reward".equals(op)) {
                    Integer ot = parseIntStrict(req, "opType");
                    Integer tid = parseIntStrict(req, "tierId");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.WorldDuelResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.handleWorldDuelAccumulateReward(
                                    user, actId, ot != null ? ot.intValue() : 1, tid != null ? tid.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 971190);
                    out.put("message", r.message);
                    out.put("worldDuel", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.packWorldDuel(r));
                } else if ("wd_finish_guide".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.WorldDuelResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.finishWorldDuelGuide(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971194);
                    out.put("message", r.message);
                    out.put("worldDuel", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.packWorldDuel(r));
                } else if ("cf_info".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.CampaignFightResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.queryCampaignFightInfo(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 930440);
                    out.put("message", r.message);
                    out.put("campaignFight", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.packCampaignFight(r));
                } else if ("cf_choose_time".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.CampaignFightResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.chooseCampaignFightTime(
                                    user, actId, java.util.Collections.singletonList(Integer.valueOf(1)));
                    out.put("ok", r.ok);
                    out.put("action", 930441);
                    out.put("message", r.message);
                    out.put("campaignFight", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.packCampaignFight(r));
                } else if ("cf_join".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.CampaignFightResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.joinCampaignFight(user, actId, null);
                    out.put("ok", r.ok);
                    out.put("action", 930444);
                    out.put("message", r.message);
                    out.put("campaignFight", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.packCampaignFight(r));
                } else if ("cf_move".equals(op)) {
                    Integer nid = parseIntStrict(req, "nodeId");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.CampaignFightResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.moveCampaignFightTroop(
                                    user, actId, nid != null ? nid.intValue() : 6);
                    out.put("ok", r.ok);
                    out.put("action", 930448);
                    out.put("message", r.message);
                    out.put("campaignFight", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.packCampaignFight(r));
                } else if ("cf_inspire".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.CampaignFightResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.doCampaignFightInspire(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 930455);
                    out.put("message", r.message);
                    out.put("campaignFight", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.packCampaignFight(r));
                } else if ("cf_buy_item".equals(op)) {
                    Integer gid = parseIntStrict(req, "gid");
                    Integer cnt = parseIntStrict(req, "count");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.CampaignFightResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.buyCampaignFightItem(
                                    user, actId, gid != null ? gid.intValue() : 553648130, cnt != null ? cnt.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 930453);
                    out.put("message", r.message);
                    out.put("campaignFight", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.packCampaignFight(r));
                } else if ("cf_stage_reward".equals(op)) {
                    Integer gs = parseIntStrict(req, "goalScore");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.CampaignFightResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.claimCampaignFightStage(
                                    user, actId, gs != null ? gs.intValue() : 500);
                    out.put("ok", r.ok);
                    out.put("action", 930464);
                    out.put("message", r.message);
                    out.put("campaignFight", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.packCampaignFight(r));
                } else if ("cf_pay_reward".equals(op)) {
                    Integer sid = parseIntStrict(req, "stageId");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.CampaignFightResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.claimCampaignFightPayScore(
                                    user, actId, sid != null ? sid.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 930467);
                    out.put("message", r.message);
                    out.put("campaignFight", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.packCampaignFight(r));
                } else if ("cf_bp_reward".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.CampaignFightResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.claimCampaignFightUserBp(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 930488);
                    out.put("message", r.message);
                    out.put("campaignFight", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.packCampaignFight(r));
                } else if ("cf_leave".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.CampaignFightResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.leaveCampaignFight(user, actId, false);
                    out.put("ok", r.ok);
                    out.put("action", 930472);
                    out.put("message", r.message);
                    out.put("campaignFight", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53AService.instance.packCampaignFight(r));
                // ==================== Phase 5 Wave 5.3B: 3094 MatchWar ====================
                } else if ("mw_info".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.MatchWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.instance.queryInfo(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 930533);
                    out.put("message", r.message);
                    out.put("matchWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.instance.packMatchWar(r));
                } else if ("mw_team_create".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.MatchWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.instance.createTeam(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 930524);
                    out.put("message", r.message);
                    out.put("matchWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.instance.packMatchWar(r));
                } else if ("mw_queue_enter".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.MatchWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.instance.enterQueue(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 930521);
                    out.put("message", r.message);
                    out.put("matchWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.instance.packMatchWar(r));
                } else if ("mw_join".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.MatchWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.instance.joinOrEnterWar(user, actId, true);
                    out.put("ok", r.ok);
                    out.put("action", 930501);
                    out.put("message", r.message);
                    out.put("matchWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.instance.packMatchWar(r));
                } else if ("mw_move".equals(op)) {
                    Integer nid = parseIntStrict(req, "nodeId");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.MatchWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.instance.moveTroop(
                                    user, actId, nid != null ? nid.intValue() : 2);
                    out.put("ok", r.ok);
                    out.put("action", 930502);
                    out.put("message", r.message);
                    out.put("matchWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.instance.packMatchWar(r));
                } else if ("mw_shop_buy".equals(op)) {
                    Integer gid = parseIntStrict(req, "gid");
                    Integer cnt = parseIntStrict(req, "count");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.MatchWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.instance.buyItem(
                                    user, actId, gid != null ? gid.intValue() : 603979778, cnt != null ? cnt.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 930539);
                    out.put("message", r.message);
                    out.put("matchWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.instance.packMatchWar(r));
                } else if ("mw_bp_reward".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.MatchWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.instance.claimBpReward(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 930535);
                    out.put("message", r.message);
                    out.put("matchWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.instance.packMatchWar(r));
                } else if ("mw_task_reward".equals(op)) {
                    Integer tid = parseIntStrict(req, "taskId");
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.MatchWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.instance.claimTaskReward(
                                    user, actId, tid != null ? tid.intValue() : 1);
                    out.put("ok", r.ok);
                    out.put("action", 930549);
                    out.put("message", r.message);
                    out.put("matchWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.instance.packMatchWar(r));
                } else if ("mw_leave".equals(op)) {
                    com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.MatchWarResult r =
                            com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.instance.leaveOrQuitWar(user, actId, false);
                    out.put("ok", r.ok);
                    out.put("action", 930513);
                    out.put("message", r.message);
                    out.put("matchWar", com.camelgames.doomsdayserver.gameplay13885.Batch6Wave53BService.instance.packMatchWar(r));
                } else if ("bundle".equals(op)) {
                    OpeningGunResult og = OpeningGunService.instance.queryStatus(user);
                    MonthPayResult mp = Gameplay13885Service.instance.queryMonthPayPanel(user, 0L);
                    TitanPlanResult tp = Gameplay13885Service.instance.queryTitanPlan(user, 0L);
                    SevenDayPlanResult sd = Batch2GameplayService.instance.querySevenDayPlan(user, 0L);
                    ArmsRaceResult ar = Batch2GameplayService.instance.queryArmsRace(user);
                    RisingSunStoreResult rs = Batch2GameplayService.instance.queryRisingSunStore(user);
                    CosmeticResult cos = Batch2GameplayService.instance.queryCosmetic(user, null);
                    SignInBpResult sb = Stage1GameplayService.instance.querySignInBp(user, 0L);
                    BlindBoxResult bb = Stage1GameplayService.instance.queryBlindBox(user, 0L);
                    RecallUsersResult rc = Stage1GameplayService.instance.queryRecall(user, 0L);
                    GiveFlowerResult gf = Stage1GameplayService.instance.queryGiveFlower(user, 0L);
                    AllianceRechargeResult ar1 = Stage1GameplayService.instance.queryAllianceRecharge(user, 0L);
                    CollectionResult col = Stage2GameplayService.instance.queryCollection(user);
                    WarplaneResult wp = Stage2GameplayService.instance.queryWarplane(user);
                    HeroBondsResult hb = Stage2GameplayService.instance.queryHeroBonds(user, 0L);
                    AdjutantLotteryResult adj = Stage2GameplayService.instance.queryAdjutantLottery(user, 0L);
                    MagicWorkshopResult mw = Stage2GameplayService.instance.queryMagicWorkshop(user, 0L);
                    SheepResult sh = Stage3GameplayService.instance.querySheep(user, 0L);
                    PinballResult pb = Stage3GameplayService.instance.queryPinball(user, 0L);
                    DigOresResult dg = Stage3GameplayService.instance.queryDigOres(user, 0L);
                    TlousResult tl = Stage3GameplayService.instance.queryTlous(user);

                    out.put("ok", true);
                    out.put("message", "OK");
                    out.put("monthPay", packMonthPay(mp));
                    out.put("titanPlan", packTitanPlan(tp));
                    out.put("sevenDays", Batch2GameplayService.instance.packSevenDayPlan(sd));
                    out.put("armsRace", Batch2GameplayService.instance.packArmsRace(ar));
                    out.put("risingSunStore", Batch2GameplayService.instance.packRisingSunStore(rs));
                    out.put("cosmetic", Batch2GameplayService.instance.packCosmetic(cos));
                    out.put("signinBp", Stage1GameplayService.instance.packSignInBp(sb));
                    out.put("blindBox", Stage1GameplayService.instance.packBlindBox(bb));
                    out.put("recallUsers", Stage1GameplayService.instance.packRecallUsers(rc));
                    out.put("giveFlower", Stage1GameplayService.instance.packGiveFlower(gf));
                    out.put("allianceRecharge", Stage1GameplayService.instance.packAllianceRecharge(ar1));
                    out.put("collection", Stage2GameplayService.instance.packCollection(col));
                    out.put("warplane", Stage2GameplayService.instance.packWarplane(wp));
                    out.put("heroBonds", Stage2GameplayService.instance.packHeroBonds(hb));
                    out.put("adjutantLottery", Stage2GameplayService.instance.packAdjutantLottery(adj));
                    out.put("magicWorkshop", Stage2GameplayService.instance.packMagicWorkshop(mw));
                    out.put("sheep", Stage3GameplayService.instance.packSheep(sh));
                    out.put("pinball", Stage3GameplayService.instance.packPinball(pb));
                    out.put("digOres", Stage3GameplayService.instance.packDigOres(dg));
                    out.put("tlous", Stage3GameplayService.instance.packTlous(tl));
                    out.put("openingGun", OpeningGunService.instance.packResult(og));
                    out.put("effectSummary", Stage2GameplayService.instance.buildEffectBonus(user));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", buildFullEntryHub(user, mp, tp, sd, ar, rs, cos, sb, bb, rc, gf, ar1, col, wp, hb, adj, mw, sh, pb, dg, tl));
                } else {
                    out.put("ok", false);
                    out.put("message", "Unknown op=" + op);
                }

                ctx.end();
                committed = true;
                try {
                    ctx.syncAllViewData();
                } catch (Throwable syncEx) {
                    LoggerService.error("[Gameplay13885Servlet] syncAllViewData warning", syncEx);
                }
            } catch (Throwable ex) {
                boolean isBizGuard = ex.getClass().getSimpleName().contains("Assert") || ex.getClass().getSimpleName().contains("RPC");
                if (!isBizGuard) {
                    LoggerService.error("[Gameplay13885Servlet] error op=" + op + " uid=" + uid, ex);
                }
                if (!committed) {
                    try {
                        ctx.fail();
                    } catch (Throwable ignored) {}
                }
                out.put("ok", false);
                out.put("message", isBizGuard ? ("Guard: " + ex.getClass().getSimpleName() + " " + String.valueOf(ex.getMessage())) : ("Server error: " + ex.getMessage()));
            } finally {
                try {
                    ctx.clear();
                } catch (Throwable ignored) {}
            }
        }

        writeJson(resp, out);
    }
}
