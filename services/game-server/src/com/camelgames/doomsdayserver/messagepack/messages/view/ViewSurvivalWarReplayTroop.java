package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.survivalwar.replay.SurvivalWarReplayTroop;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class ViewSurvivalWarReplayTroop extends MessageBase {
    @MessageField(name = "t")
    public long troopId;
    @MessageField(name = "u", comments = "方便服务器定位线上问题,客户端不需要处理")
    public String uuid;
    @MessageField(name = "fn")
    public long from;
    @MessageField(name = "tn")
    public long to;

    @MessageField(name = "s")
    public List<ViewSurvivalWarReplayTroopSpeedup> speedups = Lists.newArrayList();

    public static ViewSurvivalWarReplayTroop of(long troopId, Collection<SurvivalWarReplayTroop> troops, long startTime) {
        ViewSurvivalWarReplayTroop viewa = new ViewSurvivalWarReplayTroop();
        viewa.troopId = troopId;

        SurvivalWarReplayTroop firstTroop = troops.stream().findAny().get();
        viewa.uuid = firstTroop.replayUUID;
        if (firstTroop.withdraw) {
            viewa.from = firstTroop.to;
            viewa.to = firstTroop.from;
        } else {
            viewa.from = firstTroop.from;
            viewa.to = firstTroop.to;
        }
        viewa.speedups = troops.stream().sorted(Comparator.comparing(SurvivalWarReplayTroop::getReplayTime))//
                .map(troop -> {
                    ViewSurvivalWarReplayTroopSpeedup view = new ViewSurvivalWarReplayTroopSpeedup();
                    view.offset = (int) ((troop.replayTime - startTime) / Time.Second);
                    view.withdraw = troop.withdraw;
                    view.timeleft = troop.timeLeft;
                    view.totalTime = troop.totalTime;

                    return view;
                }).collect(Collectors.toList());
        return viewa;
    }
}
