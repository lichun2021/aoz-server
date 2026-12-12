package com.camelgames.doomsdayserver.configs.survivalwar;

import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.ArrayList;
import java.util.List;

public class SurvivalWarNodeConfig extends MessageBase {
    private long id;
    private String name;
    private String coordinate;
    private int x;
    private int y;
    private int z;
    private int level;
    private boolean canAttack;
    private List<Integer> zoneIds = new ArrayList<>();

    public void init(Row row) {
        id = row.getInt("id");
        name = row.getString("name");
        coordinate = row.getString("coordinate");
        level = row.getInt("lv");
        canAttack = row.getInt("type") == 1;
        String[] zoneArr = row.getString("zoneid").split(",");
        for (String zoneId : zoneArr) {
            zoneIds.add(Integer.valueOf(zoneId));
        }
        String[] arr = coordinate.split(",");
        x = Integer.valueOf(arr[0]);
        y = Integer.valueOf(arr[1]);
        z = Integer.valueOf(arr[2]);
    }

    @MessageField(name = "id")
    public long getId() {
        return id;
    }

    @MessageField(name = "n")
    public String getName() {
        return name;
    }

    public String getCoordinate() {
        return coordinate;
    }

    @MessageField(name = "l")
    public int getLevel() {
        return level;
    }

    @MessageField(name = "ica")
    public boolean isCanAttack() {
        return canAttack;
    }

    public List<Integer> getZoneIds() {
        return zoneIds;
    }

    @MessageField(name = "x")
    public int getX() {
        return x;
    }

    @MessageField(name = "y")
    public int getY() {
        return y;
    }

    @MessageField(name = "z")
    public int getZ() {
        return z;
    }
}
