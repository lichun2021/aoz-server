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
            out.put("message", "AOZ 1.3.885 Gameplay Service Ready (Batch1: MonthPay/TitanPlan, Batch2: SevenDays/ArmsRace/RisingSunStore/Cosmetic)");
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
                    out.put("entryHub", Batch2GameplayService.instance.buildEntryHub(user, r, null, null, null, null, null));
                } else if ("monthpay_sign".equals(op)) {
                    MonthPayResult r = Gameplay13885Service.instance.doMonthPaySign(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 930242);
                    out.put("message", r.message);
                    out.put("monthPay", packMonthPay(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", Batch2GameplayService.instance.buildEntryHub(user, r, null, null, null, null, null));
                } else if ("monthpay_freechest".equals(op)) {
                    MonthPayResult r = Gameplay13885Service.instance.doMonthPayFreeChest(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 930243);
                    out.put("message", r.message);
                    out.put("monthPay", packMonthPay(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", Batch2GameplayService.instance.buildEntryHub(user, r, null, null, null, null, null));
                } else if ("titan_query".equals(op)) {
                    TitanPlanResult r = Gameplay13885Service.instance.queryTitanPlan(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 730210);
                    out.put("message", r.message);
                    out.put("titanPlan", packTitanPlan(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", Batch2GameplayService.instance.buildEntryHub(user, null, r, null, null, null, null));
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
                        out.put("entryHub", Batch2GameplayService.instance.buildEntryHub(user, null, r, null, null, null, null));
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
                            out.put("entryHub", Batch2GameplayService.instance.buildEntryHub(user, null, r, null, null, null, null));
                        }
                    }
                } else if ("titan_onetime".equals(op)) {
                    TitanPlanResult r = Gameplay13885Service.instance.takeTitanPlanOneTimeReward(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 730213);
                    out.put("message", r.message);
                    out.put("titanPlan", packTitanPlan(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", Batch2GameplayService.instance.buildEntryHub(user, null, r, null, null, null, null));
                } else if ("sevendays_query".equals(op)) {
                    SevenDayPlanResult r = Batch2GameplayService.instance.querySevenDayPlan(user, actId);
                    out.put("ok", r.ok);
                    out.put("action", 971700);
                    out.put("message", r.message);
                    out.put("sevenDays", Batch2GameplayService.instance.packSevenDayPlan(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", Batch2GameplayService.instance.buildEntryHub(user, null, null, r, null, null, null));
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
                        out.put("entryHub", Batch2GameplayService.instance.buildEntryHub(user, null, null, r, null, null, null));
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
                        out.put("entryHub", Batch2GameplayService.instance.buildEntryHub(user, null, null, r, null, null, null));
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
                        out.put("entryHub", Batch2GameplayService.instance.buildEntryHub(user, null, null, r, null, null, null));
                    }
                } else if ("armsrace_query".equals(op)) {
                    ArmsRaceResult r = Batch2GameplayService.instance.queryArmsRace(user);
                    out.put("ok", r.ok);
                    out.put("action", 971020);
                    out.put("message", r.message);
                    out.put("armsRace", Batch2GameplayService.instance.packArmsRace(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", Batch2GameplayService.instance.buildEntryHub(user, null, null, null, r, null, null));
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
                        out.put("entryHub", Batch2GameplayService.instance.buildEntryHub(user, null, null, null, r, null, null));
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
                        out.put("entryHub", Batch2GameplayService.instance.buildEntryHub(user, null, null, null, r, null, null));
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
                        out.put("entryHub", Batch2GameplayService.instance.buildEntryHub(user, null, null, null, r, null, null));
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
                        out.put("entryHub", Batch2GameplayService.instance.buildEntryHub(user, null, null, null, r, null, null));
                    }
                } else if ("rsstore_query".equals(op)) {
                    RisingSunStoreResult r = Batch2GameplayService.instance.queryRisingSunStore(user);
                    out.put("ok", r.ok);
                    out.put("action", 930340);
                    out.put("message", r.message);
                    out.put("risingSunStore", Batch2GameplayService.instance.packRisingSunStore(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", Batch2GameplayService.instance.buildEntryHub(user, null, null, null, null, r, null));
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
                        out.put("entryHub", Batch2GameplayService.instance.buildEntryHub(user, null, null, null, null, r, null));
                    }
                } else if ("rsstore_ack".equals(op)) {
                    RisingSunStoreResult r = Batch2GameplayService.instance.ackRisingSunChange(user);
                    out.put("ok", r.ok);
                    out.put("action", 930342);
                    out.put("message", r.message);
                    out.put("risingSunStore", Batch2GameplayService.instance.packRisingSunStore(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", Batch2GameplayService.instance.buildEntryHub(user, null, null, null, null, r, null));
                } else if ("cosmetic_query".equals(op)) {
                    CosmeticResult r = Batch2GameplayService.instance.queryCosmetic(user, null);
                    out.put("ok", r.ok);
                    out.put("action", 60044);
                    out.put("message", r.message);
                    out.put("cosmetic", Batch2GameplayService.instance.packCosmetic(r));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", Batch2GameplayService.instance.buildEntryHub(user, null, null, null, null, null, r));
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
                        out.put("entryHub", Batch2GameplayService.instance.buildEntryHub(user, null, null, null, null, null, r));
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
                        out.put("entryHub", Batch2GameplayService.instance.buildEntryHub(user, null, null, null, null, null, r));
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
                        out.put("entryHub", Batch2GameplayService.instance.buildEntryHub(user, null, null, null, null, null, r));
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
                        out.put("entryHub", Batch2GameplayService.instance.buildEntryHub(user, null, null, null, null, null, r));
                    }
                } else if ("bundle".equals(op)) {
                    MonthPayResult mp = Gameplay13885Service.instance.queryMonthPayPanel(user, 0L);
                    TitanPlanResult tp = Gameplay13885Service.instance.queryTitanPlan(user, 0L);
                    SevenDayPlanResult sd = Batch2GameplayService.instance.querySevenDayPlan(user, 0L);
                    ArmsRaceResult ar = Batch2GameplayService.instance.queryArmsRace(user);
                    RisingSunStoreResult rs = Batch2GameplayService.instance.queryRisingSunStore(user);
                    CosmeticResult cos = Batch2GameplayService.instance.queryCosmetic(user, null);

                    out.put("ok", true);
                    out.put("message", "OK");
                    out.put("monthPay", packMonthPay(mp));
                    out.put("titanPlan", packTitanPlan(tp));
                    out.put("sevenDays", Batch2GameplayService.instance.packSevenDayPlan(sd));
                    out.put("armsRace", Batch2GameplayService.instance.packArmsRace(ar));
                    out.put("risingSunStore", Batch2GameplayService.instance.packRisingSunStore(rs));
                    out.put("cosmetic", Batch2GameplayService.instance.packCosmetic(cos));
                    out.put("user", Batch2GameplayService.instance.buildUserSnapshot(user));
                    out.put("entryHub", Batch2GameplayService.instance.buildEntryHub(user, mp, tp, sd, ar, rs, cos));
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
                LoggerService.error("[Gameplay13885Servlet] error op=" + op + " uid=" + uid, ex);
                if (!committed) {
                    try {
                        ctx.fail();
                    } catch (Throwable ignored) {}
                }
                out.put("ok", false);
                out.put("message", "Server error: " + ex.getMessage());
            } finally {
                try {
                    ctx.clear();
                } catch (Throwable ignored) {}
            }
        }

        writeJson(resp, out);
    }
}
