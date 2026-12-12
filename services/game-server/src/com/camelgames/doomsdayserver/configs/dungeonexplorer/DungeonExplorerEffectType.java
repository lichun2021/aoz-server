package com.camelgames.doomsdayserver.configs.dungeonexplorer;

import com.camelgames.GameEnum;

/**
 * @ClassName DungeonExplorerEffectType
 * @BelongPackage com.camelgames.doomsdayserver.configs.dungeonexplorer
 * @Description: 地牢专属效果id定义
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2020/8/14
 * @Version V1.1.0
 */
public enum DungeonExplorerEffectType implements GameEnum {
    LowerInjuryRate(302317570),
    PickUpPartUpRate(302317571),
    MonsterDropUpRate(302317572),
    IncreaseSoldierRate(302317573),
    IncreaseZombieRate(302317574),
    ;

    private int effectId;

    private DungeonExplorerEffectType(int id) {
        this.effectId = id;
    }

    @Override
    public int id() {
        return effectId;
    }
}
