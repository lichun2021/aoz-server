package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.chat.TopicInfo;
import com.camelgames.doomsdayserver.bean.trans.TopicCommentText;
import com.camelgames.doomsdayserver.configs.EmergencyTrainingActivityConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.service.activity.common.CatchFishActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.CommonActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.EmergencyTrainingActivityManager;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import org.apache.commons.lang.StringUtils;

import java.text.BreakIterator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentSkipListSet;

public class TopicHot10Manager {

    public static TopicHot10Manager instance = new TopicHot10Manager();

    private ConcurrentSkipListMap<Long, RankUnit> unitMap = new ConcurrentSkipListMap<Long, RankUnit>();
    
    private ConcurrentSkipListMap<Long, Long> presidentPackage = new ConcurrentSkipListMap<Long, Long>();
    
    private ConcurrentSkipListSet<RankUnit> sortSet = new ConcurrentSkipListSet<RankUnit>(new Comparator<RankUnit>() {
        @Override
        public int compare(RankUnit l1, RankUnit l2) {
            if (l1.getScore() == l2.getScore()) {
                if (l1.getScore2() == l2.getScore2())
                    return 0;
                return l1.getScore2() > l2.getScore2() ? -1 : 1;
            }
            return l1.getScore() > l2.getScore() ? -1 : 1;
        }
    });

    private static final int DAYS_90 = 90;

    private TopicHot10Manager() {

    }

    public void onBootstrap() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();

