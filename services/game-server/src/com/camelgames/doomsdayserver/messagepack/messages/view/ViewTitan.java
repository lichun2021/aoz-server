package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewTitan extends MessageBase implements ArrayView{
    @MessageField(name = "n")
    public String name;
    @MessageField(name = "gid")
    public int gid; 
    @MessageField(name = "type")
    public int type; 
    @MessageField(name = "s")
    public int status;
    @MessageField(name = "xp")
    public int xp;
    @MessageField(name = "al")
    public int advanceLevel;
    @MessageField(name = "as")
    public int advanceStage;
    @MessageField(name = "tl")
    public Integer timeLeft;
    @MessageField(name = "sta")
    public int stamina;      
    @MessageField(name = "idle")
    public boolean idle;
    @MessageField(name = "a_skills")
    public List<ViewTitanSkill> activeSkills = Lists.newArrayList();
    
    @MessageField(name = "p_skills")
    public List<ViewTitanSkill> passiveSkills = Lists.newArrayList();
    
    @MessageField(name = "t_skins")
    public List<ViewTitanSkin> titanSkins = Lists.newArrayList();
    
    @MessageField(name = "t_equips")
    public List<ViewTitanEquip> titanEquips = Lists.newArrayList();
    
    @MessageField(name = "equ_parts")
    public List<ViewTitanEquipPart> equipParts = Lists.newArrayList();
    
    @MessageField(name = "equ_skills")
    public List<ViewTitanEquipSkill> equipSkills = Lists.newArrayList();
    
    @MessageField(name = "we_sk")
    public int wearSkin;
    
    @MessageField(name = "g_b_ts_c")
    public int goldBuyStaminaCount;
    
    @MessageField(name = "power")
    public int power;
    
    @MessageField(name = "ta_p")
    public ViewTitanActivePayment titanActivePayment;
    
	@Override
	public Object getUniqueKey() {
		return type;
	}  
}
