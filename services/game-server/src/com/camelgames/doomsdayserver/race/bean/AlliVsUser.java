package com.camelgames.doomsdayserver.race.bean;

import com.camelgames.doomsdayserver.cross.bean.CrossUser;
import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "race_u")
public class AlliVsUser extends CrossUser {

    private static final long serialVersionUID = -5666886612595632246L;

    public static final String EntryTableName = "allivs_user";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

}
