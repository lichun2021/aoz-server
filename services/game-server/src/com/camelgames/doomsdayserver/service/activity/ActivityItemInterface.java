package com.camelgames.doomsdayserver.service.activity;

import com.camelgames.doomsdayserver.messagepack.messages.view.ViewItemExtra;

public interface ActivityItemInterface {
    public boolean isExpiredTime(int itemGid);
    public ViewItemExtra getActivityItemType(int gid);
    //public List<Long> getItemInActivity(int gid);
}
