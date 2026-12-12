package com.camelgames.doomsdayserver.service.items.processor.citybuff.effects;

import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.AbsChatSkinProcessor;

public class ChatEffect20Processor extends AbsChatSkinProcessor{
    @Override
    public GlobalType type() {
        return GlobalType.itemChatEffect20;
    }
}