        List<Map> resultMap = dbTool.getList("select id, likes, comments, president_package_id, send_time from " + TopicInfo.EntryTableName + " where share=1 and only_sender=0", new Object[] {});
        for (Map row : resultMap) {
            long topicId = ((Number) row.get("id")).longValue();
            List<Long> likes = GameUtility.convertStringToList(((String) row.get("likes")).trim(), Long.TYPE);
            long presidentPackageId = ((Number) row.get("president_package_id")).longValue();
            if (presidentPackageId > 0L) {
                continue;
            }
            int sendTime = ((Number) row.get("send_time")).intValue();
            int commentUserNum = 0;
            int commentCount = 0;
            int charCount = 0;
            Object obj = row.get("comments");
            if (obj != null && (obj instanceof String)) {
                String str = ((String) obj).trim();
                if (str.length() > 0) {
                    String sql2 = "select count(distinct user_id) from " + TopicCommentText.EntryTableName + " where id in (" + str + ");";
                    commentUserNum = dbTool.getJdbcTemplate().queryForInt(sql2, new Object[] {});
                    commentCount = GameUtility.convertStringToList(str, Integer.class).size();
                    String sql3 = "select * from " + TopicCommentText.EntryTableName + " where id in (" + str + ");";
                    charCount = dbTool.queryList(sql3, TopicCommentText.class, new Object[] {}).stream().mapToInt(this::commentCharCount).sum();
                }
            }
            int score = calcTopicScore(commentCount, commentUserNum, charCount, likes.size(), Time.getDaysToNow(sendTime));
            // LoggerService.debug("TOPIC RANK -Tid {} score={} commCount={} commUserNum={} charCount={} likeCount={} sendTime={}", topicId, score, commentCount, commentUserNum, charCount, likes.size(), Time.getDaysToNow(sendTime));
            recordRanking(topicId, 0, score);
        }
    }

    public synchronized void recordRanking(long id, long presidentPackageId, int commentNum) {
        RankUnit unit = unitMap.get(id);
        if (unit != null) {
            this.sortSet.remove(unit);
            this.unitMap.remove(id);
        }

        RankUnit ru = new RankUnit().setId(id).setScore(commentNum).setScore2(id);
        this.unitMap.put(id, ru);
        this.sortSet.add(ru);
        
        // if (presidentPackageId != 0) presidentPackage.put(id, presidentPackageId);
    }

    public synchronized void remove(long id) {
        RankUnit ru = this.unitMap.get(id);
        if (ru != null) {
            this.sortSet.remove(ru);
            this.unitMap.remove(id);
        }
        if (presidentPackage.containsKey(id)) {
            presidentPackage.remove(id);
        }
    }

    public void remove(List<Long> ids) {
        for (long id : ids)
            remove(id);
    }

    public List<Long> findTop10() {
        List<Long> list = Lists.newArrayList();
        // boolean presidentPackageOnce = false; // 只展示一条总统红包信息
        for (RankUnit ru : this.sortSet) {
            if (list.size() >= GlobalConf.instance.getHotTopicNum())
                break;
            if (list.contains(ru.getId()))
                continue;
            // if (presidentPackageOnce && presidentPackage.containsKey(ru.getId()))
            //     continue;
            // if (!presidentPackageOnce && presidentPackage.containsKey(ru.getId()))
            //     presidentPackageOnce = true;
            
            list.add(ru.getId());
        }

        return list;
    }

    public void recordTopicCommentNum(TopicInfo topic) {
        if (topic != null) {
            Set<Long> commentUsers = Sets.newHashSet();
            // 回复总条数
            int commCount = topic.getComments().size();
            // 帖子总字符数
            int charCount = 0;
            // 帖子点赞总数
            int likeCount = topic.getLikes().size();
            for (long commentId : topic.getComments()) {
                TopicCommentText temp = TextService.instance.getText(TopicCommentText.class, topic.getUserId(), commentId);
                if (temp == null) {
                    continue;
                }
                commentUsers.add(temp.getUserId());
                charCount += commentCharCount(temp);
            }
            int score = calcTopicScore(commCount, commentUsers.size(), charCount, likeCount, Time.getDaysToNow(topic.getSendTime()));
            // LoggerService.debug("TOPIC RANK -Tid {} score={} commCount={} commUserNum={} charCount={} likeCount={} sendTime={}", topic.getId(), score, commCount, commentUsers.size(), charCount, likeCount, Time.getDaysToNow(topic.getSendTime()));
            TopicHot10Manager.instance.recordRanking(topic.getId(), 0, score);
        }
    }

    private int calcTopicScore(int commCount, int userCount, int charCount, int likeCount, int createDayLen) {
        int score = GlobalConf.instance.getCommentNumScore() * commCount +
                GlobalConf.instance.getCommentUserScore() * userCount +
                GlobalConf.instance.getCommentCharScore(charCount) +
                GlobalConf.instance.getCommentLikeScore() * likeCount;
        return (int) Math.round(score * DAYS_90 * 1.0d / (DAYS_90 + createDayLen));
    }

    private int commentCharCount(TopicCommentText topicCommentText) {
        if (topicCommentText == null) {
            return 0;
        }
        String text = topicCommentText.getText(topicCommentText.getDefaultLan());
        if (StringUtils.isBlank(text)) {
            return 0;
        }
        int count = charCount(text);
        // LoggerService.debug("TOPIC RANK -Tid {} ID {} CharCount={} - {}", topicCommentText.getTopicId(), topicCommentText.getId(), count, text);
        return count;
    }

    public void testBreakIterator() {
        EmergencyTrainingActivityConf currentConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        if (currentConf == null) {
            return;
        }
        String all = "";
        Map<String, Map<GameEnums.GameLanguage, String>> stringMapMap = currentConf.getBase().getl10nMap();
        for (Map.Entry<String, Map<GameEnums.GameLanguage, String>> entry : stringMapMap.entrySet()) {
            String s = entry.getKey();
            for (String text : entry.getValue().values()) {
                s += text;
                all += text;
            }
            long begin = Time.nowLong();
            int count = charCount(s);
            LoggerService.debug("test BreakIterator cost: {}ms charCount={} text-{}", (Time.nowLong() - begin), count, s);
        }
        long begin = Time.nowLong();
        int count = charCount(all);
        LoggerService.debug("test BreakIterator cost: {}ms charCount={} text-{}", (Time.nowLong() - begin), count, all);
    }

    // 统计多语言文本中的字符数量
    private int charCount(String text) {
        BreakIterator charInstance = BreakIterator.getCharacterInstance(Locale.getDefault());
        charInstance.setText(text);
        int lastIndex = charInstance.first();
        int count = 0;
        while (lastIndex != BreakIterator.DONE) {
            int currentIndex = charInstance.next();
            if (currentIndex != BreakIterator.DONE && Character.isLetterOrDigit(text.charAt(currentIndex - 1))) {
                count++;
            }
            lastIndex = currentIndex;
        }
        return count;
    }
}
