package com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;


/**
 * @Title: ViewDungeonExplorerBattleReport
 * @ClassName: com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer.ViewDungeonExplorerBattleReport.java
 * @Description: 地牢战斗报告协议数据
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 20-11-10
 */
public class ViewDungeonExplorerBattleReport extends MessageBase {
    @MessageField(name = "id", comments = "数据库id")
    public long id;

    @MessageField(name = "w", comments = "玩家是否赢了")
    public boolean isWin;

    @MessageField(name = "t", comments = "战斗发生时间戳，单位：秒")
    public int happenTime;

    @MessageField(name = "l", comments = "发生层级")
    public int layer;

    @MessageField(name = "rs", comments = "奖励列表")
    public List<Reward> rewards;

    @MessageField(name = "s_p", comments = "部队战力")
    public long soldierPower;

    @MessageField(name = "s_n", comments = "部队存活单位")
    public long soldierPop;

    @MessageField(name = "l_n", comments = "损失部队单位")
    public long loseSoldierPop;

    @MessageField(name = "l_p", comments = "损失战力")
    public long losePower;

    @MessageField(name = "k_e", comments = "消灭敌军单位")
    public long killEnemyPop;

    @MessageField(name = "w_n", comments = "受伤单位")
    public long woundedPop;

    @MessageField(name = "v", comments = "录像回放ID")
    public long playBackId;

    @MessageField(name = "m_i", comments = "怪物Id")
    public long monsterId;

    @MessageField(name = "m_l", comments = "怪物Level")
    public int monsterLevel;

    @MessageField(name = "ty", comments = "战报类型:1,普通,2:炸弹,3:点金手,4:扫荡, 5,最终boss")
    public int type;

    @MessageField(name = "f_b_d", comments = "最终boss伤害值")
    public long finalBossDamage;


    @MessageField(name = "a_c_t", comments = "攻击的地格怪物类型")
    public int attackCellType;


}
