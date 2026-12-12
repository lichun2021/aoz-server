package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;

import org.dom4j.Element;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.InviteDisplayActivityConf;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewInviteDisplay;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;

public class InviteDisplayManager extends ActivityManager {
    InviteDisplayActivityConf conf;
    private boolean modify;

    @Override
    public ActivityType getType() {
        return ActivityType.inviteDisplay;
    }

    @Override
    public void checkStatus() {
        if (modify) {
            syncCreateInviteConf();
            modify = false;
        }

    }

    private void syncCreateInviteConf() {
        if (conf == null) {
            return;
        }
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            ViewInviteDisplay display = conf.toDisplay();
            if (display != null) {
                CommonResponse.getUpdate(userId).invDisplay = display;
            }
        }
    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        if (conf == null) {
            modify = true;
            conf = createInviteDisplayConf(newConf);
        }
        return true;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        conf = null;
        return true;
    }

    @Override
    public boolean updateActivityConf(ActivityBaseConf newConf) {
        modify = true;
        conf = createInviteDisplayConf(newConf);
        return true;
    }


    private InviteDisplayActivityConf createInviteDisplayConf(ActivityBaseConf baseConf) {
        InviteDisplayActivityConf newConf = new InviteDisplayActivityConf();
        newConf.setBaseConf(baseConf);
        Element root = baseConf.getXml().getRootElement().element("task");
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            newConf.initTime(row);
            break;
        }
        return newConf;

    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return new ArrayList<ActivityExhibitionItem>();

    }

    public ViewInviteDisplay getDisplayConf() {
        if (conf != null) {
            return conf.toDisplay();
        } else {
            return null;
        }
    }

}
