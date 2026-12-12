package com.camelgames.doomsdayserver.crosslaba;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.crosslaba.bean.CrossLabaActInfo;
import com.camelgames.doomsdayserver.crosslaba.bean.CrossLabaAlliInfo;
import com.camelgames.doomsdayserver.crosslaba.bean.CrossLabaServerConfig;
import com.camelgames.doomsdayserver.crosslaba.bean.CrossLabaUserInfo;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class CrossLabaDbToolManager {

    public static CrossLabaDbToolManager instance = new CrossLabaDbToolManager();

    public JdbcDBTool getWriteDbTool() {
        return GameStorageManager.getInstance().getCrossKingdomWarDbTool();
    }

    public JdbcDBTool getReadDbTool() {
        return GameStorageManager.getInstance().getReadCrossKingdomWarDbTool();
    }

    public Map<Long, CrossLabaAlliInfo> findAlliMap(List<Long> allianceIds) {
        Map<Long, CrossLabaAlliInfo> map = Maps.newHashMap();
        List<CrossLabaAlliInfo> list = Lists.newArrayList();
        if (allianceIds.size() > 0) {
            list = this.getReadDbTool().queryList("select * from " + CrossLabaAlliInfo.EntryTableName + " where id in (" + GameUtility.convertListToString(allianceIds) + ")", CrossLabaAlliInfo.class,
                    new Object[] {});
        }
        for (CrossLabaAlliInfo l : list) {
            map.put(l.getId(), l);
        }
        return map;
    }

    public Map<Long, CrossLabaUserInfo> findUserMap(List<Long> userIds) {
        Map<Long, CrossLabaUserInfo> map = Maps.newHashMap();
        List<CrossLabaUserInfo> list = Lists.newArrayList();
        if (userIds.size() > 0) {
            list = this.getReadDbTool().queryList("select * from " + CrossLabaUserInfo.EntryTableName + " where id in (" + GameUtility.convertListToString(userIds) + ")", CrossLabaUserInfo.class,
                    new Object[] {});
        }
        for (CrossLabaUserInfo l : list) {
            map.put(l.getId(), l);
        }
        return map;
    }

    public List<CrossLabaServerConfig> findServerConfigList() {
        return this.getReadDbTool().queryList("select * from " + CrossLabaServerConfig.EntryTableName + " where status=1", CrossLabaServerConfig.class, new Object[] {});
    }

    public List<CrossLabaActInfo> findCrossLabaActInfoList() {
        return this.getReadDbTool().queryList("select * from " + CrossLabaActInfo.EntryTableName + " where id>0", CrossLabaActInfo.class, new Object[] {});
    }

}
