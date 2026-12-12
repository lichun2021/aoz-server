package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewShareTitanSkin extends MessageBase implements ArrayView {
    @MessageField(name = "n", comments = "泰坦名字")
    public String name;
    @MessageField(name = "gid", comments = "泰坦gid")
    public int gid; 
    @MessageField(name = "type", comments = "泰坦type")
    public int type; 
    @MessageField(name = "xp", comments = "泰坦当前经验值")
    public int xp;
    @MessageField(name = "al", comments = "泰坦进阶等级")
    public int advanceLevel;
    @MessageField(name = "as", comments = "泰坦进阶阶数")
    public int advanceStage;
    @MessageField(name = "power", comments = "泰坦战力")
    public int power;
    @MessageField(name = "skills", comments = "泰坦技能")
    public List<Integer> skills = Lists.newArrayList();//gid,lv,active
    @MessageField(name = "we_sk", comments = "泰坦皮肤gid")
    public int skinGid;
    @MessageField(name = "we_sk_lv", comments = "泰坦皮肤level")
    public int skinLevel;
    @MessageField(name = "equip_gid", comments = "大于0表示分享单件装备")
    public int equipGid;
    @MessageField(name = "equips_list", comments = "泰坦装备")
    public List<Integer> equipsList = Lists.newArrayList();
    @MessageField(name = "equip_parts_list", comments = "泰坦装备组件")
    public List<Integer> equipPartsList = Lists.newArrayList();
    @MessageField(name = "equip_skill_list", comments = "泰坦装备技能")
    public List<Integer> equipSkillList = Lists.newArrayList();
    @MessageField(name = "skin_t_s", comments = "皮肤总星数")
    public int skinTotalStar;
    @MessageField(name = "effects", comments = "属性")
    public List<Integer> effects = Lists.newArrayList();
    @Override
    public Object getUniqueKey() {
        return gid;
    }
}
