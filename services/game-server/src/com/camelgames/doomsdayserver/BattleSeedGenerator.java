package com.camelgames.doomsdayserver;

import java.util.Random;

import com.camelgames.tools.Time;

public class BattleSeedGenerator {

    public static int createRandomSeed() {
        return 50000 + new Random(Time.nowLong()).nextInt(30000);
    }

}
