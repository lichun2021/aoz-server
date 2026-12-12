package com.camelgames.doomsdayserver.service.alliance;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceAIInviteLogInfo;
import com.camelgames.doomsdayserver.bean.UserDailyTaskLog;
import com.camelgames.doomsdayserver.bean.mail.AllianceAIInviteMail;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestAny.Request;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class AllianceAIInviteManager {
    public static AllianceAIInviteManager instance = new AllianceAIInviteManager();

    public void testAIInvite(Request request) {
        int alliaceCreateTime = Integer.parseInt(request.v3);
        int curMemberNum = Integer.parseInt(request.v9);//联盟当前人数
        int filterMemberNum = request.v4.intValue();// 预留位置
        int avgScore = request.v5.intValue();// 成员平均积分
        int lastLoginTime = request.v6.intValue();// 上次登录时间
        int cityLevel = request.v7.intValue();// 城堡等级
        int inviteNum = GlobalConf.instance.getAlliRecomFilterPlayerInviteNum();// 被邀请邮件数量
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        int now = 0;
        if(request.v8 != null && !"".equals(request.v8) && !"0".equals(request.v8)){
            try {
                now = (int) (sdf.parse(request.v8).getTime()/1000);
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        if(now == 0){
            now = Time.nowInt();
        }
        
        List<ReComAlliance> ret = queryAlliance(now,alliaceCreateTime, filterMemberNum, curMemberNum, avgScore);
        Map<Long, AllianceAIInviteLogInfo> logMaps = Maps.newHashMap();
        Map<Integer, List<ReComUser>> map = Maps.newHashMap();
        // 先匹配同一语种
        for (ReComAlliance alli : ret) {
            if (!map.containsKey(alli.language)) {
                List<ReComUser> list = queryUser(now,alli.language, lastLoginTime, cityLevel, inviteNum);
                map.put(alli.language, list);
            }
            AllianceAIInviteLogInfo logInfo = new AllianceAIInviteLogInfo();
            logInfo.setAllianceId(alli.id);
            logInfo.setPreMemberNum(alli.curMemberSize);
            logInfo.setPreScore(alli.active);
            logInfo.setInviteTime(Time.nowInt());
            logMaps.put(alli.id, logInfo);

            List<ReComUser> reComUsers = map.get(alli.language);
            Iterator<ReComUser> ite = reComUsers.iterator();
            while (ite.hasNext()) {
                ReComUser reComUser = ite.next();
                boolean b = Mails.sendAllianceAIInviteMail(reComUser.id, alli.id);
                if (b) {
                    logInfo.getLanguageInvites().add(reComUser.id);
                    ite.remove();
                    alli.remain -= 1;
                    if (alli.remain <= 0) {
                        break;
                    }
                }
            }
        }

        // 匹配不同语种、可能会关闭不同语种匹配
        boolean differentLanguage = true;
        if (differentLanguage) {
            for (ReComAlliance alli : ret) {
                if (alli.remain <= 0) {
                    continue;
                }
                alli.remain = (int) alli.remain * GlobalConf.instance.getAllianceRecomFilterRatio2() / 100;
                AllianceAIInviteLogInfo logInfo = logMaps.get(alli.id);
                loop: for (Entry<Integer, List<ReComUser>> entry : map.entrySet()) {
                    List<ReComUser> values = entry.getValue();
                    if (values.isEmpty()) {
                        continue;
                    }
                    Iterator<ReComUser> ite = values.iterator();
                    while (ite.hasNext()) {
                        ReComUser reComUser = ite.next();
                        boolean b = Mails.sendAllianceAIInviteMail(reComUser.id, alli.id);
                        if (b) {
                            if (logInfo != null) {
                                logInfo.getOtherInvites().add(reComUser.id);
                            }
                            ite.remove();
                            alli.remain -= 1;
                            if (alli.remain <= 0) {
                                break loop;
                            }
                        }
                    }
                }
            }
        }
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        int logNum = 0;
        for (AllianceAIInviteLogInfo logInfo : logMaps.values()) {
            if (logInfo.getLanguageInvites().isEmpty() && logInfo.getOtherInvites().isEmpty()) {
                continue;
            }
            logNum++;
            dbTool.save(logInfo);
        }
        LoggerService.debug("insert  AllianceAIInviteLogInfo logNum=" + logNum);
        int inviteTime = (int) (Time.nowInt() - 50 * Time.Hour / 1000);// 留两天的数据
        dbTool.executeUpdate("delete from " + AllianceAIInviteLogInfo.EntryTableName + " where invite_time<" + inviteTime, new Object[] {});

    }

    public List<String> queryUserString(int now,int language, int lastLoginTime, int cityLevel, int inviteNum) {
        List<ReComUser> list = queryUser(now,language, lastLoginTime, cityLevel, inviteNum);
        List<String> ret = Lists.newArrayList();
        StringBuffer buffer = new StringBuffer();
        buffer.append("userId,");
        buffer.append("战力值");
        ret.add(buffer.toString());
        for (ReComUser user : list) {
            buffer = new StringBuffer();
            buffer.append(user.id+",");
            buffer.append(user.score);
            ret.add(buffer.toString());
        }
        return ret;
    }

    public List<ReComUser> queryUser(int now,int language, int lastLoginTime, int cityLevel, int inviteNum) {
        lastLoginTime = now - lastLoginTime;
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        List<ReComUser> list = Lists.newArrayList();
        List<Map> resultMap = dbTool.getList(
                "select u.id as id, b.level as citylevel  from user_info u, user_building b where u.alliance_id=? and u.language=? and u.last_sync_time>=? and u.id=b.user_id and b.gid=? and b.level>=? ",
                new Object[] { 0, language, lastLoginTime, GlobalType.cityMajorCity.id(), cityLevel });
        for (Map row : resultMap) {
            long id = ((Number) row.get("id")).longValue();
            try {
                int num = dbTool.getJdbcTemplate().queryForInt("select count(1) from " + AllianceAIInviteMail.EntryTableName + " where receiver=" + id);
                if (num >= inviteNum)
                    continue;
            } catch (Exception exp) {

            }
            String sql_power = "select sum(troop + building + academy_tech + defence + equip + pure + pet + badge + hero + zombie_gene) from user_power_stat " +
                    "where user_id = " + id + ";";
            int score = dbTool.getJdbcTemplate().queryForInt(sql_power);
            ReComUser comUser = new ReComUser(id, score);
            list.add(comUser);
        }
        Collections.sort(list, new Comparator<ReComUser>() {
            @Override
            public int compare(ReComUser o1, ReComUser o2) {
                if (o1.score == o2.score) {
                    if (o1.id == o2.id)
                        return 0;
                    return o1.id > o2.id ? 1 : -1;
                }
                return o1.score > o2.score ? -1 : 1;
            }
        });
        return list;
    }

    public List<String> queryAllianceString(int now,int alliaceCreateTime, int filterMemberNum, int curMemberNum, int avgScore) {
        List<ReComAlliance> list = queryAlliance(now,alliaceCreateTime, filterMemberNum, curMemberNum, avgScore);
        List<String> ret = Lists.newArrayList();
        StringBuffer buffer = new StringBuffer();
        buffer.append("联盟Id,");
        buffer.append("语种,");
        buffer.append("排行榜积分,");
        buffer.append("平均日活跃,");
        buffer.append("剩余位置,");
        buffer.append("当前人数");
        ret.add(buffer.toString());
        for (ReComAlliance alli : list) {
            buffer = new StringBuffer();
            buffer.append(alli.id+",");
            buffer.append(alli.language+",");
            buffer.append(alli.score+",");
            buffer.append(alli.active/alli.curMemberSize+",");
            buffer.append(alli.remain+",");
            buffer.append(alli.curMemberSize);
            ret.add(buffer.toString());
        }
        return ret;
    }

    public List<ReComAlliance> queryAlliance(int now,int alliaceCreateTime, int filterMemberNum, int curMemberNum, int avgScore) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        int createTime = now - alliaceCreateTime;
        long refreshUserDailyTime = Time.startOfDay(now*1000);
        List<ReComAlliance> ret = Lists.newArrayList();
        String sql = "select id,language from alliance where create_time < " + createTime + " and need_verify = 0;";
        List<Map> allianceResultMap = dbTool.getList(sql, new Object[] {});
        for (Map row : allianceResultMap) {
            long id = ((Number) row.get("id")).longValue();
            int language = ((Number) row.get("language")).intValue();

            List<Long> memberIds = Lists.newArrayList();
            String sql_m = "select user_id from alliance_member where alliance_id = " + id + ";";
            List<Map> memberResultMap = dbTool.getList(sql_m, new Object[] {});
            for (Map memberRow : memberResultMap) {
                long userId = ((Number) memberRow.get("user_id")).longValue();
                memberIds.add(userId);
            }
            if (memberIds.size() < curMemberNum) {
                continue;
            }
            int max = AllianceService.instance.getAllianceMemberMaxCount(id);
            int remain = max - memberIds.size() - filterMemberNum;
            if (remain <= 0) {
                continue;
            }
            int active = 0;
            for (long memberId : memberIds) {
                int sum = dbTool.getJdbcTemplate().queryForInt("select sum(score) from " + UserDailyTaskLog.EntryTableName + " where user_id=" + memberId
                        + " and refresh_time>" + refreshUserDailyTime);
                active += sum;
            }
            if (active / memberIds.size() < avgScore) {
                continue;
            }
            long score = RankingManager.instance.get(RankInfoType.AlliancePower).getScore(id);
            remain = (int) remain * GlobalConf.instance.getAllianceRecomFilterRatio1() / 100;
            ReComAlliance reComAlliance = new ReComAlliance(id, active, memberIds.size(), score, language, remain);
            ret.add(reComAlliance);
        }
        Collections.sort(ret, new Comparator<ReComAlliance>() {
            @Override
            public int compare(ReComAlliance o1, ReComAlliance o2) {
                if (o1.score == o2.score) {
                    return 0;
                }
                return o1.score > o2.score ? -1 : 1;
            }
        });
        return ret;
    }

    class ReComAlliance {
        long id;
        int active;
        int curMemberSize;
        long score;
        int language;
        int remain;

        public ReComAlliance(long id, int active, int curMemberSize, long score, int language, int remain) {
            super();
            this.id = id;
            this.active = active;
            this.curMemberSize = curMemberSize;
            this.score = score;
            this.language = language;
            this.remain = remain;
        }

    }

    class ReComUser {
        long id;
        int score;

        public ReComUser(long id, int score) {
            super();
            this.id = id;
            this.score = score;
        }
    }
}
