package com.camelgames.doomsdayserver.cross;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;

public class UserRequestSidTimeoutManager {

    public static class RequestTimeEntry {
        public long time;
        public int action;
        public long userId;
        public long serverId;

        public RequestTimeEntry(long time, int action, long userId, long battleServerId) {
            this.time = time;
            this.action = action;
            this.userId = userId;
            this.serverId = battleServerId;
        }

        @Override
        public String toString() {
            return "time:" + time + ",action:" + action + ",userId:" + userId + ",bServer:" + serverId;
        }
    }

    public static class RequestSidKey {
        private long userId;
        private int sid;

        @Override
        public int hashCode() {
            return (userId + "_" + sid).hashCode();
        }

        @Override
        public boolean equals(Object obj) {
            if (obj == null) {
                return false;
            }
            if (obj instanceof RequestSidKey) {
                RequestSidKey p1 = (RequestSidKey) obj;
                return p1.userId == this.userId && p1.sid == this.sid;
            } else {
                return false;
            }
        }

        public RequestSidKey(long userId, int sid) {
            this.userId = userId;
            this.sid = sid;
        }

        public long getUserId() {
            return userId;
        }

        public int getSid() {
            return sid;
        }

    }

    public static UserRequestSidTimeoutManager instance = new UserRequestSidTimeoutManager();
    // key:uid*10000 + sid,valud:requestTime
    ConcurrentHashMap<RequestSidKey, RequestTimeEntry> requestMsgMap = new ConcurrentHashMap<RequestSidKey, RequestTimeEntry>();

    public void addUserSid(long userId, int sid, int battleServerId, int action) {
        LoggerService.debug("add allibattle request user:{},action:{},sid:{},time:{}", userId, action, sid, Time.nowLong());
        RequestSidKey key = toId(userId, sid);
        requestMsgMap.put(key, new RequestTimeEntry(Time.nowLong(), action, userId, battleServerId));
    }

    public RequestTimeEntry removeByKey(RequestSidKey key) {
        return requestMsgMap.remove(key);
    }

    public long getRequestSendTime(Long userId, Integer sid) {
        if (userId != null && sid != null) {
            RequestSidKey key = toId(userId, sid);
            RequestTimeEntry entry = requestMsgMap.get(key);
            if (entry != null) {
                return entry.time;
            } else {
                return 0;
            }
        } else {
            return 0;

        }

    }

    public void removeByUserAndSid(Long userId, Integer sid) {
        if (userId != null && sid != null) {
            removeByKey(toId(userId, sid));
        }
    }

    private static RequestSidKey toId(long userId, int sid) {
        return new RequestSidKey(userId, sid);
    }

    public Map<RequestSidKey, RequestTimeEntry> getRequestBeforeTime(long maintainTime) {
        Map<RequestSidKey, RequestTimeEntry> retList = new HashMap<RequestSidKey, RequestTimeEntry>();
        for (Entry<RequestSidKey, RequestTimeEntry> ent : requestMsgMap.entrySet()) {
            RequestSidKey key = ent.getKey();
            RequestTimeEntry value = ent.getValue();
            if (value == null) {
                continue;
            }
            if (value.time <= maintainTime) {
                retList.put(key, value);
            }
        }
        return retList;
    }

    public Map<RequestSidKey, RequestTimeEntry> sendErrorResponse(long expiredTime, RPCErrorType error) {
        Map<RequestSidKey, RequestTimeEntry> expiredData = UserRequestSidTimeoutManager.instance.getRequestBeforeTime(expiredTime);
        if (expiredData.size() > 0) {
            LoggerService.debug("tcp-forward has expired data :{}", JsonUtils.toString(expiredData));
        }
        for (Entry<RequestSidKey, RequestTimeEntry> ent : expiredData.entrySet()) {
            RequestSidKey key = ent.getKey();
            RequestTimeEntry entry = ent.getValue();
            long time = entry.time;
            long userId = key.getUserId();
            int sid = key.getSid();
            int action = entry.action;

            RequestTimeEntry oldEntry = UserRequestSidTimeoutManager.instance.removeByKey(key);
            if (oldEntry != null) {

                ResponseMessage msg = AlliBattleService.instance.getTcpForwardErrorResponse(sid, action, time, error);
                WorldMessageManager.instance.send(userId, msg);
            }
        }
        return expiredData;
    }

    public int getServerRequestSid() {
        synchronized (this) {
            long nowLong = Time.nowLong();
            long startOfHour = Time.startOfHour(nowLong);
            int diffMsCount = (int) ((nowLong - startOfHour) / 1000);
            return diffMsCount * -1;
        }
    }
}
