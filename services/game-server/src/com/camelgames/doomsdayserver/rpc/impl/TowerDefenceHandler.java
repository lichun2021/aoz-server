package com.camelgames.doomsdayserver.rpc.impl;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.ServerEnums.BattlePassTaskType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserEndlessOrdnanceBuyLog;
import com.camelgames.doomsdayserver.bean.UserEndlessOrdnanceRefreshLog;
import com.camelgames.doomsdayserver.bean.UserEndlessOrdnanceShop;
import com.camelgames.doomsdayserver.bean.UserEndlessShop;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserTDEndless;
import com.camelgames.doomsdayserver.bean.UserTdEndlessScore;
import com.camelgames.doomsdayserver.bean.UserTowerDefence;
import com.camelgames.doomsdayserver.bean.UserTowerDefenceLevel;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.EndlessShopConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.TowerDefenceConfManager;
import com.camelgames.doomsdayserver.configs.TowerDefenceItemConf;
import com.camelgames.doomsdayserver.configs.TowerDefenceLevelConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBuyEndlessOrdnanceShop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBuyEndlessShop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCFinishTowerDefenceFight;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetTowerDefenceReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCInfTDGetUserData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCInfTDQueryRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCInfTDSkipFight;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCInfTDStartWave;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCInfTDWaveFinished;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCInfTDWeekReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryEndlessOrdnanceShop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryEndlessShop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryTowerDefence;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRefreshEndlessOrdnanceShop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCStartTowerDefenceFight;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEndlessOrdnanceShopItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEndlessOrdnanceUserItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEndlessShopItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewInfTDWeekRank;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.BattlePassService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.TowerDefenceService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.rank.Ranking;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@RPCAnnotation
public class TowerDefenceHandler {

    @RPCMethodAnnotation
    public RPCQueryTowerDefence.Response queryTowerDefence(RequestContext context, RPCQueryTowerDefence.Request request) {
        UserInfo user = context.getUser();
        List<UserTowerDefenceLevel> levels = TowerDefenceService.instance.findTowerDefenceLevels(user.getId());
        
        RPCQueryTowerDefence.Response response = new RPCQueryTowerDefence.Response();
        response.levels = Lists.newArrayList();
        for (UserTowerDefenceLevel level: levels) {
            if (level.getStar() > 0) {
                response.levels.add(TowerDefenceService.instance.createLevelView(level));
            }
        }
        UserTowerDefence userTowerDefence = TowerDefenceService.instance.findOrCreateTowerDefence(user.getId());
        userTowerDefence.setLastViewTime(Time.nowInt());
        TowerDefenceService.instance.update(userTowerDefence);
        return response;
    }

    @RPCMethodAnnotation
    public RPCStartTowerDefenceFight.Response startTowerDefence(RequestContext context, RPCStartTowerDefenceFight.Request request) {
        UserInfo user = context.getUser();
        checkUser(user, request.level);
        RPCStartTowerDefenceFight.Response response = new RPCStartTowerDefenceFight.Response();
        response.key = TowerDefenceService.instance.createFightKey(user, request.level);
        return response;
    }

