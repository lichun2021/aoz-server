package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.DiligenceType;
import com.camelgames.doomsdayserver.GameEnums.RealmTaskType;
import com.camelgames.doomsdayserver.ServerEnums.BattlePassTaskType;
import com.camelgames.doomsdayserver.ServerEnums.DailyTaskType;
import com.camelgames.doomsdayserver.ServerEnums.NewBattlePassTaskType;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.MonthCardShop;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserSeaShop;
import com.camelgames.doomsdayserver.bean.UserSeaShop2;
import com.camelgames.doomsdayserver.bean.UserShopin;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityService;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.MonthCardShopConf;
import com.camelgames.doomsdayserver.configs.SeaBuyConf;
import com.camelgames.doomsdayserver.configs.SeaBuyConf2;
import com.camelgames.doomsdayserver.configs.SeaExchangeConf;
import com.camelgames.doomsdayserver.configs.SeaSellConf;
import com.camelgames.doomsdayserver.configs.SeaSellConf2;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBuyHotSaleItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBuyItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetHotSaleList;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCMonthCardShopBuy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCMonthCardShopInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSeaShopBuy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSeaShopBuy2;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSeaShopExchange;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSeaShopInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSeaShopInfo2;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSeaShopSell;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSeaShopSell2;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCShopinBuy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCShopinInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSynthesisItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUseItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUseItemOneKey;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHotSaleItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSeaBuyItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSeaExchangeItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSeaSellItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSeaSellItem2;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.BattlePassService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.ExpeditionWarPrepareService;
import com.camelgames.doomsdayserver.service.FadeCardService;
import com.camelgames.doomsdayserver.service.NewBattlePassService;
import com.camelgames.doomsdayserver.service.PaymentService;
import com.camelgames.doomsdayserver.service.RandomTaskService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UserDailyTaskService;
import com.camelgames.doomsdayserver.service.UserDiligenceService;
import com.camelgames.doomsdayserver.service.UserIconService;
import com.camelgames.doomsdayserver.service.UserRealmExciteService;
import com.camelgames.doomsdayserver.service.UserRealmTaskService;
import com.camelgames.doomsdayserver.service.UserSeaShopService;
import com.camelgames.doomsdayserver.service.UserSeaShopService2;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.doomsdayserver.service.activity.common.HotSaleManager;
import com.camelgames.doomsdayserver.service.blackfriday.ConnectLineActivityService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;

@RPCAnnotation
public class ItemHandler {

    @RPCMethodAnnotation
    public RPCUseItem.Response useItem(RequestContext context, RPCUseItem.Request request) {
        Object resultStr = null;
        UserInfo user = context.getUser();
        if (request.gid == GlobalType.itemProtect.id()) {
            MapNodeManager.getInstance().lockUser(user.getId());
        }
        if (StringUtil.isNullOrTrimEmpty(request.extData)) {
            resultStr = ItemService.instance.useItemBatch(user, request.useMojo, request.gid, request.level, request.count);
        } else {
            resultStr = ItemService.instance.useItemBatch(user, request.useMojo, request.gid, request.level, request.count, request.extData);
        }
        // 限时头像框可以兑换成金币，此时不需要自动佩戴
        boolean needChangeIconBox = true;
        if (GlobalType.isIconBoxSkin(request.gid) && resultStr != null) {
            if (resultStr instanceof List && ((List)resultStr).get(0) instanceof Reward) {
                needChangeIconBox = false;
            }
        }
        if (GlobalType.isIconBoxSkin(request.gid) && needChangeIconBox) { // 头像框直接佩戴上，AccountHandler.setIconBox
            List<CityBuff> buffs = CityBuffService.instance.findByOwnerId(CityBuff.class, user.getId());
            boolean setDefault = false;
            for (CityBuff buff : buffs) {
                if (GlobalType.isIconBoxSkin(buff.getGid()) && buff.getGid() == request.gid) {
                    buff.setDefaultSkin(true);
                    setDefault = true;
                    CityBuffService.instance.update(buff);
                    UserIconService.instance.removeIconBoxTip(user.getId(), request.gid);
                }
            }
            if (setDefault) {
                for (CityBuff buff : buffs) {
                    if (GlobalType.isIconBoxSkin(buff.getGid()) && buff.getGid() != request.gid && buff.isDefaultSkin()) {
                        buff.setDefaultSkin(false);
                        CityBuffService.instance.update(buff);
                    }
                }
            }
            WorldUserManager.getInstance().refreshUser(user.getId());
            CommonResponse.updateUserSimpleView(user.getId());
        }
        RPCUseItem.Response response = new RPCUseItem.Response();
        if (resultStr != null)
            response.extData = resultStr;
        return response;
    }

