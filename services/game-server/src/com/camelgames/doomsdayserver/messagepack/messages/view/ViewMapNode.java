package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageAlias;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

import java.util.List;

@MessageAlias(name = "MapNodeData")
public class ViewMapNode extends MessageBase {
    @MessageField(name = "id")
    public long id;
    @MessageField(name = "x")
    public Integer x;
    @MessageField(name = "y")
    public Integer y;
    
    @MessageField(name = "ak", comments = "nil:客户端用x,y; 非nil:客户端用ak")
    public Integer ak;

    @MessageField(name = "ty")
    public Integer type;

    @MessageField(name = "lv")
    public int level;
    @MessageField(name = "ib")
    public Boolean inBattle;
    @MessageField(name = "bid")
    public Long battleId;
    @MessageField(name = "ct")
    public ViewMapCity city; // required when type is city
    @MessageField(name = "d_t")
    public List<ViewMapDefenceTroop> defenceTroops;
    @MessageField(name = "wa_t")
    public List<ViewUserSimple> waitingAttackUsers;
    @MessageField(name = "rec")
    public Boolean recovering;
    @MessageField(name = "s")
    public Boolean shield;
    @MessageField(name = "f")
    public Boolean fog;
    @MessageField(name = "bu")
    public Boolean burning;
    @MessageField(name = "af")
    public String allianceFlag;
    @MessageField(name = "hpp")
    public Integer hpPercent;
    @MessageField(name = "act")
    public Integer actived;
    @MessageField(name = "wd")
    public ViewAlliance worshipData; // 联盟雕像数据
    @MessageField(name = "blt")
    public Integer buildLeftTime;
    @MessageField(name = "cap")
    public Integer canAllianceTeleport;

    @MessageField(name = "in_boss")
    // 是否进行联盟boss
    public Boolean inAllianceBoss;

    @MessageField(name = "a_b_info")
    // 当boss站在节点的时候,boss详情,否则表示boss不在节点上
    public ViewAllianceNPC bossInfo;

    @MessageField(name = "apgs")
    public Integer alliPortalGateStatus;// 0:传送门尚未建造 1:传送门正在建造 2:表示传送们建造完成

    @MessageField(name = "t_hp")
    public Long totalHp;

    @MessageField(name = "l_hp")
    public Integer leftHp; // 活动野怪剩余血量

    @MessageField(name = "b_users")
    public List<Long> battleUsers;

    @MessageField(name = "h_k")
    public Boolean hasKing;

    @MessageField(name = "in_ab")
    public Boolean inAlliBattle;

    @MessageField(name = "ce")
    public Integer cityEffect;

    @MessageField(name = "cde")
    public Integer cityDecorationEffect;

    @MessageField(name = "te")
    public Integer titleEffect;
    
    @MessageField(name = "et")
    public Integer expireTime;
    
    @MessageField(name = "es")
    public Integer effectSkin;
    
    @MessageField(name = "es_et")
    public Integer effectSkinExpireTime;

    @MessageField(name = "baid")
    public Long belongAllianceId; // 藏宝图属于哪个联盟ID

    @MessageField(name = "ec")
    public Integer enemyMarchingCount;

    @MessageField(name = "fc")
    public Integer friendMarchingCount;

    @MessageField(name = "a_c")
    public Integer attackMarchingCount;

    @MessageField(name = "d_c")
    public Integer defenceMarchingCount;
    
    @MessageField(name = "h_c_b")
    public List<ViewCityBuff> heroCityBuffs;
    
    @MessageField(name = "royal_c_b")
    public List<ViewCityBuff> royalCityBuffs;//吃鸡活动道具buff 核弹 黑客攻击 显示在城市下方
    
    @MessageField(name = "r_nucl_c",comments = "吃鸡活动中被核打击次数")
    public Integer royalNuclearCount;
    
    
    @MessageField(name = "t_b")
    public ViewEWBuff towerBuffs;
    
    @MessageField(name = "f_k_r")
    public List<Reward> firstKillReward;
    
    @MessageField(name = "f_ib", comments = "联盟旗帜框color,iconbox")
    public String flagIconBox;
    
    @MessageField(name = "f_ib_et", comments = "联盟旗帜框剩余时间")
    public Integer flagIconBoxExpireTime;

    @MessageField(name = "rw_r")
    public Integer royalRank;
    
    @MessageField(name = "score", comments = "积分，暂时只有激战争夺殿使用")
    public Integer score;

    @MessageField(name = "a_r")
    public Integer allianceRelation;
    @MessageField(name = "isa")
    public Boolean isSelfAlliance;
}
