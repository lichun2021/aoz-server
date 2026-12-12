package com.camelgames.doomsdayserver.bean.mail;

import java.io.Serializable;
import java.util.List;

import com.alibaba.fastjson.annotation.JSONField;
import com.google.common.collect.Lists;

public class SpyHero implements Serializable {
    private static final long serialVersionUID = -6046335111944522785L;

    
    @JSONField(name = "gid")
    public Integer gid;

    @JSONField(name = "level")
    public Integer level;

    @JSONField(name = "star")
    public Integer star;
    
    @JSONField(name = "star_stage")
    public Integer starStage;

    @JSONField(name = "xp")
    public int xp;
    
    @JSONField(name = "basic_skill")
    public int basicSkill;
    
    @JSONField(name = "skills")
    public List<Integer> skillList = Lists.newArrayList();//-1代表没有解锁，0，为已解锁，>0为已学习的技能gid
    
    @JSONField(name = "ac_ski_gid")
    public Integer activeSkillGid;
    
    @JSONField(name = "ac_ski_lv")
    public Integer activeSkillLv;

    @JSONField(name = "s_gid")
    public Integer skinGid;

}
