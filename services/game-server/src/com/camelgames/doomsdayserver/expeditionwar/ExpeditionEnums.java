package com.camelgames.doomsdayserver.expeditionwar;

import com.camelgames.GameEnum;
import com.camelgames.IdEnum;

public class ExpeditionEnums {

    public static enum ExpeditionWarType implements GameEnum {

        Preseason(0), // 季前赛
        Semi(1), // 初赛
        Finals(2) // 决赛
        ;

        static {
            IdEnum.check(ExpeditionWarType.class);
        }

        private final int id;

        private ExpeditionWarType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public static enum ExpeditionWarStatus implements GameEnum {

        Wait1(0), Fight1(1), Wait2(2), Fight2(3), Wait3(4), Fight3(5), WaitFinish(6), Finish(7), Cancel(8);

        static {
            IdEnum.check(ExpeditionWarStatus.class);
        }

        private final int id;

        private ExpeditionWarStatus(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }

        public boolean inFight() {
            return Fight1 == this || Fight2 == this || Fight3 == this;
        }

    }

    public static enum ExpeditionWarDisplayType implements GameEnum {

        Wait(0), // 等待期
        Fight(1), // 战斗期
        Finish(2), // 结束期

        ;

        static {
            IdEnum.check(ExpeditionWarDisplayType.class);
        }

        private final int id;

        private ExpeditionWarDisplayType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public static enum ExpeditionWarCate implements GameEnum {

        FirstOpen(1), // 首次开启
        SeasonStart(2), // 赛季开始
        MatchSucc(3), // 比赛匹配成功
        LoopStart(4), // 季前赛每轮开启
        BattleStart(5), // 每场战斗开启
        BattleEnd(6), // 每场战斗结束后发送个人奖励
        LoopEnd(7), // 每轮战斗结束后发送王国奖励
        SemiSucc(8), // 进入季后赛初赛
        SemiFail(9), // 未进入季后赛初赛
        FinalSucc(10), // 进入季后赛决赛
        FinalFail(11), // 未进入季后赛决赛
        Top16(12), // 赛季排名前16名
        Top4(13), // 赛季排名前4名
        Top1(14), // 赛季排名第1名
        Bet(15), // 下注
        BetSucc(16), // 下注成功
        BetFail(17), // 下注失败
        LoopEndAlliHasReward(18), // 每场战斗结束后发送联盟排名奖励
        SeasonEndUserHasReward(19), // 赛季结束后联盟排名:单场最高分
        SeasonEndRealmHasReward(20), // 赛季结束后王国排名:王国积分
        ResetKing(21), // 重置国王数据和王国礼包
        StarName(22), // 设置星球名称
        LoopEndAlliNoReward(23), // 设置星球名称
        SeasonEndUserNoReward(24), // 设置星球名称
        SeasonEndRealmNoReward(25), // 设置星球名称
        ThunderGodSuit(26), // 新远征赛季称号-雷神:个人排名第一的领主
        SunGodSuit(27), //新远征赛季称号-太阳神:王国第一名的首位新晋国王
        ThunderKnightSuit(28), //
        SunKnightSuit(29), //
        ReturnItem(30),//返还道具
        ;

        static {
            IdEnum.check(ExpeditionWarCate.class);
        }

        private final int id;

        private ExpeditionWarCate(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }

    }

    public static enum EmpireWarCate implements GameEnum {

        FirstOpen(1), // 首次开启
        TeamOvertime(2), // 组队超时
        MatchTimeout(3), // 匹配超时
        TeamKickout(4), // 踢出队伍
        SeasonLvlUp(5), // 新段位奖励
        SeasonStart(6), // 赛季开启
        SeasonEnd(7), // 赛季排名
        WarStart(8), // 战斗开始
        WarEnd(9), // 战斗结束
        TeamInv(10), // 组队邀请
        ;

        static {
            IdEnum.check(EmpireWarCate.class);
        }

        private final int id;

        private EmpireWarCate(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }

    }

}
