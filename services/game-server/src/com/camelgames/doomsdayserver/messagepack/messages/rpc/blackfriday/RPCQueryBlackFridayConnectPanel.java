package com.camelgames.doomsdayserver.messagepack.messages.rpc.blackfriday;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.blackfriday.UserConnectLineView;
import com.camelgames.doomsdayserver.messagepack.messages.activity.blackfriday.UserConnectTaskView;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewConnectLineConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewConnectStarRwdConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewConnectTaskConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewStarLvlRwd;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * @ClassName RPCQueryBlackFridayConnectPanel
 * @BelongPackage com.camelgames.doomsdayserver.messagepack.messages.rpc.blackfriday
 * @Description: 黑五连接查询
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/10/12
 * @Version V1.1.0
 */
public class RPCQueryBlackFridayConnectPanel {

    @MessageAction(action = RPCAction.queryBlackFridayConnectPanel, comments = "黑五连线-查看主面板req")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryBlackFridayConnectPanel, comments = "黑五连线-查看主面板repo")
    public static class Response extends ResponseMessage {

        @MessageField(name = "gameType", comments = "模式 1表示星星模式 2表示奖励模式")
        public Integer gameType;

        @MessageField(name = "tasks", comments = "基础任务数据")
        public List<ViewConnectTaskConf> tasks;

        @MessageField(name = "lines", comments = "基础连线数据")
        public List<ViewConnectLineConf> lines;

        @MessageField(name = "stars", comments = "star奖励原型")
        public List<ViewConnectStarRwdConf> stars;

        @MessageField(name = "u_task", comments = "用户任务数据")
        public List<UserConnectTaskView> userConnectTaskViews;

        @MessageField(name = "u_l", comments = "用户连线数据")
        public List<UserConnectLineView> userConnectLineViews;

        @MessageField(name = "u_s", comments = "用户星级里程碑数据")
        public List<ViewStarLvlRwd> userConnectStarViews;

        @MessageField(name = "stage", comments = "当前页签,用户初始化完后是1,第二个页签是2,...,可以默认为配置的1字头,2字头")
        public Integer curStage;

        @MessageField(name = "last_stage", comments = "上次刷新页签时的等级")
        public Integer lastStage;


    }
}
