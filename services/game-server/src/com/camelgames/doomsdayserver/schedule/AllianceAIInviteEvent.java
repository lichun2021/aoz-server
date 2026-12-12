package com.camelgames.doomsdayserver.schedule;

import java.util.Calendar;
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
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class AllianceAIInviteEvent extends ScheduleEvent {
    public AllianceAIInviteEvent() {
        super(0);
    }

    /**
     * 以111服数据为准
     * 多次测试，结果相对最为准确
     * 耗时6000---9000 ms
     */
    @Override
    public void exec() {
        if(!SystemConfigService.instance.isAllianceAIInviteOpen()){
            return;
        }
        long now = Time.nowLong();
        LoggerService.debug("check  allianceaiinviteevent start:"+now);
        try {
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
            int createTime = Time.nowInt() - GlobalConf.instance.getAlliRecomFilterCreateTime();
            //int createTime = Time.nowInt() - 259200;//for test
            Calendar calendar = Calendar.getInstance();
            calendar.set(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH),0, 0, 59);
            long refreshUserDailyTime = calendar.getTime().getTime() - 10*Time.Minute;
            //long refreshUserDailyTime = calendar.getTime().getTime() - 4320*Time.Minute;//for test
            List<ReComAlliance> ret = Lists.newArrayList();
            String sql = "select id,language from alliance where create_time < " + createTime + " and need_verify = 0;";
            List<Map> allianceResultMap = dbTool.getList(sql, new Object[] {});
            for (Map row : allianceResultMap) {
                long id = ((Number) row.get("id")).longValue();
                int language = ((Number) row.get("language")).intValue();
                
                List<Long> memberIds = Lists.newArrayList();
                String sql_m = "select user_id from alliance_member where alliance_id = " + id +";";
                List<Map> memberResultMap = dbTool.getList(sql_m, new Object[] {});
                for (Map memberRow : memberResultMap) {
                    long userId = ((Number) memberRow.get("user_id")).longValue();
                    memberIds.add(userId);
                }
                if(memberIds.size() < GlobalConf.instance.getAlliRecomFilterExistingMemberNum()){
                    continue;
                }
                int max = AllianceService.instance.getAllianceMemberMaxCount(id);
                int remain = max - memberIds.size() - GlobalConf.instance.getAlliRecomFilterMemberNum();
                if(remain <= 0){
                    continue;
                }
                int active = 0;
                for(long memberId:memberIds){
                    //active += UserDailyTaskService.instance.getDailyScore(memberId);
                    int sum = dbTool.getJdbcTemplate().queryForInt("select sum(score) from " + UserDailyTaskLog.EntryTableName + " where user_id=" + memberId +" and refresh_time>" +refreshUserDailyTime);
                    active += sum;
                }
                if(active/memberIds.size() < GlobalConf.instance.getAlliRecomFilterPlayerDailytaskScore()){
                    continue;
                }
                long score = RankingManager.instance.get(RankInfoType.AlliancePower).getScore(id);
                remain = (int) remain*GlobalConf.instance.getAllianceRecomFilterRatio1()/100;
                ReComAlliance reComAlliance = new ReComAlliance(id,active,memberIds.size(), score, language, remain);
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
            
            Map<Long,AllianceAIInviteLogInfo> logMaps = Maps.newHashMap();
            
            int lastLoginTime = Time.nowInt() - GlobalConf.instance.getAlliRecomFilterPlayerLoginTime();
            //int lastLoginTime = Time.nowInt() - 259200;//3天 for test
            Map<Integer,List<ReComUser>> map = Maps.newHashMap();
            //先匹配同一语种
            for(ReComAlliance alli:ret){
                if(!map.containsKey(alli.language)){
                    List<ReComUser> list = Lists.newArrayList();
                    List<Map> resultMap = dbTool.getList(
                            "select u.id as id, b.level as citylevel  from user_info u, user_building b where u.alliance_id=? and u.language=? and u.last_sync_time>=? and u.id=b.user_id and b.gid=? and b.level>=? ",
                            new Object[] { 0,alli.language,lastLoginTime,GlobalType.cityMajorCity.id(), GlobalConf.instance.getAlliRecomFilterPlayerCityLevel() });
                    for (Map row : resultMap) {
                        long id = ((Number) row.get("id")).longValue();
                        try {
                            int num = dbTool.getJdbcTemplate().queryForInt("select count(1) from " + AllianceAIInviteMail.EntryTableName + " where receiver=" + id);
                            if (num >= GlobalConf.instance.getAlliRecomFilterPlayerInviteNum())
                                continue;
                        } catch (Exception exp) {

                        }
                        String sql_power = "select sum(troop + building + academy_tech + defence + equip + pure + pet + badge + hero+zombie_gene) from " +
                                "user_power_stat where user_id = " + id + ";";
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
                    map.put(alli.language, list);
                }
                AllianceAIInviteLogInfo logInfo = new AllianceAIInviteLogInfo();
                logInfo.setAllianceId(alli.id);
                logInfo.setPreMemberNum(alli.curMemberSize);
                logInfo.setPreScore(alli.active);
                logInfo.setInviteTime(Time.nowInt());
                logMaps.put(alli.id,logInfo);
                
                List<ReComUser> reComUsers = map.get(alli.language);
                Iterator<ReComUser> ite = reComUsers.iterator();
                while(ite.hasNext()){
                    ReComUser reComUser = ite.next();
                    boolean b = Mails.sendAllianceAIInviteMail(reComUser.id, alli.id);
                    if(b){
                        logInfo.getLanguageInvites().add(reComUser.id);
                        ite.remove();
                        alli.remain -= 1;
                        if(alli.remain <= 0){
                            break;
                        }
                    }
                }
            }
            //匹配不同语种、可能会关闭不同语种匹配
            boolean differentLanguage = true;
            if(differentLanguage){
                for(ReComAlliance alli:ret){
                    if(alli.remain <= 0){
                        continue;
                    }
                    alli.remain = (int) alli.remain*GlobalConf.instance.getAllianceRecomFilterRatio2()/100;
                    AllianceAIInviteLogInfo logInfo = logMaps.get(alli.id);
                    loop:for(Entry<Integer, List<ReComUser>> entry:map.entrySet()){
                        List<ReComUser> values = entry.getValue();
                        if(values.isEmpty()){
                            continue;
                        }
                        Iterator<ReComUser> ite = values.iterator();
                        while(ite.hasNext()){
                            ReComUser reComUser = ite.next();
                            boolean b = Mails.sendAllianceAIInviteMail(reComUser.id, alli.id);
                            if(b){
                                if(logInfo != null){
                                    logInfo.getOtherInvites().add(reComUser.id);
                                }
                                ite.remove();
                                alli.remain -= 1;
                                if(alli.remain <= 0){
                                    break loop;
                                }
                            }
                        }
                    }
                }
            }
            int logNum = 0;
            for(AllianceAIInviteLogInfo logInfo:logMaps.values()){
                if(logInfo.getLanguageInvites().isEmpty() && logInfo.getOtherInvites().isEmpty()){
                    continue;
                }
                logNum++;
                dbTool.save(logInfo);
            }
            LoggerService.debug("insert  AllianceAIInviteLogInfo logNum="+logNum);
            int inviteTime = Time.nowInt() - 725 * ((int)(Time.Hour/1000)) ;//留一个月的数据
            //int inviteTime = Time.nowInt() - 50*60;//for test
            dbTool.executeUpdate("delete from " + AllianceAIInviteLogInfo.EntryTableName + " where invite_time<" + inviteTime, new Object[] {});
        } catch (Exception e) {
            LoggerService.error("check AllianceAIInviteEvent error!", e);
        }
        LoggerService.debug("check  allianceaiinviteevent end:"+Time.nowLong());
        LoggerService.debug("check  allianceaiinviteevent cost total time="+ (Time.nowLong()-now));
    }

    @Override
    public String getId() {
        return String.format("%s", this.getClass().getName());
    }
    
    class ReComAlliance{
        long id;
        int active;
        int curMemberSize;
        long score;
        int language;
        int remain;
        
        public ReComAlliance(long id,int active,int curMemberSize,long score, int language, int remain) {
            super();
            this.id = id;
            this.active = active;
            this.curMemberSize = curMemberSize;
            this.score = score;
            this.language = language;
            this.remain = remain;
        }
        
    }
    
    class ReComUser{
        long id;
        int score;
        public ReComUser(long id, int score) {
            super();
            this.id = id;
            this.score = score;
        }
    }
}
