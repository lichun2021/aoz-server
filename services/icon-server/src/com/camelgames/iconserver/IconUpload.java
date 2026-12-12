package com.camelgames.iconserver;

import com.camelgames.iconserver.bean.UserIconInfo;

public abstract class IconUpload {
    public abstract boolean put(UserIconInfo iconInfo, byte[] fileUpload);
    public abstract  boolean delete(UserIconInfo iconInfo);
}
