package com.camelgames.doomsdayserver.gameplay13885;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.jdbc.core.JdbcTemplate;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSuperHuman;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSuperHuman.ViewSuperHuman;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUser;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.ApplicationBeanFactory;

/**
 * AOZ 1.3.885 SuperHuman Service (940001~940006).
 * Progression bounds match official super_hu_confs.json (wty=68, lvl 0..54, adv 0..7 x 10 ranks, 24 skills).
 */
public class SuperHumanService {

    public static final SuperHumanService instance = new SuperHumanService();

    public static final int DEFAULT_WTY = 68;
    public static final int BASE_GID = 33620688;
    public static final int MAX_LEVEL = 54;
    public static final int MAX_ADV_LEVEL = 7;
    public static final int ADV_RANKS_PER_TIER = 10;
    public static final int DEFAULT_ACTIVE_SKILL = 101449730;
    public static final int[] DEFAULT_PASSIVE_SKILLS = new int[] { 84082690, 84082691 };

    private static final int[] ADV_ACTIVE_SKILLS = new int[] {
        101449730, 101449731, 101449732, 101449734, 101449736, 101449738, 101449740, 101449741
    };

    private final ConcurrentHashMap<Long, Object> userLocks = new ConcurrentHashMap<Long, Object>();

    private Object lockFor(long userId) {
        Object lock = userLocks.get(userId);
        if (lock == null) {
            Object created = new Object();
            Object prev = userLocks.putIfAbsent(userId, created);
            lock = (prev != null) ? prev : created;
        }
        return lock;
    }

    private JdbcTemplate jdbc() {
        return (JdbcTemplate) ApplicationBeanFactory.getBean("jdbcTemplate");
    }

    private int normWty(Integer wty) {
        return (wty != null && wty.intValue() > 0) ? wty.intValue() : DEFAULT_WTY;
    }

    private int expRequiredForLevel(int level) {
        if (level >= MAX_LEVEL) return 0;
        return 300 + level * 150;
    }

    private int skillMaxLevelFor(int level) {
        return Math.min(30, 5 + (level / 2));
    }

    private int calcFightPower(int level, int advLevel, int advRank, Map<Integer, Integer> skills) {
        int fp = 1132 * (advLevel * ADV_RANKS_PER_TIER + advRank) + level * 420;
        for (Integer slv : skills.values()) {
            if (slv != null && slv.intValue() > 0) {
                fp += 4276 + (slv.intValue() - 1) * 850;
            }
        }
        return fp;
    }

