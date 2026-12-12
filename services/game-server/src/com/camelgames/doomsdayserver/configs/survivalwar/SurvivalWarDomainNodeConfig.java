package com.camelgames.doomsdayserver.configs.survivalwar;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;

public class SurvivalWarDomainNodeConfig extends MessageBase {
    private long baseid;
	private List<Long> domainIds = new ArrayList<>();

    public void init(Row row) {
    	baseid = row.getInt("baseid");
        String[] domainidArr = row.getString("domainid").split(",");
        for (String domainId : domainidArr) {
        	domainIds.add(Long.valueOf(domainId));
        }
    }

    public long getBaseid() {
		return baseid;
	}

	public List<Long> getDomainIds() {
		return domainIds;
	}
}