    @RPCMethodAnnotation
    public RPCUseItemOneKey.Response useItemOneKey(RequestContext context, RPCUseItemOneKey.Request request) {
        UserInfo user = context.getUser();

        RPCUseItemOneKey.Response response = new RPCUseItemOneKey.Response();
        response.extData = ItemService.instance.useItems(user, request.items);
        return response;
    }

    @RPCMethodAnnotation
    public void buyItem(RequestContext context, RPCBuyItem.Request request) {
        Assertion.isTrue(ItemService.instance.canBuy(request.gid, request.level), RPCErrorType.ErrorDataError, "item [%d, %d] can not buy", request.gid, request.level);
        ItemService.instance.buyItem(context.getUser(), request.gid, request.level, request.count);
    }

    @RPCMethodAnnotation
    public void buyHotSaleItem(RequestContext context, RPCBuyHotSaleItem.Request request) {
        HotSaleManager.instance.buyHotSaleItem(context.getUser(), request.activityId, request.itemId, request.buyCount);
    }

    @RPCMethodAnnotation
    public RPCGetHotSaleList.Response getHotSaleList(RequestContext context, RPCGetHotSaleList.Request request) {
        List<ViewHotSaleItem> list = HotSaleManager.instance.getUserHotSaleItemViewList(context.getUser());
        RPCGetHotSaleList.Response response = new RPCGetHotSaleList.Response();
        response.items = list;
        return response;
    }

    @RPCMethodAnnotation
    public RPCSeaShopInfo.Response seaShopInfo(RequestContext context, RPCSeaShopInfo.Request request) {
        UserInfo user = context.getUser();

        UserSeaShop shop = UserSeaShopService.instance.findUserSeaShop(user.getId());

        if (request.reset != null && request.reset) { // 重置
            UserSeaShopService.instance.refresh(shop);
            int mojo = UserSeaShopService.instance.getResetMojo(user.getId());
            Assertion.isTrue(shop.getResetTimes() < GlobalConf.instance.getSeaShopRefreshTimeLimit(), RPCErrorType.ErrorDataError, "user %d sea shop refresh times %d ", user.getId(), shop
                    .getResetTimes());
            shop.resetShop();
            UserSeaShopService.instance.update(shop);

            RewardService.getInstance().pay(user, GlobalType.mojo.id(), mojo);
        } else {
            UserSeaShopService.instance.refresh(shop);
        }

        List<ViewSeaBuyItem> buyItems = Lists.newArrayList();
        for (int buyId : shop.getShopBuy()) {
            SeaBuyConf conf = ConfigManager.getInstance().getSeaBuyConfMap().get(buyId);
            if (conf != null) {
                ViewSeaBuyItem view = new ViewSeaBuyItem();
                view.id = conf.getId();
                view.gid = conf.getGid();
                view.level = conf.getLevel();
                view.count = conf.getCount();
                view.priceGid = conf.getPriceGid();
                view.curPrice = conf.getCurPrice();
                view.oldPrice = conf.getOldPrice();
                view.buy = shop.isBuy(buyId) ? 1 : 0;

                buyItems.add(view);
            }
        }

        List<ViewSeaSellItem> sellItems = Lists.newArrayList();
        for (int sellId : shop.getShopSell()) {
            SeaSellConf conf = ConfigManager.getInstance().getSeaSellConfMap().get(sellId);
            if (conf != null) {
                ViewSeaSellItem view = new ViewSeaSellItem();
                view.id = conf.getId();
                view.gid = conf.getGid();
                view.level = conf.getLevel();
                view.count = conf.getCount();
                view.price = conf.getBeck();
                view.volatility = conf.getQuality();
                view.buy = shop.isSell(sellId) ? 1 : 0;

                sellItems.add(view);
            }
        }
        
        List<ViewSeaExchangeItem> exchangeItems = Lists.newArrayList();
        for (int id : shop.getShopExchange()) {
            SeaExchangeConf conf = ConfigManager.getInstance().getSeaExchangeConfMap().get(id);
            if (conf != null) {
                ViewSeaExchangeItem view = new ViewSeaExchangeItem();
                view.id = id;
                view.exchangeTargetItem = conf.getTargetItem();
                view.exchangeItems = conf.getFromItem();
                view.exchanged = shop.getUserExchange().contains(id);
                exchangeItems.add(view);
            }
        }

        CommonResponse.getUpdate(user.getId()).seaShopRefresh = 0;

        RPCSeaShopInfo.Response response = new RPCSeaShopInfo.Response();
        response.timeLeft = (int)(shop.getNextRefreshTime() / 1000);
        response.buyItems = buyItems;
        response.sellItems = sellItems;
        response.exchangeItem = exchangeItems;
        response.resetMojo = UserSeaShopService.instance.getResetMojo(user.getId());
        response.leftRefreshTimes = GlobalConf.instance.getSeaShopRefreshTimeLimit() - shop.getResetTimes();
        return response;
    }

