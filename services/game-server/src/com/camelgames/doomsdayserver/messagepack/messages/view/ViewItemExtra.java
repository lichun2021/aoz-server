package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.GameEnums.ItemViewType;

public class ViewItemExtra {

    private ItemViewType type;
    private long activityId;
    private int endTime;

    public static ViewItemExtra of(ItemViewType type) {
        ViewItemExtra view = new ViewItemExtra();
        view.type = type;
        return view;
    }

    public static ViewItemExtra of(ItemViewType type, long activityId, int endTime) {
        ViewItemExtra view = new ViewItemExtra();
        view.type = type;
        view.activityId = activityId;
        view.endTime = endTime;
        return view;
    }

    public ItemViewType getType() {
        return type;
    }

    public long getActivityId() {
        return activityId;
    }

    public int getEndTime() {
        return endTime;
    }

}
