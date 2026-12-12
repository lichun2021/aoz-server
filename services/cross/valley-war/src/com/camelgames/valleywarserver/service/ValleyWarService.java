package com.camelgames.valleywarserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.ValleyActAlliGrade;
import com.camelgames.doomsdayserver.GameEnums.ValleyActStatus;
import com.camelgames.doomsdayserver.GameEnums.ValleyWarMail;
import com.camelgames.doomsdayserver.GameEnums.ValleyWarlog;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf.PreGroup;
import com.camelgames.doomsdayserver.bean.mail.PvpMail;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.valleywar.GVGConfManager;
import com.camelgames.doomsdayserver.configs.valleywar.GvgItemConf;
import com.camelgames.doomsdayserver.configs.valleywar.GvgKillPointsConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar.RPCValleyWarAttack;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendAlliInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendUserInfo;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAct;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyActServer;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAlliInfo;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyBattleLog;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyBattleReport;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyFormation;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyGrade;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyItemTakeEffect;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyUserInfo;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWar;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarAdjust;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarFormationLog;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarInspire;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarNode;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarRetreatItem;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarSpyInfo;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarUseItemLog;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarUser;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarUserActScore;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarSpy;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.camelgames.valleywarserver.GameStorageManager;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;

import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class ValleyWarService {

    public static ValleyWarService instance;

    protected GameStorageManager storageManager;
    JdbcDBTool dbTool;
    private Map<Long, ValleyWarActivityConf> confMap = Maps.newConcurrentMap();

    private Map<String, Integer> useItemLimit = Maps.newConcurrentMap();

    public ValleyWarService() {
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

    public ValleyUserInfo findUser(long userId) {
        return this.storageManager.get(ValleyUserInfo.class, userId);
    }

    public ValleyAlliInfo findAlli(long alliId) {
        return this.storageManager.get(ValleyAlliInfo.class, alliId);
    }

    public void create(ValleyWarSpyInfo info) {
        this.storageManager.create(info);
    }

    public void update(ValleyGrade grade) {
        this.storageManager.update(grade);
    }

    public ValleyAct findValleyAct(long activityId) {
        ValleyAct act = this.storageManager.get(ValleyAct.class, activityId);
        return act;
    }

    public void create(ValleyAct act) {
        this.storageManager.create(act);
    }

    public void update(ValleyAct act) {
        this.storageManager.update(act);
    }

    public void create(ValleyBattleLog log) {
        this.storageManager.create(log);
    }

    public void create(ValleyWarFormationLog log) {
        this.storageManager.create(log);
    }

    public void create(ValleyWarRetreatItem item) {
        this.storageManager.create(item);
    }
    
    public void createValleyItemTakeEffect(ValleyItemTakeEffect itemEffect) {
        this.storageManager.create(itemEffect);
    }

    public ValleyBattleReport findById(long id) {
        return storageManager.get(ValleyBattleReport.class, id);
    }

    public List<ValleyWarUseItemLog> findValleyWarUseItemLog(long userId) {
        return storageManager.query(ValleyWarUseItemLog.class, userId);
    }

    public void update(ValleyWarUseItemLog log) {
        this.storageManager.update(log);
    }

    public void create(ValleyWarUseItemLog log) {
        this.storageManager.create(log);
    }
    
    public List<ValleyWarInspire> findValleyWarInspire(long activityId) {
        return this.storageManager.query(ValleyWarInspire.class, activityId);
    }
    
    public void create(ValleyWarInspire inspire) {
        this.storageManager.create(inspire);
    }
    
    public void update(ValleyWarInspire inspire) {
        this.storageManager.update(inspire);
    }
    
    public ValleyWarInspire findValleyWarInspire(long activityId, long allianceId) {
        List<ValleyWarInspire> lst = findValleyWarInspire(activityId);
        for (ValleyWarInspire inspire : lst) {
            if (inspire.getAllianceId() == allianceId) {
                return inspire;
            }
        }
        return null;
    }
    
    public void createWarAdjust(ValleyWarAdjust warAdjust) {
        this.storageManager.create(warAdjust);
    }
    
    /**
     * 按战力排序
     * 
     * @param allianceIdList
     * @return
     */
    public List<Long> sortAllianceByPower(List<Long> allianceIdList) {
        List<Long> list = Lists.newArrayList();
        if (!allianceIdList.isEmpty()) {
            list = this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + ValleyAlliInfo.EntryTableName + " where id in (" + GameUtility
                    .convertListToString(allianceIdList) + ") order by power desc", Long.class);
        }
        return list;
    }


    /**
     * 取当前等级的所有联盟Id
     * 
     * @param actId
     * @param grade
     * @return
     */
    public List<Long> getPreAlliancId(Long actId, int grade, int index) {
        List<Long> list = this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select alli_id from " + ValleyGrade.EntryTableName + " where act_id = " + actId
                + " and grade = " + grade + " and alli_group = " + index + " order by final_group_id asc", Long.class);
        return list;
    }

    public Map<Long, ValleyGrade> getValleyGradeMap(long actId, List<Long> allianceIdList) {
        List<ValleyGrade> list = this.storageManager.query(ValleyGrade.class, actId);
        Map<Long, ValleyGrade> valleyGradeMap = Maps.newConcurrentMap();
        for (ValleyGrade info : list) {
            if (allianceIdList.contains(info.getAllianceId())) {
                valleyGradeMap.put(info.getId(), info);
            }
        }
        return valleyGradeMap;
    }

    public List<Long> queryValleyRankList(Long actId, int groupId, List<Long> stList, int serverGroup) {
        String sql = "select c.id from (select id, sum(s) as s, sum(m) m, sum(l) l from (select att_alli_id as id, atk_score as s,atk_member_count as m,atk_lost_count as l from " + ValleyWar.EntryTableName
                + " where group_id = " + groupId + " and alli_group = " + serverGroup + " and act_id = " + actId + " and start_time in ( "  + GameUtility.convertListToString(stList) +" )) b group by id) c, " 
                + ValleyAlliInfo.EntryTableName +" v where c.id=v.id order by s desc, c.m asc, c.l asc, power desc, id desc;";
        List<Long> list = this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList(sql, Long.class);
        return list;
    }

    public void tryUpdate(ViewLegendUserInfo viewUser, ViewLegendAlliInfo viewAlli) {
        ValleyUserInfo user = this.findUser(viewUser.id);
        if (user == null) {
        	LoggerService.debug("tryUpdate viewUser user :{}",viewUser.id);
            user = new ValleyUserInfo();
            user.fill(viewUser);
            this.storageManager.create(user);
        } else {
            user.fill(viewUser);
            this.storageManager.update(user);
        }

        ValleyAlliInfo alli = this.findAlli(viewAlli.id);
        if (alli == null) {
            alli = new ValleyAlliInfo();
            alli.fillData(viewAlli);
            this.storageManager.create(alli);
        } else {
            alli.fillData(viewAlli);
            this.storageManager.update(alli);
        }
    }

    public ValleyActServer findValleyActServer(long activityId, int serverId) {
        List<ValleyActServer> list = this.storageManager.query(ValleyActServer.class, activityId);
        for (ValleyActServer l : list) {
            if (l.getServerId() == serverId) {
                return l;
            }
        }
        return null;
    }

    public void createValleyAct(ValleyWarActivityConf actConf, List<Integer> serverIds) {
        ValleyAct act = this.findValleyAct(actConf.getId());
        if (act == null) {
            act = new ValleyAct();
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
            for (int i = 0; i < 10; i++) {
                finalStageDays.add(time);
                time += actConf.getFinalsHours();
            }
            act.setFinalStageDays(finalStageDays);
            act.setEndTime(time);
            act.setEndviewTime(act.getEndTime() + actConf.getResultHours());
            this.storageManager.create(act);
        }
        for (int serverId : serverIds) {
            ValleyActServer svr = this.findValleyActServer(act.getActId(), serverId);
            if (svr == null) {
                svr = new ValleyActServer();
                svr.setActId(act.getActId());
                svr.setServerId(serverId);
                this.storageManager.create(svr);
            }
        }
    }

    public ViewUserSimple toViewUser(long userId) {
        ValleyUserInfo user = this.findUser(userId);
        if (user != null) {
            ViewUserSimple view = new ViewUserSimple();
            view.id = user.getId();
            view.name = user.getName();
            view.language = user.getLanguage().id();
            view.icon = user.getSystemIcon();
            view.customIcon = user.getCustomIcon();
            view.serverId = user.getServerId();
            view.kingdomMemberGidSimple = user.getKingdomMemberGid();
            view.iconBox = user.getIconBox();
            ValleyAlliInfo alliance = this.findAlli(user.getAllianceId());
            if (alliance != null) {
                view.allianceId = alliance.getId();
                view.allianceFullName = alliance.getName();
                view.allianceShortName = alliance.getShortName();
                view.allianceFlag = alliance.getFlag();
            }

            return view;
        }
        return null;
    }

    public ViewAlliance toViewAlli(long allianceId) {
        ValleyAlliInfo alliance = this.findAlli(allianceId);
        if (alliance != null) {
            ViewAlliance view = new ViewAlliance();
            view.id = alliance.getId();
            view.serverId = alliance.getServerId();
            view.name = alliance.getName();
            view.shortName = alliance.getShortName();
            view.flag = alliance.getAllianceCustomFlagStr();
            view.power = alliance.getPower();
            view.memberCount = alliance.getMemberCount();
            view.betTotalMojo = 0;
            view.betMojo = 0;
            return view;
        }
        return null;
    }

    public void refreshValleyAlliInfo(List<ViewLegendAlliInfo> list) {
        for (ViewLegendAlliInfo info : list) {
            ValleyAlliInfo alli = this.findAlli(info.id);
            if (alli == null) {
                alli = new ValleyAlliInfo();
                alli.fillData(info);
                this.storageManager.create(alli);
            } else {
                alli.fillData(info);
                this.storageManager.update(alli);
            }
        }
    }

    /**
     * 联盟分组
     */
    public Multimap<Integer, Long> grouping(List<Long> allianceIdList, int groupSize) {
        Multimap<Integer, Long> groupMap = ArrayListMultimap.create();
        if (allianceIdList.size() == 32) { // 32强 分4组
            List<Long> aaa = Lists.newArrayList();
            for (Long id : allianceIdList) {
                if (aaa.contains(id)) {
                    LoggerService.error("aaa :" + id);
                } else {
                    aaa.add(id);
                }
            }
            List<Long> list = sortAllianceByPower(allianceIdList);
            LoggerService.debug("list :" + list.size());
            List<Long> topFour = list.subList(0, 4);
            LoggerService.debug("topFour :" + topFour.size());
            List<Long> fifthToEighth = Lists.newArrayList();
            fifthToEighth.addAll(list.subList(4, 8));
            LoggerService.debug("fifthToEighth :" + fifthToEighth.size());
            List<Long> other = Lists.newArrayList();
            other.addAll(list.subList(8, list.size()));

            for (int i = 0; i < 4; i++) {
                Collections.shuffle(topFour);
                groupMap.put(i, topFour.remove(0));
            }
            for (int i = 0; i < 4; i++) {
                Collections.shuffle(fifthToEighth);
                groupMap.put(i, fifthToEighth.remove(0));
            }
            for (int i = 0; i < 4; i++) {
                for (int y = 0; y < 6; y++) {
                    Collections.shuffle(other);
                    LoggerService.debug("other :" + other.size());
                    groupMap.put(i, other.remove(0));

                }
            }
        } else if (allianceIdList.size() == 8) {
            List<Long> list = sortAllianceByPower(allianceIdList);
            List<Long> topFour = list.subList(0, 4);
            List<Long> fifthToEighth = Lists.newArrayList();
            fifthToEighth.addAll(list.subList(4, 8));
            for (int i = 0; i < 4; i++) {
                Collections.shuffle(topFour);
                groupMap.put(i, topFour.remove(0));
            }
            for (int i = 0; i < 4; i++) {
                Collections.shuffle(fifthToEighth);
                groupMap.put(i, fifthToEighth.remove(0));

            }
        } else {
            List<Long> list = sortAllianceByPower(allianceIdList);
            List<List<Long>> groups = preGroupAlliance(list, groupSize);
            LoggerService.debug("ValleyWarService ============= groups {}", groups.toString());
            int lvSize = groups.size();
            for (int i = 0; i < lvSize; i++) {
                List<Long> lvList = groups.get(i);
                Collections.shuffle(lvList);
                for (int j = 0; j < groupSize; j++) {
                    groupMap.put(j, lvList.get(j));
                }
            }
            LoggerService.debug("ValleyWarService ============= groupMap {}", groupMap.toString());
        }
        return groupMap;
    }
    
    // 按战力分成9档
    private List<List<Long>> preGroupAlliance(List<Long> allianceIdList, int groupSize) {
        List<List<Long>> ret = Lists.newArrayList();
        int size =  allianceIdList.size() / groupSize; // 9
        for (int i = 0; i < size; i++) {
            ret.add(Lists.newArrayList());
        }
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < groupSize; j++) {
                ret.get(i).add(allianceIdList.get(i * groupSize + j));
            }
        }
        return ret;
    }

    /**
     * 淘汰赛第一轮晋级名单
     * @param act
     * @param conf
     * @param serverGroup
     * @return Map<rank, List<ValleyGrade>>
     */
    public Map<Integer, List<ValleyGrade>> finalPromotion(ValleyAct act, ValleyWarActivityConf conf, int serverGroup) {
        Map<Integer, List<ValleyGrade>> gradeRanks = Maps.newHashMap();
        List<Long> preTopN = Lists.newArrayList();
        List<Long> stList = Lists.newArrayList();
        int groupSize = conf.getGroupSize();
        stList.addAll(act.getGroupStageDays());
        for (int i = 0; i < groupSize; i++) {
            List<Long> list = queryValleyRankList(act.getActId(), i, stList, serverGroup);
            LoggerService.debug("finalPromotion group {} list {}", i, list.toString());
            preTopN = list.subList(0, conf.getPreTopN());
            LoggerService.debug("finalPromotion group {} preTopN {}", i, preTopN.toString());
            Map<Long, ValleyGrade> grades = updateValleyGrade(act.getActId(), ValleyActAlliGrade.Top32.id(), preTopN);
            LoggerService.debug("finalPromotion updateValleyGrade grade {}", grades.toString());
            for (int j = 0; j < preTopN.size(); j++) {
                List<ValleyGrade> gradeList = gradeRanks.getOrDefault(j, Lists.newArrayList());
                for (ValleyGrade grade : grades.values()) {
                    if (grade.getAllianceId() == preTopN.get(j)) {
                        gradeList.add(grade);
                        break;
                    }
                }
                gradeRanks.put(j, gradeList);
            }
        }
        LoggerService.debug("gradeRanks :" + gradeRanks.toString());
        return gradeRanks;
    }

    /**
     * 晋级
     */
    public List<Long> promotion(ValleyAct act, ValleyWarActivityConf conf, int serverGroup) {
        List<Long> preTopN = Lists.newArrayList();
        List<Long> gradeList = Lists.newArrayList();
        List<Long> stList = Lists.newArrayList();
        switch (act.getActStatus()) {
        case TOP32PREPARE:
            throw RPCExceptions.unknow("final 1 promotion error!");
        case TOP16PREPARE:
            for (int i = 0; i < 16; i++) {
                stList = Lists.newArrayList();
                stList.add(act.getFinalStageDays().get(1));
                List<Long> list = queryValleyRankList(act.getActId(), i, stList, serverGroup);
                preTopN = list.subList(0, 1);
                updateValleyGrade(act.getActId(), ValleyActAlliGrade.Top16.id(), preTopN);
                gradeList.addAll(preTopN);
            }
            break;
        case TOP8PREPARE:
            for (int i = 0; i < 8; i++) {
                stList = Lists.newArrayList();
                stList.add(act.getFinalStageDays().get(3));
                List<Long> list = queryValleyRankList(act.getActId(), i, stList, serverGroup);
                preTopN = list.subList(0, 1);
                updateValleyGrade(act.getActId(), ValleyActAlliGrade.Top8.id(), preTopN);
                gradeList.addAll(preTopN);
            }
            break;
        case TOP4PREPARE:
            for (int i = 0; i < 4; i++) {
                stList = Lists.newArrayList();
                stList.add(act.getFinalStageDays().get(5));
                List<Long> list = queryValleyRankList(act.getActId(), i, stList, serverGroup);
                preTopN = list.subList(0, 1);
                updateValleyGrade(act.getActId(), ValleyActAlliGrade.Top4.id(), preTopN);
                gradeList.addAll(preTopN);
            }
            break;
        case TOP2PREPARE:
            for (int i = 0; i < 2; i++) {
                stList = Lists.newArrayList();
                stList.add(act.getFinalStageDays().get(7));
                List<Long> list = queryValleyRankList(act.getActId(), i, stList, serverGroup);
                preTopN = list.subList(0, 1);
                updateValleyGrade(act.getActId(), ValleyActAlliGrade.Top2.id(), preTopN);
                gradeList.addAll(preTopN);
            }
            break;
        case RESULT:
            for (int i = 0; i < 1; i++) {
                stList = Lists.newArrayList();
                stList.add(act.getFinalStageDays().get(9));
                List<Long> list = queryValleyRankList(act.getActId(), i, stList, serverGroup);
                preTopN = list.subList(0, 1);
                updateValleyGrade(act.getActId(), ValleyActAlliGrade.Champion.id(), preTopN);
                gradeList.addAll(preTopN);
            }
            break;
        default:
            break;
        }
        return gradeList;

    }

    public void fillConfMap(ValleyWarActivityConf conf) {
        if (!confMap.containsKey(conf.getId())) {
            confMap.put(conf.getId(), conf);
        }
    }

    public Map<Long, ValleyWarActivityConf> getConfList() {
        return confMap;
    }

    public ValleyWarActivityConf getConf(Long actId) {
        return confMap.get(actId);
    }
    
    public void initValleyWarInspire(ValleyAct act, List<Long> allianceIdList) {
        for (long allianceId : allianceIdList) {
            ValleyWarInspire inspire = this.findValleyWarInspire(act.getActId(), allianceId);
            if (inspire == null) {
                inspire = new ValleyWarInspire();
                inspire.setActId(act.getActId());
                inspire.setAllianceId(allianceId);
                inspire.setInProgress(GVGConfManager.getInstance().inspireInitLv());
                inspire.setActive(Lists.newArrayList());
                this.create(inspire);
            } else {
                inspire.setInProgress(GVGConfManager.getInstance().inspireInitLv());
                inspire.setActive(Lists.newArrayList());
                inspire.setLastInspireTime(0);
                inspire.setInspireCount(0);
                this.update(inspire);
            }
        }
        
    }
    
    public void setValleyWarInspireActive(ValleyAct act) {
        List<ValleyWarInspire> lst = findValleyWarInspire(act.getActId());
        for (ValleyWarInspire inspire : lst) {
            inspire.setActive(Lists.newArrayList(inspire.getInProgress()));
            inspire.setInProgress(GVGConfManager.getInstance().inspireInitLv());
            inspire.setLastInspireTime(0);
            inspire.setInspireCount(0);
            this.update(inspire);
        }
    }

    /**
     * 淘汰赛匹配时，按照小组赛出线名次进行匹配：
     * 小组赛第一名匹配小组赛第四名
     * 小组赛第二名匹配小组赛第三名
     *
     * @param conf
     * @param act
     * @param gradeRanks
     */
    public void initFinalValleyGroup(ValleyWarActivityConf conf, ValleyAct act, Map<Integer, List<ValleyGrade>> gradeRanks) {
        RandomElementFactory<Integer> fac = ValleyWarManager.instance.getBattleSvrFac();
        // 取小组第一名，乱序，匹配小组第4名
        List<ValleyGrade> rank1 = gradeRanks.get(0);
        Collections.shuffle(rank1);
        List<ValleyGrade> rank4 = gradeRanks.get(3);
        Collections.shuffle(rank4);
        int group = 0;
        finalGrouping(conf, act, fac, rank1, rank4, group);
        List<ValleyGrade> rank2 = gradeRanks.get(1);
        Collections.shuffle(rank2);
        List<ValleyGrade> rank3 = gradeRanks.get(2);
        Collections.shuffle(rank3);
        group = 1;
        finalGrouping(conf, act, fac, rank2, rank3, group);

    }

    private void finalGrouping(ValleyWarActivityConf conf, ValleyAct act, RandomElementFactory<Integer> fac, List<ValleyGrade> rank1, List<ValleyGrade> rank2, int group) {
        for (int i = 0; i < rank1.size(); i++) {
            ValleyGrade grade1 = rank1.get(i);
            ValleyGrade grade2 = rank2.get(i);
            List<Long> alliList = Lists.newArrayList(grade1.getAllianceId(), grade2.getAllianceId());
            initValleyGroup(conf, act.getFinalStageDays().get(1), act.getFinalStageDays().get(2), alliList, fac, group);
            updateValleyGradeFinal(act.getActId(), group, alliList);
            group += 2;
        }
    }

    /**
     * 分组
     */
    public void initValleyGroup(ValleyWarActivityConf conf, ValleyAct act, List<Long> allianceIdList) {
        RandomElementFactory<Integer> fac = ValleyWarManager.instance.getBattleSvrFac();
        int group = 0;
        switch (act.getActStatus()) {
        case GROUP1:
            int groupSize = conf.getGroupSize();
            Multimap<Integer, Long> prepareMap = ValleyWarService.instance.grouping(allianceIdList, groupSize);
            LoggerService.debug("initValleyGroup2 map: " + prepareMap.size());
            for (Entry<Integer, Collection<Long>> ent : prepareMap.asMap().entrySet()) {
                int groupId = ent.getKey();
                List<Long> alliList = Lists.newArrayList(ent.getValue());
                LoggerService.debug("initValleyGroup childList : " + alliList);
                initPreValleyGroup(conf, act, alliList, fac, groupId);
                LoggerService.debug("initValleyGroup initPreValleyGroup end");
                updateValleyGradeGroup(act.getActId(), groupId, alliList);
            }
            break;
        case TOP32PREPARE:
            throw RPCExceptions.unknow("final 1 init group error");
        case TOP16PREPARE:
            group = 0;
            for (int i = 0; i < allianceIdList.size(); i += 2) {
                List<Long> alliList = Lists.newArrayList();
                alliList.add(allianceIdList.get(i));
                alliList.add(allianceIdList.get(i + 1));
                initValleyGroup(conf, act.getFinalStageDays().get(3), act.getFinalStageDays().get(4), alliList, fac, group);
                group += 1;
            }
            break;
        case TOP8PREPARE:
            group = 0;
            for (int i = 0; i < allianceIdList.size(); i += 2) {
                List<Long> alliList = Lists.newArrayList();
                alliList.add(allianceIdList.get(i));
                alliList.add(allianceIdList.get(i + 1));
                initValleyGroup(conf, act.getFinalStageDays().get(5), act.getFinalStageDays().get(6), alliList, fac, group);
                group += 1;
            }
            break;
        case TOP4PREPARE:
            group = 0;
            for (int i = 0; i < allianceIdList.size(); i += 2) {
                List<Long> alliList = Lists.newArrayList();
                alliList.add(allianceIdList.get(i));
                alliList.add(allianceIdList.get(i + 1));
                initValleyGroup(conf, act.getFinalStageDays().get(7), act.getFinalStageDays().get(8), alliList, fac, group);
                group += 1;
            }
            break;
        case TOP2PREPARE:
            group = 0;
            for (int i = 0; i < allianceIdList.size(); i += 2) {
                List<Long> alliList = Lists.newArrayList();
                alliList.add(allianceIdList.get(i));
                alliList.add(allianceIdList.get(i + 1));
                initValleyGroup(conf, act.getFinalStageDays().get(9), act.getFinalStageDays().get(9) + conf.getFinalsHours(), alliList, fac, group);
                group += 1;
            }
            break;
        default:
            break;
        }
    }

    private void initValleyGroup(ValleyWarActivityConf actConf, Long startTime, Long endTime, List<Long> alliList, RandomElementFactory<Integer> fac, int group) {
        Assertion.isTrue(alliList.size() == 2, RPCErrorType.ErrorDataError, "group 32 act {} alli size not 2", actConf.getId());
        ValleyWarManager.instance.createValleyWar(actConf, startTime, endTime, alliList.get(0), alliList.get(1), fac, group);
        ValleyWarManager.instance.createValleyWar(actConf, startTime, endTime, alliList.get(1), alliList.get(0), fac, group);
    }

    /**
     * 小组赛分组
     *
     * @param alliList
     */
    public void initPreValleyGroup(ValleyWarActivityConf actConf, ValleyAct act, List<Long> alliList, RandomElementFactory<Integer> fac, int group) {
        Map<Integer, PreGroup> preGroupMap = actConf.getPreGroupMap();
        for (int i = 0; i < alliList.size(); i++) {
            Long attAlliId = alliList.get(i);
            PreGroup groupconf = preGroupMap.get(i + 1);
            List<List<Integer>> pre = groupconf.getPre();
            for (int j = 0; j < pre.size(); j++) {
                if (j + 1 < act.getGroupStageDays().size()) {
                    long startTime = act.getGroupStageDays().get(j + 1);
                    for (int index : pre.get(j)) {
                        Long defAlliId = alliList.get(index - 1);
                        ValleyWarManager.instance.createValleyWar(actConf, startTime, startTime + actConf.getGroupHours(), attAlliId, defAlliId, fac, group);
                        ValleyWarNodeManager.instance.initValleyAllianceNodes(actConf,defAlliId);
                    }
                }
            }
        }
    }
