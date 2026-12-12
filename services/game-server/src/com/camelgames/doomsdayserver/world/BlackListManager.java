package com.camelgames.doomsdayserver.world;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.BanUser;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class BlackListManager {

    public static BlackListManager instance = new BlackListManager();

    private Map<Long, List<Long>> banMap = Maps.newHashMap();

    public void loadFromDB() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();

        Map<Long, List<Long>> map = Maps.newHashMap();
        List<BanUser> bans = dbTool.findAll(BanUser.class);
        for (BanUser b : bans) {
            List<Long> list = map.get(b.getUserId());
            if (list == null) {
                list = Lists.newArrayList();
                map.put(b.getUserId(), list);
            }
            list.add(b.getBanUserId());
        }

        this.banMap = map;
    }

    public boolean inBlackList(long userId1, long userId2) {
        List<Long> list = banMap.get(userId1);
        if (list == null)
            return false;
        return list.contains(userId2);
    }

}
