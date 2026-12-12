package com.camelgames.crosskingdomwarserver.giveflower;

import com.camelgames.crosskingdomwarserver.activity.ActivityManager;
import com.camelgames.crosskingdomwarserver.service.LoggerService;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.fifthanniversary.FifthAnniversaryGiveFlowerConf;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;

public class GiveFlowerActivityManager extends ActivityManager {

    public static GiveFlowerActivityManager instance;

    public GiveFlowerActivityManager() {
        instance = this;
    }

    private Map<Long, FifthAnniversaryGiveFlowerConf> confMap = Maps.newConcurrentMap();

    @Override
    public GameEnums.ActivityType getType() {
        return GameEnums.ActivityType.FifthAnniversaryGiveFlower;
    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf, JdbcDBTool activityDBTool, JdbcDBTool ssoDBTool) {
        FifthAnniversaryGiveFlowerConf conf = new FifthAnniversaryGiveFlowerConf();
        conf.setBase(newConf);
        conf.init();

        List<Integer> serverIds = activityDBTool.getJdbcTemplate().queryForList("select distinct server_id from activity_server where activity_id=" + conf.getBase().getId()
                + " and enable=1 and server_id>=0", Integer.class);


        List<Integer> notMergeServerIds = ssoDBTool.getJdbcTemplate().queryForList("select host_id from server_info where host_id>=0", Integer.class);
        if (!notMergeServerIds.containsAll(serverIds)) {
            LoggerService.debug("act {} server merge error", conf.getBase().getId());
            return false;
        }

        GiveFlowerActivityService.instance.initActivityData(conf, serverIds);
        fillConfMap(conf);
        return true;
    }

    private void fillConfMap(FifthAnniversaryGiveFlowerConf conf) {
        LoggerService.debug("FifthAnniversaryGiveFlowerActivityManager fillConfMap id={}", conf.getBase().getId());
        confMap.put(conf.getBase().getId(), conf);
    }

    public List<FifthAnniversaryGiveFlowerConf> getAllActs() {
        List<FifthAnniversaryGiveFlowerConf> confs = Lists.newArrayList();
        confMap.forEach((k, v) -> {
            if (v.isActValid()) {
                confs.add(v);
            }
        });
        return confs;
    }

    public FifthAnniversaryGiveFlowerConf getConf(long actId) {
        return confMap.get(actId);
    }
}
