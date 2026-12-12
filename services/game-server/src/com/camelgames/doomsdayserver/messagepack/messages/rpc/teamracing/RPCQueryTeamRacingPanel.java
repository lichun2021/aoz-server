package com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.teamracing.*;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCQueryTeamRacingPanel {

    @MessageAction(action = RPCAction.queryTeamRacingPanel, comments = "赛车-查询主面板数据")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryTeamRacingPanel)
    public static class Response extends ResponseMessage {

        @MessageField(name = "st", comments = "状态:1:match, 2:战斗, 3:show")
        public Integer status;

        @MessageField(name = "e_ts", comments = "阶段对应结束时间戳:秒")
        public Integer endTimestamp;

        @MessageField(name = "cp", comments = "当前激活的赛车")
        public ViewTeamRacingMotor curMotor;

        @MessageField(name = "i_n", comments = "当前经验道具数")
        public Integer itemNum;

        @MessageField(name = "t_s", comments = "队伍积分,-1不展示")
        public Long teamScore = -1L;

        @MessageField(name = "lc", comments = "升级配置")
        public List<ViewMotorLevelConf> levelConfs = Lists.newArrayList();

        @MessageField(name = "cc", comments = "颜色配置")
        public List<ViewMotorColorConf> colorConfs = Lists.newArrayList();

        @MessageField(name = "team", comments = "自己队伍信息")
        public ViewTeamRacingTeam team;

        @MessageField(name = "a_t_l", comments = "申请队伍列表")
        public List<ViewTeamRacingTeam> applyTeamList;

        @MessageField(name = "a_team_max", comments = "可申请最大队伍个数")
        public int applyTeamMax;

        @MessageField(name = "hpr", comments = "配置中油量系数,float")
        public float oilRatio;

        @MessageField(name = "spr", comments = "配置中速度系数,float")
        public float speedRatio;

        @MessageField(name = "ctm", comments = "创建队伍的钻石")
        public float createTeamNeedMojo;

        @MessageField(name = "xpgid", comments = "经验gid")
        public int xpGid;

        @MessageField(name = "xpcnt", comments = "经验数量")
        public int xpCnt;

        @MessageField(name = "mfn", comments = "最大挑战次数")
        public Integer maxFightNum;

        @MessageField(name = "cfn", comments = "当前挑战次数")
        public Integer curFightNum;

        @MessageField(name = "l", comments = "lvl_r")
        public List<ViewTeamRacingLvlRwd> lvlRwds = Lists.newArrayList();

        @MessageField(name = "t_s_r", comments = "队伍积分奖励")
        public List<ViewTeamScoreRwd> teamScoreRwds = Lists.newArrayList();

        @MessageField(name = "sts", comments = "个人最高分")
        public Long selfMaxScore = -1L;

        @MessageField(name = "j", comments = "四元组:ID,itemType,jump,text")
        public List<String> jumpIds = Lists.newArrayList();

        @MessageField(name = "huc", comments = "挂机每小时收益")
        public int hangUpCntEachHour;

        @MessageField(name = "hum", comments = "挂机最大收益")
        public int hangUpMax;

        @MessageField(name = "tmc", comments = "抽卡每次消耗黄金数")
        public int trapMojoCostEachTimes;

        @MessageField(name = "o_c", comments = "每秒油耗")
        public float oilCostEachSec;

        @MessageField(name = "s_r", comments = "实际车速")
        public float speedRate;

        @MessageField(name = "m", comments = "丧尸类怪物原型数据")
        public List<ViewMonsterConf> teamRacingMonsterConfs = Lists.newArrayList();

        @MessageField(name = "s", comments = "技能原型列表")
        public List<ViewSkillConf> skillConfs = Lists.newArrayList();

        @MessageField(name = "t_l", comments = "黄金抽取赛车次数限制")
        public int mojoTrapTimesLimit;

        @MessageField(name = "t_n", comments = "黄金抽取当前赛车次数")
        public int mojoTrapTimes;

        @MessageField(name = "i_s", comments = "初始速度")
        public int initialSpeed;

        @MessageField(name = "m_s", comments = "最大速度")
        public int maxSpeed;

        @MessageField(name = "l_p_c", comments = "关卡参数")
        public List<ViewLevelParamConf> levelParamConfLists = Lists.newArrayList();

        @MessageField(name = "p_t_n", comments = "高级/礼包道具抽车次数")
        public int totalHigTrap;

        @MessageField(name = "m_t_m", comments = "多少次必出车辆数据,String数组")
        public List<String> mustTrapMotorConf = Lists.newArrayList();

        @MessageField(name = "dtt", comments = "每日尝试总次数")
        public int dayTryTimes;

        @MessageField(name = "rdtt", comments = "用户当前的每日尝试剩余次数")
        public int remainDayTryTimes;

        @MessageField(name = "md", comments = "活动匹配时长:单位,s")
        public int matchDurationSeconds;

        @MessageField(name = "fd", comments = "活动战斗时长:单位,s")
        public int fightDurationSeconds;

        @MessageField(name = "br", comments = "跨服广播列表")
        public List<ViewTeamRacingBroadcast> brs;

        @MessageField(name = "i_f_n_g", comments = "是否完成了引导")
        public Boolean isFinishNoviceGuidance;

        @MessageField(name = "p_r_m_s", comments = "最小个人上榜积分值")
        public Integer personRankMinScore;

        @MessageField(name = "p_b", comments = "个人积分广播")
        public ViewPersonalTeamRacingBroadcast personalTeamRacingBroadcast;

        @MessageField(name = "m_u_s_r_n")
        public Integer myUserScoreRankNum;


    }

}
