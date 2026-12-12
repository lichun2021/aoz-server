package com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

/**
 * @ClassName MonsterData
 * @BelongPackage com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer
 * @Description: 随机到的怪物信息
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2020/7/28
 * @Version V1.1.0
 */
public class ViewMonsterData extends MessageBase {
    @MessageField(name="gid", comments = "怪物gid")
    public int gid;

    @MessageField(name="l", comments = "怪物等级")
    public int level;

    @MessageField(name="i", comments = "iconId")
    public int iconId;

    @MessageField(name = "sc", comments = "模型大小")
    public float scale;

    @MessageField(name="m", comments = "模型id")
    public int modelId;

    @MessageField(name="p", comments = "战力")
    public long power;

    @MessageField(name="s", comments = "sub id")
    public int subId;

    @MessageField(name="cs", comments = "是否可见")
    public boolean canSee;

    @MessageField(name = "csk", comments = "是否可跳过动画")
    public boolean canSkip;

    @MessageField(name = "b_b", comments = "怪掉落的buff列表")
    public ViewItemData viewItemData;

    @MessageField(name = "r_n", comments = "客户端资源文件")
    public String resName;

    @MessageField(name = "t", comments = "类型")
    public int type;

    @MessageField(name = "st", comments = "子类型")
    public int subType;

    @MessageField(name = "m_w_c", comments = "当前boss对应的士兵原型Id,仅在配置兵种为id和个数二元组时取第一个")
    public Integer monsterWarriorConfId;

}