    @RPCMethodAnnotation
    public void seaShopSell(RequestContext context, RPCSeaShopSell.Request request) {
        Integer sellId = request.id;
        if (sellId != null) {
            UserInfo user = context.getUser();

            UserSeaShop shop = UserSeaShopService.instance.findUserSeaShop(user.getId());

            Assertion.isFalse(shop.isSell(sellId), RPCErrorType.ErrorDataError, "user %d sea shop cannot sell %d twice", user.getId(), sellId);
            Assertion.isTrue(shop.getShopSell().contains(sellId), RPCErrorType.ErrorDataError, "user %d sea shop cannot sell %d, it's not exists", user.getId(), sellId);

            SeaSellConf conf = ConfigManager.getInstance().getSeaSellConfMap().get(sellId);
            Assertion.notNull(conf, RPCErrorType.ErrorDataError, "sea sell config error", sellId);

            RewardService.getInstance().giveReward(user, GlobalType.beck.id(), conf.getBeck());
            RewardService.getInstance().pay(user, conf.getGid(), conf.getCount(), conf.getLevel());

            shop.sell(sellId);
            UserSeaShopService.instance.update(shop);

            RandomTaskService.instance.recordSellInSeaShop(user.getId());
            UserDailyTaskService.instance.record(user, DailyTaskType.SeaShopBusiness, 1);
//            UserDiligenceService.instance.record(user.getId(), DiligenceType.BlackShopAction, conf.getBeck());
//            UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.SeaShopSell, 1);
        }
    }

    @RPCMethodAnnotation
    public void seaShopBuy(RequestContext context, RPCSeaShopBuy.Request request) {
        Integer buyId = request.id;
        if (buyId != null) {
            UserInfo user = context.getUser();

            UserSeaShop shop = UserSeaShopService.instance.findUserSeaShop(user.getId());
            Assertion.isFalse(shop.isBuy(buyId), RPCErrorType.ErrorDataError, "user %d sea shop cannot buy %d twice", user.getId(), buyId);
            Assertion.isTrue(shop.getShopBuy().contains(buyId), RPCErrorType.ErrorDataError, "user %d sea shop cannot buy %d, it's not exists", user.getId(), buyId);

            SeaBuyConf conf = ConfigManager.getInstance().getSeaBuyConfMap().get(buyId);
            Assertion.notNull(conf, RPCErrorType.ErrorDataError, "sea buy config error , %d", buyId);

            RewardService.getInstance().pay(user, conf.getPriceGid(), conf.getCurPrice());

            RewardService.getInstance().giveReward(user, conf.getGid(), conf.getCount(), conf.getLevel());

            shop.buy(buyId);

            UserSeaShopService.instance.update(shop);

            RandomTaskService.instance.recordBuyInSeaShop(user.getId());
            UserRealmTaskService.instance.recordLog(user.getId(), RealmTaskType.SeaShop, 1);
            UserRealmExciteService.instance.recordSeaShopBuy(user.getId());
            if (conf.getPriceGid() == GlobalType.beck.id() || conf.getPriceGid() == GlobalType.mojo.id()) {
                UserDiligenceService.instance.record(user.getId(), DiligenceType.BlackShopAction, conf.getCurPrice());
            }

            UserDailyTaskService.instance.record(user, DailyTaskType.SeaShopBusiness, 1);

        }
    }
    
