package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.GameEnums.AllianceRequestStatus;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

import java.util.List;

public class ViewAlliance extends MessageBase {
    @MessageField(name = "id")
    public long id;
    @MessageField(name = "s_name")
    public String shortName;
    @MessageField(name = "name")
    public String name;
    @MessageField(name = "c_i")
    public ViewUserSimple chiefInfo;
    @MessageField(name = "power")
    public Long power;
    @MessageField(name = "m_c")
    public Integer memberCount;
    @MessageField(name = "lang")
    public Integer language;
    @MessageField(name = "r_s")
    public AllianceRequestStatus requestStatus;
    @MessageField(name = "announce")
    public String announcement;
    @MessageField(name = "terri")
    public Integer territory;
    @MessageField(name = "rank")
    public Integer rank;
    @MessageField(name = "veri")
    public Boolean needVerify;
    @MessageField(name = "flag")
    public String flag;
    @MessageField(name = "mmc")
    public Integer maxMemberCount;
    @MessageField(name = "crs")
    public Long commnRankScore; // 通用排行榜积分
    @MessageField(name = "cri")
    public Integer commonRankIndex; // 通用排行榜排名
    @MessageField(name = "crt")
    public Integer commonRankType; // 通用排行榜类型
    @MessageField(name = "tow")
    public Integer totalWorship; // 累积膜拜次数
    @MessageField(name = "tdw")
    public Integer todayWorship; // 今日膜拜次数
    @MessageField(name = "server_id")
    public Integer serverId;
    @MessageField(name = "sname")
    public Integer serverName;
    @MessageField(name = "w_r")
    public Integer crossWarRank;
    @MessageField(name = "w_s")
    public Integer crossWarScore;
    @MessageField(name = "w_t")
    public Integer crossWarTime;
    @MessageField(name = "a_r_d")
    public Integer alliRaidDuration;
    @MessageField(name = "mcl")
    public Integer minCityLevel;
    @MessageField(name = "mp")
    public Long minPower;

    @MessageField(name = "btm")
    public Integer betTotalMojo; // 堡垒争霸赛总下注Mojo
    @MessageField(name = "bm")
    public Integer betMojo; // 堡垒争霸赛自己下注Mojo
    
    @MessageField(name = "m_c_l")
    public Integer mainCityLevel;//联盟主殿等级

    @MessageField(name = "db_i")
    public Integer dailyBossIndex;//日常boss当前的索引

    @MessageField(name = "db_kc")
    public Integer dailyBossKillCount;//日常boss当前编号击杀次数

    @MessageField(name = "db_hp")
    public Double dailyBossHpPercent;//日常boss血量百分比

    @MessageField(name = "gpr")
    public Integer globalPeakRank; // 全球巅峰排行榜排名
    @MessageField(name = "gcr")
    public Integer globalChallengerRank; // 全球段位划分

    @MessageField(name = "adc", comments = "巨兽联盟伤害排行积分")
    public Long allianceDailyBigBossDamageScore;
    
    @MessageField(name = "ave")
    public Integer allivsEliminate; // 1:被淘汰 0:未被淘汰
    
    @MessageField(name = "hnr")
    public Integer honorBuildingGid; // 联盟荣誉建筑
    
    @MessageField(name = "a_s_popu", comments = "联盟赛季声望")
    public Integer alliSeasonPopularity;
    @MessageField(name = "a_a_popu", comments = "联盟年度声望")
    public Integer alliAnnualPopularity;
    @MessageField(name = "a_indi_s_popu", comments = "联盟专属赛季声望")
    public Integer alliIndiSeasonPopularity;
    @MessageField(name = "a_indi_a_popu", comments = "联盟专属年度声望")
    public Integer alliIndiAnnualPopularity;
    @MessageField(name = "a_popu_r_stage", comments = "联盟声望已经领取的奖励档位")
    public Integer alliPopularityRewardStage;
    @MessageField(name = "f_ib", comments = "联盟旗帜框color,iconbox")
    public String flagIconBox;
    @MessageField(name = "f_bi_gid", comments = "当前生效的联盟声望buffgid")
    public Integer flagBuffIconGid;
    @MessageField(name = "f_ib_e_t", comments = "旗帜光影的过期时间")
    public List<Integer> flagIconBoxExpireTime;
    @MessageField(name = "sw_ladder_xp", comments = "地格争夺战的段位分")
    public Integer swLadderXp;
    
    public Long commonRankScore2;
    
    public ViewAlliance copySimple() {
        ViewAlliance view = new ViewAlliance();
        view.id = this.id;
        view.name = this.name;
        view.shortName = this.shortName;
        view.serverId = this.serverId;


        if (this.power != null) {
            view.power = this.power;
        }

        if (this.flag != null) {
            view.flag = this.flag;
        }
        if (this.maxMemberCount != null) {
            view.maxMemberCount = this.maxMemberCount;
        }

        if (this.minCityLevel != null) {
            view.minCityLevel = this.minCityLevel;
        }
        if (this.minPower != null) {
            view.minPower = this.minPower;
        }
        return view;
    }
}