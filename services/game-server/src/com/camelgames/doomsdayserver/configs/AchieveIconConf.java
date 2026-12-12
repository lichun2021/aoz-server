package com.camelgames.doomsdayserver.configs;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.AchieveCate;
import com.camelgames.messages.MessageBase;

public class AchieveIconConf extends MessageBase {

    private int gid;
    private int star;
    private int icon;
    private int type;

    public AchieveIconConf() {

    }

    public void init(Row row) {
        this.gid = row.getCellByName("gid").getInt(0);
        this.star = row.getCellByName("star").getInt(0);
        this.icon = row.getCellByName("icon").getInt(0);
        this.type = row.getCellByName("type").getInt(0);
    }

    public int getGid() {
        return gid;
    }

    public int getStar() {
        return star;
    }

    public int getIcon() {
        return icon;
    }

    public AchieveCate cate() {
        return IdEnum.get(AchieveCate.class, gid);
    }

    public int getType() {
        return type;
    }

}
