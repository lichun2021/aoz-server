package com.camelgames.doomsdayserver.schedule.batch;

import java.util.Set;

import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWatcher;


public class DelaySyncTower {

    public long watchUserId;

    public ViewWatcher updateWatcher;

    public Long deleteWatcher;

    public Set<Long> deleteWatchers;

}
