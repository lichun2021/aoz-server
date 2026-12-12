package com.camelgames.doomsdayserver.royalwar.view;

import com.camelgames.doomsdayserver.messagepack.messages.view.*;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

import java.util.List;

public class ViewRWEnterData extends MessageBase {
    @MessageField(name = "warId", client = false)
    public Long warId;

    @MessageField(name = "userId", client = false)
    public Long userId;

    @MessageField(name = "soldiers", client = false)
    public List<Integer> soldiers = Lists.newArrayList();

    @MessageField(name = "puttets", client = false)
    public List<Integer> puppets = Lists.newArrayList();

    @MessageField(name = "pn", client = false)
    public String petName = "";

    @MessageField(name = "pgid", client = false)
    public int petGid;

    @MessageField(name = "pal", client = false)
    public int petAdvanceLevel;

    @MessageField(name = "ps", client = false)
    public List<Integer> petSkill = Lists.newArrayList();

    @MessageField(name = "s", client = false)
    public Long shield;

    @MessageField(name = "f", client = false)
    public Long fog;

    @MessageField(name = "hp", client = false)
    public int maxHp;

    @MessageField(name = "b", client = false)
    public List<Integer> battleEffects = Lists.newArrayList();

    @MessageField(name = "cl", client = false)
    public Integer cityLevel;

    @MessageField(name = "tl", client = false)
    public Integer towerLevel;

    @MessageField(name = "mrf", client = false)
    public Integer maxReinforce;

    @MessageField(name = "mrt", client = false)
    public Integer maxRallyTroop;

    @MessageField(name = "mrs", client = false)
    public Integer maxRallySolider;

    @MessageField(name = "t_a", client = false)
    public List<Integer> academyTechs;

    @MessageField(name = "t_u", client = false)
    public List<Integer> userTechs;

    @MessageField(name = "t_e", client = false)
    public List<Integer> equipTechs;

    @MessageField(name = "t_b", client = false)
    public List<Integer> badgeTechs;

    @MessageField(name = "f_j", client = false)
    public Boolean firstJoin;

    @MessageField(name = "m", client = false)
    public List<Integer> magics;

    @MessageField(name = "ce", client = false)
    public Integer cityEffect;

    @MessageField(name = "cde", client = false)
    public Integer cityDecorationEffect;

    @MessageField(name = "c_title", client = false)
    public Integer cityTitle;

    @MessageField(name = "c_box", client = false)
    public Integer chatBox;

    @MessageField(name = "me", client = false)
    public Integer marchEffect;

    @MessageField(name = "t_effs", client = false)
    public Integer titleEffect;

    @MessageField(name = "va", client = false)
    public ViewLegendAlliInfo viewAlli;

    @MessageField(name = "vu", client = false)
    public ViewLegendUserInfo viewUser;

    @MessageField(name = "arti", client = false)
    public List<Integer> artifacts;

    @MessageField(name = "eet", client = false)
    public List<Integer> excellentEquips; // 30.装备科技

    @MessageField(name = "statues", client = false)
    public String statues;

    @MessageField(name = "pn2", client = false)
    public String petName2 = "";

    @MessageField(name = "pgid2", client = false)
    public int petGid2;

    @MessageField(name = "pal2", client = false)
    public int petAdvanceLevel2;

    @MessageField(name = "ps2", client = false)
    public List<Integer> petSkill2 = Lists.newArrayList();

    @MessageField(name = "heros", client = false)
    public String heros;//玩家的英雄

    @MessageField(name = "equips", client = false)
    public String equips;//玩家的装备（带外设的）

    @MessageField(name = "titans",client = false)
    public List<ViewTitan> titans;

    @MessageField(name = "spytitans",client = false)
    public String spyTitans;

    @MessageField(name = "mat", client = false)
    public List<Integer> matrix;

    @MessageField(name = "arm_b_i")
    public List<Integer> armamentBattleInfo;

    @MessageField(name = "spyFighters", client = false)
    public String spyFighters;

    @MessageField(name = "fighters", client = false)
    public List<ViewFighter> fighters;

    @MessageField(name = "fighter_skins", client = false)
    public List<ViewFighterSkin> fighterSkins;

    @MessageField(name = "fighterSkills", client = false)
    public List<ViewFighterSkill> fighterSkills;
}
