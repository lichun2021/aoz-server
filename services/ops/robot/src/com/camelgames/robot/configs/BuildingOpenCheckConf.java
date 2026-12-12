package com.camelgames.robot.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.messagepack.messages.TypeCount;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.ArrayList;
import java.util.List;

public class BuildingOpenCheckConf extends MessageBase {

    int level;
    List<TypeCount> checkList = new ArrayList<TypeCount>();

    public void init(Row row) {
        level = ConfUtil.getDataLevel(row.getCellByName("level").getInt(0));
        String data = row.getCellByName("checkData").getString();
        addLevelConf(data);
    }

    public void addLevelConf(String data) {
        checkList = GameUtility.convertStringToTypeCount(data);
    }

    @MessageField(name = "lv")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "c_l")
    public List<TypeCount> getCheckList() {
        return checkList;
    }
}