    private void checkUser(UserInfo user, int level) {
        TowerDefenceLevelConf levelConf = ConfigManager.getInstance().getTowerDefenceLevelConfMap().get(level);
        Assertion.isTrue(levelConf != null, "can not find tower defence level!level=%d", level);
        if (levelConf.isNeedAlliance()) {
            Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorTDNeedAlliance, "need alliance! user=%d", user.getId());
        }
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        Assertion.isTrue(cityLevel >= levelConf.getCityLevel(), "city level too low!required=%d, current=%d", levelConf.getCityLevel(), cityLevel);
        if (levelConf.getPreLevel() > 0) {
            UserTowerDefenceLevel userTowerDefenceLevel = TowerDefenceService.instance.findTowerDefenceLevel(user.getId(), levelConf.getPreLevel());
            Assertion.isTrue(userTowerDefenceLevel != null && userTowerDefenceLevel.getStar() > 0, "pre level not passed!user=%d, preLevel=%d, targetLevel=%d",
                    user.getId(), levelConf.getPreLevel(), level);
        }

    }

    @RPCMethodAnnotation
    public RPCFinishTowerDefenceFight.Response finishTowerDefenceFight(RequestContext context, RPCFinishTowerDefenceFight.Request request) {
        UserInfo user = context.getUser();
        //checkUser(user, request.level);
        RPCFinishTowerDefenceFight.Response response = new RPCFinishTowerDefenceFight.Response();
        response.levelInfo = TowerDefenceService.instance.finishTowerDefenceFight(user, request.level, request.summary, request.key, request.checksum,
                request.win);
        return response;
    }

    @RPCMethodAnnotation
    public RPCGetTowerDefenceReward.Response getRewards(RequestContext context, RPCGetTowerDefenceReward.Request request) {
        UserInfo user = context.getUser();

        RPCGetTowerDefenceReward.Response response = new RPCGetTowerDefenceReward.Response();
        response.rewards = TowerDefenceService.instance.getRewards(user, request.level);
        UserTowerDefenceLevel userLevel = TowerDefenceService.instance.findTowerDefenceLevel(user.getId(), request.level);
        response.levelInfo = TowerDefenceService.instance.createLevelView(userLevel);
        return response;
    }

    @RPCMethodAnnotation
    public RPCInfTDGetUserData.Response infTDGetUserData(RequestContext context, RPCInfTDGetUserData.Request request) {
        UserInfo user = context.getUser();
        RPCInfTDGetUserData.Response response = new RPCInfTDGetUserData.Response();
        UserTDEndless tdEndless = TowerDefenceService.instance.findOrCreateTDEndless(user.getId());
        response.lastWave = tdEndless.getLastWave();
        response.record = tdEndless.getMaxScore();
        response.playCount = tdEndless.getRemainCount();

        int weekStartTime = (int) (Time.fridayOfCurrentWeek(Time.nowLong()) / 1000);
        UserTdEndlessScore weekScore = TowerDefenceService.instance.findTdEndlessScore(user.getId(), weekStartTime);
        if (weekScore == null) {
            response.weekMaxScore = 0;
        } else {
            response.weekMaxScore = weekScore.getMaxScore();
            response.skipFightScore = (int) (weekScore.getMaxScore() * GlobalConf.instance.getEndlessAutoRate());
            response.skipFightCoin = TowerDefenceService.instance.computeCoin(response.skipFightScore);
            int currentRank = TowerDefenceService.instance.getCurrentWeekRank(user.getId());
            if (currentRank > 0) {
                response.weekRank = currentRank;
            }
        }
        RankUnit lastRankUnit = TowerDefenceService.instance.getLastWeekRankUnit(user.getId());
        if (lastRankUnit != null) {
            response.lastWeekRank = lastRankUnit.getIndex() + 1;
            response.lastWeekScore = (int) lastRankUnit.getScore();
        } else if (tdEndless.isWeekRankReward()) {
            tdEndless.setWeekRankReward(false);
            TowerDefenceService.instance.update(tdEndless);
            CommonResponse.getUpdate(user.getId()).tdEndlessRewardRemind = false;
        }

        return response;
    }

    @RPCMethodAnnotation
    public RPCInfTDStartWave.Response infTDStartWave(RequestContext context, RPCInfTDStartWave.Request request) {
        UserInfo user = context.getUser();
        UserEndlessOrdnanceShop ordnanceShop = TowerDefenceService.instance.findEndlessOrdnanceShop(user.getId());
        Assertion.notNull(ordnanceShop, "UserEndlessShop is null userId :%d", user.getId());
        List<Reward> items = RewardUtil.fromList(request.bornItemData);
        for(Reward r:items){
            TowerDefenceItemConf conf = TowerDefenceService.instance.getItemConf(r.getId(), r.getLevel());
            Assertion.notNull(conf, "towerDefenceItemConf is null userId :%d id :%d", user.getId(),conf.getId());
            int haveNum = 0;
            if(ordnanceShop.getUserBuyItems().containsKey(conf.getId())){
                haveNum = ordnanceShop.getUserBuyItems().get(conf.getId());
            }
            Assertion.isTrue(haveNum >= r.getCount(), "itemnum not enough!userId=%d id=%d", user.getId(),conf.getId());
        }
        checkUser(user, TowerDefenceService.ENDLESS_LEVEL);
        RPCInfTDStartWave.Response response = new RPCInfTDStartWave.Response();
        UserTDEndless tdEndless = TowerDefenceService.instance.startEndlessTDWave(user.getId(), request.continueGame,request.bornItemData);
        response.key = tdEndless.getKey();
        response.gameData = TowerDefenceService.instance.createEndlessView(tdEndless);
        return response;
    }

    @RPCMethodAnnotation
    public RPCInfTDWaveFinished.Response infTDWaveFinished(RequestContext context, RPCInfTDWaveFinished.Request request) {
        UserInfo user = context.getUser();
        return TowerDefenceService.instance.finishEndlessTDWave(user, request.summary, request.key, request.checksum, request.win, request.hasRefresh);
    }
    
    @RPCMethodAnnotation
    public RPCInfTDSkipFight.Response infTDSkipFight(RequestContext context, RPCInfTDSkipFight.Request request) {
        UserInfo user = context.getUser();
        checkUser(user, TowerDefenceService.ENDLESS_LEVEL);
        return TowerDefenceService.instance.skipEndlessTDFight(user);
    }

    @RPCMethodAnnotation
    public RPCInfTDWeekReward.Response infTDWeekReward(RequestContext context, RPCInfTDWeekReward.Request request) {
        UserInfo user = context.getUser();
        return TowerDefenceService.instance.getEndlessTDWeekReward(user);
    }

    @RPCMethodAnnotation
    public RPCInfTDQueryRank.Response infTDQueryRank(RequestContext context, RPCInfTDQueryRank.Request request) {
        UserInfo user = context.getUser();
        RPCInfTDQueryRank.Response response = new RPCInfTDQueryRank.Response();
        int weekStartFridayTime = (int) (Time.fridayOfCurrentWeek(Time.nowLong()) / 1000) - 7 * 24 * 3600;
        for (int i = 0; i < 3; ++i, weekStartFridayTime -= 7 * 24 * 3600) {
            if (TowerDefenceService.instance.hasRanking(weekStartFridayTime)) {
                ViewInfTDWeekRank rankView = new ViewInfTDWeekRank();
                rankView.ranks = Lists.newArrayList();
                rankView.monday = weekStartFridayTime + 6 * 24 * 3600 + 12 * 3600; //需求发生了修改，需要显示星期日的时间

                Ranking ranking = TowerDefenceService.instance.getWeekRanking(weekStartFridayTime);
                List<RankUnit> units = ranking.topN(TowerDefenceService.DISPLAY_RANK_COUNT);
                if (units == null || units.size() == 0) {
                    continue;
                }
                int index = 0;
                for (RankUnit unit : units) {
                    ViewUserSimple view = RankBoardHandler.createUserSimpleView(unit);
                    if (view != null) {
                        view.commonRankIndex = index;
                        view.commnRankScore = unit.getScore();
                        index++;
                        rankView.ranks.add(view);
                    }
                }

                if (ranking.hasRanking(user.getId())) {
                    RankUnit unit = ranking.findById(user.getId());
                    if (unit != null) {
                        ViewUserSimple view = RankBoardHandler.createUserSimpleView(unit);
                        if (view != null) {
                            view.commonRankIndex = unit.getIndex();
                            view.commnRankScore = unit.getScore();
                            rankView.selfRank = view;
                        }
                    }
                }
                response.historyRanks.add(rankView);
            }
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCQueryEndlessShop.Response queryEndlessShop(RequestContext context, RPCQueryEndlessShop.Request request) {
        UserInfo user = context.getUser();
        
        RPCQueryEndlessShop.Response response = new RPCQueryEndlessShop.Response();
        UserEndlessShop shop = TowerDefenceService.instance.findUserEndlessShop(user.getId());
        Assertion.notNull(shop, "UserEndlessShop is null userId :%d", user.getId());
        if (shop.checkShopItemCount()) {
            TowerDefenceService.instance.updateEndlessShop(shop);
            LoggerService.debug("user {} check shop count and reset UserEndlessShop.", user.getId());
        }
        Map<Integer, EndlessShopConf> endlessShopConfMap = ConfigManager.getInstance().getEndlessShopConfMap();
        int leftTime = (int)((GlobalConf.instance.getEndlessShopRefreshInterval() + shop.getLastResetTime())/1000);
        
        for(int i = 0; i < shop.getShopItemGids().size(); i++){
            ViewEndlessShopItem viewItem = new ViewEndlessShopItem();
            int itemId = shop.getShopItemGids().get(i);
            EndlessShopConf shopConf = endlessShopConfMap.get(itemId);
            viewItem.id = itemId;
            viewItem.gid = shopConf.getGid();
            viewItem.show = shopConf.getShow();
            viewItem.level = shopConf.getLevel();
            viewItem.price = shopConf.getPrice();
            viewItem.buyCount = shop.getShopItemBuyCounts().get(i);
            viewItem.maxCount = shopConf.getCount();
            
            response.buyItems.add(viewItem);
        }
        response.timeLeft = leftTime;
        return response;
    }
    
    @RPCMethodAnnotation
    public RPCBuyEndlessShop.Response buyEndlessShop(RequestContext context, RPCBuyEndlessShop.Request request){
        UserInfo user = context.getUser();
        
        RPCBuyEndlessShop.Response response = new RPCBuyEndlessShop.Response();
        UserEndlessShop shop = TowerDefenceService.instance.findUserEndlessShop(user.getId());
        Assertion.notNull(shop, "UserEndlessShop is null userId :%d", user.getId());
        
        int itemId = request.gid;
        int buyCount = request.count;
        EndlessShopConf shopConf = ConfigManager.getInstance().getEndlessShopConfMap().get(itemId);
        Assertion.notNull(shopConf, "EndlessShopConf is null userId :%d gid :%d", user.getId(),itemId);
        int alreadyBuyCount = shop.getGidBuysCount(itemId);
        Assertion.isTrue(alreadyBuyCount+buyCount <= shopConf.getCount(), "user : %d itemId : %d buys count Invalid", user.getId(),itemId);
        
        RewardService.getInstance().pay(user, GlobalType.endlessCoin.id(), shopConf.getPrice() * buyCount);
        
        RewardService.getInstance().giveReward(user, shopConf.getGid(), buyCount, shopConf.getLevel());
        
        TowerDefenceService.instance.addEndlessShopLog(user.getId(), shopConf.getGid(), shopConf.getLevel(), buyCount);
        
        shop.addItemBuyCount(itemId, buyCount);
        
        TowerDefenceService.instance.updateEndlessShop(shop);
        
        BattlePassService.instance.asynRecord(user, BattlePassTaskType.TDShop, 1);
        
        ViewEndlessShopItem viewItem = new ViewEndlessShopItem();
        viewItem.id = itemId;
        viewItem.gid = shopConf.getGid();
        viewItem.level = shopConf.getLevel();
        viewItem.price = shopConf.getPrice();
        viewItem.buyCount = shop.getGidBuysCount(itemId);
        viewItem.maxCount = shopConf.getCount();
        
        response.item = viewItem;
        
        return response;
    }
    
    @RPCMethodAnnotation
    public RPCQueryEndlessOrdnanceShop.Response queryEndlessOrdnanceShop(RequestContext context, RPCQueryEndlessOrdnanceShop.Request request){
        UserInfo user = context.getUser();
        
        RPCQueryEndlessOrdnanceShop.Response response = new RPCQueryEndlessOrdnanceShop.Response();
        UserEndlessOrdnanceShop ordnanceShop = TowerDefenceService.instance.findEndlessOrdnanceShop(user.getId());
        if(ordnanceShop == null){
            ordnanceShop = new UserEndlessOrdnanceShop();
            ordnanceShop.setUserId(user.getId());
            ordnanceShop.setRefreshIndex(0);
            ordnanceShop.setLastResetTime(Time.startOfDay(Time.nowLong()));
            ordnanceShop.refresh(0);
            List<Reward> rewards = GlobalConf.instance.getEndlessInitItem();
            if(rewards != null && !rewards.isEmpty()){
                for(Reward r:rewards){
                    TowerDefenceItemConf conf = TowerDefenceService.instance.getItemConf(r.getId(), r.getLevel());
                    if(conf != null){
                        ordnanceShop.getUserBuyItems().put(conf.getId(), r.getCount());
                    }
                }
            }
            TowerDefenceService.instance.createEndlessOrdnanceShop(ordnanceShop);
        }
        if (ordnanceShop.needRefresh()) {
            ordnanceShop.refresh(0);
            ordnanceShop.setRefreshIndex(0);
            ordnanceShop.setLastResetTime(Time.startOfDay(Time.nowLong()));
            TowerDefenceService.instance.updateEndlessOrdnanceShop(ordnanceShop);
        }
        response.refreshCount = ordnanceShop.getRefreshIndex();
        int nextRefreshTimeStamp = (int) ((24 * Time.Hour + ordnanceShop.getLastResetTime()) / 1000);
        response.leftRefreshTime = nextRefreshTimeStamp;
        for (Entry<Integer, Integer> shopItem : ordnanceShop.getShopItems().entrySet()) {
            TowerDefenceItemConf conf = TowerDefenceConfManager.getInstance().getTowerDefenceItemConf(shopItem.getValue());
            if (conf == null) {
                continue;
            }
            ViewEndlessOrdnanceShopItem item = new ViewEndlessOrdnanceShopItem();
            item.index = shopItem.getKey();
            item.id = shopItem.getValue();
            item.gid = conf.getGid();
            item.level = conf.getLevel();
            item.price = conf.getPrice();
            item.discount = 0;
            if(ordnanceShop.getItemDiscount().containsKey(item.index)){
                item.discount = ordnanceShop.getItemDiscount().get(item.index);
            }
            int itemCount = 0;
            if(ordnanceShop.getShopItemNums().containsKey(item.index)){
                itemCount = ordnanceShop.getShopItemNums().get(item.index);
            }
            item.leftCount = itemCount < 0?0:itemCount;
            response.shopItems.add(item);
        }
        
        for(Entry<Integer, Integer> userItem:ordnanceShop.getUserBuyItems().entrySet()){
            TowerDefenceItemConf conf = TowerDefenceConfManager.getInstance().getTowerDefenceItemConf(userItem.getKey());
            if(conf == null){
                continue;
            }
            ViewEndlessOrdnanceUserItem item = new ViewEndlessOrdnanceUserItem();
            item.id = userItem.getKey();
            item.gid = conf.getGid();
            item.level = conf.getLevel();
            item.count = userItem.getValue();
            response.userItems.add(item);
        }
        return response;
    }
    
    @RPCMethodAnnotation
    public RPCRefreshEndlessOrdnanceShop.Response refreshEndlessOrdnanceShop(RequestContext context, RPCRefreshEndlessOrdnanceShop.Request request){
        UserInfo user = context.getUser();
        
        RPCRefreshEndlessOrdnanceShop.Response response = new RPCRefreshEndlessOrdnanceShop.Response();
        UserEndlessOrdnanceShop ordnanceShop = TowerDefenceService.instance.findEndlessOrdnanceShop(user.getId());
        Assertion.notNull(ordnanceShop, "UserEndlessOrdnanceShop is null userId :%d", user.getId());
        
        int cost = TowerDefenceConfManager.getInstance().getRefreshCost(ordnanceShop.getRefreshIndex());
        Assertion.isTrue(user.getMojoAndFreeMojo() >= cost, RPCErrorType.ErrorDataError, "user %d use item cost mojo not enough error", user.getId());
        RewardService.getInstance().pay(user, GlobalType.mojo.id(), cost); // 扣Mojo
        ordnanceShop.refresh(ordnanceShop.getRefreshIndex());
        ordnanceShop.setRefreshIndex(ordnanceShop.getRefreshIndex() + 1);
        ordnanceShop.setLastResetTime(Time.startOfDay(Time.nowLong()));
        TowerDefenceService.instance.updateEndlessOrdnanceShop(ordnanceShop);
        
        UserEndlessOrdnanceRefreshLog log = new UserEndlessOrdnanceRefreshLog();
        log.setUserId(user.getId());
        log.setCost(cost);
        log.setRefreshIndex(ordnanceShop.getRefreshIndex());
        log.setRefreshTime(Time.nowInt());
        TowerDefenceService.instance.createLog(log);
        
        response.refreshCount = ordnanceShop.getRefreshIndex();
        for(Entry<Integer, Integer> shopItem:ordnanceShop.getShopItems().entrySet()){
            TowerDefenceItemConf conf = TowerDefenceConfManager.getInstance().getTowerDefenceItemConf(shopItem.getValue());
            if(conf == null){
                continue;
            }
            ViewEndlessOrdnanceShopItem item = new ViewEndlessOrdnanceShopItem();
            item.index = shopItem.getKey();
            item.id = shopItem.getValue();
            item.gid = conf.getGid();
            item.level = conf.getLevel();
            item.price = conf.getPrice();
            item.discount = 0;
            if(ordnanceShop.getItemDiscount().containsKey(item.index)){
                item.discount = ordnanceShop.getItemDiscount().get(item.index);
            }
            int itemCount = 0;
            if(ordnanceShop.getShopItemNums().containsKey(item.index)){
                itemCount = ordnanceShop.getShopItemNums().get(item.index);
            }
            item.leftCount = itemCount < 0?0:itemCount;
            response.shopItems.add(item);
        }
        
        for(Entry<Integer, Integer> userItem:ordnanceShop.getUserBuyItems().entrySet()){
            TowerDefenceItemConf conf = TowerDefenceConfManager.getInstance().getTowerDefenceItemConf(userItem.getKey());
            if(conf == null){
                continue;
            }
            ViewEndlessOrdnanceUserItem item = new ViewEndlessOrdnanceUserItem();
            item.id = userItem.getKey();
            item.gid = conf.getGid();
            item.level = conf.getLevel();
            item.count = userItem.getValue();
            response.userItems.add(item);
        }
        return response;
    }
    
    @RPCMethodAnnotation
    public RPCBuyEndlessOrdnanceShop.Response buyEndlessOrdnanceShop(RequestContext context, RPCBuyEndlessOrdnanceShop.Request request){
        UserInfo user = context.getUser();
        RPCBuyEndlessOrdnanceShop.Response response = new RPCBuyEndlessOrdnanceShop.Response();
        UserEndlessOrdnanceShop ordnanceShop = TowerDefenceService.instance.findEndlessOrdnanceShop(user.getId());
        Assertion.notNull(ordnanceShop, "UserEndlessOrdnanceShop is null userId :%d", user.getId());
        Assertion.isTrue(ordnanceShop.getShopItems().containsKey(request.index), RPCErrorType.ErrorDataError, "user %d userItem %d not exist", user.getId(),request.index);
        int leftCount = 0;
        if(ordnanceShop.getShopItemNums().containsKey(request.index)){
            leftCount = ordnanceShop.getShopItemNums().get(request.index);
        } 
        Assertion.isTrue(leftCount > 0, RPCErrorType.ErrorDataError, "user %d userItem %d not enough", user.getId(),request.index);
        
        int id = ordnanceShop.getShopItems().get(request.index);
        TowerDefenceItemConf itemConf = TowerDefenceConfManager.getInstance().getTowerDefenceItemConf(id);
        Assertion.notNull(itemConf, RPCErrorType.ErrorDataError, "TowerDefenceItemConf is null id :%d", id);
        float disc = 0;
        if(ordnanceShop.getItemDiscount().containsKey(request.index)){
            disc = ordnanceShop.getItemDiscount().get(request.index);
        }
        float cost = itemConf.getPrice()*(1.0f-disc/100);
        cost = Math.round(cost);
        Assertion.isTrue(user.getMojoAndFreeMojo() >= cost, RPCErrorType.ErrorDataError, "user %d use item cost mojo not enough error", user.getId());
        RewardService.getInstance().pay(user, GlobalType.mojo.id(), (int) cost); // 扣Mojo
        ordnanceShop.getShopItemNums().put(request.index, leftCount<=0?0:leftCount-1);
        int oldUserNum = 0;
        if(ordnanceShop.getUserBuyItems().containsKey(id)){
            oldUserNum = ordnanceShop.getUserBuyItems().get(id);
        }
        ordnanceShop.getUserBuyItems().put(id, oldUserNum+1);
        TowerDefenceService.instance.updateEndlessOrdnanceShop(ordnanceShop);
        
        UserEndlessOrdnanceBuyLog log = new UserEndlessOrdnanceBuyLog();
        log.setUserId(user.getId());
        log.setCost((int) cost);
        log.setItemId(itemConf.getId());
        log.setBuyTime(Time.nowInt());
        TowerDefenceService.instance.createLog(log);
        
        for(Entry<Integer, Integer> shopItem:ordnanceShop.getShopItems().entrySet()){
            TowerDefenceItemConf conf = TowerDefenceConfManager.getInstance().getTowerDefenceItemConf(shopItem.getValue());
            if(conf == null){
                continue;
            }
            ViewEndlessOrdnanceShopItem item = new ViewEndlessOrdnanceShopItem();
            item.index = shopItem.getKey();
            item.id = shopItem.getValue();
            item.gid = conf.getGid();
            item.level = conf.getLevel();
            item.price = conf.getPrice();
            item.discount = 0;
            if(ordnanceShop.getItemDiscount().containsKey(item.index)){
                item.discount = ordnanceShop.getItemDiscount().get(item.index);
            }
            int itemCount = 0;
            if(ordnanceShop.getShopItemNums().containsKey(item.index)){
                itemCount = ordnanceShop.getShopItemNums().get(item.index);
            }
            item.leftCount = itemCount < 0?0:itemCount;
            response.shopItems.add(item);
        }
        
        for(Entry<Integer, Integer> userItem:ordnanceShop.getUserBuyItems().entrySet()){
            TowerDefenceItemConf conf = TowerDefenceConfManager.getInstance().getTowerDefenceItemConf(userItem.getKey());
            if(conf == null){
                continue;
            }
            ViewEndlessOrdnanceUserItem item = new ViewEndlessOrdnanceUserItem();
            item.id = userItem.getKey();
            item.gid = conf.getGid();
            item.level = conf.getLevel();
            item.count = userItem.getValue();
            response.userItems.add(item);
        }
        return response;
    }
}
