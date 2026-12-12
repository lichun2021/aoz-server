package com.camelgames.doomsdayserver.bean.trans;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "topic_con_t", timeout = 3600)
public class TopicContentText extends TransBasic {

    private static final long serialVersionUID = -1365494393629896471L;

    public static final String EntryTableName = "topic_content_text";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
