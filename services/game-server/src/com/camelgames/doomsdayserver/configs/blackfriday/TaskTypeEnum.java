package com.camelgames.doomsdayserver.configs.blackfriday;

import com.camelgames.GameEnum;

/**
 * @ClassName TaskTypeEnum
 * @BelongPackage com.camelgames.doomsdayserver.configs.blackfriday
 * @Description: 黑五任务枚举
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/10/13
 * @Version V1.1.0
 */
public enum TaskTypeEnum implements GameEnum {

    LOGIN(1001),//登录
    COLLECT_FARM(1002),//采集粮食
    COLLECT_OIL(1003),//采集石油
    KILL_MONSTER(1004),//杀怪
    SPEED_UP(1005),//加速
    MOJO_PAY(1006),//商城中消耗黄金
    BIG_HIT(1007),//暴击次数
    PACKAGE_BUY(1008),//礼包购买
    ALLIANCE_HELP(1009),//联盟帮助
    ALLIANCE_DONATE(1010),//联盟捐献

    HERO_SENIOR_RECRUIT(1011),//副官高级招募
    MELD_MATERIALS(1012),//进行n次材料加工
    USE_OFFICER_XP(1013),//消耗副官经验n

    PURCHASE_PACK(1014),//1.累积购买包含$0黄金以上的礼包；
    USE_TITAN_XP(1015),//2.消耗$0变异肉块；
    USE_PURPLE_OFFICER_FRAGMENT(1016),//3.消耗$0个紫色品质的副官碎片；
    RESOURCE_SPECIAL_SALE(1017),//6.购买$0次资源特卖；
    RUINS_EXPLORATION(1018),//7.进行$0次废墟探索；
    USE_OFFICER_SKILL_XP_BOOK(1019),//副官经验消耗副官技能经验n点


    GET_X_GREEN_QUALITY_DECORAIONS(1020), //获得X个绿色品质的装饰
    GET_X_BLUE_QUALITY_DECORAIONS(1021), //获得X个蓝色Y品质的装饰
    GET_X_PURPLE_QUALITY_DECORAIONS(1022), //获得X个紫色品质的装饰
    GET_X_ORANGE_QUALITY_DECORAIONS(1023), //获得X个橙色品质的装饰
    USE_TITAN_EQUIP_MATERIAL(1024),//消耗$0个泰坦装备合金（gid：67240368）
    USE_TITAN_EQUIP_CHIP(1025),//消耗$0个泰坦装备芯片（gid：67240369）

    //以下为新手连线任务类型
    ACTIVE_GOLDEN_QUEUE(1026),//激活永久队列
    POWER_UP_TO_XXX(1027),//玩家战力达到xxx
    USE_STAMINA(1028), // 消耗体力
    ForthAnniversaryBP_LEVEL(1029), // 限定BP等级

    // 捕鱼活动的任务
    CatchFishBuyFishMap(1030),//购买$0次高级渔网
    CatchFishBuyFishFood(1031),//累计购买$0个饵料
    GET_ITEM(1032), // 获得道具

    // 战机连线任务
    UseWarplaneEnergySource(1033), // 消耗战机经验
    UseWarplaneAlloy(1034), // 消耗战机合金
    UseWarplaneBlueprint(1035), // 消耗战机蓝图
    UseWarplaneComponent(1036), // 消耗战机元件
    UseWarplaneDataModule(1037),// 消耗战机数据模组
    DrawWebPaymentLottery(1038),// 抽取网页支付转盘
    PayExpeditionPrepare(1039),// 使用aoz币购买远征备战
    ;

    private final int id;

    TaskTypeEnum(int id) {
        this.id = id;
    }

    @Override
    public int id() {
        return id;
    }
}
