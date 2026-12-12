package com.camelgames.doomsdayserver.battlechat;

import com.camelgames.IdEnum;

public class BattleChatIdManager {

    public static long getBattleId(long warId, BattleChatType chatType) {
        return warId * 10000 + chatType.id();
    }

    public static long getWarId(long battleId) {
        return (long) (battleId / 10000);
    }

    public static BattleChatType getWarType(long battleId) {
        return IdEnum.get(BattleChatType.class, (int) (battleId % 10000));
    }

    public static void main(String[] args) {
        long battleId = getBattleId(123, BattleChatType.RoyalWar);

        System.out.println(battleId);
        System.out.println(getWarId(battleId));
        System.out.println(getWarType(battleId));
    }

}
