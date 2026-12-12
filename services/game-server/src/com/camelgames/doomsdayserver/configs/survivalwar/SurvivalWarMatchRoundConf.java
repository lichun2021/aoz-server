package com.camelgames.doomsdayserver.configs.survivalwar;

import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;

public class SurvivalWarMatchRoundConf extends MessageBase{
    private int round;
    private int seed;
    private int interval;
    
    public void init(Row row) {
    	round = row.getCellByName("round").getInt();
    	seed = row.getCellByName("seed").getInt();
        interval = row.getCellByName("interval").getInt();
    }

	public int getRound() {
		return round;
	}

	public int getSeed() {
		return seed;
	}

	public int getInterval() {
		return interval;
	}

    
    
}
