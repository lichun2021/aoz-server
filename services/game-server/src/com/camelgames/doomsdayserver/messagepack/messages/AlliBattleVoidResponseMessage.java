package com.camelgames.doomsdayserver.messagepack.messages;

public class AlliBattleVoidResponseMessage extends AlliBattleResponseMessage {
    int action;

    @Override
    public int getAction() {
        return action;
    }

    public void setAction(int action) {
        this.action = action;
    }
}
