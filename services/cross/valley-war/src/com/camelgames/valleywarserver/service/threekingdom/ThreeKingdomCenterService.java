package com.camelgames.valleywarserver.service.threekingdom;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ThreeKingdomActAlliGrade;
import com.camelgames.doomsdayserver.GameEnums.ThreeKingdomMailType;
import com.camelgames.doomsdayserver.GameEnums.ThreeKingdomStatus;
import com.camelgames.doomsdayserver.GameEnums.ThreeKingdomWarlog;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.activity.common.threekingdom.ThreeKingdomActivityConf;
import com.camelgames.doomsdayserver.bean.mail.PvpMail;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.threekingdom.TKDiceBuffConf;
import com.camelgames.doomsdayserver.configs.threekingdom.TKGVGConfManager;
import com.camelgames.doomsdayserver.configs.threekingdom.TKItemConf;
import com.camelgames.doomsdayserver.configs.threekingdom.TKKillPointsConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.threekingdom.RPCTKWarAttack;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendAlliInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendUserInfo;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAct;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomActServer;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAlliInfo;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomBaseDestroyLog;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomBattleLog;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomBattleReport;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomBreakLog;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomDefendFormation;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomFinalRankData;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomFormationLog;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomGrade;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomInspire;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomItemTakeEffect;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomLuckyDice;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomPrepareNode;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomRetreatItem;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomSpyInfo;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomUserActScore;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomUserInfo;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWar;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarAdjust;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarNode;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarRealm;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarUser;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKSpy;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.camelgames.valleywarserver.GameStorageManager;
import com.camelgames.valleywarserver.service.LoggerService;
import com.camelgames.valleywarserver.service.ValleywarSystemConfigService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.stream.Collectors;

public class ThreeKingdomCenterService {

    public static ThreeKingdomCenterService instance;

    protected GameStorageManager storageManager;
    JdbcDBTool dbTool;
    private Map<Long, ThreeKingdomActivityConf> confMap = Maps.newConcurrentMap();

    public ThreeKingdomCenterService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public ThreeKingdomAct finCurAct(long activityId) {
        ThreeKingdomAct act = this.storageManager.get(ThreeKingdomAct.class, activityId);
        return act;
    }

    public void create(ThreeKingdomAct act) {
        this.storageManager.create(act);
    }

    public void update(ThreeKingdomAct act) {
        this.storageManager.update(act);
    }

    public void create(ThreeKingdomWarRealm warRealm) {
        this.storageManager.create(warRealm);
    }

    public void update(ThreeKingdomWarRealm warRealm) {
        this.storageManager.update(warRealm);
    }

    public void create(ThreeKingdomGrade threeKingdomGrade) {
        this.storageManager.create(threeKingdomGrade);
    }

    public void update(ThreeKingdomGrade threeKingdomGrade) {
        this.storageManager.update(threeKingdomGrade);
    }

    public void create(ThreeKingdomWar war) {
        this.storageManager.create(war);
    }

    public void update(ThreeKingdomWar war) {
        this.storageManager.update(war);
    }

    public void create(ThreeKingdomFormationLog log) {
        this.storageManager.create(log);
    }

    public void create(ThreeKingdomWarNode node) {
        this.storageManager.create(node);
    }

    public void updateWarNode(ThreeKingdomWarNode node) {
        this.storageManager.update(node);
    }

    public void create(ThreeKingdomRetreatItem item) {
        this.storageManager.create(item);
    }

    public void createDice(ThreeKingdomLuckyDice dice) {
        this.storageManager.create(dice);
    }

    public void updateDice(ThreeKingdomLuckyDice dice) {
        this.storageManager.update(dice);
    }

    public ThreeKingdomBattleReport findById(long id) {
        return storageManager.get(ThreeKingdomBattleReport.class, id);
    }
    
    public void createWarAdjust(ThreeKingdomWarAdjust warAdjust) {
        this.storageManager.create(warAdjust);
    }

    public ThreeKingdomActServer findThreeKingdomActServer(long activityId, int serverId) {
        List<ThreeKingdomActServer> list = this.storageManager.query(ThreeKingdomActServer.class, activityId);
        for (ThreeKingdomActServer l : list) {
            if (l.getServerId() == serverId) {
                return l;
            }
        }
        return null;
    }

    public void createBaseDestroyLog(ThreeKingdomBaseDestroyLog log) {
        this.storageManager.create(log);
    }

    public List<ThreeKingdomBaseDestroyLog> findbasBaseDestroyLogs(long warId) {
        String sql = "select * from " + ThreeKingdomBaseDestroyLog.EntryTableName
                + " where war_id = ? ;";
        List<ThreeKingdomBaseDestroyLog> resultMap = dbTool.queryList(sql, ThreeKingdomBaseDestroyLog.class,
                new Object[]{warId});
        return resultMap;
    }

    public void createThreeKindomAct(ThreeKingdomActivityConf actConf, List<Integer> serverIds) {
        ThreeKingdomAct act = this.finCurAct(actConf.getId());
        if (act == null) {
            act = new ThreeKingdomAct();
            act.setActId(actConf.getId());
            act.setPreviewTime(actConf.getBase().getBeginTime() * Time.Second);
            act.setStartTime(actConf.getBase().getBeginTime() * Time.Second + actConf.getShowHours());
            List<Long> groupStageDays = Lists.newArrayList();
            long time = act.getStartTime();
            for (int i = 0; i <= actConf.getGroupStageTurns(); i++) {
                groupStageDays.add(time);
                time += actConf.getGroupHours();
            }
            act.setGroupStageDays(groupStageDays);
            List<Long> finalStageDays = Lists.newArrayList();
            for (int i = 0; i < 6; i++) {
                finalStageDays.add(time);
                time += actConf.getFinalsHours();
            }
            act.setFinalStageDays(finalStageDays);
            act.setEndTime(time);
            act.setEndviewTime(act.getEndTime() + actConf.getResultHours());
            this.storageManager.create(act);
        }
        for (int serverId : serverIds) {
            ThreeKingdomActServer svr = this.findThreeKingdomActServer(act.getActId(), serverId);
            if (svr == null) {
                svr = new ThreeKingdomActServer();
                svr.setActId(act.getActId());
                svr.setServerId(serverId);
                this.storageManager.create(svr);
            }
        }
    }

    public void fillConfMap(ThreeKingdomActivityConf conf) {
        if (!confMap.containsKey(conf.getId())) {
            confMap.put(conf.getId(), conf);
        }
    }

    public Map<Long, ThreeKingdomActivityConf> getConfList() {
        return confMap;
    }

    public ThreeKingdomActivityConf getConf(long actId) {
        return confMap.get(actId);
    }

    public boolean processGenGrade(ThreeKingdomActivityConf actConf) {
        LoggerService.debug("Three kingdom center server gen grade begin, time:{}", LocalDateTime.now());

        List<ThreeKingdomActServer> actServerList = getThreeKingdomActServerList(actConf);
        List<ThreeKingdomActServer> unSynAllianceServerList = actServerList.stream().filter(a -> a.getInitTime() == 0).collect(Collectors.toList());
        if (unSynAllianceServerList.size() > 0) {
            LoggerService.debug("three kingdom center server have {} server no prepare alliance info.",actConf.getId());
            return false;
        }
        for (Integer serverGroupId : actConf.getServerGroupMap().keySet()) {
            List<Integer> curGroupSidList = actConf.getServerGroupMap().get(serverGroupId);
            LoggerService.debug("serverGroupId:{}, curGroupSidList AAAA:{}, actConf.getServerMap():{}",serverGroupId,curGroupSidList, actConf.getServerMap());
            List<ThreeKingdomAlliInfo> otherAlliInfoList = Lists.newArrayList();
            int remainNeedAddAlliNum = actConf.getAlliSize() - actConf.getTop60() * curGroupSidList.size();
            curGroupSidList.forEach(sid -> {
                List<ThreeKingdomAlliInfo> alliInfoList = getKingdomAlliInfoList(sid, actConf.getTop60() + remainNeedAddAlliNum);
                for (int i = 0; i < actConf.getTop60(); i++) {
                    ThreeKingdomAlliInfo a = alliInfoList.get(i);
                    genAlliGrade(actConf, a);
                }
                otherAlliInfoList.addAll(alliInfoList.subList(actConf.getTop60(), alliInfoList.size()));
            });
            // 数组填充60个到本分组,剩余全部放入结余备用

            if (curGroupSidList == null || curGroupSidList.size() == 0) {
                throw new IllegalArgumentException("Gen grade config error");
            }

            otherAlliInfoList.stream()
                    .sorted(Comparator.comparingLong(ThreeKingdomAlliInfo::getPower).reversed())
                    .limit(remainNeedAddAlliNum)
                    .forEach(alliInfo -> {
                        genAlliGrade(actConf, alliInfo);
                    });
            // 此时凑齐81个生生ThreeKingdomGrade
        }

        LoggerService.debug("Three kingdom center server gen grade completed, time:{}", LocalDateTime.now());
        return true;
    }

    private List<ThreeKingdomActServer> getThreeKingdomActServerList(ThreeKingdomActivityConf actConf) {
        String actServerSql = "select * from " + ThreeKingdomActServer.EntryTableName + " where act_id = ?";
        List<ThreeKingdomActServer> actServerList = dbTool.queryList(actServerSql, ThreeKingdomActServer.class,
                new Object[]{actConf.getId()});
        return actServerList;
    }

    public ThreeKingdomGrade findGradeByAllianceId(long actId, long allianceId) {
        String actGradeSql = "select * from " + ThreeKingdomGrade.EntryTableName + " where act_id = ? and alli_id = ?";
        List<ThreeKingdomGrade> actGradeList = dbTool.queryList(actGradeSql, ThreeKingdomGrade.class,
                new Object[]{actId, allianceId});
        return actGradeList.size() > 0 ? actGradeList.get(0) : null;

    }

    public boolean processGenGradeGroup(ThreeKingdomActivityConf actConf, ThreeKingdomAct act) {
        LoggerService.debug("Three kingdom center server gen grade begin, time:{}", LocalDateTime.now());
        RandomElementFactory<Integer> fac = ThreeKingdomActCenterManager.instance.getBattleSvrFac();

        for (Integer serverGroupId : actConf.getServerGroupMap().keySet()) {
            // 81每个分组的81个grade数据
            List<ThreeKingdomAlliInfo> curGroupAlliInfoList = getThreeKingdomAlliInfoListByActIdSgId(actConf.getId(), serverGroupId);

            if (curGroupAlliInfoList.size() < actConf.getAlliSize()) {
                LoggerService.debug("Three kingdom auto group alliance grade size is not enough.actId={}", actConf.getId());
                throw new RuntimeException("Three kingdom alliance number error");
            }

            // 更新分组随机
            Map<Integer, List<ThreeKingdomAlliInfo>> resultGradeMap = groupAllianceGradeGroup(actConf, curGroupAlliInfoList);
            // 针对当前所有分组创建对应的war和warRealm
            genThreeKingdomWarAndRealm(resultGradeMap, actConf, act, fac);
        }
        LoggerService.debug("Three kingdom center server gen grade completed, time:{}", LocalDateTime.now());
        return true;
    }

