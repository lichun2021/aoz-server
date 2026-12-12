package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewMailSpyActive extends MessageBase {

    /**
     * 侦查玩家时: ViewUserSimple 侦查资源采集点: ViewMailBattleLocation, ViewUserSimple
     * 侦查联盟建筑 : ViewMailBattleLocation, ViewAlliance
     */
    @MessageField(name = "tar")
    public ViewUserSimple target;

    @MessageField(name = "loc")
    public ViewMailBattleLocation resourceLoc; // 侦查的目标类型

    @MessageField(name = "alan")
    public ViewAlliance alliance;

    @MessageField(name = "tres_i")
    public List<Integer> totalResInterval;// 2.对方城市资源的大致数量, 不包含未收取量

    @MessageField(name = "wm")
    public Integer wallMax; // 3.城防耐久度最高值

    @MessageField(name = "wc")
    public Integer wallCur;// 3.城防耐久度当前值

    @MessageField(name = "tres")
    public List<Long> totalRes;// 5.对方城市资源总存量，不包含未收取量

    @MessageField(name = "ures")
    public List<Long> unchargeRes;// 5.对方城市资源未收取量

    @MessageField(name = "dss_c")
    public Integer soliderCount;// 7.对方城内自己防守部队大致数量

    @MessageField(name = "dss_i")
    public List<Integer> soliderInterval; // 8.对方城内自己防守部队兵种类型和大致数量

    @MessageField(name = "tro_c")
    public Integer troopCount; // 9.对方城内援军的大致数量

    @MessageField(name = "tro_n")
    public Integer troopTotalNum; // 对方城内援军的详细数量

    // 12.侦察到对方援军的领主名称和等级
    // 19.对方城内援军兵种及数量
    // 25.对方城内援军兵种和准确数量
    @MessageField(name = "tro_u")
    public List<ViewMailReinforceUser> troopUser;

    @MessageField(name = "wds_i")
    public List<Integer> defenceInterval; // 13.对方城墙城防傀儡模糊数量

    @MessageField(name = "dss")
    public List<Integer> solider;// 15.对方城内自己防守部队兵种和具体数量

    @MessageField(name = "wds")
    public List<Integer> defence; // 22.对方城墙城防傀儡具体数量

    @MessageField(name = "techs")
    public List<Integer> techs;// 28.学院科技

    @MessageField(name = "sasl")
    public int activeSpyLvl; // 侦察者侦查塔等级

    @MessageField(name = "u_techs")
    public List<Integer> userTechs;// 30.玩家科技
    
    @MessageField(name = "zombie_techs")
    public List<Integer> zombie_techs;// 31.丧失科技

    @MessageField(name = "u_equips")
    public List<Integer> userEquips; // 25.玩家装备

    @MessageField(name = "ss")
    public boolean spySuccess; // 侦查的状态

    @MessageField(name = "fr")
    public Integer failedReason; // 侦查失败原因

    @MessageField(name = "anid")
    public Integer alliBattleNodeId;

    @MessageField(name = "pn")
    public String petName;

    @MessageField(name = "p")
    public List<Integer> pet;

    @MessageField(name = "ps")
    public List<Integer> petSkills;

    @MessageField(name = "bb")
    public List<Integer> badgeBuffs;
    
    @MessageField(name = "heros")
    public List<ViewHero> heros;
    
    @MessageField(name = "equips_d")
    public List<ViewEquip> equipsWithDiamond;
    
    @MessageField(name = "mat")
    public List<Integer> matrix;
    
    @MessageField(name = "de_to_tech")
    public List<Integer> defenceTowerTech;
    
    @MessageField(name = "to_techs")
    public List<Integer> totalTechs;
    
    @MessageField(name = "titans")
    public List<ViewTitan> titans;

    @MessageField(name = "fighters")
    public List<ViewFighter> fighters;

}
