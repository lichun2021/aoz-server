package com.camelgames.crosskingdomwarserver.buildActivity;

import com.camelgames.crosskingdomwarserver.activity.ActivityManager;
import com.camelgames.crosskingdomwarserver.buildActivity.service.BuildActivityService;
import com.camelgames.crosskingdomwarserver.service.LoggerService;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.BuildActivityConf;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;

public class BuildActivityManager extends ActivityManager {

    public static BuildActivityManager instance;

    public BuildActivityManager() {
        instance = this;
    }

    private Map<Long, BuildActivityConf> confMap = Maps.newConcurrentMap();

    @Override
    public ActivityType getType() {
        return ActivityType.Build;
    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf, JdbcDBTool activityDBTool, JdbcDBTool ssoDBTool) {

        BuildActivityConf conf = new BuildActivityConf();
        conf.setBase(newConf);
        conf.init();

        List<Integer> serverIds = activityDBTool.getJdbcTemplate().queryForList("select distinct server_id from activity_server where activity_id=" + conf.getBase().getId()
                + " and enable=1 and server_id>=0", Integer.class);


        List<Integer> notMergeServerIds = ssoDBTool.getJdbcTemplate().queryForList("select host_id from server_info where host_id>=0", Integer.class);
        if (!notMergeServerIds.containsAll(serverIds)) {
            LoggerService.debug("act {} server merge error", conf.getBase().getId());
            return false;
        }

        if (conf.getServerGroupMap().size() == 0 || !conf.getServerGroupMap().keySet().containsAll(serverIds)) {
            LoggerService.debug("act {} server group map error!", conf.getBase().getId());
            return false;
        }

        fillConfMap(conf);
        BuildActivityService.instance.createAct(conf, serverIds);
        return true;
    }

    private void fillConfMap(BuildActivityConf conf) {
        LoggerService.debug("BuildActivityManager fillConfMap id={}", conf.getBase().getId());
        if (!confMap.containsKey(conf.getBase().getId())) {
            confMap.put(conf.getBase().getId(), conf);
        }
    }

    public BuildActivityConf getConf(long actId) {
        return confMap.get(actId);
    }
}
