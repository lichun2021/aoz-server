package com.camelgames.doomsdayserver.configs.dungeonexplorer;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;

/**
 * @ClassName DungeonExplorerPlayerGrowConf
 * @BelongPackage com.camelgames.doomsdayserver.configs.dungeonexplorer
 * @Description: 地牢玩家成长线配置
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2020/7/29
 * @Version V1.1.0
 */
public class DungeonExplorerPlayerGrowConf extends MessageBase {
    int cityLevel;
    List<Integer> threeDimensionalRatios;
    int powerRatio;
    int componentsRatio;

    public void init(Row row){
        this.cityLevel = ConfUtil.getDataLevel(row.getInt("cityLevel"));
        this.threeDimensionalRatios = GameUtility.convertStringToList(row.getString("threeDimensionalRatio"), Integer.class);
        this.powerRatio = row.getInt("powerRatio");
        this.componentsRatio = row.getInt("componentsRatio");
    }

    public int getCityLevel() {
        return cityLevel;
    }

    public List<Integer> getThreeDimensionalRatio() {
        return threeDimensionalRatios;
    }

    public int getPowerRatio() {
        return powerRatio;
    }

    public int getComponentsRatio() {
        return componentsRatio;
    }
}
