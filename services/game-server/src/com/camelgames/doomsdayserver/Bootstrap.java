package com.camelgames.doomsdayserver;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.battlechat.BattleChatService;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityService;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.cross.AlliBattleChallengerManager;
import com.camelgames.doomsdayserver.cross.schedule.CheckClientRequetForwardTimeout;
import com.camelgames.doomsdayserver.crosslaba.CrossLabaService;
import com.camelgames.doomsdayserver.crossmine.CrossMineLocalService;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.giveflower.GiveFlowerService;
import com.camelgames.doomsdayserver.googlecloudtranslate.CamelCloudTranslator;
import com.camelgames.doomsdayserver.grouppurchasing.GroupPurchasingService;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.log.BattleStatLogger;
import com.camelgames.doomsdayserver.log.BattleStatPveLogger;
import com.camelgames.doomsdayserver.log.EntryObjectStatLogger;
import com.camelgames.doomsdayserver.log.ScheduleEventTimeLogger;
import com.camelgames.doomsdayserver.messagepack.MessagePackCodecFactory;
import com.camelgames.doomsdayserver.nppa.NppaDataManager;
import com.camelgames.doomsdayserver.raid.AllianceRaidService;
import com.camelgames.doomsdayserver.raid.schedule.CheckAllianceRaidJoinUserEvent;
import com.camelgames.doomsdayserver.raid.schedule.CheckMilitaryOpenServerIdEvent;
import com.camelgames.doomsdayserver.royalwar.RoyalWarService;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.rpc.TcpRPCHandler;
import com.camelgames.doomsdayserver.rpc.optimize.QueryKingsOptimize;
import com.camelgames.doomsdayserver.schedule.AllianceAIInviteEvent;
import com.camelgames.doomsdayserver.schedule.AllianceBossStateEvent;
import com.camelgames.doomsdayserver.schedule.AllianceDonateProcessEvent;
import com.camelgames.doomsdayserver.schedule.AllianceHelpEvent;
import com.camelgames.doomsdayserver.schedule.AllianceTerritoryDailyRewardEvent;
import com.camelgames.doomsdayserver.schedule.AutoSMOffLineNoticeEvent;
import com.camelgames.doomsdayserver.schedule.BatchOperationEvent;
import com.camelgames.doomsdayserver.schedule.CheckAllianceAgendaEvent;
import com.camelgames.doomsdayserver.schedule.CheckAllianceChiefEvent;
import com.camelgames.doomsdayserver.schedule.CheckAllianceHelpRequestEvent;
import com.camelgames.doomsdayserver.schedule.CheckAuctionRewardSendEvent;
import com.camelgames.doomsdayserver.schedule.CheckBattleLogPathEvent;
import com.camelgames.doomsdayserver.schedule.CheckCityBuffExpireEvent;
import com.camelgames.doomsdayserver.schedule.CheckGmMessageEvent;
import com.camelgames.doomsdayserver.schedule.CheckIllegalIconEvent;
import com.camelgames.doomsdayserver.schedule.CheckRandomTaskCycleEvent;
import com.camelgames.doomsdayserver.schedule.CheckRealmTaskActEvent;
import com.camelgames.doomsdayserver.schedule.CheckTimeoutFinishBattleEvent;
import com.camelgames.doomsdayserver.schedule.ClearAllianceBuildingEvent;
import com.camelgames.doomsdayserver.schedule.ClearAllianceGroupEvent;
import com.camelgames.doomsdayserver.schedule.ClearAllianceLogEvent;
import com.camelgames.doomsdayserver.schedule.ClearAllianceRejectRelationEvent;
import com.camelgames.doomsdayserver.schedule.ClearAutomaticKMLogEvent;
import com.camelgames.doomsdayserver.schedule.ClearBattleReportEvent;
import com.camelgames.doomsdayserver.schedule.ClearChatAndTopicEvent;
import com.camelgames.doomsdayserver.schedule.ClearExpireRedPackageEvent;
import com.camelgames.doomsdayserver.schedule.ClearExpireSummonMonsterEvent;
import com.camelgames.doomsdayserver.schedule.ClearExpireTreasureNodeEvent;
import com.camelgames.doomsdayserver.schedule.ClearGoldFarmerLogEvent;
import com.camelgames.doomsdayserver.schedule.ClearInCityWarLogEvent;
import com.camelgames.doomsdayserver.schedule.ClearInvalidCityNodeEvent;
import com.camelgames.doomsdayserver.schedule.ClearKingdomAndVicecityPackageLogEvent;
import com.camelgames.doomsdayserver.schedule.ClearMailEvent;
import com.camelgames.doomsdayserver.schedule.ClearMailTextEvent;
import com.camelgames.doomsdayserver.schedule.ClearOfflineMsgEvent;
import com.camelgames.doomsdayserver.schedule.ClearOrdnanceBuyLogEvent;
import com.camelgames.doomsdayserver.schedule.ClearOrdnanceRefreshLogEvent;
import com.camelgames.doomsdayserver.schedule.ClearPveChapterNodeEvent;
import com.camelgames.doomsdayserver.schedule.ClearTimeoutNodeEvent;
import com.camelgames.doomsdayserver.schedule.ClearUnusedCrossGSServerConnectorEvent;
import com.camelgames.doomsdayserver.schedule.ClearUserProtectLogEvent;
import com.camelgames.doomsdayserver.schedule.DeleteInvalidCityNodeEvent;
import com.camelgames.doomsdayserver.schedule.GSDestroyIosEvent;
import com.camelgames.doomsdayserver.schedule.GmReloadBanUserEvent;
import com.camelgames.doomsdayserver.schedule.KingdomMemberAppointmentCheckEvent;
import com.camelgames.doomsdayserver.schedule.KingdomWarUpdateEvent;
import com.camelgames.doomsdayserver.schedule.LoadAllBanUsersEvent;
import com.camelgames.doomsdayserver.schedule.LoadAppsflyerDataEvent;
import com.camelgames.doomsdayserver.schedule.LoadBadWordEvent;
import com.camelgames.doomsdayserver.schedule.LoadGMDataEvent;
import com.camelgames.doomsdayserver.schedule.LoadIosPushManagerEvent;
import com.camelgames.doomsdayserver.schedule.LoadPlatfromBindPublicKey;
import com.camelgames.doomsdayserver.schedule.LoadStarUserAndAlliPowerEvent;
import com.camelgames.doomsdayserver.schedule.LoadSystemTickerNoticeEvent;
import com.camelgames.doomsdayserver.schedule.LoadTalkingDataEvent;
import com.camelgames.doomsdayserver.schedule.LoadWorldAllianceEvent;
import com.camelgames.doomsdayserver.schedule.ModRefreshEvent;
import com.camelgames.doomsdayserver.schedule.PushCallBackNotificationByConfEvent;
import com.camelgames.doomsdayserver.schedule.PushCallbackNotificationEvent;
import com.camelgames.doomsdayserver.schedule.PushCustomSystemNotificationEvent;
import com.camelgames.doomsdayserver.schedule.RefreshAllRamdonNodeEvent;
import com.camelgames.doomsdayserver.schedule.RefreshAllianceMissionEvent;
import com.camelgames.doomsdayserver.schedule.ReloadReportBanEvent;
import com.camelgames.doomsdayserver.schedule.ReplaceAllianceChiefEvent;
import com.camelgames.doomsdayserver.schedule.ReplaceBanAllianceChiefEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.schedule.SendTickerNoticeStartEvent;
import com.camelgames.doomsdayserver.schedule.ServerRestartEvent;
import com.camelgames.doomsdayserver.schedule.SyncSystemMailEvent;
import com.camelgames.doomsdayserver.schedule.SyncUserAOZCoinLogToPaymentEvent;
import com.camelgames.doomsdayserver.schedule.SyncUserJailBreakLogToPaymentEvent;
import com.camelgames.doomsdayserver.schedule.ThreeKingdomItemTakeEffectEvent;
import com.camelgames.doomsdayserver.schedule.ThreeKingdomRetreatItemEvent;
import com.camelgames.doomsdayserver.schedule.TroopDeleteEvent;
import com.camelgames.doomsdayserver.schedule.UserOnlineTimeUpdateEvent;
import com.camelgames.doomsdayserver.schedule.UserSyncTimeUpdateEvent;
import com.camelgames.doomsdayserver.schedule.ValleyItemTakeEffectEvent;
import com.camelgames.doomsdayserver.schedule.ValleyWarRetreatItemEvent;
import com.camelgames.doomsdayserver.schedule.ViceCityWarUpdateEvent;
import com.camelgames.doomsdayserver.schedule.batch.BatchSyncAddMarchingTroopEvent;
import com.camelgames.doomsdayserver.schedule.batch.BatchSyncAlliBattleEvent;
import com.camelgames.doomsdayserver.schedule.batch.BatchSyncMapDataNodeEvent;
import com.camelgames.doomsdayserver.schedule.batch.BatchSyncMapDataTroopEvent;
import com.camelgames.doomsdayserver.schedule.batch.BatchSyncSpeedUpAllianceBattleTroopEvent;
import com.camelgames.doomsdayserver.schedule.batch.BatchSyncTowerEvent;
import com.camelgames.doomsdayserver.schedule.teamracing.TeamRacingBatchUpdateScoreEvent;
import com.camelgames.doomsdayserver.schedule.teamracing.TeamRacingGetCrosTeamEvent;
import com.camelgames.doomsdayserver.schedule.teamracing.TeamRacingGetMyServerTeamsEvent;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.AllianceBountyActivityService;
import com.camelgames.doomsdayserver.service.AllianceDailyBigBossService;
import com.camelgames.doomsdayserver.service.AllianceStageTaskService;
import com.camelgames.doomsdayserver.service.AllianceTreasureActivityService;
import com.camelgames.doomsdayserver.service.ArtifactBossService;
import com.camelgames.doomsdayserver.service.BanService;
import com.camelgames.doomsdayserver.service.CatchFishActivityService;
import com.camelgames.doomsdayserver.service.CheckRefreshTreasureNodeEvent;
import com.camelgames.doomsdayserver.service.FadeCardService;
import com.camelgames.doomsdayserver.service.FunctionForbiddenManager;
import com.camelgames.doomsdayserver.service.HeroService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.LuckyDrawActivityService;
import com.camelgames.doomsdayserver.service.MessageAuditService;
import com.camelgames.doomsdayserver.service.MonthCardService;
import com.camelgames.doomsdayserver.service.MultiClientManager;
import com.camelgames.doomsdayserver.service.OfflineMsgPushManager;
import com.camelgames.doomsdayserver.service.OpenPowerActService;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.doomsdayserver.service.PopularityManager;
import com.camelgames.doomsdayserver.service.PopularityService;
import com.camelgames.doomsdayserver.service.SSOService;
import com.camelgames.doomsdayserver.service.ServerShieldLogService;
import com.camelgames.doomsdayserver.service.SimulatorUserDetectService;
import com.camelgames.doomsdayserver.service.SlaughterCarnivalActivityService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.TitanService;
import com.camelgames.doomsdayserver.service.TowerDefenceService;
import com.camelgames.doomsdayserver.service.UraniumCardService;
import com.camelgames.doomsdayserver.service.UraniumMonsterService;
import com.camelgames.doomsdayserver.service.UserBindEmailService;
import com.camelgames.doomsdayserver.service.UserRealmExciteService;
import com.camelgames.doomsdayserver.service.UserRealmTaskService;
import com.camelgames.doomsdayserver.service.UserTermDataManager;
import com.camelgames.doomsdayserver.service.ValveManager;
import com.camelgames.doomsdayserver.service.WeChatPayService;
import com.camelgames.doomsdayserver.service.WeekCardVipService;
import com.camelgames.doomsdayserver.service.WelfareUserDeviceManager;
import com.camelgames.doomsdayserver.service.WorldStageService;
import com.camelgames.doomsdayserver.service.ZombiePetService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.common.AuctionActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WorldBossActivityManager;
import com.camelgames.doomsdayserver.service.activity.cycle.rankborad.CycleRankBoardService;
import com.camelgames.doomsdayserver.service.activity.cycle.send.LoadActivityEvent;
import com.camelgames.doomsdayserver.service.aliyunimg.AliYunImgManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceBossWarManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuffService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.alliance.AllianceSkillService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.service.citywar.ViceCityWarService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomBuffService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;
import com.camelgames.doomsdayserver.service.mod.ModUserCheckManager;
import com.camelgames.doomsdayserver.service.newPortfolioActivities.DecorateChrisTreeService;
import com.camelgames.doomsdayserver.service.safecode.UserSafeCodeService;
import com.camelgames.doomsdayserver.service.teamracing.TeamRacingService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomService;
import com.camelgames.doomsdayserver.trans.TranslateManager;
import com.camelgames.doomsdayserver.unrivaledMonthly.UnrivaledMonthlyService;
import com.camelgames.doomsdayserver.valleywar.ValleyWarService;
import com.camelgames.doomsdayserver.world.AllianceRelationManager;
import com.camelgames.doomsdayserver.world.MailManager;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.ReportManager;
import com.camelgames.doomsdayserver.world.SkillManager;
import com.camelgames.doomsdayserver.world.TopicFollowerManager;
import com.camelgames.doomsdayserver.world.TopicHot10Manager;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldEntityManager;
import com.camelgames.doomsdayserver.world.WorldLoader;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCAction;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.LoggerClear;
import com.camelgames.tools.Time;
import com.ipdatacloud.Ipv4;
import org.apache.log4j.PropertyConfigurator;
import org.apache.mina.core.filterchain.DefaultIoFilterChainBuilder;
import org.apache.mina.filter.codec.ProtocolCodecFilter;
import org.apache.mina.filter.executor.ExecutorFilter;
import org.apache.mina.filter.logging.MdcInjectionFilter;
import org.apache.mina.transport.socket.nio.NioSocketAcceptor;
import org.eclipse.jetty.server.Connector;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.nio.SelectChannelConnector;
import org.eclipse.jetty.util.thread.ExecutorThreadPool;
import org.eclipse.jetty.webapp.WebAppContext;
import org.springframework.web.context.WebApplicationContext;