    private boolean genThreeKingdomWarAndRealm(Map<Integer, List<ThreeKingdomAlliInfo>> resultGradeMap, ThreeKingdomActivityConf actConf, ThreeKingdomAct act, RandomElementFactory<Integer> fac) {
        // 遍历所有分组生成对应的war:
        for (Map.Entry<Integer, List<ThreeKingdomAlliInfo>> e : resultGradeMap.entrySet()) {
            int groupId = e.getKey();
            // 9个按战力排好序的联盟数据
            List<ThreeKingdomAlliInfo> alliList = e.getValue();
            // 产生war和warRealm,按照每组战力排行,依照配置生成
            alliList = alliList.stream().sorted(Comparator.comparingLong(ThreeKingdomAlliInfo::getPower).reversed()).collect(Collectors.toList());
            genEachGroupWar(groupId, alliList, actConf, act, fac);
            alliList.forEach(a -> {
                ThreeKingdomNodeManager.instance.initPrepareNodes(actConf, a.getId());
                ThreeKingdomCenterService.instance.initInspire(act, a.getId());
            });
        }
        return true;
    }

    /**
     * 同组的9个联盟进行创建war
     */
    public void genEachGroupWar(int groupId, List<ThreeKingdomAlliInfo> alliList, ThreeKingdomActivityConf actConf,
                                ThreeKingdomAct act, RandomElementFactory<Integer> fac) {
        Map<Integer, ThreeKingdomActivityConf.PreGroup> preGroupMap = actConf.getPreGroupMap();
        // 4条数据,每条含有3组,每组产生1场war3个realm
        for (int i = 1; i <= preGroupMap.size(); i++) {// 4天
            List<Integer> count = preGroupMap.get(i).getPre();// 第1天,2,3,4
            if (i <= act.getGroupStageDays().size()) {
                // 提取分组信息,生成realm
                for (int j = 0; j < count.size(); j = j + 3) {
                    // 获取第2天开始的每一天战斗起始时间,天数用来取,取开始时间为第二天,3,4,5开始天数
                    long startTime = act.getGroupStageDays().get(i);
                    ThreeKingdomCenterService.instance.createThreeKingdomWar(actConf, startTime,
                            startTime + actConf.getGroupHours(), count.subList(j, j + 3), alliList, groupId, fac);
                }
            }
        }
    }

    public Map<Integer, List<ThreeKingdomAlliInfo>> groupAllianceGradeGroup(ThreeKingdomActivityConf actConf,
                                                                            List<ThreeKingdomAlliInfo> allianceList) {
        Map<Integer, List<ThreeKingdomAlliInfo>> resultGradeMap = Maps.newHashMap();
        if (allianceList.size() == actConf.getAlliSize()) { // 小组赛分组
            int size = allianceList.size();
            Map<Integer, List<ThreeKingdomAlliInfo>> groupAlliListGroupMap = Maps.newHashMap();
            // 存储到map中9个分组中,每组9个顺序下来的alliInfo
            for (int i = 0; i < size; i += actConf.getGroupSize()) {
                List<ThreeKingdomAlliInfo> a = allianceList.subList(i, i + actConf.getGroupSize());
                groupAlliListGroupMap.put(1 + i / actConf.getGroupSize(), a);
            }

            // 针对每个分组设置不同的groupId
            for (Map.Entry<Integer, List<ThreeKingdomAlliInfo>> entry : groupAlliListGroupMap.entrySet()) {
                List<ThreeKingdomAlliInfo> eachLevelAlliaList = entry.getValue();

                // 乱序,随机
                Collections.shuffle(eachLevelAlliaList);

                int eachLevelSize = eachLevelAlliaList.size();
                for (int j = 1; j <= eachLevelSize; j++) {
                    saveOneAlliGradeGroup(eachLevelAlliaList, j, resultGradeMap, actConf);
                }
            }
        }

        return resultGradeMap;
    }

    private void saveOneAlliGradeGroup(List<ThreeKingdomAlliInfo> eachLevelAlliaList, int j,
                                       Map<Integer, List<ThreeKingdomAlliInfo>> resultGradeMap, ThreeKingdomActivityConf actConf) {
        ThreeKingdomAlliInfo eachAlliInfo = eachLevelAlliaList.get(j - 1);
        ThreeKingdomGrade oneAlliGrade = this.findGradeByAllianceId(actConf.getId(), eachAlliInfo.getId());
        if (oneAlliGrade != null) {
            List<ThreeKingdomAlliInfo> resultGradeList = resultGradeMap.get(j);
            oneAlliGrade.setGroupId(j);
            if (resultGradeList == null) {
                resultGradeList = Lists.newArrayList();
                resultGradeList.add(eachAlliInfo);
            } else {
                resultGradeList.add(eachAlliInfo);
            }

            resultGradeMap.put(j, resultGradeList);
            this.update(oneAlliGrade);
        }
    }

    private List<ThreeKingdomAlliInfo> getThreeKingdomAlliInfoListByActIdSgId(long actId, Integer serverGroupId) {
        String alliInfoSql = "select a.* from three_kingdom_grade g, three_kingdom_alli_info a where g.alli_id = a.id and  g.act_id=? and g.alli_group=? order by a.power desc ";
        List<ThreeKingdomAlliInfo> curServerAlliInfoList = dbTool.queryList(alliInfoSql, ThreeKingdomAlliInfo.class,
                new Object[]{actId, serverGroupId});
        return curServerAlliInfoList;
    }

    private List<ThreeKingdomAlliInfo> getKingdomAlliInfoList(Integer serverGroupId, int size) {
        String alliInfoSql = "select * from " + ThreeKingdomAlliInfo.EntryTableName + " where server_id = ? and dismiss = 0 order by power desc limit ?";
        List<ThreeKingdomAlliInfo> curServerAlliInfoList = dbTool.queryList(alliInfoSql, ThreeKingdomAlliInfo.class,
                new Object[]{serverGroupId, size});
        return curServerAlliInfoList;
    }

    public List<Map> queryThreeKingdomGroupRankList(Long actId, int groupId, String startTimesArr, int serverGroup) {
        String sql = "select v.id, sum(m.atk_score) s, v.power, v.name, v.short_name, v.flag,v.member_count, v.custom_flag, v.custom_flag_effect,"
                + "v.server_id, v.`language`from " + ThreeKingdomWarRealm.EntryTableName + " m, "
                + ThreeKingdomAlliInfo.EntryTableName + " v where m.war_id in " + "(select id from "
                + ThreeKingdomWar.EntryTableName + " where group_id = " + groupId + " AND alli_group = " + serverGroup
                + " AND act_id = " + actId + " and start_time in(" + startTimesArr
                + ")) and m.att_alli_id = v.id group by att_alli_id" + " order by s desc,  power desc, id asc ";
        //LoggerService.debug("queryThreeKingdomGroupRankList sql:{}", sql);
        List<Map> resultMap = dbTool.getList(sql, new Object[]{});
        return resultMap;
    }

    public List<Map> queryFinalGradeRealmList(long actId, int serverGroupId, long startTime) {
        String sql = "select grade.*,realm.atk_score as atk_score, realm.atk_member_count as atk_member_count, realm.atk_lost_count as atk_lost_count from " + ThreeKingdomGrade.EntryTableName + " grade ,"
                + ThreeKingdomWarRealm.EntryTableName + " realm "
                + "WHERE grade.alli_id = realm.att_alli_id and grade.act_id = " + actId
                + " and realm.war_id in (select id from " + ThreeKingdomWar.EntryTableName + " where  act_id = " + actId
                + "  AND alli_group = " + serverGroupId + "  and start_time = " + startTime + ")";
        //LoggerService.debug("queryFinalGradeRealmList sql is :{}", sql);
        List<Map> gradeAndRealms = dbTool.getList(sql, new Object[]{});
        return gradeAndRealms;
    }

    public List<ThreeKingdomWarRealm> queryWarRealmList(long warId) {
        String sql = "select * from " + ThreeKingdomWarRealm.EntryTableName
                + " where war_id = ? order by atk_score desc, att_alli_id asc;";
        List<ThreeKingdomWarRealm> resultMap = dbTool.queryList(sql, ThreeKingdomWarRealm.class,
                new Object[]{warId});
        return resultMap;
    }

    public List<ThreeKingdomGrade> queryThreeKingdomFinalGradeList(long actId, int serverGroup) {
        String sql = "select * from " + ThreeKingdomGrade.EntryTableName
                + " where act_id = ? and alli_group = ? and final_group_id > 0;";
        List<ThreeKingdomGrade> resultMap = dbTool.queryList(sql, ThreeKingdomGrade.class,
                new Object[]{actId, serverGroup});
        return resultMap;
    }

    private void genAlliGrade(ThreeKingdomActivityConf actConf, ThreeKingdomAlliInfo alliInfo) {
        ThreeKingdomGrade grade = new ThreeKingdomGrade();
        grade.setAllianceId(alliInfo.getId());
        grade.setActId(actConf.getId());
        grade.setGrade(GameEnums.ThreeKingdomActAlliGrade.Group.id());
        grade.setAlliGroup(actConf.getServerMap().get(alliInfo.getServerId()));
        grade.setServerId(alliInfo.getServerId());
        ThreeKingdomCenterService.instance.create(grade);

    }

    public ThreeKingdomAct findThreeKingdomAct(long activityId) {
        ThreeKingdomAct act = this.storageManager.get(ThreeKingdomAct.class, activityId);
        return act;
    }

    public void createThreeKingdomWar(ThreeKingdomActivityConf actConf, long startTime, long endTime,
                                      List<Integer> eachGroupAlliGroupList, List<ThreeKingdomAlliInfo> eachGroupAlliInfoList, int group,
                                      RandomElementFactory<Integer> fac) {
        ThreeKingdomWar war = new ThreeKingdomWar();
        war.setStartTime(startTime);
        war.setEndTime(endTime);
        war.setActId(actConf.getId());
        war.setBattleServerId(fac.get());
        war.setGroupId(group);
        ThreeKingdomAlliInfo info = eachGroupAlliInfoList.get(0);
        war.setAlliGroup(actConf.getServerMap().get(info.getServerId()));
        this.create(war);
        for (int index = 0; index < eachGroupAlliGroupList.size(); index++) {
            ThreeKingdomWarRealm realm = new ThreeKingdomWarRealm();
            realm.setWarId(war.getId());
            realm.setActId(actConf.getId());
            realm.setIdx(index);
            int powerIndex = eachGroupAlliGroupList.get(index) - 1;
            ThreeKingdomAlliInfo alliInfo = eachGroupAlliInfoList.get(powerIndex);
            realm.setAttAllianceId(alliInfo.getId());
            realm.setAtkMemberCount(0);

            this.create(realm);

        }
    }

