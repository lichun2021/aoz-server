package com.camelgames.doomsdayserver.royalwar;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalAlliInfo;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalServerConfig;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarAirdrop;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarFlagServer;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarFlagUser;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarInspire;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarUserWatch;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import org.apache.commons.lang.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class RoyalWarDbToolManager {

    public static RoyalWarDbToolManager instance = new RoyalWarDbToolManager();

    public JdbcDBTool getWriteDbTool() {
        return GameStorageManager.getInstance().getCrossKingdomWarDbTool();
    }

    public JdbcDBTool getReadDbTool() {
        return GameStorageManager.getInstance().getReadCrossKingdomWarDbTool();
    }

    public List<RoyalWar> findRoyalWarList() {
        return this.getReadDbTool().queryList("select a.* from " + RoyalWar.EntryTableName + " a, " + RoyalWarFlagServer.EntryTableName + " b where b.server_id=? and a.id=b.war_id;",
                RoyalWar.class, new Object[] { ConstantConfig.server_id });
    }

    public List<RoyalServerConfig> findServerConfigList() {
        return this.getReadDbTool().queryList("select * from " + RoyalServerConfig.EntryTableName + " where status=1", RoyalServerConfig.class, new Object[] {});
    }

    public RoyalWar findRoyalWar(long warId) {
        return this.getReadDbTool().get(RoyalWar.class, warId);
    }

    public RoyalWarFlagUser findRoyalWarFlagUser(long warId, long userId) {
        List<RoyalWarFlagUser> list = this.getReadDbTool().queryList("select * from " + RoyalWarFlagUser.EntryTableName + " where user_id=" + userId + " and war_id=" + warId,
                RoyalWarFlagUser.class, new Object[] {});
        return list.isEmpty() ? null : list.get(0);
    }

    public List<Integer> findFlagServerIdsList(long warId) {
        return this.getReadDbTool().getJdbcTemplate().queryForList("select server_id from " + RoyalWarFlagServer.EntryTableName + " where war_id = "+ warId, Integer.class);
    }

    public RoyalWarUserWatch findUserWatch(long userId, long warId) {
        List<RoyalWarUserWatch> watches = this.getReadDbTool().queryList("select * from royal_war_user_watch where user_id=? and war_id=?;",
                RoyalWarUserWatch.class, new Object[] { userId, warId });
        if (watches.size() > 0) {
            return watches.get(0);
        }
        return null;
    }

    public RoyalWarInspire findInspire(long userId, long warId) {
        List<RoyalWarInspire> lst = this.getReadDbTool().queryList(
                "select * from " + RoyalWarInspire.EntryTableName + " where user_id = ? and war_id = ?",
                RoyalWarInspire.class, new Object[] { userId, warId });
        return lst.size() > 0 ? lst.get(0) : null;
    }

    public List<RoyalWarFlagUser> findFlagUserList(long warId) {
        return this.getReadDbTool().queryList("select * from " + RoyalWarFlagUser.EntryTableName + " where war_id = ?", RoyalWarFlagUser.class, new Object[] { warId });
    }

    public List<ViewUserSimple> getUserTotalRank(long warId) {
        String sql = "select f.user_id, u.name uname, u.server_id,  u.sys_icon, u.cus_icon, u.icon_box, u.server_id, u.alliance_id, " +
                "GREATEST(f.fight1_score1+f.fight1_score2+f.fight1_score3,f.fight2_score1+f.fight2_score2+f.fight2_score3,f.fight3_score1+f.fight3_score2+f.fight3_score3) score " +
                "from royal_war_flag_user f, royal_user_info u where f.user_id=u.id and f.war_id=? order by score desc;";

        List<ViewUserSimple> views = Lists.newArrayList();
        List<Map> resultMap = this.getReadDbTool().getList(sql, new Object[] { warId });
        int rank = 1;
        Set<Long> allianceIds = Sets.newHashSet();
        for (Map<?, ?> result : resultMap) {
            long score = ((Number) result.get("score")).longValue();
            if (score == 0) {
                break;
            }
            ViewUserSimple view = new ViewUserSimple();
            view.id = ((Number) result.get("user_id")).longValue();
            view.name = result.get("uname").toString();
            view.icon = ((Number) result.get("sys_icon")).longValue();
            view.customIcon = ((Number) result.get("cus_icon")).longValue();
            view.iconBox = ((Number) result.get("icon_box")).intValue();
            view.serverId = ((Number) result.get("server_id")).intValue();
            view.allianceId = ((Number) result.get("alliance_id")).longValue();
            if (view.allianceId > 0) {
                allianceIds.add(view.allianceId);
            }
            view.commnRankScore = score;
            view.commonRankIndex = rank;
            rank++;
            views.add(view);
        }
        Map<Long, RoyalAlliInfo> alliInfoMap = Maps.newHashMap();
        if (allianceIds.size() > 0) {
            List<RoyalAlliInfo> alliInfos = this.getReadDbTool().queryList("select * from royal_alli_info where id in ( "
                    + StringUtils.join(allianceIds, ",") + " );", RoyalAlliInfo.class, new Object[] {});
            for (RoyalAlliInfo info : alliInfos) {
                alliInfoMap.put(info.getId(), info);
            }
        }
        for (ViewUserSimple view : views) {
            if (view.allianceId > 0) {
                RoyalAlliInfo info = alliInfoMap.get(view.allianceId);
                if (info != null) {
                    view.allianceFullName = info.getName();
                    view.allianceShortName = info.getShortName();
                }
            }
        }
        return views;
    }

    public Map<Integer, List<ViewUserSimple>> getUserFightRank(long warId) {
        Map<Integer, List<ViewUserSimple>> maps = Maps.newHashMap();
        for (int i = 1; i <= 3; i++) {
            String column = "f.fight" + i + "_score1+f.fight" + i + "_score2+f.fight" + i + "_score3";
            String sql = "select f.user_id, u.name uname, u.server_id,  u.sys_icon, u.cus_icon, u.icon_box, u.server_id, u.alliance_id, " +
                    column + " score from royal_war_flag_user f, royal_user_info u " +
                    "where f.user_id=u.id and f.war_id=? order by score desc;";
            List<ViewUserSimple> views = Lists.newArrayList();
            List<Map> resultMap = this.getReadDbTool().getList(sql, new Object[] { warId });
            int rank = 1;
            Set<Long> allianceIds = Sets.newHashSet();
            for (Map<?, ?> result : resultMap) {
                long score = ((Number) result.get("score")).longValue();
                if (score == 0) {
                    break;
                }
                ViewUserSimple view = new ViewUserSimple();
                view.id = ((Number) result.get("user_id")).longValue();
                view.name = result.get("uname").toString();
                view.icon = ((Number) result.get("sys_icon")).longValue();
                view.customIcon = ((Number) result.get("cus_icon")).longValue();
                view.iconBox = ((Number) result.get("icon_box")).intValue();
                view.serverId = ((Number) result.get("server_id")).intValue();
                view.allianceId = ((Number) result.get("alliance_id")).longValue();
                if (view.allianceId > 0) {
                    allianceIds.add(view.allianceId);
                }
                view.commnRankScore = score;
                view.commonRankIndex = rank;
                rank++;
                views.add(view);
            }

            Map<Long, RoyalAlliInfo> alliInfoMap = Maps.newHashMap();
            if (allianceIds.size() > 0) {
                List<RoyalAlliInfo> alliInfos = this.getReadDbTool().queryList("select * from royal_alli_info where id in ( "
                        + StringUtils.join(allianceIds, ",") + " );", RoyalAlliInfo.class, new Object[] {});
                for (RoyalAlliInfo info : alliInfos) {
                    alliInfoMap.put(info.getId(), info);
                }
            }
            for (ViewUserSimple view : views) {
                if (view.allianceId > 0) {
                    RoyalAlliInfo info = alliInfoMap.get(view.allianceId);
                    if (info != null) {
                        view.allianceFullName = info.getName();
                        view.allianceShortName = info.getShortName();
                    }
                }
            }
            maps.put(i, views);
        }
        return maps;
    }
    
    public RoyalWarAirdrop findRoyalWarAirdrop(long userId, long warId, int stage, int gid, int level,int idx) {
        List<RoyalWarAirdrop> list = this.getReadDbTool().queryList("select * from " + RoyalWarAirdrop.EntryTableName + " where user_id=" + userId + " and war_id=" + warId
        		+ " and stage=" + stage + " and gid=" + gid + " and level=" + level + " and idx=" + idx ,
        		RoyalWarAirdrop.class, new Object[] {});
        return list.isEmpty() ? null : list.get(0);
    }

}
