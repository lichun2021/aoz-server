package com.camelgames.doomsdayserver.bean;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.camelgames.doomsdayserver.service.TitanService;
import com.google.common.collect.Lists;

/**
 * 分享泰坦的信息
 * 
 * 
 * @author liming
 * @date   2022-03-22 18:54
 */
public class TitanShareInfo {
    
    private Titan titan;
    private TitanSkin titanSkin;
    // 大于0表示分享单件泰坦装备  让客户端知道当前分享的gid
    private int equipGid;
    
    private int skinTotalStar;
    
	public Titan getTitan() {
        return titan;
    }

    public TitanSkin getTitanSkin() {
        if (titan == null) {
            return null;
        }
        if (titanSkin != null) {
            return titanSkin;
        }
        setTitanSkin(titan.getWearSkin());
        return titanSkin;
    }

    public void setTitanSkin(TitanSkin titanSkin) {
        this.titanSkin = titanSkin;
    }

    public void setTitanSkin(int skinGid) {
        this.titanSkin = TitanService.instance.getTitanSkinsByGid(userId(), skinGid);
    }

    public int getEquipGid() {
        return equipGid;
    }

    public void setEquipGid(int equipGid) {
        this.equipGid = equipGid;
    }

    private long userId() {
        return titan.getUserId();
    }
    
    private int titanType() {
        return titan.getType();
    }
    
    public int titanPower() {
        return TitanService.instance.getTitanPower(titan);
    }
    
    public int getSkinTotalStar() {
		return skinTotalStar;
	}

	public void setSkinTotalStar(int skinTotalStar) {
		this.skinTotalStar = skinTotalStar;
	}
    
    /**
     * 单个Titan的信息
     * 
     * @param titan
     */
    public TitanShareInfo(Titan titan) {
        this.titan = titan;
    }
    
    /**
     * Titan技能
     * 
     * @return 格式: [技能Gid,技能Lv,技能状态,技能Gid,技能Lv,技能状态...]
     */
    public List<Integer> shareTitanSkillsList() {
        List<TitanSkill> skills = TitanService.instance.queryTitanSkills(userId());
        List<Integer> skillView = Lists.newArrayList();
        for(TitanSkill skill : skills) {
            if(skill.getTitanType() == titanType()) {
                skillView.add(skill.getGid());
                skillView.add(skill.getLevel());
                skillView.add(skill.getStatus());
            }
        }
        return skillView;
    }
    
    /**
     * Titan装备
     * 
     * @return 格式: [装备Gid,装备Gid,装备Gid...]
     */
    public List<Integer> shareTitanEquipsList() {
        List<TitanEquip> equipsList = TitanService.instance.getEquipsByType(userId(), titanType());
        List<Integer> equipGidList = Lists.newArrayList();
        for (TitanEquip equip : equipsList) {
            equipGidList.add(equip.getGid());
        }
        return equipGidList;
    }
    
    /**
     * Titan装备对应的组件
     * 
     * @return 格式: [装备Gid,组件Gid,组件Lv,装备Gid,组件Gid,组件Lv...]
     */
    public List<Integer> shareTitanEquipPartsList() {
        List<TitanEquipPart> equipPartList = TitanService.instance.getEquipPartsByTitanType(userId(), titanType());
        List<Integer> equipPartGidList = Lists.newArrayList();
        for(TitanEquipPart part : equipPartList) {
            equipPartGidList.addAll(Arrays.asList(part.getEquipGid(), part.getGid(), part.getLevel()));
        }
        return equipPartGidList;
    }
    
    /**
     * Titan装备对应的技能
     * 
     * @return 格式: [装备Gid,技能Gid,技能Lv,装备Gid,技能Gid,技能Lv...]
     */
    public List<Integer> shareTitanEquipSkillList() {
        List<TitanEquipSkill> equipSkillList= TitanService.instance.getEquipSkillsByTitanType(userId(), titanType());
        ArrayList<Integer> equipSkillIdList = Lists.newArrayList();
        for (TitanEquipSkill skill : equipSkillList) {
            equipSkillIdList.addAll(Arrays.asList(skill.getEquipGid(), skill.getGid(), skill.getLevel()));
        }
        return equipSkillIdList;
    }
    
    public List<Integer> titanEffects(){
    	return TitanService.instance.getOneTitanEffects(userId(), titanType());
    }
}