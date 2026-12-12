package com.camelgames.doomsdayserver.survivalwar.replay;

import com.alibaba.fastjson.annotation.JSONField;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalWarReplayNode;
import com.camelgames.tools.tuple.Tuple3;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.io.Serializable;
import java.util.Map;
import java.util.Map.Entry;

public class SurvivalWarReplayInitNode implements Serializable {
    private static final long serialVersionUID = 1L;

    @JSONField(name = "nid")
    public long nodeId;
    @JSONField(name = "l")
    public int lvl;
    @JSONField(name = "b")
    public long baseAlliId;

    public ViewSurvivalWarReplayNode toView(Map<Long, Map<Long, Long>> occupyTimelineMap, Map<Long, Map<Long, Tuple3<Long, Long, Long>>> battleTimelineMap) {
        ViewSurvivalWarReplayNode view = new ViewSurvivalWarReplayNode();
        view.nodeId = this.nodeId;
        view.baseAllianceId = this.baseAlliId;

        Map<Long, Long> occupyMap = occupyTimelineMap.getOrDefault(this.nodeId, Maps.newHashMap());
        for (Entry<Long, Long> ent : occupyMap.entrySet()) {
            if (view.occupyTimelines == null) {
                view.occupyTimelines = Lists.newArrayList();
            }
            view.occupyTimelines.add(ent.getKey());
            view.occupyTimelines.add(ent.getValue());
        }

        Map<Long, Tuple3<Long, Long, Long>> battleMap = battleTimelineMap.getOrDefault(this.nodeId, Maps.newHashMap());
        for (Entry<Long, Tuple3<Long, Long, Long>> ent : battleMap.entrySet()) {
            if (view.battleTimelines == null) {
                view.battleTimelines = Lists.newArrayList();
            }
            view.battleTimelines.add(ent.getKey());
            view.battleTimelines.add(ent.getValue().getV1());
            view.battleTimelines.add(ent.getValue().getV2());
            view.battleTimelines.add(ent.getValue().getV3());
        }
        return view;
    }
}