    /**
     * 小组赛结束积分赛分组创建战斗
     *
     * @param actConf
     * @param act
     * @return
     */
    public boolean processCalGruopWarAndGroupPointWar(ThreeKingdomActivityConf actConf, ThreeKingdomAct act) {
        RandomElementFactory<Integer> fac = ThreeKingdomActCenterManager.instance.getBattleSvrFac();
        for (Integer serverGroupId : actConf.getServerGroupMap().keySet()) {// 全部服务器分组
            chooseAlliGradeAndGenWars(actConf, act, fac, serverGroupId);
        }
        return true;
    }

    private void chooseAlliGradeAndGenWars(ThreeKingdomActivityConf actConf, ThreeKingdomAct act, RandomElementFactory<Integer> fac, Integer serverGroupId) {
        // List为这组的9个排名
        Map<Integer, List<ThreeKingdomGrade>> allMap = Maps.newConcurrentMap();
        for (int smallGroupId = 1; smallGroupId <= actConf.getGroupSize(); smallGroupId++) {// 每个分组中的小分组,每个小分组赛在9个联盟中产生
            List<Map> resultMap = ThreeKingdomCenterService.instance.queryThreeKingdomGroupRankList(act.getActId(), smallGroupId, GameUtility.convertListToString(act.getGroupStageDays()), serverGroupId);

            for (int i = 0; i < resultMap.size(); i++) {
                if (i > 2) {
                    break;
                }
                Map resultItem = resultMap.get(i);
                long alliId = ((Number) resultItem.get("id")).longValue();
                // 汇总前三的数据
                List<ThreeKingdomGrade> oneLevelGradeList = null;
                if (!allMap.containsKey(i)) {
                    oneLevelGradeList = Lists.newArrayList();
                } else {
                    oneLevelGradeList = allMap.get(i);
                }
                getOneGrade(actConf, oneLevelGradeList, alliId);

                allMap.put(i, oneLevelGradeList);

            }

        }

        genFirstPointWar(allMap.get(0), allMap.get(1), allMap.get(2), actConf, act, fac);


    }

    /**
     * 分组赛2/3分组生成war
     *
     * @param actConf
     * @param act
     * @param dayIdx
     * @return
     */
    public boolean processGroup2PointWar(ThreeKingdomActivityConf actConf, ThreeKingdomAct act, int dayIdx) {
        RandomElementFactory<Integer> fac = ThreeKingdomActCenterManager.instance.getBattleSvrFac();
        for (Integer serverGroupId : actConf.getServerGroupMap().keySet()) {// 全部服务器分组
            List<ThreeKingdomGrade> gradeList = ThreeKingdomCenterService.instance
                    .queryThreeKingdomFinalGradeList(act.getActId(), serverGroupId);
            Map<Integer, List<ThreeKingdomGrade>> allMap = gradeList.stream()
                    .collect(Collectors.groupingBy(ThreeKingdomGrade::getFinalScore));

            int finalGroupId = 0;
            for (Integer key : allMap.keySet()) {
                finalGroupId = genPointWarWherePointWarInProgress(allMap.get(key), actConf, act, fac, finalGroupId,
                        dayIdx);
            }
        }

        return true;
    }

    private void genFirstPointWar(List<ThreeKingdomGrade> firstLevels, List<ThreeKingdomGrade> secondLevels, List<ThreeKingdomGrade> thirdLevels,
                                 ThreeKingdomActivityConf actConf, ThreeKingdomAct act, RandomElementFactory fac){
        //long id, long allianceId, long actId, int grade, int groupId, int finalGroupId, int alliGroup, int serverId, int finalScore
        List<ThreeKingdomGrade> firstLeveList = firstLevels.stream().map(g->new ThreeKingdomGrade(g.getId(), g.getAllianceId(), g.getActId(), g.getGrade(), g.getGroupId(), g.getFinalGroupId(), g.getAlliGroup(), g.getServerId(), g.getFinalScore()))
                .collect(Collectors.toList());
        List<ThreeKingdomGrade> secondLevelList = secondLevels.stream().map(g->new ThreeKingdomGrade(g.getId(), g.getAllianceId(), g.getActId(), g.getGrade(), g.getGroupId(), g.getFinalGroupId(), g.getAlliGroup(), g.getServerId(), g.getFinalScore()))
                .collect(Collectors.toList());
        List<ThreeKingdomGrade> thirdLevelList = thirdLevels.stream().map(g->new ThreeKingdomGrade(g.getId(), g.getAllianceId(), g.getActId(), g.getGrade(), g.getGroupId(), g.getFinalGroupId(), g.getAlliGroup(), g.getServerId(), g.getFinalScore()))
                .collect(Collectors.toList());





        List<List<ThreeKingdomAlliInfo>> choosedAlliInfoLists = Lists.newArrayList();
        int chooseCnt = 5;
        myfor:for(int cnt =0;cnt<chooseCnt;cnt++) {

            Collections.shuffle(secondLevelList);
            Collections.shuffle(thirdLevelList);

            Iterator<ThreeKingdomGrade> it = firstLeveList.iterator();
            while (it.hasNext()) {
                List<ThreeKingdomAlliInfo> choosedAlliInfos = Lists.newArrayList();
                ThreeKingdomGrade firstGrade = it.next();
                ThreeKingdomAlliInfo firstAlli = findAlli(firstGrade.getAllianceId());

                choosedAlliInfos.add(firstAlli);

                List<ThreeKingdomGrade> otherSecondsList = getUnSameGroupGrades(secondLevelList, firstGrade.getGroupId());
                List<ThreeKingdomGrade> remainSecondsList = getSameGroupGrades(secondLevelList, firstGrade.getGroupId());
                List<ThreeKingdomGrade> otherThirdList = getUnSameGroupGrades(thirdLevelList, firstGrade.getGroupId());
                List<ThreeKingdomGrade> remainThirdList = getSameGroupGrades(thirdLevelList, firstGrade.getGroupId());


                

                if (firstLeveList.size() == 1 ) {
                    if(secondLevelList.size()>0 && thirdLevelList.size()>0 && cnt < chooseCnt-1) {
                        chooseAndRemove(it, firstAlli, otherSecondsList, otherThirdList, choosedAlliInfos);
                        LoggerService.debug("YYYYYYYYYYYTk gen point count:{}", cnt);
                        choosedAlliInfoLists.add(choosedAlliInfos);
                        break myfor;
                    }else if(cnt == chooseCnt - 1){
                        otherSecondsList.addAll(remainSecondsList);
                        otherThirdList.addAll(remainThirdList);

                        chooseAndRemove(it, firstAlli, otherSecondsList, otherThirdList, choosedAlliInfos);
                        LoggerService.debug("XXXXXXXXXXXTk gen point count:{}", cnt);
                        choosedAlliInfoLists.add(choosedAlliInfos);
                        break myfor;
                    }else{
                        secondLevelList = secondLevels.stream().map(g->new ThreeKingdomGrade(g.getId(), g.getAllianceId(), g.getActId(), g.getGrade(), g.getGroupId(), g.getFinalGroupId(), g.getAlliGroup(), g.getServerId(), g.getFinalScore()))
                                .collect(Collectors.toList());
                        thirdLevelList = thirdLevels.stream().map(g->new ThreeKingdomGrade(g.getId(), g.getAllianceId(), g.getActId(), g.getGrade(), g.getGroupId(), g.getFinalGroupId(), g.getAlliGroup(), g.getServerId(), g.getFinalScore()))
                                .collect(Collectors.toList());
                        firstLeveList = firstLevels.stream().map(g->new ThreeKingdomGrade(g.getId(), g.getAllianceId(), g.getActId(), g.getGrade(), g.getGroupId(), g.getFinalGroupId(), g.getAlliGroup(), g.getServerId(), g.getFinalScore()))
                                .collect(Collectors.toList());
                        choosedAlliInfoLists.clear();
                        choosedAlliInfos.clear();
                    }
                } else {
                    chooseAndRemove(it, firstAlli, otherSecondsList, otherThirdList, choosedAlliInfos);
                    secondLevelList = otherSecondsList;
                    secondLevelList.addAll(remainSecondsList);
                    thirdLevelList = otherThirdList;
                    thirdLevelList.addAll(remainThirdList);
                }

                if(choosedAlliInfos.size()>0){
                    choosedAlliInfoLists.add(choosedAlliInfos);
                }
            }
        }
        for (int i = 0; i < choosedAlliInfoLists.size(); i++) {
            createTkPointWar(actConf, act.getFinalStageDays().get(1), act.getFinalStageDays().get(1) + actConf.getFinalsHours(), choosedAlliInfoLists.get(i), i+1, fac);
        }
        
    }

    private void chooseAndRemove(Iterator<ThreeKingdomGrade> it, ThreeKingdomAlliInfo firstAlli, List<ThreeKingdomGrade> otherSecondsList, List<ThreeKingdomGrade> otherThirdList, List<ThreeKingdomAlliInfo> choosedAllis) {
        ThreeKingdomGrade otherSecondGrade = otherSecondsList.get(0);
        ThreeKingdomAlliInfo otherSecondAlli = findAlli(otherSecondGrade.getAllianceId());
        choosedAllis.add(otherSecondAlli);

        ThreeKingdomGrade otherThirdGrade = otherThirdList.get(0);
        ThreeKingdomAlliInfo otherThirdAlli = findAlli(otherThirdGrade.getAllianceId());
        choosedAllis.add(otherThirdAlli);

        List<ThreeKingdomAlliInfo> choosedAlliInfoList = Lists.newArrayList();
        choosedAlliInfoList.add(firstAlli);
        choosedAlliInfoList.add(otherSecondAlli);
        choosedAlliInfoList.add(otherThirdAlli);

        it.remove();

        otherSecondsList.remove(otherSecondGrade);
        otherThirdList.remove(otherThirdGrade);
    }

    private List<ThreeKingdomGrade> getSameGroupGrades(List<ThreeKingdomGrade> originalGrades, int groupId){
        List<ThreeKingdomGrade> result = Lists.newArrayList();
        for(ThreeKingdomGrade g : originalGrades){
            if(g.getGroupId() == groupId){
                result.add(g);
            }
        }
        return result;
    }

    private List<ThreeKingdomGrade> getUnSameGroupGrades(List<ThreeKingdomGrade> originalGrades, int groupId){
        List<ThreeKingdomGrade> result = Lists.newArrayList();
        for(ThreeKingdomGrade g : originalGrades){
            if(g.getGroupId() != groupId){
                result.add(g);
            }
        }
        return result;
    }