import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class Bootstrap {
    static int httpPort = 9721;
    static int tcpPort = 9722;
    /**
     * requestThreadCount会影响Jetty的线程池大小，需要特别注意的是对于当前版本的Jetty，有可能会出现卡死的情况
     * 
     * 具体的原因是Jetty会在线程池里面运行一些特殊的任务(Accept/Select),这些任务的数量和CPU有关系
     * 
     * 当机器CPU比较多但是线程池线程数比较小的时候，会导致没有多余线程去处理http请求的数据，造成卡死
     * 
     */

    static int requestThreadCount = 30;
    static int scheduleThreadCount = 10;
    static int translateThreadCount = 5;
    static long startTime = System.currentTimeMillis();
    public static boolean started = false;
    static ExecutorFilter exectorFilter;
    static String webPath = "./web";

    public static void main(String[] argv) throws Exception {
        System.setProperty("jvm_start_time", String.valueOf(System.currentTimeMillis()));
        File logFile = new File("conf/log4j.properties");
        PropertyConfigurator.configureAndWatch(logFile.getAbsolutePath(), 1000 * 60);
        new LoggerClear().startClear();

        if (argv.length > 0) {
            httpPort = Integer.parseInt(argv[0]);
        }

        if (argv.length > 1) {
            tcpPort = Integer.parseInt(argv[1]);
        }

        if (argv.length > 2) {
            requestThreadCount = Integer.parseInt(argv[2]);
        }

        if (argv.length > 3) {
            scheduleThreadCount = Integer.parseInt(argv[3]);
        }

        if (argv.length > 4) {
            translateThreadCount = Integer.parseInt(argv[4]);
        }

        if (argv.length > 5) {
            webPath = argv[5];
        }

        startTcpServer(tcpPort);
        startWebServer(httpPort);
    }

    public static int getRequestThreadCount() {
        return requestThreadCount;
    }

    public static int getScheduleThreadCount() {
        return scheduleThreadCount;
    }

    public static int getTranslateThreadCount() {
        return translateThreadCount;
    }

    private static void startTcpServer(int port) throws IOException {
        NioSocketAcceptor acceptor = new NioSocketAcceptor();
        DefaultIoFilterChainBuilder chain = acceptor.getFilterChain();
        chain.addLast("mdc", new MdcInjectionFilter());
        exectorFilter = new ExecutorFilter(requestThreadCount / 2, requestThreadCount, 30, TimeUnit.SECONDS, new TcpIoEventQueueHandler());
        chain.addLast("threadPool", exectorFilter);
        chain.addLast("codec", new ProtocolCodecFilter(new MessagePackCodecFactory()));

        acceptor.getSessionConfig().setTcpNoDelay(true);
        acceptor.setReuseAddress(true);
        acceptor.setHandler(new TcpRPCHandler());
        acceptor.bind(new InetSocketAddress(port));
        LoggerService.debug("MessagePack Test TCP server started. Listening on port " + port);
    }

    private static void startWebServer(int port) throws Exception {
        /**
         * 注意一下把ThreadPoolExecutor的coreSize和maxSize设置成不同在当前场景下意义不大。
         * 
         * 看JavaDoc文档，只有在coreSize线程已经用完并且对应的 BlockingQueue
         * isFull的时候才会生成超过coreSize的线程
         * 
         * 由于当前初始化使用的 LinkedBlockingQueue，不会满足isFull的条件，所以线程数始终会保持在coreSize
         */
        ThreadPoolExecutor requestThreadPoolExecuter = new ThreadPoolExecutor(requestThreadCount / 2, requestThreadCount / 2, 60L, TimeUnit.SECONDS,
                new LinkedBlockingQueue<Runnable>(), new AbortPolicy());
        Server server = new Server();
        SelectChannelConnector connector = new SelectChannelConnector();
        connector.setPort(port);
        connector.setSoLingerTime(0);
        server.setThreadPool(new ExecutorThreadPool(requestThreadPoolExecuter));
        server.setConnectors(new Connector[] { connector });
        WebAppContext webapp = new WebAppContext();
        webapp.setContextPath("/");
        webapp.setWar(webPath);
        webapp.setInitParameter("org.eclipse.jetty.servlet.Default.dirAllowed", "false");
        webapp.setClassLoader(Thread.currentThread().getContextClassLoader());
        server.setHandler(webapp);
        server.start();
        Object contextObject = webapp.getServletContext().getAttribute(WebApplicationContext.ROOT_WEB_APPLICATION_CONTEXT_ATTRIBUTE);
        if (contextObject != null && (contextObject instanceof java.lang.Exception || contextObject instanceof java.lang.Error)) {
            LoggerService.error("server started failed! find some exception!", (java.lang.Throwable) contextObject);
            System.exit(1);
        }

        initServer();
        LoggerService.info("server started, used " + (Time.nowLong() - startTime) + " ms.");
        LoggerService.error("server started, used " + (Time.nowLong() - startTime) + " ms.");
        LoggerService.logCrossTcpError("server started, used {} ms.", (Time.nowLong() - startTime)); //测试一下保证crossTcpError日志有数据
        started = true;
        onStartServer();
        server.join();
    }

    private static void onStartServer() {
        if (ScheduleEventTimeLogger.instance != null) {
            ScheduleEventTimeLogger.instance.start();
        }
        if (BattleStatLogger.instance != null) {
            BattleStatLogger.instance.start();
        }
        if (EntryObjectStatLogger.instance != null) {
            EntryObjectStatLogger.instance.start();
        }
        if (BattleStatPveLogger.instance != null) {
            BattleStatPveLogger.instance.start();
        }
    }

    private static void initServer() {
        checkEnums();
        try {
            new CheckBattleLogPathEvent().exec();
            new LoadIosPushManagerEvent().exec();
            RequestContext context = RequestContext.newInstance();
            context.begin();

            Ipv4.instance.loadIpv4();
            LoadPlatfromBindPublicKey.loadKey();
            
            long time = Time.nowLong();
            SystemConfigService.instance.onBootstrap();
            LoggerService.info("SystemConfigService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            ValveManager.instance.onBootstrap();
            LoggerService.info("ValveManager.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            BattleService.instance.onBootstrap();
            LoggerService.info("BattleService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            PopularityManager.instance.onBootstrap();
            LoggerService.info("PopularityManager.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            WorldEntityManager.getInstance().buildProcessor();
            LoggerService.info("WorldEntityManager.getInstance().buildProcessor() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            WorldUserManager.getInstance().loadLocalUserIds();
            LoggerService.info("WorldUserManager.getInstance().loadLocalUserIds() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            WorldAllianceManager.getInstance().loadLocalAllianceIds();
            LoggerService.info("WorldAllianceManager.getInstance().loadLocalAllianceIds() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            GeoIp.instance.load();
            LoggerService.info("GeoIp.instance.load() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            MailManager.init();
            LoggerService.info("MailManager.init() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            BanService.instance.loadAllBanUser();
            LoggerService.info("BanService.instance.loadAllBanUser() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            BanService.instance.loadAllBanSimCountry();
            LoggerService.info("BanService.instance.loadAllBanSimCountry() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            SSOService.instance.checkServer();
            LoggerService.info("SSOService.instance.checkServer() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            CycleRankBoardService.instance.onBootstrap();
            LoggerService.info("CycleRankBoardService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            SuperCarnivalService.instance.onBootstrap();
            LoggerService.info("SuperCarnivalService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            SuperCycleService.instance.onBootstrap();
            LoggerService.info("SuperCycleService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            ActivityConfManager.instance.onBootstrap();
            LoggerService.info("ActivityConfManager.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            AllianceBossWarManager.instance.onBootstrap();
            LoggerService.info("AllianceBossWarManager.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            LegendWarService.instance.onBootstrap();
            LoggerService.info("LegendWarService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");
            //            CrossKingdomWarService.instance.onBootstrap();
            //SpaceWarService.instance.onBootstrap();

            time = Time.nowLong();
            //WorldStage的初始化必须要在WorldLoader初始化之前，有一些状态控制需要
            WorldStageService.instance.onBootstrap();
            LoggerService.info("WorldStageService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            WorldLoader.getInstance().load();
            LoggerService.info("WorldLoader.getInstance().load() completed, used " + (Time.nowLong() - time) + " ms.");
            //            CrossKingdomWarFightService.instance.onBootstrap();

            time = Time.nowLong();
            TranslateManager.instance.onBootstrap();
            LoggerService.info("TranslateManager.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            RankingManager.instance.onBootstrap();
            LoggerService.info("RankingManager.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            //载入世界boss的数据, 如果世界boss正好在准备下一阶段的状态中，需要依赖RankingManager，必须要放在RankingManager 初始化之后
            WorldBossActivityManager.instance.checkStatus();
            LoggerService.info("WorldBossActivityManager.instance.checkStatus() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            SkillManager.instance.onBootstrap();
            LoggerService.info("SkillManager.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            KingdomWarService.instance.onBootstrap();
            LoggerService.info("KingdomWarService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            ViceCityWarService.instance.onBootstrap();
            LoggerService.info("ViceCityWarService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            TopicFollowerManager.instance.onBootstrap();
            LoggerService.info("TopicFollowerManager.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            TopicHot10Manager.instance.onBootstrap();
            LoggerService.info("TopicHot10Manager.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            AllianceRelationManager.instance.onBootstrap();
            LoggerService.info("AllianceRelationManager.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            ReportManager.instance.onBootstrap();
            LoggerService.info("ReportManager.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            ModUserCheckManager.instance.onBootstrap();
            LoggerService.info("ModUserCheckManager.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            AllianceSkillService.instance.onBootstrap();
            LoggerService.info("AllianceSkillService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            AllianceBuffService.instance.onBootstrap();
            LoggerService.info("AllianceBuffService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            UserTermDataManager.instance.loadFromDb();
            LoggerService.info("UserTermDataManager.instance.loadFromDb() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            OpenPowerActService.instance.onBootstrap();
            LoggerService.info("OpenPowerActService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            UserRealmTaskService.instance.onBootstrap();
            LoggerService.info("UserRealmTaskService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            OperateLogService.instance.onBootstrap();
            LoggerService.info("OperateLogService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            ServerShieldLogService.instance.onBootstrap();
            LoggerService.info("ServerShieldLogService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            MultiClientManager.instance.onBootstrap();
            LoggerService.info("MultiClientManager.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            ArtifactBossService.instance.onBootstrap();
            LoggerService.info("ArtifactBossService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            AllianceStageTaskService.instance.onBootstrap();
            LoggerService.info("AllianceStageTaskService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            UserRealmExciteService.instance.onBootstrap();
            LoggerService.info("UserRealmExciteService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            FadeCardService.instance.onBootstrap();
            LoggerService.info("FadeCardService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            MonthCardService.instance.onBootstrap();
            LoggerService.info("MonthCardService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");
            //AllianceSummonDiffManager.instance.onBootstrap();

            time = Time.nowLong();
            BattleChatService.instance.onBootstrap();
            LoggerService.info("BattleChatService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            AuctionActivityManager.instance.onBootstrap();
            LoggerService.info("AuctionActivityManager.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            SpaceWarService.instance.onBootstrap();
            LoggerService.info("SpaceWarService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            HeroService.instance.onBootstrap();
            LoggerService.info("HeroService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            TowerDefenceService.instance.onBootStrap();
            LoggerService.info("TowerDefenceService.instance.onBootStrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            CamelCloudTranslator.instance.onBootstrap();
            LoggerService.info("CamelCloudTranslator.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            CrossLabaService.instance.onBootstrap();
            LoggerService.info("CrossLabaService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            CrossMineLocalService.instance.onBootstrap();
            LoggerService.info("CrossMineLocalService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            OfflineMsgPushManager.onBootstrap();
            LoggerService.info("OfflineMsgPushManager.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            AliYunImgManager.instance.onBootstrap();
            LoggerService.info("AliYunImgManager.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            DecorateChrisTreeService.instance.onBootstrap();
            LoggerService.info("DecorateChrisTreeService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            WeekCardVipService.instance.onBootstrap();
            LoggerService.info("WeekCardVipService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            ExpeditionWarService.instance.onBootstrap();
            LoggerService.info("ExpeditionWarService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");
            
            time = Time.nowLong();
            ZombiePetService.instance.onBootstrap();
            LoggerService.info("ZombiePetService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            TitanService.instance.onBootstrap();
            LoggerService.info("TitanService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            ValleyWarService.instance.onBootstrap();
            LoggerService.info("ValleyWarService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            UraniumCardService.instance.onBootstrap();
            LoggerService.info("UraniumCardService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            UserSafeCodeService.instance.onBootstrap();
            LoggerService.debug("testGetTime UserSafeCodeService :{}", Time.nowLong() - time);
            
            time = Time.nowLong();
            GroupPurchasingService.instance.onBootstrap();
            LoggerService.info("GroupPurchasingService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");
            
            time = Time.nowLong();
            CatchFishActivityService.instance.onBootstrap();
            LoggerService.info("CatchFishActivityService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");
            
            time = Time.nowLong();
            KingdomBuffService.instance.onBootstrap();
            LoggerService.info("KingdomBuffService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            BuildActivityService.instance.onBootstrap();
            LoggerService.info("BuildActivityService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            GiveFlowerService.instance.onBootStrap();
            LoggerService.info("GiveFlowerService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");
            
            PopularityService.instance.onBootstrap();
            RoyalWarService.instance.onBootstrap();
            UnrivaledMonthlyService.instance.onBootStrap();
            
            time = Time.nowLong();
            SurvivalWarService.instance.onBootstrap();
            LoggerService.info("SurvivalWarService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");
            
            
            FunctionForbiddenManager.instance.onBootstrap();
            WelfareUserDeviceManager.instance.onBootstrap();

            ScheduleEventManager.instance.submitWithFixedDelay(new KingdomWarUpdateEvent(), 0, 5000l);
            ScheduleEventManager.instance.submitWithFixedDelay(new ViceCityWarUpdateEvent(), 0, 5000l);
            ScheduleEventManager.instance.submitWithFixedDelay(new ClearTimeoutNodeEvent(), ConstantConfig.clean_timeout_node_interval, ConstantConfig.clean_timeout_node_interval);
            ScheduleEventManager.instance.submitWithFixedDelay(new RefreshAllRamdonNodeEvent(), 15000l, ConstantConfig.refresh_random_node_interval);
            ScheduleEventManager.instance.submitWithFixedDelay(new ClearBattleReportEvent(), Time.Hour, Time.Hour);
            ScheduleEventManager.instance.submitWithFixedDelay(new ClearAllianceLogEvent(), Time.Hour, Time.Hour);
            ScheduleEventManager.instance.submitWithFixedDelay(new ClearChatAndTopicEvent(), 5 * Time.Hour, 5 * Time.Hour);
            ScheduleEventManager.instance.submitWithFixedDelay(new ClearMailEvent(), 5 * Time.Minute, 5 * Time.Minute);
            ScheduleEventManager.instance.submitWithFixedDelay(new AllianceTerritoryDailyRewardEvent(), Time.Minute, Time.Minute);
            ScheduleEventManager.instance.submitWithFixedDelay(new LoadActivityEvent(), Time.Minute, Time.Minute);
            ScheduleEventManager.instance.submitWithFixedDelay(new SyncSystemMailEvent(), 0, Time.Minute);
            ScheduleEventManager.instance.submitWithFixedDelay(new ReplaceAllianceChiefEvent(), Time.Hour, Time.Hour);
            ScheduleEventManager.instance.submitWithFixedDelay(new ReplaceBanAllianceChiefEvent(), 10*Time.Minute, 10*Time.Minute);
            ScheduleEventManager.instance.submitWithFixedDelay(new SendTickerNoticeStartEvent(), 0, Time.Minute / 4);
            ScheduleEventManager.instance.submitWithFixedDelay(new ClearUserProtectLogEvent(), 5 * Time.Hour, 5 * Time.Hour);
            ScheduleEventManager.instance.submitWithFixedDelay(new LoadSystemTickerNoticeEvent(), 0, Time.Minute);
            ScheduleEventManager.instance.submitWithFixedDelay(new LoadIosPushManagerEvent(), 0, Time.Minute / 2);
            ScheduleEventManager.instance.submitWithFixedDelay(new ClearMailTextEvent(), 1 * Time.Hour, 24 * Time.Hour);
            ScheduleEventManager.instance.submitWithFixedDelay(new ClearOfflineMsgEvent(), 2 * Time.Hour, 2 * Time.Hour);
            ScheduleEventManager.instance.submitWithFixedDelay(new ReloadReportBanEvent(), 0, Time.Hour);
            ScheduleEventManager.instance.submitWithFixedDelay(new ModRefreshEvent(), Time.Second * 30, Time.Second * 30);
            ScheduleEventManager.instance.submitWithFixedDelay(new LoadAllBanUsersEvent(), 2 * Time.Minute, 2 * Time.Minute);
            ScheduleEventManager.instance.submitWithFixedDelay(new ClearAllianceGroupEvent(), 2 * Time.Hour, 2 * Time.Hour);
            ScheduleEventManager.instance.submitWithFixedDelay(new ClearAllianceRejectRelationEvent(), Time.Hour, Time.Hour);

            ScheduleEventManager.instance.submitWithFixedDelay(new AllianceBossStateEvent(), Time.Minute * 1, Time.Second * 30);
            ScheduleEventManager.instance.submitWithFixedDelay(new LoadBadWordEvent(), 30 * Time.Second, Time.Minute * 15);
            ScheduleEventManager.instance.submitWithFixedDelay(new ClearInvalidCityNodeEvent(), 30 * Time.Minute, 30 * Time.Minute);
            ScheduleEventManager.instance.submitWithFixedDelay(new CheckClientRequetForwardTimeout(), Time.Second * 15, Time.Second * 15);
            ScheduleEventManager.instance.submitWithFixedDelay(new LoadGMDataEvent(), Time.Minute, Time.Minute * 5);
            ScheduleEventManager.instance.submitWithFixedDelay(new LoadAppsflyerDataEvent(), 0, 15 * Time.Minute);
            ScheduleEventManager.instance.submitWithFixedDelay(new LoadTalkingDataEvent(), 0, 15 * Time.Minute);
            ScheduleEventManager.instance.submitWithFixedDelay(new ClearAllianceBuildingEvent(), Time.Day, Time.Day);
            ScheduleEventManager.instance.submitWithFixedDelay(new CheckCityBuffExpireEvent(), Time.Minute * 2, 5 * Time.Minute);
            ScheduleEventManager.instance.submitWithFixedDelay(new CheckMilitaryOpenServerIdEvent(), Time.Second * 30, 5 * Time.Minute);
            ScheduleEventManager.instance.submitWithFixedDelay(new CheckAllianceRaidJoinUserEvent(), 5 * Time.Minute, 5 * Time.Minute);
            ScheduleEventManager.instance.submitWithFixedDelay(new ClearUnusedCrossGSServerConnectorEvent(), 1 * Time.Minute, 1 * Time.Minute);
            ScheduleEventManager.instance.submitWithFixedDelay(new CheckRandomTaskCycleEvent(), Time.Minute, Time.Minute);
            ScheduleEventManager.instance.submitWithFixedDelay(new CheckAllianceHelpRequestEvent(), 5 * Time.Minute, 5 * Time.Minute);
            ScheduleEventManager.instance.submitWithFixedDelay(new DeleteInvalidCityNodeEvent(), 5 * Time.Minute, 5 * Time.Minute);
            ScheduleEventManager.instance.submitWithFixedDelay(new CheckTimeoutFinishBattleEvent(), 1 * Time.Minute, 1 * Time.Minute);
            ScheduleEventManager.instance.submitWithFixedDelay(new ClearExpireSummonMonsterEvent(AllianceInfo.NO_ALLIANCE), Time.Minute, Time.Minute);
            ScheduleEventManager.instance.submitWithFixedDelay(new ClearExpireRedPackageEvent(), Time.Minute * 5, Time.Minute * 5);
            ScheduleEventManager.instance.submitWithFixedDelay(new CheckRefreshTreasureNodeEvent(), Time.Second * 5, Time.Second * 5);
            ScheduleEventManager.instance.submitWithFixedDelay(new ClearExpireTreasureNodeEvent(AllianceInfo.NO_ALLIANCE), Time.Minute, Time.Minute);
            ScheduleEventManager.instance.submitWithFixedDelay(new RefreshAllianceMissionEvent(), Time.Minute, Time.Minute);
            ScheduleEventManager.instance.submitWithFixedDelay(new ClearPveChapterNodeEvent(), Time.Minute, Time.Minute);
            ScheduleEventManager.instance.submitWithFixedDelay(new KingdomMemberAppointmentCheckEvent(), 0, Time.Minute);
            ScheduleEventManager.instance.submitWithFixedDelay(new PushCustomSystemNotificationEvent(), Time.Minute * 5, Time.Minute * 5);
            ScheduleEventManager.instance.submitWithFixedDelay(new PushCallbackNotificationEvent(), Time.Minute * 10, Time.Hour * 8);
            ScheduleEventManager.instance.submitWithFixedDelay(new PushCallBackNotificationByConfEvent(), Time.Minute * 30, Time.Hour);
            ScheduleEventManager.instance.submitWithFixedDelay(new CheckRealmTaskActEvent(), Time.Minute, Time.Minute);

            ScheduleEventManager.instance.submitWithFixedDelay(new CheckAuctionRewardSendEvent(1,0,0), Time.Minute, Time.Hour);

            ScheduleEventManager.instance.submit(new LoadWorldAllianceEvent());
            ScheduleEventManager.instance.submitatFixedRate(new CheckBattleLogPathEvent(), 0, Time.Day);
            ScheduleEventManager.instance.submitWithFixedDelay(new CheckAllianceChiefEvent(), Time.Minute * 2, Time.Minute * 2);
            ScheduleEventManager.instance.submitWithFixedDelay(new BatchOperationEvent(), 0, Time.Second);
            ScheduleEventManager.instance.submitatFixedRate(new CheckAllianceAgendaEvent(), 60 * Time.Second,
                    GlobalConf.instance.getAgendaOfflineMsgTime() * Time.Second);

            ScheduleEventManager.instance.submitWithFixedDelay(new BatchSyncMapDataTroopEvent(), 0, Time.Second);
            ScheduleEventManager.instance.submitWithFixedDelay(new BatchSyncSpeedUpAllianceBattleTroopEvent(), 0, Time.Second);
            ScheduleEventManager.instance.submitWithFixedDelay(new BatchSyncMapDataNodeEvent(), 0, Time.Second);
            ScheduleEventManager.instance.submitWithFixedDelay(new BatchSyncTowerEvent(), 0, Time.Second);
            ScheduleEventManager.instance.submitWithFixedDelay(new BatchSyncAddMarchingTroopEvent(), 0, Time.Second);
            ScheduleEventManager.instance.submitWithFixedDelay(new BatchSyncAlliBattleEvent(), 0, Time.Second);
            ScheduleEventManager.instance.submitWithFixedDelay(new ClearAutomaticKMLogEvent(), Time.Minute, 7 * Time.Day);
            ScheduleEventManager.instance.submitWithFixedDelay(new AutoSMOffLineNoticeEvent(), Time.Minute, Time.Minute);
            ScheduleEventManager.instance.submitWithFixedDelay(new ClearKingdomAndVicecityPackageLogEvent(), Time.Hour, Time.Hour);
            ScheduleEventManager.instance.submitWithFixedDelay(new SyncUserAOZCoinLogToPaymentEvent(), Time.Minute, Time.Minute);
            ScheduleEventManager.instance.submitWithFixedDelay(new ValleyWarRetreatItemEvent(), Time.Minute, Time.Second * 10);
            ScheduleEventManager.instance.submitWithFixedDelay(new ValleyItemTakeEffectEvent(), Time.Minute, Time.Second * 10);
            ScheduleEventManager.instance.submitWithFixedDelay(new ThreeKingdomItemTakeEffectEvent(), Time.Minute, Time.Second * 10);
            ScheduleEventManager.instance.submitWithFixedDelay(new ThreeKingdomRetreatItemEvent(), Time.Minute, Time.Second * 10);
            ScheduleEventManager.instance.submitWithFixedDelay(new LoadPlatfromBindPublicKey(), 3 * Time.Minute, 3 * Time.Minute);
            ScheduleEventManager.instance.submitWithFixedDelay(new SyncUserJailBreakLogToPaymentEvent(), Time.Minute, Time.Minute);
            ScheduleEventManager.instance.submitWithFixedDelay(new AllianceDonateProcessEvent(), Time.Minute, Time.Second / 2);
            ScheduleEventManager.instance.submitWithFixedDelay(new AllianceHelpEvent(), Time.Second, Time.Second / 5);


            time = Time.nowLong();
            AlliBattleService.instance.onBootstrap();
            LoggerService.info("AlliBattleService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            AllianceRaidService.instance.onBootstrap();
            LoggerService.info("AllianceRaidService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            LuckyDrawActivityService.instance.onBootstrap();
            LoggerService.info("LuckyDrawActivityService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            AlliBattleChallengerManager.instance.onBootstrap();
            LoggerService.info("AlliBattleChallengerManager.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            WeChatPayService.instance.onBootstrap();
            LoggerService.info("WeChatPayService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            SlaughterCarnivalActivityService.instance.onBootstrap();
            LoggerService.info("SlaughterCarnivalActivityService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            LoggerService.onBootstrap();
            LoggerService.info("LoggerService.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            CreateNewUserManager.instance.onBootstrap();
            LoggerService.info("CreateNewUserManager.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            MessageAuditService.instance.onBootstrap();
            LoggerService.info("MessageAuditService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            UserBindEmailService.instance.onBootstrap();
            LoggerService.info("UserBindEmailService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            AllianceDailyBigBossService.instance.onBootstrap();
            LoggerService.info("AllianceDailyBigBossService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            QueryKingsOptimize.instance.onBootstrap();
            LoggerService.info("QueryKingsOptimize.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            ScheduleEventManager.instance.submit(new ServerRestartEvent(startTime, Time.nowLong()));
            ScheduleEventManager.instance.submitatFixedRate(new UserOnlineTimeUpdateEvent(), 5 * Time.Minute, 5 * Time.Minute);
            ScheduleEventManager.instance.submitatFixedRate(new UserSyncTimeUpdateEvent(), 5 * Time.Minute, 5 * Time.Minute);
            ScheduleEventManager.instance.submitWithFixedDelay(new TroopDeleteEvent(), 30 * Time.Minute + (long) (90 * Time.Minute * Math.random()),
                    Time.Minute * 120);
            ScheduleEventManager.instance.submitWithFixedDelay(new AllianceAIInviteEvent(), GlobalConf.instance.getAlliRecomEventStartTime(), GlobalConf.instance.getAlliRecomFilterIntervalTime() * Time.Second);
            ScheduleEventManager.instance.submitWithFixedDelay(new ClearInCityWarLogEvent(), GlobalConf.instance.getClearInCityWarLogDelayTime(), Time.Day);
            ScheduleEventManager.instance.submitWithFixedDelay(new ClearOrdnanceRefreshLogEvent(), GlobalConf.instance.getClearInCityWarLogDelayTime(), Time.Day);
            ScheduleEventManager.instance.submitWithFixedDelay(new ClearOrdnanceBuyLogEvent(), GlobalConf.instance.getClearInCityWarLogDelayTime(), Time.Day);
            ScheduleEventManager.instance.submitWithFixedDelay(new GmReloadBanUserEvent(), Time.Minute * 5, Time.Minute * 15);
            ScheduleEventManager.instance.submitWithFixedDelay(new CheckIllegalIconEvent(), Time.Minute * 10, Time.Minute * 10);
            ScheduleEventManager.instance.submit(new LoadStarUserAndAlliPowerEvent());
            ScheduleEventManager.instance.submit(new ClearGoldFarmerLogEvent());

            ScheduleEventManager.instance.submitWithFixedDelay(new TeamRacingBatchUpdateScoreEvent(), 0, Time.Second);
            ScheduleEventManager.instance.submitWithFixedDelay(new CheckGmMessageEvent(),Time.Minute, 5 * Time.Second);
            ScheduleEventManager.instance.submitWithFixedDelay(new GSDestroyIosEvent(), Time.Minute * 3, Time.Minute);


            time = Time.nowLong();
            AllianceBountyActivityService.instance.onBootstrap();
            LoggerService.info("AllianceBountyActivityService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            AllianceTreasureActivityService.instance.onBootstrap();
            LoggerService.info("AllianceTreasureActivityService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            AllianceService.instance.onBootStrap();
            LoggerService.info("AllianceService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            NppaDataManager.instance.onBootstrap();
            LoggerService.info("NppaDataManager.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            UraniumMonsterService.instance.onBootstrap();
            LoggerService.info("UraniumMonsterService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            ScheduleEventManager.instance.submitWithFixedDelay(new TeamRacingGetCrosTeamEvent(), 0, Time.Second * SystemConfigService.instance.getTeamRacingLoadCrossTeamIntervalSecond());
            ScheduleEventManager.instance.submitWithFixedDelay(new TeamRacingGetMyServerTeamsEvent(), 0, Time.Second * SystemConfigService.instance.getTeamRacingLoadLocalTeamIntervalSecond());
            LoggerService.info("team racing syn team score, used " + (Time.nowLong() - time) + " ms.");
            time = Time.nowLong();
            TeamRacingService.instance.onBootstrap();
            LoggerService.info("team racing on bootstrap, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            ThreeKingdomService.instance.onBootstrap();
            LoggerService.info("ThreeKingdomService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            AccountService.instance.loadAllGSUser();
            LoggerService.info("AccountService.instance.loadAllGSUser() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            SimulatorUserDetectService.instance.onBootstrap();
            LoggerService.info("SimulatorUserDetectService.instance.onBootstrap() completed, used " + (Time.nowLong() - time) + " ms.");

            time = Time.nowLong();
            context.end();
            LoggerService.info("context.end() completed, used " + (Time.nowLong() - time) + " ms.");

            LoggerService.logEvent();
            context.clear();
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(0);
        }
    }

    private static void checkEnums() {
        IdEnum.check(RPCAction.class);
        IdEnum.check(RPCErrorType.class);
    }

    public static boolean isStarted() {
        return started;
    }
}
