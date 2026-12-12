package com.camelgames.doomsdayserver.configs;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

/**
 * 只用于给客户端传输配置 业务逻辑还是走WorldMapRegion结构
 * 
 * @author ocean
 *
 */
public class MapZoneConf extends MessageBase {
    int zoneId;
    int centerX;
    int centerY;
    int minRange;
    int maxRange;
    int worldStage;
    int blackLand;
    

    public void init(Row row) {
        zoneId = row.getCellByName("zoneId").getInt();
        String[] posStr = row.getCellByName("centerPos").getString().split(",");
        centerX = Integer.parseInt(posStr[0]);
        centerY = Integer.parseInt(posStr[1]);
        minRange = row.getCellByName("minRange").getInt();
        maxRange = row.getCellByName("maxRange").getInt();
        worldStage = ConfUtil.getDataLevel(row.getCellByName("worldStage").getInt());
        blackLand = row.getCellByName("BlackPlane").getInt();
    }

    @MessageField(name = "zoneId")
    public int getZoneId() {
        return zoneId;
    }

    @MessageField(name = "x")
    public int getCenterX() {
        return centerX;
    }

    @MessageField(name = "y")
    public int getCenterY() {
        return centerY;
    }

    @MessageField(name = "min_r")
    public int getMinRange() {
        return minRange;
    }

    @MessageField(name = "max_r")
    public int getMaxRange() {
        return maxRange;
    }

    @MessageField(name = "stage")
    public int getWorldStage() {
        return worldStage;
    }
    
    @MessageField(name = "black_l")
    public int getBlackLand()
    {
    	return this.blackLand;
    }

}
