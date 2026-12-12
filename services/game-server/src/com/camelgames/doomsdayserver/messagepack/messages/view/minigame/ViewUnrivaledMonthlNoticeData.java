package com.camelgames.doomsdayserver.messagepack.messages.view.minigame;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewUnrivaledMonthlNoticeData extends MessageBase {

    @MessageField(name = "i_g")
    public List<Integer> itemGids;
}