    /**
     * 分组赛2/3生成war
     *
     * @param eachLevelList
     * @param actConf
     * @param act
     * @param fac
     * @param finalGroupId
     * @param dayIdx
     * @return
     */
    private int genPointWarWherePointWarInProgress(List<ThreeKingdomGrade> eachLevelList, ThreeKingdomActivityConf actConf, ThreeKingdomAct act, RandomElementFactory fac, int finalGroupId, int dayIdx) {
        Collections.shuffle(eachLevelList);
        List<EntryObject> updateGradeList = Lists.newArrayList();
        for (int i = 0; i < eachLevelList.size(); i += 3) {
            List<ThreeKingdomAlliInfo> choosedAlliInfoList = Lists.newArrayList();
            List<ThreeKingdomGrade> subGradeList = eachLevelList.subList(i, i + 3);
            int finalGrade = finalGroupId + 1;
            for (ThreeKingdomGrade grade : subGradeList) {
                ThreeKingdomAlliInfo alliInfo = findAlli(grade.getAllianceId());
                grade.setFinalGroupId(finalGrade);
                grade.setGrade(GameEnums.ThreeKingdomActAlliGrade.Point.id());
                updateGradeList.add(grade);
                choosedAlliInfoList.add(alliInfo);
            }
            createTkPointWar(actConf, act.getFinalStageDays().get(dayIdx),
                    act.getFinalStageDays().get(dayIdx) + actConf.getFinalsHours(), choosedAlliInfoList, finalGrade,
                    fac);
            finalGroupId++;
        }
        dbTool.batchUpdate(updateGradeList);
        return finalGroupId;
    }

    /**
     * 分组赛第一轮生成war
     *
     * @param eachLevelList
     * @param actConf
     * @param act
     * @param fac
     * @param finalGroupId
     * @return
     */
    private int genPointWar(List<ThreeKingdomGrade> eachLevelList, ThreeKingdomActivityConf actConf, ThreeKingdomAct act, RandomElementFactory fac, int finalGroupId) {
        Collections.shuffle(eachLevelList);
        for (int i = 0; i < eachLevelList.size(); i += 3) {
            List<ThreeKingdomAlliInfo> choosedAlliInfoList = Lists.newArrayList();
            List<ThreeKingdomGrade> subGradeList = eachLevelList.subList(i, i + 3);
            int finalGrade = finalGroupId + 1;
            for (ThreeKingdomGrade g : subGradeList) {
                g.setFinalGroupId(finalGrade);
                g.setGrade(GameEnums.ThreeKingdomActAlliGrade.Point.id());
                this.storageManager.update(g);
                LoggerService.debug("tk center server begin generate ThreeKingdom grade:alliId:{}, grade:{}, in chooseAlliGradeAndGenWars.genPointWar method", g.getAllianceId(), ThreeKingdomActAlliGrade.Point.id());
                ThreeKingdomAlliInfo alliInfo = findAlli(g.getAllianceId());
                choosedAlliInfoList.add(alliInfo);
            }
            createTkPointWar(actConf, act.getFinalStageDays().get(1), act.getFinalStageDays().get(1) + actConf.getFinalsHours(), choosedAlliInfoList, finalGrade, fac);
            finalGroupId++;
        }
        return finalGroupId;
    }

    private void getOneGrade(ThreeKingdomActivityConf actConf, List<ThreeKingdomGrade> lst, long alliId) {
        ThreeKingdomGrade threeKingdomGrade = findGradeByAllianceId(actConf.getId(), alliId);
        lst.add(threeKingdomGrade);
    }

    public void createTkPointWar(ThreeKingdomActivityConf actConf, long startTime, long endTime,
                                 List<ThreeKingdomAlliInfo> eachGroupAlliInfoList, int finalGroup, RandomElementFactory<Integer> fac) {
        ThreeKingdomWar war = new ThreeKingdomWar();
        war.setStartTime(startTime);
        war.setEndTime(endTime);
        war.setActId(actConf.getId());
        war.setBattleServerId(fac.get());
        war.setGroupId(finalGroup);
        ThreeKingdomAlliInfo info = eachGroupAlliInfoList.get(0);
        war.setAlliGroup(actConf.getServerMap().get(info.getServerId()));
        this.create(war);
        for (int index = 0; index < eachGroupAlliInfoList.size(); index++) {
            ThreeKingdomWarRealm realm = new ThreeKingdomWarRealm();
            realm.setWarId(war.getId());
            realm.setActId(actConf.getId());
            realm.setIdx(index);
            ThreeKingdomAlliInfo alliInfo = eachGroupAlliInfoList.get(index);
            realm.setAttAllianceId(alliInfo.getId());
            realm.setAtkMemberCount(0);

            ThreeKingdomGrade g = findGradeByAllianceId(actConf.getId(), eachGroupAlliInfoList.get(index).getId());
            g.setGrade(ThreeKingdomActAlliGrade.Point.id());
            g.setFinalGroupId(finalGroup);
            update(g);
            this.create(realm);

        }
    }

    // 以下算积分赛分值
    public boolean calFinalGroupScore(ThreeKingdomAct act, int dayNum) {
        ThreeKingdomActivityConf actConf = getConf(act.getActId());// 获取活动配置
        if (actConf != null) {
            for (Integer serverGroupId : actConf.getServerGroupMap().keySet()) {// 所有服务器组

                Map<Integer, List<ThreeKingdomWarRealm>> gidRealmsMap = Maps.newHashMap();
                Map<Long, ThreeKingdomGrade> alliGradeMap = Maps.newHashMap();
                List<Map> gradeAndRealms = queryFinalGradeRealmList(act.getActId(), serverGroupId,  act.getFinalStageDays().get(dayNum));
                gradeAndRealms.forEach(m -> {
                    Integer finalGroupId = ((Number) m.get("final_group_id")).intValue();
                    List<ThreeKingdomWarRealm> realms = gidRealmsMap.get(finalGroupId);
                    ThreeKingdomWarRealm realm = createRealm(m);
                    if (realms == null) {
                        realms = Lists.newArrayList();
                        realms.add(realm);
                    } else {
                        realms.add(realm);

                    }
                    gidRealmsMap.put(finalGroupId, realms);
                    ThreeKingdomGrade grade = createGrade(m);
                    alliGradeMap.put(grade.getAllianceId(), grade);
                });

                List<EntryObject> updateGrades = Lists.newArrayList();
                gidRealmsMap.forEach((k, v) -> {
                    List<ThreeKingdomWarRealm> rList = v.stream().sorted(
                            Comparator.comparing(ThreeKingdomWarRealm::getAtkScore, Comparator.reverseOrder())
                                    .thenComparing(ThreeKingdomWarRealm::getAtkMemberCount)
                                    .thenComparing(ThreeKingdomWarRealm::getAtkLostCount)
                            )
                            .collect(Collectors.toList());
                    rList.forEach(r->LoggerService.debug("alliId:{}, atkScore:{}, atcMemberCount:{}, atkLostCount:{}",r.getAttAllianceId(), r.getAtkScore(), r.getAtkMemberCount(), r.getAtkLostCount()));
                    updateFinalScore(updateGrades, rList, alliGradeMap);
                });
                dbTool.batchUpdate(updateGrades);
            }

        }
        return true;
    }

    private void updateFinalScore(List<EntryObject> updateGrades, List<ThreeKingdomWarRealm> realms,
                                  Map<Long, ThreeKingdomGrade> gradeMap) {
        for (int i = 0; i < realms.size(); i++) {
            ThreeKingdomGrade grade = gradeMap.get(realms.get(i).getAttAllianceId());

            int finalScore = 1;
            if (i == 0) {
                finalScore = 3;
            } else if (i == 1) {
                finalScore = 2;
            }
            grade.setFinalScore(grade.getFinalScore() + finalScore);

            gradeMap.put(realms.get(i).getAttAllianceId(), grade);
            updateGrades.add(grade);
        }
    }

    private ThreeKingdomWarRealm createRealm(Map m) {
        ThreeKingdomWarRealm warRealm = new ThreeKingdomWarRealm();
        warRealm.setAtkScore(((Number) m.get("atk_score")).intValue());
        warRealm.setAtkMemberCount(((Number)m.get("atk_member_count")).intValue());
        warRealm.setAtkLostCount(((Number)m.get("atk_lost_count")).intValue());
        warRealm.setAttAllianceId(((Number) m.get("alli_id")).longValue());
        return warRealm;
    }

    private ThreeKingdomGrade createGrade(Map m) {
        ThreeKingdomGrade grade = new ThreeKingdomGrade();
        grade.setId(((Number) m.get("id")).longValue());
        grade.setAllianceId(((Number) m.get("alli_id")).longValue());
        grade.setActId(((Number) m.get("act_id")).longValue());
        grade.setGrade(((Number) m.get("grade")).intValue());
        grade.setGroupId(((Number) m.get("group_id")).intValue());
        grade.setFinalGroupId(((Number) m.get("final_group_id")).intValue());
        grade.setAlliGroup(((Number) m.get("alli_group")).intValue());
        grade.setServerId(((Number) m.get("server_id")).intValue());
        grade.setFinalScore(((Number) m.get("final_score")).intValue());
        return grade;
    }

    public ThreeKingdomUserActScore findOrCreateUserActScore(long actId, long userId, int serverId) {
        ThreeKingdomActivityConf conf = getConf(actId);
        List<ThreeKingdomUserActScore> scores = this.storageManager.query(ThreeKingdomUserActScore.class, userId);
        ThreeKingdomUserActScore score = null;
        for (ThreeKingdomUserActScore s : scores) {
            if (s.getActId() == actId) {
                score = s;
                break;
            }
        }
        if (score == null) {
            score = new ThreeKingdomUserActScore();
            score.setActId(actId);
            score.setUserId(userId);
            score.setAlliGroup(conf.getServerMap().get(serverId));
            this.storageManager.create(score);
        }
        return score;
    }

    public void update(ThreeKingdomUserActScore score) {
        this.storageManager.update(score);
    }

    public ThreeKingdomUserActScore findThreeKingdomUserActScore(long activityId, long userId) {
        List<ThreeKingdomUserActScore> scores = this.storageManager.query(ThreeKingdomUserActScore.class, userId);
        for (ThreeKingdomUserActScore score : scores) {
            if (score.getActId() == activityId) {
                return score;
            }
        }
        return null;
    }

