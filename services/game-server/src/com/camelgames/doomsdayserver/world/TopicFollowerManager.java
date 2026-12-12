package com.camelgames.doomsdayserver.world;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.mina.util.ConcurrentHashSet;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.chat.TopicFollow;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

public class TopicFollowerManager {

    public static TopicFollowerManager instance = new TopicFollowerManager();

    private ConcurrentHashMap<Long, ConcurrentHashSet<Long>> userTopicMap = new ConcurrentHashMap<Long, ConcurrentHashSet<Long>>();
    private ConcurrentHashMap<Long, ConcurrentHashSet<Long>> topicUserMap = new ConcurrentHashMap<Long, ConcurrentHashSet<Long>>();

    private TopicFollowerManager() {

    }

    @SuppressWarnings("rawtypes")
    public void onBootstrap() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();

        List<Map> resultMap = dbTool.getList("select user_id , topic_id from " + TopicFollow.EntryTableName, new Object[] {});
        for (Map row : resultMap) {
            long userId = ((Number) row.get("user_id")).longValue();
            long topicId = ((Number) row.get("topic_id")).intValue();

            follow(topicId, userId);
        }
    }

    public int isFollow(long topicId, long userId) {
        ConcurrentHashSet<Long> tf = this.userTopicMap.get(userId);
        return tf != null && tf.contains(topicId) ? 1 : 0;
    }

    public synchronized void follow(long topicId, long userId) {
        ConcurrentHashSet<Long> userTopic = this.userTopicMap.get(userId);
        if (userTopic == null) {
            userTopic = new ConcurrentHashSet<Long>();
            this.userTopicMap.put(userId, userTopic);
        }
        userTopic.add(topicId);

        ConcurrentHashSet<Long> topicUser = this.topicUserMap.get(topicId);
        if (topicUser == null) {
            topicUser = new ConcurrentHashSet<Long>();
            this.topicUserMap.put(topicId, topicUser);
        }
        topicUser.add(userId);
    }

    public synchronized void unfollow(long topicId, long userId) {
        ConcurrentHashSet<Long> userTopic = this.userTopicMap.get(userId);
        if (userTopic != null) {
            userTopic.remove(topicId);
        }

        ConcurrentHashSet<Long> topicUser = this.topicUserMap.get(topicId);
        if (topicUser != null) {
            topicUser.remove(userId);
        }
    }

    public void removeUser(long userId) {
        if (this.userTopicMap.containsKey(userId)) {
            Set<Long> topics = Sets.newHashSet(this.userTopicMap.get(userId));
            for (long topicId : topics) {
                ConcurrentHashSet<Long> topicUser = this.topicUserMap.get(topicId);
                if (topicUser != null)
                    topicUser.remove(topicId);
            }
        }
        this.userTopicMap.remove(userId);
    }

    public void removeTopic(long topicId) {
        if (this.topicUserMap.containsKey(topicId)) {
            Set<Long> users = Sets.newHashSet(this.topicUserMap.get(topicId));
            for (long userId : users) {
                ConcurrentHashSet<Long> userTopic = this.userTopicMap.get(userId);
                if (userTopic != null)
                    userTopic.remove(userId);
            }
        }
        this.topicUserMap.remove(topicId);
    }

    public int getFollowNum(long topicId) {
        int num = 0;
        ConcurrentHashSet<Long> topicUser = this.topicUserMap.get(topicId);
        if (topicUser != null)
            num = topicUser.size();
        return num;
    }

    public List<Long> getTopicFollower(long topicId) {
        List<Long> list = Lists.newArrayList();
        if (topicUserMap.containsKey(topicId)) {
            list.addAll(topicUserMap.get(topicId));
        }
        return list;
    }

}
