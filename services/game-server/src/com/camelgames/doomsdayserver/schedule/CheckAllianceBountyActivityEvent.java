package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.bean.activity.common.AllianceBountyActivityConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.tools.MathUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class CheckAllianceBountyActivityEvent extends ScheduleEvent {
    long activityId;

    public CheckAllianceBountyActivityEvent(long activityId, long delay) {
        super(delay);
        this.activityId = activityId;
    }

    @Override
    public String getId() {
        return String.format("%s_%d", this.getClass().getName(), activityId);
    }

    @Override
    public void exec() {
        AllianceBountyActivityManager manager = AllianceBountyActivityManager.instance;
        AllianceBountyActivityConf conf = manager.getActivityConf(activityId);
        if (conf == null) {
            LoggerService.error("AllianceBountyActivityConf is null, activityId=%d", activityId);
            return;
        }
        long nowLong = Time.nowLong();
        int preview = conf.getBase().getPreviewTime(); // activity表的preview_time是时间差，不是时间戳
        int startTime = conf.getBase().getBeginTime();
        int endTime = conf.getBase().getEndTime();

        long previewDelay = (startTime - preview) * Time.Second - nowLong;
        long startDelay = startTime * Time.Second - nowLong;
        long finishDelay = endTime * Time.Second - nowLong;
        previewDelay = Math.max(0, previewDelay);
        startDelay = Math.max(0, startDelay);
        finishDelay = Math.max(0, finishDelay + 5 * Time.Minute);

        LoggerService.debug("CheckAllianceBountyActivityEvent activityId=" + activityId + ", previewDelay="
                + previewDelay + ", startDelay="+startDelay+", finishDelay=" + finishDelay);
        if (!manager.isPreviewMailSent(activityId) && (previewDelay > 0 || (previewDelay == 0 && nowLong < startTime * Time.Second))) { 
            AllianceBountyActivityManager.instance.addPreviewMailEvent(conf, previewDelay);
        }
        if (!manager.isPersonalRewardSent(activityId)) {
            AllianceBountyActivityManager.instance.addPersonalRewardEvent(conf, finishDelay);
        }
        if (!manager.isAllianceRewardSent(activityId)) {
            AllianceBountyActivityManager.instance.addAllianceRewardEvent(conf, finishDelay + Time.Minute);
        }
        if (!manager.isStarRankRewardSent(activityId)) {
            AllianceBountyActivityManager.instance.addStarRankRewardEvent(conf, finishDelay + Time.Minute * 2);
        }
        if (!manager.isStartActivity(activityId)) {
            long delay = startDelay + MathUtils.randomInt(0, 5) * Time.Minute;
            manager.matchActivityEvent(activityId, delay);
        }
        
        // 临时处理赏金活动4232：142，143，145，146服未正常匹配的逻辑
//        if (activityId == 4232 && ConstantConfig.server_id == 143 && !manager.isStartActivity(activityId)) {
//            List<Integer> serverGroup = Lists.newArrayList(143, 145, 146);
//            manager.matchServer(conf, serverGroup);
//        }
        
    }
}
