package com.camelgames.doomsdayserver.schedule;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.bean.activity.common.AllianceBountyActivityConf;
import com.camelgames.doomsdayserver.service.AllianceBountyActivityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;

public class AllianceBountyPreviewEvent extends ScheduleEvent {
    private static final int SEND_BATCH_NUM = 200;
    AllianceBountyActivityConf conf;
    long activityId;
    List<Long> userIds;
    boolean firstRecursion;
    
    @Override
    public String getId() {
        return String.format("%s_%d", this.getClass().getName(), activityId);
    }

    public AllianceBountyPreviewEvent(AllianceBountyActivityConf conf, long delay, List<Long> userIds, boolean firstRecursion) {
        super(delay);
        this.conf = conf;
        this.activityId = conf.getBase().getId();
        this.userIds = userIds;
        this.firstRecursion = firstRecursion;
    }
    
    @Override
    public void exec() {
        if (firstRecursion || userIds == null) {
            userIds = AllianceBountyActivityService.instance.getPreviewUserIds(activityId);
        }
        if (userIds.size() > 0) {
            int send = 0;
            List<Long> copyUserIds = new ArrayList<>(userIds);
            List<Long> sendUserIds = new ArrayList<>(); 
            while(send < SEND_BATCH_NUM && copyUserIds.size() > 0) {
                 long userId = copyUserIds.remove(0);
                 AllianceBountyActivityManager.instance.sendPreviewMail(userId, conf);
                 sendUserIds.add(userId);
                 send++;
            }
            LoggerService.debug("AllianceBountyPreviewEvent send preview mail send {} userIds {}", send, sendUserIds);
            if (copyUserIds.size() > 0) {
                ScheduleEventManager.instance.submit(new AllianceBountyPreviewEvent(conf, 0, copyUserIds, false));
            } else {
                AllianceBountyActivityManager.instance.setPreviewMailSent(activityId);
            }
        } else {
            AllianceBountyActivityManager.instance.setPreviewMailSent(activityId);
        }
    }

}
