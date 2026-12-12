package com.camelgames.doomsdayserver.expeditionwar;

public class ExpeditionStarManager {

    public static final int StarRealmCount = 87;

    public static int getStarMinServer(int starId) {
        return (starId - 1) * StarRealmCount + 1;
    }

    public static int getStarMaxServer(int starId) {
        return starId * StarRealmCount;
    }

    public static int getStarId(int serverId) {
        for (int loop = 0; loop <= 10000; loop++) {
            if (1 + loop * StarRealmCount <= serverId && serverId <= (1 + loop) * StarRealmCount) {
                return loop + 1;
            }
        }
        return 1;
    }

}
