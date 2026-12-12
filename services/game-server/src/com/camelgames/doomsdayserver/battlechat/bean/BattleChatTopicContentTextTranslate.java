package com.camelgames.doomsdayserver.battlechat.bean;

import com.camelgames.doomsdayserver.bean.trans.TopicContentTextTranslate;
import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "BattleChatTopicContentTextTranslate_")
public class BattleChatTopicContentTextTranslate extends TopicContentTextTranslate {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "battle_chat_topic_content_text_translate";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
}
