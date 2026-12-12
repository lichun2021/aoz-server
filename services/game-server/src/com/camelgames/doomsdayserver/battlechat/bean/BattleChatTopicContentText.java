package com.camelgames.doomsdayserver.battlechat.bean;

import com.camelgames.doomsdayserver.bean.trans.TransBasic;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "BattleChatTopicContentText_")
public class BattleChatTopicContentText extends TransBasic {

    private static final long serialVersionUID = 1L;
    
    public static final String EntryTableName = "battle_chat_topic_content_text";

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

}
