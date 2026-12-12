package com.camelgames.valleywarserver.world;

import java.util.List;
import java.util.Set;

import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWar;
import com.camelgames.tools.Time;
import com.camelgames.valleywarserver.service.ValleyWarService;
import com.google.common.collect.Sets;

public class WorldValleyWarLoader {

    private static Set<Long> loadedWar = Sets.newHashSet();

    public static WorldValleyWarLoader instance = new WorldValleyWarLoader();

    public void load() {
        long time = Time.startOfDay(Time.nowLong()) / Time.Second * Time.Second;
        List<Long> warIds = ValleyWarService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + ValleyWar.EntryTableName
                + " where battle_server_id=" + ConstantConfig.server_id + " and start_time=" + time, Long.class);
        for (long warId : warIds) {
            loadWar(warId);
        }
    }

    private void loadWar(long warId) {
        if (loadedWar.contains(warId))
            return;

        // 执行event之类的操作

        loadedWar.add(warId);
    }

}
