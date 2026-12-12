package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewAllianceBossState extends MessageBase {
    @MessageField(name = "state")
    public Integer state;

    @MessageField(name = "a_score")
    public Integer allianceScore;

    @MessageField(name = "a_rank")
    public Integer allianceRank;

    @MessageField(name = "b_b_x")
    public Integer bossBuildingX;

    @MessageField(name = "b_b_y")
    public Integer bossBuildingY;

    @MessageField(name = "l_b_c")
    public Integer liveBossCount;

    @MessageField(name = "c_b_l")
    public Integer currentLevel;

    @MessageField(name = "c_b_w")
    public Integer curretWave;

    @MessageField(name = "n_w_t")
    public Integer nextWaveTime;

    @MessageField(name = "n_b_c")
    public Integer nextCount; // 从0开始

    @MessageField(name = "n_b_l")
    public Integer nextWaveLevel; // 从0开始

    @MessageField(name = "n_b_w")
    public Integer nextWaveIndex; // 从0开始

    @MessageField(name = "flag")
    public List<ViewAllianceBossFlag> flags;

    @MessageField(name = "au_rank")
    public Integer uRank;

    @MessageField(name = "au_score")
    public Integer uScore;
    
    @MessageField(name = "m_ranks")
    public List<ViewUserSimple> memberRanks;

    @MessageField(name = "w10", comments = "打到第N波")
    public Integer wave10;

    @MessageField(name = "cnwt")
    public Long clickNextWaveTimer;
    
    @MessageField(name = "a_t", comments = "boss的科技加成，如果为空或者长度为0就是没有，格式是gid,value, gid,value....")
    public List<Integer> addTech;

}
