package com.camelgames.doomsdayserver.threekingdom.bean.gamedb;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTkUserKillList;
import com.google.common.collect.Lists;

public class TkKillRank {

    public List<ViewTkUserKillList> ranks = Lists.newArrayList();

    public Integer myRank;
}
