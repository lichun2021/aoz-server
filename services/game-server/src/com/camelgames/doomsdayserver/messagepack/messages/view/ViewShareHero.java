package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewShareHero extends MessageBase {
    @MessageField(name = "gid", comments = "英雄的gid")
    public int heroGid;
    
    @MessageField(name = "st", comments = "英雄的星级")
    public int star;
    
    @MessageField(name = "s_stage", comments = "英雄的星阶")
    public int stage;
    
    @MessageField(name = "lv", comments = "英雄的等级")
    public int level;
    
    @MessageField(name = "ac_skill", comments = "英雄的主动技能")
    public ViewHeroActiveSkill activeSkill;
   
    @MessageField(name = "skills", comments = "英雄的合成技能, 格式是gid,level,xp;gid,level,xp...")
    public List<Integer> skills;
    
    @MessageField(name = "sa", comments = "英雄的超凡属性")
    public List<ViewSuperAttribute> superAttributes;

    @MessageField(name = "s_gid", comments = "副官皮肤gid")
    public Integer wearSkinGid;

    @MessageField(name = "s_g_r", comments = "副官皮肤rank")
    public Integer wearSkinGidRank;

    @MessageField(name = "h_s", comments = "所有副官皮肤数据，客户端计算战力用")
    public List<ViewHeroSkin> heroSkins;
}
