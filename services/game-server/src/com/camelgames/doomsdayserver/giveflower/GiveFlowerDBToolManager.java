package com.camelgames.doomsdayserver.giveflower;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.fifthanniversary.FifthAnniversaryGiveFlowerConf;
import com.camelgames.doomsdayserver.giveflower.centerdb.GiveFlowerActivity;
import com.camelgames.doomsdayserver.giveflower.centerdb.GiveFlowerRecord;
import com.camelgames.doomsdayserver.giveflower.centerdb.GiveFlowerUser;
import com.camelgames.doomsdayserver.giveflower.centerdb.GiveFlowerUserScore;
import com.camelgames.doomsdayserver.messagepack.messages.view.fifthAnniversary.ViewGiveFlowerRecord;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class GiveFlowerDBToolManager {
    private ConcurrentHashMap<Long, ViewUserSimple> userFlowerViews = new ConcurrentHashMap<>();
    private ConcurrentHashMap<Long, ViewUserSimple> userGiveFlowerViews = new ConcurrentHashMap<>();
    private ConcurrentHashMap<Long, List<ViewUserSimple>> userGiveViews = new ConcurrentHashMap<>();
    private ConcurrentHashMap<Long, Long> userCacheRefreshTime = new ConcurrentHashMap<>();
    private ConcurrentHashMap<Long, GiveFlowerUser> userCache = new ConcurrentHashMap<>();

    public static GiveFlowerDBToolManager instance = new GiveFlowerDBToolManager();

    public JdbcDBTool getWriteDbTool() {
        return GameStorageManager.getInstance().getCrossKingdomWarDbTool();
    }

    public JdbcDBTool getReadDbTool() {
        return GameStorageManager.getInstance().getReadCrossKingdomWarDbTool();
    }

    public void updateGiveFlowerActivity(GiveFlowerActivity activity) {
        this.getWriteDbTool().update(activity);
    }

    public GiveFlowerUser getGiveFlowerCrossUser(long userId) {
        Long refreshTime = userCacheRefreshTime.get(userId);
        if (refreshTime != null && (refreshTime + 30 * Time.Minute) > Time.nowLong()) {
            return userCache.get(userId);
        } else {
            GiveFlowerUser user = this.getReadDbTool().get(GiveFlowerUser.class, userId);
            if (user != null) {
                userCacheRefreshTime.put(userId, Time.nowLong());
                userCache.put(userId, user);
                return user;
            }
            return null;
        }
    }

    public GiveFlowerUserScore getGiveFlowerUserScore(long userId, long activityId) {
        String sql = "select * from " + GiveFlowerUserScore.EntryTableName + " s where s.user_id=?";
        List<GiveFlowerUserScore> userList = this.getReadDbTool().queryList(sql, GiveFlowerUserScore.class, new Object[]{ userId });
        for (GiveFlowerUserScore user : userList) {
            if (user.getActivityId() == activityId) {
                return user;
            }
        }
        return null;
    }

    public void createGiveFlowerRecord(GiveFlowerRecord record) {
        this.getWriteDbTool().save(record);
    }

    public void cleanData() {
        userFlowerViews = new ConcurrentHashMap<>();
        userGiveFlowerViews = new ConcurrentHashMap<>();
        userGiveViews = new ConcurrentHashMap<>();
        userCacheRefreshTime = new ConcurrentHashMap<>();
        userCache = new ConcurrentHashMap<>();
    }

    public void refreshGiveFlowerActivityView(long activityId, int groupId) {
        String sql = "select * from " + GiveFlowerUserScore.EntryTableName + " s where s.activity_id=? and s.group_id=?";
        List<GiveFlowerUserScore> flowerMap = this.getReadDbTool().queryList(sql, GiveFlowerUserScore.class, new Object[]{activityId, groupId});
        for (GiveFlowerUserScore userScore : flowerMap) {
            GiveFlowerUser crossUser = getGiveFlowerCrossUser(userScore.getUserId());
            if (crossUser != null) {
                ViewUserSimple viewFlower = createViewUser(userScore, crossUser, false);
                ViewUserSimple viewGiveFlower = createViewUser(userScore, crossUser,true);
                userFlowerViews.put(viewFlower.id, viewFlower);
                userGiveFlowerViews.put(viewGiveFlower.id, viewGiveFlower);
            }
        }
    }

    public ViewUserSimple getUserFlowerView(long userId) {
        return userFlowerViews.get(userId);
    }

    private class CheerRankHelper {
        private int score;
        private long time;

        public CheerRankHelper(int score, long time) {
            this.score = score;
            this.time = time;
        }

        public int getScore() {
            return score;
        }

        public long getTime() {
            return time;
        }

        public void setScore(int score) {
            this.score = score;
        }

        public void setTime(long time) {
            this.time = time;
        }
    }

    public List<ViewUserSimple> queryCheerRank(long activityId, long userId) {
        List<GiveFlowerRecord> records = getGiveFlowerRecords(activityId, userId, null);
        Map<Long, CheerRankHelper> cheerScore = Maps.newHashMap();
        for (GiveFlowerRecord record : records) {
            if (record.isProcessed()) {
                if (!cheerScore.containsKey(record.getSender())) {
                    cheerScore.put(record.getSender(), new CheerRankHelper(0, 0));
                }
                CheerRankHelper helper = cheerScore.get(record.getSender());
                helper.setScore(helper.getScore() + record.getGiveScore());
                if (helper.getTime() < record.getSendTime()) {
                    helper.setTime(record.getSendTime());
                }
            }
        }
        List<ViewUserSimple> views = Lists.newArrayList();
        cheerScore.forEach((k1, v1) -> {
            if (userGiveFlowerViews.containsKey(k1)) {
                ViewUserSimple view = toGiveFlowerCopy(userGiveFlowerViews.get(k1));
                view.commnRankScore = Long.valueOf(v1.getScore());
                view.commonRankTypeId = v1.getTime(); // 暂时用来排行
                views.add(view);
            }
        });
        views.sort((s1, s2) -> {
            if (!s1.commnRankScore.equals(s2.commnRankScore)) {
                return s2.commnRankScore.compareTo(s1.commnRankScore); // 按照分数从高到低排序
            } else {
                return s1.commonRankTypeId.compareTo(s2.commonRankTypeId); // 分数相同，按照时间从低到高排序
            }
        });
        return views;
    }

    public List<ViewGiveFlowerRecord> queryUserGiveFlowerRecord(long activityId, long userId, int type) {
        List<GiveFlowerRecord> records = getGiveFlowerRecords(activityId, userId, type);
        List<ViewGiveFlowerRecord> viewRecords = Lists.newArrayList();
        for (GiveFlowerRecord record : records) {
            if (record.isProcessed()) {
                ViewGiveFlowerRecord viewRecord = new ViewGiveFlowerRecord();
                if (userFlowerViews.contains(record.getSender())) {
                    viewRecord.viewUserSimple = userFlowerViews.get(record.getSender());
                } else {
                    GiveFlowerUser giveFlowerUser = getGiveFlowerCrossUser(record.getSender());
                    if (giveFlowerUser != null) {
                        viewRecord.viewUserSimple = createViewUser(null, giveFlowerUser, false);
                    } else {
                        continue;
                    }
                }
                viewRecord.id = record.getId();
                viewRecord.effectId = record.getEffectId();
                viewRecord.count = record.getCount();
                viewRecord.sendTime = record.getSendTime();
                viewRecord.isNew = record.isNew();
                viewRecords.add(viewRecord);
            }
        }
        return viewRecords;
    }

    private List<GiveFlowerRecord> getGiveFlowerRecords(long activityId, long userId, Integer type) {
        String sql = "select * from " + GiveFlowerRecord.EntryTableName + " g where g.activity_id = ? and g.receiver = ?";
        Object[] params = new Object[] { activityId, userId };
        if (type != null) {
            sql += " and notice_type = ?";
            params = new Object[] {activityId, userId, type};
        }
        sql += " order by send_time desc;";
        return this.getReadDbTool().queryList(sql, GiveFlowerRecord.class, params);
    }

    public ViewUserSimple createViewUser(GiveFlowerUserScore userScore, GiveFlowerUser crossUser, boolean giveFlower) {
        ViewUserSimple view = new ViewUserSimple();
        view.id = crossUser.getId();
        view.name = crossUser.getName();
        view.icon = crossUser.getSystemIcon();
        view.customIcon = crossUser.getCustomIcon();
        view.iconBox = crossUser.getIconBox();
        if (giveFlower) {
            if (userScore == null) {
                view.commnRankScore = 0L;
            } else {
                view.commnRankScore = (long) userScore.getGiveFlowerScore();
                view.commonRankTypeId = userScore.getGiveFlowerRefreshTime(); // 用来排行
            }
        } else {
            if (userScore == null) {
                view.commnRankScore = 0L;
            } else {
                view.commnRankScore = (long) userScore.getFlowerScore();
                view.commonRankTypeId = userScore.getFlowerRefreshTime();
            }
        }
        view.serverId = crossUser.getServerId();
        if (crossUser.getAllianceName() != null && !crossUser.getAllianceName().isEmpty()) {
            view.allianceFullName = crossUser.getAllianceName();
            view.allianceShortName = crossUser.getAllianceShortName();
        }
        return view;
    }

    public List<ViewUserSimple> queryFlowerRank(int scoreLimit, int rankMax) {
        List<ViewUserSimple> flowerRanks = Lists.newArrayList(userFlowerViews.values());
        flowerRanks.sort((s1, s2) -> {
            if (!s1.commnRankScore.equals(s2.commnRankScore)) {
                return s2.commnRankScore.compareTo(s1.commnRankScore); // 按照分数从高到低排序
            } else {
                return s1.commonRankTypeId.compareTo(s2.commonRankTypeId); // 分数相同，按照时间从低到高排序
            }
        });
        List<ViewUserSimple> ret = Lists.newArrayList();
        for (int i = 0; i < flowerRanks.size(); i++) {
            ViewUserSimple fromView = flowerRanks.get(i);
            if (fromView.commnRankScore >= scoreLimit && ret.size() < rankMax) {
                ViewUserSimple view = toGiveFlowerCopy(fromView);
                view.commnRankScore = fromView.commnRankScore;
                view.commonRankIndex = i + 1;
                ret.add(view);
            }
        }
        return ret;
    }

    public List<ViewUserSimple> queryGiveFlowerRank(int scoreLimit, int rankMax) {
        List<ViewUserSimple> giveFlowerRanks = Lists.newArrayList(userGiveFlowerViews.values());
        giveFlowerRanks.sort((s1, s2) -> {
            if (!s1.commnRankScore.equals(s2.commnRankScore)) {
                return s2.commnRankScore.compareTo(s1.commnRankScore); // 按照分数从高到低排序
            } else {
                return s1.commonRankTypeId.compareTo(s2.commonRankTypeId); // 分数相同，按照时间从低到高排序
            }
        });
        List<ViewUserSimple> ret = Lists.newArrayList();
        for (int i = 0; i < giveFlowerRanks.size(); i++) {
            ViewUserSimple fromView = giveFlowerRanks.get(i);
            if (fromView.commnRankScore >= scoreLimit && ret.size() < rankMax) {
                ViewUserSimple view = toGiveFlowerCopy(fromView);
                view.commnRankScore = fromView.commnRankScore;
                view.commonRankIndex = i + 1;
                ret.add(view);
            }
        }
        return ret;
    }

    private ViewUserSimple toGiveFlowerCopy(ViewUserSimple fromView) {
        ViewUserSimple view = new ViewUserSimple();
        view.id = fromView.id;
        view.name = fromView.name;
        view.icon = fromView.icon;
        view.customIcon = fromView.customIcon;
        view.iconBox = fromView.iconBox;
        view.serverId = fromView.serverId;
        view.allianceFullName = fromView.allianceFullName;
        view.allianceShortName = fromView.allianceShortName;
        return view;
    }

    public ViewUserSimple createUserRank(List<ViewUserSimple> viewList, long userId, boolean receivceFlower) {
        for (ViewUserSimple simple : viewList) {
            if (simple.id == userId) {
                return createViewUser(userId, receivceFlower, simple.commonRankIndex);
            }
        }
        return createViewUser(userId, receivceFlower, 0);
    }

    private ViewUserSimple createViewUser(long userId, boolean receiveFlower, int rank) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        ViewUserSimple view = new ViewUserSimple();
        view.id = user.getId();
        view.name = user.getName();
        view.icon = user.getSystemIcon();
        view.customIcon = user.getCustomIcon();
        view.iconBox = user.getIconBox();
        view.commonRankIndex = rank;
        if (receiveFlower && userFlowerViews.containsKey(userId)) {
            view.commnRankScore = userFlowerViews.get(userId).commnRankScore;
        } else if (!receiveFlower && userGiveFlowerViews.containsKey(userId)) {
            view.commnRankScore = userGiveFlowerViews.get(userId).commnRankScore;
        } else {
            view.commnRankScore = 0L;
        }
        view.serverId = ConstantConfig.server_id;
        if (user.hasAlliance()) {
            WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            if (worldAlliance != null) {
                view.allianceFullName = worldAlliance.getName();
                view.allianceShortName = worldAlliance.getShortName();
            }
        }
        return view;
    }

    public void processGiveView(long userId, UserInfo giveUser, long activityId, int time) {
        userGiveViews.putIfAbsent(userId, Lists.newArrayList());
        List<ViewUserSimple> giveViews = userGiveViews.get(userId);
        if (!giveViews.stream().filter(e -> e.id == giveUser.getId()).findAny().isPresent()) {
            if (userFlowerViews.containsKey(giveUser.getId())) {
                ViewUserSimple view = toGiveFlowerCopy(userGiveFlowerViews.get(giveUser.getId()));
                view.commonRankIndex = time;
                giveViews.add(view);
            } else {
                ViewUserSimple view = GiveFlowerService.instance.searchUser(giveUser, activityId);
                view.commonRankIndex = time;
                giveViews.add(view);
            }
            if (giveViews.size() > 10) {
                int removeIndex = 0;
                int minTime = giveViews.get(0).commonRankIndex;
                for (int i = 0; i < giveViews.size(); i++) {
                    if (minTime > giveViews.get(i).commonRankIndex) {
                        minTime = giveViews.get(i).commonRankIndex;
                        removeIndex = i;
                    }
                }
                giveViews.remove(removeIndex);
            }
        } else {
            for (ViewUserSimple giveView : giveViews) {
                if (giveView.id == giveUser.getId() && giveView.commonRankIndex < time) {
                    giveView.commonRankIndex = time;
                }
            }
        }
    }

    public List<ViewUserSimple> searchRecentGiveUser(long userId, long activityId) {
        List<ViewUserSimple> recentResult = Lists.newArrayList();
        if (userGiveViews.containsKey(userId)) {
            List<ViewUserSimple> giveUsers = userGiveViews.get(userId);
            giveUsers.sort((o1, o2) -> o2.commonRankIndex.compareTo(o1.commonRankIndex));
            giveUsers.forEach(e -> {
                if (userFlowerViews.containsKey(e.id)) {
                    recentResult.add(userFlowerViews.get(e.id));
                } else {
                    GiveFlowerUser crossUser = getGiveFlowerCrossUser(e.id);
                    GiveFlowerUserScore userScore = getGiveFlowerUserScore(e.id, activityId);
                    if (crossUser != null) {
                        recentResult.add(createViewUser(userScore, crossUser, false));
                    } else {
                        e.commnRankScore = 0L;
                        recentResult.add(e);
                    }
                }
            });
        }
        return recentResult;
    }

    public List<ViewUserSimple> searchAllianceMember(long userId, long allianceId) {
        List<ViewUserSimple> viewUserSimples = Lists.newArrayList();
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember member : members) {
            WorldUser worldUser = WorldUserManager.getInstance().get(member.getUserId());
            if (worldUser == null || worldUser.getLastSyncTime() + 14 * Time.DailyTime < Time.nowInt()) {
                continue;
            }
            if (member.getUserId() != userId) {
                if (userFlowerViews.containsKey(member.getUserId())) {
                    ViewUserSimple view = userFlowerViews.get(member.getUserId());
                    view.allianceRank = member.getRank();
                    viewUserSimples.add(userFlowerViews.get(member.getUserId()));
                } else {
                    ViewUserSimple view = ViewService.instance.createUserInfoViewByOthers(member.getUserId());
                    view.commnRankScore = 0L;
                    view.allianceRank = member.getRank();
                    viewUserSimples.add(view);
                }
            }
        }
        Collections.sort(viewUserSimples, (o1, o2) -> {
            if (o2.allianceRank.equals(o1.allianceRank)) {
                return o2.commnRankScore.compareTo(o1.commnRankScore);
            } else {
                return o2.allianceRank.compareTo(o1.allianceRank);
            }
        });
        return viewUserSimples;
    }

    public int getUserLoveTotalCount(FifthAnniversaryGiveFlowerConf conf, long userId) {
        List<GiveFlowerRecord> recordList = getGiveFlowerRecords(conf.id(), userId, null);
        int totalCount = 0;
        for (GiveFlowerRecord record : recordList) {
            if (conf.isLoveEffectId(record.getEffectId())) {
                totalCount += record.getCount();
            }
        }
        return totalCount;
    }

    public boolean haveNewNotice(long activityId, long userId) {
        List<GiveFlowerRecord> recordList = getGiveFlowerRecords(activityId, userId, null);
        for (GiveFlowerRecord record : recordList) {
            if (record.isProcessed() && record.isNew()) {
                return true;
            }
        }
        return false;
    }

    public boolean clearRecordTip(long activityId, long userId, List<Long> ids) {
        List<GiveFlowerRecord> records = getGiveFlowerRecords(activityId, userId, null);
        boolean stillNew = false;
        for (GiveFlowerRecord record : records) {
            if (ids.contains(record.getId())) {
                record.setNew(false);
                this.getWriteDbTool().update(record);
            } else if (record.isNew()) {
                stillNew = true;
            }
        }
        return stillNew;
    }
}
