package com.camelgames.doomsdayserver.messagepack.messages.activity;

import com.camelgames.doomsdayserver.messagepack.messages.view.ArrayView;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWPopBet;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWServerSimple;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

//活动展览板
public class ActivityExhibitionItem extends MessageBase implements ArrayView, Cloneable {
    // 特殊活动id
    // 领地boss活动的活动id为0
    // 全球争霸备战活动的活动id为-1
    @MessageField(name = "id")
    public long id; // 活动ID

    @MessageField(name = "t")
    public int type; // 活动类型

    @MessageField(name = "st")
    public long startTime; // 开始时间

    @MessageField(name = "et")
    public long endTime;// 结束时间

    @MessageField(name = "r")
    public Boolean recommend; //是否勾选了推荐

    @MessageField(name = "bg")
    public String background; // 背景图

    @MessageField(name = "i")
    public String icon; // 活动图标

    @MessageField(name = "show_i")
    public Integer showIcon;
    
    @MessageField(name = "banner")
    public String banner; 

    @MessageField(name = "title")
    public String title;

    @MessageField(name = "desc")
    public String desc;

    @MessageField(name = "tt1")
    public String text1;

    @MessageField(name = "tt2")
    public String text2;

    @MessageField(name = "vst")
    public Integer vsTimes;

    @MessageField(name = "vss")
    public Integer vsStatus;

    @MessageField(name = "vsw")
    public String vsWinner;// #ServerId 联盟名（缩写）
    @MessageField(name = "min_s")
    public Integer vsMinServer;
    @MessageField(name = "max_s")
    public Integer vsMaxServer;

    @MessageField(name = "stdt", comments = "和Enum STWarDisplayType值对应,0 waiting/1 prepare/2 fight/3 revenge(aoz暂时没有实现)/4 finished")
    public Integer stWarDisplayType;
    @MessageField(name = "stes")
    public Integer stWarEnemySvrId;

    @MessageField(name = "lmal")
    public Integer loopMojoActLevels;
    
    @MessageField(name = "hfet")
    public Integer hideFundEndTime;
    
    @MessageField(name = "ab_sta")
    public Integer artifactBossStatus; // // 1:未开启 2:已经开启

    @MessageField(name = "w")
    public Integer weight; // 活动权重

    @MessageField(name = "ac_h")
    public Integer actHint; // 活动权重
    
    @MessageField(name = "sha")
    public Integer surveyHasAnswerd; // 1：表示答过了 0：表示未回答
    
    @MessageField(name = "lws")
    public Integer lwStatus;
    
    @MessageField(name = "ewsn")
    public Long ewSeasonIdx;

    @MessageField(name = "ewln")
    public Long ewLoopIdx;

    @MessageField(name = "ewbn")
    public Integer ewBattleIdx;

    @MessageField(name = "ewt")
    public Integer ewDisplayType;

    @MessageField(name = "ewwt")
    public Integer ewWarType;

    @MessageField(name = "txtid")
    public Integer textId;

    @MessageField(name = "ewhw")
    public Integer ewHasWar;

    @MessageField(name = "cg_i", comments = "圣诞礼物活动的刷新价格，单位是分钟，客户端依照分钟算小时展示")
    public Integer christmasGiftInterval;

    @MessageField(name = "labat", comments = "nil,0:表示老界面 1:表示新界面")
    public Integer labaType;

    @MessageField(name = "a_l_p", comments = "活动进行的进度种剩余的数目/剩余的次数值")
    public Integer activityLeftProcess;

    @MessageField(name = "tr_st", comments = "状态:1:match, 2:战斗, 3:show")
    public Integer teamRacingState;

    @MessageField(name = "e_ts", comments = "阶段对应结束时间戳:秒")
    public Integer teamRacingEndTimestamp;

    @MessageField(name = "theme", comments = "区分是黑五/圣诞/....")
    public Integer actTheme;

    @MessageField(name = "act_type", comments = "活动内部类型，现用于区分城内掉落奖励类别")
    public Integer actType;

