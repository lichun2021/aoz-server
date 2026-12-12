package com.camelgames.doomsdayserver.schedule.batch;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBattleTroop;


public class DelaySyncAlliBattle {

    public long watchUserId;

    public List<ViewAllianceBattleTroop> createTroops;

    public List<ViewAllianceBattleTroop> updateTroops;

    public List<Long> deleteTroops;

}