    @RPCMethodAnnotation
    public RPCSeaShopInfo2.Response seaShopInfo2(RequestContext context, RPCSeaShopInfo2.Request request) {
        UserInfo user = context.getUser();

        UserSeaShop2 shop = UserSeaShopService2.instance.findUserSeaShop(user.getId());

        if (request.reset != null && request.reset) { // 重置
            UserSeaShopService2.instance.refresh(shop);
            int mojo = UserSeaShopService2.instance.getResetMojo(user.getId());
            Assertion.isTrue(shop.getResetTimes() < GlobalConf.instance.getZCoinShopRefreshTimeLimit(), RPCErrorType.ErrorDataError, "user %d sea shop refresh times %d ", user.getId(), shop
                    .getResetTimes());
            shop.resetShop();
            UserSeaShopService2.instance.update(shop);

            RewardService.getInstance().pay(user, GlobalType.mojo.id(), mojo);
        } else {
            UserSeaShopService2.instance.refresh(shop);
        }

        List<ViewSeaBuyItem> buyItems = Lists.newArrayList();
        for (int buyId : shop.getShopBuy()) {
            SeaBuyConf2 conf = ConfigManager.getInstance().getSeaBuyConfMap2().get(buyId);
            if (conf != null) {
                ViewSeaBuyItem view = new ViewSeaBuyItem();
                view.id = conf.getId();
                view.gid = conf.getGid();
                view.level = conf.getLevel();
                view.count = conf.getCount();
                view.priceGid = conf.getPriceGid();
                view.curPrice = conf.getCurPrice();
                view.oldPrice = conf.getOldPrice();
                view.buy = shop.isBuy(buyId) ? 1 : 0;

                buyItems.add(view);
            }
        }

        List<ViewSeaSellItem2> sellItems = Lists.newArrayList();
        
        for (SeaSellConf2 conf : ConfigManager.getInstance().getSeaSellConfMap2().values()) {
            ViewSeaSellItem2 view = new ViewSeaSellItem2();
            view.id = conf.getId();
            view.gid = conf.getGid();
            view.level = conf.getLevel();
            view.count = conf.getCount();
            view.price = conf.getZcoin();
            view.volatility = conf.getQuality();
            view.pos = conf.getPos();

            sellItems.add(view);
        }

        CommonResponse.getUpdate(user.getId()).seaShopRefresh2 = 0;

        RPCSeaShopInfo2.Response response = new RPCSeaShopInfo2.Response();
        response.timeLeft = (int)(shop.getNextRefreshTime() / 1000);
        response.buyItems = buyItems;
        response.sellItems = sellItems;
        response.resetMojo = UserSeaShopService2.instance.getResetMojo(user.getId());
        response.leftRefreshTimes = GlobalConf.instance.getZCoinShopRefreshTimeLimit() - shop.getResetTimes();
        return response;
    }
    

