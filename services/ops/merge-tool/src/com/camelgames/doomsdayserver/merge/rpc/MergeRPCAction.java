package com.camelgames.doomsdayserver.merge.rpc;

import com.camelgames.GameEnum;
import com.camelgames.IdEnum;
import com.camelgames.rpc.RPCAction;

public enum  MergeRPCAction  implements GameEnum {

    // system 0
    none(0),

   
    ;
    private final int id;

    static {
        IdEnum.check(RPCAction.class);
    }

    private MergeRPCAction(int id) {
        this.id = id;
    }

    @Override
    public int id() {
        return id;
    }

    public static MergeRPCAction get(int id) {
        return IdEnum.get(MergeRPCAction.class, id);
    }
}