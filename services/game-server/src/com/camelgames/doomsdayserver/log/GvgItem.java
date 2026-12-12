package com.camelgames.doomsdayserver.log;

import com.camelgames.GameEnum;
import com.camelgames.tools.Time;

public class GvgItem {
    private static GvgItem log(GvgWar warType, long warId, long userId, long alliId, int cityLvl, float payAmount, int serverId) {
        long now = Time.nowLong();

        GvgItem g = new GvgItem();
        g.timestamp = now;
        g.date_id = Time.getDateId(now);
        g.war_type = warType;
        g.war_id = warId;
        g.user_id = userId;
        g.alli_id = alliId;
        g.city_lv = cityLvl;
        g.pay_amount = (long) payAmount;
        g.server_id = serverId;
        return g;
    }

    public static GvgItem join_positive(GvgWar warType, long warId, long userId, long alliId, int cityLvl, float payAmount, int serverId) {
        GvgItem g = log(warType, warId, userId, alliId, cityLvl, payAmount, serverId);
        g.join_positive = 1;
        return g;
    }

    public static GvgItem start_march(GvgWar warType, long warId, long userId, long alliId, int cityLvl, float payAmount, int serverId) {
        GvgItem g = log(warType, warId, userId, alliId, cityLvl, payAmount, serverId);
        g.start_march = 1;
        return g;
    }

    public static GvgItem atkOrDef(GvgWar warType, long warId, long userId, long alliId, int cityLvl, float payAmount, int serverId, boolean atk, long score) {
        GvgItem g = log(warType, warId, userId, alliId, cityLvl, payAmount, serverId);
        if (atk) {
            g.attack = 1;
        } else {
            g.defense = 1;
        }
        g.score = score;
        return g;
    }

    public static GvgItem solider(GvgWar warType, long warId, long userId, long alliId, int cityLvl, float payAmount, int serverId, int solGid, int solDeath, int solWound, int solKill) {
        GvgItem g = log(warType, warId, userId, alliId, cityLvl, payAmount, serverId);
        g.sol_gid = solGid;
        g.sol_death = solDeath;
        g.sol_wound = solWound;
        g.sol_kill = solKill;
        return g;
    }

    public long timestamp;
    public int date_id;
    public GvgWar war_type;
    public long war_id;
    public long user_id;
    public long alli_id;
    public int city_lv;
    public long pay_amount;
    public int server_id;

    public Integer join_positive;

    public Integer start_march;

    public Integer attack;
    public Integer defense;
    public Long score;

    public Integer sol_gid;
    public Integer sol_death;
    public Integer sol_wound;
    public Integer sol_kill;

    public String getSql(String logTableName) {
        StringBuilder sb = new StringBuilder();
        sb.append("insert into ");
        sb.append(logTableName);
        sb.append(" (");
        sb.append("timestamp").append(",").append("date_id").append(",").append("war_type").append(",").append("war_id").append(",").append("user_id").append(",").append("alli_id").append(",").append(
                "city_lv").append(",").append("pay_amount").append(",").append("server_id");
        if (join_positive != null) {
            sb.append(",").append("join_positive");
        }
        if (start_march != null) {
            sb.append(",").append("start_march");
        }
        if (attack != null) {
            sb.append(",").append("attack");
        }
        if (defense != null) {
            sb.append(",").append("defense");
        }
        if (score != null) {
            sb.append(",").append("score");
        }
        if (sol_gid != null) {
            sb.append(",").append("sol_gid");
        }
        if (sol_death != null) {
            sb.append(",").append("sol_death");
        }
        if (sol_wound != null) {
            sb.append(",").append("sol_wound");
        }
        if (sol_kill != null) {
            sb.append(",").append("sol_kill");
        }
        sb.append(") ");
        sb.append(" VALUES ");
        sb.append(" (");
        sb.append(timestamp).append(",").append(date_id).append(",").append(war_type.id()).append(",").append(war_id).append(",").append(user_id).append(",").append(alli_id).append(",").append(
                city_lv).append(",").append(pay_amount).append(",").append(server_id);
        if (join_positive != null) {
            sb.append(",").append(join_positive);
        }
        if (start_march != null) {
            sb.append(",").append(start_march);
        }
        if (attack != null) {
            sb.append(",").append(attack);
        }
        if (defense != null) {
            sb.append(",").append(defense);
        }
        if (score != null) {
            sb.append(",").append(score);
        }
        if (sol_gid != null) {
            sb.append(",").append(sol_gid);
        }
        if (sol_death != null) {
            sb.append(",").append(sol_death);
        }
        if (sol_wound != null) {
            sb.append(",").append(sol_wound);
        }
        if (sol_kill != null) {
            sb.append(",").append(sol_kill);
        }
        sb.append(") ");
        sb.append(";");
        return sb.toString();
    }

    public static enum GvgWar implements GameEnum {

        SpaceWar(1), //
        CarnivalWar(2), //
        AlliBattle(3), //
        LegendWar(4), //
        ExpeditionWar(5), //
        SurvialWar(6), //
        royalWar(7), //
        magicWar(8), //
        ;

        private final int id;

        private GvgWar(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }
}
