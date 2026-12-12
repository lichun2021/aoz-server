package com.camelgames.doomsdayserver.service.items;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ItemViewType;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.StoreType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.BattlePassTaskType;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceItem;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserDonateInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.UnrivaledMonthlyActivityConf;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.mail.SysMail;
import com.camelgames.doomsdayserver.bean.newminigame.UnrivaledMonthlyActivityItem;
import com.camelgames.doomsdayserver.configs.AllianceStoreConf;
import com.camelgames.doomsdayserver.configs.AllianceStoreConf.AllianceStoreLevelConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.log.RewardLog.RewardLogRequestType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewItemExtra;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShopItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AllianceItemService;
import com.camelgames.doomsdayserver.service.BattlePassService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.ActivityItemInterface;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.UnrivaledMonthlyActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.items.processor.AllianceGiftsProcessor1;
import com.camelgames.doomsdayserver.service.items.processor.AllianceGiftsProcessor2;
import com.camelgames.doomsdayserver.service.items.processor.AllianceGiftsProcessor3;
import com.camelgames.doomsdayserver.service.items.processor.AllianceRedPackageProcessor;
import com.camelgames.doomsdayserver.service.items.processor.ArmamentBoxProcessor;
import com.camelgames.doomsdayserver.service.items.processor.ArmamentSeniorBoxProcessor;
import com.camelgames.doomsdayserver.service.items.processor.BuildPermanetQueueProcessor;
import com.camelgames.doomsdayserver.service.items.processor.ChangeUserAvatarProcessor;
import com.camelgames.doomsdayserver.service.items.processor.ChangeUserNameProcessor;
import com.camelgames.doomsdayserver.service.items.processor.MarchSpeedUpProcessor;
import com.camelgames.doomsdayserver.service.items.processor.MgSoliderCardProcessor;
import com.camelgames.doomsdayserver.service.items.processor.MoveInnerBuildingProcessor;
import com.camelgames.doomsdayserver.service.items.processor.PetStaminaWaterProcessor;
import com.camelgames.doomsdayserver.service.items.processor.RallyRecallProcessor;
import com.camelgames.doomsdayserver.service.items.processor.RecallProcessor;
import com.camelgames.doomsdayserver.service.items.processor.ResetUserTechProcessor;
import com.camelgames.doomsdayserver.service.items.processor.ShopinFreeProcessor;
import com.camelgames.doomsdayserver.service.items.processor.SoliderCardProcessor;
import com.camelgames.doomsdayserver.service.items.processor.SpyEyeProcessor;
import com.camelgames.doomsdayserver.service.items.processor.StaminaWaterProcessor;
import com.camelgames.doomsdayserver.service.items.processor.SummonMonsterProcessor;
import com.camelgames.doomsdayserver.service.items.processor.TitanStaminaWaterProcessor;
import com.camelgames.doomsdayserver.service.items.processor.TreasureMapBoxProcess;
import com.camelgames.doomsdayserver.service.items.processor.TreasureMapProcessor;
import com.camelgames.doomsdayserver.service.items.processor.VipActiveProcessor;
import com.camelgames.doomsdayserver.service.items.processor.VipPointProcessor;
import com.camelgames.doomsdayserver.service.items.processor.WallHpRecoverCountProcessor;
import com.camelgames.doomsdayserver.service.items.processor.WarBroadcastProcessor;
import com.camelgames.doomsdayserver.service.items.processor.WarHornProcessor;
import com.camelgames.doomsdayserver.service.items.processor.WithdrawalCardProcessor;
import com.camelgames.doomsdayserver.service.items.processor.ZombieSoliderCardProcessor;
import com.camelgames.doomsdayserver.service.items.processor.box.BadgeBox1Processor;
import com.camelgames.doomsdayserver.service.items.processor.box.BadgeBox2Processor;
import com.camelgames.doomsdayserver.service.items.processor.box.BadgeBox3Processor;
import com.camelgames.doomsdayserver.service.items.processor.box.BadgeBox4Processor;
import com.camelgames.doomsdayserver.service.items.processor.box.BadgeBoxProcessor;
import com.camelgames.doomsdayserver.service.items.processor.box.BlueHeroPieceBoxProcessor;
import com.camelgames.doomsdayserver.service.items.processor.box.BubbleBox1Processor;
import com.camelgames.doomsdayserver.service.items.processor.box.BubbleBox2Processor;
import com.camelgames.doomsdayserver.service.items.processor.box.ChallengerBox;
import com.camelgames.doomsdayserver.service.items.processor.box.ChallengerBox1;
import com.camelgames.doomsdayserver.service.items.processor.box.CityBox1Processor;
import com.camelgames.doomsdayserver.service.items.processor.box.CityBox2Processor;
import com.camelgames.doomsdayserver.service.items.processor.box.CookieProcessor;
import com.camelgames.doomsdayserver.service.items.processor.box.DiamondBox1Processor;
import com.camelgames.doomsdayserver.service.items.processor.box.DiamondBox2Processor;
import com.camelgames.doomsdayserver.service.items.processor.box.DiamondBox3Processor;
import com.camelgames.doomsdayserver.service.items.processor.box.DiamondBox4Processor;
import com.camelgames.doomsdayserver.service.items.processor.box.DiamondBox5Processor;
import com.camelgames.doomsdayserver.service.items.processor.box.DiamondBox6Processor;
import com.camelgames.doomsdayserver.service.items.processor.box.DiamondBox7Processor;
import com.camelgames.doomsdayserver.service.items.processor.box.DiamondBox8Processor;
import com.camelgames.doomsdayserver.service.items.processor.box.DiamondBox9Processor;
import com.camelgames.doomsdayserver.service.items.processor.box.ExpiredBoxProcessor;
import com.camelgames.doomsdayserver.service.items.processor.box.FireworksCardProcessor;
import com.camelgames.doomsdayserver.service.items.processor.box.FruitProcessor;
import com.camelgames.doomsdayserver.service.items.processor.box.HeroPieceBoxProcessor;
import com.camelgames.doomsdayserver.service.items.processor.box.HeroSkillBoxProcessor;
import com.camelgames.doomsdayserver.service.items.processor.box.ItemArmamentExchangeProcessor;
import com.camelgames.doomsdayserver.service.items.processor.box.ItemChooseBoxProcessor;
import com.camelgames.doomsdayserver.service.items.processor.box.ItemHeroSkinBoxProcessor;
import com.camelgames.doomsdayserver.service.items.processor.box.ItemPetSkillBoxProcessor;
import com.camelgames.doomsdayserver.service.items.processor.box.ItemTitanSkinChipBoxProcessor;
import com.camelgames.doomsdayserver.service.items.processor.box.LuckyBoxGoldProcessor;
import com.camelgames.doomsdayserver.service.items.processor.box.LuckyBoxMagicCrystalProcessor;
import com.camelgames.doomsdayserver.service.items.processor.box.LuckyBoxProcessor;
import com.camelgames.doomsdayserver.service.items.processor.box.LuckyBoxProcessor2;
import com.camelgames.doomsdayserver.service.items.processor.box.LuckyBoxProcessor3;
import com.camelgames.doomsdayserver.service.items.processor.box.LuckyBoxProcessor4;
import com.camelgames.doomsdayserver.service.items.processor.box.MaterialCard1Processor;
import com.camelgames.doomsdayserver.service.items.processor.box.MaterialCard2Processor;
import com.camelgames.doomsdayserver.service.items.processor.box.MuttonProcessor;
import com.camelgames.doomsdayserver.service.items.processor.box.TitanBoxProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.AddDungeonHpProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.AttackDungeonMonsterItemProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.AttackPlus2Processor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.AttackPlusProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.AttackWorldBossItemProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.BattleNpcAttAsAttackerProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.BattleNpcHpAsAttackerProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.BuildQueueProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.ExpansionTeamItem2Processor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.ExpansionTeamItemProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.FarmSpeedProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.FastNpcProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.FogProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.FoodConsumptionOffProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.HpPlus2Processor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.HpPlusProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.ProtectProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.effects.*;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.resadd.FoodProductionAddProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.resadd.IronProductionAddProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.resadd.MagicCrystalProductionAddProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.resadd.StoneProductionAddProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.resadd.WoodProductionAddProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citymove.MoveCityAdvanceProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citymove.MoveCityAllianceProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citymove.MoveCityInTerritoryProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citymove.MoveCityRandomProcessor;
import com.camelgames.doomsdayserver.service.items.processor.respack.CrystalCoinPackProcessor;
import com.camelgames.doomsdayserver.service.items.processor.respack.FoodPackProcessor;
import com.camelgames.doomsdayserver.service.items.processor.respack.HighEnergeOrePackProcessor;
import com.camelgames.doomsdayserver.service.items.processor.respack.IronPackProcessor;
import com.camelgames.doomsdayserver.service.items.processor.respack.LuckyCoinPackProcessor;
import com.camelgames.doomsdayserver.service.items.processor.respack.MojoGiftPackageProcessor;
import com.camelgames.doomsdayserver.service.items.processor.respack.OilPackProcessor;
import com.camelgames.doomsdayserver.service.items.processor.respack.PcoinPackProcessor;
import com.camelgames.doomsdayserver.service.items.processor.respack.RareEarthPackProcessor;
import com.camelgames.doomsdayserver.service.items.processor.respack.RefugeePackProcessor;
import com.camelgames.doomsdayserver.service.items.processor.respack.ResBoxProcessor;
import com.camelgames.doomsdayserver.service.items.processor.respack.UserXpCardProcessor;
import com.camelgames.doomsdayserver.service.items.processor.rewardbox.AudioVisualRestrictedGiftBagProcessor;
import com.camelgames.doomsdayserver.service.items.processor.rewardbox.CityLevelBoxProcessor;
import com.camelgames.doomsdayserver.service.items.processor.rewardbox.NewPlayerLimitedGiftBoxProcessor;
import com.camelgames.doomsdayserver.service.items.processor.rewardbox.SuitBox1Processor;
import com.camelgames.doomsdayserver.service.items.processor.rewardbox.SuitBox2Processor;
import com.camelgames.doomsdayserver.service.items.processor.speedup.BuildingSpeedupProcessor;
import com.camelgames.doomsdayserver.service.items.processor.speedup.CureSpeedUpProcessor;
import com.camelgames.doomsdayserver.service.items.processor.speedup.RecruitSpeedupProcessor;
import com.camelgames.doomsdayserver.service.items.processor.speedup.ResearchSpeedupProcessor;
import com.camelgames.doomsdayserver.service.items.processor.speedup.SpeedUpProcessor;
import com.camelgames.doomsdayserver.service.newminigame.UnrivaledMonthlyActivityService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.EntryObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class ItemService {

    public static ItemService instance;

    private static Map<GlobalType, UsableItemProcessor> itemProcessors = Maps.newHashMap();

    protected GameStorageManager storageManager;

    public static final Set<Class<? extends UsableItemProcessor>> ProcessorClazzCo = Sets.newConcurrentHashSet();

    static {
        ProcessorClazzCo.add(FoodProductionAddProcessor.class);
        ProcessorClazzCo.add(IronProductionAddProcessor.class);
        ProcessorClazzCo.add(StoneProductionAddProcessor.class);
        ProcessorClazzCo.add(WoodProductionAddProcessor.class);

        ProcessorClazzCo.add(FogProcessor.class);
        ProcessorClazzCo.add(AttackPlusProcessor.class);
        ProcessorClazzCo.add(BattleNpcAttAsAttackerProcessor.class);
        ProcessorClazzCo.add(BattleNpcHpAsAttackerProcessor.class);
        ProcessorClazzCo.add(BuildQueueProcessor.class);
        ProcessorClazzCo.add(BuildPermanetQueueProcessor.class);
        ProcessorClazzCo.add(FarmSpeedProcessor.class);
        ProcessorClazzCo.add(FoodConsumptionOffProcessor.class);
        ProcessorClazzCo.add(HpPlusProcessor.class);
        ProcessorClazzCo.add(ProtectProcessor.class);
        ProcessorClazzCo.add(VipActiveProcessor.class);

        ProcessorClazzCo.add(MoveCityAdvanceProcessor.class);
        ProcessorClazzCo.add(MoveCityRandomProcessor.class);
        ProcessorClazzCo.add(MoveCityAllianceProcessor.class);

        ProcessorClazzCo.add(FoodPackProcessor.class);
        ProcessorClazzCo.add(RareEarthPackProcessor.class);
        ProcessorClazzCo.add(MojoGiftPackageProcessor.class);
        ProcessorClazzCo.add(IronPackProcessor.class);
        ProcessorClazzCo.add(OilPackProcessor.class);
        ProcessorClazzCo.add(RefugeePackProcessor.class);

        ProcessorClazzCo.add(BuildingSpeedupProcessor.class);
        ProcessorClazzCo.add(CureSpeedUpProcessor.class);
        ProcessorClazzCo.add(RecruitSpeedupProcessor.class);
        ProcessorClazzCo.add(ResearchSpeedupProcessor.class);
        ProcessorClazzCo.add(SpeedUpProcessor.class);

        ProcessorClazzCo.add(MoveInnerBuildingProcessor.class);
        ProcessorClazzCo.add(ChangeUserAvatarProcessor.class);
        ProcessorClazzCo.add(ChangeUserNameProcessor.class);
        ProcessorClazzCo.add(MarchSpeedUpProcessor.class);
        ProcessorClazzCo.add(RecallProcessor.class);
        ProcessorClazzCo.add(SoliderCardProcessor.class);
        ProcessorClazzCo.add(MgSoliderCardProcessor.class);
        ProcessorClazzCo.add(StaminaWaterProcessor.class);
        //        ProcessorClazzCo.add(StopBurningThenRecoverHpProcessor.class);
        ProcessorClazzCo.add(UserXpCardProcessor.class);
        ProcessorClazzCo.add(ResetUserTechProcessor.class);
        ProcessorClazzCo.add(VipPointProcessor.class);
        ProcessorClazzCo.add(WallHpRecoverCountProcessor.class);
        ProcessorClazzCo.add(WithdrawalCardProcessor.class);
        ProcessorClazzCo.add(RallyRecallProcessor.class);
        ProcessorClazzCo.add(MaterialCard1Processor.class);
        ProcessorClazzCo.add(MaterialCard2Processor.class);
        ProcessorClazzCo.add(WarHornProcessor.class);
        ProcessorClazzCo.add(ExpansionTeamItemProcessor.class);
        ProcessorClazzCo.add(ExpansionTeamItem2Processor.class);
        ProcessorClazzCo.add(MoveCityInTerritoryProcessor.class);
        ProcessorClazzCo.add(CrystalCoinPackProcessor.class);
        ProcessorClazzCo.add(LuckyCoinPackProcessor.class);
        ProcessorClazzCo.add(FruitProcessor.class);
        ProcessorClazzCo.add(CookieProcessor.class);
        ProcessorClazzCo.add(MuttonProcessor.class);
        ProcessorClazzCo.add(ExpiredBoxProcessor.class);
        ProcessorClazzCo.add(WarBroadcastProcessor.class);
        ProcessorClazzCo.add(SpyEyeProcessor.class);
        ProcessorClazzCo.add(ResBoxProcessor.class);
        ProcessorClazzCo.add(CityEffect1Processor.class);
        ProcessorClazzCo.add(CityEffect2Processor.class);
        ProcessorClazzCo.add(CityEffect3Processor.class);
        ProcessorClazzCo.add(CityEffect4Processor.class);
        ProcessorClazzCo.add(CityEffect5Processor.class);
        ProcessorClazzCo.add(CityEffect6Processor.class);
        ProcessorClazzCo.add(CityEffect7Processor.class);
        ProcessorClazzCo.add(CityEffect8Processor.class);
        ProcessorClazzCo.add(CityEffect9Processor.class);
        ProcessorClazzCo.add(CityEffect10Processor.class);
        ProcessorClazzCo.add(CityEffect11Processor.class);
        ProcessorClazzCo.add(CityEffect12Processor.class);
        ProcessorClazzCo.add(CityEffect13Processor.class);
        ProcessorClazzCo.add(CityEffect14Processor.class);
        ProcessorClazzCo.add(CityEffect15Processor.class);
        ProcessorClazzCo.add(CityEffect16Processor.class);
        ProcessorClazzCo.add(CityEffect17Processor.class);
        ProcessorClazzCo.add(CityEffect18Processor.class);
        ProcessorClazzCo.add(CityEffect19Processor.class);
        ProcessorClazzCo.add(CityEffect20Processor.class);
        ProcessorClazzCo.add(CityEffect21Processor.class);
        ProcessorClazzCo.add(CityEffect22Processor.class);
        ProcessorClazzCo.add(CityEffect23Processor.class);
        ProcessorClazzCo.add(CityEffect24Processor.class);
        ProcessorClazzCo.add(CityEffect25Processor.class);
        
        ProcessorClazzCo.add(ChatEffect1Processor.class);
        ProcessorClazzCo.add(ChatEffect2Processor.class);
        ProcessorClazzCo.add(ChatEffect3Processor.class);
        ProcessorClazzCo.add(ChatEffect4Processor.class);
        ProcessorClazzCo.add(ChatEffect5Processor.class);
        ProcessorClazzCo.add(ChatEffect6Processor.class);
        ProcessorClazzCo.add(ChatEffect7Processor.class);
        ProcessorClazzCo.add(ChatEffect8Processor.class);
        ProcessorClazzCo.add(ChatEffect9Processor.class);
        ProcessorClazzCo.add(ChatEffect10Processor.class);
        ProcessorClazzCo.add(ChatEffect11Processor.class);
        ProcessorClazzCo.add(ChatEffect12Processor.class);
        ProcessorClazzCo.add(ChatEffect13Processor.class);
        ProcessorClazzCo.add(ChatEffect14Processor.class);
        ProcessorClazzCo.add(ChatEffect15Processor.class);
        ProcessorClazzCo.add(ChatEffect16Processor.class);
        ProcessorClazzCo.add(ChatEffect17Processor.class);
        ProcessorClazzCo.add(ChatEffect18Processor.class);
        ProcessorClazzCo.add(ChatEffect19Processor.class);
        ProcessorClazzCo.add(ChatEffect20Processor.class);
        ProcessorClazzCo.add(ChatEffect21Processor.class);
        ProcessorClazzCo.add(ChatEffect22Processor.class);
        ProcessorClazzCo.add(ChatEffect23Processor.class);
        ProcessorClazzCo.add(ChatEffect24Processor.class);
        ProcessorClazzCo.add(ChatEffect25Processor.class);
        ProcessorClazzCo.add(ChatEffect26Processor.class);
        ProcessorClazzCo.add(ChatEffect27Processor.class);
        ProcessorClazzCo.add(ChatEffect28Processor.class);
        ProcessorClazzCo.add(ChatEffect29Processor.class);
        ProcessorClazzCo.add(ChatEffect30Processor.class);

        ProcessorClazzCo.add(CityDecoration1Processor.class);
        ProcessorClazzCo.add(CityDecoration2Processor.class);
        ProcessorClazzCo.add(CityDecoration3Processor.class);
        ProcessorClazzCo.add(CityDecoration4Processor.class);

        ProcessorClazzCo.add(MagicCrystalProductionAddProcessor.class);

        ProcessorClazzCo.add(PetStaminaWaterProcessor.class);
        ProcessorClazzCo.add(ItemPetSkillBoxProcessor.class);
        ProcessorClazzCo.add(AllianceRedPackageProcessor.class);
        ProcessorClazzCo.add(SummonMonsterProcessor.class);
        ProcessorClazzCo.add(TreasureMapBoxProcess.class);
        ProcessorClazzCo.add(TreasureMapProcessor.class);
        ProcessorClazzCo.add(BubbleBox1Processor.class);
        ProcessorClazzCo.add(BubbleBox2Processor.class);
        ProcessorClazzCo.add(CityBox2Processor.class);
        ProcessorClazzCo.add(CityBox1Processor.class);
        ProcessorClazzCo.add(FastNpcProcessor.class);
        ProcessorClazzCo.add(SuitBox1Processor.class);
        ProcessorClazzCo.add(SuitBox2Processor.class);
        ProcessorClazzCo.add(BadgeBoxProcessor.class);
        ProcessorClazzCo.add(HpPlus2Processor.class);
        ProcessorClazzCo.add(AttackPlus2Processor.class);
        ProcessorClazzCo.add(ShopinFreeProcessor.class);
        ProcessorClazzCo.add(HeroSkillBoxProcessor.class);
        ProcessorClazzCo.add(HeroPieceBoxProcessor.class);
        ProcessorClazzCo.add(BlueHeroPieceBoxProcessor.class);
        ProcessorClazzCo.add(HighEnergeOrePackProcessor.class);
        ProcessorClazzCo.add(CityLevelBoxProcessor.class);
        ProcessorClazzCo.add(AudioVisualRestrictedGiftBagProcessor.class);
        ProcessorClazzCo.add(NewPlayerLimitedGiftBoxProcessor.class);
        ProcessorClazzCo.add(AttackWorldBossItemProcessor.class);
        ProcessorClazzCo.add(LuckyBoxProcessor.class);
        ProcessorClazzCo.add(AllianceGiftsProcessor1.class);
        ProcessorClazzCo.add(AllianceGiftsProcessor2.class);
        ProcessorClazzCo.add(AllianceGiftsProcessor3.class);
        ProcessorClazzCo.add(LuckyBoxProcessor2.class);
        ProcessorClazzCo.add(LuckyBoxProcessor3.class);
        ProcessorClazzCo.add(LuckyBoxProcessor4.class);
        ProcessorClazzCo.add(FireworksCardProcessor.class);
        ProcessorClazzCo.add(LuckyBoxGoldProcessor.class);
        ProcessorClazzCo.add(LuckyBoxMagicCrystalProcessor.class);
        ProcessorClazzCo.add(DiamondBox1Processor.class);
        ProcessorClazzCo.add(DiamondBox2Processor.class);
        ProcessorClazzCo.add(DiamondBox3Processor.class);
        ProcessorClazzCo.add(DiamondBox4Processor.class);
        ProcessorClazzCo.add(DiamondBox5Processor.class);
        ProcessorClazzCo.add(DiamondBox6Processor.class);
        ProcessorClazzCo.add(DiamondBox7Processor.class);
        ProcessorClazzCo.add(DiamondBox8Processor.class);
        ProcessorClazzCo.add(DiamondBox9Processor.class);
        ProcessorClazzCo.add(PcoinPackProcessor.class);
        ProcessorClazzCo.add(IconBoxEffect1Processor.class);
        ProcessorClazzCo.add(IconBoxEffect2Processor.class);
        ProcessorClazzCo.add(IconBoxEffect3Processor.class);
        ProcessorClazzCo.add(IconBoxEffect4Processor.class);
        ProcessorClazzCo.add(IconBoxEffect5Processor.class);
        ProcessorClazzCo.add(IconBoxEffect6Processor.class);
        ProcessorClazzCo.add(IconBoxEffect7Processor.class);
        ProcessorClazzCo.add(IconBoxEffect8Processor.class);
        ProcessorClazzCo.add(IconBoxEffect9Processor.class);
        ProcessorClazzCo.add(IconBoxEffect10Processor.class);
        ProcessorClazzCo.add(IconBoxEffect11Processor.class);
        ProcessorClazzCo.add(IconBoxEffect12Processor.class);
        ProcessorClazzCo.add(IconBoxEffect13Processor.class);
        ProcessorClazzCo.add(IconBoxEffect14Processor.class);
        ProcessorClazzCo.add(IconBoxEffect15Processor.class);
        ProcessorClazzCo.add(IconBoxEffect16Processor.class);
        ProcessorClazzCo.add(IconBoxEffect17Processor.class);
        ProcessorClazzCo.add(IconBoxEffect18Processor.class);
        ProcessorClazzCo.add(IconBoxEffect19Processor.class);
        ProcessorClazzCo.add(IconBoxEffect20Processor.class);
        ProcessorClazzCo.add(IconBoxEffect21Processor.class);
        ProcessorClazzCo.add(IconBoxEffect22Processor.class);
        ProcessorClazzCo.add(IconBoxEffect23Processor.class);
        ProcessorClazzCo.add(IconBoxEffect24Processor.class);
        
        ProcessorClazzCo.add(TitleEffectEliteCommanderProcessor.class);
        ProcessorClazzCo.add(TitleEffectStrongCommanderProcessor.class);
        ProcessorClazzCo.add(TitleEffectPresidentProcessor.class);
        ProcessorClazzCo.add(TitleEffectGovernorProcessor.class);
        ProcessorClazzCo.add(TitleEffectSuperCarnivalStrongCommanderProcessor.class);
        ProcessorClazzCo.add(TitleEffectSuperCarnivalEliteCommanderProcessor.class);
        ProcessorClazzCo.add(TitleEffectSpaceWarStrongCommanderProcessor.class);
        ProcessorClazzCo.add(TitleEffectSpaceWarEliteCommanderProcessor.class);
        ProcessorClazzCo.add(TitleEffectCatchFishProcessor.class);
        ProcessorClazzCo.add(TitleEffectInCityWarProcessor.class);
        ProcessorClazzCo.add(TitleEffectGiveFlowerProcessor.class);
        ProcessorClazzCo.add(TitleEffectReceiveFlowerProcessor.class);


        ProcessorClazzCo.add(MarchEffect1Processor.class);
        ProcessorClazzCo.add(MarchEffect2Processor.class);
        ProcessorClazzCo.add(MarchEffect3Processor.class);
        ProcessorClazzCo.add(MarchEffect4Processor.class);
        ProcessorClazzCo.add(MarchEffect5Processor.class);
        ProcessorClazzCo.add(MarchEffect6Processor.class);
        ProcessorClazzCo.add(MarchEffect7Processor.class);
        ProcessorClazzCo.add(MarchEffect8Processor.class);
        ProcessorClazzCo.add(MarchEffect9Processor.class);
        ProcessorClazzCo.add(MarchEffect10Processor.class);
        ProcessorClazzCo.add(MarchEffect11Processor.class);
        ProcessorClazzCo.add(MarchEffect12Processor.class);
        ProcessorClazzCo.add(MarchEffect13Processor.class);
        ProcessorClazzCo.add(MarchEffect14Processor.class);
        ProcessorClazzCo.add(MarchEffect15Processor.class);
        ProcessorClazzCo.add(MarchEffect16Processor.class);
        ProcessorClazzCo.add(MarchEffect17Processor.class);
        ProcessorClazzCo.add(MarchEffect18Processor.class);
        ProcessorClazzCo.add(MarchEffect19Processor.class);
        ProcessorClazzCo.add(MarchEffect20Processor.class);
        ProcessorClazzCo.add(MarchEffect21Processor.class);
        ProcessorClazzCo.add(MarchEffect22Processor.class);
        ProcessorClazzCo.add(MarchEffect23Processor.class);
        ProcessorClazzCo.add(MarchEffect24Processor.class);
        ProcessorClazzCo.add(MarchEffect25Processor.class);

        ProcessorClazzCo.add(FireworkEffect1Processor.class);
        ProcessorClazzCo.add(FireworkEffect2Processor.class);
        ProcessorClazzCo.add(FireworkEffect3Processor.class);
        ProcessorClazzCo.add(FireworkEffect4Processor.class);
        ProcessorClazzCo.add(FireworkEffect5Processor.class);
        ProcessorClazzCo.add(FireworkEffect6Processor.class);
        ProcessorClazzCo.add(FireworkEffect7Processor.class);
        ProcessorClazzCo.add(FireworkEffect8Processor.class);
        ProcessorClazzCo.add(FireworkEffect9Processor.class);
        ProcessorClazzCo.add(FireworkEffect10Processor.class);
        ProcessorClazzCo.add(FireworkEffect11Processor.class);
        ProcessorClazzCo.add(FireworkEffect12Processor.class);

        ProcessorClazzCo.add(AddDungeonHpProcessor.class);
        ProcessorClazzCo.add(AttackDungeonMonsterItemProcessor.class);

        ProcessorClazzCo.add(ChallengerBox.class);
        ProcessorClazzCo.add(ChallengerBox1.class);
        ProcessorClazzCo.add(TitleEffectExpeditionSuit1Processor.class);
        ProcessorClazzCo.add(TitleEffectExpeditionSuit2Processor.class);
        ProcessorClazzCo.add(TitleEffectExpeditionSuit3Processor.class);
        ProcessorClazzCo.add(TitanStaminaWaterProcessor.class);
        ProcessorClazzCo.add(TitanBoxProcessor.class);
        ProcessorClazzCo.add(ItemChooseBoxProcessor.class);
        ProcessorClazzCo.add(ZombieSoliderCardProcessor.class);
        ProcessorClazzCo.add(ArmamentBoxProcessor.class);
        ProcessorClazzCo.add(ArmamentSeniorBoxProcessor.class);
        ProcessorClazzCo.add(ItemArmamentExchangeProcessor.class);
        ProcessorClazzCo.add(TitleEffect5Processor.class);
        ProcessorClazzCo.add(BadgeBox1Processor.class);
        ProcessorClazzCo.add(BadgeBox2Processor.class);
        ProcessorClazzCo.add(BadgeBox3Processor.class);
        ProcessorClazzCo.add(BadgeBox4Processor.class);
        ProcessorClazzCo.add(ItemTitanSkinChipBoxProcessor.class);
        ProcessorClazzCo.add(ItemHeroSkinBoxProcessor.class);

        try {
            for (Class<? extends UsableItemProcessor> clazz : ProcessorClazzCo) {
                UsableItemProcessor processor = clazz.newInstance();
                itemProcessors.put(processor.type(), processor);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public ItemService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public <T extends EntryObject> List<T> findByOwnerId(Class<T> clazz, long ownerId) {
        return this.storageManager.query(clazz, ownerId);
    }

    public void create(ItemInfo itemInfo) {
        storageManager.create(itemInfo);
        CommonResponse.addCreateView(itemInfo.getUserId(), itemInfo.toView());
    }

    public void update(ItemInfo itemInfo) {
        storageManager.update(itemInfo);
        CommonResponse.addUpdateView(itemInfo.getUserId(), itemInfo.toView());
    }

    public void delete(ItemInfo itemInfo) {
        storageManager.delete(itemInfo);
        CommonResponse.addDeleteView(itemInfo.getUserId(), ViewItem.class, itemInfo.getId());
    }

    public void processLogin(UserInfo user) {
        checkAndMergeInvalidPackage(user);
        checkInvalidOldTitanItem(user);
        checkInvalidUnrivaledMonthlyItem(user);
        deleteExpireItemInfo(user);
        checkMergeSameItem(user);
    }

    public void createUser(UserInfo user) {
        RewardService.getInstance().giveRewards(user, GlobalConf.instance.getInitItem());
    }
    
    public List<Integer> getMyIconBoxGids(long userId) {
        List<Integer> iconBoxes = Lists.newArrayList();
        List<ItemInfo> items = ItemService.instance.findByOwnerId(ItemInfo.class, userId);
        for (ItemInfo item : items) {
            if (GlobalType.isIconBoxSkin(item.getGid())) {
                iconBoxes.add(item.getGid());
            }
        }
        return iconBoxes;
    }
    
    public void buyItem(UserInfo user, final int gid, final int level, final int count) {
        if (count < 0 || count > 10000) {
            throw RPCExceptions.unknow();
        }
        int itemMojo = ItemConfManager.getInstance().getItemConf(gid).getLevelConf(level).getMojo();
        if (count > user.getMojoAndFreeMojo() / itemMojo) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        int mojo = itemMojo * count;
        RewardService.getInstance().pay(user, GlobalType.mojo.id(), mojo);
        RewardService.getInstance().giveReward(user, gid, count, level);
    }

    public ItemInfo getItem(long userId, int gid, int level) {
        List<ItemInfo> items = this.findByOwnerId(ItemInfo.class, userId);
        for (ItemInfo item : items) {
            if (item.getGid() == gid && item.getLevel() == level) {
                return item;
            }
        }
        return null;
    }

    public List<ItemInfo> getItems(long userId, int gid) {
        List<ItemInfo> ret = Lists.newArrayList();
        List<ItemInfo> items = this.findByOwnerId(ItemInfo.class, userId);
        for (ItemInfo item : items) {
            if (item.getGid() == gid) {
                ret.add(item);
            }
        }
        return ret;
    }

    public boolean canBuy(int gid, int level) {
        return ItemConfManager.getInstance().getItemLevelConf(gid, level).isCanBuy();
    }

    public Object useItem(UserInfo user, boolean useMojo, int gid, int level, Object... params) {
        return useItemBatch(user, useMojo, gid, level, 1, params);
    }

    public Object useItemBatch(UserInfo user, boolean useMojo, int gid, int level, int count, Object... params) {
        if (count < 0 || count > 50000) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        Assertion.isTrue(!GlobalType.isActivityItem(gid), RPCErrorType.ErrorDataError, "Item : [%d] is activityItem can not buy", gid);
        if (useMojo) {
            Assertion.isTrue(ItemService.instance.canBuy(gid, level), RPCErrorType.ErrorDataError, "item [%d, %d] can not buy", gid, level);
            int itemMojo = ItemConfManager.getInstance().getItemConf(gid).getLevelConf(level).getMojo();
            if (count > user.getMojoAndFreeMojo() / itemMojo) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
            int mojo = itemMojo * count;
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), mojo); // 扣Mojo
        } else {
            ItemInfo itemInfo = getItem(user.getId(), gid, level);
            if (itemInfo == null) {
                throw RPCExceptions.error(RPCErrorType.ErrorItemNotExists);
            }
            Assertion.isTrue(itemInfo.getCount() > 0, RPCErrorType.ErrorDataError, "Item :[%d] left num %d must greater than 0", itemInfo.getGid(), itemInfo.getCount());
            Assertion.isTrue(itemInfo.getCount() >= count, RPCErrorType.ErrorDataError, "Item :[%d, %d, %d]  num not enough %d", itemInfo.getGid(), itemInfo.getLevel(), itemInfo.getCount(), count);

            ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(itemInfo.getGid(), itemInfo.getLevel());
            Assertion.notNull(conf, "ItemLevelConf Gid : %d     Level: %d not exist", RPCErrorType.ErrorDataError, itemInfo.getGid(), itemInfo.getLevel());
            // 扣道具
            RewardService.getInstance().pay(user, gid, count, level);
        }

        return getUsableItemProcessor(GlobalType.get(gid)).use(user.getId(), gid, level, count, params);
    }



    // --------商店
    public List<ViewShopItem> getStoreItems(UserInfo user, final StoreType storeType) {
        List<ViewShopItem> ret = Lists.newArrayList();
        Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorDataError, "user %d must has join an alliance ", user.getId());
        if (storeType == StoreType.AllianceStore) { // 获取联盟荣誉
            List<AllianceItem> items = AllianceItemService.instance.findByOwnerId(user.getAllianceId());
            for (AllianceItem item : items) {
                ViewShopItem temp = new ViewShopItem();
                temp.gid = item.getGid();
                temp.level = item.getLevel();
                temp.count = item.getCount();

                AllianceStoreConf conf = ConfigManager.getInstance().getAllianceStoreConfMap().get(item.getGid());
                temp.price = conf.getByLevel(item.getLevel()).getXp();

                ret.add(temp);
            }
        } else if (storeType == StoreType.AllianceStoreItem) { // 获取联盟积分
            boolean leader = AllianceService.instance.isAllianceLeader(user.getId());
            List<ViewShopItem> targets = Lists.newArrayList();
            List<ViewShopItem> notargets = Lists.newArrayList();
            for (AllianceStoreConf conf : ConfigManager.getInstance().getAllianceStoreConfMap().values()) {
                for (AllianceStoreLevelConf lvlConf : conf.getLevelConfs()) {
                    ViewShopItem temp = new ViewShopItem();
                    temp.gid = conf.getGid();
                    temp.level = lvlConf.getLvl();
                    temp.price = lvlConf.getScore();
                    if (leader) {
                        temp.target = AllianceItemService.instance.getTarget(user.getAllianceId(), conf.getGid(), lvlConf.getLvl());
                        targets.add(temp);
                    } else {
                        temp.target = 0;
                        notargets.add(temp);
                    }
                }
            }
            ret.addAll(targets);
            ret.addAll(notargets);
        }
        AllianceItemService.instance.clearTip(user.getId(), user.getAllianceId());
        return ret;
    }
    
    public void buyStoreItem(UserInfo user, final StoreType storeType, int gid, int level, int count) {
        if (count < 0 || count > 10000) {
            throw RPCExceptions.unknow();
        }
        if (storeType == StoreType.AllianceStore) {
            Assertion.isTrue(user.hasAlliance(), "user %d not join an alliance", user.getId());

            AllianceStoreConf conf = ConfigManager.getInstance().getAllianceStoreConfMap().get(gid);
            Assertion.notNull(conf, "alliance store conf: %d not exists", gid);
            AllianceStoreLevelConf lvlConf = conf.getByLevel(level);
            Assertion.notNull(lvlConf, "alliance store: %d, %d not exists", gid, level);

            UserDonateInfo donateInfo = AllianceService.instance.getUserDonate(user.getId());
            int s = donateInfo == null ? 0 : donateInfo.getScore();
            if (count > s / lvlConf.getXp()) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }

            // 扣个人的联盟荣誉
            RewardService.getInstance().pay(user, GlobalType.allianceScore.id(), lvlConf.getXp() * count);
            // 处理联盟商店中剩余物品信息
            AllianceItemService.instance.hasEnough(user.getAllianceId(), gid, level, count);
            AllianceItemService.instance.deltaAllianceItem(user.getAllianceId(), gid, level, -count);
            // 加入到玩家物品列表中
            RewardService.getInstance().giveReward(user, gid, count, level);
            BattlePassService.instance.asynRecord(user, BattlePassTaskType.AllianceShop, 1);
        } else if (storeType == StoreType.AllianceStoreItem) { // R4, R5以上的才可以买
            Assertion.isTrue(user.hasAlliance(), "user %d not join an alliance", user.getId());

            AllianceStoreConf conf = ConfigManager.getInstance().getAllianceStoreConfMap().get(gid);
            Assertion.notNull(conf, "alliance store conf: %d not exists", gid);
            AllianceStoreLevelConf lvlConf = conf.getByLevel(level);
            Assertion.notNull(lvlConf, "alliance store: %d, %d not exists", gid, level);

            AllianceMember member = AllianceService.instance.getAllianceMember(user.getAllianceId(), user.getId());
            Assertion.notNull(member, "alliance %d has no user %d ", user.getAllianceId(), user.getId());

            Assertion.isTrue(member.getRank() >= ConstantConfig.alliance_member_rank4, "only rank %d can buy item in this shop", ConstantConfig.alliance_member_rank4);

            AllianceInfo alliance = AllianceService.instance.getAllianceInfo(user.getAllianceId());
            if (count > alliance.getScore() / lvlConf.getScore()) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }

            // 扣联盟的联盟积分
            AllianceService.instance.changeAlliancePoint(user.getAllianceId(), -lvlConf.getScore() * count);
            AllianceService.instance.addAlliancePointLog(user.getId(), GlobalType.alliancePoint.id(), -lvlConf.getScore() * count, "alli_store");

            // 将物品加入联盟商店中
            AllianceItemService.instance.deltaAllianceItem(user.getAllianceId(), gid, level, count);
            AllianceItemService.instance.decreaseTarget(user.getAllianceId(), gid, level, count);

            WorldAllianceManager.getInstance().getAllianceLogger(user.getAllianceId()).addAllianceShopBuy(user.getId(), gid, level, count);
        }
    }

    public void costItemWithDefaultStrategy(UserInfo user, int gid, int level) {
        ItemInfo item = ItemService.instance.getItem(user.getId(), gid, level);
        if (item == null) {
            int mojo = ConfigManager.getInstance().getItemConfMap().get(gid).getLevelConf(level).getMojo();
            Assertion.isTrue(user.getMojoAndFreeMojo() >= mojo, RPCErrorType.ErrorUploadCustomIconItemOrMojoNotEnough, "user %d mojo not enough, current : %d, cost : %d", user.getId(), user
                    .getMojoAndFreeMojo(), mojo);
            RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), mojo);
        } else {
            RewardService.getInstance().pay(user, gid, 1, level);
        }
    }

    public void checkAndMergeInvalidPackage(UserInfo user) {
        try {
            List<ItemInfo> items = this.findByOwnerId(ItemInfo.class, user.getId());
            ItemInfo defaultInvalidItemInfo = null;
            for (ItemInfo item : items) {
                if (item.getGid() == GlobalType.itemExpiredBox.getId()) {
                    if (defaultInvalidItemInfo == null) {
                        defaultInvalidItemInfo = item;
                    } else {
                        defaultInvalidItemInfo.setCount(defaultInvalidItemInfo.getCount() + item.getCount());
                        this.delete(item);
                    }

                } else {
                    if (GlobalConf.instance.getExpiredProps().contains(item.getGid()) || GlobalType.isActivityItem(item.getGid())) {
                        boolean isOldPackage = false;
                        for (ActivityManager manager : ActivityConfManager.instance.managerList) {
                            if (manager instanceof ActivityItemInterface) {
                                if (((ActivityItemInterface) manager).isExpiredTime(item.getGid())) {
                                    isOldPackage = true;
                                    LoggerService.debug("checkAndMergeInvalidPackage user :{} item gid : {} expired,source : {}",user.getId(),item.getGid(),manager.getClass().getName());
                                    break;
                                }
                            }
                        }
                        if (GlobalConf.instance.getExpiredProps().contains(item.getGid())) {
                            isOldPackage = true;
                        }
                        if (isOldPackage) {
                            addLoginToItemExpiredBoxLog(item.getUserId(), item.getGid(), item.getLevel(), item.getCount() * -1);
                            addLoginToItemExpiredBoxLog(item.getUserId(), GlobalType.itemExpiredBox.getId(), 0, item.getCount());
                            if (defaultInvalidItemInfo == null) {
                                defaultInvalidItemInfo = item;
                                defaultInvalidItemInfo.setGid(GlobalType.itemExpiredBox.getId());
                                this.update(defaultInvalidItemInfo);
                            } else {
                                defaultInvalidItemInfo.setCount(defaultInvalidItemInfo.getCount() + item.getCount());
                                this.delete(item);
                            }
                        }
                    }
                }
            }
            if (defaultInvalidItemInfo != null) {
                this.update(defaultInvalidItemInfo);
            }
        } catch (Exception e) {
            LoggerService.error("check and merge invalid activity package error !  user :" + user.getId(), e);
        }
    }
    
    public void checkInvalidOldTitanItem(UserInfo user) {
    	List<ItemInfo> items = this.findByOwnerId(ItemInfo.class, user.getId());
        for (ItemInfo item : items) {
            if (item.getGid() == 67240279) {
               int count = item.getCount();
               if(count > 0) {
            	   String title = ConfigManager.getInstance().getMultiLangTextConfMap().get("titan_skill_title").getText(user.getLanguage());
                   String content = ConfigManager.getInstance().getMultiLangTextConfMap().get("titan_skill_content").getText(user.getLanguage());
                   
                   Reward reward = new Reward(67240278, count);
                   List<Reward> rewards = Lists.newArrayList();
                   rewards.add(reward);
                   SysMail mail = new SysMail();
                   mail.setReceiver(user.getId());
                   mail.setUserId(user.getId());
                   mail.setMailType(MailType.SysAnno);
                   mail.setReward(RewardUtil.toList(rewards));
                   if (title != null) {
                       MailText titleText = new MailText();
                       titleText.setDefaultLan(user.getLanguage());
                       titleText.setText(user.getLanguage(), title);
                       titleText.setType(MailTextType.Title);
                       TextService.instance.create(titleText);
                       mail.setTitle(titleText.getId());
                   }
                   if (content != null) {
                       MailText contentText = new MailText();
                       contentText.setDefaultLan(user.getLanguage());
                       contentText.setText(user.getLanguage(), content);
                       contentText.setType(MailTextType.Content);
                       TextService.instance.create(contentText);
                       mail.setContent(contentText.getId());
                   }
                   MailService.instance.createRewardMail(mail); 
                   
                   addTitanItemInvalidLog(item.getUserId(), item.getGid(), item.getLevel(), item.getCount());
                   this.delete(item);
                   break;
               }
            } 
        }
    }

    public void checkInvalidUnrivaledMonthlyItem(UserInfo user) {
        try {
            List<UnrivaledMonthlyActivityItem> items = UnrivaledMonthlyActivityService.instance.queryUserItems(user.getId());
            UnrivaledMonthlyActivityConf conf = UnrivaledMonthlyActivityManager.instance.getCurAct();
            if (Objects.isNull(conf)) {
                for (UnrivaledMonthlyActivityItem item : items) {
                    addLoginToItemExpiredBoxLog(item.getUserId(), item.getGid(), item.getLevel(), item.getCount() * -1);
                    UnrivaledMonthlyActivityService.instance.deleteItem(item);
                    RewardService.getInstance().giveReward(user, GlobalType.itemExpiredBox.id(), item.getCount());
                }
            }
        } catch (Exception e) {
            LoggerService.error("check and merge invalid unrivaled monthly item error !  user :" + user.getId(), e);
        }
    }
    

    public UsableItemProcessor getUsableItemProcessor(GlobalType type) {
        return itemProcessors.get(type);
    }

    public ViewItemExtra getViewItemType(int gid) {
        if (GlobalType.isActivityItem(gid)) {
            for (ActivityManager manager : ActivityConfManager.instance.managerList) {
                if (manager instanceof ActivityItemInterface) {
                    ViewItemExtra extra = ((ActivityItemInterface) manager).getActivityItemType(gid);
                    if (extra.getType() != ItemViewType.unknownItem) {
                        return extra;
                    }
                }
            }
            return ViewItemExtra.of(ItemViewType.unknownItem);
        } else {
            return ViewItemExtra.of(ItemViewType.None);
        }
    }

    public void costItemMoveCityAdvance(UserInfo user) {
        ItemInfo item = ItemService.instance.getItem(user.getId(), GlobalType.itemMoveCityAdvance.id(), 0);
        if (item == null || item.getCount() == 0) {
            int itemMojo = ItemConfManager.getInstance().getItemConf(GlobalType.itemMoveCityAdvance.id()).getLevelConf(0).getMojo();
            Assertion.isTrue(user.getMojoAndFreeMojo() >= itemMojo, RPCErrorType.ErrorDataError, "user %d cross kingdom war join cost mojo not enough error", user.getId());
            RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), itemMojo); // 扣Mojo
        } else {
            RewardService.getInstance().pay(user, GlobalType.itemMoveCityAdvance.id(), 1);
        }
    }

    public void costItem(UserInfo user, int gid, int level) {
        ItemInfo item = ItemService.instance.getItem(user.getId(), gid, level);
        if (item == null || item.getCount() == 0) {
            int itemMojo = ItemConfManager.getInstance().getItemConf(gid).getLevelConf(level).getMojo();
            Assertion.isTrue(user.getMojoAndFreeMojo() >= itemMojo, RPCErrorType.ErrorDataError, "user %d use item cost mojo not enough error", user.getId());
            RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), itemMojo); // 扣Mojo
        } else {
            RewardService.getInstance().pay(user, gid, 1, level);
        }
    }
    
    public int getItemCount(long userId, int gid, int level) {
        List<ItemInfo> items = this.findByOwnerId(ItemInfo.class, userId);
        for (ItemInfo item : items) {
            if (item.getGid() == gid && item.getLevel() == level) {
                return item.getCount();
            }
        }
        return 0;
    }

    public int costItemOrMojo(long userId, int gid, int level, int count) {
        return costItemOrMojo(userId, gid, level, count, null, null);
    }

    public int costItemOrMojo(long userId, int gid, int level, int count, GameEnums.ActivityType activityType, GameEnums.SurvivalWarLog opType) {
        int consumeMojo = 0;
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (gid == GlobalType.mojo.id() || gid == GlobalType.freeMojo.id()) {
            consumeMojo = count;
            RewardService.getInstance().pay(user, gid, count, level);
            if (activityType != null && activityType.equals(GameEnums.ActivityType.SurvivalWar) && opType != null) {
                SurvivalWarService.instance.log(opType, userId, 0, 0, 1, GameEnums.SurvivalWarBuyLog.costMojo, consumeMojo);
            }
        } else {
            ItemInfo item = ItemService.instance.getItem(user.getId(), gid, level);
            if (item == null || item.getCount() == 0) {
                consumeMojo = ItemConfManager.getInstance().getItemConf(gid).getLevelConf(level).getMojo() * count;
                Assertion.isTrue(user.getMojoAndFreeMojo() >= consumeMojo, RPCErrorType.ErrorDataError, "user %d use item cost mojo not enough error", user.getId());
                RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), consumeMojo); // 扣Mojo
                if (activityType != null && activityType.equals(GameEnums.ActivityType.SurvivalWar) && opType != null) {
                    SurvivalWarService.instance.log(opType, userId, 0, 0, 1, GameEnums.SurvivalWarBuyLog.costMojo, consumeMojo);
                }
            } else {
                RewardService.getInstance().pay(user, gid, count, level);
                if (activityType != null && activityType.equals(GameEnums.ActivityType.SurvivalWar) && opType != null) {
                    SurvivalWarService.instance.logUseItem(userId, gid, level, count);
                }
            }
        }
        return consumeMojo;
    }


    public void addLoginToItemExpiredBoxLog(long userId, int gid, int level, int count) {
        try {
            RewardLog log = new RewardLog(gid, level, count, RewardLogRequestType.ConvertToExpiredBox);
            log.setLogName("LoginToItemExpiredBoxLog");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add LoginToItemExpiredBoxLog error");
        }
    }
    
    public void addTitanItemInvalidLog(long userId, int gid, int level, int count) {
        try {
            RewardLog log = new RewardLog(gid, level, count, RewardLogRequestType.DeleteInvalidItem);
            log.setLogName("TitanItemInvalidLog");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add TitanItemInvalidLog error");
        }
    }

    public boolean hasEnoughItem(long userId, List<Reward> items, boolean useMojo) {
        boolean enough = true;
        for (Reward item : items) {
            enough = hasEnoughItem(userId, item.getId(), item.getLevel(), item.getCount(), useMojo);
            if (enough == false) {
                break;
            }
        }
        return enough;
    }
    
    public boolean hasEnoughItem(long userId, List<Reward> items) {
        return hasEnoughItem(userId, items, true);
    }

    public boolean hasEnoughItem(long userId, int gid, int level, int count, boolean useMojo) {
        boolean enough = false;
        ItemInfo item = ItemService.instance.getItem(userId, gid, level);
        if (item == null) {
            if (useMojo) {
                UserInfo user = AccountService.instance.getUserInfo(userId);
                enough = user.getMojoAndFreeMojo() >= count * ConfigManager.getInstance().getItemConfMap().get(gid).getLevelConf(level).getMojo();
            }
        } else {
            enough = item.getCount() >= count;
        }
        return enough;
    }
    
    public boolean hasEnoughItem(long userId, int gid, int level, int count) {
        return hasEnoughItem(userId, gid, level, count, true);
    }

    public void deleteExpireItemInfo(UserInfo user) {
        List<ItemInfo> items = this.findByOwnerId(ItemInfo.class, user.getId());
        for (ItemInfo item : items) {
            if (item.isExpireTime()) {
                addDeleteExpireItemLog(user.getId(), item.getGid(), item.getLevel(), item.getCount());
                LoggerService.debug("delete expire item info!user={}, item gid={}, level={}, count={}, expireTime={}", user.getId(), item.getGid(),
                        item.getLevel(), item.getCount(), item.getExpireTime());
                this.delete(item);
            }
        }
    }

    public void addDeleteExpireItemLog(long userId, int gid, int level, int count) {
        try {
            RewardLog log = new RewardLog(gid, level, count, RewardLogRequestType.DeleteInvalidItem);
            log.setLogName("DeleteExpireItemLog");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add DeleteExpireItemLog error");
        }
    }

    public List<Reward> useItems(UserInfo user, List<Integer> itemsInt) {
        Object resultStr = null;
        List<Reward> returnRewars = Lists.newArrayList();
        if (itemsInt != null && itemsInt.size() != 0) {
            Assertion.isTrue(itemsInt.size() >= 3 && itemsInt.size() % 3 == 0, RPCErrorType.ErrorDataError, " user:{} onekeyuse item params error , params:{}", user.getId(), itemsInt);

            int itemId = itemsInt.get(0);
            ItemConf itemConf = ConfigManager.getInstance().getItemConfMap().get(itemId);
            Assertion.isTrue(itemConf != null, RPCErrorType.ErrorDataError, " user:{} onekeyuse item params error ,item no exist or " + "cannot onekey use, itemId:{}",
                    user.getId(), itemId);
            int intSize = itemsInt.size();

            for (int i = 0; i < intSize; i += 3) {
                resultStr = this.useItemBatch(user, false, itemsInt.get(i), itemsInt.get(i + 1), itemsInt.get(i + 2));
                if (resultStr != null && resultStr instanceof List) {
                    List<Reward> rewards = (List<Reward>) resultStr;
                    returnRewars = RewardUtil.combine(returnRewars, rewards);
                }
            }
        }
        return returnRewars;
    }

    public Integer hasCityLvGiftPackage(long userId){
        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
        if(wu!=null&& wu.getCityLevel()<=GlobalConf.instance.getMaxCityLvNeedCheck()) {
            List<ItemInfo> items = this.findByOwnerId(ItemInfo.class, userId);
            for (ItemInfo i : items) {
                ItemLevelConf lvlConf = ItemConfManager.getInstance().getItemLevelConf(i.getGid(), i.getLevel());
                if (lvlConf == null) {
                    continue;
                }
                int requiredCityLevel = ConfUtil.getDataLevel(lvlConf.getEffectValue1());
                if (i.getGid() == GlobalType.itemCityLevel.id() && wu.getCityLevel() >= requiredCityLevel) {
                    return 1;
                }
            }
        }
        return 0;
    }

    public void checkCityLvGift(long userId, List<Reward> rewards) {
        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
        boolean hasCityLvGift = false;
        if(wu!=null) {
            for (Reward r : rewards) {
                ItemLevelConf rewardLvlConf = ItemConfManager.getInstance().getItemLevelConf(r.getId(), r.getLevel());
                if (rewardLvlConf == null) {
                    continue;
                }
                int requiredCityLevel = ConfUtil.getDataLevel(rewardLvlConf.getEffectValue1());
                if (r.getId() == GlobalType.itemCityLevel.id() && wu.getCityLevel() >= requiredCityLevel) {
                    hasCityLvGift = true;
                    break;
                }
            }
        }


        CommonResponse.getUpdate(userId).cityLvGiftPackage = hasCityLvGift?1:0;
    }

    /**
     * 合并 两个完全相同的道具（可能同时插入的）
     *
     * @param user
     */
    public void checkMergeSameItem(UserInfo user) {
        try {
            List<ItemInfo> items = this.findByOwnerId(ItemInfo.class, user.getId());
            Map<String, ItemInfo> itemMap = Maps.newConcurrentMap();
            RequestContext.closeRewardLog();
            for (ItemInfo item : items) {
                if (itemMap.containsKey(item.getGid() + "_" + item.getLevel())) {
                    this.delete(item);
                    Reward re = new Reward(item.getGid(), item.getLevel(), item.getCount());
                    RewardService.getInstance().giveReward(user, re);
                } else {
                    itemMap.put(item.getGid() + "_" + item.getLevel(), item);
                }
            }
            RequestContext.openRewardLog();
        } catch (Exception e) {
            LoggerService.error("checkMergeSameItem error !  user :" + user.getId());
        }
    }
}
