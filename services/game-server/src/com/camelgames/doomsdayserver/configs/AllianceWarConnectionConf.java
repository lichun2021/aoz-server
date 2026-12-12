package com.camelgames.doomsdayserver.configs;

import java.util.List;
import java.util.Map;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.MathUtils;

public class AllianceWarConnectionConf extends MessageBase {
    @MessageField(name = "d")
    public int distance;
    @MessageField(name = "lid")
    public int leftId;
    @MessageField(name = "rid")
    public int rightId;
    @MessageField(name = "b")
    public List<Integer> b;

    public AllianceWarConnectionConf() {
    }

    public AllianceWarConnectionConf(Map cMap) {
        distance = MathUtils.parseInt(cMap.get("d"));
        leftId = MathUtils.parseInt(cMap.get("lid"));
        rightId = MathUtils.parseInt(cMap.get("rid"));
        b = (List<Integer>) cMap.get("b");
    }

    public int getLeftId() {
        return leftId;
    }

    public int getRightId() {
        return rightId;
    }

    public int getDistance() {
        return distance;
    }

}