    public void tryUpdate(ViewLegendUserInfo viewUser, ViewLegendAlliInfo viewAlli) {
        ThreeKingdomUserInfo user = findUser(viewUser.id);
        if (user == null) {
            LoggerService.debug("tryUpdate viewUser user :{}", viewUser.id);
            user = new ThreeKingdomUserInfo();
            user.fill(viewUser);
            this.storageManager.create(user);
        } else {
            user.fill(viewUser);
            this.storageManager.update(user);
        }

        ThreeKingdomAlliInfo alli = findAlli(viewAlli.id);
        if (alli == null) {
            alli = new ThreeKingdomAlliInfo();
            alli.fillData(viewAlli);
            this.storageManager.create(alli);
        } else {
            alli.fillData(viewAlli);
            this.storageManager.update(alli);
        }
    }

    public ThreeKingdomUserInfo findUser(long userId) {
        return this.storageManager.get(ThreeKingdomUserInfo.class, userId);
    }

    public ThreeKingdomAlliInfo findAlli(long alliId) {
        return this.storageManager.get(ThreeKingdomAlliInfo.class, alliId);
    }

    public void refWarNode(ThreeKingdomActivityConf conf, ThreeKingdomAct act) {
        long startTime = 0l;
        ThreeKingdomStatus status = act.getActStatus();
        long now = Time.nowLong();
        if (act.inGroupStage(now)) {
            startTime = act.getGroupStageDays().get(status.id() - ThreeKingdomStatus.GROUP1.id());
        }
        if (act.inFinalStage(now)) {
            startTime = act.getFinalStageDays().get(status.id() - ThreeKingdomStatus.FINAL1PREPARE.id());
        }
        if (startTime > 0) {
            List<Long> warIds = dbTool.getJdbcTemplate().queryForList("select id from " + ThreeKingdomWar.EntryTableName
                    + " where act_id=" + act.getActId() + " and start_time=" + startTime, Long.class);
            for (long warId : warIds) {
                List<ThreeKingdomWarRealm> matches = dbTool.findBy(ThreeKingdomWarRealm.class, "war_id", warId);
                Map<Integer, ThreeKingdomWarRealm> map = Maps.newHashMap();
                for (ThreeKingdomWarRealm m : matches) {
                    map.put(m.getIdx(), m);
                }
                ThreeKingdomNodeManager.instance.createWarNode(act.getActId(), warId, map);
                ThreeKingdomCenterService.instance.createWarAdjusts(warId);
            }
        }
    }

    public Map<Long, List<Long>> findNextWarAlliId(long startTime) {
        List<Map> resultMap = this.dbTool.getList(
                "select w.id warId, r.att_alli_id alliId from " + ThreeKingdomWar.EntryTableName + " w, "
                        + ThreeKingdomWarRealm.EntryTableName + " r where w.start_time=? and w.id=r.war_id;", new Object[] { startTime });
        Map<Long, List<Long>> ret = Maps.newHashMap();
        for (Map result : resultMap) {
            long warId = ((Number) result.get("warId")).longValue();
            long alliId = ((Number) result.get("alliId")).longValue();
            if (ret.containsKey(warId)) {
                List<Long> alliIds = ret.get(warId);
                alliIds.add(alliId);
            } else {
                List<Long> alliIds = Lists.newArrayList();
                alliIds.add(alliId);
                ret.put(warId, alliIds);
            }
        }
        return ret;
    }

    public Optional<Long> findNextWarId(long allianceId, long actId) {
        ThreeKingdomAct act = this.findThreeKingdomAct(actId);
        if (act == null) {
            return Optional.empty();
        }
        if (!act.canLayout()) {
            return Optional.empty();
        }
        long startTime = act.getNextWarTime();
        if (startTime == 0) {
            return Optional.empty();
        }

        List<Map> resultMap = this.dbTool.getList(
                "select w.id id, start_time from " + ThreeKingdomWar.EntryTableName + " w, "
                        + ThreeKingdomWarRealm.EntryTableName
                        + " m where m.act_id=? and m.att_alli_id=? and m.war_id=w.id",
                new Object[]{actId, allianceId});
        Map<Long, Long> wars = Maps.newHashMap();
        for (Map result : resultMap) {
            long warId = ((Number) result.get("id")).longValue();
            long st = ((Number) result.get("start_time")).longValue();
            wars.put(st, warId);
        }
        if (!wars.containsKey(startTime)) {
            return Optional.empty();
        }
        return Optional.of(wars.get(startTime));
    }

    public List<ViewAlliance> findNextWarAlliance(long allianceId, long actId) {
        List<ViewAlliance> ret = Lists.newArrayList();
        Optional<Long> warId = findNextWarId(allianceId, actId);
        if (!warId.isPresent()) {
            return ret;
        }
        List<ThreeKingdomWarRealm> matches = this.findWarRealmsByWarId(warId.get());
        if (matches == null || matches.size() == 0) {
            return ret;
        }
        Map<Integer, Long> alliIds = Maps.newHashMap();
        ThreeKingdomWarRealm match = null;
        for (ThreeKingdomWarRealm m : matches) {
            if (m.getAttAllianceId() == allianceId) {
                match = m;
            }
            alliIds.put(m.getIdx(), m.getAttAllianceId());
        }


        int atkIdx = match.getIdx();
        for (int i = 1; i <= 2; i++) {
            long defAlliId = alliIds.get((atkIdx + i) % 3);
            ThreeKingdomAlliInfo alli = ThreeKingdomActCenterManager.instance.findAlli(defAlliId);
            ViewAlliance view = new ViewAlliance();
            view.id = alli.getId();
            view.serverId = alli.getServerId();
            view.name = alli.getName();
            view.shortName = alli.getShortName();
            view.flag = alli.getAllianceCustomFlagStr();
            ret.add(view);
        }
        return ret;
    }

    public ThreeKingdomWarRealm findWarRealm(long id) {
        return this.storageManager.get(ThreeKingdomWarRealm.class, id);
    }

    public ThreeKingdomWar findWar(long id) {
        return this.storageManager.get(ThreeKingdomWar.class, id);
    }

    public List<ThreeKingdomInspire> findTKInspires(long activityId) {
        return this.storageManager.query(ThreeKingdomInspire.class, activityId);
    }

    public ThreeKingdomInspire findTKInspire(long activityId, long allianceId) {
        List<ThreeKingdomInspire> lst = findTKInspires(activityId);
        for (ThreeKingdomInspire inspire : lst) {
            if (inspire.getAllianceId() == allianceId) {
                return inspire;
            }
        }
        return null;
    }

    public void update(ThreeKingdomInspire inspire) {
        this.storageManager.update(inspire);
    }

    public void create(ThreeKingdomInspire inspire) {
        this.storageManager.create(inspire);
    }

    public List<ThreeKingdomWarRealm> findWarRealm(long actId, long allianceId) {
        return this.dbTool.findBy(ThreeKingdomWarRealm.class, new String[]{"act_id", "att_alli_id"},
                new Object[]{actId, allianceId});
    }

    public List<ThreeKingdomWarRealm> findWarRealmsByWarId(long warId) {
        return this.dbTool.findBy(ThreeKingdomWarRealm.class, "war_id", warId);
    }

    public ThreeKingdomWarRealm findWarRealmByAllianceId(long warId, long allianceId) {
        List<ThreeKingdomWarRealm> realms = findWarRealmsByWarId(warId);
        for (ThreeKingdomWarRealm realm : realms) {
            if (realm.getAttAllianceId() == allianceId) {
                return realm;
            }
        }
        return null;
    }

    public void initInspire(ThreeKingdomAct act, long allianceId) {
        ThreeKingdomInspire inspire = this.findTKInspire(act.getActId(), allianceId);
        if (inspire == null) {
            inspire = new ThreeKingdomInspire();
            inspire.setActId(act.getActId());
            inspire.setAllianceId(allianceId);
            inspire.setBuffInProgress(TKGVGConfManager.getInstance().inspireInitLv());
            inspire.setBuffActive(Lists.newArrayList());
            inspire.setDebuffInProgress(Maps.newHashMap());
            inspire.setDebuffActive(Lists.newArrayList());
            create(inspire);
        } else {
            inspire.setBuffInProgress(TKGVGConfManager.getInstance().inspireInitLv());
            inspire.setBuffActive(Lists.newArrayList());
            inspire.setDebuffInProgress(Maps.newHashMap());
            inspire.setDebuffActive(Lists.newArrayList());
            inspire.setLastInspireTime(0);
            inspire.setInspireCount(0);
            this.update(inspire);
        }
    }

    public void initDefbuffInspire(ThreeKingdomAct act) {
        if (!act.isSettle() && act.canLayout()) {
            long startTime = act.getNextWarTime();
            Map<Long, List<Long>> map = findNextWarAlliId(startTime);
            List<ThreeKingdomInspire> lst = this.findTKInspires(act.getActId());
            if (map.size() > 0 && lst.size() > 0) {
                for (ThreeKingdomInspire inspire : lst) {
                    long alliId = inspire.getAllianceId();
                    Map<Long, List<Integer>> debuff = Maps.newHashMap();
                    for (List<Long> alliIds : map.values()) {
                        if (alliIds.contains(alliId)) {
                            for (long aid : alliIds) {
                                if (aid == alliId) {
                                    continue;
                                }
                                debuff.put(aid, TKGVGConfManager.getInstance().breakInitLv());
                            }
                            break;
                        }
                    }
                    inspire.setDebuffInProgress(debuff);
                    update(inspire);
                }
            }
        }
    }

    public void setInspireActive(ThreeKingdomAct act) {
        List<ThreeKingdomInspire> lst = this.findTKInspires(act.getActId());
        for (ThreeKingdomInspire inspire : lst) {
            inspire.setBuffActive(Lists.newArrayList(inspire.getBuffInProgress()));
            inspire.setBuffInProgress(TKGVGConfManager.getInstance().inspireInitLv());
            inspire.setDebuffActive(Lists.newArrayList(inspire.getTotalDebuffProgress()));
            inspire.setLastInspireTime(0);
            inspire.setInspireCount(0);
            this.update(inspire);
        }
    }

