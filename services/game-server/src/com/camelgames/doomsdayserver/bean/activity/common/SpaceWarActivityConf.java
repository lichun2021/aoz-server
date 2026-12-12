package com.camelgames.doomsdayserver.bean.activity.common;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameEnums.ActivityStatus;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.STWarDisplayType;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSTWarStatus;
import com.camelgames.doomsdayserver.spacewar.SpaceWarDataManager;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceServerExt;
import com.camelgames.tools.Time;

public class SpaceWarActivityConf {

    protected ActivityBaseConf base;

    public SpaceWarActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
    }

    public long getId() {
        return base.getId();
    }

    public ActivityBaseConf getBase() {
        return base;
    }

    public boolean isStarted() {
        return Time.nowInt() > this.base.getBeginTime();
    }

    public ActivityExhibitionItem toExhibitonItem(GameLanguage language) {
        SpaceServerExt ext = SpaceWarDataManager.instance.findServerExt(ConstantConfig.server_id);
        if (ext == null || !ext.isOpen()) {
            return null;
        }
        ViewSTWarStatus status = SpaceWarService.instance.getSTWarStatus();
        if (this.base.isEnable() && this.base.getStatus() == ActivityStatus.Valid && status != null) {
            if (!StringUtils.isEmpty(this.base.getIcon()) && !StringUtils.isEmpty(this.base.getTitle(language)) && !StringUtils.isEmpty(this.base.getDesc(language))) {
                String desc = this.base.getDesc(language);
                String title = this.base.getTitle(language);
                ActivityExhibitionItem item = new ActivityExhibitionItem();
                item.background = this.base.getBackGround();
                item.icon = this.base.getIcon();
                item.id = this.base.getId();
                item.startTime = this.base.getBeginTime();
                item.endTime = this.base.getEndTime();
                item.desc = desc;
                item.title = title;
                item.type = this.base.getType().id();
                item.stWarDisplayType = status.status;
                if (status.stWarEnemySvrId != null) {
                    item.stWarEnemySvrId = status.stWarEnemySvrId;
                }
                if (status.status == STWarDisplayType.Waitting.id()) {
                    item.startTime = status.stWarTime;
                    item.endTime = status.stWarTime + Time.Week;
                } else if (status.status == STWarDisplayType.Prepare.id()) {
                    item.startTime = 1;
                    item.endTime = status.stWarTime;
                } else if (status.status == STWarDisplayType.Fight.id()) {
                    item.endTime = status.stWarTime;
                } else if (status.status == STWarDisplayType.Revenge.id()) {
                    item.startTime = 1;
                    item.endTime = status.stWarTime;
                } else if (status.status == STWarDisplayType.Finish.id()) {
                    item.startTime = 1;
                    item.endTime = 1;
                }
                return item;
            }
        }
        return null;
    }

}
