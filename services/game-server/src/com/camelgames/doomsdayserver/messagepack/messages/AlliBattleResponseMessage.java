package com.camelgames.doomsdayserver.messagepack.messages;

import com.camelgames.messages.MessageField;

public class AlliBattleResponseMessage extends CrossResponseMessage {

    // 如果gameServer需要等待战斗server的结果来做第二部操作,那么需要设置此字段
    @MessageField(name = "trans_id", client = false)
    public Long transactionId;

}
