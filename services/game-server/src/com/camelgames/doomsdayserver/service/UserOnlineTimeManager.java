package com.camelgames.doomsdayserver.service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.LinkedBlockingQueue;

public class UserOnlineTimeManager extends Thread{
    public static UserOnlineTimeManager instance = new UserOnlineTimeManager();
    private Map<Long, Integer> userOnlineMap = new HashMap<Long, Integer>();
    private LinkedBlockingQueue<Pair> queue = new LinkedBlockingQueue<Pair>();
    private UserOnlineTimeManager() {
        start();
    }
    
    public void logUserOnlineTime(long userId, int onlineTime) {
        queue.add(new Pair(userId, onlineTime));
    }

    public void run() {
        while (true) {
            try {
                Pair p = queue.take();
                addUserOnlineMap(p.userId, p.onlineTime);
            } catch (Exception e) {
                LoggerService.error("", e);
            }
        }
    }

    private synchronized void addUserOnlineMap(long userId, int onlineTime) {
        Integer oldOnlineTime = userOnlineMap.get(userId);
        userOnlineMap.put(userId, oldOnlineTime != null ? oldOnlineTime.intValue() + onlineTime : onlineTime);
    }

    public synchronized Map<Long, Integer> getAndClearUserOnlineMap() {
        Map<Long, Integer> r = userOnlineMap;
        userOnlineMap = new HashMap<Long, Integer>();
        return r;
    }

    public static class Pair {
        public long userId;
        public int onlineTime;

        public Pair(long userId, int onlineTime) {
            this.userId = userId;
            this.onlineTime = onlineTime;
        }
    }
}
