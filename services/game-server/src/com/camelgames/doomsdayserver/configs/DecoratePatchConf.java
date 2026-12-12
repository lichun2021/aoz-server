package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class DecoratePatchConf extends MessageBase {
    int piecesGid;
    int quantity;
    int gid;

    public void init(Row row) {
        piecesGid = row.getInt("piecesGid");
        quantity = row.getInt("quantity");
        gid = row.getInt("gid");
    }

    @MessageField(name = "p_gid")
    public int getPiecesGid() {
        return piecesGid;
    }

    @MessageField(name = "q")
    public int getQuantity() {
        return quantity;
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }
}
