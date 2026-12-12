package com.camelgames.doomsdayserver.messagepack.messages;

import java.util.List;

import com.camelgames.messages.MessageField;

public class AlliBattleRequestMessage extends CrossRequestMessage {

    @MessageField(name = "trans_id", client = false)
    public Long transactionId;

    @MessageField(name = "cost_id", client = false)
    public Long costRecordId;

    @MessageField(name = "cost_items", client = false)
    public List<Integer> costItems;
}