//
    public void refValleyWarNode(ValleyWarActivityConf actConf, ValleyAct act) {
        long startTime = 0l;
        ValleyActStatus status = act.getActStatus();
        long now = Time.nowLong();
        if (act.inGroupStage(now)) {
            startTime = act.getGroupStageDays().get(status.id() - ValleyActStatus.GROUP1.id());
        }
        if (act.inFinalStage(now)) {
            startTime = act.getFinalStageDays().get(status.id() - ValleyActStatus.TOP32PREPARE.id());
        }
        if (startTime > 0) {
            List<Long> warIds = ValleyWarService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("SELECT id FROM " + ValleyWar.EntryTableName
                    + " where act_id=" + act.getActId() + " and start_time=" + startTime, Long.class);
            List<ValleyWar> wars = Lists.newArrayList();
            for (long warId : warIds) {
            	ValleyWar war = ValleyWarManager.instance.findWar(warId);
                ValleyWarNodeManager.instance.createValleyWarNode(actConf, war);
                wars.add(war);
            }
            for (long warId : warIds) {
                ValleyWar war = ValleyWarManager.instance.findWar(warId);
                List<ValleyFormation> formations = ValleyFormationService.instance.findFormationsByDbTool(war.getDefAllianceId(), actConf.getId());
                for (ValleyFormation vf : formations) {
                	if(vf.getUseUser() > 0 && vf.getItemId() > 0) {
                		ValleyUserInfo userInfo = ValleyUserManager.instance.findUser(vf.getUseUser());
                		if(userInfo != null) {
                			GvgItemConf itemConf = ConfigManager.getInstance().getGvgItemConfMap().get(vf.getItemId());
                			ValleyItemTakeEffect valleyItemTakeEffect = new ValleyItemTakeEffect(act.getActId(), vf.getUseUser(), Time.nowLong(), userInfo.getServerId(), act.getActStatus().id(), vf.getItemId(), itemConf.getPoints(),warId);
                			ValleyAlliInfo alliInfo = ValleyWarService.instance.findAlli(war.getAttAllianceId());
                			if(alliInfo != null) {
                				valleyItemTakeEffect.setAttkServerId(alliInfo.getServerId());
                				valleyItemTakeEffect.setAttkAllianceName(alliInfo.getName());
                				valleyItemTakeEffect.setAttkAllianceShortName(alliInfo.getShortName());
                			}
                			ValleyWarService.instance.createValleyItemTakeEffect(valleyItemTakeEffect);
                		}
                	}
                    vf.setUseUser(0);
                    vf.setItemId(0);

                    ValleyFormationService.instance.updateFormationByDbTool(vf);
                }
                
                ValleyWarService.instance.createWarAdjusts(war,wars);
            }
        }
    }

    public ValleyWarSpyInfo creatValleySpy(ValleyWarNode node) {
        ValleyWarSpyInfo info = new ValleyWarSpyInfo();
        info.setWarId(node.getWarId());
        info.setNodeId(node.getNodeId());
        info.setAllianceId(node.getAlliId());
        info.setUserId(node.getUserId());
        info.setSoliders(node.getNewSoliders().size() != 0 ? node.getNewSoliders() : node.getOldSoliders());
        info.setTechs(node.getTechs());
        info.setSpyTime(Time.nowInt());
        info.setItemId(node.getItemId());
        info.setItemLevel(node.getItemLevel());
        info.setBuffList(node.getBuffList());
        info.setPower(node.getPower());
        this.create(info);
        return info;
    }

    public void updateValleyGradeGroup(long actId, int groupId, List<Long> allianceIdList) {
        Map<Long, ValleyGrade> gradeMap = getValleyGradeMap(actId, allianceIdList);
        for (ValleyGrade grade : gradeMap.values()) {
            grade.setGroupId(groupId);
            this.update(grade);
        }
    }

    public void updateValleyGradeFinal(long actId, int groupId, List<Long> allianceIdList) {
        Map<Long, ValleyGrade> gradeMap = getValleyGradeMap(actId, allianceIdList);
        for (ValleyGrade grade : gradeMap.values()) {
            grade.setFinalGroupId(groupId);
            this.update(grade);
        }
    }

    public Map<Long, ValleyGrade> updateValleyGrade(long actId, int grade, List<Long> allianceIdList) {
        Map<Long, ValleyGrade> gradeMap = getValleyGradeMap(actId, allianceIdList);
        for (ValleyGrade vGrade : gradeMap.values()) {
            vGrade.setGrade(grade);
            this.update(vGrade);
        }
        return gradeMap;
    }

    public void valleyBattleLog(RPCValleyWarAttack.Response response, ValleyWarNode warNode, int attackerLostPower, int defenderLostPower, int attackerOldPower, boolean allDeath, PvpMail pvpMail, int atkWinCount) {
        ValleyAlliInfo attAlli = ValleyAlliManager.instance.findAlli(response.innerReq.viewAlli.id);
        ValleyUserInfo attUser = ValleyUserManager.instance.findUser(response.innerReq.userId);

//        if (response.innerReq.itemId != null) {
//            GvgItemConf itemConf = ConfigManager.getInstance().getGvgItemConfMap().get(response.innerReq.itemId);
//            this.creatBattleItemLog(response.innerReq.userId, response.innerReq.warId, response.innerReq.nodeId, itemConf);
//        }

        ValleyAlliInfo defAlli = ValleyAlliManager.instance.findAlli(warNode.getAlliId());
        ValleyBattleLog logs = new ValleyBattleLog();
        logs.setWarId(response.innerReq.warId);
        logs.setNodeId(response.innerReq.nodeId);
        logs.setAttAlliShortName(attAlli.getShortName());
        logs.setAttUserId(attUser.getId());
        logs.setAttUserName(attUser.getName());
        logs.setAttServerId(attAlli.getServerId());
        logs.setAttackerSystemIcon(attUser.getSystemIcon());
        logs.setAttackerCustomIcon(attUser.getCustomIcon());
        logs.setAttkIconBox(attUser.getIconBox());
        
        logs.setDefAlliShortName(defAlli.getShortName());
        if (warNode.getUserId() != 0) {
            ValleyUserInfo defUser = ValleyUserManager.instance.findUser(warNode.getUserId());
            logs.setDefUserId(warNode.getUserId());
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
        if (warNode.getItemId() != 0) {
            logs.setItemId(warNode.getItemId());
            logs.setItemLevel(warNode.getItemLevel());
        }
        logs.setAttackerOldPower(attackerOldPower);
        logs.setAttackerLostPower(attackerLostPower);
        logs.setDefenderLostPower(defenderLostPower);
        if(allDeath) {
        	logs.setAttackerDie(1);
        }
        
        logs.setData(pvpMail);
        logs.setWinCount(atkWinCount);

        this.create(logs);

    }

    public ViewValleyWarSpy viewSpyActive(ValleyWarSpyInfo info, int count, int curCount, ValleyUserInfo userInfo, ValleyAlliInfo alliInfo, long actId, long spyUser) {

        ViewValleyWarSpy view = new ViewValleyWarSpy();
        view.techs = info.getTechs();
        view.solider = GameUtility.convertMapToIntList(info.getSoliders());
        view.power = info.getPower();
        view.spyTimes = info.getSpyTime();
        view.spyTotalTimes = count;
        view.spyCount = curCount;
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
        ValleyWarInspire inspire = ValleyWarService.instance.findValleyWarInspire(actId, alliInfo.getId());
        if(inspire != null) {
        	view.inspire = inspire.getActiveLevel();
        }
        view.spyUser = spyUser;
        return view;
    }
    
    public void checkAttack(RPCValleyWarAttack.Request request) {
        long userId = request.userId;
        long alliId = request.viewAlli.id;
        long warId = request.warId;
        int nodeId = request.nodeId;
        

        ValleyWar war = ValleyWarManager.instance.findWar(warId);
        Assertion.notNull(war, RPCErrorType.ErrorDataError, "user %d war %d is null", userId, warId);
        Assertion.isTrue(war.inFight(), RPCErrorType.ErrorDataError, "user %d war %d not in fight", userId, warId);
        Assertion.isTrue(war.getAttAllianceId() == alliId, RPCErrorType.ErrorDataError, "user %d war %d not in atk alli %d", userId, warId, alliId);

        ValleyWarNode defUser = ValleyWarNodeManager.instance.findNode(war.getId(), nodeId);
        Assertion.isTrue(defUser.getWinUserId() == 0, RPCErrorType.ErrorValleyNodeBeenAttacked, "user %d war %d have been attacked node %d", userId, warId, nodeId);

        ValleyWarUser atkUser = ValleyWarUserManager.instance.findUser(userId, warId);
        List<Integer> soldiers = GameUtility.convertMapToIntList(atkUser.getNewSoliders());
        if (atkUser.getAttNodeId() == 0) {
            if (nodeId % 10 != 1) {
                int lastNode = nodeId - 1;
                ValleyWarNode lastUser = ValleyWarNodeManager.instance.findNode(war.getId(), lastNode);
                Assertion.isTrue(lastUser.getWinUserId() != 0, RPCErrorType.ErrorDataError, "user %d war %d not attack node %d", userId, warId, nodeId);
            }
        } else if (nodeId % 10 != 1 && atkUser.getAttNodeId() + 1 != nodeId) {
            int lastNode = nodeId - 1;
            ValleyWarNode lastUser = ValleyWarNodeManager.instance.findNode(war.getId(), lastNode);
            Assertion.isTrue(lastUser.getWinUserId() != 0, RPCErrorType.ErrorDataError, "user %d war %d not attack node %d", userId, warId, nodeId);
        }

        if (defUser.getWinAlliId() == AllianceInfo.NO_ALLIANCE && defUser.getUserId() != 0) {
            Map<Integer, Integer> atkSolider = GameUtility.convertIntListToMap(soldiers);
            Assertion.isTrue(atkUser.hasEnoughSolider(atkSolider), RPCErrorType.ErrorDataError, "user %d solider not enough", userId);
            boolean onlyPet = true;
            for (int gid : atkSolider.keySet()) {
                if (!GlobalType.isPet(gid)) {
                    onlyPet = false;
                }
            }
            Assertion.isFalse(onlyPet, RPCErrorType.ErrorDataError, "user %d not allowed to only send pet to battle", userId);
        }
//        if (request.itemId != null ) {
//            Assertion.isTrue(ValleyWarService.instance.checkUseItem(userId, warId, request.itemId), RPCErrorType.ErrorDataError, "user %d war %d not attack node %d", userId, warId, nodeId);
//        }

    }

    public int getTotalCount(Map<Integer, Integer> map) {
    	if(map == null) {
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

    public List<Integer> useItem(long userId, int itemId, int level, long actId, int nodeId, long alliId, long warId, int serverId) {
        GvgItemConf gvgItemConf = ConfigManager.getInstance().getGvgItemConfMap().get(itemId);
        Assertion.notNull(gvgItemConf, RPCErrorType.ErrorActivityNoExists, "user %d id %d itemConf is null", userId, itemId);
        if (gvgItemConf.getType() == 2) {//防守类型
            ValleyFormation fa = ValleyFormationService.instance.findFormationByNodeId(alliId, actId, nodeId);
            Assertion.notNull(fa, RPCErrorType.ErrorDataError, "node have not creat : %d %d %d", alliId, actId, nodeId);

            if (fa.getItemId() != 0) {
                int type = 0;
                if (userId == fa.getUserId()) { // 给自己用
                    if (fa.getUserId() == fa.getUseUser()) { // 自己覆盖自己的
                        type = ValleyWarMail.RepatriateItem3.id();
                    } else { // 自己覆盖别人用的
                        type = ValleyWarMail.RepatriateItem5.id();
                    }
                } else { // 别人给我用
                    if (fa.getUserId() == fa.getUseUser()) { // 别人覆盖我的
                        type = ValleyWarMail.RepatriateItem1.id();
                    } else { // 别人覆盖别人的
                        type = ValleyWarMail.RepatriateItem5.id();
                    }
                }
                ValleyWarRetreatItem item = new ValleyWarRetreatItem(actId, fa.getUseUser(), fa.getItemId(),  serverId, type);
                item.setNodeId(nodeId);
                ValleyUserInfo valleyUserInfo = ValleyUserManager.instance.findUser(userId);
                if(valleyUserInfo != null) {
                	item.setOperateUserName(valleyUserInfo.getName());
                }
                ValleyWarService.instance.create(item);
            }

            fa.setItemId(itemId);
            fa.setUseUser(userId);
            ValleyFormationService.instance.updateFormation(fa);

            ValleyWarFormationLog log = new ValleyWarFormationLog(alliId, actId, userId, nodeId, 0, ValleyWarlog.useItem, itemId, level);
            ValleyWarService.instance.create(log);
        } 
        return Lists.newArrayList();
    }
    
    
    public List<Integer> itemRetreat(long userId, int itemId, long actId, int nodeId, long alliId, long warId, int serverId) {
        GvgItemConf gvgItemConf = ConfigManager.getInstance().getGvgItemConfMap().get(itemId);
        Assertion.notNull(gvgItemConf, RPCErrorType.ErrorActivityNoExists, "user %d id %d itemConf is null", userId, itemId);
        
        ValleyFormation fa = ValleyFormationService.instance.findFormationByNodeId(alliId, actId, nodeId);
        Assertion.notNull(fa, RPCErrorType.ErrorDataError, "node have not creat : %d %d %d", alliId, actId, nodeId);
        Assertion.isTrue(userId == fa.getUseUser(), RPCErrorType.ErrorDataError, "node item not yours nodeUser: %d  %d",fa.getUseUser(),userId);
        Assertion.isTrue(itemId == fa.getItemId(), RPCErrorType.ErrorDataError, "node item error nodeItem: %d  item :%d",fa.getItemId(),itemId);
        
        int type = ValleyWarMail.RepatriateItem3.id();
        ValleyWarRetreatItem item = new ValleyWarRetreatItem(actId, fa.getUseUser(), fa.getItemId(),  serverId, type);
        item.setNodeId(nodeId);
        ValleyUserInfo valleyUserInfo = ValleyUserManager.instance.findUser(userId);
        if(valleyUserInfo != null) {
        	item.setOperateUserName(valleyUserInfo.getName());
        }
        ValleyWarService.instance.create(item);
        
        fa.setItemId(0);
        fa.setUseUser(0);
        ValleyFormationService.instance.updateFormation(fa);

        ValleyWarFormationLog log = new ValleyWarFormationLog(alliId, actId, userId, nodeId, 0, ValleyWarlog.Retreat, itemId, 0);
        ValleyWarService.instance.create(log);
        
        return Lists.newArrayList();
    }

    public ValleyWarUseItemLog findUserItemLog(long userId, long warId) {
        List<ValleyWarUseItemLog> item = findValleyWarUseItemLog(userId);
        int date = getDateId(Time.nowLong());
        for (ValleyWarUseItemLog log : item) {
            if (log.getWarId() == warId && log.getDate() == date) {
                return log;
            }
        }
        return null;
    }

    public Map<Integer, Integer> getItemLeftCount(long userId, long warId, ValleyWarUseItemLog itemLog) {

//        Map<Integer, ValleyItemConstantConf> confMap = ConfigManager.getInstance().getValleyItemConstantConfMap();
        Map<Integer, Integer> itemMap = Maps.newConcurrentMap();

//        for (ValleyItemConstantConf conf : confMap.values()) {
//            if (warId == 0 && conf.isDefend()) {
//                itemMap.put(conf.getGid(), conf.getUsecount());
//            }
//            if (warId != 0 && conf.isAttack()) {
//                itemMap.put(conf.getGid(), conf.getUsecount());
//            }
//        }
//        if (itemLog != null) {
//            for (ValleyItemConstantConf conf : confMap.values()) {
//                if (warId == 0 && conf.isDefend()) {
//                    itemMap.put(conf.getGid(), itemMap.get(conf.getGid()) - itemLog.getItemCount(conf.getGid()));
//                }
//                if (warId != 0 && conf.isAttack()) {
//                    itemMap.put(conf.getGid(), itemMap.get(conf.getGid()) - itemLog.getItemCount(conf.getGid()));
//                }
//            }
//        }
        return itemMap;

    }

    public boolean checkUseItem(long userId, long warId, int itemId) {
//        ValleyWarUseItemLog log = findUserItemLog(userId, warId);
//        Map<Integer, Integer> itemMap = getItemLeftCount(userId, warId, log);
//        if (itemMap.containsKey(itemId) && itemMap.get(itemId) > 0) {
//            return true;
//        }
//        return false;
    	return true;
    }

    public int getDateId(long time) {
        return Integer.parseInt(new SimpleDateFormat("yyyyMMdd").format(new Date(time)).replace("-", ""));
    }

    public void creatBattleItemLog(long userId, long warId, int nodeId, GvgItemConf itemConf) {
        ValleyUserInfo attUser = ValleyUserManager.instance.findUser(userId);
        ValleyAlliInfo attAlli = ValleyAlliManager.instance.findAlli(attUser.getAllianceId());

        ValleyBattleLog log = new ValleyBattleLog();
        log.setWarId(warId);
        log.setNodeId(nodeId);
        log.setAttAlliShortName(attAlli.getShortName());
        log.setAttUserId(attUser.getId());
        log.setAttUserName(attUser.getName());
        log.setAttServerId(attAlli.getServerId());
        log.setBattleTime(Time.nowInt());
        log.setItemId(itemConf.getGid());
        this.create(log);
    }

    public boolean checkSkipNodeId(long warId, int nodeId) {
        List<ValleyWarNode> nodes = ValleyWarNodeManager.instance.findNodes(warId);

        int group = (nodeId - 1) / 12;
        int max = (group + 1) * 12;
        int min = group * 12 + 1;

        int i = 0;
        for (ValleyWarNode node : nodes) {
            if (node.getNodeId() >= min && node.getNodeId() <= max) {
                if (node.getWinUserId() == 0) {
                    i++;
                }
            }
        }
        if (i <= 1) {
            return false;
        }
        if (nodeId % 12 == 0) {
            return false;
        }
        return true;

    }

    /**
     * 计算杀敌积分
     * @param userId
     * @param killSoliderMap
     */
	public int calKillSoliderPoints(long userId, long warId,long activityId,Map<Long, Map<Integer, Integer>> deathSoliderMap,long defendUserId) {
		ValleyWarUser warUser = ValleyWarUserManager.instance.findUser(userId, warId);
		if(warUser == null) {
			LoggerService.error("calKillSoliderPoints warUser :{} is null warid:{}",userId,warId);
			return 0;
		}
		
		if(!deathSoliderMap.containsKey(defendUserId)) {
			LoggerService.debug("calKillSoliderPoints killSoliderMap not contain user :{}",defendUserId);
			return 0;
		}
		double score = 0;
		Map<Integer, Integer> defenderDeathMap = deathSoliderMap.get(defendUserId);
		LoggerService.debug("calKillSoliderPoints userId :{},defenderDeathMap:{}",defendUserId,GameUtility.convertIntMapToStr(defenderDeathMap));
		
		ValleyAct act = ValleyWarService.instance.findValleyAct(activityId);
		int warType = 1;//是小组赛还是淘汰赛
		if(act != null) {
			if(act.getActStatus().id() >= 2 && act.getActStatus().id() <= 6) {
				warType = 1;//小组赛
			}else {
				warType = 2;//淘汰赛
			}
		}
		
		for(Entry<Integer, Integer> entry : defenderDeathMap.entrySet()) {
			int gid = entry.getKey();
			if(GlobalType.isTitan(gid) || GlobalType.isFighter(gid)) {
				continue;
			}
			WarriorConf warriorConf = ConfigManager.getInstance().getWarriorConfMap().get(gid);
			int lv = warriorConf.getLevel();
			GvgKillPointsConf killPointsConf = ConfigManager.getInstance().getGvgKillPointsConfMap().get(lv +1);
			if(killPointsConf == null) {
				LoggerService.error("calKillSoliderPoints killPointsConf is null gid:{}",gid);
			}
			double points = 0;
			if(warType == 1) {
				points = killPointsConf.getPoints1();
			}else {
				points = killPointsConf.getPoints2();
			}
			score += entry.getValue() * WarriorConfManager.getInstance().getWarriorPopulation(gid) * points;
			LoggerService.debug("calKillSoliderPoints gid :{},entryValue:{},points:{},score:{}",gid,entry.getValue(),points,score);
		}
		ValleyWarUserActScore userActScore = ValleyWarService.instance.findOrCreateValleyWarUserActScore(warUser.getActivityId(), userId, warUser.getServerId());
		userActScore.addScore((long)score);
		ValleyWarService.instance.updateValleyWarUserActScore(userActScore);
		
		return (int)score;
	}
	
	public List<ViewUserSimple> getUserRankList(long actId, int rankMax, int alliGroup) {
        List<ViewUserSimple> list = Lists.newArrayList();
        List<Map> resultMap = queryValleyUserRankList(actId, rankMax, alliGroup);
        int index = 0;
        for (int i = 0; i < resultMap.size(); i++) {
            Map resultItem = resultMap.get(i);
            long uid = ((Number) resultItem.get("user_id")).longValue();
            ViewUserSimple viewUserSimple = toViewUser(uid);
            if(viewUserSimple == null) {
            	LoggerService.error("Valleywar getUserRankList null user_id :{}",uid);
            	continue;
            }
            index ++;
            viewUserSimple.commnRankScore = ((Number) resultItem.get("score")).longValue();
            viewUserSimple.commonRankIndex = index;
            list.add(viewUserSimple);
        }

        return list;
    }
	
	public ValleyWarUserActScore findValleyWarUserActScore(long activityId, long userId) {
	    List<ValleyWarUserActScore> scores = this.storageManager.query(ValleyWarUserActScore.class, userId);
	    for (ValleyWarUserActScore score : scores) {
	        if (score.getActId() == activityId) {
	            return score;
	        }
	    }
	    return null;
	}

	public List<Map> queryValleyUserRankList(Long actId, int rankMax, int alliGroup) {
	    String sql = "select user_id, score from " + ValleyWarUserActScore.EntryTableName + " where act_id = " + actId + " and alli_group=" + alliGroup + " and score > 0 order by score desc limit " + rankMax;
	    
	    List<Map> resultMap = this.storageManager.getMysqlStorageProvider().getDbTool().getList(sql, new Object[] {});
	    return resultMap;
	}
	
	public ValleyWarUserActScore findOrCreateValleyWarUserActScore(long activityId, long userId, int serverId) {
	    ValleyWarActivityConf conf = ValleyWarService.instance.getConf(activityId);
		List<ValleyWarUserActScore> userActScores = this.storageManager.query(ValleyWarUserActScore.class, userId) ;
		ValleyWarUserActScore userActScore = null;
		for(ValleyWarUserActScore v : userActScores) {
			if(v.getActId() == activityId) {
				userActScore = v;
			}
		}
		
		if(userActScore == null) {
			userActScore = new ValleyWarUserActScore();
			userActScore.setActId(activityId);
			userActScore.setUserId(userId);
			userActScore.setAlliGroup(conf.getServerMap().get(serverId));
			this.storageManager.create(userActScore);
		}
        return userActScore;
    }
	
	public void updateValleyWarUserActScore(ValleyWarUserActScore userActScore) {
		this.storageManager.update(userActScore);
	}
	
	public Map<Integer, Integer> findValleySpyInfo(long warId) {
        Map<Integer, Integer> map = Maps.newConcurrentMap();
        List<ValleyWarSpyInfo> info =  this.storageManager.getMysqlStorageProvider().getDbTool().queryList(
                "select * from " + ValleyWarSpyInfo.EntryTableName + " where war_id = ? ", ValleyWarSpyInfo.class,
                new Object[] { warId });
        for (ValleyWarSpyInfo i : info) {
            map.put((int) i.getNodeId(), 1);
        }
        return map;
    }
	
	
	public List<ValleyWarAdjust> findWarAdjustsByWarId(long warId) {
        return this.dbTool.findBy(ValleyWarAdjust.class, "war_id", warId);
    }

    public ValleyWarAdjust findWarAdjustByAllianceId(long warId, long allianceId) {
        List<ValleyWarAdjust> adjusts = findWarAdjustsByWarId(warId);
        for (ValleyWarAdjust adjust : adjusts) {
            if (adjust.getAllianceId() == allianceId) {
                return adjust;
            }
        }
        return null;
    }
    
    public void createWarAdjusts(ValleyWar war,List<ValleyWar> wars) {
    	List<Long> allianceIds = Lists.newArrayList();
    	Map<Long, Integer> alliancePowerMap = Maps.newHashMap();
    	long attAllianceId = war.getAttAllianceId();
    	long defAllianceId = war.getDefAllianceId();
    	
    	ValleyWar anotherWar = null;
    	for(ValleyWar w : wars) {
    		if(w.getAttAllianceId() == defAllianceId && w.getDefAllianceId() == attAllianceId) {
    			anotherWar = w;
    		}
    	}
    	if(anotherWar == null) {
    		LoggerService.error("valley createWarAdjusts err,another war null id:{}",war.getId());
    		return;
    	}
		allianceIds.add(war.getAttAllianceId());
		allianceIds.add(war.getDefAllianceId());
		
    	int maxPower = 0;
    	int attUserCount = 0;
    	List<ValleyWarNode> attWarNodes = ValleyWarNodeManager.instance.findNodes(war.getId());
    	int attPower = 0;
    	for(ValleyWarNode warNode : attWarNodes) {
			if(warNode.getUserId() > 0) {
				attPower += warNode.getPower();
				attUserCount++;
			}
		}
    	if(attUserCount > 0) {
    		attPower = attPower/attUserCount;
		}
    	
    	int defUserCount = 0;
    	List<ValleyWarNode> defWarNodes = ValleyWarNodeManager.instance.findNodes(anotherWar.getId());
    	int defPower = 0;
    	for(ValleyWarNode warNode : defWarNodes) {
			if(warNode.getUserId() > 0) {
				defPower += warNode.getPower();
				defUserCount++;
			}
		}
    	
    	if(defUserCount > 0) {
    		defPower = defPower/defUserCount;
		}
    	
    	maxPower = Math.max(attPower, defPower);
    	
    	int attAdjust = getAdjust(maxPower, attPower);
    	int defAdjust = getAdjust(maxPower, defPower);
    	
    	ValleyWarAdjust attWarAdjust = new ValleyWarAdjust();
    	attWarAdjust.setWarId(war.getId());
    	attWarAdjust.setAllianceId(attAllianceId);
    	attWarAdjust.setAdjust(attAdjust);
    	attWarAdjust.setPower(attPower);
    	attWarAdjust.setPowerBase(maxPower); 
    	createWarAdjust(attWarAdjust);
    	
    	ValleyWarAdjust defWarAdjust = new ValleyWarAdjust();
    	defWarAdjust.setWarId(war.getId());
    	defWarAdjust.setAllianceId(defAllianceId);
    	defWarAdjust.setAdjust(defAdjust);
    	defWarAdjust.setPower(defPower);
    	defWarAdjust.setPowerBase(maxPower); 
    	createWarAdjust(defWarAdjust);
    	
    }
    
    public int getAdjust(int maxPower,int power) {
    	double a = ((double)maxPower*2)/((double)(maxPower+power)) - 1d;
		double b = GlobalConf.instance.getGvgReviseNumber() / 100d;
		double m = Math.pow(a, b);
		int adjust = Math.min((int)(m*1000), GlobalConf.instance.getGvgReviseLimit());
		
		return adjust;
    }
    
    public int getAllianceAdjust(long warId,long allianceId,long userId) {
        if (!ValleywarSystemConfigService.instance.isTKPowerAdjustOpen()) {
            return 0;
        }
        ValleyWarAdjust warAdjust = findWarAdjustByAllianceId(warId, allianceId);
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
        
        ValleyWar war = ValleyWarManager.instance.findWar(warId);
        ValleyFormation userDefendFormation = ValleyFormationService.instance.findUserFormation(allianceId,
    			war.getActId(), userId);
        LoggerService.debug("valley getAllianceAdjust11 warId:{},allianceId:{},actId:{},userId:{} ",warId,allianceId,war.getActId(),userId);
        int userPower = userDefendFormation.getPower();
        int temp1 = (int) (m * 1000);
        double temp2 = Math.pow((power*1.2d)/userPower, 3);
        double temp3 = Math.min(1, temp2);
        
        int adjust = Math.min((int)(temp1*temp3), reviseLimit);
        LoggerService.debug("valley getAllianceAdjust warId:{},allianceId:{},userId:{},a:{},b:{},m:{},temp2:{},temp3:{},adjust:{}",warId,allianceId,userId,a,b,m,temp2,temp3,adjust);
        
    	return adjust;
    }
}
