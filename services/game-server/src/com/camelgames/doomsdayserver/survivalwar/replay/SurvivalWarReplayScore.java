package com.camelgames.doomsdayserver.survivalwar.replay;

import com.alibaba.fastjson.annotation.JSONField;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurvivalWarReplayScore;
import com.camelgames.tools.Time;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Map;
import java.util.Map.Entry;

public class SurvivalWarReplayScore implements Serializable {
    private static final long serialVersionUID = 1L;
    @JSONField(name = "rt")
    public long replayTime;
    @JSONField(name = "alli")
    public Map<Long, Long> scores;

    @JSONField(serialize = false, deserialize = false)
    public ViewSurvivalWarReplayScore toView(long startTime, Map<Long, ViewAlliance> allis) {
        ViewSurvivalWarReplayScore view = new ViewSurvivalWarReplayScore();
        view.offset = (int) ((replayTime - startTime) / Time.Second);
        view.alliances = new ArrayList<>();
        for (Entry<Long, Long> entry : scores.entrySet()) {
            long aid = entry.getKey();
            long score = entry.getValue();
            if (allis.containsKey(aid)) {
                ViewAlliance a = allis.get(aid);
                ViewAlliance v = new ViewAlliance();
                v.id = a.id;
                v.shortName = a.shortName;
                v.commnRankScore = score;
                view.alliances.add(v);
            }
        }
        return view;
    }
}