    @RPCMethodAnnotation
    public void seaShopBuy2(RequestContext context, RPCSeaShopBuy2.Request request) {
        Integer buyId = request.id;
        if (buyId != null) {
            UserInfo user = context.getUser();

            UserSeaShop2 shop = UserSeaShopService2.instance.findUserSeaShop(user.getId());
            Assertion.isFalse(shop.isBuy(buyId), RPCErrorType.ErrorDataError, "user %d sea shop cannot buy %d twice", user.getId(), buyId);
            Assertion.isTrue(shop.getShopBuy().contains(buyId), RPCErrorType.ErrorDataError, "user %d sea shop cannot buy %d, it's not exists", user.getId(), buyId);

            SeaBuyConf2 conf = ConfigManager.getInstance().getSeaBuyConfMap2().get(buyId);
            Assertion.notNull(conf, RPCErrorType.ErrorDataError, "sea buy config error , %d", buyId);

            RewardService.getInstance().pay(user, conf.getPriceGid(), conf.getCurPrice());

            RewardService.getInstance().giveReward(user, conf.getGid(), conf.getCount(), conf.getLevel());

            shop.buy(buyId);

            UserSeaShopService2.instance.update(shop);
            UserSeaShopService2.instance.logOperateSeaShop2Op(user.getId(), conf.getGid(), conf.getLevel(), conf.getCount(), conf.getCurPrice(),1);
            UserSeaShopService2.instance.addSeaShop2BuyLog(conf,user.getId());
            
            UserDailyTaskService.instance.record(user, DailyTaskType.ZcoinBusiness, 1);
            NewBattlePassService.instance.asynRecord(user, NewBattlePassTaskType.ExchangeGood, 1);
        }
    }
    
    @RPCMethodAnnotation
    public void seaShopSell2(RequestContext context, RPCSeaShopSell2.Request request) {
        Integer sellId = request.id;
        if (sellId != null) {
            UserInfo user = context.getUser();

            UserSeaShop2 shop = UserSeaShopService2.instance.findUserSeaShop(user.getId());
            
            Assertion.isTrue(request.count > 0, RPCErrorType.ErrorDataError, "user %d sea shop count error %d", user.getId(), request.count);

            SeaSellConf2 conf = ConfigManager.getInstance().getSeaSellConfMap2().get(sellId);
            Assertion.notNull(conf, RPCErrorType.ErrorDataError, "sea sell config error", sellId);

            RewardService.getInstance().pay(user, conf.getGid(), conf.getCount()*request.count, conf.getLevel());
            RewardService.getInstance().giveReward(user, GlobalType.zcoin.id(), conf.getZcoin()*request.count);
            
            UserSeaShopService2.instance.logOperateSeaShop2Op(user.getId(), conf.getGid(), conf.getLevel(), conf.getCount()*request.count, conf.getZcoin()*request.count,2);
//            shop.sell(sellId);
            UserSeaShopService2.instance.update(shop);
            UserDailyTaskService.instance.record(user, DailyTaskType.ZcoinBusiness, 1);
        }
    }

    @RPCMethodAnnotation
    public RPCSynthesisItem.Response synthesisItem(RequestContext context, RPCSynthesisItem.Request request) {
        UserInfo user = context.getUser();
        ItemInfo item = ItemService.instance.getItem(user.getId(), request.gid, request.level);
        Assertion.isTrue(item != null && item.getCount() >= request.count, RPCErrorType.ErrorDataError, "item %d, level %d not enough %d", request.gid, request.level, request.count);
        Assertion.isTrue(0 < request.count && request.count <= 10000, RPCErrorType.ErrorDataError, "count is greater than 1000");
        ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(request.gid, request.level);
        Assertion.notNull(conf, "ItemLevelConf Gid : %d     Level: %d not exist", RPCErrorType.ErrorDataError, request.gid, request.level);
        Assertion.isTrue(conf.getFragGid() > 0, RPCErrorType.ErrorDataError, "");
        int addCount = request.count / conf.getFragCount();
        RewardService.getInstance().pay(user, request.gid, addCount * conf.getFragCount(), request.level);
        RewardService.getInstance().giveReward(user, conf.getFragGid(), addCount, conf.getFragLevel());
        RPCSynthesisItem.Response resp = new RPCSynthesisItem.Response();
        resp.reward.add(new Reward(conf.getFragGid(), conf.getFragLevel(), addCount));
        return resp;
    }

