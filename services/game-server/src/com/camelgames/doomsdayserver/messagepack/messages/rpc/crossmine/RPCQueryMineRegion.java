package com.camelgames.doomsdayserver.messagepack.messages.rpc.crossmine;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.crossmine.ViewMineNewsFeed;
import com.camelgames.doomsdayserver.messagepack.messages.view.crossmine.ViewMineRegion;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCQueryMineRegion {
    @MessageAction(action = RPCAction.cmQueryMineRegion)
    public static class Request extends CrossRequestMessage {
    }

    @MessageAction(action = RPCAction.cmQueryMineRegion)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "regions")
        public List<ViewMineRegion> regionList;

        /**
         * maintaince=true 当前处于维护状态
         * 
         * maintaince=false或者为空， 正常开放状态
         * 
         */
        @MessageField(name = "maintaince")
        public Boolean maintaince;

        /**
         * maintaince=true的时候，leftTime表示 维护结束倒计时,单位是秒
         * 
         * maintaince=false的时候，如果leftTime有值，那么表示距离维护的倒计时
         */
        @MessageField(name = "l_t")
        public Integer leftTime;

        /**
         * maintaince=true的时候，m_type表示当前维护的类型
         * 
         * maintaince=false的时候，如果leftTime有值，那么表示下一次维护的类型，否则为空
         * 
         * 取值是
         *
         * 0: 每周正常停服维护
         * 
         * 1： 合服的停服维护
         * 
         * 2： 临时维护
         */
        @MessageField(name = "m_type")
        public Integer currentOrNextMaintainceType;

        @MessageField(name = "news", comments = "矿区动态,按照时间倒序排列")
        public List<ViewMineNewsFeed> newsFeed;

    }

}
