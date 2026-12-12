package com.camelgames.doomsdayserver.configs.teamracing;

/**
 * @ClassName CatchTypeEnum
 * @BelongPackage com.camelgames.doomsdayserver.configs.teamracing
 * @Description: 抽卡类型定义枚举
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/7/6
 * @Version V1.1.0
 */
public enum CatchTypeEnum {

    NORMAL(1),// 普通
    MOJO(2),// 黄金
    PACKAGE(3),//购买礼包
    ;

    private int id;

    private CatchTypeEnum(int id) {
        this.id = id;
    }

    public static CatchTypeEnum getCatchTypeById(int id) {
        for (CatchTypeEnum v : CatchTypeEnum.values()) {
            if (v.id == id) {
                return v;
            }
        }
        return NORMAL;
    }

    public int getId() {
        return id;
    }
}
