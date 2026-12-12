package com.camelgames.doomsdayserver.service.items.processor.box;

import com.camelgames.doomsdayserver.configs.GlobalType;

public class CookieProcessor extends AbsBoxProcessor {

    @Override
    public GlobalType type() {
        return GlobalType.itemCookie;
    }

}