package com.camelgames.doomsdayserver.schedule.batch;

import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapNode;
import com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar.ViewSWMapNode;

public class DelayMapNode {

    public long watchUserId;

    public ViewMapNode updateNode;

    public ViewSWMapNode updateSWNode;

}
