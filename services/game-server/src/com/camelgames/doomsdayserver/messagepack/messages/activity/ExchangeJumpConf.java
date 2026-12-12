package com.camelgames.doomsdayserver.messagepack.messages.activity;

import com.camelgames.doomsdayserver.configs.Row;

public class ExchangeJumpConf {
    public int id;
    public int jump;
    public int gid;

    public ExchangeJumpConf(Row row) {
        id = row.getCellByName("ID").getInt();
        gid = row.getCellByName("gid").getInt();
        jump = row.getCellByName("jump").getInt();
    }

    public ExchangeJumpConfMessage toMessage(String des) {
        ExchangeJumpConfMessage message = new ExchangeJumpConfMessage();
        message.id = id;
        message.jump = jump;
        message.gid = gid;
        message.description = des;
        return message;
    }
}