    private ViewSuperHuman loadOrDefault(long userId, int wty) {
        ViewSuperHuman sh = new ViewSuperHuman();
        sh.wty = Integer.valueOf(wty);
        sh.gid = Integer.valueOf(BASE_GID);
        sh.name = "SuperHuman";
        sh.active = Boolean.FALSE;
        sh.level = Integer.valueOf(0);
        sh.exp = Integer.valueOf(0);
        sh.advLevel = Integer.valueOf(0);
        sh.advRank = Integer.valueOf(0);
        sh.fightPower = Integer.valueOf(0);
        sh.skills = new HashMap<Integer, Integer>();
        sh.shareCount = Integer.valueOf(0);
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rows = (List<Map<String, Object>>) jdbc().queryForList(
                "SELECT gid, name, active, level, exp, adv_level, adv_rank, fight_power, skills_json, share_count " +
                "FROM doomsday_game1.user_superhuman WHERE user_id = ? AND wty = ?",
                new Object[] { Long.valueOf(userId), Integer.valueOf(wty) });
            if (!rows.isEmpty()) {
                Map<String, Object> r = rows.get(0);
                sh.gid = Integer.valueOf(((Number) r.get("gid")).intValue());
                sh.name = String.valueOf(r.get("name"));
                sh.active = Boolean.valueOf(((Number) r.get("active")).intValue() != 0);
                sh.level = Integer.valueOf(((Number) r.get("level")).intValue());
                sh.exp = Integer.valueOf(((Number) r.get("exp")).intValue());
                sh.advLevel = Integer.valueOf(((Number) r.get("adv_level")).intValue());
                sh.advRank = Integer.valueOf(((Number) r.get("adv_rank")).intValue());
                sh.fightPower = Integer.valueOf(((Number) r.get("fight_power")).intValue());
                sh.shareCount = Integer.valueOf(((Number) r.get("share_count")).intValue());
                Object sj = r.get("skills_json");
                if (sj != null) {
                    JSONObject obj = JSON.parseObject(String.valueOf(sj));
                    if (obj != null) {
                        for (Map.Entry<String, Object> e : obj.entrySet()) {
                            try {
                                sh.skills.put(Integer.valueOf(e.getKey()), Integer.valueOf(((Number) e.getValue()).intValue()));
                            } catch (Exception ignore) {}
                        }
                    }
                }
            }
        } catch (Exception e) {
            LoggerService.error("SuperHumanService.loadOrDefault failed user=" + userId, e);
        }
        return sh;
    }

    private void save(long userId, ViewSuperHuman sh) {
        sh.gid = Integer.valueOf(BASE_GID + sh.level.intValue());
        sh.fightPower = Integer.valueOf(calcFightPower(sh.level.intValue(), sh.advLevel.intValue(), sh.advRank.intValue(), sh.skills));
        String skillsJson = JSON.toJSONString(sh.skills);
        jdbc().update(
            "INSERT INTO doomsday_game1.user_superhuman " +
            "(user_id, wty, gid, name, active, level, exp, adv_level, adv_rank, fight_power, skills_json, share_count) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
            "ON DUPLICATE KEY UPDATE gid=VALUES(gid), name=VALUES(name), active=VALUES(active), " +
            "level=VALUES(level), exp=VALUES(exp), adv_level=VALUES(adv_level), adv_rank=VALUES(adv_rank), " +
            "fight_power=VALUES(fight_power), skills_json=VALUES(skills_json), share_count=VALUES(share_count)",
            new Object[] { Long.valueOf(userId), sh.wty, sh.gid, sh.name, Integer.valueOf(sh.active.booleanValue() ? 1 : 0),
                sh.level, sh.exp, sh.advLevel, sh.advRank, sh.fightPower, skillsJson, sh.shareCount });
    }

    private void ensureActivated(ViewSuperHuman sh) {
        if (!sh.active.booleanValue()) {
            sh.active = Boolean.TRUE;
            sh.skills.putIfAbsent(Integer.valueOf(DEFAULT_ACTIVE_SKILL), Integer.valueOf(1));
            for (int p : DEFAULT_PASSIVE_SKILLS) {
                sh.skills.putIfAbsent(Integer.valueOf(p), Integer.valueOf(1));
            }
        }
    }

    public ViewSuperHuman changeName(UserInfo user, Integer wtyArg, String rawName) {
        int wty = normWty(wtyArg);
        synchronized (lockFor(user.getId())) {
            ViewSuperHuman sh = loadOrDefault(user.getId(), wty);
            String clean = (rawName == null) ? "" : rawName.trim();
            if (!clean.isEmpty()) {
                sh.name = clean.length() > 32 ? clean.substring(0, 32) : clean;
            }
            save(user.getId(), sh);
            return sh;
        }
    }

    public ViewSuperHuman active(UserInfo user, Integer wtyArg) {
        int wty = normWty(wtyArg);
        synchronized (lockFor(user.getId())) {
            ViewSuperHuman sh = loadOrDefault(user.getId(), wty);
            ensureActivated(sh);
            save(user.getId(), sh);
            return sh;
        }
    }

    public ViewSuperHuman addXp(UserInfo user, Integer wtyArg, Integer countArg, Integer xpArg) {
        int wty = normWty(wtyArg);
        synchronized (lockFor(user.getId())) {
            ViewSuperHuman sh = loadOrDefault(user.getId(), wty);
            ensureActivated(sh);
            int delta = (xpArg != null && xpArg.intValue() > 0)
                ? xpArg.intValue()
                : Math.max(1, (countArg != null ? countArg.intValue() : 1)) * 300;
            int lv = sh.level.intValue();
            int exp = sh.exp.intValue() + delta;
            while (lv < MAX_LEVEL) {
                int need = expRequiredForLevel(lv);
                if (exp >= need) {
                    exp -= need;
                    lv++;
                } else {
                    break;
                }
            }
            if (lv >= MAX_LEVEL) {
                lv = MAX_LEVEL;
                exp = 0;
            }
            sh.level = Integer.valueOf(lv);
            sh.exp = Integer.valueOf(exp);
            save(user.getId(), sh);
            return sh;
        }
    }

    public ViewSuperHuman advance(UserInfo user, Integer wtyArg) {
        int wty = normWty(wtyArg);
        synchronized (lockFor(user.getId())) {
            ViewSuperHuman sh = loadOrDefault(user.getId(), wty);
            ensureActivated(sh);
            int al = sh.advLevel.intValue();
            int ran = sh.advRank.intValue();
            if (al < MAX_ADV_LEVEL || ran < ADV_RANKS_PER_TIER) {
                ran++;
                if (ran > ADV_RANKS_PER_TIER && al < MAX_ADV_LEVEL) {
                    al++;
                    ran = 0;
                } else if (ran > ADV_RANKS_PER_TIER) {
                    ran = ADV_RANKS_PER_TIER;
                }
            }
            sh.advLevel = Integer.valueOf(al);
            sh.advRank = Integer.valueOf(ran);
            int tierActiveSkill = ADV_ACTIVE_SKILLS[Math.min(al, ADV_ACTIVE_SKILLS.length - 1)];
            sh.skills.putIfAbsent(Integer.valueOf(tierActiveSkill), Integer.valueOf(1));
            save(user.getId(), sh);
            return sh;
        }
    }

    public ViewSuperHuman skillUpgrade(UserInfo user, Integer wtyArg, Integer skillGidArg) {
        int wty = normWty(wtyArg);
        int skillGid = (skillGidArg != null && skillGidArg.intValue() > 0) ? skillGidArg.intValue() : DEFAULT_ACTIVE_SKILL;
        synchronized (lockFor(user.getId())) {
            ViewSuperHuman sh = loadOrDefault(user.getId(), wty);
            ensureActivated(sh);
            int cap = skillMaxLevelFor(sh.level.intValue());
            int cur = sh.skills.containsKey(Integer.valueOf(skillGid)) ? sh.skills.get(Integer.valueOf(skillGid)).intValue() : 0;
            if (cur < cap) {
                sh.skills.put(Integer.valueOf(skillGid), Integer.valueOf(cur + 1));
            }
            save(user.getId(), sh);
            return sh;
        }
    }

    public ViewSuperHuman share(UserInfo user, Integer wtyArg, Integer channel) {
        int wty = normWty(wtyArg);
        synchronized (lockFor(user.getId())) {
            ViewSuperHuman sh = loadOrDefault(user.getId(), wty);
            ensureActivated(sh);
            sh.shareCount = Integer.valueOf(sh.shareCount.intValue() + 1);
            save(user.getId(), sh);
            return sh;
        }
    }

    public void populateLoginViewUser(UserInfo user, ViewUser viewUser) {
        if (user == null || viewUser == null) return;
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rows = (List<Map<String, Object>>) jdbc().queryForList(
                "SELECT wty FROM doomsday_game1.user_superhuman WHERE user_id = ? AND active = 1",
                new Object[] { Long.valueOf(user.getId()) });
            if (!rows.isEmpty()) {
                List<RPCSuperHuman.ViewSuperHuman> list = new ArrayList<RPCSuperHuman.ViewSuperHuman>();
                for (Map<String, Object> r : rows) {
                    list.add(loadOrDefault(user.getId(), ((Number) r.get("wty")).intValue()));
                }
                viewUser.superHumans = list;
            }
        } catch (Exception e) {
            LoggerService.error("SuperHumanService.populateLoginViewUser failed user=" + user.getId(), e);
        }
    }
}