    @MessageField(name = "s_c")
    public Integer superCycle; // 0:普通大循环 1:跨服大循环, 2:激战+跨服大循环

    @MessageField(name = "carn_sta")
    public Integer superCarnivalStatus; // 跨服激战展示状态, 0:准备 1:战斗 2:结束

    @MessageField(name = "carn_sh")
    public Boolean superCarnivalSeizeHall; // 激战是否带主殿玩法

    @MessageField(name = "sctt1", comments = "下一轮最强领主活动将于$0开启, 单位是秒: dd hh:mm:ss")
    public Integer superCycleTextTime1;

    @MessageField(name = "sctt2", comments = "具体活动规则将于$1在活动大厅展示, 单位是秒: dd hh:mm:ss")
    public Integer superCycleTextTime2;

    @MessageField(name = "points_t", comments = "超级大循环子任务类型，只有在超级大循环开启的时候才有效")
    public Integer superCycleScorePointsType;

    @MessageField(name = "sc_end", comments = "是否是超级大循环的结果展示阶段,true表示是, false或者没有数据表示不是")
    public Boolean superCycleEndView;

    @MessageField(name = "v_w_s")
    public Integer valleyWarStatus; // 勇者峡谷状态

    @MessageField(name="t_k_s", comments = "新gvg-三国争霸状态")
    public Integer threeKingdomStatus;
    
    @MessageField(name = "win_s",comments = "决赛获胜世界，只有决赛结束发")
    public ViewEWServerSimple winServer;
    
    @MessageField(name = "ew_pop_rank_s",comments = "远征半决赛决赛符合条件的服玩家登陆弹窗前xx强")
    public List<ViewEWServerSimple> ewPopRankServers;
    
    @MessageField(name = "ew_pop_bet_s",comments = "远征半决赛决赛符合条件的服玩家登陆弹窗下注信息")
    public ViewEWPopBet ewPopBet;
    
    @MessageField(name = "t_h_ew", comments = "今天是否有ew，客户端头图显示用")
    public Boolean todayHasEw;
    
    @MessageField(name = "v", comments = "客户端据此控制此活动是否在活动中心展示,1表示隐藏，默认0表示展示")
    public int visibleHidden;
    
    @MessageField(name = "act_et")
    public long actEndTime;// 为了王跃的特殊需求添加 暂时只远征蛮荒使用 活动结束时间
    @MessageField(name = "act_st_et")
    public long actStatusEndTime; // 活动阶段结束时间 吃鸡用
    
    @MessageField(name = "popup")
    public Boolean popup;

    @MessageField(name="a_c_s_m", comments = "是不是显示合集图标到主UI,true:显示, false:不显示")
    public Boolean actCollectShowMain;

    @MessageField(name = "rws")
    public Integer rwStatus;

    @MessageField(name = "f_c", comments = "该玩家GVG参与次数")
    public Integer fightCount;

    @MessageField(name = "c_f_j")
    public Boolean currentFightJoined;

    @MessageField(name = "icons", comments = "主界面轮换图标")
    public List<String> icons;

    @MessageField(name = "panel_t", comments = "弹板类型")
    public Integer panelType;

    @MessageField(name = "r_t", comments = "资源类别")
    public Integer resType;

    @MessageField(name = "res1", comments = "弹板资源1")
    public String res1;

    @MessageField(name = "res2", comments = "弹板资源2")
    public String res2;

    @MessageField(name = "res3", comments = "弹板资源3")
    public String res3;

    @MessageField(name = "et_cure_s_end_t", comments = "紧急特训治疗结束时间")
    public Integer etCureSoldiersEndTime;

    @MessageField(name = "g_f_c", comments = "送花聊天费用")
    public Integer giveFlowerChatCost;

    @MessageField(name = "g_f_s_g", comments = "送花分享世界费用")
    public Integer giveFlowerShareGlobal;

