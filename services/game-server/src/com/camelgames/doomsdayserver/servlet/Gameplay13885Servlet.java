package com.camelgames.doomsdayserver.servlet;

import java.io.IOException;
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
import com.camelgames.doomsdayserver.gameplay13885.Gameplay13885Service;
import com.camelgames.doomsdayserver.gameplay13885.Gameplay13885Service.MonthPayResult;
import com.camelgames.doomsdayserver.gameplay13885.Gameplay13885Service.TitanPlanResult;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.ApplicationBeanFactory;

/**
 * AOZ 1.3.885 Gameplay JSON Bridge Servlet (/gameplay_13885).
 * Executes MonthPay (930241-930243) and TitanPlan (730210-730213) through
 * the exact same Gameplay13885Service + transactional RequestContext + live ViewSync
 * so HybridCLR C# UI and native Lua RPC share identical MySQL state and real rewards.
 */
public class Gameplay13885Servlet extends HttpServlet {
    private static final long serialVersionUID = 138850001L;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }

    private long parseLongParam(HttpServletRequest req, String name, long defVal) {
        String s = req.getParameter(name);
        if (s == null || s.trim().isEmpty()) return defVal;
        try {
            return Long.parseLong(s.trim());
        } catch (Exception e) {
            return defVal;
        }
    }

    private int parseIntParam(HttpServletRequest req, String name, int defVal) {
        return (int) parseLongParam(req, name, defVal);
    }

    private long resolveUserId(long requestedUid) {
        if (requestedUid > 0) return requestedUid;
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
            LoggerService.error("[Gameplay13885Servlet] resolveUserId fallback error", e);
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

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        resp.setHeader("Cache-Control", "no-store");

        String op = req.getParameter("op");
        if (op == null || op.trim().isEmpty()) op = "status";
        long reqUid = parseLongParam(req, "uid", 0L);
        long actId = parseLongParam(req, "aid", 0L);

        Map<String, Object> out = new LinkedHashMap<String, Object>();
        out.put("op", op);

        if ("status".equals(op) && reqUid <= 0) {
            out.put("ok", true);
            out.put("message", "AOZ 1.3.885 Gameplay Service Ready (MonthPay 930241-930243, TitanPlan 730210-730213)");
            out.put("latestUid", resolveUserId(0L));
            resp.getOutputStream().write(JSON.toJSONString(out).getBytes("UTF-8"));
            return;
        }

        long uid = resolveUserId(reqUid);
        if (uid <= 0) {
            out.put("ok", false);
            out.put("message", "未找到有效指挥官账号 (uid=0)");
            resp.getOutputStream().write(JSON.toJSONString(out).getBytes("UTF-8"));
            return;
        }

        RequestContext ctx = RequestContext.newInstance();
        ctx.begin();
        boolean committed = false;
        try {
            UserInfo user = AccountService.instance.getUserInfo(uid);
            if (user == null) {
                out.put("ok", false);
                out.put("message", "找不到玩家 uid=" + uid);
            } else if ("monthpay_panel".equals(op)) {
                MonthPayResult r = Gameplay13885Service.instance.queryMonthPayPanel(user, actId);
                out.put("ok", r.ok);
                out.put("action", 930241);
                out.put("message", r.message);
                out.put("monthPay", packMonthPay(r));
                out.put("user", Gameplay13885Service.instance.buildUserSnapshot(user));
            } else if ("monthpay_sign".equals(op)) {
                MonthPayResult r = Gameplay13885Service.instance.doMonthPaySign(user, actId);
                out.put("ok", r.ok);
                out.put("action", 930242);
                out.put("message", r.message);
                out.put("monthPay", packMonthPay(r));
                out.put("user", Gameplay13885Service.instance.buildUserSnapshot(user));
            } else if ("monthpay_freechest".equals(op)) {
                MonthPayResult r = Gameplay13885Service.instance.doMonthPayFreeChest(user, actId);
                out.put("ok", r.ok);
                out.put("action", 930243);
                out.put("message", r.message);
                out.put("monthPay", packMonthPay(r));
                out.put("user", Gameplay13885Service.instance.buildUserSnapshot(user));
            } else if ("titan_query".equals(op)) {
                TitanPlanResult r = Gameplay13885Service.instance.queryTitanPlan(user, actId);
                out.put("ok", r.ok);
                out.put("action", 730210);
                out.put("message", r.message);
                out.put("titanPlan", packTitanPlan(r));
                out.put("user", Gameplay13885Service.instance.buildUserSnapshot(user));
            } else if ("titan_select".equals(op)) {
                int gid = parseIntParam(req, "gid", 1001);
                TitanPlanResult r = Gameplay13885Service.instance.selectTitanPlan(user, actId, gid);
                out.put("ok", r.ok);
                out.put("action", 730211);
                out.put("message", r.message);
                out.put("titanPlan", packTitanPlan(r));
                out.put("user", Gameplay13885Service.instance.buildUserSnapshot(user));
            } else if ("titan_take".equals(op)) {
                boolean all = parseIntParam(req, "all", 0) != 0;
                int day = parseIntParam(req, "day", 1);
                TitanPlanResult r = Gameplay13885Service.instance.takeTitanPlanReward(user, actId, all, day);
                out.put("ok", r.ok);
                out.put("action", 730212);
                out.put("message", r.message);
                out.put("titanPlan", packTitanPlan(r));
                out.put("user", Gameplay13885Service.instance.buildUserSnapshot(user));
            } else if ("titan_onetime".equals(op)) {
                TitanPlanResult r = Gameplay13885Service.instance.takeTitanPlanOneTimeReward(user, actId);
                out.put("ok", r.ok);
                out.put("action", 730213);
                out.put("message", r.message);
                out.put("titanPlan", packTitanPlan(r));
                out.put("user", Gameplay13885Service.instance.buildUserSnapshot(user));
            } else if ("bundle".equals(op)) {
                MonthPayResult mp = Gameplay13885Service.instance.queryMonthPayPanel(user, 0L);
                TitanPlanResult tp = Gameplay13885Service.instance.queryTitanPlan(user, 0L);
                out.put("ok", true);
                out.put("message", "OK");
                out.put("monthPay", packMonthPay(mp));
                out.put("titanPlan", packTitanPlan(tp));
                out.put("user", Gameplay13885Service.instance.buildUserSnapshot(user));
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

        resp.getOutputStream().write(JSON.toJSONString(out).getBytes("UTF-8"));
    }
}
