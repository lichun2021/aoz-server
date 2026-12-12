package com.camelgames.doomsdayserver.configs;

public class UnrivaledTalentPayConf extends PaymentConf {
    private int talentId;

    public UnrivaledTalentPayConf() {

    }

    public UnrivaledTalentPayConf(Row row, int index) {
        super(row, index);
        talentId = row.getInt("geniusId");
    }

    public int getTalentId() {
        return talentId;
    }
}
