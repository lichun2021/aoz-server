package com.camelgames.doomsdayserver.bean.trans;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "alliance_agenda_ti_t", timeout = 3600)
public final class AllianceAgendaTitleText extends TransBasic {

    private static final long serialVersionUID = -1361494393629896471L;

    public static final String EntryTableName = "alliance_agenda_title_text";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
