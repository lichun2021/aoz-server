package com.camelgames.doomsdayserver.rpc.impl;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.DrawType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserDrawInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.DrawConfManager;
import com.camelgames.doomsdayserver.configs.DrawLuckyConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCancelDivineDraw;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetDrawInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCResetLuckyDraw;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTakeDivineDraw;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTakeLuckyDraw;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDrawItem;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.DrawService;
import com.camelgames.doomsdayserver.service.RandomTaskService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;

@RPCAnnotation
public class DrawHandler {

    @RPCMethodAnnotation
    public RPCGetDrawInfo.Response getDrawInfo(RequestContext context, RPCGetDrawInfo.Request request) {
        UserInfo user = context.getUser();

        int cityLevel = CityService.instance.getCityLevel(user.getId());
        Assertion.isTrue(cityLevel >= GlobalConf.instance.getDrawCityLevel(), RPCErrorType.ErrorDataError, "user %d city level %d ", user.getId(), cityLevel);

        UserDrawInfo draw = DrawService.instance.findUserDrawInfo(user.getId());

        RPCGetDrawInfo.Response response = new RPCGetDrawInfo.Response();
        response.drawType = draw.getDrawTypeId();
        response.luckyTake = DrawService.instance.getLuckyTake(draw);
        response.divine = DrawService.instance.getDivine(draw);
        response.divineTake = DrawService.instance.getDivineTake(draw);
        response.divineCost = draw.getDivineCost();
        response.resetCost = draw.getResetCost();
        response.leftResetTimes = GlobalConf.instance.getDrawLuckResetTimeLimit() - draw.getLuckyTimes();
        return response;
    }

    @RPCMethodAnnotation
    public RPCResetLuckyDraw.Response resetLuckyDraw(RequestContext context, RPCResetLuckyDraw.Request request) {
        UserInfo user = context.getUser();

        UserDrawInfo draw = DrawService.instance.findUserDrawInfo(user.getId());
        Assertion.isTrue(draw.getLuckyTimes() < GlobalConf.instance.getDrawLuckResetTimeLimit(), RPCErrorType.ErrorDataError, "user %d today reset time is %d", user.getId(), draw.getLuckyTimes());
        int cost = draw.getResetCost();

        draw.refresh();
        DrawService.instance.update(draw);

        RewardService.getInstance().pay(user, GlobalType.luckCoin.id(), cost);

        RPCResetLuckyDraw.Response response = new RPCResetLuckyDraw.Response();
        response.drawType = draw.getDrawTypeId();
        response.luckyTake = DrawService.instance.getLuckyTake(draw);
        response.divine = DrawService.instance.getDivine(draw);
        response.divineTake = DrawService.instance.getDivineTake(draw);
        response.divineCost = draw.getDivineCost();
        response.resetCost = draw.getResetCost();
        response.leftResetTimes = GlobalConf.instance.getDrawLuckResetTimeLimit() - draw.getLuckyTimes();
        return response;
    }

    @RPCMethodAnnotation
    public RPCTakeLuckyDraw.Response takeLuckyDraw(RequestContext context, RPCTakeLuckyDraw.Request request) {
        UserInfo user = context.getUser();

        UserDrawInfo draw = DrawService.instance.findUserDrawInfo(user.getId());

        int pos = request.pos;
        Assertion.isFalse(draw.getLuckyTake().containsKey(pos), RPCErrorType.ErrorDataError, "user %d pos %d already draw", user.getId(), pos);
        Assertion.isTrue(draw.getDrawType() == DrawType.Lucky, RPCErrorType.ErrorDataError, "user %d draw type error", user.getId());
        Assertion.isTrue(draw.getLuckyTake().size() != draw.getLucky().size(), RPCErrorType.ErrorDataError, "user %d max draw", user.getId());
        Assertion.isTrue(pos <= GlobalConf.instance.getDrawLuckSize() && pos >= 1, RPCErrorType.ErrorDataError, "user %d draw size is max", user.getId());

        int takeId = DrawConfManager.randomLucky(draw.getLucky(), Lists.newArrayList(draw.getLuckyTake().values()));

        Reward reward = null;
        DrawLuckyConf conf = ConfigManager.getInstance().getDrawLuckyConfMap().get(takeId);
        if (conf.getGid() == GlobalType.boom.id()) {
            draw.setDrawType(DrawType.Boom);
            reward = new Reward(GlobalType.boom.id(), conf.getLevel(), conf.getCount());
            RandomTaskService.instance.recordLuckDraw(user.getId());
        } else if (conf.getGid() == GlobalType.crystalBall.id()) {
            draw.setDrawType(DrawType.FreeDivine);
            reward = new Reward(GlobalType.crystalBall.id(), conf.getLevel(), conf.getCount());
        } else {
            reward = new Reward(conf.getGid(), conf.getLevel(), conf.getCount());
            RewardService.getInstance().giveReward(user, reward);
        }
        draw.addLuckyTake(pos, takeId);
        DrawService.instance.update(draw);


        RequestContext.addRewardLogExtData("lucky_take_time", "" + draw.getLuckyTake().size());

        ViewDrawItem view = new ViewDrawItem();
        view.id = takeId;
        view.gid = conf.getGid();
        view.level = conf.getLevel();
        view.count = conf.getCount();
        view.take = draw.hasTakeLucky(takeId);
        view.pos = pos;

        RPCTakeLuckyDraw.Response response = new RPCTakeLuckyDraw.Response();
        response.drawType = draw.getDrawTypeId();
        response.luckyItem = view;
        response.reward = reward;
        response.divineCost = draw.getDivineCost();
        response.divine = DrawService.instance.getDivine(draw);
        response.divineTake = DrawService.instance.getDivineTake(draw);
        return response;
    }