    public void checkAttack(RPCTKWarAttack.Request request) {
        long userId = request.userId;
        long alliId = request.viewAlli.id;
        long warId = request.warId;
        int nodeId = request.nodeId;
        long defendAllianceId = request.defendAllianceId;

        ThreeKingdomWar war = ThreeKingdomCenterService.instance.findWar(warId);
        List<ThreeKingdomWarRealm> warRealms = ThreeKingdomCenterService.instance.queryWarRealmList(warId);
        ThreeKingdomWarRealm warRealm = null;
        for (ThreeKingdomWarRealm realm : warRealms) {
            if (realm.getAttAllianceId() == alliId) {
                warRealm = realm;
            }
        }

        Assertion.notNull(war, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d node %d war is null", warId,
                defendAllianceId, nodeId);
        Assertion.notNull(warRealm, RPCErrorType.ErrorDataError, "war %d defendAllianceId %d node %d realm is null",
                warId, defendAllianceId, nodeId);

        Assertion.notNull(warRealm, RPCErrorType.ErrorDataError, "user %d warRealm %d is null", userId, warId);
        Assertion.isTrue(war.inFight(), RPCErrorType.ErrorDataError, "user %d war %d not in fight", userId, warId);
        Assertion.isTrue(warRealm.getAttAllianceId() == alliId, RPCErrorType.ErrorDataError,
                "user %d war %d not in atk alli %d", userId, warId, alliId);

        ThreeKingdomWarNode warNode = ThreeKingdomNodeManager.instance.findNodeById(warRealm.getId(), defendAllianceId,
                nodeId);

        Assertion.isTrue(warNode.getNodeOpen() == 1, RPCErrorType.ErrorTkNodeClosed,
                "war %d defendAllianceId %d node %d closed", warRealm.getId(), defendAllianceId, nodeId);
        Assertion.isTrue(warNode.getWinUserId() == 0, RPCErrorType.ErrorValleyNodeBeenAttacked,
                "user %d war %d have been attacked node %d", userId, warRealm.getId(), nodeId);

        ThreeKingdomWarUser atkUser = ThreeKingdomWarUserManager.instance.findUser(userId, warId);
        List<Integer> soldiers = GameUtility.convertMapToIntList(atkUser.getNewSoliders());

        if (warNode.getWinAlliId() == AllianceInfo.NO_ALLIANCE && warNode.getDefUserId() != 0) {
            Map<Integer, Integer> atkSolider = GameUtility.convertIntListToMap(soldiers);
            Assertion.isTrue(atkUser.hasEnoughSolider(atkSolider), RPCErrorType.ErrorDataError,
                    "user %d solider not enough", userId);
        }
    }

    public void logBreak(long actId, long warId, long allianceId, int type, ThreeKingdomAlliInfo alli, String userName,
                         int inspireId, long userId) {
        String alliName = "(#" + alli.getServerId() + ")" + alli.getShortName();
        ThreeKingdomBreakLog log = new ThreeKingdomBreakLog(actId, warId, allianceId, type, alliName, userName,
                inspireId, userId);
        this.storageManager.create(log);
    }

    public int getTotalCount(Map<Integer, Integer> map) {
        if (map == null) {
            return 0;
        }
        int count = 0;
        for (int c : map.values()) {
            count += c;
        }
        return count;

    }

    public int getTotalCount(Collection<Map<Integer, Integer>> map) {
        int count = 0;
        for (Map<Integer, Integer> m : map) {
            count += getTotalCount(m);
        }
        return count;

    }

    public void create(ThreeKingdomBattleLog log) {
        this.storageManager.create(log);
    }

    public void createThreeKingdomItemTakeEffect(ThreeKingdomItemTakeEffect itemEffect) {
        this.storageManager.create(itemEffect);
    }

    public List<ThreeKingdomBattleLog> findThreeKingdomBattleLogs(long warId, long atkAllianceId, long dfdAllianceId) {
        String[] params = {"war_id", "attack_alliance_id", "defend_alliance_id"};
        Object[] values = {warId, atkAllianceId, dfdAllianceId};
        return this.dbTool.findBy(ThreeKingdomBattleLog.class, params, values);
    }

    public void checkAllIslandDestroyed(ThreeKingdomWarRealm warRealm, long attackAllianceId, long defendAllianceId, List<ThreeKingdomBattleLog> alliBattleLogs) {
        boolean isAllIslandDestroyed = true;
        for(int i = 0; i < ThreeKingdomNodeManager.ISLAND_COUNT; i ++) {
            boolean islandDestroy = ThreeKingdomNodeManager.instance.checkIslandDestroy(warRealm.getId(), defendAllianceId, i);
            if (!islandDestroy) {
                isAllIslandDestroyed = false;
                break;
            }
        }
        if (!isAllIslandDestroyed) {
            return;
        }
        // if (alliBattleLogs == null) {
        //     // 对方没有参与比赛
        //     alliBattleLogs = Lists.newArrayList();
        // }
        long alliKillCount = 0L;
        long alliLostCount = 0L;
        // 如果对面没参加比赛, 没有战斗, 则name为空
        String mvpUserName = "";
        Map<Long, Long> map = Maps.newHashMap();
        for (ThreeKingdomBattleLog log : alliBattleLogs) {
            if (log.getItemId() == GlobalType.tkMirrorItem.id()) {
                alliLostCount += log.getLostCount();
            } else {
                alliKillCount += log.getKillCount();
                alliLostCount += log.getLostCount();
            }
            map.put(log.getAttUserId(), map.getOrDefault(log.getAttUserId(), 0L) + log.getKillCount());
        }
        Optional<Entry<Long, Long>> mvpUser = map.entrySet().stream().max(Entry.comparingByValue());
        if (mvpUser.isPresent()) {
            ThreeKingdomUserInfo userInfo = ThreeKingdomCenterService.instance.findUser(mvpUser.get().getKey());
            if (userInfo != null) {
                mvpUserName = userInfo.getName();
            }
        }
        ThreeKingdomAlliInfo attAlli = ThreeKingdomActCenterManager.instance.findAlli(attackAllianceId);
        ThreeKingdomAlliInfo defAlli = ThreeKingdomActCenterManager.instance.findAlli(defendAllianceId);
        ThreeKingdomBaseDestroyLog allIslandDestroyedLog = new ThreeKingdomBaseDestroyLog();
        allIslandDestroyedLog.setWarId(warRealm.getWarId());
        allIslandDestroyedLog.setType(1);
        allIslandDestroyedLog.setAttAlliName(attAlli.getShortName());
        allIslandDestroyedLog.setAttServerId(attAlli.getServerId());
        allIslandDestroyedLog.setDefAlliName(defAlli.getShortName());
        allIslandDestroyedLog.setDefServserId(defAlli.getServerId());
        allIslandDestroyedLog.setBattleTime(Time.nowInt());
        allIslandDestroyedLog.setScore2(alliKillCount);
        allIslandDestroyedLog.setScore3(alliLostCount);
        allIslandDestroyedLog.setMVPUserName(mvpUserName);
        ThreeKingdomCenterService.instance.createBaseDestroyLog(allIslandDestroyedLog);
    }

    public ThreeKingdomBattleLog threeKingdomBattleLog(RPCTKWarAttack.Response response, ThreeKingdomWarNode warNode,
                                      int attackerLostPower, int defenderLostPower, int attackerOldPower, boolean allDeath, PvpMail pvpMail, int winCount,int logItemId) {
        ThreeKingdomUserInfo attUser = ThreeKingdomActCenterManager.instance.findUser(response.innerReq.userId);
        ThreeKingdomAlliInfo attAlli = ThreeKingdomActCenterManager.instance.findAlli(attUser.getAllianceId());

        ThreeKingdomAlliInfo defAlli = ThreeKingdomActCenterManager.instance.findAlli(warNode.getDefAlliId());
        ThreeKingdomBattleLog logs = new ThreeKingdomBattleLog();
        logs.setWarId(response.innerReq.warId);
        logs.setNodeId(response.innerReq.nodeId);
        logs.setAttAlliShortName(attAlli.getShortName());
        logs.setAttackAllianceId(attAlli.getId());
        logs.setAttUserId(attUser.getId());
        logs.setAttUserName(attUser.getName());
        logs.setAttServerId(attAlli.getServerId());
        logs.setAttackerSystemIcon(attUser.getSystemIcon());
        logs.setAttackerCustomIcon(attUser.getCustomIcon());
        logs.setAttkIconBox(attUser.getIconBox());

        logs.setDefAlliShortName(defAlli.getShortName());
        logs.setDefendAllianceId(defAlli.getId());
        if (warNode.getDefUserId() != 0) {
            ThreeKingdomUserInfo defUser = ThreeKingdomActCenterManager.instance.findUser(warNode.getDefUserId());
            logs.setDefUserId(warNode.getDefUserId());
            logs.setDefUserName(defUser.getName());
            logs.setDefenderSystemIcon(defUser.getSystemIcon());
            logs.setDefenderCustomIcon(defUser.getCustomIcon());
            logs.setDefIconBox(defUser.getIconBox());
        }
        logs.setDefServserId(defAlli.getServerId());
        logs.setKillCount(response.killSoldiersCount == null ? 0 : response.killSoldiersCount);
        logs.setIsAttackerWin(response.isAttackerWin);
        logs.setLostCount(response.lostSoldiers);
        logs.setBattleTime(Time.nowInt());
        if (logItemId > 0) {
            logs.setItemId(logItemId);
        }
        logs.setAttackerOldPower(attackerOldPower);
        logs.setAttackerLostPower(attackerLostPower);
        logs.setDefenderLostPower(defenderLostPower);
        if (allDeath) {
            logs.setAttackerDie(1);
        }
        logs.setWinCount(winCount);
        logs.setData(pvpMail);

        this.create(logs);
        return logs;
    }
    
    public void threeKingdomMineBattleLog(long warId,int nodeId,long userId,long defendAllianceId,int deadPop,boolean isAttackerWin,int attackerLostPower,long itemUserId) {
		ThreeKingdomUserInfo attUser = ThreeKingdomActCenterManager.instance.findUser(userId);
		ThreeKingdomAlliInfo attAlli = ThreeKingdomActCenterManager.instance.findAlli(attUser.getAllianceId());
		
		ThreeKingdomAlliInfo defAlli = ThreeKingdomActCenterManager.instance.findAlli(defendAllianceId);
		ThreeKingdomBattleLog logs = new ThreeKingdomBattleLog();
		logs.setWarId(warId);
		logs.setNodeId(nodeId);
		logs.setAttAlliShortName(attAlli.getShortName());
		logs.setAttackAllianceId(attAlli.getId());
		logs.setAttUserId(attUser.getId());
		logs.setAttUserName(attUser.getName());
		logs.setAttServerId(attAlli.getServerId());
		logs.setAttackerSystemIcon(attUser.getSystemIcon());
		logs.setAttackerCustomIcon(attUser.getCustomIcon());
		logs.setAttkIconBox(attUser.getIconBox());
		
		logs.setDefAlliShortName(defAlli.getShortName());
		logs.setDefendAllianceId(defAlli.getId());
		
		logs.setItemId(GlobalType.tkMineItem.id());
		
		ThreeKingdomUserInfo defUser = ThreeKingdomActCenterManager.instance.findUser(itemUserId);
		if(defUser != null) {
			logs.setDefUserId(itemUserId);
	        logs.setDefUserName(defUser.getName());
	        logs.setDefenderSystemIcon(defUser.getSystemIcon());
	        logs.setDefenderCustomIcon(defUser.getCustomIcon());
	        logs.setDefIconBox(defUser.getIconBox());
		}
        
		
		logs.setDefServserId(defAlli.getServerId());
		logs.setKillCount(0);
		logs.setIsAttackerWin(isAttackerWin);
		logs.setLostCount(deadPop);
		logs.setBattleTime(Time.nowInt());
		
		logs.setAttackerLostPower(attackerLostPower);
		logs.setDefenderLostPower(0);
		if (!isAttackerWin) {
			logs.setAttackerDie(1);
		}
		
		this.create(logs);

    }
    
    

