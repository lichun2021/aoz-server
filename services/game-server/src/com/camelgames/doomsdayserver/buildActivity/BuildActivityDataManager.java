package com.camelgames.doomsdayserver.buildActivity;

import com.camelgames.doomsdayserver.buildActivity.bean.centerdb.BuildAct;
import com.google.common.collect.Maps;

import java.util.Optional;
import java.util.concurrent.ConcurrentMap;

public class BuildActivityDataManager {
    public static BuildActivityDataManager instance = new BuildActivityDataManager();

    private ConcurrentMap<Long, BuildAct> actMap = Maps.newConcurrentMap();


    public void loadInitData() {
        this.actMap = BuildActivityDbToolManager.instance.findAllAct();
    }

    public ConcurrentMap<Long, BuildAct> getActMap() {
        return actMap;
    }

    public BuildAct getCurAct() {
        Optional<BuildAct> o = actMap.values().stream().filter(l -> l.isActValid()).findAny();
        return o.isPresent() ? o.get() : null;
    }

    public BuildAct getCurViewAct() {
        Optional<BuildAct> o = actMap.values().stream().filter(l -> l.isActViewValid()).findAny();
        return o.isPresent() ? o.get() : null;
    }

    public BuildAct getActById(long actId) {
        return actMap.get(actId);
    }
}
