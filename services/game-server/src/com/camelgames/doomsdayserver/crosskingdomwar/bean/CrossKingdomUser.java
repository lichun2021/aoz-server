package com.camelgames.doomsdayserver.crosskingdomwar.bean;

import com.camelgames.doomsdayserver.cross.bean.CrossUser;
import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "crosskingdom_u")
public class CrossKingdomUser extends CrossUser {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "cross_kingdom_user";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

}
