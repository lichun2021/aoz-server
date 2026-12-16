package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

import java.util.List;

public class ViewHero extends MessageBase implements ArrayView {

    @MessageField(name = "gid")
    public Integer gid;

    @MessageField(name = "lv")
    public Integer level;

    @MessageField(name = "st")
    public Integer star;
    
    @MessageField(name = "s_stage")
    public Integer starStage;

    @MessageField(name = "xp")
    public int xp;
    
    @MessageField(name = "ba_s")
    public int basicSkill;
    
    @MessageField(name = "skills")
    public List<Integer> skillList = Lists.newArrayList();//-1代表没有解锁，0，为已解锁，>0为已学习的技能gid
    
    @MessageField(name = "ac_skill")
    public ViewHeroActiveSkill activeSkill;

    @MessageField(name = "s_gid")
    public Integer skinGid;

    @MessageField(name = "eq")
    public List<com.camelgames.doomsdayserver.gameplay13885.HeroEquipmentModels.ViewHeroEquipment> equipments;
    
    @Override
    public Object getUniqueKey() {
        return gid;
    }

}