    @RPCMethodAnnotation
    public RPCTakeDivineDraw.Response takeDivinationDraw(RequestContext context, RPCTakeDivineDraw.Request request) {
        UserInfo user = context.getUser();

        UserDrawInfo draw = DrawService.instance.findUserDrawInfo(user.getId());

        Assertion.isTrue(draw.getDrawType() == DrawType.FreeDivine || draw.getDrawType() == DrawType.CostDivine, RPCErrorType.ErrorDataError, "error status %s", draw.getDrawType().name());

        int cost = draw.getDivineCost();
        if (cost > 0) {
            RewardService.getInstance().pay(user, GlobalType.crystalCoin.id(), cost);
        }

        int critRate = draw.getDivineCritRateTotal();

        List<Integer> untakeList = draw.getDivineLeftItems();
        Assertion.isTrue(untakeList.size() > 0, RPCErrorType.ErrorDataError, "user %s used all divine time", user.getId());
        Assertion.isFalse(draw.getDivineTake().containsKey(request.pos), RPCErrorType.ErrorDataError, "user %d divine pos %d is used", user.getId(), request.pos);

        int takeId = DrawConfManager.randomDivine(draw.getDivine(), Lists.newArrayList(draw.getDivineTake().values()));
        DrawLuckyConf conf = ConfigManager.getInstance().getDrawDivineConfMap().get(takeId);
        draw.addDivineTake(request.pos, conf.getId());
        if (cost > 0)
            draw.setDivineTimes(draw.getDivineTimes() + 1);
        draw.setDrawType(DrawType.CostDivine);
        DrawService.instance.update(draw);

        RequestContext.addRewardLogExtData("divine_take_time", "" + draw.getDivineTake().size());

        Reward reward = null;
        if (GlobalType.isCritRate(conf.getGid())) {
            reward = new Reward(conf.getGid(), conf.getLevel(), conf.getCount());
        } else {
            reward = new Reward(conf.getGid(), conf.getLevel(), critRate == 0 ? conf.getCount() : critRate * conf.getCount());
            RewardService.getInstance().giveReward(user, reward);
        }

        ViewDrawItem view = new ViewDrawItem();
        view.id = takeId;
        view.gid = conf.getGid();
        view.level = conf.getLevel();
        view.count = conf.getCount();
        view.take = draw.hasTakeLucky(takeId);
        view.pos = request.pos;
        view.step = draw.getDivineTake().size();
        if (critRate > 0)
            view.critRate = critRate;

        RPCTakeDivineDraw.Response response = new RPCTakeDivineDraw.Response();
        response.drawType = draw.getDrawTypeId();
        response.divineItem = view;
        response.reward = reward;
        response.divineCost = draw.getDivineCost();
        return response;
    }

    @RPCMethodAnnotation
    public RPCCancelDivineDraw.Response cancelDivinationDraw(RequestContext context, RPCCancelDivineDraw.Request request) {
        UserInfo user = context.getUser();

        UserDrawInfo draw = DrawService.instance.findUserDrawInfo(user.getId());
        Assertion.isTrue(draw.getDrawType() == DrawType.FreeDivine || draw.getDrawType() == DrawType.CostDivine, RPCErrorType.ErrorDataError, "error status %s", draw.getDrawType().name());
        draw.setDrawType(DrawType.Lucky);
        draw.cancelDivine();
        DrawService.instance.update(draw);

        RPCCancelDivineDraw.Response response = new RPCCancelDivineDraw.Response();
        response.drawType = draw.getDrawTypeId();
        return response;
    }

}
