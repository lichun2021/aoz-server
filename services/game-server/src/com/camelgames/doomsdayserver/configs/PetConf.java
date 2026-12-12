package com.camelgames.doomsdayserver.configs;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.WarriorType;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class PetConf extends MessageBase {
    int gid;
    WarriorType wtype;
    int level;
    int costExp;

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());

        costExp = row.getCellByName("costExp").getInt();
        wtype = IdEnum.get(WarriorType.class, row.getCellByName("type").getInt());
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "lv")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "exp")
    public int getCostExp() {
        return costExp;
    }

    @MessageField(name = "wty")
    public WarriorType getWtype() {
        return wtype;
    }
}
