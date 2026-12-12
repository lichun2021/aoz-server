package com.camelgames.doomsdayserver.configs;

import com.camelgames.ChannelUtil;
import com.camelgames.doomsdayserver.GameEnums.ActivityStatus;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.PaymentType;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.PackagePaymentConf.PackagePaymentConfGroup;
import com.camelgames.doomsdayserver.configs.actcollectionfornewuser.AcCumuLoginPaymentConf;
import com.camelgames.doomsdayserver.configs.blackfriday.BigHitPaymentConf;
import com.camelgames.doomsdayserver.configs.blackfriday.CumuLoginPaymentConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.schedule.PaymentCheckStatusEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.PaymentService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.OpenCustomActivityManager;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class PaymentConfManager extends ActivityManager {
    public static PaymentConfManager instance;
    private Map<String, List<MojoPaymentConf>> mojoPaymentChannelMap = Maps.newConcurrentMap();
    private Map<String, MojoPaymentConf> mojoPaymentConfMap = Maps.newConcurrentMap();
    private Map<String, Map<Integer, PackagePaymentConfGroup>> packagePaymentChannelMap = Maps.newConcurrentMap();
    private Map<String, PackagePaymentConf> packagePaymentConfMap = Maps.newConcurrentMap();
    private Map<String, MonthCardConf> monthCardConfChannel = Maps.newConcurrentMap();
    private Map<String, MonthCardConf> monthCardConfMap = Maps.newConcurrentMap();
    private Map<Integer, MonthCardConf> monthCardConfGid = Maps.newConcurrentMap();
    private Map<Long, ActivityBaseConf> activityConfs = Maps.newConcurrentMap();
    private Map<String, PaymentConf> fundChannelMap = Maps.newConcurrentMap();
    private Map<String, PaymentConf> fundConfMap = Maps.newConcurrentMap();

    private Map<String, List<WeekCardConf>> weekCardConfChannel = Maps.newConcurrentMap();
    private Map<String, WeekCardConf> weekCardConfMap = Maps.newConcurrentMap();
    private Map<Integer, List<WeekCardConf>> weekCardConfType = Maps.newConcurrentMap();
    private Map<Integer, WeekCardConf> weekCardConfGid = Maps.newConcurrentMap();

    private Map<String, List<FadeCardConf>> fadeCardConfChannel = Maps.newConcurrentMap();
    private Map<String, FadeCardConf> fadeCardConfMap = Maps.newConcurrentMap();
    private Map<Integer, List<FadeCardConf>> fadeCardConfType = Maps.newConcurrentMap();
    private Map<Integer, FadeCardConf> fadeCardConfGid = Maps.newConcurrentMap();

    private Map<String, BattlePassCardConf> battlePassCardConfChannel = Maps.newConcurrentMap();
    private Map<String, BattlePassCardConf> battlePassCardConfMap = Maps.newConcurrentMap();

    private Map<String, NewBattlePassCardConf> newBattlePassCardConfChannel = Maps.newConcurrentMap();
    private Map<String, NewBattlePassCardConf> newBattlePassCardConfMap = Maps.newConcurrentMap();

    private Map<String, HandOfMidasConf> handOfMidasConfChannelMap = Maps.newConcurrentMap();
    private Map<String, HandOfMidasConf> handOfMidasConfMap = Maps.newConcurrentMap();
    private Map<Integer, HandOfMidasConf> handOfMidasConfGidKeyMap = Maps.newConcurrentMap();

    private Map<String, HandOfMidasConf> standHandOfMidasConfChannelMap = Maps.newConcurrentMap();
    private Map<String, HandOfMidasConf> standHandOfMidasConfMap = Maps.newConcurrentMap();

    private Map<String, BigHitPaymentConf> bigHitPaymentChannelMap = Maps.newConcurrentMap();
    private Map<String, BigHitPaymentConf> bigHitPaymentConfMap = Maps.newConcurrentMap();

    private Map<String, CumuLoginPaymentConf> cumuLoginPaymentChannelMap = Maps.newConcurrentMap();
    private Map<String, CumuLoginPaymentConf> cumuLoginPaymentConfMap = Maps.newConcurrentMap();

    private Map<String, AcCumuLoginPaymentConf> acCumuLoginPaymentChannelMap = Maps.newConcurrentMap();
    private Map<String, AcCumuLoginPaymentConf> acCumuLoginPaymentConfMap = Maps.newConcurrentMap();

    private Map<String, List<NewLotteryTicketPaymentConf>> newLotteryPaymentChannelMap = Maps.newConcurrentMap();
    private Map<String, NewLotteryTicketPaymentConf> newLotteryPaymentConfMap = Maps.newConcurrentMap();

    private Map<String, AllianceBountyPaymentConf> allianceBountyPaymentConfChannel = Maps.newConcurrentMap();
    private Map<String, AllianceBountyPaymentConf> allianceBountyPaymentConfMap = Maps.newConcurrentMap();

    private Map<String, TitanActivePaymentConf> titanActivePaymentConfChannel = Maps.newConcurrentMap();
    private Map<String, TitanActivePaymentConf> titanActivePaymentConfMap = Maps.newConcurrentMap();
    private Map<Integer, TitanActivePaymentConf> titanActivePaymentConfGidKeyMap = Maps.newConcurrentMap();

    private Map<String, AOZCoinPaymentConf> aozCoinConfMap = Maps.newConcurrentMap();
    private Set<Integer> aozCoinConfGid = Sets.newHashSet();

    private Map<String, List<AOZCoinExPaymentConf>> aozCoinExConfChannel = Maps.newConcurrentMap();
    private Map<String, AOZCoinExPaymentConf> aozCoinExConfMap = Maps.newConcurrentMap();
    private Set<Integer> aozCoinExConfGid = Sets.newHashSet();

    private Map<String, UraniumCardConf> uraniumCardConfChannel = Maps.newConcurrentMap();
    private Map<String, UraniumCardConf> uraniumCardConfMap = Maps.newConcurrentMap();
    private Map<Integer, UraniumCardConf> uraniumCardConfGid = Maps.newConcurrentMap();

    private Map<String, List<ValleyWarPaymentConf>> valleyWarPaymentConfChannel = Maps.newConcurrentMap();
    private Map<String, ValleyWarPaymentConf> valleyWarPaymentConfMap = Maps.newConcurrentMap();
    private Map<Integer, ValleyWarPaymentConf> valleyWarPaymentConfGidKeyMap = Maps.newConcurrentMap();

    private Map<String, List<TkWarPaymentConf>> tkWarPaymentConfChannel = Maps.newConcurrentMap();
    private Map<String, TkWarPaymentConf> tkWarPaymentConfMap = Maps.newConcurrentMap();
    private Map<Integer, TkWarPaymentConf> tkWarPaymentConfGidKeyMap = Maps.newConcurrentMap();

    private Map<Integer, WebPayConf> webPayConfMap = Maps.newConcurrentMap();
    private Set<String> webPayChannel = Sets.newHashSet();

    private Map<String, List<GroupPurchasingAlliancePaymentConf>> groupPurchasingAlliancePaymentConfChannel = Maps.newConcurrentMap();
    private Map<String, GroupPurchasingAlliancePaymentConf> groupPurchasingAlliancePaymentConfMap = Maps.newConcurrentMap();
    private Map<Integer, GroupPurchasingAlliancePaymentConf> groupPurchasingAlliancePaymentConfGidKeyMap = Maps.newConcurrentMap();

    private Map<String, List<GroupPurchasingServerPaymentConf>> groupPurchasingServerPaymentConfChannel = Maps.newConcurrentMap();
    private Map<String, GroupPurchasingServerPaymentConf> groupPurchasingServerPaymentConfMap = Maps.newConcurrentMap();
    private Map<Integer, GroupPurchasingServerPaymentConf> groupPurchasingServerPaymentConfGidKeyMap = Maps.newConcurrentMap();

    private Map<String, List<TkHuntTreasurePaymentConf>> tkHuntTreasurePaymentConfChannelsMap = Maps.newConcurrentMap();
    private Map<String, TkHuntTreasurePaymentConf> tkHuntTreasurePaymentConfMap = Maps.newConcurrentMap();
    private Map<Integer, TkHuntTreasurePaymentConf> tkHuntTreasurePaymentConfGidKeyMap = Maps.newConcurrentMap();

    private Map<String, List<CatchFishFoodPayConf>> catchFishFoodPayConfChannelMap = Maps.newConcurrentMap();
    private Map<String, CatchFishFoodPayConf> catchFishFoodPayConfMap = Maps.newConcurrentMap();
    private Map<Integer, CatchFishFoodPayConf> catchFishFoodPayConfGidKeyMap = Maps.newConcurrentMap();

    private Map<String, CatchFishPayConf> catchFishPayConfChannelMap = Maps.newConcurrentMap();
    private Map<String, CatchFishPayConf> catchFishPayConfMap = Maps.newConcurrentMap();
    private Map<Integer, CatchFishPayConf> catchFishPayConfGidKeyMap = Maps.newConcurrentMap();

    private Map<String, List<ConstructPayConf>> constructPayConfChannelMap = Maps.newConcurrentMap();
    private Map<String, ConstructPayConf> constructPayConfMap = Maps.newConcurrentMap();
    private Map<Integer, ConstructPayConf> constructPayConfGidMap = Maps.newConcurrentMap();

    private Map<String, List<STWarHospitalPayConf>> stWarHospitalPayConfChannelMap = Maps.newConcurrentMap();
    private Map<String, STWarHospitalPayConf> stWarHospitalPayConfMap = Maps.newConcurrentMap();
    private Map<Integer, STWarHospitalPayConf> stWarHospitalPayConfGidMap = Maps.newConcurrentMap();

    private Map<String, FourthAnniversaryBpPayConf> fourthAnniversaryBpPayConfChannelMap = Maps.newConcurrentMap();
    private Map<String, FourthAnniversaryBpPayConf> fourthAnniversaryBpPayConfMap = Maps.newConcurrentMap();
    private Map<Integer, FourthAnniversaryBpPayConf> fourthAnniversaryBpPayConfGidKeyMap = Maps.newConcurrentMap();

    private Map<String, List<MonopolyPayConf>> monopolyPayConfChannelMap = Maps.newConcurrentMap();
    private Map<String, MonopolyPayConf> monopolyPayConfMap = Maps.newConcurrentMap();
    private Map<Integer, MonopolyPayConf> monopolyPayConfGidMap = Maps.newConcurrentMap();
    
    private Map<String, List<MainCityBPPayConf>> mainCityBPPayConfChannelMap = Maps.newConcurrentMap();
    private Map<String, MainCityBPPayConf> mainCityBPPayConfMap = Maps.newConcurrentMap();
    private Map<Integer, MainCityBPPayConf> mainCityBPPayConfGidMap = Maps.newConcurrentMap();

    private Map<String, List<CollectHeroPayConf>> collectHeroPayConfChannelMap = Maps.newConcurrentMap();
    private Map<String, CollectHeroPayConf> collectHeroPayConfMap = Maps.newConcurrentMap();
    private Map<Integer, CollectHeroPayConf> collectHeroPayConfGidKeyMap = Maps.newConcurrentMap();

    private Map<String, List<RoyalWarPayConf>> royalWarPayConfChannelMap = Maps.newConcurrentMap();
    private Map<String, RoyalWarPayConf> royalWarPayConfMap = Maps.newConcurrentMap();
    private Map<Integer, RoyalWarPayConf> royalWarPayConfGidMap = Maps.newConcurrentMap();

    private Map<String, List<InCityWarPayConf>> inCityWarPayConfChannelMap = Maps.newConcurrentMap();
    private Map<String, InCityWarPayConf> inCityWarPayConfMap = Maps.newConcurrentMap();
    private Map<Integer, InCityWarPayConf> inCityWarPayConfGidMap = Maps.newConcurrentMap();

    private Map<String, List<LuckyDrawPayConf>> luckyDrawPayConfChannelMap = Maps.newConcurrentMap();
    private Map<String, LuckyDrawPayConf> luckyDrawPayConfMap = Maps.newConcurrentMap();
    private Map<Integer, LuckyDrawPayConf> luckyDrawPayConfGidMap = Maps.newConcurrentMap();

    private Map<String, List<UnrivaledTalentPayConf>> unrivaledTalentPayConfChannelMap = Maps.newConcurrentMap();
    private Map<String, UnrivaledTalentPayConf> unrivaledTalentPayConfMap = Maps.newConcurrentMap();
    private Map<Integer, UnrivaledTalentPayConf> unrivaledTalentPayConfGidMap = Maps.newConcurrentMap();

    private Map<String, List<TrialPaymentConf>> trialPaymentConfChannelMap = Maps.newConcurrentMap();
    private Map<String, TrialPaymentConf> trialPaymentConfMap = Maps.newConcurrentMap();
    private Map<Integer, TrialPaymentConf> trialPaymentConfGidMap = Maps.newConcurrentMap();

    private Map<String, UraniumWishCardPayConf> uraniumWishCardPayConfChannelMap = Maps.newConcurrentMap();
    private Map<String, UraniumWishCardPayConf> uraniumWishCardPayConfMap = Maps.newConcurrentMap();
    private Map<Integer, UraniumWishCardPayConf> uraniumWishCardPayConfGidKeyMap = Maps.newConcurrentMap();

    private Map<String, List<HeroLotteryPayConf>> heroLotteryPayConfChannelMap = Maps.newConcurrentMap();
    private Map<String, HeroLotteryPayConf> heroLotteryPayConfMap = Maps.newConcurrentMap();
    private Map<Integer, HeroLotteryPayConf> heroLotteryPayConfGidKeyMap = Maps.newConcurrentMap();

    private Map<String, List<FifthAnniversaryGiveFlowerPayConf>> fifthAnniversaryGiveFlowerConfChannelMap = Maps.newConcurrentMap();
    private Map<String, FifthAnniversaryGiveFlowerPayConf> fifthAnniversaryGiveFlowerPayConfMap = Maps.newConcurrentMap();
    private Map<Integer, FifthAnniversaryGiveFlowerPayConf> fifthAnniversaryGiveFlowerPayConfGidKeyMap = Maps.newConcurrentMap();

    private Map<String, SignBattlePassPayConf> signBattlePassPayConfChannelMap = Maps.newConcurrentMap();
    private Map<String, SignBattlePassPayConf> signBattlePassPayConfMap = Maps.newConcurrentMap();
    private Map<Integer, SignBattlePassPayConf> signBattlePassPayConfGidKeyMap = Maps.newConcurrentMap();

    private Map<String, List<SurvivalWarPayConf>> survivalWarPayConfChannelMap = Maps.newConcurrentMap();
    private Map<String, SurvivalWarPayConf> survivalWarPayConfMap = Maps.newConcurrentMap();
    private Map<Integer, SurvivalWarPayConf> survivalWarPayConfGidMap = Maps.newConcurrentMap();

    private Map<String, List<UnrivaledMonthlyPayConf>> unrivaledMonthlyPayConfChannelMap = Maps.newConcurrentMap();
    private Map<String, UnrivaledMonthlyPayConf> unrivaledMonthlyPayConfMap = Maps.newConcurrentMap();
    private Map<Integer, UnrivaledMonthlyPayConf> unrivaledMonthlyPayConfGidMap = Maps.newConcurrentMap();

    private Map<String, List<ExpeditionWarPreparePaymentConf>> expeditionWarPreparePaymentConfChannelMap = Maps.newConcurrentMap();
    private Map<String, ExpeditionWarPreparePaymentConf> expeditionWarPreparePaymentConfMap = Maps.newConcurrentMap();
    private Map<Integer, ExpeditionWarPreparePaymentConf> expeditionWarPreparePaymentConfGidMap = Maps.newConcurrentMap();

    private Map<Integer, WebGiftPayConf> webGiftPayConfMap = Maps.newConcurrentMap();

    private boolean changed = false;
    private Map<PaymentType, List<Integer>> typeGids = Maps.newConcurrentMap();

    public static class TestActivityConf {
        long activityId;
        int startTime;
        int endTime;
        Sheet sheet;
    }

    private PaymentConfManager() {
        instance = this;
        load();
        initTypeGids();
        checkPaymentConf();
    }

    private void initTypeGids(PaymentType type, Map<? extends Object, ? extends PaymentConf> map) {
        List<Integer> gids = Lists.newArrayList();
        for (PaymentConf conf : map.values()) {
            if (gids.contains(conf.getGid())) {
                throw new RuntimeException("Payment type " + type.id() + " has same gid " + conf.getGid());
            }
            gids.add(conf.getGid());
        }
        typeGids.put(type, gids);
    }

    private void initTypeGids() {
        for (PaymentType type : PaymentType.values()) {
            Map<? extends Object, ? extends PaymentConf> map = getPaymentConf(type);
            if (map == null) {
                continue;
            }
            initTypeGids(type, map);
        }
    }

    private void checkPaymentConf() {
        for (PaymentType type1 : PaymentType.values()) {
            List<Integer> gids1 = typeGids.get(type1);
            if (gids1 == null) {
                continue;
            }
            for (PaymentType type2 : PaymentType.values()) {
                if (type1.id() == type2.id()) {
                    continue;
                }
                List<Integer> gids2 = typeGids.get(type2);
                if (gids2 == null) {
                    continue;
                }
                for (int gid : gids1) {
                    if (gids2.contains(gid)) {
                        throw new RuntimeException("Payment type " + type1.id() + " type " + type2.id() + " has same gid " + gid);
                    }
                }
            }
        }
    }

    private Map<? extends Object, ? extends PaymentConf> getPaymentConf(PaymentType type) {
        switch (type) {
            case mojo:
                return mojoPaymentConfMap;
            case monthcard:
                return monthCardConfMap;
            case fund:
                return fundConfMap;
            case weekcard:
                return weekCardConfMap;
            case fadeCard:
                return fadeCardConfMap;
            case battlePass:
                return battlePassCardConfMap;
            case newBattlePass:
                return newBattlePassCardConfMap;
            case handOfMidas1:
                return standHandOfMidasConfMap;
            case handOfMidas2:
                return handOfMidasConfMap;
            case blackFridayCumuLogin:
                return cumuLoginPaymentConfMap;
            case blackFridayBigHit:
                return bigHitPaymentConfMap;
            case valleyWar:
                return valleyWarPaymentConfMap;
            case threeKingdomWar:
                return tkWarPaymentConfMap;
            case tkHuntTreasure:
                return tkHuntTreasurePaymentConfMap;
            case aozCoin:
                return aozCoinConfMap;
            case cumuLoginForNu:
                return acCumuLoginPaymentConfMap;
            case stWarHospital:
                return stWarHospitalPayConfMap;
            case buildActivity:
                return constructPayConfMap;
            case allianceBounty:
                return allianceBountyPaymentConfMap;
            case titanActive:
                return titanActivePaymentConfMap;
            case groupPurchasingAlliance:
                return groupPurchasingAlliancePaymentConfMap;
            case groupPurchasingServer:
                return groupPurchasingServerPaymentConfMap;
            case uraniumcard:
                return uraniumCardConfMap;
            case catchFishFood:
                return catchFishFoodPayConfMap;
            case catchFish:
                return catchFishPayConfMap;
            case fourthAnniversaryBP:
                return fourthAnniversaryBpPayConfMap;
            case newLotteryTicket:
                return newLotteryPaymentConfMap;
            case webPay:
                return webPayConfMap;
            case monopoly:
                return monopolyPayConfMap;
            case aozCoinEx:
                return aozCoinExConfMap;
            case mainCityBP:
                return mainCityBPPayConfMap;
            case collectHero:
                return collectHeroPayConfMap;
            case royalWar:
                return royalWarPayConfMap;
            case inCityWar:
                return inCityWarPayConfMap;
            case luckyDraw:
                return luckyDrawPayConfMap;
            case unrivaledTalent:
                return unrivaledTalentPayConfMap;
            case emergencyTraining:
                return trialPaymentConfMap;
            case uraniumWishCard:
                return uraniumWishCardPayConfMap;
            case fifthAnniversaryGiveFlower:
                return fifthAnniversaryGiveFlowerPayConfMap;
            case heroLottery:
                return heroLotteryPayConfMap;
            case fifthAnniversaryBp:
                return signBattlePassPayConfMap;
            case survivalWar:
                return survivalWarPayConfMap;
            case unrivaledMonthly:
                return unrivaledMonthlyPayConfMap;
            case webPayPack:
                return webGiftPayConfMap;
            case expeditionPrepare:
                return expeditionWarPreparePaymentConfMap;
            default:
                return null;
        }
    }

    private void load() {
        try {
            Sheet sheet = Sheet.readSheet(XMLConfigLoader.path + "mojo_payment.xml");
            for (Row row : sheet.getRows()) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    MojoPaymentConf conf = new MojoPaymentConf(row, i);
                    addMojoPaymentConf(conf);
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "lucky_turntable.xml");
            for (Row row : sheet.getRows()) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    addNewLotteryTicketConf(new NewLotteryTicketPaymentConf(row, i));
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "monthcard_payment.xml");
            for (Row row : sheet.getRows()) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    addMonthCardConf(new MonthCardConf(row, i));
                }
            }
            sheet = Sheet.readSheet(XMLConfigLoader.path + "fund_payment.xml");
            for (Row row : sheet.getRows()) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    PaymentConf conf = new PaymentConf(row, i);
                    this.fundConfMap.put(conf.getConfKey(), conf);
                    this.fundChannelMap.put(conf.getPaymentChannel(), conf);
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "uraniumcard_payment.xml");
            for (Row row : sheet.getRows()) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    addUraniumCardConf(new UraniumCardConf(row, i));
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "weekcard_payment.xml");
            for (Row row : sheet.getRows()) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    addWeekCardConf(new WeekCardConf(row, i));
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "fadecard_payment.xml");
            for (Row row : sheet.getRows()) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    addFadeCardConf(new FadeCardConf(row, i));
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "battlepass_payment.xml");
            for (Row row : sheet.getRows()) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    addBattlePassCardConf(new BattlePassCardConf(row, i));
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "newbattlepass_payment.xml");
            for (Row row : sheet.getRows()) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    addNewBattlePassCardConf(new NewBattlePassCardConf(row, i));
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "dungeon_payment.xml");
            for (Row row : sheet.getRows()) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    addHandOfMidasConf(new HandOfMidasConf(row, i));
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "goldCrit_payment.xml");
            for (Row row : sheet.getRows()) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    addBigHitPaymentConf(new BigHitPaymentConf(row, i));
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "sign_payment.xml");
            for (Row row : sheet.getRows()) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    addCumuLoginPaymentConf(new CumuLoginPaymentConf(row, i));
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "cumuloginfu_pay.xml");
            for (Row row : sheet.getRows()) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    addAcCumuLoginPaymentConf(new AcCumuLoginPaymentConf(row, i));
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "allibountyBounty.xml");
            for (Row row : sheet.getRows()) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    addAllianceBountyPaymentConf(new AllianceBountyPaymentConf(row, i));
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "activate_titan.xml");
            for (Row row : sheet.getRows()) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    addTitanActivePaymentConf(new TitanActivePaymentConf(row, i));
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "aozCoin_payment.xml");
            for (Row row : sheet.getRows()) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    AOZCoinPaymentConf conf = new AOZCoinPaymentConf(row, i);
                    addAOZCoinPaymentConf(conf);
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "aozCoinDiscount_payment.xml");
            for (Row row : sheet.getRows()) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    AOZCoinExPaymentConf conf = new AOZCoinExPaymentConf(row, i);
                    addAOZCoinExPaymentConf(conf);
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "gvg_payment.xml");
            for (Row row : sheet.getRows()) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    ValleyWarPaymentConf conf = new ValleyWarPaymentConf(row, i);
                    addValleyWarPaymentConf(conf);
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "newgvg_pay.xml");
            for (Row row : sheet.getRows()) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    TkWarPaymentConf conf = new TkWarPaymentConf(row, i);
                    addTkWarPaymentConf(conf);
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "web_pay_us.xml");
            for (Row row : sheet.rows) {
                WebPayConf conf = new WebPayConf(row, false);
                this.webPayConfMap.put(conf.getGid(), conf);
                this.webPayChannel.add(conf.getPaymentChannel());
            }
            sheet = Sheet.readSheet(XMLConfigLoader.path + "web_pay_cn.xml");
            for (Row row : sheet.rows) {
                WebPayConf conf = new WebPayConf(row, true);
                this.webPayConfMap.put(conf.getGid(), conf);
                this.webPayChannel.add(conf.getPaymentChannel());
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "allianceGroup_pay.xml");
            for (Row row : sheet.rows) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    GroupPurchasingAlliancePaymentConf conf = new GroupPurchasingAlliancePaymentConf(row, i);
                    addGroupPurchasingAlliancePaymentConf(conf);
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "serverGroup_pay.xml");
            for (Row row : sheet.rows) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    GroupPurchasingServerPaymentConf conf = new GroupPurchasingServerPaymentConf(row, i);
                    addGroupPurchasingServerPaymentConf(conf);
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "huntTreasure_pay.xml");
            for (Row row : sheet.rows) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    TkHuntTreasurePaymentConf conf = new TkHuntTreasurePaymentConf(row, i);
                    addTkHuntTreasurePaymentConf(conf);
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "catchFishFood_pay.xml");
            for (Row row : sheet.rows) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    CatchFishFoodPayConf conf = new CatchFishFoodPayConf(row, i);
                    addCatchFishFoodPayConf(conf);
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "catchFish_pay.xml");
            for (Row row : sheet.rows) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    CatchFishPayConf conf = new CatchFishPayConf(row, i);
                    addCatchFishPayConf(conf);
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "construct_pay.xml");
            for (Row row : sheet.rows) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    ConstructPayConf conf = new ConstructPayConf(row, i);
                    addConstructPayConf(conf);
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "stWarHospital_pay.xml");
            for (Row row : sheet.rows) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    STWarHospitalPayConf conf = new STWarHospitalPayConf(row, i);
                    addSTWarHospitalPayConf(conf);
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "limitBP_pay.xml");
            for (Row row : sheet.rows) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    FourthAnniversaryBpPayConf conf = new FourthAnniversaryBpPayConf(row, i);
                    addFourthAnniversaryBpPayConf(conf);
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "richMan_pay.xml");
            for (Row row : sheet.rows) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    MonopolyPayConf conf = new MonopolyPayConf(row, i);
                    addMonopolyPayConf(conf);
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "cityBP_pay.xml");
            for (Row row : sheet.rows) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    MainCityBPPayConf conf = new MainCityBPPayConf(row, i);
                    addMainCityPayConf(conf);
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "heroCollect_pay.xml");
            for (Row row : sheet.rows) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    CollectHeroPayConf conf = new CollectHeroPayConf(row, i);
                    addCollectHeroPayConf(conf);
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "pubg_pay.xml");
            for (Row row : sheet.rows) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    RoyalWarPayConf conf = new RoyalWarPayConf(row, i);
                    addRoyalWarPayConf(conf);
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "inCityWar_pay.xml");
            for (Row row : sheet.rows) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    InCityWarPayConf conf = new InCityWarPayConf(row, i);
                    addInCityWarPayConf(conf);
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "oldGamble_pay.xml");
            for (Row row : sheet.rows) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    LuckyDrawPayConf conf = new LuckyDrawPayConf(row, i);
                    addLuckyDrawPayConf(conf);
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "minigameGenius_pay.xml");
            for (Row row : sheet.rows) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    UnrivaledTalentPayConf conf = new UnrivaledTalentPayConf(row, i);
                    addUnrivaledTalentPayConf(conf);
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "trial_pay.xml");
            for (Row row : sheet.rows) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    addTrialPaymentConf(new TrialPaymentConf(row, i));
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "uraniumWishCard_pay.xml");
            for (Row row : sheet.rows) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    UraniumWishCardPayConf conf = new UraniumWishCardPayConf(row, i);
                    addUraniumWishCardPayConf(conf);
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "heroLottery_pay.xml");
            for (Row row : sheet.rows) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    HeroLotteryPayConf conf = new HeroLotteryPayConf(row, i);
                    addHeroLotteryPayConf(conf);
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "sendflower_pay.xml");
            for (Row row : sheet.rows) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    addFifthAnniversaryGiveFlowerPayConf(new FifthAnniversaryGiveFlowerPayConf(row, i));
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "signBattlePass_pay.xml");
            for (Row row : sheet.rows) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    addSignBattlePassPayConf(new SignBattlePassPayConf(row, i));
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "civilization_pay.xml");
            for (Row row : sheet.rows) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    SurvivalWarPayConf conf = new SurvivalWarPayConf(row, i);
                    addSurvivalWarPayConf(conf);
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "webgift_pay.xml");
            for (Row row : sheet.rows) {
                WebGiftPayConf conf = new WebGiftPayConf(row);
                webGiftPayConfMap.put(conf.getGid(), conf);

            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "mowDay_pay.xml");
            for (Row row : sheet.rows) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    UnrivaledMonthlyPayConf conf = new UnrivaledMonthlyPayConf(row, i);
                    addUnrivaledMonthlyPaymentConf(conf);
                }
            }

            sheet = Sheet.readSheet(XMLConfigLoader.path + "expeditionPrepare_pay.xml");
            for (Row row : sheet.rows) {
                int size = row.getCellByName("channel").getString().split(",").length;
                for (int i = 0; i < size; i++) {
                    ExpeditionWarPreparePaymentConf conf = new ExpeditionWarPreparePaymentConf(row, i);
                    addExpeditionWarPreparePaymentConf(conf);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public PackagePaymentConf getPackagePaymentConf(String confKey) {
        return packagePaymentConfMap.get(confKey);
    }

    public Map<String, PackagePaymentConf> getPackagePaymentConfMap() {
        return packagePaymentConfMap;
    }

    public MojoPaymentConf getMojoPaymentConf(String confKey) {
        return mojoPaymentConfMap.get(confKey);
    }

    public NewLotteryTicketPaymentConf getNewLotteryPaymentConf(String confKey) {
        return newLotteryPaymentConfMap.get(confKey);
    }

    public TitanActivePaymentConf getTitanActivePaymentConf(String confKey) {
        return titanActivePaymentConfMap.get(confKey);
    }

    public TitanActivePaymentConf getTitanActivePaymentConfByChannel(String channel) {
        channel = getPaymentChannel(channel);
        return titanActivePaymentConfChannel.get(channel);
    }

    public TitanActivePaymentConf getTitanActivePaymentConfByGid(int gid) {
        return titanActivePaymentConfGidKeyMap.get(gid);
    }

    public Map<Integer, PackagePaymentConfGroup> getPackagePaymentConfsByChannel(String channel) {
        channel = getPaymentChannel(channel);
        return packagePaymentChannelMap.get(channel);
    }

    public String getPaymentChannel(String channel) {
        if (StringUtils.equals(channel, "camel_google_dev") || StringUtils.equals(channel, "camel_google")) {
            return "camel_google";
        } else if (StringUtils.equals(channel, "camel_ios_dev")) {
            return "camel_ios";
        } else if (ChannelUtil.isMaJiaChannel(channel) || ChannelUtil.isCNGoogleClient(channel)) {
            return "camel_google_zhaoz";
        } else if (StringUtils.equals(channel, "camel_vtc")) {
            return "camel_vtc";
        } else if (StringUtils.equals(channel, "camel_upay")) {
            return "camel_upay";
        } else if (channel == null || !mojoPaymentChannelMap.containsKey(channel)) {
            return "camel_google";
        } else if (StringUtils.equals(channel, ChannelUtil.camel_google_vnnew)) {
            return ChannelUtil.camel_google_vn;
        } else {
            return channel;
        }
    }

    public List<MojoPaymentConf> getMojoPaymentConfsByChannel(String channel) {
        channel = getPaymentChannel(channel);
        return mojoPaymentChannelMap.get(channel);
    }

    public List<NewLotteryTicketPaymentConf> getNewLotteryPaymentConfsByChannel(String channel) {
        channel = getPaymentChannel(channel);
        return newLotteryPaymentChannelMap.get(channel);
    }

    public PaymentType getPaymentType(String confKey) {
        if (packagePaymentConfMap.containsKey(confKey)) {
            return PaymentType.pack;
        } else if (mojoPaymentConfMap.containsKey(confKey)) {
            return PaymentType.mojo;
        } else if (newLotteryPaymentConfMap.containsKey(confKey)) {
            return PaymentType.newLotteryTicket;
        } else if (monthCardConfMap.containsKey(confKey)) {
            return PaymentType.monthcard;
        } else if (fadeCardConfMap.containsKey(confKey)) {
            return PaymentType.fadeCard;
        } else if (fundConfMap.containsKey(confKey)) {
            return PaymentType.fund;
        } else if (OpenCustomActivityManager.instance.getCustomConfMap().containsKey(confKey)) {
            return PaymentType.custom;
        } else if (weekCardConfMap.containsKey(confKey)) {
            return PaymentType.weekcard;
        } else if (battlePassCardConfMap.containsKey(confKey)) {
            return PaymentType.battlePass;
        } else if (newBattlePassCardConfMap.containsKey(confKey)) {
            return PaymentType.newBattlePass;
        } else if (standHandOfMidasConfMap.containsKey(confKey)) {
            return PaymentType.handOfMidas1;
        } else if (handOfMidasConfMap.containsKey(confKey)) {
            return PaymentType.handOfMidas2;
        } else if (allianceBountyPaymentConfMap.containsKey(confKey)) {
            return PaymentType.allianceBounty;
        } else if (titanActivePaymentConfMap.containsKey(confKey)) {
            return PaymentType.titanActive;
        } else if (aozCoinConfMap.containsKey(confKey)) {
            return PaymentType.aozCoin;
        } else if (uraniumCardConfMap.containsKey(confKey)) {
            return PaymentType.uraniumcard;
        } else if (bigHitPaymentConfMap.containsKey(confKey)) {
            return PaymentType.blackFridayBigHit;
        } else if (cumuLoginPaymentConfMap.containsKey(confKey)) {
            return PaymentType.blackFridayCumuLogin;
        } else if (acCumuLoginPaymentConfMap.containsKey(confKey)) {
            return PaymentType.cumuLoginForNu;
        } else if (valleyWarPaymentConfMap.containsKey(confKey)) {
            return PaymentType.valleyWar;
        } else if (groupPurchasingAlliancePaymentConfMap.containsKey(confKey)) {
            return PaymentType.groupPurchasingAlliance;
        } else if (groupPurchasingServerPaymentConfMap.containsKey(confKey)) {
            return PaymentType.groupPurchasingServer;
        } else if (tkHuntTreasurePaymentConfMap.containsKey(confKey)) {
            return PaymentType.tkHuntTreasure;
        } else if (catchFishPayConfMap.containsKey(confKey)) {
            return PaymentType.catchFish;
        } else if (catchFishFoodPayConfMap.containsKey(confKey)) {
            return PaymentType.catchFishFood;
        } else if (tkWarPaymentConfMap.containsKey(confKey)) {
            return PaymentType.threeKingdomWar;
        } else if (constructPayConfMap.containsKey(confKey)) {
            return PaymentType.buildActivity;
        } else if (stWarHospitalPayConfMap.containsKey(confKey)) {
            return PaymentType.stWarHospital;
        } else if (fourthAnniversaryBpPayConfMap.containsKey(confKey)) {
            return PaymentType.fourthAnniversaryBP;
        } else if (monopolyPayConfMap.containsKey(confKey)) {
            return PaymentType.monopoly;
        } else if (aozCoinExConfMap.containsKey(confKey)) {
            return PaymentType.aozCoinEx;
        } else if (mainCityBPPayConfMap.containsKey(confKey)) {
            return PaymentType.mainCityBP;
        } else if (collectHeroPayConfMap.containsKey(confKey)) {
            return PaymentType.collectHero;
        } else if (royalWarPayConfMap.containsKey(confKey)) {
            return PaymentType.royalWar;
        } else if (inCityWarPayConfMap.containsKey(confKey)) {
            return PaymentType.inCityWar;
        } else if (luckyDrawPayConfMap.containsKey(confKey)) {
            return PaymentType.luckyDraw;
        } else if (unrivaledTalentPayConfMap.containsKey(confKey)) {
            return PaymentType.unrivaledTalent;
        } else if (trialPaymentConfMap.containsKey(confKey)) {
            return PaymentType.emergencyTraining;
        } else if (uraniumWishCardPayConfMap.containsKey(confKey)) {
            return PaymentType.uraniumWishCard;
        } else if (fifthAnniversaryGiveFlowerPayConfMap.containsKey(confKey)) {
            return PaymentType.fifthAnniversaryGiveFlower;
        } else if (heroLotteryPayConfMap.containsKey(confKey)) {
            return PaymentType.heroLottery;
        } else if (signBattlePassPayConfMap.containsKey(confKey)) {
            return PaymentType.fifthAnniversaryBp;
        } else if (survivalWarPayConfMap.containsKey(confKey)) {
            return PaymentType.survivalWar;
        } else if (unrivaledMonthlyPayConfMap.containsKey(confKey)) {
            return PaymentType.unrivaledMonthly;
        } else if (expeditionWarPreparePaymentConfMap.containsKey(confKey)) {
            return PaymentType.expeditionPrepare;
        }
        // 根据confKey转成gid然后拿支付项,永远放在代码逻辑最后
        {
            try {
                int gid = Integer.parseInt(confKey.split("camel")[0]);
                if (this.webPayConfMap.containsKey(gid)) {
                    return PaymentType.webPay;
                } else if (this.webGiftPayConfMap.containsKey(gid)) {
                    return PaymentType.webPayPack;
                }
            } catch (Exception e) {
            }
        }
        throw RPCExceptions.unknow();
    }

    public void buildPackageConfigs() {
        Map<String, Map<Integer, PackagePaymentConfGroup>> packagePaymentChannelMap = Maps.newConcurrentMap();
        Map<String, PackagePaymentConf> packagePaymentMap = Maps.newConcurrentMap();
        Map<Long, ActivityBaseConf> activityConfs = Maps.newConcurrentMap();
        int excelCount = 0;
        long excelTime = Time.nowLong();
        for (ActivityBaseConf activityConf : ActivityConfManager.instance.getActivityConfMap().values()) {
            if (activityConf.getType() != this.getType()) {
                continue;
            }
            excelCount++;
            Map<Integer, int[]> loopValidTime = getLoopValidTime(activityConf);

            Element root = activityConf.getXml().getRootElement().element("packs");
            Sheet sheet = null;
            try {
                sheet = Sheet.create(root);
            } catch (Exception e) {
                LoggerService.error("payment package conf error " + activityConf.getId(), e);
                continue;
            }
            if (sheet == null) {
                continue;
            }
            activityConfs.put(activityConf.getId(), activityConf);
            for (Row row : sheet.rows) {
                if (StringUtils.isEmpty(row.getCellByName("gid").getString())) {
                    continue;
                }
                try {
                    int size = row.getCellByName("channel").getString().split(",").length;
                    for (int index = 0; index < size; index++) {
                        PackagePaymentConf confItem = new PackagePaymentConf(row, index);
                        if (!packagePaymentChannelMap.containsKey(confItem.paymentChannel)) {
                            packagePaymentChannelMap.put(confItem.paymentChannel, new ConcurrentHashMap<Integer, PackagePaymentConfGroup>());
                        }

                        Map<Integer, PackagePaymentConfGroup> channelPackages = packagePaymentChannelMap.get(confItem.paymentChannel);

                        PackagePaymentConfGroup confGroup = channelPackages.get(confItem.gid);
                        int groupId = confItem.gid;
                        if (confItem.subIndex >= 10) {
                            LoggerService.error("payment package conf error , subIndex range error! activity id={}, gid={} , subIndex={}", activityConf.getId(),
                                    confItem.gid, confItem.subIndex);
                            continue;
                        }
                        long longGid = groupId * 10L + confItem.subIndex;
                        if (longGid > (long) Integer.MAX_VALUE) {
                            LoggerService.error("payment package conf error , combine gid exceed Integer range ! activity id={}, gid={} , subIndex={}",
                                    activityConf.getId(), confItem.gid, confItem.subIndex);
                            continue;
                        }
                        confItem.gid = groupId * 10 + confItem.subIndex;
                        confItem.activityId = activityConf.getId();
                        if (confGroup == null) {
                            confGroup = new PackagePaymentConfGroup();
                            confGroup.startTime = activityConf.getBeginTime();
                            confGroup.endTime = activityConf.getEndTime();
                            confGroup.activityId = activityConf.getId();
                            confGroup.gid = groupId;
                            if (loopValidTime.containsKey(confGroup.gid)) {
                                confGroup.loopValidTime = loopValidTime.get(confGroup.gid);
                            }
                            channelPackages.put(confGroup.gid, confGroup);
                        } else if (activityConf.getId() != confGroup.activityId) { // 不允许有同样gid的礼包组但时间重叠的
                            boolean valid = false;
                            if (activityConf.getBeginTime() > confGroup.startTime) {
                                valid = activityConf.getEndTime() - confGroup.startTime > (activityConf.getEndTime() + confGroup.endTime - activityConf.getBeginTime() - confGroup.startTime);
                            } else if (activityConf.getBeginTime() < confGroup.startTime) {
                                valid = confGroup.endTime - activityConf.getBeginTime() > (activityConf.getEndTime() + confGroup.endTime - activityConf.getBeginTime() - confGroup.startTime);
                            }
                            if (valid) {
                                throw RPCExceptions.unknow("can not add payment package, time overlap with same gid, activity id %d, existed activity id %d", activityConf.getId(),
                                        confGroup.activityId);
                            }
                        }
                        if (confGroup.items == null) {
                            confGroup.items = new ArrayList<PackagePaymentConf>();
                        }
                        confGroup.items.add(confItem);
                        Collections.sort(confGroup.items, new Comparator<PackagePaymentConf>() {
                            @Override
                            public int compare(PackagePaymentConf o1, PackagePaymentConf o2) {
                                return o1.subIndex - o2.subIndex;
                            }
                        });
                        packagePaymentMap.put(confItem.getConfKey(), confItem);
                    }
                } catch (Exception e) {
                    LoggerService.error("parse payment conf " + row.toString() + " failed, activity_id=" + activityConf.getId(), e);
                    continue;
                }
            }
        }
        LoggerService.debug("CheckActivityStatusEvent type=paymentPackage excelTime={}, excelCount={}", Time.nowLong() - excelTime, excelCount);
        this.packagePaymentChannelMap = packagePaymentChannelMap;
        this.packagePaymentConfMap = packagePaymentMap;
        this.activityConfs = activityConfs;
    }

    /***
     * gid使用周期限制
     ***/
    private Map<Integer, int[]> getLoopValidTime(ActivityBaseConf activityConf) {
        Map<Integer, int[]> loopValidTimeMap = new HashMap<Integer, int[]>();
        //周期处理
        Element root = activityConf.getXml().getRootElement().element("loop");
        Sheet sheet = null;
        try {
            if (root != null) {
                sheet = Sheet.create(root);
            }
        } catch (Exception e) {
            LoggerService.error("payment loop conf error " + activityConf.getId(), e);
            return loopValidTimeMap;
        }
        if (sheet == null || sheet.rows.size() == 0) {
            return loopValidTimeMap;
        }
        for (Row row : sheet.rows) {
            if (StringUtils.isEmpty(row.getCellByName("gid").getString())) {
                continue;
            }
            int gid = row.getCellByName("Gid").getInt();
            int[] loopValidTime = new int[]{row.getCellByName("loopTime").getInt() * 3600, row.getCellByName("startTime").getInt() * 3600,
                    row.getCellByName("time").getInt() * 3600};
            if (!loopValidTimeMap.containsKey(gid)) {
                loopValidTimeMap.put(gid, loopValidTime);
            }
        }
        return loopValidTimeMap;
    }

    public void addMojoPaymentConf(MojoPaymentConf conf) {
        List<MojoPaymentConf> confList = mojoPaymentChannelMap.get(conf.paymentChannel);
        if (confList == null) {
            confList = new ArrayList<MojoPaymentConf>();
            mojoPaymentChannelMap.put(conf.paymentChannel, confList);
        }
        confList.add(conf);
        mojoPaymentConfMap.put(conf.getConfKey(), conf);
    }

    public void addNewLotteryTicketConf(NewLotteryTicketPaymentConf conf) {
        List<NewLotteryTicketPaymentConf> confList = newLotteryPaymentChannelMap.get(conf.getPaymentChannel());
        if (confList == null) {
            confList = new ArrayList<NewLotteryTicketPaymentConf>();
            newLotteryPaymentChannelMap.put(conf.getPaymentChannel(), confList);
        }
        confList.add(conf);
        newLotteryPaymentConfMap.put(conf.getConfKey(), conf);
    }

    public PaymentConf getPaymentConf(String confKey) {
        if (packagePaymentConfMap.containsKey(confKey)) {
            return packagePaymentConfMap.get(confKey);
        } else if (mojoPaymentConfMap.containsKey(confKey)) {
            return mojoPaymentConfMap.get(confKey);
        } else if (newLotteryPaymentConfMap.containsKey(confKey)) {
            return newLotteryPaymentConfMap.get(confKey);
        } else if (monthCardConfMap.containsKey(confKey)) {
            return monthCardConfMap.get(confKey);
        } else if (fadeCardConfMap.containsKey(confKey)) {
            return fadeCardConfMap.get(confKey);
        } else if (fundConfMap.containsKey(confKey)) {
            return fundConfMap.get(confKey);
        } else if (OpenCustomActivityManager.instance.getCustomConfMap().containsKey(confKey)) {
            return OpenCustomActivityManager.instance.getCustomConfMap().get(confKey);
        } else if (weekCardConfMap.containsKey(confKey)) {
            return weekCardConfMap.get(confKey);
        } else if (battlePassCardConfMap.containsKey(confKey)) {
            return battlePassCardConfMap.get(confKey);
        } else if (newBattlePassCardConfMap.containsKey(confKey)) {
            return newBattlePassCardConfMap.get(confKey);
        } else if (handOfMidasConfMap.containsKey(confKey)) {
            return handOfMidasConfMap.get(confKey);
        } else if (standHandOfMidasConfMap.containsKey(confKey)) {
            return standHandOfMidasConfMap.get(confKey);
        } else if (allianceBountyPaymentConfMap.containsKey(confKey)) {
            return allianceBountyPaymentConfMap.get(confKey);
        } else if (titanActivePaymentConfMap.containsKey(confKey)) {
            return titanActivePaymentConfMap.get(confKey);
        } else if (aozCoinConfMap.containsKey(confKey)) {
            return aozCoinConfMap.get(confKey);
        } else if (uraniumCardConfMap.containsKey(confKey)) {
            return uraniumCardConfMap.get(confKey);
        } else if (cumuLoginPaymentConfMap.containsKey(confKey)) {
            return cumuLoginPaymentConfMap.get(confKey);
        } else if (acCumuLoginPaymentConfMap.containsKey(confKey)) {
            return acCumuLoginPaymentConfMap.get(confKey);
        }else if (bigHitPaymentConfMap.containsKey(confKey)) {
            return bigHitPaymentConfMap.get(confKey);
        } else if (valleyWarPaymentConfMap.containsKey(confKey)) {
            return valleyWarPaymentConfMap.get(confKey);
        } else if (groupPurchasingAlliancePaymentConfMap.containsKey(confKey)) {
            return groupPurchasingAlliancePaymentConfMap.get(confKey);
        } else if (groupPurchasingServerPaymentConfMap.containsKey(confKey)) {
            return groupPurchasingServerPaymentConfMap.get(confKey);
        }else if (tkHuntTreasurePaymentConfMap.containsKey(confKey)) {
            return tkHuntTreasurePaymentConfMap.get(confKey);
        } else if (tkWarPaymentConfMap.containsKey(confKey)) {
            return tkWarPaymentConfMap.get(confKey);
        } else if (fourthAnniversaryBpPayConfMap.containsKey(confKey)) {
            return fourthAnniversaryBpPayConfMap.get(confKey);
        } else if (catchFishFoodPayConfMap.containsKey(confKey)) {
            return catchFishFoodPayConfMap.get(confKey);
        } else if (catchFishPayConfMap.containsKey(confKey)) {
            return catchFishPayConfMap.get(confKey);
        } else if (constructPayConfMap.containsKey(confKey)) {
            return constructPayConfMap.get(confKey);
        } else if (stWarHospitalPayConfMap.containsKey(confKey)) {
            return stWarHospitalPayConfMap.get(confKey);
        } else if (monopolyPayConfMap.containsKey(confKey)) {
            return monopolyPayConfMap.get(confKey);
        } else if (aozCoinExConfMap.containsKey(confKey)) {
            return aozCoinExConfMap.get(confKey);
        } else if (mainCityBPPayConfMap.containsKey(confKey)) {
            return mainCityBPPayConfMap.get(confKey);
        } else if (collectHeroPayConfMap.containsKey(confKey)) {
            return collectHeroPayConfMap.get(confKey);
        } else if (royalWarPayConfMap.containsKey(confKey)) {
            return royalWarPayConfMap.get(confKey);
        } else if (inCityWarPayConfMap.containsKey(confKey)) {
            return inCityWarPayConfMap.get(confKey);
        } else if (luckyDrawPayConfMap.containsKey(confKey)) {
            return luckyDrawPayConfMap.get(confKey);
        } else if (unrivaledTalentPayConfMap.containsKey(confKey)) {
            return unrivaledTalentPayConfMap.get(confKey);
        } else if (trialPaymentConfMap.containsKey(confKey)) {
            return trialPaymentConfMap.get(confKey);
        } else if (uraniumWishCardPayConfMap.containsKey(confKey)) {
            return uraniumWishCardPayConfMap.get(confKey);
        } else if (fifthAnniversaryGiveFlowerPayConfMap.containsKey(confKey)) {
            return fifthAnniversaryGiveFlowerPayConfMap.get(confKey);
        } else if (heroLotteryPayConfMap.containsKey(confKey)) {
            return heroLotteryPayConfMap.get(confKey);
        } else if (signBattlePassPayConfMap.containsKey(confKey)) {
            return signBattlePassPayConfMap.get(confKey);
        } else if (survivalWarPayConfMap.containsKey(confKey)) {
            return survivalWarPayConfMap.get(confKey);
        } else if (unrivaledMonthlyPayConfMap.containsKey(confKey)) {
            return unrivaledMonthlyPayConfMap.get(confKey);
        } else if (expeditionWarPreparePaymentConfMap.containsKey(confKey)) {
            return expeditionWarPreparePaymentConfMap.get(confKey);
        }
        // 根据confKey转成gid然后拿支付项,永远放在代码逻辑最后
        {
            try {
                int gid = Integer.parseInt(confKey.split("camel")[0]);
                if (this.webPayConfMap.containsKey(gid)) {
                    return webPayConfMap.get(gid);
                } else if (this.webGiftPayConfMap.containsKey(gid)) {
                    return webGiftPayConfMap.get(gid);
                }
            } catch (Exception e) {
            }
        }
        return null;
    }

    public List<GroupPurchasingAlliancePaymentConf> getGroupPurchasingAlliancePaymentConfByChannel(String channel) {
        channel = getPaymentChannel(channel);
        return groupPurchasingAlliancePaymentConfChannel.get(channel);
    }

    public GroupPurchasingAlliancePaymentConf getGroupPurchasingAlliancePaymentConf(String confKey) {
        return groupPurchasingAlliancePaymentConfMap.get(confKey);
    }

    public GroupPurchasingAlliancePaymentConf getGroupPurchasingAlliancePaymentConfByGid(int gid) {
        return groupPurchasingAlliancePaymentConfGidKeyMap.get(gid);
    }

    public List<GroupPurchasingServerPaymentConf> getGroupPurchasingServerPaymentConfByChannel(String channel) {
        channel = getPaymentChannel(channel);
        return groupPurchasingServerPaymentConfChannel.get(channel);
    }

    public GroupPurchasingServerPaymentConf getGroupPurchasingServerPaymentConf(String confKey) {
        return groupPurchasingServerPaymentConfMap.get(confKey);
    }

    public GroupPurchasingServerPaymentConf getGroupPurchasingServerPaymentConfByGid(int gid) {
        return groupPurchasingServerPaymentConfGidKeyMap.get(gid);
    }

    public List<ValleyWarPaymentConf> getValleyWarPaymentConfByChannel(String channel) {
        channel = getPaymentChannel(channel);
        return valleyWarPaymentConfChannel.get(channel);
    }

    public ValleyWarPaymentConf getValleyWarPaymentConf(String confKey) {
        return valleyWarPaymentConfMap.get(confKey);
    }

    public ValleyWarPaymentConf getValleyWarPaymentConfByGid(int gid) {
        return valleyWarPaymentConfGidKeyMap.get(gid);
    }

    public List<TkWarPaymentConf> getTkWarPaymentConfByChannel(String channel) {
        channel = getPaymentChannel(channel);
        return tkWarPaymentConfChannel.get(channel);
    }

    public TkWarPaymentConf getTkWarPaymentConf(String confKey) {
        return tkWarPaymentConfMap.get(confKey);
    }

    public TkWarPaymentConf getTkWarPaymentConfByGid(int gid) {
        return tkWarPaymentConfGidKeyMap.get(gid);
    }

    public List<TkHuntTreasurePaymentConf> getTkHuntTreasurePaymentConfByChannel(String channel) {
        channel = getPaymentChannel(channel);
        return tkHuntTreasurePaymentConfChannelsMap.get(channel);
    }

    public TkHuntTreasurePaymentConf getTkHuntTreasurePaymentConf(String confKey) {
        return tkHuntTreasurePaymentConfMap.get(confKey);
    }

    public TkHuntTreasurePaymentConf getTkHuntTreasurePaymentConfByGid(int gid) {
        return tkHuntTreasurePaymentConfGidKeyMap.get(gid);
    }

    public MonthCardConf getMonthCardConfByChannel(String channel) {
        channel = getPaymentChannel(channel);
        return monthCardConfChannel.get(channel);
    }

    public UraniumCardConf getUraniumCardConfByChannel(String channel) {
        channel = getPaymentChannel(channel);
        return uraniumCardConfChannel.get(channel);
    }

    public PaymentConf getFundConfByChannel(String channel) {
        channel = getPaymentChannel(channel);
        return this.fundChannelMap.get(channel);
    }

    public BattlePassCardConf getBattlePassConfByChannel(String channel) {
        channel = getPaymentChannel(channel);
        return this.battlePassCardConfChannel.get(channel);
    }

    public AllianceBountyPaymentConf getAllianceBountyPaymentConfByChannel(String channel) {
        channel = getPaymentChannel(channel);
        return this.allianceBountyPaymentConfChannel.get(channel);
    }

    public NewBattlePassCardConf getNewBattlePassConfByChannel(String channel) {
        channel = getPaymentChannel(channel);
        return this.newBattlePassCardConfChannel.get(channel);
    }

    public WeekCardConf getWeekCardConfByChannelAndGid(String channel, int gid) {
        List<WeekCardConf> list = getWeekCardConfListByChannel(channel);
        for (WeekCardConf conf : list) {
            if (conf.getGid() == gid)
                return conf;
        }
        return null;
    }

    public List<WeekCardConf> getWeekCardConfListByChannel(String channel) {
        channel = getPaymentChannel(channel);
        List<WeekCardConf> list = Lists.newArrayList();
        if (this.weekCardConfChannel.containsKey(channel)) {
            list.addAll(this.weekCardConfChannel.get(channel));
        }
        return list;
    }

    private void addCatchFishFoodPayConf(CatchFishFoodPayConf conf) {
        List<CatchFishFoodPayConf> confList = catchFishFoodPayConfChannelMap.computeIfAbsent(conf.getPaymentChannel(), k -> Lists.newArrayList());
        confList.add(conf);
        catchFishFoodPayConfMap.put(conf.getConfKey(), conf);
        catchFishFoodPayConfGidKeyMap.put(conf.getGid(), conf);
    }

    private void addCatchFishPayConf(CatchFishPayConf conf) {
        catchFishPayConfChannelMap.put(conf.getPaymentChannel(), conf);
        catchFishPayConfMap.put(conf.getConfKey(), conf);
        catchFishPayConfGidKeyMap.put(conf.getGid(), conf);
    }

    private void addFourthAnniversaryBpPayConf(FourthAnniversaryBpPayConf conf) {
        fourthAnniversaryBpPayConfChannelMap.put(conf.getPaymentChannel(), conf);
        fourthAnniversaryBpPayConfMap.put(conf.getConfKey(), conf);
        fourthAnniversaryBpPayConfGidKeyMap.put(conf.getGid(), conf);
    }

    private void addConstructPayConf(ConstructPayConf conf) {
        List<ConstructPayConf> confList = constructPayConfChannelMap.get(conf.getPaymentChannel());
        if (confList == null) {
            confList = Lists.newArrayList();
            constructPayConfChannelMap.put(conf.getPaymentChannel(), confList);
        }
        confList.add(conf);
        constructPayConfMap.put(conf.getConfKey(), conf);
        constructPayConfGidMap.put(conf.getGid(), conf);
    }

    private void addSTWarHospitalPayConf(STWarHospitalPayConf conf) {
        List<STWarHospitalPayConf> confList = stWarHospitalPayConfChannelMap.get(conf.getPaymentChannel());
        if (confList == null) {
            confList = Lists.newArrayList();
            stWarHospitalPayConfChannelMap.put(conf.getPaymentChannel(), confList);
        }
        confList.add(conf);
        stWarHospitalPayConfMap.put(conf.getConfKey(), conf);
        stWarHospitalPayConfGidMap.put(conf.getGid(), conf);
    }

    private void addMonopolyPayConf(MonopolyPayConf conf) {
        List<MonopolyPayConf> confList = monopolyPayConfChannelMap.get(conf.getPaymentChannel());
        if (confList == null) {
            confList = Lists.newArrayList();
            monopolyPayConfChannelMap.put(conf.getPaymentChannel(), confList);
        }
        confList.add(conf);
        monopolyPayConfMap.put(conf.getConfKey(), conf);
        monopolyPayConfGidMap.put(conf.getGid(), conf);
    }

    private void addUnrivaledTalentPayConf(UnrivaledTalentPayConf conf) {
        List<UnrivaledTalentPayConf> confList = unrivaledTalentPayConfChannelMap.get(conf.getPaymentChannel());
        if (confList == null) {
            confList = Lists.newArrayList();
            unrivaledTalentPayConfChannelMap.put(conf.getPaymentChannel(), confList);
        }
        confList.add(conf);
        unrivaledTalentPayConfMap.put(conf.getConfKey(), conf);
        unrivaledTalentPayConfGidMap.put(conf.getGid(), conf);
    }

    private void addMainCityPayConf(MainCityBPPayConf conf) {
        List<MainCityBPPayConf> confList = mainCityBPPayConfChannelMap.get(conf.getPaymentChannel());
        if (confList == null) {
            confList = Lists.newArrayList();
            mainCityBPPayConfChannelMap.put(conf.getPaymentChannel(), confList);
        }
        confList.add(conf);
        mainCityBPPayConfMap.put(conf.getConfKey(), conf);
        mainCityBPPayConfGidMap.put(conf.getGid(), conf);
    }

    private void addUraniumWishCardPayConf(UraniumWishCardPayConf conf) {
        uraniumWishCardPayConfChannelMap.put(conf.getPaymentChannel(), conf);
        uraniumWishCardPayConfMap.put(conf.getConfKey(), conf);
        uraniumWishCardPayConfGidKeyMap.put(conf.getGid(), conf);
    }

    private void addHeroLotteryPayConf(HeroLotteryPayConf conf) {
        heroLotteryPayConfChannelMap.computeIfAbsent(conf.getPaymentChannel(), k -> Lists.newArrayList()).add(conf);
        heroLotteryPayConfMap.put(conf.getConfKey(), conf);
        heroLotteryPayConfGidKeyMap.put(conf.getGid(), conf);
    }

    private void addFifthAnniversaryGiveFlowerPayConf(FifthAnniversaryGiveFlowerPayConf conf) {
        List<FifthAnniversaryGiveFlowerPayConf> confList = fifthAnniversaryGiveFlowerConfChannelMap.get(conf.getPaymentChannel());
        if (confList == null) {
            confList = new ArrayList<FifthAnniversaryGiveFlowerPayConf>();
            fifthAnniversaryGiveFlowerConfChannelMap.put(conf.getPaymentChannel(), confList);
        }
        confList.add(conf);
        fifthAnniversaryGiveFlowerPayConfMap.put(conf.getConfKey(), conf);
        fifthAnniversaryGiveFlowerPayConfGidKeyMap.put(conf.getGid(), conf);
    }

    private void addSignBattlePassPayConf(SignBattlePassPayConf conf) {
        signBattlePassPayConfChannelMap.put(conf.getPaymentChannel(), conf);
        signBattlePassPayConfMap.put(conf.getConfKey(), conf);
        signBattlePassPayConfGidKeyMap.put(conf.getGid(), conf);
    }

    public void addGroupPurchasingAlliancePaymentConf(GroupPurchasingAlliancePaymentConf conf) {
        List<GroupPurchasingAlliancePaymentConf> confList = groupPurchasingAlliancePaymentConfChannel.get(conf.getPaymentChannel());
        if (confList == null) {
            confList = new ArrayList<GroupPurchasingAlliancePaymentConf>();
            groupPurchasingAlliancePaymentConfChannel.put(conf.getPaymentChannel(), confList);
        }
        confList.add(conf);
        groupPurchasingAlliancePaymentConfMap.put(conf.getConfKey(), conf);
        groupPurchasingAlliancePaymentConfGidKeyMap.put(conf.getGid(), conf);
    }

    public void addGroupPurchasingServerPaymentConf(GroupPurchasingServerPaymentConf conf) {
        List<GroupPurchasingServerPaymentConf> confList = groupPurchasingServerPaymentConfChannel.get(conf.getPaymentChannel());
        if (confList == null) {
            confList = new ArrayList<GroupPurchasingServerPaymentConf>();
            groupPurchasingServerPaymentConfChannel.put(conf.getPaymentChannel(), confList);
        }
        confList.add(conf);
        groupPurchasingServerPaymentConfMap.put(conf.getConfKey(), conf);
        groupPurchasingServerPaymentConfGidKeyMap.put(conf.getGid(), conf);
    }

    public void addValleyWarPaymentConf(ValleyWarPaymentConf paymentConf) {
        List<ValleyWarPaymentConf> confList = valleyWarPaymentConfChannel.get(paymentConf.getPaymentChannel());
        if (confList == null) {
            confList = new ArrayList<ValleyWarPaymentConf>();
            valleyWarPaymentConfChannel.put(paymentConf.getPaymentChannel(), confList);
        }
        confList.add(paymentConf);
        this.valleyWarPaymentConfMap.put(paymentConf.getConfKey(), paymentConf);
        this.valleyWarPaymentConfGidKeyMap.put(paymentConf.getGid(), paymentConf);
    }

    public void addTkWarPaymentConf(TkWarPaymentConf paymentConf) {
        List<TkWarPaymentConf> confList = tkWarPaymentConfChannel.get(paymentConf.getPaymentChannel());
        if (confList == null) {
            confList = new ArrayList<TkWarPaymentConf>();
            tkWarPaymentConfChannel.put(paymentConf.getPaymentChannel(), confList);
        }
        confList.add(paymentConf);
        this.tkWarPaymentConfMap.put(paymentConf.getConfKey(), paymentConf);
        this.tkWarPaymentConfGidKeyMap.put(paymentConf.getGid(), paymentConf);
    }

    public void addTkHuntTreasurePaymentConf(TkHuntTreasurePaymentConf paymentConf) {
        List<TkHuntTreasurePaymentConf> confList = tkHuntTreasurePaymentConfChannelsMap.get(paymentConf.getPaymentChannel());
        if (confList == null) {
            confList = new ArrayList<TkHuntTreasurePaymentConf>();
            tkHuntTreasurePaymentConfChannelsMap.put(paymentConf.getPaymentChannel(), confList);
        }
        confList.add(paymentConf);
        this.tkHuntTreasurePaymentConfMap.put(paymentConf.getConfKey(), paymentConf);
        this.tkHuntTreasurePaymentConfGidKeyMap.put(paymentConf.getGid(), paymentConf);
    }

    public void addMonthCardConf(MonthCardConf monthCardConf) {
        this.monthCardConfChannel.put(monthCardConf.paymentChannel, monthCardConf);
        this.monthCardConfMap.put(monthCardConf.getConfKey(), monthCardConf);
        this.monthCardConfGid.put(monthCardConf.getGid(), monthCardConf);
    }

    public void addUraniumCardConf(UraniumCardConf uraniumCardConf) {
        this.uraniumCardConfChannel.put(uraniumCardConf.paymentChannel, uraniumCardConf);
        this.uraniumCardConfMap.put(uraniumCardConf.getConfKey(), uraniumCardConf);
        this.uraniumCardConfGid.put(uraniumCardConf.getGid(), uraniumCardConf);
    }

    public void addBattlePassCardConf(BattlePassCardConf battlePassCardConf) {
        this.battlePassCardConfChannel.put(battlePassCardConf.paymentChannel, battlePassCardConf);
        this.battlePassCardConfMap.put(battlePassCardConf.getConfKey(), battlePassCardConf);
    }

    public void addNewBattlePassCardConf(NewBattlePassCardConf battlePassCardConf) {
        this.newBattlePassCardConfChannel.put(battlePassCardConf.paymentChannel, battlePassCardConf);
        this.newBattlePassCardConfMap.put(battlePassCardConf.getConfKey(), battlePassCardConf);
    }

    public void addAllianceBountyPaymentConf(AllianceBountyPaymentConf paymentConf) {
        this.allianceBountyPaymentConfChannel.put(paymentConf.paymentChannel, paymentConf);
        this.allianceBountyPaymentConfMap.put(paymentConf.getConfKey(), paymentConf);
    }

    public void addTitanActivePaymentConf(TitanActivePaymentConf paymentConf) {
        this.titanActivePaymentConfChannel.put(paymentConf.paymentChannel, paymentConf);
        this.titanActivePaymentConfMap.put(paymentConf.getConfKey(), paymentConf);
        this.titanActivePaymentConfGidKeyMap.put(paymentConf.getGid(), paymentConf);
    }

    public void addHandOfMidasConf(HandOfMidasConf handOfMidasConf) {
        //高级货是2
        if (handOfMidasConf.type == PaymentType.handOfMidas2.id()) {
            this.handOfMidasConfChannelMap.put(handOfMidasConf.paymentChannel, handOfMidasConf);
            this.handOfMidasConfMap.put(handOfMidasConf.getConfKey(), handOfMidasConf);
            this.handOfMidasConfGidKeyMap.put(handOfMidasConf.getGid(), handOfMidasConf);
        } else {
            //低级货是1
            this.standHandOfMidasConfChannelMap.put(handOfMidasConf.paymentChannel, handOfMidasConf);
            this.standHandOfMidasConfMap.put(handOfMidasConf.getConfKey(), handOfMidasConf);
            this.handOfMidasConfGidKeyMap.put(handOfMidasConf.getGid(), handOfMidasConf);
        }
    }

    public void addBigHitPaymentConf(BigHitPaymentConf paymentConf) {
        this.bigHitPaymentChannelMap.put(paymentConf.paymentChannel, paymentConf);
        this.bigHitPaymentConfMap.put(paymentConf.getConfKey(), paymentConf);
    }


    public void addCumuLoginPaymentConf(CumuLoginPaymentConf paymentConf) {
        this.cumuLoginPaymentChannelMap.put(paymentConf.paymentChannel, paymentConf);
        this.cumuLoginPaymentConfMap.put(paymentConf.getConfKey(), paymentConf);
    }

    public void addAcCumuLoginPaymentConf(AcCumuLoginPaymentConf paymentConf) {
        this.acCumuLoginPaymentChannelMap.put(paymentConf.paymentChannel, paymentConf);
        this.acCumuLoginPaymentConfMap.put(paymentConf.getConfKey(), paymentConf);
    }

    private void addCollectHeroPayConf(CollectHeroPayConf conf) {
        collectHeroPayConfChannelMap.computeIfAbsent(conf.getPaymentChannel(), k -> Lists.newArrayList()).add(conf);
        collectHeroPayConfMap.put(conf.getConfKey(), conf);
        collectHeroPayConfGidKeyMap.put(conf.getGid(), conf);
    }

    private void addInCityWarPayConf(InCityWarPayConf conf) {
        List<InCityWarPayConf> confList = inCityWarPayConfChannelMap.computeIfAbsent(conf.getPaymentChannel(), k -> Lists.newArrayList());
        confList.add(conf);
        inCityWarPayConfMap.put(conf.getConfKey(), conf);
        inCityWarPayConfGidMap.put(conf.getGid(), conf);
    }

    private void addLuckyDrawPayConf(LuckyDrawPayConf conf) {
        List<LuckyDrawPayConf> confList = luckyDrawPayConfChannelMap.computeIfAbsent(conf.getPaymentChannel(), k -> Lists.newArrayList());
        confList.add(conf);
        luckyDrawPayConfMap.put(conf.getConfKey(), conf);
        luckyDrawPayConfGidMap.put(conf.getGid(), conf);
    }

    private void addTrialPaymentConf(TrialPaymentConf conf) {
        trialPaymentConfChannelMap.computeIfAbsent(conf.getPaymentChannel(), k -> Lists.newArrayList()).add(conf);
        trialPaymentConfMap.put(conf.getConfKey(), conf);
        trialPaymentConfGidMap.put(conf.getGid(), conf);
    }

    private void addUnrivaledMonthlyPaymentConf(UnrivaledMonthlyPayConf conf) {
        unrivaledMonthlyPayConfChannelMap.computeIfAbsent(conf.getPaymentChannel(), k -> Lists.newArrayList()).add(conf);
        unrivaledMonthlyPayConfMap.put(conf.getConfKey(), conf);
        unrivaledMonthlyPayConfGidMap.put(conf.getGid(), conf);
    }

    private void addExpeditionWarPreparePaymentConf(ExpeditionWarPreparePaymentConf conf) {
        expeditionWarPreparePaymentConfChannelMap.computeIfAbsent(conf.getPaymentChannel(), k -> Lists.newArrayList()).add(conf);
        expeditionWarPreparePaymentConfMap.put(conf.getConfKey(), conf);
        expeditionWarPreparePaymentConfGidMap.put(conf.getGid(), conf);
    }

    public Map<Integer, CustomPaymentConf> getCustomConfByChannel(String channel) {
        channel = getPaymentChannel(channel);
        return OpenCustomActivityManager.instance.getCustomChannelMap().get(channel);
    }


    public List<PaymentConf> getPaymentConfListByProductId(String productId) {
        List<PaymentConf> confs = new ArrayList<PaymentConf>();
        for (MojoPaymentConf conf : mojoPaymentConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }
        for (NewLotteryTicketPaymentConf conf : newLotteryPaymentConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }
        for (PackagePaymentConf conf : packagePaymentConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }
        for (MonthCardConf conf : monthCardConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }
        for (PaymentConf conf : fundConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }
        for (CustomPaymentConf conf : OpenCustomActivityManager.instance.getCustomConfMap().values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (WeekCardConf conf : weekCardConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (FadeCardConf conf : fadeCardConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (BattlePassCardConf conf : this.battlePassCardConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (AllianceBountyPaymentConf conf : this.allianceBountyPaymentConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (NewBattlePassCardConf conf : this.newBattlePassCardConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (HandOfMidasConf conf : this.handOfMidasConfGidKeyMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }
        for (TitanActivePaymentConf conf : this.titanActivePaymentConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }
        for (AOZCoinPaymentConf conf : aozCoinConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }
        for (AOZCoinExPaymentConf conf : aozCoinExConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }
        for (UraniumCardConf conf : this.uraniumCardConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (BigHitPaymentConf conf : this.bigHitPaymentConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (CumuLoginPaymentConf conf : this.cumuLoginPaymentConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (AcCumuLoginPaymentConf conf : this.acCumuLoginPaymentConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (ValleyWarPaymentConf conf : this.valleyWarPaymentConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (TkWarPaymentConf conf : this.tkWarPaymentConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (TkHuntTreasurePaymentConf conf : this.tkHuntTreasurePaymentConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (GroupPurchasingAlliancePaymentConf conf : this.groupPurchasingAlliancePaymentConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (GroupPurchasingServerPaymentConf conf : this.groupPurchasingServerPaymentConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (CatchFishFoodPayConf conf : catchFishFoodPayConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (CatchFishPayConf conf : catchFishPayConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (ConstructPayConf conf : constructPayConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (STWarHospitalPayConf conf : stWarHospitalPayConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (MonopolyPayConf conf : monopolyPayConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (FourthAnniversaryBpPayConf conf : fourthAnniversaryBpPayConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (MainCityBPPayConf conf : mainCityBPPayConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (CollectHeroPayConf conf : collectHeroPayConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (RoyalWarPayConf conf : royalWarPayConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (LuckyDrawPayConf conf : luckyDrawPayConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (InCityWarPayConf conf : inCityWarPayConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (UnrivaledTalentPayConf conf : unrivaledTalentPayConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (TrialPaymentConf conf : trialPaymentConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (UraniumWishCardPayConf conf : uraniumWishCardPayConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (HeroLotteryPayConf conf : heroLotteryPayConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (FifthAnniversaryGiveFlowerPayConf conf : fifthAnniversaryGiveFlowerPayConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (SignBattlePassPayConf conf : signBattlePassPayConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (SurvivalWarPayConf conf : survivalWarPayConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (UnrivaledMonthlyPayConf conf : unrivaledMonthlyPayConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        for (ExpeditionWarPreparePaymentConf conf : expeditionWarPreparePaymentConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                confs.add(conf);
            }
        }

        return confs;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.paymentPackage;
    }

    @Override
    public void checkStatus() {
        if (this.changed) {
            buildPackageConfigs();
            PaymentCheckStatusEvent.submitEvent();
            this.changed = false;
        }
    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        changed = true;
        return true;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        ActivityBaseConf conf = this.activityConfs.get(activityConfId);
        if (conf != null) {
            boolean valid = conf.getStatus() != ActivityStatus.Invalid && conf.isEnable();
            if (valid) {
                changed = true;
            }
        }
        return true;
    }

    @Override
    public boolean updateActivityConf(ActivityBaseConf newConf) {
        changed = true;
        return true;
    }


    public String getText(long activityId, String textId, GameLanguage language) {
        ActivityBaseConf conf = activityConfs.get(activityId);
        if (conf == null) {
            return null;
        }
        return conf.getl10nText(textId, language);
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return new ArrayList<ActivityExhibitionItem>();
    }

    public MojoPaymentConf getMojoPaymentConfByProductId(String productId) {
        for (MojoPaymentConf conf : this.mojoPaymentConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                return conf;
            }
        }
        return null;
    }

    public NewLotteryTicketPaymentConf getNewLotteryPaymentConfByProductId(String productId) {
        for (NewLotteryTicketPaymentConf conf : this.newLotteryPaymentConfMap.values()) {
            if (StringUtils.equals(conf.getProductId(), productId)) {
                return conf;
            }
        }
        return null;
    }

    public Set<Integer> getFundGids() {
        Set<Integer> gids = Sets.newHashSet();
        for (PaymentConf conf : this.fundConfMap.values()) {
            gids.add(conf.getGid());
        }
        return gids;
    }

    public Set<Integer> getWeekCardGids() {
        Set<Integer> gids = Sets.newHashSet();
        for (WeekCardConf conf : this.weekCardConfMap.values()) {
            gids.add(conf.getGid());
        }
        return gids;
    }

    private void addWeekCardConf(WeekCardConf conf) {
        this.weekCardConfMap.put(conf.getConfKey(), conf);

        List<WeekCardConf> channelConfList = this.weekCardConfChannel.get(conf.getPaymentChannel());
        if (channelConfList == null) {
            channelConfList = Lists.newArrayList();
            this.weekCardConfChannel.put(conf.getPaymentChannel(), channelConfList);
        }
        channelConfList.add(conf);

        List<WeekCardConf> typeConfList = this.weekCardConfType.get(conf.getType());
        if (typeConfList == null) {
            typeConfList = Lists.newArrayList();
            this.weekCardConfType.put(conf.getType(), typeConfList);
        }
        typeConfList.add(conf);

        weekCardConfGid.put(conf.getGid(), conf);
    }

    public WeekCardConf getWeekCardConfByGid(int gid) {
        return this.weekCardConfGid.get(gid);
    }

    public List<WeekCardConf> getSameTypeWeekCardConfListByGid(int gid) {
        List<WeekCardConf> list = Lists.newArrayList();
        WeekCardConf conf = this.getWeekCardConfByGid(gid);
        if (conf != null && this.weekCardConfType.containsKey(conf.getType())) {
            list = this.weekCardConfType.get(conf.getType());
        }
        return list;
    }

    public WeekCardConf getWeekCardConfByType(int type, String loginChannel) {
        String paymentChannel = this.getPaymentChannel(loginChannel);
        for (WeekCardConf conf : this.weekCardConfMap.values()) {
            if (conf.getType() == type && conf.getPaymentChannel().trim().equals(paymentChannel.trim()))
                return conf;
        }
        return null;
    }

    public PackagePaymentConfGroup getPackagePaymentConfGroup(String channel, int gid) {
        if (packagePaymentChannelMap.containsKey(channel)) {
            return packagePaymentChannelMap.get(channel).get(gid);
        }
        return null;
    }

    public boolean isValidMonthCardProductId(String productId) {
        for (MonthCardConf conf : this.monthCardConfMap.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidUraniumCardProductId(String productId) {
        for (UraniumCardConf conf : this.uraniumCardConfMap.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidWeekCardProductId(String productId) {
        for (WeekCardConf conf : this.weekCardConfGid.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidTitanActiveProductId(String productId) {
        for (PaymentConf conf : this.titanActivePaymentConfMap.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidFundProductId(String productId) {
        for (PaymentConf conf : this.fundConfMap.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidValleyWarPaymentProductId(String productId) {
        for (PaymentConf conf : this.valleyWarPaymentConfMap.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidTkHuntTreasurePaymentProductId(String productId) {
        for (PaymentConf conf : this.tkHuntTreasurePaymentConfMap.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidGroupPurchasingAlliancePaymentProductId(String productId) {
        for (PaymentConf conf : this.groupPurchasingAlliancePaymentConfMap.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidGroupPurchasingServerPaymentProductId(String productId) {
        for (PaymentConf conf : this.groupPurchasingServerPaymentConfMap.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidCatchFishFoodPaymentProductId(String productId) {
        for (PaymentConf conf : this.catchFishFoodPayConfMap.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidCatchFishPaymentProductId(String productId) {
        for (PaymentConf conf : this.catchFishPayConfMap.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidFourthAnniPaymentProductId(String productId) {
        for (PaymentConf conf : this.fourthAnniversaryBpPayConfMap.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidCollectHeroPaymentProductId(String productId) {
        for (CollectHeroPayConf conf : this.collectHeroPayConfMap.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidFourthAnniPaymentGid(int gid) {
        return this.fourthAnniversaryBpPayConfGidKeyMap.containsKey(gid);
    }

    public FadeCardConf getFadeCardConfByChannelAndGid(String channel, int gid) {
        List<FadeCardConf> list = this.getFadeCardConfListByChannel(channel);
        for (FadeCardConf conf : list) {
            if (conf.getGid() == gid) {
                return conf;
            }
        }
        return null;
    }

    public List<FadeCardConf> getFadeCardConfListByChannel(String channel) {
        channel = getPaymentChannel(channel);
        List<FadeCardConf> list = Lists.newArrayList();
        if (this.fadeCardConfChannel.containsKey(channel)) {
            list.addAll(this.fadeCardConfChannel.get(channel));
        }
        return list;
    }

    public List<FadeCardConf> getSameTypeFadeCardConfListByGid(int gid) {
        List<FadeCardConf> list = Lists.newArrayList();
        FadeCardConf conf = this.getFadeCardConfByGid(gid);
        if (conf != null && this.fadeCardConfType.containsKey(conf.getType())) {
            list = this.fadeCardConfType.get(conf.getType());
        }
        return list;
    }

    public FadeCardConf getFadeCardConfByGid(int gid) {
        return this.fadeCardConfGid.get(gid);
    }

    public Set<Integer> getFadeCardGids() {
        Set<Integer> gids = Sets.newHashSet();
        for (FadeCardConf conf : this.fadeCardConfMap.values()) {
            gids.add(conf.getGid());
        }
        return gids;
    }

    public void addFadeCardConf(FadeCardConf conf) {
        this.fadeCardConfMap.put(conf.getConfKey(), conf);

        List<FadeCardConf> channelConfList = this.fadeCardConfChannel.get(conf.getPaymentChannel());
        if (channelConfList == null) {
            channelConfList = Lists.newArrayList();
            this.fadeCardConfChannel.put(conf.getPaymentChannel(), channelConfList);
        }
        channelConfList.add(conf);

        List<FadeCardConf> typeConfList = this.fadeCardConfType.get(conf.getType());
        if (typeConfList == null) {
            typeConfList = Lists.newArrayList();
            this.fadeCardConfType.put(conf.getType(), typeConfList);
        }
        typeConfList.add(conf);
        fadeCardConfGid.put(conf.getGid(), conf);
    }

    public FadeCardConf getFadeCardConfByType(int type, String loginChannel) {
        String paymentChannel = this.getPaymentChannel(loginChannel);
        for (FadeCardConf conf : this.fadeCardConfMap.values()) {
            if (conf.getType() == type && conf.getPaymentChannel().trim().equals(paymentChannel.trim())) {
                return conf;
            }
        }
        return null;
    }

    public boolean isValidFadeCardProductId(String productId) {
        for (FadeCardConf conf : this.fadeCardConfGid.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isMonthCardGid(int gid) {
        for (MonthCardConf conf : this.monthCardConfMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public boolean isUraniumCardGid(int gid) {
        for (UraniumCardConf conf : this.uraniumCardConfMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public boolean isTitanActiveGid(int gid) {
        for (TitanActivePaymentConf conf : this.titanActivePaymentConfMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public boolean isFadeCardGid(int gid) {
        for (FadeCardConf conf : this.fadeCardConfMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public boolean isWeekCardGid(int gid) {
        for (WeekCardConf conf : this.weekCardConfMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public boolean isNewLotteryGid(int gid) {
        for (NewLotteryTicketPaymentConf conf : newLotteryPaymentConfMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public boolean isAllianceBountyPaymentGid(int gid) {
        for (AllianceBountyPaymentConf conf : allianceBountyPaymentConfMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public boolean isBigHitPaymentGid(int gid) {
        for (BigHitPaymentConf conf : bigHitPaymentConfMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public boolean isCumuLoginPaymentGid(int gid) {
        for (CumuLoginPaymentConf conf : cumuLoginPaymentConfMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public boolean isAcCumuLoginPaymentGid(int gid) {
        for (AcCumuLoginPaymentConf conf : acCumuLoginPaymentConfMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public boolean isGroupPurchasingAlliancePaymentGid(int gid) {
        for (GroupPurchasingAlliancePaymentConf conf : groupPurchasingAlliancePaymentConfMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public boolean isGroupPurchasingServerPaymentGid(int gid) {
        for (GroupPurchasingServerPaymentConf conf : groupPurchasingServerPaymentConfMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public boolean isValleyWarPaymentGid(int gid) {
        for (ValleyWarPaymentConf conf : valleyWarPaymentConfMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public boolean isTkWarPaymentGid(int gid) {
        for (TkWarPaymentConf conf : tkWarPaymentConfMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public boolean isCatchFishPaymentGid(int gid) {
        return catchFishPayConfGidKeyMap.containsKey(gid);
    }

    public boolean isCatchFishFoodPaymentGid(int gid) {
        return catchFishFoodPayConfGidKeyMap.containsKey(gid);
    }

    public boolean isTkHurtTreasurePaymentGid(int gid) {
        for (TkHuntTreasurePaymentConf conf : tkHuntTreasurePaymentConfMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidCollectHeroPaymentGid(int gid) {
        return collectHeroPayConfGidKeyMap.containsKey(gid);
    }

    public MonthCardConf getMonthCardConfByGid(int gid) {
        return this.monthCardConfGid.get(gid);
    }

    public UraniumCardConf getUraniumCardConfByGid(int gid) {
        return this.uraniumCardConfGid.get(gid);
    }

    public HandOfMidasConf getHandOfMidasChannelConfByChannel(String channel) {
        return handOfMidasConfChannelMap.get(channel);
    }

    public HandOfMidasConf getStandHandOfMidasConfByChannel(String channel) {
        return standHandOfMidasConfChannelMap.get(channel);
    }

    public Map<String, BigHitPaymentConf> getBigHitPaymentChannelMap() {
        return bigHitPaymentChannelMap;
    }

    public Map<String, BigHitPaymentConf> getBigHitPaymentConfMap() {
        return bigHitPaymentConfMap;
    }


    public Map<String, CumuLoginPaymentConf> getCumuLoginPaymentChannelMap() {
        return cumuLoginPaymentChannelMap;
    }

    public Map<String, CumuLoginPaymentConf> getCumuLoginPaymentConfMap() {
        return cumuLoginPaymentConfMap;
    }

    public Map<String, AcCumuLoginPaymentConf> getAcCumuLoginPaymentChannelMap() {
        return acCumuLoginPaymentChannelMap;
    }

    public Map<String, AcCumuLoginPaymentConf> getAcCumuLoginPaymentConfMap() {
        return acCumuLoginPaymentConfMap;
    }

    public Map<Integer, HandOfMidasConf> getHandOfMidasConfGidKeyMap() {
        return handOfMidasConfGidKeyMap;
    }

    public Map<String, List<ValleyWarPaymentConf>> getValleyWarPaymentConfChannel() {
        return valleyWarPaymentConfChannel;
    }

    public Map<String, List<CatchFishFoodPayConf>> getCatchFishFoodPayConfChannelMap() {
        return catchFishFoodPayConfChannelMap;
    }

    public List<CatchFishFoodPayConf> getCatchFishFoodPayConfChannelList(String channel) {
        return catchFishFoodPayConfChannelMap.get(getPaymentChannel(channel));
    }

    public Map<String, CatchFishFoodPayConf> getCatchFishFoodPayConfMap() {
        return catchFishFoodPayConfMap;
    }

    public CatchFishFoodPayConf getCatchFishFoodPayConfByGid(int gid) {
        return catchFishFoodPayConfGidKeyMap.get(gid);
    }

    public Map<String, CatchFishPayConf> getCatchFishPayConfChannelMap() {
        return catchFishPayConfChannelMap;
    }

    public CatchFishPayConf getCatchFishPayConf(String channel) {
        return catchFishPayConfChannelMap.get(getPaymentChannel(channel));
    }

    public Map<String, CatchFishPayConf> getCatchFishPayConfMap() {
        return catchFishPayConfMap;
    }

    public CatchFishPayConf getCatchFishPayConfGidKeyMap(int gid) {
        return catchFishPayConfGidKeyMap.get(gid);
    }

    public Map<String, UraniumWishCardPayConf> getUraniumWishCardPayConfChannelMap() {
        return uraniumWishCardPayConfChannelMap;
    }

    public UraniumWishCardPayConf getUraniumWishCardPayConf(String channel) {
        return uraniumWishCardPayConfChannelMap.get(getPaymentChannel(channel));
    }

    public Map<String, UraniumWishCardPayConf> getUraniumWishCardPayConfMap() {
        return uraniumWishCardPayConfMap;
    }

    public Map<Integer, UraniumWishCardPayConf> getUraniumWishCardPayConfGidKeyMap() {
        return uraniumWishCardPayConfGidKeyMap;
    }

    public UraniumWishCardPayConf getUraniumWishCardPayConf(int gid) {
        return uraniumWishCardPayConfGidKeyMap.get(gid);
    }

    public Map<String, List<HeroLotteryPayConf>> getHeroLotteryPayConfChannelMap() {
        return heroLotteryPayConfChannelMap;
    }

    public List<HeroLotteryPayConf> getHeroLotteryPayConfs(String channel) {
        return heroLotteryPayConfChannelMap.get(getPaymentChannel(channel));
    }


    public Map<String, HeroLotteryPayConf> getHeroLotteryPayConfMap() {
        return heroLotteryPayConfMap;
    }

    public HeroLotteryPayConf getHeroLotteryPayConf(int gid) {
        return heroLotteryPayConfGidKeyMap.get(gid);
    }

    public boolean isValidHeroLotteryPaymentProductId(String productId) {
        for (HeroLotteryPayConf conf : this.heroLotteryPayConfMap.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidHeroLotteryPaymentGid(int gid) {
        for (HeroLotteryPayConf conf : this.heroLotteryPayConfMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public Map<String, List<CollectHeroPayConf>> getCollectHeroPayConfChannelMap() {
        return collectHeroPayConfChannelMap;
    }

    public List<CollectHeroPayConf> getCollectHeroPayConfList(String channel) {
        return collectHeroPayConfChannelMap.get(getPaymentChannel(channel));
    }

    public Map<String, CollectHeroPayConf> getCollectHeroPayConfMap() {
        return collectHeroPayConfMap;
    }

    public CollectHeroPayConf getCollectHeroPayConf(int gid) {
        return collectHeroPayConfGidKeyMap.get(gid);
    }

    public Map<String, FourthAnniversaryBpPayConf> getFourthAnniversaryBpPayConfChannelMap() {
        return fourthAnniversaryBpPayConfChannelMap;
    }

    public FourthAnniversaryBpPayConf getFourthAnniversaryBpPayConf(String channel) {
        return fourthAnniversaryBpPayConfChannelMap.get(getPaymentChannel(channel));
    }

    public Map<String, FourthAnniversaryBpPayConf> getFourthAnniversaryBpPayConfMap() {
        return fourthAnniversaryBpPayConfMap;
    }

    public Map<Integer, FourthAnniversaryBpPayConf> getFourthAnniversaryBpPayConfGidKeyMap() {
        return fourthAnniversaryBpPayConfGidKeyMap;
    }

    public FourthAnniversaryBpPayConf getFourthAnniversaryBpPayConf(int gid) {
        return fourthAnniversaryBpPayConfGidKeyMap.get(gid);
    }

    public Map<String, List<GroupPurchasingAlliancePaymentConf>> getGroupPurchasingAlliancePaymentConfChannel() {
        return groupPurchasingAlliancePaymentConfChannel;
    }

    public Map<String, List<GroupPurchasingServerPaymentConf>> getGroupPurchasingServerPaymentConfChannel() {
        return groupPurchasingServerPaymentConfChannel;
    }

    public Map<String, ValleyWarPaymentConf> getValleyWarPaymentConfMap() {
        return valleyWarPaymentConfMap;
    }

    public Map<Integer, ValleyWarPaymentConf> getValleyWarPaymentConfGidKeyMap() {
        return valleyWarPaymentConfGidKeyMap;
    }

    public AOZCoinPaymentConf getAOZCoinConfByConfKey(String confKey) {
        return aozCoinConfMap.get(confKey);
    }

    public void addAOZCoinPaymentConf(AOZCoinPaymentConf flameConf) {
        this.aozCoinConfGid.add(flameConf.getGid());
        this.aozCoinConfMap.put(flameConf.getConfKey(), flameConf);
    }

    public List<AOZCoinPaymentConf> getUserFlamePaymentConfs(final long userId) {
        return this.aozCoinConfGid.stream().map(gid -> this.aozCoinConfMap.get(PaymentService.instance.getUserPaymentConfKey(userId, gid))).collect(Collectors.toList());
    }

    public boolean isAOZCoinPaymentGid(int gid) {
        return this.aozCoinConfGid.contains(gid);
    }

    public AOZCoinExPaymentConf getAOZCoinExConfByConfKey(String confKey) {
        return aozCoinExConfMap.get(confKey);
    }

    public void addAOZCoinExPaymentConf(AOZCoinExPaymentConf flameConf) {
        this.aozCoinExConfGid.add(flameConf.getGid());
        this.aozCoinExConfMap.put(flameConf.getConfKey(), flameConf);
        List<AOZCoinExPaymentConf> confList = aozCoinExConfChannel.get(flameConf.getPaymentChannel());
        if (confList == null) {
            confList = new ArrayList<AOZCoinExPaymentConf>();
            aozCoinExConfChannel.put(flameConf.getPaymentChannel(), confList);
        }
        confList.add(flameConf);
    }

    public boolean isAOZCoinExPaymentGid(int gid) {
        return this.aozCoinExConfGid.contains(gid);
    }

    public List<AOZCoinExPaymentConf> getAOZCoinExPayConfChannelList(String channel) {
        return aozCoinExConfChannel.get(getPaymentChannel(channel));
    }


    public Map<Integer, WebPayConf> getWebPayConfMap() {
        return this.webPayConfMap;
    }

    public boolean isWebPay(String source) {
        return this.webPayChannel.contains(source) || this.webPayChannel.stream().anyMatch(c -> source.startsWith(c));
    }

    public boolean isWebPayGid(int gid) {
        return this.webPayConfMap.containsKey(gid);
    }

    public Map<String, ConstructPayConf> getConstructPayConfMap() {
        return constructPayConfMap;
    }

    public Map<String, List<ConstructPayConf>> getConstructPayConfChannelMap() {
        return constructPayConfChannelMap;
    }

    public Map<Integer, ConstructPayConf> getConstructPayConfGidMap() {
        return constructPayConfGidMap;
    }

    public List<ConstructPayConf> getConstructPayConfChannelList(String channel) {
        return constructPayConfChannelMap.get(getPaymentChannel(channel));
    }

    public boolean isValidConstructPaymentProductId(String productId) {
        for (PaymentConf conf : this.constructPayConfMap.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isConstructPaymentGid(int gid) {
        for (ConstructPayConf conf : constructPayConfGidMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public Map<String, STWarHospitalPayConf> getSTWarHospitalPayConfMap() {
        return stWarHospitalPayConfMap;
    }

    public Map<String, List<STWarHospitalPayConf>> getSTWarHospitalPayConfChannelMap() {
        return stWarHospitalPayConfChannelMap;
    }

    public Map<Integer, STWarHospitalPayConf> getSTWarHospitalPayConfGidMap() {
        return stWarHospitalPayConfGidMap;
    }

    public List<STWarHospitalPayConf> getSTWarHospitalPayConfChannelList(String channel) {
        return stWarHospitalPayConfChannelMap.get(getPaymentChannel(channel));
    }

    public Map<String, MonopolyPayConf> getMonopolyPayConfMap() {
        return monopolyPayConfMap;
    }

    public Map<String, List<MonopolyPayConf>> getMonopolyPayConfChannelMap() {
        return monopolyPayConfChannelMap;
    }

    public Map<Integer, MonopolyPayConf> getMonopolyPayConfGidMap() {
        return monopolyPayConfGidMap;
    }

    public List<MonopolyPayConf> getMonopolyPayConfChannelList(String channel) {
        return monopolyPayConfChannelMap.get(getPaymentChannel(channel));
    }

    public boolean isValidMonopolyPaymentProductId(String productId) {
        for (PaymentConf conf : this.monopolyPayConfMap.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidMonopolyPaymentGid(int gid) {
        for (MonopolyPayConf conf : monopolyPayConfGidMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public Map<String, List<InCityWarPayConf>> getInCityWarPayConfChannelMap() {
        return inCityWarPayConfChannelMap;
    }

    public Map<String, InCityWarPayConf> getInCityWarPayConfMap() {
        return inCityWarPayConfMap;
    }

    public Map<Integer, InCityWarPayConf> getInCityWarPayConfGidMap() {
        return inCityWarPayConfGidMap;
    }

    public List<InCityWarPayConf> getInCityWarPayConfChannelList(String channel) {
        return inCityWarPayConfChannelMap.get(getPaymentChannel(channel));
    }

    public boolean isValidInCityWarPaymentProductId(String productId) {
        for (PaymentConf conf : this.inCityWarPayConfMap.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidInCityWarPaymentGid(int gid) {
        for (InCityWarPayConf conf : inCityWarPayConfGidMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public Map<String, LuckyDrawPayConf> getLuckyDrawPayConfMap() {
        return luckyDrawPayConfMap;
    }

    public Map<String, List<LuckyDrawPayConf>> getLuckyDrawPayConfChannelMap() {
        return luckyDrawPayConfChannelMap;
    }

    public Map<Integer, LuckyDrawPayConf> getLuckyDrawPayConfGidMap() {
        return luckyDrawPayConfGidMap;
    }

    public List<LuckyDrawPayConf> getLuckyDrawPayConfChannelList(String channel) {
        return luckyDrawPayConfChannelMap.get(getPaymentChannel(channel));
    }

    public boolean isValidLuckyDrawPaymentProductId(String productId) {
        for (PaymentConf conf : this.luckyDrawPayConfMap.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isLuckDrawPaymentGid(int gid) {
        for (LuckyDrawPayConf conf : luckyDrawPayConfGidMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public Map<String, MainCityBPPayConf> getMainCityBPPayConfMap() {
        return mainCityBPPayConfMap;
    }

    public Map<String, List<MainCityBPPayConf>> getMainCityBPPayConfChannelMap() {
        return mainCityBPPayConfChannelMap;
    }

    public Map<Integer, MainCityBPPayConf> getMainCityBPPayConfGidMap() {
        return mainCityBPPayConfGidMap;
    }

    public List<MainCityBPPayConf> getMainCityBPPayConfChannelList(String channel) {
        return mainCityBPPayConfChannelMap.get(getPaymentChannel(channel));
    }

    public boolean isValidMainCityBPPaymentProductId(String productId) {
        for (PaymentConf conf : this.mainCityBPPayConfMap.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidMainCityBPPaymentGid(int gid) {
        for (MainCityBPPayConf conf : mainCityBPPayConfGidMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidSTWarHospitalPaymentProductId(String productId) {
        for (PaymentConf conf : this.stWarHospitalPayConfMap.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isSTWarHospitalPaymentGid(int gid) {
        for (STWarHospitalPayConf conf : stWarHospitalPayConfGidMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    private void addRoyalWarPayConf(RoyalWarPayConf conf) {
        List<RoyalWarPayConf> confList = royalWarPayConfChannelMap.get(conf.getPaymentChannel());
        if (confList == null) {
            confList = Lists.newArrayList();
            royalWarPayConfChannelMap.put(conf.getPaymentChannel(), confList);
        }
        confList.add(conf);
        royalWarPayConfMap.put(conf.getConfKey(), conf);
        royalWarPayConfGidMap.put(conf.getGid(), conf);
    }

    public List<RoyalWarPayConf> getRoyalWarPayConfByChannel(String channel) {
        channel = getPaymentChannel(channel);
        return royalWarPayConfChannelMap.get(channel);
    }

    public Map<String, List<RoyalWarPayConf>> getRoyalWarPayConfByChannel() {
        return royalWarPayConfChannelMap;
    }

    public RoyalWarPayConf getRoyalWarPaymentConf(String confKey) {
        return royalWarPayConfMap.get(confKey);
    }

    public Map<String, RoyalWarPayConf> getRoyalWarPaymentConfMap() {
        return royalWarPayConfMap;
    }

    public boolean isValidRoyalWarPaymentProductId(String productId) {
        for (PaymentConf conf : this.royalWarPayConfMap.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isRoyalWarPaymentGid(int gid) {
        for (RoyalWarPayConf conf : royalWarPayConfMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public RoyalWarPayConf getRoyalWarPaymentConfByGid(int gid) {
        return royalWarPayConfGidMap.get(gid);
    }

    public Map<Integer, RoyalWarPayConf> getRoyalWarPaymentConfGidKeyMap() {
        return royalWarPayConfGidMap;
    }

    public Map<String, List<UnrivaledTalentPayConf>> getUnrivaledTalentPayConfChannelMap() {
        return unrivaledTalentPayConfChannelMap;
    }

    public List<UnrivaledTalentPayConf> getUnrivaledTalentPayConfChannelList(String channel) {
        return unrivaledTalentPayConfChannelMap.get(getPaymentChannel(channel));
    }

    public Map<String, UnrivaledTalentPayConf> getUnrivaledTalentPayConfMap() {
        return unrivaledTalentPayConfMap;
    }

    public Map<Integer, UnrivaledTalentPayConf> getUnrivaledTalentPayConfGidMap() {
        return unrivaledTalentPayConfGidMap;
    }

    public boolean isValidUnrivaledTalentPaymentGid(int gid) {
        for (UnrivaledTalentPayConf conf : unrivaledTalentPayConfGidMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidUnrivaledTalentPaymentProductId(String productId) {
        for (PaymentConf conf : this.unrivaledTalentPayConfMap.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public Map<String, List<TrialPaymentConf>> getTrialPaymentConfChannelMap() {
        return trialPaymentConfChannelMap;
    }

    public Map<String, TrialPaymentConf> getTrialPaymentConfMap() {
        return trialPaymentConfMap;
    }

    public Map<Integer, TrialPaymentConf> getTrialPaymentConfGidMap() {
        return trialPaymentConfGidMap;
    }

    public List<TrialPaymentConf> getTrialPaymentConfChannelList(String channel) {
        return trialPaymentConfChannelMap.get(getPaymentChannel(channel));
    }

    public boolean isValidTrialPaymentProductId(String productId) {
        for (PaymentConf conf : this.trialPaymentConfMap.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidTrialPaymentGid(int gid) {
        for (TrialPaymentConf conf : trialPaymentConfGidMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidUraniumWishCardPaymentProductId(String productId) {
        for (PaymentConf conf : this.uraniumWishCardPayConfMap.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidUraniumWishCardPaymentGid(int gid) {
        for (UraniumWishCardPayConf conf : uraniumWishCardPayConfGidKeyMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public Map<String, FifthAnniversaryGiveFlowerPayConf> getFifthAnniversaryGiveFlowerMap() {
        return fifthAnniversaryGiveFlowerPayConfMap;
    }

    public boolean isValidFifthAnniversaryGiveFlowerPaymentProductId(String productId) {
        for (PaymentConf conf : this.fifthAnniversaryGiveFlowerPayConfMap.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidFifthAnniversaryGiveFlowerPaymentGid(int gid) {
        for (FifthAnniversaryGiveFlowerPayConf conf : fifthAnniversaryGiveFlowerPayConfGidKeyMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidSignBattlePassPaymentGid(int gid) {
        for (SignBattlePassPayConf conf : signBattlePassPayConfGidKeyMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidSignBattlePassPaymentProductId(String productId) {
        for (PaymentConf conf : this.signBattlePassPayConfMap.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public FifthAnniversaryGiveFlowerPayConf getFifthAnniversaryGiveFlowerPayConf(int gid) {
        return fifthAnniversaryGiveFlowerPayConfGidKeyMap.get(gid);
    }

    public List<FifthAnniversaryGiveFlowerPayConf> getFifthAnniversaryGiveFlowerPayConfList(String channel) {
        return fifthAnniversaryGiveFlowerConfChannelMap.get(getPaymentChannel(channel));
    }

    public Map<String, SignBattlePassPayConf> getSignBattlePassPayConfMap() {
        return signBattlePassPayConfMap;
    }

    public SignBattlePassPayConf getSignBattlePassPayConf(int gid) {
        return signBattlePassPayConfGidKeyMap.get(gid);
    }

    public SignBattlePassPayConf getSignBattlePassPayConf(String channel) {
        return signBattlePassPayConfChannelMap.get(getPaymentChannel(channel));
    }

    public List<ExpeditionWarPreparePaymentConf> getExpeditionWarPreparePayConfList(String channel) {
        return expeditionWarPreparePaymentConfChannelMap.get(getPaymentChannel(channel));
    }

    public ExpeditionWarPreparePaymentConf getExpeditionWarPreparePayConf(int gid) {
        return expeditionWarPreparePaymentConfGidMap.get(gid);
    }

    public UnrivaledMonthlyPayConf getUnrivaledMonthlyPayConf(int gid) {
        return unrivaledMonthlyPayConfGidMap.get(gid);
    }

    public List<UnrivaledMonthlyPayConf> getUnrivaledMonthlyPayConfList(String channel) {
        return unrivaledMonthlyPayConfChannelMap.get(getPaymentChannel(channel));
    }

    public boolean isValidUnrivaledMonthlyPaymentProductId(String productId) {
        for (PaymentConf conf : this.unrivaledMonthlyPayConfMap.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidUnrivaledMonthlyPaymentGid(int gid) {
        for (UnrivaledMonthlyPayConf conf : unrivaledMonthlyPayConfGidMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidExpeditionWarPreparePaymentProductId(String productId) {
        for (PaymentConf conf : this.expeditionWarPreparePaymentConfMap.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isValidExpeditionWarPreparePaymentGid(int gid) {
        for (ExpeditionWarPreparePaymentConf conf : expeditionWarPreparePaymentConfGidMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public Map<String, ExpeditionWarPreparePaymentConf> getExpeditionWarPreparePayConfMap() {
        return expeditionWarPreparePaymentConfMap;
    }


    public Map<String, UnrivaledMonthlyPayConf> getUnrivaledMonthlyPayConfMap() {
        return unrivaledMonthlyPayConfMap;
    }

    private void addSurvivalWarPayConf(SurvivalWarPayConf conf) {
        List<SurvivalWarPayConf> confList = survivalWarPayConfChannelMap.get(conf.getPaymentChannel());
        if (confList == null) {
            confList = Lists.newArrayList();
            survivalWarPayConfChannelMap.put(conf.getPaymentChannel(), confList);
        }
        confList.add(conf);
        survivalWarPayConfMap.put(conf.getConfKey(), conf);
        survivalWarPayConfGidMap.put(conf.getGid(), conf);
    }

    public List<SurvivalWarPayConf> getSurvivalWarPayConfByChannel(String channel) {
        channel = getPaymentChannel(channel);
        return survivalWarPayConfChannelMap.get(channel);
    }

    public Map<String, List<SurvivalWarPayConf>> getSurvivalWarPayConfByChannel() {
        return survivalWarPayConfChannelMap;
    }

    public SurvivalWarPayConf getSurvivalWarPaymentConf(String confKey) {
        return survivalWarPayConfMap.get(confKey);
    }

    public Map<String, SurvivalWarPayConf> getSurvivalWarPaymentConfMap() {
        return survivalWarPayConfMap;
    }

    public boolean isValidSurvivalWarPaymentProductId(String productId) {
        for (PaymentConf conf : this.survivalWarPayConfMap.values()) {
            if (StringUtils.equals(productId, conf.getProductId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isSurvivalWarPaymentGid(int gid) {
        for (SurvivalWarPayConf conf : survivalWarPayConfMap.values()) {
            if (conf.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

    public SurvivalWarPayConf getSurvivalWarPaymentConfByGid(int gid) {
        return survivalWarPayConfGidMap.get(gid);
    }

    public Map<Integer, SurvivalWarPayConf> getSurvivalWarPaymentConfGidKeyMap() {
        return survivalWarPayConfGidMap;
    }

    public Map<Integer, WebGiftPayConf> getWebGiftPayConfMap() {
        return webGiftPayConfMap;
    }
}