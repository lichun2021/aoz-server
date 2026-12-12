package com.camelgames.legendwarserver.realmchat;

import com.camelgames.legendwarserver.GameStorageManager;
import com.camelgames.legendwarserver.realmchat.schedules.ClearRealmChatDataEvent;
import com.camelgames.legendwarserver.schedule.LegendScheduleEventManager;
import com.camelgames.storage.EntryObject;
import com.camelgames.tools.Time;

public class RealmChatService {

//    public static RealmChatService instance;
//
//    protected GameStorageManager storageManager;
//
//    public RealmChatService() {
//        instance = this;
//    }
//
//    public GameStorageManager getStorageManager() {
//        return this.storageManager;
//    }
//
//    public void setStorageManager(GameStorageManager storageManager) {
//        this.storageManager = storageManager;
//    }
//
//    public <T extends EntryObject> void create(T t) {
//        this.storageManager.create(t);
//    }
//
//    public <T extends EntryObject> void delete(T t) {
//        this.storageManager.delete(t);
//    }
//
//    public <T extends EntryObject> void update(T t) {
//        this.storageManager.update(t);
//    }
//
//    public void onBootstrap() {
//        LegendScheduleEventManager.instance.submitWithFixedDelay(new ClearRealmChatDataEvent(), Time.Minute * 10, Time.Minute * 10);
//    }
//
//    public RealmTopic findRealmTopic(long topicId) {
//        return this.storageManager.get(RealmTopic.class, topicId);
//    }
//
//    public RealmComment findRealmComment(long commentId) {
//        return this.storageManager.get(RealmComment.class, commentId);
//    }
//
//    public boolean notLike(long topicId, long userId) {
//        return this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForInt("select count(1) from " + RealmTopicLike.EntryTableName + " where topic_id=" + topicId
//                + " and user_id=" + userId) == 0;
//    }

}