    public List<Integer> useItem(long userId, int itemId, int level, long actId, int nodeId, long alliId, long warId,
                                 int serverId) {
        TKItemConf tkItemConf = ConfigManager.getInstance().getTKItemConfMap().get(itemId);
        Assertion.notNull(tkItemConf, RPCErrorType.ErrorActivityNoExists, "user %d id %d itemConf is null", userId,
                itemId);
        if (tkItemConf.getType() == 2) {// 防守类型

            if (tkItemConf.isUseInEmpty()) {
                List<ThreeKingdomDefendFormation> formations = ThreeKingdomFormationService.instance
                        .findDefFormations(alliId, actId);
                ThreeKingdomDefendFormation defendFormation = ThreeKingdomFormationService.instance
                        .findUserFormation(formations, nodeId);
                Assertion.isNull(defendFormation, RPCErrorType.ErrorDataError, "node formation not null : %d %d %d",
                        alliId, actId, nodeId);
                if (tkItemConf.getUseLimit() > 0) {//有使用次数限制的道具
                    int useCount = 0;
                    List<ThreeKingdomPrepareNode> nodes = ThreeKingdomNodeManager.instance.findPrepareNode(alliId, actId);
                    for (ThreeKingdomPrepareNode node : nodes) {
                        if (node.getItemId() == itemId && node.getItemUserId() == userId) {
                            useCount++;
                        }
                    }

                    Assertion.isTrue(useCount < tkItemConf.getUseLimit(), RPCErrorType.ErrorTKItemUseLimit, "user %d item %d useLimit", userId,
                            itemId);
                }
            }
            ThreeKingdomDefendFormation fa = ThreeKingdomFormationService.instance.findUserFormation(alliId, actId,
                    userId);

            Assertion.notNull(fa, RPCErrorType.ErrorDataError, "user %d formation is null : %d %d %d", userId, alliId,
                    actId, nodeId);
            ThreeKingdomPrepareNode prepareNode = ThreeKingdomNodeManager.instance.findPrepareNode(alliId, actId,
                    nodeId);
            Assertion.notNull(prepareNode, RPCErrorType.ErrorDataError, "prepare node is null : %d %d %d", userId,
                    alliId, actId, nodeId);
            if (prepareNode.getItemId() != 0) {
                int type = 0;
                if (userId == prepareNode.getItemUserId()) { // 给自己用
                    type = ThreeKingdomMailType.RepatriateItem3.id();
                } else { // 替换其他人的
                    type = ThreeKingdomMailType.RepatriateItem1.id();
                }
                ThreeKingdomRetreatItem item = new ThreeKingdomRetreatItem(actId, prepareNode.getItemUserId(),
                        prepareNode.getItemId(), serverId, type);
                item.setNodeId(nodeId);
                ThreeKingdomUserInfo tkUserInfo = ThreeKingdomActCenterManager.instance.findUser(userId);
                if (tkUserInfo != null) {
                    item.setOperateUserName(tkUserInfo.getName());
                }
                ThreeKingdomCenterService.instance.create(item);
            }

            prepareNode.setItemId(itemId);
            prepareNode.setItemUserId(userId);
            ThreeKingdomNodeManager.instance.update(prepareNode);

            ThreeKingdomFormationLog log = new ThreeKingdomFormationLog(alliId, actId, userId,
                    ThreeKingdomWarlog.useItem);
            log.setItemId(itemId);
            log.setNodeId(prepareNode.getNodeId());
            ThreeKingdomCenterService.instance.create(log);
        }
        return Lists.newArrayList();
    }

    public List<Integer> itemRetreat(long userId, int itemId, long actId, int nodeId, long alliId, long warId,
                                     int serverId) {
        TKItemConf tkItemConf = ConfigManager.getInstance().getTKItemConfMap().get(itemId);
        Assertion.notNull(tkItemConf, RPCErrorType.ErrorActivityNoExists, "user %d id %d itemConf is null", userId,
                itemId);

        ThreeKingdomDefendFormation fa = ThreeKingdomFormationService.instance.findUserFormation(alliId, actId, userId);
        Assertion.notNull(fa, RPCErrorType.ErrorDataError, "node have not creat : %d %d %d", alliId, actId, nodeId);

        ThreeKingdomPrepareNode prepareNode = ThreeKingdomNodeManager.instance.findPrepareNode(alliId, actId, nodeId);
        Assertion.notNull(prepareNode, RPCErrorType.ErrorDataError, "prepare node is null : %d %d %d", userId, alliId,
                actId, nodeId);
        Assertion.isTrue(userId == prepareNode.getItemUserId(), RPCErrorType.ErrorDataError,
                "node item not yours nodeUser: %d  %d", prepareNode.getItemUserId(), userId);
        Assertion.isTrue(itemId == prepareNode.getItemId(), RPCErrorType.ErrorDataError,
                "node item error nodeItem: %d  item :%d", prepareNode.getItemId(), itemId);

        int type = ThreeKingdomMailType.RepatriateItem4.id();
        ThreeKingdomRetreatItem item = new ThreeKingdomRetreatItem(actId, prepareNode.getItemUserId(),
                prepareNode.getItemId(), serverId, type);
        item.setNodeId(nodeId);
        ThreeKingdomUserInfo tkUserInfo = ThreeKingdomActCenterManager.instance.findUser(userId);
        if (tkUserInfo != null) {
            item.setOperateUserName(tkUserInfo.getName());
        }
        ThreeKingdomCenterService.instance.create(item);

        prepareNode.setItemId(0);
        prepareNode.setItemUserId(0);
        ThreeKingdomNodeManager.instance.update(prepareNode);

        ThreeKingdomFormationLog log = new ThreeKingdomFormationLog(alliId, actId, userId,
                ThreeKingdomWarlog.RetreatItem);
        log.setItemId(item.getGid());
        log.setNodeId(nodeId);
        ThreeKingdomCenterService.instance.create(log);

        return Lists.newArrayList();
    }

    /**
     * 计算杀敌积分
     *
     * @param userId
     * @param warId
     * @param activityId
     * @param deathSoliderMap
     * @param defendUserId
     */
    public int calKillSoliderPoints(long userId, long warId, long activityId,
                                    Map<Long, Map<Integer, Integer>> deathSoliderMap, long defendUserId) {
        ThreeKingdomWarUser warUser = ThreeKingdomWarUserManager.instance.findUser(userId, warId);
        if (warUser == null) {
            LoggerService.error("calKillSoliderPoints warUser :{} is null warid:{}", userId, warId);
            return 0;
        }

        if (!deathSoliderMap.containsKey(defendUserId)) {
            LoggerService.debug("calKillSoliderPoints killSoliderMap not contain user :{}", defendUserId);
            return 0;
        }
        double score = 0;
        Map<Integer, Integer> defenderDeathMap = deathSoliderMap.get(defendUserId);
        LoggerService.debug("calKillSoliderPoints userId :{},defenderDeathMap:{}", defendUserId,
                GameUtility.convertIntMapToStr(defenderDeathMap));

        ThreeKingdomAct act = ThreeKingdomCenterService.instance.findThreeKingdomAct(activityId);
        int warType = 1;// 是小组赛还是积分赛
        if (act != null) {
            if (act.getActStatus().id() >= 2 && act.getActStatus().id() <= 6) {
                warType = 1;// 小组赛
            } else {
                warType = 2;// 积分赛
            }
        }

        for (Entry<Integer, Integer> entry : defenderDeathMap.entrySet()) {
            int gid = entry.getKey();
            if (GlobalType.isTitan(gid) || GlobalType.isFighter(gid)) {
                continue;
            }
            WarriorConf warriorConf = ConfigManager.getInstance().getWarriorConfMap().get(gid);
            int lv = warriorConf.getLevel();
            TKKillPointsConf killPointsConf = ConfigManager.getInstance().getTKKillPointsConfMap().get(lv + 1);
            if (killPointsConf == null) {
                LoggerService.error("calKillSoliderPoints killPointsConf is null gid:{}", gid);
            }
            double points = 0;
            if (warType == 1) {
                points = killPointsConf.getPoints1();
            } else {
                points = killPointsConf.getPoints2();
            }
            score += entry.getValue() * WarriorConfManager.getInstance().getWarriorPopulation(gid) * points;
            LoggerService.debug("calKillSoliderPoints gid :{},entryValue:{},points:{},score:{}", gid, entry.getValue(),
                    points, score);
        }
        ThreeKingdomUserActScore userActScore = ThreeKingdomCenterService.instance
                .findThreeKingdomUserActScore(warUser.getActivityId(), userId);
        userActScore.addScore((long) score);
        ThreeKingdomCenterService.instance.update(userActScore);

        return (int) score;
    }

    public Map<Integer, Integer> findSpyInfo(long warRealmId, long defAlliId) {
        Map<Integer, Integer> map = Maps.newConcurrentMap();
        List<ThreeKingdomSpyInfo> infos = this.storageManager.getMysqlStorageProvider().getDbTool().findBy(
                ThreeKingdomSpyInfo.class, new String[]{"war_realm_id", "def_alli_id"},
                new Object[]{warRealmId, defAlliId});
        for (ThreeKingdomSpyInfo i : infos) {
            map.put(i.getNodeId(), 1);
        }
        return map;
    }

    public ThreeKingdomSpyInfo createSpyInfo(ThreeKingdomWarNode node) {
        ThreeKingdomSpyInfo info = new ThreeKingdomSpyInfo();
        info.setWarId(node.getWarId());
        info.setWarRealmId(node.getWarRealmId());
        info.setDefAlliId(node.getDefAlliId());
        info.setNodeId(node.getNodeId());
        info.setSoliders(node.getNewSoliders().size() != 0 ? node.getNewSoliders() : node.getOldSoliders());
        info.setTechs(node.getTechs());
        info.setSpyTime(Time.nowInt());
        info.setItemId(node.getItemId());
        info.setItemLevel(0);
        info.setBuffList(node.getBuffList());
        info.setPower(node.getPower());
        this.create(info);
        return info;
    }

