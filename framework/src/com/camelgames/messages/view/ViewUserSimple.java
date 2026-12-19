package com.camelgames.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ViewUserSimple extends MessageBase implements Serializable, Cloneable {

    private static final long serialVersionUID = 1L;

    @MessageField(name = "id")
    public Long id;

    @MessageField(name = "lvl")
    public Integer level;

    @MessageField(name = "ct_lvl")
    public Integer cityLevel;

    @MessageField(name = "nick")
    public String name;

    @MessageField(name = "power")
    public Integer power;

    @MessageField(name = "aid")
    public Long allianceId;

    @MessageField(name = "afn")
    public String allianceFullName;

    @MessageField(name = "asn")
    public String allianceShortName;

    @MessageField(name = "af")
    public String allianceFlag;

    @MessageField(name = "v_lv")
    public Integer vip;

    @MessageField(name = "icon")
    public Long icon;

    @MessageField(name = "cus_icon")
    public Long customIcon;

    @MessageField(name = "u_t")
    public Integer uploadTime;

    @MessageField(name = "a_r")
    public Integer allianceRank;

    @MessageField(name = "a_o")
    public Integer allianceOfficer;

    @MessageField(name = "last_o")
    public Integer lastOnlineTime;

    // 新增字段，主要为了RPCGetUserInfo
    @MessageField(name = "t_power")
    public Integer troopPower;

    @MessageField(name = "kill")
    public Long killed;

    @MessageField(name = "dead")
    public Integer dead;

    @MessageField(name = "lang")
    public Integer language;

    @MessageField(name = "channel")
    public String channel;
    
    @MessageField(name = "reg_channel")
    public String registerChannel;

    @MessageField(name = "b_c")
    public String bindChannel;

    @MessageField(name = "ch_uid")
    public String channelUId;

    @MessageField(name = "cou_c")
    public String countryCode;

    @MessageField(name = "s_c")
    public String subChannel;
    /**
     * 玩家坐标
     */
    @MessageField(name = "x")
    public Integer x;

    @MessageField(name = "y")
    public Integer y;

    /**
     * 坐标, 要删除
     */
    @MessageField(name = "ax")
    public Integer allianceX;

    @MessageField(name = "ay")
    public Integer allianceY;

    /**
     * 战力排行榜
     */
    @MessageField(name = "p_r")
    public Integer powerRank;

    // 战斗中用
    @MessageField(name = "asid")
    public Long armySourceId;

    /**
     * 积分排行榜
     */
    @MessageField(name = "score")
    public Integer rankScore;

    @MessageField(name = "crs")
    public Long commnRankScore; // 通用排行榜积分

    @MessageField(name = "cri")
    public Integer commonRankIndex; // 通用排行榜排名

    @MessageField(name = "cr_t_id")
    public Long commonRankTypeId; // 通用排行榜标志

    @MessageField(name = "cr_type")
    public Integer commonRankType; // 通用排行榜类型

    @MessageField(name = "server_id")
    public Integer serverId; //

    @MessageField(name = "cn_server_id", comments = "为空表示非CN服,其余表示CN服的编号")
    public Integer cnServerId; //

    @MessageField(name = "ba_tech")
    public List<Integer> battleTechs;// 战报使用，战斗相关科技效果

    @MessageField(name = "ba_h_tech")
    public List<Integer> battleHiddenTechs;//战斗使用的隐藏科技，用于内部调整，不向玩家展示

    @MessageField(name = "tow_sps")
    public List<Integer> towerSpells;// 战报使用，防御塔的情况

    @MessageField(name = "sig")
    public String signature;

    @MessageField(name = "kmgs")
    public Integer kingdomMemberGidSimple;
    
    @MessageField(name = "khgs", comments = "总统助手GID")
    public Integer kingdomHelperGidSimple;

    @MessageField(name = "kgp")
    public Integer kingdomGiftPackage; // 获得的国王礼包

    @MessageField(name = "kgpt")
    public Integer kingdomGiftPackageTime;// 获得国王礼包的时间
    
    @MessageField(name = "hekper")
    public Boolean kingdomHelper;//是否是总统秘书操作
    
    @MessageField(name = "vccgs")
    public Integer viceCityChiefGidSimple;
    
    @MessageField(name = "vcgp")
    public Integer viceCityGiftPackage; // 获得的市长礼包

    @MessageField(name = "vcgpt")
    public Integer viceCityGiftPackageTime;// 获得市长礼包的时间

    @MessageField(name = "au_k")
    public String authKey;

    @MessageField(name = "ip")
    public String ip;

    @MessageField(name = "m_l")
    public Integer militaryLevel;

    @MessageField(name = "m_xp")
    public Integer militaryXp;

    @MessageField(name = "v")
    public Boolean activeVip;

    @MessageField(name = "ce")
    public Integer chatEffect;

    @MessageField(name = "te")
    public Integer titleEffect;

    @MessageField(name = "ftcs")
    public Integer flyToCrossServer; // 2:防守方玩家飞来飞去 1:已经飞到了跨服盟战的防守方服务器 0:未飞过去

    @MessageField(name = "ckwfm")
    public Integer crossKingdomWarFreeMove; // 1:跨服王战免费飞城 0:付费飞城

    @MessageField(name = "ckwcj")
    public Integer crossKingdomWarCanJoin; // 1:可以加入跨服王战 0:不可以加入跨服王战

    @MessageField(name = "ba_pet")
    public List<Integer> battlePet;// 战报使用，gid,actSkill,level

    @MessageField(name = "ftss")
    public Integer flyToSTWarServer; // 1:已经飞到了对方服务器 0:未飞过去

    @MessageField(name = "ftscs", comments = "跨服激战 0:未飞过去  >0:飞到对手服务器")
    public Integer flyToSuperCarnivalWarServer; // 1:已经飞到了对方服务器 0:未飞过去

    @MessageField(name = "jlw")
    public Integer joinLegendWar;

    @MessageField(name = "idcs")
    public Integer idCardCheckStatus;

    @MessageField(name = "i_b")
    public Integer iconBox = 0;

    @MessageField(name = "ba_ws")
    public List<Integer> battleWarriorMagicSkills;// 战斗引擎使用

    @MessageField(name = "bchs")
    public List<ViewBindChannel> bindChannels;
    
    @MessageField(name = "a_s_p_g")
    public Integer anonymousSendPackageGift;//匿名发送礼包

    @MessageField(name = "b_r_cs")
    public String bindRewardChannels;//绑定发过奖的channel

    @MessageField(name = "mss")
    public Integer mergeSvrStatus; // 1:处于合服状态

    @MessageField(name = "jew")
    public Integer joinExpeditionWar;

    @MessageField(name = "trr", comments = "组队竞赛中的角色,1=队长, 0=队员,")
    public Integer teamRacingRole;

    @MessageField(name = "trm", comments = "组队竞赛中的mvp角色,1=是, 0/没有=不是,")
    public Integer teamRacingMvp;

    @MessageField(name = "trml", comments = "组队竞赛中的车辆等级")
    public Integer teamRacingMotorLevel;

    @MessageField(name = "trmc", comments = "组队竞赛中的车辆品质")
    public Integer teamRacingMotorColor;

    @MessageField(name = "trms", comments = "组队竞赛中的用户的最高分")
    public Long teamRacingMotorMaxScore;

    @MessageField(name = "trror", comments = "用户当前选择车辆的油量rate")
    public Float teamRacingRoleOilRate;

    @MessageField(name = "trrsr", comments = "用户当前选择车辆的速度rate")
    public Float teamRacingRoleSpeedRate;

    @MessageField(name = "titan_b_i")
    public List<Integer> titanBattleInfo;

    @MessageField(name = "titan_s_i")
    public List<Integer> titanSkinInfo;

    @MessageField(name = "arm_s_b_i")
    public List<Integer> armamentSkillBattleInfo;

    @MessageField(name = "tt_pe_r", comments = "泰坦Pve调整参数，只在部分战斗中生效")
    public Double titanPveRatio = null;

    @MessageField(name = "fi_pe_r", comments = "战机Pve调整参数，只在部分战斗中生效")
    public Double fighterPveRatio = null;
    
    @MessageField(name = "uc_te", comments = "铀矿月卡是否生效")
    public Boolean uraniumCardTakeEffect;
    
    @MessageField(name = "gvg_s")
    public List<Integer> battlePvpItemBuffs;// 战斗引擎使用
    
    @MessageField(name = "tk_i_b")
    public List<Integer> battlePvpTkItemBuffs;// 战斗引擎使用
    
    @MessageField(name = "tk_a_adj")
    public List<Integer> battlePvpTkAlliAdjust;// 战斗引擎使用 三国争霸暗改数值
    
    @MessageField(name = "t_b_r")
    public Double titanBattleReduce;// 泰坦战斗衰减 战斗引擎使用

    @MessageField(name = "f_b_r")
    public Double fighterBattleReduce;// 战机战斗衰减 战斗引擎使用

    @MessageField(name = "f_b_p_r")
    public Double titanBattlePopReduce;// 兵力人口数战斗衰减 战斗引擎使用
    
    @MessageField(name = "bvui", comments = "")
    public List<Integer> battleValleyUseItem; // 勇者峡谷邮件专用
    
    @MessageField(name = "btkui", comments = "")
    public List<Integer> battleTkUseItem; // 三国争霸邮件专用
    
    @MessageField(name = "inherit_count")
    public Integer inheritCount;//传承之力次数
    
    @MessageField(name = "focus_count")
    public Integer focusCount;//集群攻击次数
    
    @MessageField(name = "d_b_g")
    public List<Integer> diceBuffGids;//幸运骰子buff
    
    @MessageField(name = "s_i_c")
    public Integer stormItemCount;//能量风暴道具使用次数
    
    @MessageField(name = "s_n_bfs")
    public List<Integer> survivalNodeBuffs;//地格争夺格子上的buff
    
    @MessageField(name = "sw_items")
    public List<Integer> survivalItems;//地格争夺行军携带道具
    
    @MessageField(name = "sw_sp_eff")
    public List<Integer> survivalSpecialEffect;//地格争夺特殊效果目前是自己领地增加伤害
    
    @Deprecated
    @MessageField(name = "cur_popu", comments = "玩家月度声望")
    public Integer curPopularity;
    @Deprecated
    @MessageField(name = "max_popu", comments = "玩家年度声望")
    public Integer maxPopularity;

    @MessageField(name = "s_popu", comments = "玩家赛季声望")
    public Integer seasonPopularity;

    @MessageField(name = "a_popu", comments = "玩家年度声望")
    public Integer annualPopularity;
    
    @MessageField(name = "popu_cd", comments = "声望cd")
    public Integer popularityCd;

    @MessageField(name = "jrw")
    public Integer joinRoyalWar;
    
    @MessageField(name = "jsw")
    public Integer joinSurvivalWar;
    
    @MessageField(name = "sw_alli_nid",comments = "地格争夺联盟主殿位置")
    public Long survivalAlliNodeId;
    
    @MessageField(name = "sw_n_id",comments = "地格争夺地格位置,邮件中显示人或怪的位置用")
    public Long survivalNodeId;

    @MessageField(name = "fighter_b_i")
    public List<Integer> fighterBattleInfo;

    @MessageField(name = "fighter_a_l")
    public Integer fighterAdvanceLevel;

    @MessageField(name = "fighter_s_g")
    public Integer fighterSkinGid;

    @MessageField(name = "f_id")
    public Long fighterId;
    
    @MessageField(name = "royal_it",comments = "吃鸡道具")
    public List<Integer> royalItems;
    
    @MessageField(name = "sw_terr_s", comments = "地格争夺战联盟积分")
    public List<Long> swTerrScore;
    
    @MessageField(name = "ew_items")
    public List<Integer> expeditionItems;//远征行军携带道具
    
    @MessageField(name = "ew_b_bfs")
    public List<Integer> expeditionBattleBuffs;//远征战斗buff

    @MessageField(name = "alli_c_j", comments = "联盟贡献榜中是否参与")
    public Boolean isJoinAllianceContribute;

    @MessageField(name = "is_p", comments = "是否为至高无上(Paramount)官职")
    public Boolean isParamount;

    public ViewUserSimple getCopyForBattleEngine() { //Java版本战斗引擎使用的copy
        try {
            ViewUserSimple copy = (ViewUserSimple) super.clone();
            if (this.battleTechs != null) {
                copy.battleTechs = new ArrayList<>(this.battleTechs);
            }
            if (this.battleHiddenTechs != null) {
                copy.battleHiddenTechs = new ArrayList<>(this.battleHiddenTechs);
            }
            if (this.titanBattleInfo != null) {
                copy.titanBattleInfo = new ArrayList<>(this.titanBattleInfo);
            }
            if (this.fighterBattleInfo != null) {
                copy.fighterBattleInfo = new ArrayList<>(this.fighterBattleInfo);
            }
            return copy;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