    @RPCMethodAnnotation
    public void seaShopExchange(RequestContext context, RPCSeaShopExchange.Request request) {
        Integer exchangeId = request.id;
        UserInfo user = context.getUser();
        Assertion.notNull(exchangeId, RPCErrorType.ErrorDataError, "user %d sea shop cannot exchange %d it's not exists", user.getId(), exchangeId);

        UserSeaShop shop = UserSeaShopService.instance.findUserSeaShop(user.getId());

        Assertion.isTrue(shop.getShopExchange().contains(exchangeId), RPCErrorType.ErrorDataError, "user %d sea shop cannot exchange %d it's not exists", user.getId(), exchangeId);
        Assertion.isFalse(shop.getUserExchange().contains(exchangeId), RPCErrorType.ErrorDataError, "user %d sea shop cannot sell %d, twice", user.getId(), exchangeId);

        SeaExchangeConf conf = ConfigManager.getInstance().getSeaExchangeConfMap().get(exchangeId);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "sea exchange config error", exchangeId);

        RewardService.getInstance().giveReward(user, conf.getTargetItem());
        RewardService.getInstance().pay(user, conf.getFromItem());

        shop.exchange(exchangeId);
        UserSeaShopService.instance.update(shop);
        UserDailyTaskService.instance.record(user, DailyTaskType.SeaShopBusiness, 1);
    }

    @RPCMethodAnnotation
    public RPCMonthCardShopInfo.Response monthcardShopInfo(RequestContext context, RPCMonthCardShopInfo.Request request) {
        UserInfo user = context.getUser();
        MonthCardShop shop = UserSeaShopService.instance.tryRefreshMonthCardShop(user.getId());
        List<ViewSeaBuyItem> items = Lists.newArrayList();
        for (int buyId : shop.getSell()) {
            MonthCardShopConf conf = ConfigManager.getInstance().getMonthCardShopConfMap().get(buyId);
            if (conf == null)
                continue;
            ViewSeaBuyItem view = new ViewSeaBuyItem();
            view.id = conf.getId();
            view.gid = conf.getGid();
            view.level = conf.getLevel();
            view.count = conf.getCount();
            view.priceGid = GlobalType.mojo.id();
            view.curPrice = conf.getNewPrice();
            view.oldPrice = conf.getOldPrice();
            view.buy = shop.getBuy().contains(buyId) ? 1 : 0;
            items.add(view);
        }
        RPCMonthCardShopInfo.Response resp = new RPCMonthCardShopInfo.Response();
        resp.items = items;
        resp.leftRefreshTimes = shop.getRefreshTimeLeft();
        return resp;
    }

    @RPCMethodAnnotation
    public void monthcardShopBuy(RequestContext context, RPCMonthCardShopBuy.Request request) {
        UserInfo user = context.getUser();

        int itemId = request.id;

        Assertion.isTrue(PaymentService.instance.hasMonthCard(user.getId()) || FadeCardService.instance.hasFadeCard(user.getId()), RPCErrorType.ErrorDataError, "user %d has no mothcard", user
                .getId());

        MonthCardShop shop = UserSeaShopService.instance.tryRefreshMonthCardShop(user.getId());
        Assertion.isTrue(shop.getSell().contains(itemId), RPCErrorType.ErrorDataError, "user %d monthcard_shop item %d not for sell", user.getId(), itemId);
        Assertion.isFalse(shop.getBuy().contains(itemId), RPCErrorType.ErrorDataError, "user %d monthcard_shop item %d has been sold", user.getId(), itemId);

        MonthCardShopConf conf = ConfigManager.getInstance().getMonthCardShopConfMap().get(itemId);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "user %d monthcard_shop item %d not exists", user.getId(), itemId);

        RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), conf.getNewPrice());
        RewardService.getInstance().giveReward(user, conf.getGid(), conf.getCount(), conf.getLevel());

        shop.buy(itemId);
        UserSeaShopService.instance.updateMonthCardShop(shop);
    }

    @RPCMethodAnnotation
    public RPCShopinInfo.Response shopinInfo(RequestContext context, RPCShopinInfo.Request request) {
        UserInfo user = context.getUser();
        UserSeaShopService.instance.tryRefreshUserShopin(user);

        UserShopin shopin = UserSeaShopService.instance.findUserShopin(user.getId());
        Assertion.notNull(shopin, RPCErrorType.ErrorDataError, "user %d shopin store building level not enough", user.getId());

        RPCShopinInfo.Response resp = new RPCShopinInfo.Response();
        resp.leftRefreshTime = (int) (Math.max(0, (Time.startOfDay(Time.nowLong()) + Time.Day - Time.nowLong())) / Time.Second);
        resp.shop = UserSeaShopService.instance.createViewShopin(user.getId());
        return resp;
    }

    @RPCMethodAnnotation
    public RPCShopinBuy.Response shopinBuy(RequestContext context, RPCShopinBuy.Request request) {
        UserInfo user = context.getUser();

        UserShopin shopin = UserSeaShopService.instance.findUserShopin(user.getId());
        Assertion.notNull(shopin, RPCErrorType.ErrorDataError, "user %d store building level not enough", user.getId());
        Assertion.isTrue(shopin.getTotalNum() > 0, RPCErrorType.ErrorDataError, "user %d shopin alreay buy max limit times", user.getId());

        int prices = shopin.getResPrices(request.gid);
        int count = shopin.getResAmount(request.gid);

        List<Reward> normalRewards = Lists.newArrayList();
        normalRewards.add(new Reward(request.gid, count));

        int crit = 0;
        if (prices > 0) {
            RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), prices);
            crit = UserSeaShopService.instance.randomShopinCritRatio(GlobalConf.instance.getShopinCritMojo());
        } else {
            Assertion.isTrue(shopin.getFreeNum() >= 0, RPCErrorType.ErrorDataError, "user %d shopin alreay buy all free num", user.getId());
            crit = UserSeaShopService.instance.randomShopinCritRatio(GlobalConf.instance.getShopinCritFree());
        }

        List<Reward> critRewards = Lists.newArrayList();
        if (crit > 0) {
            critRewards.add(new Reward(request.gid, count * crit));
        }

        List<Reward> extraRewards = Lists.newArrayList();
        int extra = UserSeaShopService.instance.randomShopinCritRatio(GlobalConf.instance.getShopinCritExtra());
        if (extra > 0) {
            RandomElementFactory<Reward> fact = new RandomElementFactory<Reward>();
            for (int idx = 0; idx < GlobalConf.instance.getShopinCritExtraReward().size(); idx += 4) {
                int g = GlobalConf.instance.getShopinCritExtraReward().get(idx);
                int l = GlobalConf.instance.getShopinCritExtraReward().get(idx + 1);
                int c = GlobalConf.instance.getShopinCritExtraReward().get(idx + 2);
                int prob = GlobalConf.instance.getShopinCritExtraReward().get(idx + 3);

                fact.add(new Reward(g, l, c), prob);
            }
            for (int c = 0; c < extra; c++) {
                extraRewards.add(fact.get());
            }
        }

        List<Reward> totalRewards = Lists.newArrayList();
        totalRewards = RewardUtil.combine(totalRewards, normalRewards);
        totalRewards = RewardUtil.combine(totalRewards, critRewards);
        totalRewards = RewardUtil.combine(totalRewards, extraRewards);
        RewardService.getInstance().giveRewards(user, totalRewards);

        shopin.buyRes(request.gid);
        UserSeaShopService.instance.updateUserShopin(shopin);

        UserSeaShopService.instance.addShopinLog(user.getId(), prices, totalRewards);

        CommonResponse.getUpdate(user.getId()).freeShopinTimes = UserSeaShopService.instance.getShopinFreeTimes(user.getId());
        RPCShopinBuy.Response resp = new RPCShopinBuy.Response();
        resp.shop = UserSeaShopService.instance.createViewShopin(user.getId());
        resp.crit = crit + 1;
        resp.normalRewards = normalRewards;
        if (extraRewards.size() > 0) {
            resp.extraRewards = extraRewards;
        }
        BattlePassService.instance.asynRecord(user, BattlePassTaskType.ResourceSale, 1);
        //连线记录资源特卖次数
        ConnectLineActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.RESOURCE_SPECIAL_SALE.id(), 1);

        //新手活动合集
        AcClActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.RESOURCE_SPECIAL_SALE.id(), 1);
        BuildActivityService.instance.recordTask(user.getId(), TaskTypeEnum.RESOURCE_SPECIAL_SALE, 1);
        ExpeditionWarPrepareService.instance.recordPrepareTask(user.getId(), TaskTypeEnum.RESOURCE_SPECIAL_SALE, 1);
        return resp;
    }

}