    public ViewTKSpy viewSpyActive(ThreeKingdomSpyInfo info, int count, int curCount, ThreeKingdomUserInfo userInfo,
                                   ThreeKingdomAlliInfo alliInfo, long actId, long spyUser, int spyNeed, int inheritCount, int focusCount) {
        ViewTKSpy view = new ViewTKSpy();
        view.techs = info.getTechs();
        view.solider = GameUtility.convertMapToIntList(info.getSoliders());
        view.power = info.getPower();
        view.spyTimes = info.getSpyTime();
        view.spyTotalTimes = count;
        view.spyCount = curCount;
        view.spyNeed = spyNeed;
        if (userInfo != null) {
            view.icon = userInfo.getSystemIcon();
            view.customIcon = userInfo.getCustomIcon();
            view.name = userInfo.getName();
            view.serverId = userInfo.getServerId();
            view.userId = userInfo.getId();
        }
        if (alliInfo != null) {
            view.alliShortName = alliInfo.getShortName();
        }
        if (info.getItemId() != 0) {
            view.itemBuffs = Lists.newArrayList();
            view.itemBuffs.add(info.getItemId());
            view.itemBuffs.add(info.getItemLevel());
        }
        view.buffList = info.getBuffList();
        ThreeKingdomInspire inspire = this.findTKInspire(actId, alliInfo.getId());
        if (inspire != null) {
            view.inspire = inspire.getBuffActiveLevel();
            view.destroy = inspire.getDebuffActiveLevel();
        }
        view.spyUser = spyUser;
        view.inheritCount = inheritCount;
        view.focusCount = focusCount;
        return view;
    }

    public void create(ThreeKingdomSpyInfo info) {
        this.storageManager.create(info);
    }

    /**
     * 生成3个不同gid的buff
     *
     * @param diceGid
     * @return
     */
    public List<Integer> refreshDiceBuffs(int diceGid) {
        Map<Integer, TKDiceBuffConf> tkDiceBuffConfs = ConfigManager.getInstance().getTkDiceBuffConfMap();
        List<Integer> resultGids = Lists.newArrayList();

        for (int i = 0; i < 3; i++) {
            RandomElementFactory<TKDiceBuffConf> randoms = new RandomElementFactory<TKDiceBuffConf>();
            for (TKDiceBuffConf conf : tkDiceBuffConfs.values()) {
                if (diceGid == 1) {
                    if (conf.getWeight1() > 0 && !resultGids.contains(conf.getGid())) {
                        randoms.add(conf, conf.getWeight1());
                    }
                } else if (diceGid == 2) {
                    if (conf.getWeight2() > 0 && !resultGids.contains(conf.getGid())) {
                        randoms.add(conf, conf.getWeight2());
                    }
                }
            }
            TKDiceBuffConf randdomConf = randoms.get();
            resultGids.add(randdomConf.getGid());
        }

        return resultGids;
    }

    public void saveFirstFinalRankData(ThreeKingdomActivityConf  actConf, int period){
        for(Integer serverGroupId : actConf.getServerGroupMap().keySet()) {
            List<Map> rankList = queryThreeKingdomFinalRankList(actConf.getId(), serverGroupId);
            int i = 0;
            for(Map resultItem:rankList){
                ThreeKingdomFinalRankData finalRankData = new ThreeKingdomFinalRankData();
                finalRankData.setAllianceId(((Number) resultItem.get("id")).longValue());
                finalRankData.setServerId(((Number) resultItem.get("server_id")).intValue());
                finalRankData.setShortName((String) resultItem.get("short_name"));
                finalRankData.setName((String) resultItem.get("name"));
                finalRankData.setCommonRankIndex( i + 1);
                i++;
                finalRankData.setCommnRankScore(((Number) resultItem.get("s")).longValue());
                finalRankData.setMemberCount( ((Number) resultItem.get("member_count")).intValue());
                finalRankData.setPower( ((Number) resultItem.get("power")).longValue());
                String flag = (String) resultItem.get("flag");
                long customFlag = ((Number) resultItem.get("custom_flag")).longValue();
                int customFlagEffect = ((Number) resultItem.get("custom_flag_effect")).intValue();
                finalRankData.setFlag( this.getAllianceCustomFlagStr(flag, customFlag, customFlagEffect));

                finalRankData.setFinalGroupId(((Number) resultItem.get("final_group_id")).intValue());

                finalRankData.setActId(actConf.getId());
                finalRankData.setServerGroupId(serverGroupId);
                finalRankData.setPeriod(period);
                this.storageManager.create(finalRankData);
            }
        }
    }

    public String getAllianceCustomFlagStr(String flag, long customFlag, int customFlagEffect) {
        if (customFlag != AllianceInfo.NoCustomFlag) {
            int flagEffect = customFlagEffect == AllianceInfo.NoCustomFlagEffect ? AllianceInfo.DefaultFlagEffect
                    : customFlagEffect;
            return flag + ";" + customFlag + "," + flagEffect;
        }
        return flag;
    }

    public List<Map> queryThreeKingdomFinalRankList(Long actId, int serverGroup) {
        String sql = "SELECT alli.id as id, grade.server_id as server_id, alli.short_name as short_name,alli.name as name,grade.final_score as s,"
                + "alli.member_count as member_count, alli.power as power,alli.flag as flag,alli.custom_flag as custom_flag,grade.final_group_id as final_group_id, "
                + "alli.custom_flag_effect as custom_flag_effect FROM " + ThreeKingdomGrade.EntryTableName + " grade, "
                + ThreeKingdomAlliInfo.EntryTableName + " alli " + "where grade.alli_id = alli.id and grade.act_id = "
                + actId + " and grade.alli_group = " + serverGroup + " and grade.grade = "
                + GameEnums.ThreeKingdomActAlliGrade.Point.id() + " order by final_score desc";
        com.camelgames.doomsdayserver.service.LoggerService.debug("queryThreeKingdomFinalRankList sql:{}", sql);
        List<Map> resultMap = this.getDbTool().getList(sql, new Object[] {});
        return resultMap;
    }

    
    public List<ThreeKingdomWarAdjust> findWarAdjustsByWarId(long warId) {
        return this.dbTool.findBy(ThreeKingdomWarAdjust.class, "war_id", warId);
    }

    public ThreeKingdomWarAdjust findWarAdjustByAllianceId(long warId, long allianceId) {
        List<ThreeKingdomWarAdjust> adjusts = findWarAdjustsByWarId(warId);
        for (ThreeKingdomWarAdjust adjust : adjusts) {
            if (adjust.getAllianceId() == allianceId) {
                return adjust;
            }
        }
        return null;
    }
    
    public void createWarAdjusts(long warId) {
    	List<ThreeKingdomWarRealm> warRealms = findWarRealmsByWarId(warId);
    	List<Long> allianceIds = Lists.newArrayList();
    	Map<Long, Integer> alliancePowerMap = Maps.newHashMap();
    	for(ThreeKingdomWarRealm warRealm : warRealms) {
    		allianceIds.add(warRealm.getAttAllianceId());
    	}
    	int maxPower = 0;
    	for(long allianceId : allianceIds) {
    		for(ThreeKingdomWarRealm warRealm : warRealms) {
    			int defendUserCount = 0;
    			if(warRealm.getAttAllianceId() != allianceId) {
    				List<ThreeKingdomWarNode> warNodes = ThreeKingdomNodeManager.instance.findDefendNodes(warRealm.getId(), allianceId);
    				int power = 0;
    				for(ThreeKingdomWarNode warNode : warNodes) {
    					if(warNode.getDefUserId() > 0 && warNode.getItemId() != GlobalType.tkMirrorItem.id()) {
    						power += warNode.getPower();
    						defendUserCount++;
    					}
    				}
    				if(defendUserCount > 0) {
    					power = power/defendUserCount;
    				}
    				
    				alliancePowerMap.put(allianceId, power);
    				if(power > maxPower) {
    					maxPower = power;
    				}
    				LoggerService.debug("createAllianceAdjusts warId : {}, allianceId :{},power:{},maxPower:{}",warId,allianceId,power,maxPower);
    				break;
    			}
    		}
    	}
    	LoggerService.debug("createWarAdjusts warId : {}, alliancePowerMap :{},maxPower:{}",warId,alliancePowerMap,maxPower);
    	
    	for(long allianceId : allianceIds) {
    		double a = ((double)maxPower*2)/((double)(maxPower+alliancePowerMap.get(allianceId))) - 1d;
    		double b = GlobalConf.instance.getNewgvgReviseNumber() / 100d;
    		double m = Math.pow(a, b);
    		int adjust = Math.min((int)(m*1000), GlobalConf.instance.getNewgvgReviseLimit());
    		LoggerService.debug("createWarAdjusts11 warId : {}, allianceId : {}, a:{},b:{},m :{},adjust:{}",warId,allianceId,a,b,m,adjust);
    		
    		ThreeKingdomWarAdjust threeKingdomWarAdjust = new ThreeKingdomWarAdjust();
    		threeKingdomWarAdjust.setWarId(warId);
    		threeKingdomWarAdjust.setAllianceId(allianceId);
    		threeKingdomWarAdjust.setAdjust(adjust);
            threeKingdomWarAdjust.setPower(alliancePowerMap.get(allianceId));
            threeKingdomWarAdjust.setPowerBase(maxPower);
    		
    		createWarAdjust(threeKingdomWarAdjust);
    	}
    }
    
    public int getAllianceAdjust(long warId,long allianceId,long userId) {
        if (!ValleywarSystemConfigService.instance.isTKPowerAdjustOpen()) {
            return 0;
        }
    	ThreeKingdomWarAdjust warAdjust = findWarAdjustByAllianceId(warId, allianceId);
    	if(warAdjust == null) {
    		LoggerService.error("getAllianceAdjust null warId:{},allianceId:{}",warId,allianceId);
    		return 0;
    	}
        long maxPower = warAdjust.getPowerBase();
        long power = warAdjust.getPower();
        if (maxPower == 0 || power == 0) {
            return warAdjust.getAdjust();
        }
        int reviseNumber = ValleywarSystemConfigService.instance.getTKReviseNumber();
        int reviseLimit = ValleywarSystemConfigService.instance.getTKReviseLimit();
        double a = ((double) maxPower * 2) / ((double) (maxPower + power)) - 1d;
        double b = reviseNumber / 100d;
        double m = Math.pow(a, b);
        ThreeKingdomWar war = ThreeKingdomCenterService.instance.findWar(warId);
        ThreeKingdomDefendFormation userDefendFormation = ThreeKingdomFormationService.instance.findUserFormation(allianceId,
    			war.getActId(), userId);
        LoggerService.debug("getAllianceAdjust11 warId:{},allianceId:{},actId:{},userId:{} ",warId,allianceId,war.getActId(),userId);
        int userPower = userDefendFormation.getPower();
        int temp1 = (int) (m * 1000);
        double temp2 = Math.pow((power*1.2d)/userPower, 3);
        double temp3 = Math.min(1, temp2);
        
        int adjust = Math.min((int)(temp1*temp3), reviseLimit);
        LoggerService.debug("getAllianceAdjust warId:{},allianceId:{},userId:{},a:{},b:{},m:{},temp2:{},temp3:{},adjust:{}",warId,allianceId,userId,a,b,m,temp2,temp3,adjust);
        
    	return adjust;
    }
}