    @MessageField(name = "g_f_s_a", comments = "送花分享频道费用")
    public Integer giveFlowerShareActivity;

    @MessageField(name = "c_t", comments = "送花开关")
    public Integer chatTrigger;

    @MessageField(name = "b_t", comments = "送花地图开关")
    public Integer bigmapTrigger;

    @MessageField(name = "e_t", comments = "送花特效触发值")
    public Integer effectTrigger;

    @MessageField(name = "sw_season_id", comments = "地格争夺战-赛季")
    public Integer swSeasonId;
    @MessageField(name = "sw_r_id", comments = "地格争夺战-轮次")
    public Integer swRoundId;
    @MessageField(name = "sw_r_et", comments = "地格争夺战-轮次结束倒计时(秒)")
    public Integer swRoundEndTime;
    @MessageField(name = "sw_stage_id", comments = "地格争夺战-阶段")
    public Integer swStageId;
    @MessageField(name = "sw_et", comments = "地格争夺战-当前阶段结束时间")
    public Integer swEndTime;
    @MessageField(name = "sw_fight_st", comments = "地格争夺战-战斗开始时间")
    public Integer swFightStartTime;
    @MessageField(name = "sw_fight_et", comments = "地格争夺战-战斗结束时间")
    public Integer swFightEndTime;
    @MessageField(name = "sw_join_lv", comments = "地格争夺战-加入战斗的等级限制")
    public Integer swJoinLevel;
    @MessageField(name = "sw_join", comments = "参赛资格")
    public Boolean swJoin;

    @MessageField(name = "cw_season_id", comments = "荒原对决/绝境战场-赛季")
    public Integer cwSeasonId;
    @MessageField(name = "cw_r_id", comments = "荒原对决/绝境战场-轮次")
    public Integer cwRoundId;
    @MessageField(name = "cw_r_et", comments = "荒原对决-轮次结束倒计时(秒)")
    public Integer cwRoundEndTime;
    @MessageField(name = "cw_stage_id", comments = "荒原对决/绝境战场-阶段")
    public Integer cwStageId;
    @MessageField(name = "cw_et", comments = "荒原对决/绝境战场-当前阶段结束时间")
    public Integer cwEndTime;
    @MessageField(name = "cw_fight_st", comments = "荒原对决/绝境战场-战斗开始时间")
    public Integer cwFightStartTime;
    @MessageField(name = "cw_fight_et", comments = "荒原对决/绝境战场-战斗结束时间")
    public Integer cwFightEndTime;
    @MessageField(name = "cw_join", comments = "荒原对决-联盟参赛资格")
    public Boolean cwJoin;

    @MessageField(name = "t_c_l", comments = "全球争霸备战做任务最低主城等级")
    public Integer taskCityLevel;

    // AOZ 1.3.885 Phase 4: CommonWindow(n_cpp), ActivityEntryHub(p_items), AdjutantEvolution(c_h_n_p), Misc(content/c_i_h/str1/str2)
    @MessageField(name = "n_cpp", comments = "新版通用弹窗活动数据(n_gid/n_icon/n_jump/...)")
    public com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase4.ViewCommonWindowPop commonWindowPop;

    @MessageField(name = "p_items", comments = "活动收纳盒入口列表(3101/3102)")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase4.ViewActivityPocketItem> pocketItems;

    @MessageField(name = "c_h_n_p", comments = "副官特别行动布朗博士阶梯礼包状态")
    public List<com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCPhase4.ViewHeroPackItem> heroPack;

    @MessageField(name = "content", comments = "活动通用富文本/内容字段")
    public String content;

    @MessageField(name = "c_i_h", comments = "主界面图标展示控制(0展示, 1隐藏)")
    public Integer hideMainIcon;

    @MessageField(name = "str1", comments = "活动通用扩展字符串1")
    public String str1;

    @MessageField(name = "str2", comments = "活动通用扩展字符串2")
    public String str2;

    @Override
    public Object getUniqueKey() {
        return id;
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

}
