package com.camelgames.crosslabaserver.service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.crosslaba.bean.CrossLabaActUser;
import com.google.common.collect.Maps;
import com.google.common.collect.TreeMultimap;

public class CrossLabaManager {

    private static TreeMultimap<Long, CrossLabaActUser> userDataMap = TreeMultimap.create();

    public static void putUserData(CrossLabaActUser userData) {
        if (userData.getRewrdCount() > 0) {
            long k = getKey(userData.getActivityId(), userData.getGroupId());
            userDataMap.put(k, userData);
        }
    }

    public static Map<Long, CrossLabaActUser> getUserData(long activityId, long groupId) {
        long k = getKey(activityId, groupId);
        Collection<CrossLabaActUser> list = userDataMap.get(k);
        if (list.isEmpty()) {
            List<CrossLabaActUser> temp = CrossLabaService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().queryList("select * from " + CrossLabaActUser.EntryTableName
                    + " where activity_id=? and group_id=? and reward_count>0 order by reward_time desc limit 30", CrossLabaActUser.class, new Object[]{activityId, groupId});
            for (CrossLabaActUser l : temp) {
                userDataMap.put(k, l);
            }
        }
        list = userDataMap.get(k);

        Map<Long, CrossLabaActUser> map = Maps.newHashMap();
        for (CrossLabaActUser l : list) {
            CrossLabaActUser temp = map.get(l.getUserId());
            if (temp == null) {
                map.put(l.getUserId(), l);
            } else if (temp.getRewardTime() < l.getRewardTime()) {
                map.put(l.getUserId(), l);
            } else {
                LoggerService.debug("CrossLabaActUser data is outofdate");
            }

            if (map.size() >= 30) {
                break;
            }
        }

        return map;
        /*List<CrossLabaActUser> ret = Lists.newArrayList();
        for (CrossLabaActUser l : list) {
            if (ret.size() >= 30) {
                break;
            }
            ret.add(l);
        }
        return ret;*/
    }

    public static CrossLabaActUser getOneUserData(long activityId, long groupId, long userId) {
        List<CrossLabaActUser> temp = CrossLabaService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().queryList("select * from " + CrossLabaActUser.EntryTableName
                        + " where activity_id=? and group_id=? and user_id = ? ", CrossLabaActUser.class,
                new Object[]{activityId,
                        groupId, userId});

        if (temp.size() > 1) {
            return temp.get(0);
        }
        return null;
    }

    private static long getKey(long activityId, long groupId) {
        return activityId * 10000 + groupId;
    }

}
