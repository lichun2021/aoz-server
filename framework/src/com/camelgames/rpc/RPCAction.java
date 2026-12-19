package com.camelgames.rpc;

import com.camelgames.GameEnum;
import com.camelgames.IdEnum;

/** 1) 0-999系统内部api,*/
/** 2) 所有的服务器类型 1000-1999 */
/** 3) 单点api ... 10000以后游戏服务器api */
public enum RPCAction implements GameEnum {

    // system 0
    none(0),

    // gs对外内部使用
    sync(1), //
    clearCache(2), //
    getConf(3), //
    reloadConf(4), //
    reload(5), //
    syncHostStatus(6), //
    checkServerStatus(7), //
    checkAlliBattleServerStatus(8), // 盟战服务器状态检查
    checkStatus(9), // 检测可用性

    // sso对外内部使用
    ssoReload(101), //
    ssoAuth(102), //
    ssoCheckServer(103), //
    ssoCheckVersion(104), //
    ssoUpdateAccount(105), //
    ssoSearchUser(106), //
    ssoGetUserServerInfo(107), //
    ssoGetServerInfo(108), //
    ssoCreateAlliance(109), //
    ssoGetAllianceServerInfo(110), //
    ssoGetUserInfo(111), //
    ssoSetUserName(112), // 设置玩家的名字
    ssoGetAuthKey(113), //
    ssoBindChannel(114), //
    ssoUnbinkChannel(115), //
    ssoReloadBundleResource(116), //
    ssoCheckServerStatus(117), //
    ssoTransferServer(118), //
    ssoCreateNewUser(119), //
    ssoChangeServerKingInfo(120), //
    ssoGetUserInfoFromIconServer(121), //
    ssoCreateNewMonitorUser(122), //
    ssoExchangeAuth(123), //
    ssoReviewPop(124), //
    ssoUpdateReviewPop(125), // 更新ReviewPop
    ssoGetSuggestServer(126), // 获取推荐服务器
    ssoUserCountByDevice(127), // 获取设备有几个关联玩家
    ssoBindIdfa(128), // 绑定idfa
    ssoChannelServerMaping(129), // 验证渠道，版本，和server映射关系
    ssoGetServers(130), //
    ssoModifyTaiqiUser(131), //
    ssoCheckUserIdCard(132), // 身份证验证
    ssoCheckUserIdCardStatus(133), // 检查身份认证状态
    nppaCheckUserIdCard(134), // 中宣部身份证验证
    labaGetServersFromSsoServer(135), // laba服务器获取sso服务器列表用来做
    ssoGetIP(136),
    /**
     * 合服时切号相关操作
     */
    ssoMergeQueryUser(138), // 合服时查询绑定用户
    ssoMergeQuerySMS(139), // 合服时发送验证码
    /**
     * 身份认证服务器独立出来
     */
    idCardBindToIdSvr(140), // 客户端->实名认证服,客户端做绑定操作,获得绑定消息
    idCardBindToGSSvr(141), // 客户端->游戏服,客户端绑定成功后把收到的消息传给游戏服
    ssoGetUserBase(143), // 获取单个user信息
    idCardVNCreateLogToIdSvr(144),
    idCardVNLoginLogToIdSvr(145),
    idCardVNBindToIdSvr(146),
    ssoVNAuth(147),
    vnAuthBind(148), // 用于切换版本前提前让越南用户注册绑定账号
    ssoVNAuthCreate(149),
    ssoGetAppsiToken(150),
    ssoGetAdjacentServerIds(151),

    /**
     * 手机号服务器独立出来
     */
    get_channel_user_id(152), // 客户端通过手机号查询channelUserId
    get_phone(153), // 客户端通过channelUserId查询手机号
    send_verified_code(154), // 服务器通过channelUserId发送短信

    douyin_verify_user(155), // 抖音云包校验用户
    douyin_mobile_to_user(156), // 抖音云包手机号获取已创建user
    douyin_bind_user(157), // 抖音云包手机号绑定userId
    
    // payment对外内部使用
    paymentAddPaymentResult(201), //
    paymentReceipt(202), //
    giveMonthCardReward(203), //
    paymentCheckSubscription(204),
    paymentCancelSubscription(205),
    paymentUserAOZCoinLog(208),
    camelPaymentReceipt(209),//壳木支付回调
    successRecordFlameRefund(210), // 代币退款礼包同步日志
    iosLookupOrderInfo(211), // 苹果订单反查
    douyinPaymentReceipt(212), // 抖音支付回调
    /**
     * 抖音对应本地包切号相关操作
     */
    douyinQueryUser(213),
    douyinQuerySMS(214),
    ssoConfirmDMA(215),

    
    // emailbind 250-260
    sendEmailBindVerify(251),
    sendEmailUnbindVerify(252),
    receiveEmailBindVerify(253),
    receiveEmailUnbindVerify(254),

    // 跨服tcp通讯通用
    crossForward(301), // 跨服王城战转发
    crossHeartBeat(302), // 心跳检查
    crossCommonResponseSync(303), // 跨服王城战转发   
    crossUpdateCityEffect(304), 

    // 900-1000测试用
    testCreateOrder(900), //
    testAny(901), //
    testOpenBossNpc(902), //
    testGetDebugIOLog(903),
    testGetConf(904), //获取测试配置 
    testLogin(905), //测试登陆
    testGiveReward(906), //测试给予奖励
    testRecruitHero(907), //测试英雄招募各种随机数情况
    testRefugee(908), //测试难民功能
    testAlliance(909), //测试联盟相关功能
    testAllianceBuilding(910), //测试联盟建筑相关功能
    testWorldStage(911), //测试世界阶段相关功能
    testMail(912), //邮件相关的测试
    testCycleGroup(913), //大循环测试
    testDiligence(914),//勤政系统测试
    testPayment(915), // 给版署用的支付
    testSuperCycleGroup(916), //跨服大循环测试

    // sso对外 1000
    ssoGetServerList(1000), //
    ssoTaiqiListServers(1001), //泰奇国内登录， 列出服务器列表
    ssoTaiqiSelectServer(1002), //泰奇国内登录，选择服务器
    ssoSendVertifyCodeFromServerMerge(1003), //
    ssoGetChAuthKeyFromServerMerge(1004), //
    // 越南版署包专用
    ssoVNBanshuAuth(1100), // 获取用户名
    ssoVNBanshuCreate(1101), // 注册
    ssoVNBanshuLogin(1102), // 注册
    ssoVNBanshuVerify(1103), // 身份校验
    ssoVNBanshuBind(1104), // 绑定authkey
    ssoVNVerify(1105),
    ssoGetPCBundleUrl(1106),
    ssoGetCBundleUrl(1107),
    ssoCBundleError(1108),

    // gs 2000 gs间跨服消息
    gsSingleChat(2000), //
    gsQueryUserRankBoard(2001), // 跨服玩家排行榜
    gsQueryAllianceRankBoard(2002), // 跨服联盟排行榜
    gsAddInvitee(2003), // 邀请成功
    gsInviteeLevelUp(2005), // 邀请人升级
    gsInviteePaySuccess(2004), // 邀请人支付成功
    gsGetUserSimple(2006), // 获得用户基本信息
    gsGetUserBindDevice(2007), // 获取用户绑定的手机设备

    gsCrossWarDeclare(2100), // 跨服战宣战
    checkAlliBattleTrans(2102), // 检查盟战服是否完成事务
    gsCheckAlliBattleStatus(2103), // 检查gameServer连接跨服战斗服是否ok
    gsQueryUserRankFristOne(2104), // 跨服玩家排行榜榜首
    gsQueryAlliRankFristOne(2105), // 跨服联盟排行榜榜首
    gsAddAllianceTreasureScore(2106), //联盟寻宝给用户加积分
    gsAddAllianceBountyScore(2107), //联盟赏金活动给用户加积分
    gsGiveFlowerMessage(2108), // 送花消息

    // 头像审核
    uploadIcon(3000), // 上传头像
    approveIcon(3001), // 审核头像, 未使用

    uploadFlag(3002), // 上传联盟旗帜

    // account&city 10000
    login(10000), //
    buildingHarvest(10001), //
    buildingOperation(10002), //
    getUserInfo(10003), //
    buildingProduce(10004), //
    getProduction(10005), // 获取资源田产量
    dismissSoldier(10007), // 解雇士兵
    setName(10008), // 修改主角名字
    setIcon(10009), // 修改主角icon
    changeBuildingProduce(10006), // 修改生产内容

    useItem(10011), // 使用道具
    buyItem(10012), // 购买道具
    setUserLanguage(10013), // 设置语言
    searchUser(10014), // 设置语言
    relogin(10015), // 重新登录
    refreshNormalUserToken(10052), // 非脱机脚本用户刷新token
    userLoginUrl(10053), // 记录Login的时候的实际server url
    moveInnerBuilding(10016), // 移动城内建筑
    bindChannel(10017), unbinkChannel(10018), //
    getChAuthKey(10019), //
    bindChannlePC(10050), // pc端apple signin绑定渠道
    getChAuthKeyPC(10051), // pc端apple signin获取绑定信息

    updateAccount(10021), //更新用户信息(例如同步邮件id)
    updateUserInfoExt(10022), // 更新用户额外信息(签名?)
    checkSignature(10023), // 检查签名并返回违禁词

    updateIosApn(10020), //修改push的key 
    createNewUser(10024), //创建新用户 
    getInviteList(10025), //获取邀请用户列表
    userShorterInviteUrl(10026), // 生成短链接
    bindPhone(10027), // 绑定手机号
    resendVerificationCode(10028), // 重新发送验证码

    execute(10029), //执行特殊lua脚本，反外挂模拟器
    getCaptcha(10030), //获取验证码
    checkCaptcha(10031), //检查验证码
    getHotSaleList(10032), //热卖列表
    buyHotSaleItem(10033), //购买热卖道具
    getConsumeActivityData(10034), //获取消费活动信息
    consumeActivityBuy(10035), //消费活动购买
    consumeActivityOpenChest(10036), //消费活动开箱
    addUserPoint(10037), //
    useHeroXpCard(10038), //使用英雄经验卡
    resetHero(10039), //重置英雄
    starUpHero(10040), //英雄升星
    changeHeroOfficer(10041), //英雄上阵
    recruitHero(10042), //英雄招募
    composeHeroSkill(10043),//合成英雄技能
    studyHeroSkill(10044),//学习英雄技能
    upgradeHeroSkill(10045),//升级英雄技能
    forgetHeroSkill(10046),//遗忘英雄技能
    decomposeHeroSkill(10047),//分解英雄技能
    upgradeHeroActiveSkill(10048), //升级英雄主动技能
    learnHeroActiveSkill(10049), //学习英雄主动技能

    activeVehicleTech(100052), //激活车厂指定科技

    confirmGdpr(100061), // 欧美用户gdpr确认
    setOpenFunctionStep(100062), // 设置新功能步骤
    getPhoneVerCode(10063), // 解绑手机号的验证码
    useItemOneKey(10064), // 使用道具
    finishMiniMapGuide(10065), // 小地图引导

    vnVerify(10066),

    starUpHeroSkin(10070), // 副官皮肤进阶
    wearHeroSkin(10071), // 副官皮肤穿戴
    shareHeroSkin(10072), // 副官皮肤分享
    popRecordHeroSkin(10073), // 副官皮肤弹窗记录
    levelUpHeroEquipment(10080), // 副官专属装备激活/升级
    levelUpHeroEquipmentMastery(10081), // 副官专属装备专精激活/升级
    resetHeroEquipment(10082), // 副官专属装备重置
    resetHeroEquipmentMastery(10083), // 副官专属装备专精重置

    // world 20000
    addMarchingTroop(20000), //服务器主动下发消息，增加行军部队数据
    worldBuildingOperation(20001), //联盟建筑操作
    battleFight(20002), //游戏服调战斗引擎消息，处理战斗
    syncMapData(20003), //同步地图数据
    cancelDelayMarch(20004), //似乎最后没有使用
    getFarmInfo(20005), //获取矿点信息

    deleteMarchingTroop(20006), //服务器主动下发消息，删除行军数据
    getBattleResult(20007), //服务器主动下发消息，战报数据
    moveCity(20008), //迁城
    recallMarch(20009), //行军召回
    sendBackReinforce(20010), //撤回玩家城市驻防部队
    startMarch(20011), //行军
    watchBattle(20012), //观看战斗
    getSimpleFarmInfo(20013), // 获取采集点剩余资源数

    sendBackRally(20014), //撤回集结部队
    speedUpMarch(20015), // 加速行军
    retreatBattle(20016), // 战斗撤军
    antiSiege(20017), // 突围
    unwatchBattle(20018), //不看战斗
    getBattleReport(20019), //获取战斗录像
    getNpcInfo(20020), // 获取npc节点信息
    getReinforceTroop(20021), // 获取驻防部队信息
    dismissRally(20022), // 解散集结
    findNode(20023), // 自动找点
    getAllServerList(20024), // 获取所以服务器列表
    sendQuickFightBattleResult(20025), // 快速战斗结果
    getMarchTroopInfo(20026), // 得到部队信息
    transferServer(20027), // 跳服
    getKingdomWarDefendTroops(20028), // 获取防守部队信息
    transferServerNotification(20029), // 迁服通知
    unSyncMapData(20030), //停止同步地图数据
    getRandomTaskCycleReward(20031), // 获取随机任务列表
    getRandomTaskReward(20032), // 获取随机任务奖励
    petChange(20033), // 换神兽
    petIncubate(20034), // 孵化神兽
    petUpgrage(20035), // 神兽进阶
    petUseSkill(20036), // 神兽使用技能
    petSkillUpgrade(20037), // 神兽技能升级
    petChangeName(20038), // 换神兽名字


    getBuffBuildingInfo(20039), //查看buff建筑信息
    getMarchDistance(20040), //获取行军距离
    jumpServerPrepare(20041), // 跳服之前的准备(告诉客户端要跳的位置 世界阶段等)
    findAllianceMovePos(20042), //查找联盟迁城的目标点

    automaticKillMonster(20043), // 自动杀怪
    automaticKillMonsterStartMarch(20044), // 自动杀怪行军
    automaticKillMonsterlog(20045), // 自动杀怪log

    titanChangeName(20050),//泰坦更换名字
    titanSkillUpgrade(20051), // 泰坦技能升级
    titanUpgrage(20052), // 泰坦进阶
    titanActive(20053), // 泰坦激活
    useTitanXpCard(20054), //使用泰坦经验卡
    titanBuyStamina(20055), // 泰坦购买体力
    titanSkillReset(20056), // 泰坦技能重置
    titanShare(20057), // 泰坦分享
    titanSkinCompose(20058), // 泰坦皮肤合成
    titanActiveCountdown(20059), // 开启泰坦激活倒计时
    titanSkinWear(20060), // 泰坦皮肤穿戴
    titanSkinStarUp(20061),//泰坦皮肤升级
    titanSkinExchange(20062),//泰坦皮肤碎片兑换
    titanSkinShare(20063), // 泰坦皮肤分享
    
    titanEquipPartUpgrade(20064), // 泰坦装备组件进阶
    titanEquipSkillUpgrade(20065),// 泰坦装备技能进阶
    syncMapThumbnail(20066), //
    titanSkillStarUp(20067), // 泰坦技能升星


    // alliance 30000
    getAllianceBuildings(30000), // 获取联盟建筑列表
    getAllianceSuperResource(30001), // 获取联盟超级矿
    createAlliance(30002), // 创建联盟
    searchAllianceList(30003), // 搜索联盟列表

    getAllianceTerritory(30005), // 获取联盟领土
    getAllianceInfo(30006), // 获取联盟信息
    allianceRequestOperation(30007), // 获取联盟建筑列表
    updateAllianceInfo(30008), // 修改联盟信息
    isCheckAllianceName(30009), // 是否是唯一联盟名称或简称
    getAllianceRequestList(30010), // 获取入盟请求列表
    getAllianceMemberList(30011), // 获取联盟成员列表
    changeAllianceMemberRank(30012), // 修改联盟成员的rank
    kickAllianceMember(30013), // 踢人
    dismissAlliance(30014), // 解散联盟
    getSmallMapData(30015), // 获取联盟小地图数据
    quitAlliance(30016), // 退出联盟
    transferChief(30017), // 转让盟主
    getAllianceHelpRequestList(30018), // 获取联盟帮助列表
    sendAllianceHelpRequest(30019), // 发送联盟帮助
    acceptHelpRequest(30020), // 收到联盟帮助
    helpAllianceHelpRequest(30021), // 帮助盟友
    getAllianceLogs(30022), // 获取联盟日志列表
    getAllianceBuilding(30023), // 获取联盟信息
    getAllianceDefendTroops(30024), // 获取联盟建筑驻军
    inviteJoinAlliance(30025), // 邀请别人加入联盟
    inviteJoinAllianceLists(30026), // 获取邀请加入联盟的列表
    addAllianceMessageLog(30027), // 发送联盟留言
    setAllianceFlag(30028), // 设置联盟旗帜
    getAllianceTechData(30029), // 获取联盟科技数据
    donate(30030), // 捐献
    buyAllianceStoreItem(30031), // 联盟商店购买
    getAllianceStore(30032), // 获取联盟商店
    setRelationship(30034), // 建立联盟联系
    getRelationship(30035), // 查询联盟关系
    setAllianceLanguage(30036), // 设置联盟语言
    getAllianceDepotInfo(30037), // 查看联盟仓库数据
    giveAllianceDepotResource(30038), // 发放联盟仓库资源
    getAllianceTaxLog(30039), // 联盟税收记录
    getAllianceCityInfo(30040), // 获取联盟主殿位置
    resetDonateCD(30041), // 重置联盟科技捐献CD
    getBuildAllianceFlagInfo(30042), // 获取建造联盟旗帜信息
    setAllianceFlagEffect(30043), // 设置联盟旗帜特效
    getServerMapData(30044), // 服务器地图列表
    allianceRelationshipOperation(30045), // 联盟关系设置
    queryAllianceBuildingStatus(30046), // 查询联盟建筑状态
    getAllianceBossRank(30047), // 获获取最新联盟boss排名
    getOldAllianceBossRank(30048), // 获取往期排行榜
    allianceBossOpen(30051), // 联盟boss战开启
    allianceBossRefresh(30052), // 查看联盟boss当前状态
    queryMapProtableGate(30053), // 查看大地图上传送门点的状态
    getAllianceBossRankConf(30054), // 获取联盟boss排行榜配置
    setAllianceRecommendTech(30055), // 设置推荐科技
    updateSpeedUpAllianceBattleTroop(30056), // 更新加速行军的部队的联盟战争信息
    getAllianceSkillData(30057), // 获取联盟科技数据
    allianceSkillDonate(30058), // 联盟科技升级
    allianceSkillActivate(30059), // 技能激活
    recallUndead(10060), //
    setAllianceRecommendSkill(30061), // 设置推荐科技
    getAlliHieronStatus(30062), // 获取联盟神庙状态
    getSuperMineStatus(30063), // 获取超极矿状态
    queryAlliTask(30064), // 查询联盟目标
    appointmenttAllianceOfficer(30065), // 设置联盟官员信息
    listAllianceOfficer(30066), // 撤销联盟官员信息
    allianceQuickJoin(30067), // 快速加入开放的联盟
    allianceRallyInfoShare(30068),// 分享集结信息
    powerAssessInfoShare(30069), // 分享战力评价信息
    setAllianceFlagIconBox(30072), // 设置联盟旗帜框
    
    fightAllianceDailyBoss(30101), //挑战联盟日常boss
    queryAllianceDailyBossStatus(30102), //查询联盟当前日常boss信息
    queryAllianceDailyBossRank(30103), //查询本服联盟日常boss排名
    getAlliancePopularityList(30104), // 获取联盟成员声望排行

    // task 40000
    rewardUserTask(40002), // 领取任务奖励
    guideUserTask(40003), //
    rewardWorldStage(40004),//领取世界阶段奖励
    rewardWorldMission(40005), //领取世界任务奖励
    
    // mail 50000
    rewardMail(50001), // 领取邮件奖励
    deleteMails(50002), // 删除邮件
    gmSendSysMail(50003), // GM发送邮件, 仅用于测试
    singleChat(50004), // 单人聊天
    collectMail(50005), // 邮件收藏

    allianceChatMail(50007), // 联盟聊天, 联盟邮件
    allianceShareMail(50008), // 联盟战报分享
    getAllianceShareBattleReport(50009), // 联盟战报查询

    wearEquip(60000), // 穿装备
    unwearEquip(60001), // 卸装备
    resetUserTech(60004), // 重置装备科技
    upgradeUserTech(60005), // 升级玩家科技
    upgradeMaterial(60006), // 升级材料
    decomposeEquip(60011), // 分解装备
    synthesisItem(60012), // 碎片合成
    activeBadge(60013), // 激活纹章
    upgradeBadge(60014), // 进化纹章
    showUserTerm(60015), // 显示条款
    agreeUserTerm(60016), // 同意条款


    wearDiamond(60017), // 穿宝石
    unwearDiamond(60018), // 穿宝石
    upgradeDiamond(60019), // 升级宝石
    composeDiamond(60020), // 合成宝石
    decomposeDiamond(60021), // 拆解宝石
    decomposePaper(60022), // 拆解宝石图纸

    activeMatrix(60023), // 激活矩阵
    upgradeMatrix(60024), // 升级矩阵
    equipDetailShare(60025), // 装置分享
    badgeGuide(60026), // 勋章系统引导

    // 聊天
    sendAllianceChatMessage(70001), // 联盟聊天
    refreshAllianceChatMessage(70002), // 刷新聊天消息
    sharePos(70003), // 联盟频道分享坐标
    shareCrossMine(70004), // 联盟频道分享铀矿信息    

    // 活动任务
    queryUserActivity(71001), // 查看活动任务玩家数据
    queryAccumulateActivity(71002), // 查看累计充值活动信息
    viewActivityDetail(71003), // 查看活动详情
    getActivityReward(71004), // 领取活动奖励
    activityExchanger(71005), activityLottery(71006), activityInvalidPackageExchange(71007), activityTurntable(71008),

    queryAccumulateConsumeActivity(71009), // 查看累计消耗活动信息
    queryOpenServerActivity(71010), // 查询开服活动
    queryUserQuestionSurvey(71020), // 打开问卷答题面板
    answerQuestionSurvey(71021), // 答题
    queryUserPromoteTask(71022), // 促进活跃活动
    getUserPromoteTaskReward(71023), // 促进活跃活动领奖
    getCrossCycleUserInfo(71024), // 跨服大循环用户信息
    getCrossCycleRankInfo(71025), // 跨服大循环排名
    setCrossCycleRankActScore(71026),

    queryUserWorldBoss(71027), //查询用户世界boss信息
    queryWorldBossRank(71028), //查询当前世界boss排名

    doCastleUpgradeOp(71029),//城堡升级活动
    queryComebackReward(71030),//查看回归奖励
    getComebackReward(71031),//领取回归奖励
    getRankBoardDailyReward(71032),//查看排行榜的每日奖励

    // BBS
    createTopic(72001), // 创建话题
    commentTopic(72002), // 评论话题
    likeTopic(72003), // 点赞话题
    getTopicInfo(72004), // 查询话题
    getTopicList(72006), // 获取话题列表
    banUser(72007), // 拉入黑名单
    deleteTopic(72008), // 删除话题
    getSelfTopic(72009), // 获取玩家自己的话题列表
    getBanUserList(72010), // 获取屏蔽的玩家列表
    refreshTopicComment(72011), // 主动拉取话题评论
    followTopic(72012), // follow话题
    unfollowTopic(72013), // unfollow话题
    getFollowTopicList(72014), // 获取follow话题列表
    getTopic10(72015), // 获取10大热门话题
    refreshTopicFollowCommentList(72016), // 刷新follow的话题评论列表
    deleteTopicComment(72017), // 删除话题评论
    report(72018), // 举报
    modMail(72019), // 发送mod信息
    modFind(72020), // 查找mod
    createAllianceGroup(72021), // 创建联盟聊天组
    sendAllianceGroup(72022), // 回复联盟聊天组
    getAllianceGroupMembers(72023), // 获取联盟聊天组成员数据
    leaveAllianceGroup(72024), // 离开联盟聊天组
    checkAllianceGroupName(72025), // 检查联盟聊天组名称
    joinAllianceGroup(72026), // 加入联盟聊天组
    sendEmoji(72027), // 发送表情

    getCommonRankInfo(72300), // 获取通用排行榜数据
    getActivityRankInfo(72301), // 获取通用排行榜数据
    getAllCommonRankInfoForFirstOne(72302), // 获取所有通用排行榜数据第一名

    setTutorial(73000), // 设置新手引导
    setTutorialList(72999), // 跳过新手引导
    openLand(73001), // 开启土地
    setUserSwitch(73002), // 设置用户开关
    setUserSwitchValue(73010), // 设置用户开关
    getNoticeMsg(73003), // 获取推送通知的消息

    getLoginReward(73004), // 获取累积登录奖励
    takeLoginReward(73005), // 领取累积登录每日奖励
    setAutoTranslateLanguage(73006), // 设置自动翻译语言
    useGiftPackageCode(73007), // 使用礼包码
    check_code(73008), // 领取礼包code
    findNodeInTutorial(73009), // 新手引导, 获取最近的农场,伐木场坐标
    getDailyTask(73012), // 领取每日任务
    rewardDailyTask(73011), // 刷新每日任务数据
    useSkill(73013), // 使用主动技能
    worshipAllianceFlag(73014), // 膜拜联盟旗帜
    setUserTag(73015), // 设置标记数据
    deleteUserTag(73016), // 删除标记
    updateGcmToken(73017), // 更新gcm token
    skipTutorial(73018), // 跳过新手引导    
    openLandPrepare(73019), //开启街区,下发相关的战斗数据
    openLandFight(73020), //开启街区战斗结束

    recordTutorial(73021), // 打点新手引导

    setFinishAllianceMoveCity(73022),//记录玩家完成加入联盟后的迁城引导操作
    queryCumulativeLoginConf(73023),//查询累积登录配置
    takeCumulativeLoginReward(73024),//玩家领取累积登录的奖励

    fightDungeonExplorerMonster(73025),//地牢探索攻击怪物/boss
    saveDungeonArmy(73026),//保存地牢战斗军队数据
    queryDungeonExplorerRank(73027),//查询地牢探索的排行数据
    getDungeonExplorerLayerData(730028),//获取地牢层级数据
    pickupDungeonExplorerCellData(730029),//拾取地图格子上面的物品
    pickUpSupplyBox(730030),//拾取地图格子上面的物品
    buyDungeonShopGoods(730031),//购买地牢商店内的物品
    queryDungeonExplorerRewards(730032),//查询地牢探索的排行数据
    openDungeonExplorerCell(730033),//翻开地图格子
    cureDungeonArmy(730034),//使用黄金执行治疗伤兵
    getDungeonExplorerBattleReport(730035),//获取地牢战报列表
    clearOutLayer(730036),//扫荡地牢层
    queryDungeonExplorerAttackZombieMonsterRank(73028),//查询地牢探索攻击丧尸怪的排行数据和历史排行数据
    dungeonExplorerOnlyQueryAttackZombieScoreRankNum(73029),//只查询僵尸怪伤害名次

    doTeamRacingStoreOp(730037), // 赛车-商店操作
    getTeamRacingLvlRwd(730038), // 赛车-领取等级奖励
    autoDecomposeTeamRacingMotor(730039), // 赛车-自动放生等级
    queryUserTeamRacingScoreHistory(730040), // 赛车-查询历史记录
    queryTeamRacingGameKey(730041), // 赛车-查询战斗key
    getTeamRacingHangUpReward(730042), // 赛车-获取挂机收益

    queryTeamRacingPanel(730043), // 赛车-查询主面板数据
    queryTeamRacingTeamRank(730044), // 赛车-查询排行榜
    queryTeamRacingReward(730045), // 赛车-查询奖励
    teamRacingOption(730046), // 赛车-队伍操作
    doTeamRacingGame(730047), // 赛车-挑战
    queryTeamRacingMotor(730048), // 赛车-查询赛车
    activeTeamRacingMotor(730049), // 赛车-激活/使用
    decomposeTeamRacingMotor(730050), // 赛车-分解
    transferFromMotor(730051), // 赛车-培养
    searchTeamRacingTeamForJoin(730052), // 赛车-搜索队伍
    TeamRacingAutomatic(730053), // 自动跑车

    queryTeamRacingTeamLog(730054), // 赛车-查询日志
    seeNewTeamRacingMotor(730055), // 赛车-查看新车
    trapTeamRacingMotor(730056), // 赛车-抽车
    sendTeamRacingChatMessage(730057), //赛车-发送队伍聊天
    refreshTeamChatMessage(730058), // 刷新队伍聊天消息
    getTeamRacingTeamScoreRwd(730059), // 赛车-领取队伍积分奖励
    TeamRacingTeamsForShow(730060), // 查看其他队伍
    SeeTeamInfoSimple(730061),//查看队伍的简单信息
    teamRacingTeamShare(730062),//分享队伍的信息到聊天频道
    teamRacingGetOneTeamInfo(730063),//查看某个队伍信息

    queryBlackFridayConnectPanel(730064),//黑五连线-查看主面板
    takeBlackFridayConnectTaskRwd(730065),//黑五连线-领取任务奖励
    takeBlackFridayConnectStarRwd(730066),//黑五连线-领取星星数奖励

    queryBigHitPanel(730067),//黑五暴击-查看主面板
    doBigHit(730071),//黑五暴击
    exchageBigHitMojo(730072),//黑五暴击-领取/兑换黄金

    queryCumuLoginPanel(730069),//黑五累登-主面板
    takeCumuLoginRwd(730070),//领奖

    noviceGuidanceUpload(730068),//上传活动新手引导完成标识
    bigHitShare(730073),//分享黑五暴击

    queryTeamRacingGetUserScoreList(73030),//查看个人积分列表
    queryUserTeamRacingRewardConf(73031),//查看用户排名奖励
    
    updateServerAuthChannels(73032), // 更新玩家包体开启了哪些channl的服务器第三方验证

    // 红包
    getRedPackageInfo(74001), // 获取红包详细信息
    openRedPackage(74002), // 打开红包
    sendRedPackage(74003), // 发红包
    notifyRedPackage(74004), // 新红包通知


    getMarchSpeedPackageInfo(74005), // 获取联盟加速礼包详细信息
    openMarchSpeedPackage(74006), // 打开联盟加速礼包
    sendMarchSpeedPackage(74007), // 发联盟加速礼包
    notifyMarchSpeedPackage(74008), // 新联盟加速礼包通知

    createPaymentOrder(80000), // 生成一个order
    pay3PartyReceipt(80001), // 支付,从客户端发来的支付请求
    paymentResult(80002), // 支付结果
    setReviewPopType(80003), // 设置弹板评论类型
    getReviewPopType(80004), // 推送弹板评论消息
    seaShopInfo(80005), // 获取海外商城数据
    seaShopBuy(80006), // 在海外商城购买资源
    seaShopSell(80007), // 在海外商城出售资源
    monthcardShopInfo(80025), // 月卡商城数据
    monthcardShopBuy(80026), // 月卡商城购买
    shopinInfo(80037), // 资源特卖信息
    shopinBuy(80038), // 资源特卖购买
    setCustomPayment(80041), // 定制礼包
    getCustomPayment(80042), // 定制礼包
    handOfMidasInfo(80053), // 点金手商城数据
    vnUpayCreatePaymentOrder(80054), // 越南卡充生成一个order
    takeHandOfMidasReward(80055), // 点金手商城奖励领取
    refreshMidasBuff(80056), // 刷新金手商场普通礼包的buff

    getDrawInfo(80008), // 获取抽奖信息
    resetLuckyDraw(80009), // 重置幸运抽奖
    takeLuckyDraw(80010), // 开始幸运抽奖
    takeDivineDraw(80011), // 开始占卜
    cancelDivineDraw(80012), // 放弃占卜
    shareDrawnInfo(80013), // 抽奖分享
    queryShareDrawInfo(80014), // 查询分享的抽奖数据
    updateUserIdfa(80015), // 更新user idfa
    modBanChat(80016), // 聊天白名单人员屏蔽聊天
    getUserLabaData(80017), // 获取用户拉霸数据
    playLaba(80018), // 拉霸抽奖
    queryNpc6Deatils(80019), // 查询NPC6士兵详细数据
    queryRemKillDetails(80020), // 获取个人遗迹详细数据
    setMinTowerPower(80021), // 设置瞭望塔骚然屏蔽战力值
    seaShopExchange(80022), // 在海外商城兑换资源
    queryAlliMission(80023), // 查询联盟日常数据
    rewardAlliMission(80024), // 领取联盟日常奖励
    shareLink(80027), // facebook/wechat 分享
    queryFund(80028), // 查询成长基金
    rewardFund(80029), // 领取成长基金奖励
    queryWish(80030), // 查询许愿池
    rewardWish(80031), // 领取许愿池
    queryLoopMojo(80034), // 查询循环充值, 消耗
    findPve(80035), // 查找pve点数据
    rewardPve(80036), // pve领奖
    finishPveTip(80039), // pve引导
    setMinAlliTowerPower(80040), // 设置瞭望塔骚扰屏蔽战力值
    ewSyncAlliBattle(820041), // 同步联盟战争数据
    queryWorldMission(80043), //查询世界任务
    worldStageChanged(80044), //世界阶段变化的
    //queryNewRemKillDetails(80045), // 获取个人遗迹详细数据
    prosperLevelUp(80046), //繁荣度变化
    queryHighEnergeOreDetails(80047), //查询用户高能矿的情况
    recordErrorPayment(80048), // 客户端发现无效订单    
    seaShopInfo2(80049), // 获取兑换商店数据
    seaShopBuy2(80050), // 在兑换商店购买资源
    seaShopSell2(80051), // 在兑换商店出售资源
    getFreePackage(80052), //领取免费的礼包

    updateBanSim(820055), // 记录模拟器数据
    batchUpdateSpeedUpAllianceBattleTroop(820058), // 批量更新加速行军的部队的联盟战争信息
    syncMapDataTroops(820059), // 同步本服队伍数据    
    batchAddMarchingTroop(820064), // 批量更新进入战场的数据


    ewSyncMapData(820001), // 跨服远征
    ewJoin(820002), // 加入战斗
    ewLeave(820003), // 离开
    ewQuery(820004), // 查询
    ewSyncWar(820005), // 同步状态
    ewQueryReward(820008), // 查询奖励
    ewQueryBattleScore(820009), // 查询战场快报
    ewQueryHistory(820010), // 查询历史记录
    ewRankBoard(820011), //
    ewUpdateUserData(820012), // 同步玩家士兵数据
    ewEnterWildMap(820013), // 进入地图
    ewStartMarch(820014), // 行军
    ewVoid(820018), // 服务器内部消息
    ewHealHospital(820019), // 治疗伤兵
    ewSpeedUpHospital(820020), // 加速伤兵
    ewSyncBattleMail(820021), // 同步战斗邮件
    ewAddWallHp(820024), // 增加城墙血量
    ewError(820029), // 错误消息
    ewTicker(820030), // 跑马灯
    ewOfflineMsg(820034), // 离线推送
    ewEnd(820035), // 结束时客户端弹板消息
    ewSyncTroop(820036), // 同步troop
    ewUnSyncMapData(820037), //
    ewQueryRule(820038), // 查询积分规则
    ewAddSoldiers(820039), // 蛮荒爆兵
    ewTotalRankBoard(820040), //
    ewSyncCityNode(820042), // 同步玩家主城数据
    ewQueryBet(820043), // 查询下注
    ewDoBet(820044), // 下注
    ewSyncWarBuff(820045), // 同步战斗中的buff
    ewUpdateStar(820046), // 更新星球数据
    ewQueryNode(820065), // 查询蛮荒地图节点
    queryServerSimple(820066), // 查询服务器数据
    ewSyncCitySkin(820085), // 同步城堡皮肤到新远征
    ewHornorOp(820086), // 查询新远征荣誉榜主界面
    ewTitleSuit(881034), // 新远征王国称号
    ewQuerySeasonJoinServers(820087), // 查询一个赛季所有参加服务器历史记录
    ewSyncMapThumbnail(820088), // 远征(全球争霸)小地图
    ewTakePrepareReward(820089), // 远征领取备战奖励
    ewUsePrepareAllianceSkill(820090), // 远征使用备战技能（r4,r5）
    ewQueryPrepareContributionRank(820091), // 远征备战查询贡献榜
    ewThumbPrepareContribution(820092), // 远征备战点赞
    ewSyncReturnItem(820093), // 返还道具

    doArtifactBossOp(830070), // 神器活动界面操作
    getAtUsers(810070), // 查询@的玩家UID
    queryContinuePay(820077), // 查询连续充值
    rewardContinuePay(820078),//领取连续充值奖励
    rewardContinuePayAcc(820080),//领取连续充值累计奖励
    queryImageText(830097), // 查询图文活动

    rewardAccumulate(820098),//领取累充奖励
    rewardAccumulateConsume(820099), //领取累计消费奖励    
    rewardFeedBox(820100),//领取培养宝箱

    superCarnivalWarOfficeUpdate(881000), // 跨服激战官员同步
    superCarnivalWarInfo(881002), // 跨服激战主要板子数据
    superCarnivalWarJoin(881003), // 跨服激战参战
    superCarnivalWarJoinInternal(881004), // 跨服激战参战 - 内部转发
    superCarnivalWarLeave(881005), // 跨服激战飞回原服
    superCarnivalWarLeaveInternal(881006), // 跨服激战飞回原服 - 内部转发
    superCarnivalWarKickEnemy(881007), // 跨服激战结束强制剔除非本服玩家
    superCarnivalWarSyncStatus(881008), // 跨服激战同步状态
    superCarnivalWarHieronProtect(881009), // 跨服激战使用联盟守护
    superCarnivalWarHospitalHeal(881010), // 治疗伤兵
    superCarnivalWarHospitalHarvest(881011), // 收获治疗的伤兵
    superCarnivalWarHospitalSpeedup(881012), // 治疗伤兵加速
    superCarnivalWarRank(881013), // 跨服激战排行榜
    superCarnivalIndependentWarInfo(881014), //独立的跨服激战主要板子数据，实现和881002基本一致，使用两个api主要是活动类型不同，更清晰的区分独立跨服激战和大循环配套的跨服激战    
    superCarnivalSeizeHallSetAttack(881015), //主殿玩法设置攻击时间
    superCarnivalWarRobInfo(881016), // 跨服激战争夺殿相关数据
    syncMapCarnivalBuilding(881017), //跨服激战同步另一个服的争夺殿信息
    getAllianceCarnivalDefendTroops(881018), // 获取联盟争夺殿驻军
    syncBuffBuilding(881020),

    querySpecialWarSoliderCount(881036), // 进入第三方战场,巅峰,秘境,蛮荒,跑马,新远征士兵数量    

    doAssistantOp(860009), // 小助手
    paypalInternalReceipt(881001), // paypal支付回调
    gmPaymentRefund(881051), // GM退款惩罚接口
    getKingdomWarRank(90000), // 获取王城战排行
    getViceCityWarRank(90001), // 获取城市战排行
    queryViceCityWinners(90002), // 获取历史城市战胜利联盟
    getViceCityPackage(90003),//获取城市礼包
    useViceCityPackage(90004),//市长发放城市礼包
    getViceCityPackageHistory(90005),//查看市长发放礼包历史记录
    setViceCityChief(90006), // 设置城市战市长

    setKingdomMember(91005), // 设置王国成员数据
    getKingdomMember(91006), // 获取王国成员数据
    getKingdomSetting(91007), // 获取王国设置面板数据
    setKingdomSetting(91008), // 设置王国设置面板数据
    queryKings(91003), // 获取历届国王信息
    getKingdomPackage(91011), // 查看国王礼包
    useKingdomPackage(91012), // 国王发放联盟礼包
    getKingdomPackageHistory(91013), // 查看礼包发放历史记录
    searchKingdomAlliance(91014), // 搜索王国联盟数据
    sendKingdomMemberRequest(91015), // 发送国王成员申请
    queryKingdomMemberRequest(91016), // 查询国王成员申请列表
    appointmentKingdomMember(91017), // 预约国王官员
    removeAppointmentKingdomMember(91018), // 删除预约国王官员
    getPresidentPackageInfo(91019), // 获取总统红包详细信息
    sendPresidentPackage(91020), // 发送总统红包
    openPresidentPackage(91021), // 领取总统红包
    notifyPresidentPackage(91022), // 新总统红包通知

    crossWarRefreshAlliance(95000), // 随机刷新实力相近的联盟
    crossWarSearchAlliance(95001), // 跨服战搜索联盟
    crossWarEnemyAlliance(95002), // 跨服战仇敌
    crossWarDeclare(95003), // 跨服战宣战
    crossWarTruce(95004), // 休战
    crossWarInfo(95005), // 跨服战数据
    crossWarReportList(95006), // 战报列表
    crossWarReportInfo(95007), // 获取战斗录像
    crossWarMilitaryRankBoard(95008), // 军功排行榜
    crossWarSyncBattleData(95009), // 同步开战时的数据
    crossWarScoreRankBoard(95010), // 获取跨服盟战积分排名
    crossWarDeclareInfo(95011), // 宣战详细数据
    crossWarShareReport(95012), // 分享盟战录像
    crossKingdomWarLogin(96000), //
    crossKingdomWarJoin(96001), //
    crossKingdomJumpServer(96002), //
    crossKingdomWarDeclare(96004), // 跨服王战宣战
    crossKingdomWarInfo(96005), // 跨服王战主要板子信息
    crossKingdomWarReward(96007), // 跨服王战奖励信息
    crossKingdomWarHistory(96008), // 跨服王战历史战报
    crossKingdomWarEnemyList(96009), // 跨服王战宣战列表
    crossKingdomWarXpRank(96010), // 跨服王战势力排行榜
    crossKingdomWarInfoSimple(96011), // 跨服王战对战信息详情
    crossKingdomWarScoreInfo(96012), // 跨服王战战况详情
    crossUpdateCycleGroupData(96013), // 跨服更新大循环数据
    crossUpdateUserPower(96014), // 跨服更新战力
    crossKingdomWarMessage(96015), // 跨服王战聊天
    crossKingdomWarMessageShare(96016), // 跨服王战聊天分享侦查
    refreshCKWarChatMessage(96017), // 跨服王战聊天刷新
    crossKingdomWarWarUpdateView(96018), // 跨服王战同步战斗
    crossKingdomWarEnd(96019), // 跨服王战结束
    crossKingdomWarOfficeUpdate(97019), // 跨服王战官员同步
    crossKingdomWarMailSync(97020), // 跨服王战邮件同步

    STWarUserRank(98000), // 时空之战个人排名
    STWarAllianceRank(98001), // 时空之战联盟排名
    STWarHistory(98002), // 时空之战历史战绩
    STWarInfo(98003), // 时空之战主要板子数据
    STWarReward(98004), // 时空之战奖励数据
    STWarJoin(98005), // 时空之战参战
    STWarJoinInternal(98006), // 时空之战参战 - 内部转发
    STWarLeave(98007), // 时空之战飞回原服
    STWarLeaveInternal(98008), // 时空之战飞回原服 - 内部转发
    STWarFinish(98009), // 时空之战结束
    STWarKickEnemy(98010), // 时空之战结束强制剔除非本服玩家
    STWarOfficeUpdate(98011), // 跨服王战官员同步
    STWarSyncStatus(98012), // 时空之战同步状态
    STWarErrorTip(98013), // 时空之战飞回原服失败
    STWarCreate(98014), // 时空之战
    STWarOfflineMessage(98015), // 时空之战离线推送    
    STWarUpdateAlliUserData(98016), // 时空之战同步中心库数据
    STWarQueryEnemy(98017), // 时空之战查询复仇列表
    STWarRevengeEnemy(98018), // 时空之战宣战
    STWarUpdateEnemy(98019), // 时空之战更新复仇列表
    STWarQueryKillScore(98020), // 时空之战查询杀敌积分
    STWarHieronProtect(98021), // 时空之战使用联盟守护
    STWarSyncWorldUser(98101), //时空，跨服同步WorldUser数据

    STWarHospitalReward(98200), // 时空医院领奖
    STWarHospitalHeal(98201), // 时空医院治疗

    // GMTool
    gmSendMail(100000), // GM发送邮件
    gmQueryBattleRecord(100001), // GM查询战报数据
    gmRewardItems(100002), // GM发送物品奖励
    gmBanUser(100003), // GM系统管理员黑名单
    gmChangeAllianceScore(100004), // GM修改联盟积分
    gmChangeUserDonateInfo(100005), // GM修改联盟个人积分
    gmChangeMojo(100006), // GM修改Mojo
    gmChangeAOZCoin(100007),
    gmDeleteTroop(100008), // GM直接删除队伍
    gmQueryUser(100010), // GM查询user
    gmMoveNode(100011), // GM移动节点
    gmQueryAlliance(100012), // GM查询alliance
    gmDeleteIcon(100013), gmSyncIcon(100009), // GM同步玩家头像
    gmSyncFlag(100014), // GM同步联盟旗帜
    gmChageUserTaskTarget(100016), // GM修改任务数据测试
    gmSendNotification(100015), // GM发送邮件
    gmChangeCityLevel(100017), // 修改主城等级
    gmProduceSoldier(100018), // 生产士兵
    gmRollBack(100019), // 数据回滚
    gmGetSnapshot(100020), // 数据回滚
    gmAddPayment(100021), // 补单
    gmDeleteReportBan(100022), // 删除被举报的信息
    gmSetMod(100023), // 设置玩家的mod属性
    gmBindInvite(100024), // 手工绑定邀请
    gmDeleteById(100025), // GM完全删除话题,头像或者联盟旗帜
    gmAddSoldiers(100026), // Gm补兵
    gmQueryTopic(100027), // GM查询话题
    gmCheckNewUserCount(100028), gmRefreshAllianceBoss(100029), // 刷新联盟boss全局变量
    gmApproveIcon(100040), // GM审核头像，或者联盟旗帜
    gmClearUserApn(100041), cmdConnectBattleServer(100030), cmdDisconnectBattleServer(100031), 
    gmCheckUserToken(100035),
    gmQueryUserOnline(100036), // GM查询user是否在线
    
    userTalkWithGM(100037), // 玩家和GM对话
    updateUserGmMsg(100038), // 玩家和GM对话更新已读状态
    checkGmSessionStatus(100039), // 检查gm会话状态
    closeGmMsg(100055),

    gmDeleteBuyResource(100042), // 删除购买资源
    gmSyncCityLevel(100043), // 同步主城等级
    gmSendCycleRankReward(100044), // 发送大循环活动奖励
    gmDeleteUserChatMsg(100045), // 删除玩家聊天数据

    gmAlliVsStatus(100046), // 修改堡垒争霸赛状态
    gmDeleteBuyResourcePreview(100047), // 删除购买资源
    gmReloadCurrentKingdomInfo(100048), // 重新加载国王数据
    gmSendPaymentPackage(100049), // GM发送购买礼包
    gmSendWelfareMail(100058), // GM发送福利账号邮件
    crossBattleServerTest(100032), connectRaceServerTest(100033), // 连接匹配服务器

    gmChangeServer(100050), // 重新加载国王数据
    gmAddMonthCard(100051), // 福利用户增加月卡
    gmAddWeekCard(100053), // 福利用户增加周卡
    gmAddUraniumCard(100054), // 福利用户增加铀矿月卡
    gmDeleteItem(100059), // GM删除道具
    gmApproveMessage(100060), // GM审核个人签名/联盟宣言/联盟日程
    gmDeleteTopic(100064), // 删除话题
    gmDeleteTopicComment(100063), // 删除评论

    gmStartMerge(100065),

    gmClearAllianceDesc(100066), // GM清除联盟描述
    gmNewSendRewardMail(100068), // GM新发送奖励邮件
    gmQueryUserEffect(100101), //gm查询用户效果组成

    gmAddBattlePass(100102), // 福利用户增加BattlePass金牌
    gmAddUserProtect(100103), // 给单用户开罩

    gmTransferChief(100070), // 转移盟主
    gmVertifyStar(100071), // 审核星球数据

    gmResetAnnouncement(100072), // 重置联盟公告
    gmSetTeamRacingMaxScore(100073), //gm调整玩家最大分值,并同步跨服库
    gmQueryAllianceBattle(100074), //查看联盟AllianceBattle信息，调试问题
    gmUnactiveUserQuitAlliance(100075),
    gmRecycleUserResource(100076), // 清理用户资源

    gmChangeTitanInfo(100080), // 改变信息 (增加泰坦和战机CD)

    gmClearEndlessScore(100081),//gm调整玩家塔防积分为0
    gmQueryBattleChat(100082), // gm查询 远征聊天
    gmQueryWebPayBonus(100083), // 网页支付返利

    gmQueryAccumulateWebPay(100084), // 网页支付累充活动数据
    gmQueryAccumulateWebPayUser(100085), // 网页支付累充玩家数据
    gmDeductUserAozCoin(100086),
    gmWebPaymentMonthlyActivity(100087), // 网页支付奖励
    gmWebPaymentInvitationProgress(100088), // 网页邀请进度
    gsWebPaymentInvitation(100089), // 游戏服之间的消息
    gmWebPaymentLotteryQuery(100090), // 网页支付转盘查询
    gmWebPaymentLotteryDraw(100091), // 网页支付转盘抽奖
    gmWebPaymentLotteryRecord(100092), // 网页支付转盘抽奖记录
    gmWebPaymentPackBuyCount(100093), // 网页支付礼包购买数据
    gmQueryFighter(100094), // 查询玩家战机数据
    gmChangeFighterSkin(100095), // 战机皮肤重置

    gmSendSpecialItemMail(100111), // GM发送道具邮件(网页支付福利中心活动使用)

    // 6600000 - 6600100 跨服盟战
    syncAlliBattle(6600000), // Enter the alliance battle map. Sync data.
    watchAlliBattle(6600001), // If a battle node is inside screen, client ask
    // server to pushing battle data. (Similar with
    // bigmap)
    unWatchAlliBattle(6600002), // If a battle node is outside screen, client
    // tell server to stop pushing battle data.
    // (Similar with bigmap)
    joinAlliBattle(6600003), // The first step, join the battle.
    moveAlliBattle(6600004), // Move from a node(source) to another.
    cancelMoveAlliBattle(6600005), // Cancel movement. Move back to the source
    // node.
    speedUpAlliBattle(6600006), // Speed up movement.
    withdrawAlliBattle(6600007), // Withdraw the army. Move back to the source
    // node.
    backHomeAlliBattle(6600008), // Back home from any node instantly.
    sendAlliBattle(6600009), // If the player has just joined the battle, been
    // killed, or gone back home, player can send the
    // army.
    spyAlliBattle(6600010), // Spy the enemy node.
    healAlliBattle(6600011), // Heal the wounded soldiers.
    updateAlliBattle(6600012), // Update a single node or march, such as: add
    // troop, remove troop, start battle, end battle,
    // add march, remove march, update march
    TransferAlliBattle(6600030), // Once a troop got a transfer buff, it can
    // choose to transfer to an other node
    // instantly.

    harvestAlliHospital(6600014), // 跨服战医院收货
    speedUpAlliHospital(6600015), // 跨服盟战治疗伤兵加速
    finishAlliBattle(6600016), // 战斗结束
    createCrossWarResultMail(6600017), // 跨服战节点战斗结束
    getAlliBattleArmy(6600018), //
    chatInAlliBattle(6600019), // 跨服盟战聊天
    updateAlliBattleUserData(6600020), // 户自己的战场数据
    getAlliBattleSpyReport(6600021), // 获取用户侦查的邮件
    sendAlliBattleQuickFightResult(6600022), // 快速战斗

    testOpenAlliBattle(6600023), // 跨服战测试接口
    quitAlliBattle(6600024), // 用户退出了盟战场景
    alliBattleAddMarch(6600025), // 战斗场景增加march
    alliBattleDeleteMarch(6600026), // 战斗场景删除march
    getAlliBattleReport(6600027), // 获取盟战战报
    alliBattleReloadWar(6600028), // 获取盟战战报
    enterAlliBattle(6600029), // 进入盟战副本
    alliBattleHeartBeat(6600013), // 心跳检查
    getBattleFieldWarId(6600031), // 获取一个唯一的战场id
    getRecommendAlliBattle(6600032), // 查询预约
    appointmentAlliBattle(6600033), // 预约巅峰
    barrageAlliBattle(6600034), // 发送评论
    getBestAlliBattle(6600035), // 精彩录像

    watcherEnterAlliBattle(6600036), // 观察者进入战场
    watcherSyncAlliBattle(6600037), // 观察者syncAlliBattle
    watcherUpdateAlliBattleData(6600038), // 观察者战斗数据更改

    chatInAlliBattleCommand(6600039), // 跨服盟战聊天

    alliRaidRankBoard(7000001), // 联盟副本排行榜
    alliRaidHistory(7000002), // 联盟副本挑战记录
    alliRaidOpen(7000004), // 开启联盟副本
    getKillEnemyRankBoard(7000005), // 获取杀敌排行榜

    // 堡垒争霸赛
    alliVsApply(7000100), // 报名
    alliVsJoin(7000101), // 参战
    alliVsKick(7000102), // 遣返
    alliVsInfo(7000103), // 详情
    alliVsBet(7000104), // 下注
    alliVsRecall(7000105), // 召回
    alliVsTroop(7000106), // 队伍信息
    alliVsReportInfo(7000107), // 战斗录像
    alliVsHistoryInfo(7000108), // 历史战绩
    alliVsRewardInfo(7000109), // 奖励
    alliVsBetCancel(700110), // 取消下注
    alliVsTicker(700111), // 跑马灯
    alliVsHeartBeat(700112), // 心跳检查
    alliVsCancel(700113), // 取消争霸赛
    alliVsSync(700114), // 同步状态
    gmConnectBattleServer(700115), // GM检查连接

    lwSyncMapData(800001), // 荒蛮大陆
    lwJoin(800002), // 加入战斗
    lwLeave(800003), // 离开
    lwQuery(800004), // 查询
    lwSyncWar(800005), // 同步状态
    lwQueryTask(800006), // 获取任务
    lwRewardTask(800007), // 领取奖励
    lwQueryReward(800008), // 查询奖励
    lwQueryBattleScore(800009), // 查询战场快报
    lwQueryHistory(800010), // 查询历史记录
    lwRankBoard(800011), //
    lwUpdateUserData(800012), // 同步玩家士兵数据
    lwEnterWildMap(800013), // 进入地图
    lwStartMarch(800014), // 行军
    lwVoid(800018), // 服务器内部消息
    lwHealHospital(800019), // 治疗伤兵
    lwSpeedUpHospital(800020), // 加速伤兵
    lwSyncBattleMail(800021), // 同步战斗邮件
    lwAddWallHp(800024), // 增加城墙血量
    lwError(800029), // 错误消息
    lwTicker(800030), // 跑马灯
    idCardCheck(800031), // 身份认证
    idCardBindNotify(800032), // 游戏内提示绑定身份证
    lwOfflineMsg(800034), // 离线推送
    lwEnd(800035), // 结束时客户端弹板消息
    lwSyncTroop(800036), // 同步troop
    lwUnSyncMapData(800037), //
    lwQueryRule(800038), // 查询积分规则
    lwAddSoldiers(800039), // 蛮荒爆兵
    lwTotalRankBoard(800040), //
    lwSyncAlliBattle(800041), // 同步联盟战争数据
    lwSyncCityNode(800042), // 同步玩家主城数据
    lwSyncCitySkin(800043), // 同步蛮荒地图皮肤数据
    lwSyncMapThumbnail(800044),

    queryAchieve(810000), // 查询个人成就
    setIconBox(810001), // 设置头像框
    showAchieve(810002), // 完成成就弹板
    getIconBox(810003), // 获取头像框
    removeIconBoxTip(810061), //移除头像框提醒

    dismissEnemyRally(810004), // 玩家飞城解散被敌人集结数据

    getCombineRealmInfo(810005), // 合服主界面
    getCombineRealmRecommendList(810006), // 合服推荐列表
    doCombineRealmRecommendOperation(810012), // 发送合服申请
    getCombineRealmApplyList(810013), // 获取被申请列表
    doCombineRealmApplyOperation(810007), // 合服申请,拒绝申请
    doCombineRealmVote(810008), // 合服投票
    doCombineRealmVertify(810009), // 合服官方审核
    syncCombineRealmData(810010), // 同步合服数据
    doCombineRealmFinish(810020), // 开始合服
    doCombineRealmRecallTroops(810036), // 清空部队数据    

    wearAchieve(810011), // 穿个人成就
    shareEquipInfo(810018), // 分享装备
    needAlliShopItem(810019), // 分享联盟商店数据
    setPreQueue(810021), // 设置预设队列
    getPreQueue(810022), // 获取预设队列
    getMysteryShopInfo(810023), // 查询神秘商店信息
    doMysteryShopOp(810024), // 神秘商店操作
    syncAlliChatMsg(810025), // 重新登录同步联盟聊天数据
    rewardCoach(810026), // 贸易马车领奖
    commitClientError(810029), // 客户端提交错误
    commitClientErrorNew(810031), // 客户端提交错误
    updateOsArch(810030), // 客户端判断模拟器

    giveWeekCardReward(810038), // 领取周卡奖励

    queryStageTask(810039), // 查询阶段任务
    rewardStageTask(810040), // 领取阶段任务奖励
    guideStageTask(810041), // 引导阶段任务
    changeSkin(810052), // 更换城堡装备
    queryOpenPower(810059), // 查询开服战力活动
    rewardOpenPower(810060), // 领取开服战力活动
    disableSkinRemind(810062), //消除皮肤的气泡
    getChatSkin(810063), //获取玩家气泡
    removeChatSkinTip(810064), //移除气泡提醒


    createBattleChatTopic(820048), // 创建战场聊天
    createBattleChatComment(820049), // 评论战场聊天话题
    refreshBattleChatTopic(820050), // 刷新战场聊天
    refreshBattleChatComment(820051), // 刷新战场聊天话题
    syncBattleChat(820052), // 刷新战场聊天话题
    addLoginLog(820053), // 玩家登陆时记录数据
    queryRealmTaskAct(820062), // 查询多档活动奖励
    rewardRealmTaskAct(820063), // 领取多档活动奖励
    likeBattleChatTopic(820071), // 点赞战场聊天
    shareBattleChatPvp(820072), // 分享战场聊天战报
    queryBattleChatPvp(820073), // 获取战场聊天战报
    queryBattleChatPlayback(820074), // 获取战场聊天战报
    queryBattleChatTip(820075), // 获取战场聊天打点信息
    deleteBattleChatComment(820076), // 删除战场聊天评论
    deleteBattleChatTopic(820079), // 删除战场聊天话题
    translateBattleChatTopic(820056), // 翻译战场话题
    translateBattleChatComment(820057), // 翻译战场话题回复
    forceTranslateBattleChatTopic(820060), // 强制翻译战场话题
    forceTranslateBattleChatComment(820061), // 强制翻译战场话题回复
    shareBattleChatGiveFlower(820070), // 分享送花

    queryFeedBoxAct(820082), // 查询培养宝箱活动
    feedItemToFeedBoxAct(820083), // 喂道具给培养宝箱
    unlockMojoLevelFeedBoxAct(820084), // 培养宝箱解锁付费奖励

    updateTranslateText(830007), // 同步翻译文本
    updateAllianceAgendaTranslateText(830008), // 同步联盟日程翻译文本
    doFirstPayOp(830010), // 首充有礼操作    

    queryDiligence(840010), // 查询天道酬勤
    rewardDiligence(840011), // 领取天道酬勤奖励
    rewardDiligenceZcoin(840012), // 领取天道酬勤zcoin

    queryPackageGift(840013),//查询联盟礼包
    rewardPackageGift(840014),//领取联盟礼包
    updateAnonymousSendGift(840015),//更新玩家是否匿名发送联盟礼包
    deletePackageGifts(840016), // 删除联盟礼物
    updateHideWar(840017),//更新联盟战争
    queryAllianceStageTask(840018), // 查询联盟阶段任务
    rewardAllianceStageTask(840019), // 领取联盟阶段任务
    doSafeCodeOp(830020), // 角色安全锁操作

    queryRealmExciteInfo(830074), // 查询联盟活跃活动主面板数据
    queryRealmExciteRank(830075), // 查询联盟活跃活动排行榜
    queryRealmExciteReward(830076), // 查询联盟活跃活动奖励
    rewardRealmExciteBox(830077), // 领取联盟活跃活动奖励
    shareHeroUpgradeStarLv(830078), // 分享英雄升星
    useHeroSkill(830079), // 使用英雄主动技能

    queryLuckyDrawActivity(830081), // 获取大转盘抽奖活动信息
    selectLuckyDrawActivitySpecial(830082), // 选择大转盘抽奖活动大奖
    takeLuckyDrawActivity(830083), // 开始大转盘抽奖活动抽奖
    takeLuckyDrawActivityAuto(830084), // 大转盘连续抽奖    

    createAllianceAgenda(830091), //创建联盟日程
    updateAllianceAgenda(830092), //修改联盟日程
    deleteAllianceAgenda(830093), //删除联盟日程
    queryAllianceAgenda(830094), //查询联盟日程
    doFollowCamelOp(830095), // 关注FB,VK活动
    setTopAllianceAgenda(830096), // 置顶联盟日程
    queryAccumulatePaymentItemActivity(830101), //查询累充返道具活动信息
    takeAccumulatePaymentItemActivity(830102), //领取累充返道具的奖励

    querySlaughterCarnivalActivity(830201), //查询激战狂欢日活动信息
    cureSlaughterCarnival(830202), //治疗伤兵
    harvestSlaughterCarnival(830203), //收获治疗的伤兵
    speedUpSlaughterCarnival(830204), //治疗伤兵加速
    querySlaughterCarnivalRules(830205), //查询激战狂欢日相关规则

    queryAuctionActivity(830301),//查询拍卖行数据
    offerPriceAuctionActivity(830302),//拍卖行出价
    queryUserAuctionHistory(830303),//查询拍卖行历史

    doLottery10Op(830304), // 小转盘
    querySurvey(830305), // 获取调查问卷
    answerSurvey(830306), // 回答调查问卷

    queryTowerDefence(830401), //查询塔防状态
    startTowerDefenceFight(830402), //开启一场塔防战斗
    finishTowerDefenceFight(830403), //结束塔防战斗
    getTowerDefenceReward(830404), //塔防领奖
    infTDGetUserData(830405), //查询塔防无尽模式基础数据
    infTDStartWave(830406), //塔防开始或者继续一场无尽战斗
    infTDWaveFinished(830407), //塔防结束一波无尽战斗
    infTDSkipFight(830410), //塔防跳过战斗自动获得积分
    infTDWeekReward(830411), //无尽塔防领取周奖励
    infTDQueryRank(830412), //无尽塔防查询排名

    queryEndlessShop(830408),//查询无尽商店
    buyEndlessShop(830409),//购买无尽商店物品

    queryEndlessOrdnanceShop(830413),//查询军械商店
    refreshEndlessOrdnanceShop(830414),//刷新军械商店
    buyEndlessOrdnanceShop(830415),//购买军械商店物品

    queryBattlePassActivity(830501), //查询当前的BattlePass的情况
    openBattlePassChest(830502), //开启battle pass的抽奖宝箱
    takeBattlePassTierReward(830503), //领取battle pass当前积分能够领的奖励
    buyBattlePassScore(830504), //购买Battle pass的积分
    openBattlePassChestMulti(830505), // 一键开启battle pass抽奖宝箱
    takeBattlePassTierAllReward(830506), // 一键领取奖励

    getChristmasGift(830521), //获取圣诞节礼物
    queryChristmasGift(830523),
    queryAnniCake(830524), // 查询周年蛋糕活动数据
    finishAnniCakeTask(830525), // 完成周年蛋糕任务
    upgradeAnniCake(830526), // 周年蛋糕升级
    getAnniCakeExtraReward(830527), // 周年蛋糕终极奖励
    queryLoginActivityReward(830528), // 查询登录奖励（activityType:1019）
    getLoginActivityReward(830529), // 获取登录奖励(activityType:1019)

    getAllianceRecharge(830522), //获取联盟充值数据

    getReparationNodeList(840001), //获取补偿起点列表

    doBindEmailOp(850007), // 做绑定邮件操作
    gmBindEmailOp(850008), // 绑定邮件gm擦做
    getBindEmailCnt(850009), // 检查目标服绑定邮件的数量

    crossLabaTicker(850010), // Laba跑马灯

    getAllianceDailyBossHistory(850016), // 超级丧失历史记录

    googleCloudTranslate(860023), // 谷歌翻译
    getLabaRewardLog(860030), // 查询拉霸抽取奖励
    vnUpayGetPaymentItems(860031), // 越南获取支付项
    vnGetPaymentItems(860032), // 越南获取支付项
    vnPayment(860033), // 越南Vtc支付
    vnUPayToGame(860034), // 越南Upay支付
    doWeekCardShopOp(860035), // 福利VIP月卡操作
    takeWeekCardDailyReward(860036), // 福利VIP月卡每日奖励领取
    querySuperCycleInfo(860039), // 查询大循环
    querySuperCycleRank(860040), // 查询大循环
    querySuperCycleHistory(860041), // 查询大循环历史战斗记录

    /**
     * 新组合活动
     */
    decorateChrisTreeOpenPanel(860240), // 打开面板
    decorateChrisTreeUseItem(860241), // 使用道具
    decorateChrisTreeGetConf(860242), // 获取conf
    decorateChrisTreeShop(860243), // 购买道具
    decorateChrisTreeExchange(860244), // 兑换商店兑换道具
    decorateChrisTreeMsg(860245), // 使用道具消息通知
    decorateChrisTreeRank(860250), // 组合活动排行榜

    queryNewBattlePassActivity(860301), //查询当前的新BP的情况
    takeNewBattlePassReward(860302), //领取NewBP某任务奖励
    queryMainCityBP(860303),
    claimMainCityBPReward(860304),
    changeZombiePetName(870001), // 修改僵尸宝宝名字
    healZombiePet(870002), // 治疗僵尸宝宝
    operateZombiePet(870003), // 手术僵尸宝宝
    refreshZombiePetExploreRewards(870004), // 刷新僵尸宝宝探索奖励
    zombiePetExplore(870005), // 僵尸宝宝探索
    zombiePetExploreHarvest(870006), // 僵尸宝宝探索
    healZombieHospitalArmy(870007), // 僵尸宝宝探索
    intimacyZombiePet(870008), // 提升僵尸宝宝亲密度
    queryZombiePetExploreRewards(870009), // 查看僵尸宝宝探索奖励
    upgradeZombieTech(870010), // 升级僵尸科技
    updateZombieSoliderDefence(870011), // 僵尸兵是否守城
    resetZombieTech(870012), // 重置僵尸科技
    updateZombieStoryStep(870013), // 存贮剧情
    exchangeZombieFluid(870014), // 兑换营养液
    dateZombiePet(870015), // 僵尸约会
    collectZombiePetStory(870016), // 收集剧情
    rewardZombieCollect(870017), // 领取剧情收集奖励
    upgradeZombieGene(870018), // 升级僵尸基因
    getZombieGeneTutorialReward(870019),//获取基因优化引导奖励

    startInCityWar(880001), //开始城内战斗
    finishInCityWar(880002),//结束城内战斗
    shareCityWarResult(880003),//分享城内战斗

    queryInCityWarActivity(880101), //查询城内战斗活动信息
    upgradeInCityWarActivityWeapon(880102), //升级城内战活动武器等级
    startInCityWarActivityBattle(880103), //开始城内战活动战斗
    finishInCityWarActivityBattle(880104), //结束城内战活动战斗
    buyInCityWarActivityCount(880105), //购买城内战活动战斗次数
    getInCityWarActivityRank(880106), //获取城内战活动排名信息

    upgradeInCityWarCoreChip(880108), //使用道具升级城内战斗核心芯片
    resetInCityWarCoreChipPoint(880109), //使用道具升级城内战斗核心芯片
    enhanceInCityWarEnhanceChip(880110), //强化城内战斗强化芯片
    refundInCityWarActivity(880111), //回收上一次城内战的元件
    getInCityWarLevelReward(880112), // 领取巨炮等级奖励
    checkInCityWarData(880113), // 校验战斗数据


    doForbidWarChatOp(881019), // 战场聊天禁言操作
    allianceBossStartNext(881030), // 联盟boss战开启下一轮    

    browsePackageLog(890001), // 礼包浏览日志
    gsCreateNewUser(890002), // 玩家主动选择服务器建新号
    getRecommendServer(890003), // 客户端连游戏服查询推荐服务器列表
    ssoGetRecommendServer(890004), // 游戏服连单点查询推荐服务器列表

    cmQueryMineRegion(891001), //核能矿山获取矿区概况
    cmListMineNodes(891002), //核能矿山矿节点列表
    cmViewMineNode(891003), //核能矿山查看矿节点
    cmServerUserCount(891004), //核能矿山,服务器向中心节点报告服务器的用户数目
    cmBuyAttackCount(891005), //核能矿山，购买进攻次数
    cmOccupyMineNode(891006), //核能矿山，占领矿节点
    cmRobMineNode(891007), //核能矿山，掠夺矿节点
    cmAdjustMineNode(891008), //核能矿山，调整自己的矿驻兵
    cmHarvestMineNode(891009), //核能矿山，收获自己的矿
    cmServerError(891010), // 中心服务器出现内部错误    
    cmQueryNewsFeed(891011), //查询矿区动态

    updateHuaWeiToken(881069), // 更新华为token
    updateGetuiToken(881070), // 更新个推token

    allianceTreasureActivity(892000), // 联盟寻宝活动主界面
    allianceTreasureMission(892001), // 联盟寻宝的每日任务
    allianceTreasureTakeReward(892003), // 联盟寻宝领取奖励
    allianceTreasureContributeRank(892004), // 联盟寻宝查询贡献排行榜
    allianceTreasureThumb(892005), // 联盟寻宝贡献排行榜点赞

    reforgeHeroSuperAttribute(892010), // 英雄重铸超凡属性
    upgradeHeroSuperAttribute(892011), // 英雄升级超凡属性
    substituteHeroSuperAttribute(892012), // 英雄替换超凡属性

    newLotteryActivity(892013), // 新转盘主界面
    newLotteryPlay(892014), // 新转盘抽奖
    newLotteryRank(892015), // 新转盘排行榜
    newLotteryBox(892016), // 新转盘宝箱领取
    newLotteryChooseReward(892020), // 自选大奖

    openSelectHeroSuperAttribute(892017), // 英雄自选超凡属性
    confirmSelectHeroSuperAttribute(892018), // 确认自选的超凡属性
    openHeroStarPanel(892019), // 打开升星面板

    useZombiePetSkill(892101), //使用宝宝的技能
    queryAngelCount(892102), //查询当前丧尸兵数量

    allianceBountyActivity(892110), // 联盟赏金主界面
    allianceBountyMatchGroup(892111), // 联盟赏金的联盟匹配
    allianceBountyMemberContribution(892112), // 本联盟的成员贡献榜
    allianceBountyThumbUp(892113), // 贡献榜的点赞
    allianceBountyShowMission(892114), // 赏金任务栏
    allianceBountyUserCrossRank(892115), // 赏金跨服个人榜
    allianceBountyShowReward(892116), // 赏金奖励展示
    allianceBountyTakeReward(892117), // 赏金奖励领取
    allianceBountyProcessMission(892118), // 对赏金任务的 接取/放弃/逾期确认/完成领奖
    allainceBountyRefreshBoard(892119), // 赏金榜的刷新
    allianceBountyPurchaseMission(892120), // 购买赏金任务次数
    allianceBountyPurchaseBounty(892121), // 直接购买赏金
    allianceBountyPurchaseAdvance(892122), // 购买解锁进阶奖励
    allianceBountyGuide(892123), // 联盟赏金的新手引导
    allianceBountyTakeAllReward(892124), // 一键领取bp奖励

    getMiniMapData(892201), //缩略图数据拉取api
    getAllianceMiniMapData(892202), //获取联盟缩略图数据拉取api    

    rewardTitanSkinPopup(892203), // 领取泰坦皮肤弹出奖励
    titanSkinQueenPopup(892204), // 赛车活动的泰坦女王皮肤弹窗
    uraniumcardPopup(892205), // 铀矿月卡弹板
    popPanelRecTimes(892206), // 装饰弹板活动 记录次数
    titanAdPopup(892207),
    packageGiftPopup(892208), // 礼包弹窗
    commPanelInfo(892209), // 弹板信息

    fighterSkinAdPopup(892210), // 战机皮肤弹板

    rewardFighterSkinPopup(892211), // 皮肤弹板领奖
    armamentDecompose(892301), // 分解军备
    armamentSkillUpgrade(892302), // 军备技能升级
    armamentMonthReward(892303), // 军备技能领取月度奖励

    openPowerImproveQuery(892401), // 开服战力冲榜查询
    openPowerImproveGetReward(892402), // 开服战力冲榜领奖
    openPowerImproveRankReward(892403), // 开服战力冲榜排行榜奖励展示

    thirdAnniversaryActivity(892500), // 三周年活动
    powerAssess(892501), // 记录下战力评价

    popCommunity(892502), // 记录社区活动弹出
    popExpireNotification(892503), // 记录过期活动弹出
    popCommunityQuery(892504), // 社区活动信息
    popCommunityReward(892505), // 社区活动领奖

    removeBadWords(89600), // badWordManager检查屏蔽字
    
    /**
     * 中宣部实名认证
     */
    nppaVoid(900001), //
    nppaError(900002), //
    nppaPi(900003), //
    nppaLog(900004), //


    /** 勇者峡谷 */
    valleyWarSync(910000), // 同步状态
    valleyWarInfo(910001), // 查询主面板数据
    valleyWarQueryReward(910002), // 查询奖励
    valleyWarQueryRank(910003), // 查询排行榜
    valleyWarSpy(910004), // 侦察
    valleyWarSetFormation(910005), // 设置防守阵容
    valleyWarBattleInfo(910006), // 联盟匹配信息
    valleyWarAttack(910007), // 进攻节点
    valleyWarBattleHistory(910008), // 战斗记录
    valleyWarSyncBattleMail(910009), // 同步战斗邮件
    valleyWarError(910010), // 错误消息
    valleyWarTicker(910011), // 跑马灯
    valleyWarOfflineMsg(910012), // 离线推送
    valleyWarEnd(910013), // 结束时客户端弹板消息
    valleyWarVoid(910014), // 服务器内部消息
    valleyWarNodeInfo(910015), // 战场节点信息
    valleyWarNodeRetreat(910016), // 撤军
    valleyWarNodeMove(910017), // 防守挪移
    valleyWarFieldInfo(910018), // 联盟战场信息
    valleyWarSetTroop(910019), // 设置出战部队
    valleyWarFormationHistory(910020), // 防守记录
    valleyWarPos(910021), // 联盟频道请求支援
    valleyWarUpdateAlliUserData(910022), // 同步数据
    valleyWarUseItem(910023), // 使用道具
    valleyGetBattleReport(910024), //
    valleyNodeBuff(910025), // 同步节点buff
    valleySpyShare(910026), // 侦察分享
    valleyAlliTroopInfo(910027), // 联盟出战数据
    valleyWarQueryItemShop(910028), // 查询道具商店
    valleyWarRefreshItemShop(910029), // 刷新道具商店
    @Deprecated
    valleyWarBuyItemShop(910030), // 购买道具
    @Deprecated
    valleyWarComposeItem(910031), // 合成道具
    valleyWarQueryInspire(910032), // 鼓舞查询
    valleyWarInspire(910033), // 鼓舞
    valleyWarQueryUserRank(910034), // 查询个人排行榜
    valleyWarQueryDonate(910035), // 查询捐献
    valleyWarDonate(910036), // 捐献
    valleyWarDonateReward(910037), // 捐献领奖
    valleyItemRetreat(910038), // 撤回道具
    valleyAllianceNodeMove(910039), // 移动联盟预设节点
    valleyWarQueryPhaseScore(910040), // 主宰点卷累积奖励查询
    valleyWarRewardPhaseScore(910041), // 主宰点卷累积奖励领取
    valleyWarQueryInspireRank(910042), // 鼓舞查询排行
    valleyWarBuyItem(910043), // 购买道具
    valleyWarQueryUserKill(910044), // 查询个人杀敌数
    valleyWarshareNodePos(910045), // 联盟频道分享节点信息
    
    decorateShow(61000), // 查看装饰界面
    decorateBuild(61001), // 建造装饰
    decorateBuildingUpgrade(61002), // 装饰建筑升级
    decorateBuildingMove(61003), // 装饰建筑移动
    decorateBuildingRecycle(61004), // 装饰建筑回收
    decorateDisassemble(61005),  // 装饰拆解
    decorateGuide(61006), // 装饰系统引导
    decorateDockUpgrade(61007), // 码头升级
    decoratePatchCompose(61008), // 装饰碎片合成
    decorateShareBuildings(61009), // 装饰分享
    decorateShareDocks(61010), // 码头分享
    decorateUnit(61011), // 套装组合
    
    updateVersionGetRewards(61500),//领取客户端更新奖励
    updateVersionActInfo(61501),//活动信息
    
    catchFishQueryInfo(61509),//查询主界面
    catchFishStart(61510),//点击开始捕鱼
    catchFishDraw(61511),//抽1次\抽10次
    catchFishCatchGetReward(61512),//捕鱼(跨服)(结果需要记到本服的成就\图鉴)
    catchFishSteal(61513),//偷鱼(跨服)(结果记录到本服的偷鱼记录中)
    catchFishQueryAchieve(61514),//查询成就(本服数据)
    catchFishAchieveReward(61515),//成就领奖
    catchFishQueryCollection(61516),//查询图鉴
    catchFishQueryLevel(61517),//查询捕鱼等级及奖励状态
    catchFishLevelReward(61518),//领取捕鱼等级奖励
    catchFishQueryRank(61519),//排行榜(跨服)
    catchFishQueryStealRank(61520),//用于偷鱼的排行榜(跨服)v
    catchFishStealRecord(61521),//偷鱼记录
    catchFishRemTips(61522),//移除图鉴红点
    catchFishSynInfo(61523),//服务器之间同步玩家分数
    catchFishRecordGuide(61524),//记录已完成的引导
    catchFishPrintRankCacheTest(61525),//打印内存中的排行榜
    catchFishChUserInfo(61526),//修改玩家活动积分

    forthAnniversaryBpOpen(61550), // fourth 4周年-打开限定BP
    forthAnniversaryBpTakeReward(61551), // fourth 4周年-领取\继续领取
    forthAnniversaryBpTask(61552), // fourth 4周年-打开犒赏任务
    forthAnniversaryReport(61553), // fourth 4周年-年报
    forthAnniversaryReportShare(61554), // fourth 4周年-分享年报

    collectHeroQuery(61555), // 打开活动首页
    collectHeroRecord(61556),// 打开副官档案
    collectHeroAction(61557),// 打开行动计划
    collectHeroReward(61558),// 领取奖励

    fighterChangeName(62000), // 飞行单位改名
    fighterActive(62001), // 飞行单位激活
    fighterAddXp(62002), // 飞行单位加经验
    fighterAdvance(62003), // 飞行单位改装
    fighterSkillUpgrade(62004), // 飞行单位技能升级
    fighterShare(62005), // 飞行单位分享
    fighterReset(62006), // 重置飞行单位
    fighterSkinLevelUp(62010), // 战机皮肤升级
    fighterSkinWear(62011), // 战机皮肤穿戴

    fifthAnniversaryBp(63000), // 五周年BP
    fifthAnniversaryBpTakeReward(63001), // 五周年BP领奖

    fifthAnniversaryGiveFlowerQuery(63100), // 五周年送花活动

    fifthAnniversaryGiveFlowerSearch(63102), // 五周年送花查找玩家
    fifthAnniversaryGiveFlowerCheerRank(63103), // 五周年送花活动查看玩家应援
    fifthAnniversaryGiveFlowerMilestoneReward(63104), // 五周年送花活动里程碑领奖

    fifthAnniversaryGiveFlowerGive(63105), // 给某人送花

    fifthAnniversaryGiveFlowerUpdateUserInfo(63106), // 送花同步玩家信息
    fifthAnniversaryGiveFlowerClearRecord(63107), // 送花清除记录红点

    fifthAnniversaryGiveFlowerMyRecord(63108), // 送花查看自己的记录
    fifthAnniversaryGiveFlowerPreSearch(63109), // 查找默认显示的联盟玩家
    fifthAnniversaryGiveFlowerItemInfo(63110), // 送花道具信息
    fifthAnniversaryGiveFlowerCharmReward(63111), // 送花魅力值领奖
    fifthAnniversaryGiveFlowerGuide(63112), // 送花活动引导记录

    surpriseBoxQuery(64100), // 惊喜宝箱查询
    surpriseBoxOpen(64101), // 惊喜宝箱开箱

    surpriseBoxTakeReward(64102), // 惊喜宝箱领奖
    surpriseBoxJumpLog(64103), // 惊喜宝箱跳转打点

    surpriseBoxNewQuery(64200), // 新的网页支付活动查询，不开宝箱
    surpriseBoxNewTakeReward(64201), // 新的网页支付活动领奖
    surpriseBoxNewJumpLog(64202), // 新的网页支付跳转打点

    groupPurchasingQuery(920001), // 团购活动查询
    groupPurchasingUpdateAlliUserData(920002), // 同步数据
    groupPurchasingQueryRank(920003),
    groupPurchasingOpenLottery(920004), // 挂彩票
    groupPurchasingGetUserTaskReward(920005),
    groupPurchasingGetLotteryReward(920006),
    groupPurchasingLotteryResult(920007), // 开奖结果
    groupPurchasingTestRefreshEntity(920008),
    groupPurchasingScoreDetails(920009),
    groupPurchasingLike(920010),
    
    removeNewTips(920020), // 移除活动道具提醒

    appsFlyerConversionData(940042), // appsFlyer客户端查询的参数
    
    // 三国大战
    tkUpdateAlliUserData(950000), // 三国争霸同步联盟数据
    tkQueryAlliRank(950001), // 查询联盟排行榜
    tkSetDefFormation(950002), // 设置防守部队 
    tkSetPrepareNode(950003), // 设置布防节点
    tkRetreatPrepareNode(950004), // 撤回布防节点
    tkMovePrepareNode(950005), // 调整布防节点
    tkMovePrepareIsland(950006), // 调整布防大节点
    tkQueryDefFormation(950007), // 查看布防信息
    tkActInfo(950008), // 查询主面板数据
    tkQueryReward(950009), // 查询奖励
    tkFieldInfo(950010), // 战场信息
    tkQueryFinalAlliRank(950011), // 查询联盟积分赛排行榜
    tkQueryHuntTreasureInfo(950012),//查询探宝活动数据
    tkOpenHuntTreasure(950013),//开启探宝
    tkHuntTreasure(950014),//执行探索
    tkHuntTreasureExchange(950015),//兑换钥匙
    tkQueryInspire(950016),//查看增幅
    tkInspire(950017), // 增幅
    tkWarBattleInfo(950018), // 联盟匹配信息
    tkTurnoNode(950019),//三国争霸翻格子
    tkBreak(950020), // 增幅破坏
    tkWarAttack(950021), // 进攻节点
    tkQueryInspireRank(950022), // 增幅排行
    tkQueryUserPersonalHonorRank(950023), // 查询个人荣耀排行榜
    tkWarSetTroop(950024),//三国争霸设置部队
    tkQueryUserKillRank(950025), // 查询个人杀敌数
    tkWarUseItem(950026), // 三国争霸使用道具
    tkFormationHistory(950027), // 布防记录
    tkItemRetreat(950028), // 三国争霸撤回道具
    tkSyncBattleMail(950029), // 三国争霸同步战斗邮件
    tkSpy(950039),
    tkQueryHuntTreasureUntakeRwds(950040),//获取未领取格子下面对应的奖励
    tkWarQueryItemShop(950041), // 查询道具商店
    tkWarRefreshItemShop(950042), // 刷新道具商店
    tkWarBuyItem(950043), // 购买道具
    tkGetBattleReport(950045), //三国争霸获取战斗录像
    tkBattleHistory(950046), // 战斗记录
    tkOpenLuckyDice(950047),//三国争霸打开幸运骰子
    tkRefreshLuckyDice(950048),//三国争霸刷新幸运骰子
    tkWarRewardPhaseScore(950049), // 主宰点卷tk累积奖励领取
    tkWarQueryPhaseScore(950050), // 主宰点卷tk累积奖励查询
    tkSelectDiceBuff(950051),//三国争霸选取幸运骰子buff
    tkRevive(950052),//三国争霸复活
    tkBaseDestroyLog(950053),//三国争霸战场记录 A岛被攻破
    tkWarPos(950054), // 联盟频道请求支援
    tkWarshareNodePos(950055),//联盟频道分享节点信息
    tkMyFieldInfo(950056), // 战场信息

 // 小游戏入口机制
    queryMiniGamePanel(940025), // 打开小游戏主面板
    fightMiniGame(940026), // 挑战小游戏关卡
    miniGameConfig(940027), // 请求配置
    rewardMiniGame(940028), // 小游戏领取奖励
    startMiniGameFight(940029),

    queryNewMiniGame(940030), // 查询新小游戏
    startNewMiniGame(940031), // 开始新小游戏

    rewardNewMiniGame(940032), // 新小游戏领奖
    passNewMiniGame(940033), // 通关新小游戏
    upgradeUnrivaledTalent(940034), // 升级天赋
    unrivaledHeroJoin(940035), // 割草副官上阵
    queryUnrivaledChallenge(940036),
    startUnrivaledChallenge(940037),
    passUnrivaledChallenge(940038),
    rewardUnrivaledChallenge(940039),
    rewardUnrivaledChallengeGroup(940040),
    unrivaledGameOperate(940041),

    refreshUnrivaledEmergencyEvent(940043), // 刷新紧急事件
    finishUnrivaledEmergencyEvent(940044), // 完成紧急事件
    queryUnrivaledEmergencyEvent(940045), // 紧急事件列表
    rewardUnrivaledEmergencyEvent(940046), // 紧急事件领奖
    startUnrivaledEmergencyEvent(940047), // 开始紧急事件

    queryUnrivaledMonthlyActivity(940050), // 割草月度活动主面板
    marshalUnrivaledMonthlyActivity(940051), // 割草月度活动编组
    enhanceUnrivaledMonthlyActivity(940052), // 割草月度活动强化
    rewardAccumulateUnrivaledMonthlyActivity(940053), // 割草月度活动累计领奖
    startUnrivaledMonthlyActivity(940054), // 割草月度活动开始
    endUnrivaledMonthlyActivity(940055), // 割草月度活动结束
    updateUnrivaledMonthlyCrossData(940056), // 割草月度活动更新跨服数据
    unrivaledMonthlyCrossRankBoard(940057), // 割草月度活动排行榜
    buyUnrivaledMonthlyActivity(940058), // 月度割草活动购买
    shareUnrivaledMonthlyActivity(940059), // 月度割草活动分享

    finishUnrivaledMonthlyTutorial(940060), // 完成新手引导

    queryActCollection(730100),//新手活动集合-查看主面板
    takeActCollectionRwd(730101),//新手活动集合-领取合集活动奖励

    acQueryConnectPanel(730102),//连线-查看主面板
    acTakeConnectTaskRwd(730103),//连线-领取任务奖励
    acTakeConnectStarRwd(730104),//连线-领取星星数奖励

    acQueryCumuLoginPanel(730105),//累登-主面板
    acTakeCumuLoginRwd(730106),//付费累登-领奖
    /**
     * 删除IOS账户, 新增删除google账户逻辑
     */
    gsDestroyIos(940201), // 删除IOS账户(客户端->游戏服)
    ssoDestroyIos(940202), // 删除IOS账户(游戏服->单点)
    ssoInviteByUser(940203), // 邀请别人

    buildActivityQuery(920011), // 盖楼活动查询接口
    buildActivityBuild(920012), // 盖楼活动，盖楼操作
    buildActivityExchange(920013), // 盖楼活动-兑换商店操作
    buildActivityQueryRank(920014), // 盖楼活动-查询排行榜
    buildActivityUpdateUserInfo(920015),
    buildActivityTaskReward(920016),
    buildActivityTaskPageReward(920017),
    buildActivityShopShow(920018),
    buildActivityGetStageReward(920019),
    monopolyQuery(920100), // 大富翁查询
    monopolyRoll(920101), // 大富翁掷骰子
    monopolyTaskOP(920102), // 任务操作
    monopolyGetStageReward(920103),// 领取阶段奖励
    monopolyMultiRoll(920104),

    /**
     * Royal War
     */
    rwVoid(960001),
    rwError(960002),
    rwQueryInfo(960003),
    rwSyncWar(960004),
    rwUpdateUserData(960005), // 同步玩家士兵数据
    rwJoin(960006), // 加入战斗
    rwEnterWildMap(960007), // 进入地图
    rwHealHospital(960008),
    rwSpeedUpHospital(960009),
    rwSyncCityNode(960010),
    rwSyncBattleField(960011),
    rwItemBuy(960012), // 从商店背包购买道具，不直接使用
    rwHospitalHarvest(960013), // 异常情况医院未正常治疗时调用
    rwQueryRank(960014), // 活动查询排行榜
    rwQueryRankInMap(960015), // 吃鸡地图中查询排行榜
    rwEnd(960016),
    rwJoinReward(960017),
    rwDebugAddScore(960018), // 添加积分测试接口
    rwStartMarch(960021), // 行军
    rwAddWallHp(960022), // 增加城墙血量
    rwSyncTroop(960023), // 同步troop
    rwSyncMapData(960024), //同步大地图
    rwUnSyncMapData(960025), //切离大地图
    rwSyncCitySkin(960026), // 同步吃鸡地图皮肤数据
    rwQueryPhaseScore(960027), // 吃鸡点卷累积奖励查询
    rwRewardPhaseScore(960028), // 吃鸡点卷累积奖励领取
    rwQueryRule(960029), // 查询积分规则
    rwLeave(960030), // 离开战场
    rwQueryReward(960031), // 查询奖励配置
    rwExit(930032), // 退出观战
    rwInspire(930033), // 个人属性强化
    rwQueryInspire(930034), // 个人属性强化查询
    rwSyncBattleMail(930035), // 同步战斗邮件
    rwSyncReturnItem(930036), // 返还道具
    rwUseItem(930037), // 吃鸡使用新道具 用单独的协议
    rwAirdropBuy(930038), // 购买空投
    rwSyncAlliBattle(930039), // 同步联盟战争数据
    rwItemEffect(930040), //吃鸡特效 核弹黑客攻击 核弹砸下的特效 白光等
    rwMapSuperUser(930041), // 吃鸡地图超级权限
    rwSyncMapThumbnail(930042), // 吃鸡地图 缩略图 小地图
    // 紧急特训活动
    etActivityQueryInfo(930100), // 查询总活动信息
    etActivityDrawChapterReward(930101), // 领取章节奖励
    etActivityQueryTaskInfo(930102), // 查询任务列表
    etActivityRefreshTask(930103), // 刷新任务
    etActivityBuyTask(930104), // 购买任务次数
    etActivityAcceptTask(930105), // 接受任务
    etActivityGiveUpTask(930106), // 放弃任务
    etActivityDrawTaskReward(930107), // 领取任务奖励
    etEnterMap(930108), // 进入地图
    etChallengeNode(930109),
    etShopBuyItem(930110),
    etUseItem(930111), // 使用道具
    etCureSoldier(930112), // 治疗
    etCureSpeedUp(930113), // 治疗加速
    etQueryBattleReport(930115), // 查看战报
    etChoosePreference(930116), // 选择成长偏好
    // 铀矿许愿卡
    uwCardQueryInfo(930120),
    uwCardQueryTask(930121),
    uwCardMakeWish(930122),
    uwCardClearTips(930123),
    uwCardShare(930124),
    // 副官转盘
    heroLotteryInfo(930130),
    heroLotteryDrawReward(930131),
    heroLotteryTurnTable(930132),
    // 地格争夺战 跑马圈地 survival_war
    swQueryBattleFieldInfo(930139), // 查询战场内活动信息
    swQueryInfo(930140),
    swChooseTime(930141),//地格争夺 设置参赛时间
    swSyncMapData(930142),
    swUnsyncMapData(930143),
    swJoin(930144),//参加地格争夺活动
    swUpdateUserData(930145), // 地格争夺同步玩家士兵数据
    chatInSurvivalWar(930146), //地格争夺战聊天
    chatInSurvivalWarCommand(930147), //地格争夺战聊天指挥
    swStartMarch(930148), // 地格争夺行军
    swSyncBattleMail(930149), // 地格争夺同步战斗邮件
    swSpy(930150), // 地格争夺侦察
    swTicker(930151),
    swAirdropBuy(930152), // 地格购买空投
    swItemBuy(930153), // 购买商店道具 
    swQueryInspire(930154), // 地格争夺鼓舞查询
    swInspire(930155), // 地格争夺鼓舞
    swUseItem(930156), // 地格争夺使用道具
    swSyncReturnItem(930157), // 返还道具
    swReplay(930158), // 回放
    swReplayShare(930159), // 回放分享
    swHealHospital(930160),//地格医院治疗
    swHospitalHarvest(930161),//地格医院收取
    swSpeedUpHospital(930162),//地格争夺医院加速
    swQueryStageReward(930163),//地格查询阶段奖励
    swRewardStage(930164),//地格领取阶段任务奖励
    swSmallMap(930165),
    swQueryPayScore(930166), // 查询充值累计宝箱
    swPayScoreReward(930167), // 领取支付积分奖励
    swEnterWildMap(930168),//进入地格大地图
    syncTerriScore(930169), // 同步领地积分(排行榜)
    swQueryAlliRank(930170),
    swQueryUserRank(930171),
    swLeave(930172),
    swGetDefenceInfo(930173), // 节点驻防信息
    swEnd(930174), // 地格结束时客户端弹板消息
    swSync(930175), 
    swShareNodePos(930176), // 联盟频道分享地格节点信息
    swVoid(930178),
    swSyncBattleField(930179), // 客户端定时同步战场主界面的信息
    swSyncAllianceInBattle(930180),
    swUseItemSyncChat(930181),//别人使用据点弱化道具时候给对方盟发送联盟聊天数据
    swGetAllianceRecord(930182), // 联盟赛季记录
    swGetAllianceRecordRank(930183), // 联盟赛季记录排行榜
    swSyncCommand(930184),//同步地格指挥消息
    swSyncTroop(930185), // 同步troop
    // AOZ 1.3.885 Gameplay Landing: MonthPay (930241-930243) & TitanPlan (730210-730213)
    monthPayPanel(930241),
    monthPaySign(930242),
    monthPayFreeChest(930243),
    queryTitanPlan(730210),
    selectTitanPlan(730211),
    takeTitanPlanReward(730212),
    takeTitanPlanOneTimeReward(730213),
    // AOZ 1.3.885 Batch 2: SevenDayPlan (971700-971703), ArmsRace (971020-971023), RisingSunStore (930340-930342), Cosmetic (60044-60047)
    querySevenDayPlan(971700),
    sevenDayPlanReward(971701),
    sevenDayPlanChallengeMarch(971702),
    sevenDayPlanChallengeView(971703),
    armsRaceInfo(971020),
    armsRaceScoreRewards(971021),
    armsRaceBadgeBox(971022),
    armsRaceDailyStage(971023),
    groceryShopQueryInfo(930340),
    groceryShopTakeReward(930341),
    groceryShopRecordChange(930342),
    cosmeticInfo(60044),
    cosmeticClaimReward(60045),
    cosmeticSwitchVisible(60046),
    cosmeticWearProfileBg(60047),
    // AOZ 1.3.885 Stage 1 (Batch 3 P0): SignInBP (830030-31), BlindBox (971221-27), RecallUsers (971001-03), GiveFlower (63101), AllianceCumRecharge (971600-03)
    queryNewServerSign(830030),
    claimNewServerSign(830031),
    blindBoxQueryInfo(971221),
    blindBoxSetColor(971222),
    blindBoxFillGrid(971223),
    blindBoxMilestoneReward(971224),
    blindBoxCrossRank(971225),
    blindBoxUpdateCrossScore(971226),
    blindBoxOpenRewardBox(971227),
    returnUserAccept(971001),
    returnUserQueryInfo(971002),
    returnUserSignReward(971003),
    fifthAnniversaryGiveFlowerMileStone(63101),
    queryAllianceCumulativeRecharge(971600),
    claimAllianceCumulativeRechargeReward(971601),
    queryAllianceCumulativeRechargeRank(971602),
    allianceCumulativeRechargeRankThumb(971603),
    // AOZ 1.3.885 Stage 2 (Batch 3 P1): Collection (971201-09), WarplaneWingman (62012-13), HeroBonds (970700-01), AdjutantLotteryRank (930133), MagicWorkshop (971350-58)
    recruitCollection(971201),
    starUpCollection(971202),
    selectCollectionWish(971203),
    rewardCollectionWish(971204),
    selectCollectionSkin(971205),
    setCollectionSkinInBattle(971206),
    shareCollection(971207),
    limitRecruitCollection(971208),
    limitRecruitInfo(971209),
    fighterEquipUpgrade(62012),
    fighterEquipSkillUpgrade(62013),
    collectStarHeroPanel(970700),
    collectStarHeroTakeReward(970701),
    heroLotteryRank(930133),
    mergeGamePanel(971350),
    mergeGameBp(971351),
    mergeGameScoreReward(971352),
    mergeGameItemReward(971353),
    mergeGameOp(971354),
    mergeGameUseStaminaItem(971355),
    mergeGameRefreshStamina(971356),
    mergeGameAdjustStaminaCost(971357),
    mergeGameSkipGuide(971358),
    // AOZ 1.3.885 Stage 3 (Batch 3 P2): ActSheep (970100-03, 970105-08, 971009-10), Pinball (970610-19), DigOres/DT (970001-07, 930200-04, 930210), TLOUS/GLevel (940070-73, 940080-84, 940090-93)
    threeTilesPanel(970100),
    threeTilesStartLevel(970101),
    threeTilesOperate(970102),
    threeTilesUseItem(970103),
    threeTilesTakeQuestReward(970105),
    threeTilesTakeStageReward(970106),
    threeTilesShare(970107),
    threeTilesBuyPower(970108),
    threeTilesGuide(971009),
    threeTilesExit(971010),
    pinballPanel(970610),
    pinballRank(970611),
    pinballDraw(970612),
    pinballBp(970613),
    pinballScoreReward(970614),
    pinballBuyItem(970615),
    pinballClearShopTip(970616),
    pinballTutorialRewards(970617),
    commExchangePanel(970618),
    commExchangeBuy(970619),
    digMasterPanel(970001),
    digMasterRank(970002),
    digMasterClick(970003),
    digMasterBp(970004),
    digMasterScoreReward(970005),
    digMasterDepthReward(970006),
    digMasterRecordGuide(970007),
    dtQueryInfo(930200),
    dtDigging(930201),
    dtQueryUserRank(930202),
    dtStageReward(930203),
    dtTaskReward(930204),
    dtShare(930210),
    queryTLOUS(940070),
    startTLOUS(940071),
    passTLOUS(940072),
    rewardTLOUS(940073),
    queryTLOUSChallenge(940080),
    startTLOUSChallenge(940081),
    passTLOUSChallenge(940082),
    rewardTLOUSChallenge(940083),
    rewardTLOUSChallengeGroup(940084),
    queryGLevel(940090),
    startGLevel(940091),
    passGLevel(940092),
    rewardGLevel(940093),
    timeLimitTaskOperate(810100),
    queryFirstPurchasePanel(730200),
    takeFirstPurchaseRwd(730201),
    // AOZ 1.3.885 Phase 2 Worker 3: ForeverGuardian/ForeverCastle/ForeverCitySkill & ZombiePetPotential
    levelUpCityGuard(60030),
    shadeCityGuard(60031),
    wearCityGuard(60032),
    recordCityGuardGuide(60033),
    shareCityGuard(60034),
    cityBuffLevelUp(60040),
    shareCitySkin(60041),
    citySkinSwitch(60042),
    zombiePetPotentialLevelUp(870020),
    foreverCitySkillClaim(971235),
    foreverCitySkillQueryInfo(971236),
    foreverCitySkillUse(971237),
    // AOZ 1.3.885 Phase 3 Batch 4 Quick Activities (3090/3091/3092) & Shops (3072/1059)
    musicFestivalPartyQueryInfo(971230),
    musicFestivalPartyOpen(971231),
    musicFestivalPartyReward(971232),
    shareMusicFestivalParty(971233),
    musicFestivalGetPartyList(971234),
    rhythmQueryInfo(971300),
    rhythmStartGame(971301),
    rhythmFinishGame(971302),
    rhythmTask(971303),
    rhythmRank(971304),
    rhythmAutoGame(971305),
    redEnvelopeQueryInfo(971320),
    redEnvelopeSetPackage(971321),
    redEnvelopeMilestoneReward(971322),
    mysteryShopQueryInfo(930330),
    mysteryShopBuy(930331),
    mysteryShopQueryStageReward(930332),
    mysteryShopStageReward(930333),
    queryNewServerRecharge(830011),
    claimNewServerRecharge(830012),
    // AOZ 1.3.885 Phase 4 Batch 5 GameplayA: ShootTarget (3098), LockBox (3079), FightBossActivity (3069)
    drawLuckyPanel(930300),
    drawLuckyPreview(930301),
    drawLuckyUseItem(930302),
    drawLuckySetting(930303),
    drawLuckyLoopReward(930304),
    drawLuckyClaimReward(930305),
    drawLuckyRank(930307),
    drawLuckyPreviewSetting(930308),
    drawLuckyRankReward(930309),
    lockBoxPanel(970620),
    lockBoxRank(970621),
    lockBoxTakeReward(970622),
    lockBoxOpenBox(970623),
    lockBoxRankReward(970624),
    lockBoxGuide(970625),
    atkBossQueryInfo(930220),
    atkBossAttack(930221),
    atkBossTakeEverydayReward(930222),
    atkBossQueryRank(930223),
    atkBossQueryAirdropLog(930224),
    atkBossQueryRewardLog(930225),
    atkBossPaymentGift(930226),
    atkBossQueryGift(90228),
    atkBossOneKey(90229),
    // AOZ 1.3.885 Phase 4 Batch 5 GameplayB: HurrOp (3083), HurrOpLottery (3084), NumberFormation (3107), TDArena (3105)
    stormActionInfo(971100),
    stormActionUserTask(971101),
    stormActionBp(971102),
    stormActionAward(971103),
    stormActionInfoReward(971104),
    stormActionUserReward(971105),
    stormActionBpReward(971106),
    stormActionAwardReward(971107),
    stormActionDayRank(971108),
    stormActionDonateRank(971109),
    stormActionShare(971110),
    stormActionThumb(971111),
    stormActionRankReward(971112),
    stormActionLotteryInfo(971130),
    stormActionLotteryDraw(971131),
    stormActionLotteryRewardLog(971132),
    stormActionLotteryTakeDayReward(971133),
    bingoDraw(970009),
    bingoNextRound(970010),
    bingoReward(970011),
    bingoRank(970012),
    bingoRecord(970013),
    bingoPersonalRecord(970014),
    bingoAuto(970015),
    bingoMaybeNumbers(970016),
    bingoRewardConf(970017),
    bingoTutorialRewards(970018),
    bingoActivateUpgradeCard(970019),
    doubleBpReward(970021),
    exchangeShopBuy(970023),
    takeLatticeRewards(970025),
    combinedActPanel(970026),
    towerDefenceArenaQueryUserData(830416),
    towerDefenceArenaStartWave(830417),
    towerDefenceArenaWaveFinished(830418),
    towerDefenceArenaRevive(830419),
    towerDefenceArenaQueryBp(830420),
    towerDefenceArenaBpReward(830421),
    towerDefenceArenaQueryTask(830422),
    towerDefenceArenaTaskReward(830423),
    towerDefenceArenaQueryOrdnanceShop(830424),
    towerDefenceArenaRefreshOrdnanceShop(830425),
    towerDefenceArenaBuyOrdnanceShop(830426),
    towerDefenceArenaBuyChallenge(830427),
    towerDefenceArenaQueryRank(830428),
    towerDefenceArenaFrameUpload(830429),
    towerDefenceArenaOpUpload(830430),
    towerDefenceArenaQueryPredictRank(830431),
    // AOZ 1.3.885 Phase 5 Wave 5.1: 3085 AllianceDuel (10) & 3071 CarnivalAncientWar (19)
    allianceDuelInfo(971150),
    queryAllianceDuelRank(971151),
    rewardAllianceDuelBox(971152),
    adWarCrossJoin(971153),
    adWarCrossLeave(971155),
    adWarHospitalHarvest(971159),
    adWarHospitalHeal(971160),
    adWarHospitalSpeedup(971161),
    allianceDuelWeekReward(971162),
    updateMilestone(971163),
    awJoin(500002),
    awLeave(500003),
    awQuery(500004),
    awQueryTask(500006),
    awRewardTask(500007),
    awQueryReward(500008),
    awQueryBattleScore(500009),
    awQueryHistory(500010),
    awRankBoard(500011),
    awUpdateUserData(500012),
    awEnterWildMap(500013),
    awStartMarch(500014),
    awHealHospital(500016),
    awSpeedUpHospital(500017),
    awAddWallHp(500019),
    awEnd(500023),
    awTotalRankBoard(500028),
    awQueryUserRank(500033),
    awSyncBattleField(500034),
    // AOZ 1.3.885 Phase 5 Wave 5.2: 3077 SoloFight/LordWar (17) & 3095 AllianceChampion/LeagueWar (23)
    lordWarPanel(970500),
    lordWarRank(970501),
    lordWarBp(970502),
    lordWarLevelReward(970503),
    lordWarTroopSetting(970505),
    lordWarPve(970506),
    lordWarTroopDetail(970507),
    lordWarBet(970508),
    lordWarBattleReport(970509),
    lordWarBattleMailPvp(970510),
    lordWarYesterdayReport(970511),
    lordWarPveBattleHistory(970512),
    lordWarTroopCure(970513),
    lordWarSignUp(970514),
    lordWarLevelPanel(970516),
    lordWarBuyItem(970518),
    lordWarTechChangeTip(970519),
    leagueWarPanel(971500),
    leagueWarRank(971501),
    leagueWarAdjust(971502),
    leagueWarLaneSwap(971503),
    leagueWarLineup(971504),
    leagueWarYesterdayReport(971505),
    leagueWarItem(971506),
    leagueWarTroopSetting(971507),
    leagueWarTroopDetail(971508),
    leagueWarBet(971509),
    leagueWarBattleReport(971510),
    leagueWarBattleMail(971511),
    leagueWarBattleReplay(971512),
    leagueWarKillReward(971513),
    leagueWarBp(971515),
    leagueWarBuyItem(971517),
    leagueWarRechargePanel(971518),
    leagueWarRechargeReward(971519),
    leagueWarUpdateAlliBuffPoint(971520),
    leagueWarLineupUpdate(971521),
    leagueWarRechargeRank(971522),
    leagueWarSoldierBuffPanel(971523),
    leagueWarSoldierBuffUpgrade(971524),
    leagueWarCallAlly(971525),
    // AOZ 1.3.885 Phase 5 Wave 5.3: 3075 CampaignFight (41), 3094 MatchWar (61), 3087 WorldDuel (15)
    cWQueryInfo(930440),
    cWChooseTime(930441),
    cWSyncMapData(930442),
    cWJoin(930444),
    cWUpdateUserData(930445),
    chatInCampWarCommand(930447),
    cWMoveTroop(930448),
    cWSpy(930450),
    cWItemBuy(930453),
    cWQueryInspire(930454),
    cWInspire(930455),
    cWUseItem(930456),
    cWReplayShare(930459),
    cWHealHospital(930460),
    cWHospitalHarvest(930461),
    cWSpeedUpHospital(930462),
    cWQueryStage(930463),
    cWRewardStage(930464),
    cWQueryPayScore(930466),
    cWPayScoreReward(930467),
    cWSetTroop(930468),
    cWSyncTerriScore(930469),
    cWQueryAlliRank(930470),
    cWQueryUserRank(930471),
    cWLeave(930472),
    cWGetDefenceInfo(930473),
    cWEnd(930474),
    cWShareNodePos(930476),
    cWSyncBattleField(930479),
    cWGetAllianceRecord(930482),
    cWGetAllianceRecordRank(930483),
    cWQueryUserBp(930487),
    cWUserBpReward(930488),
    cWUserBpBuyScore(930489),
    cWQueryGroupRank(930490),
    cWClearTip(930492),
    cWGetCampRecord(930493),
    cWEnter(930494),
    cWBackHome(930495),
    cWSetTroopItem(930496),
    cWQuit(930498),
    mWSyncMapData(930500),
    mWJoin(930501),
    mWMoveTroop(930502),
    mWSpy(930503),
    mWUseItem(930505),
    mWHealHospital(930507),
    mWHospitalHarvest(930508),
    mWSpeedUpHospital(930509),
    mWQueryUserStarRank(930510),
    mWQueryUserRank(930511),
    mWRewardStage(930512),
    mWLeave(930513),
    mWEnter(930514),
    mWGetDefenceInfo(930515),
    mWSyncBattleField(930516),
    mWSyncBattleTechs(930517),
    mWSetTroop(930518),
    mWQuit(930519),
    mWBackHome(930520),
    mWPvpEnterQueue(930521),
    mWPvpLeaveQueue(930522),
    mWPvpQueryStatus(930523),
    mWPvpCreateTeam(930524),
    mWPvpDisbandTeam(930525),
    mWPvpInviteMember(930526),
    mWPvpKickMember(930527),
    mWPvpLeaveTeam(930528),
    mWPvpCancelMatch(930530),
    mWPvpSearchPlayers(930531),
    mWQueryInfo(930533),
    mWQueryBp(930534),
    mWBpReward(930535),
    mWQueryShop(930538),
    mWItemBuy(930539),
    mWQueryPaymentMilestone(930540),
    mWPaymentMilestoneReward(930541),
    mWPulseTurretAttack(930542),
    mWQuerySeasonReward(930543),
    mWSeasonReward(930544),
    mWPvpAcceptInvite(930545),
    mWPvpRejectInvite(930546),
    mWPvpQueryInviteHistory(930547),
    mWQueryTask(930548),
    mWTaskReward(930549),
    mWUpdateUserData(930550),
    mWPreSetTroop(930551),
    mWBuyBpScore(930552),
    mWPvpMatchSuccess(930553),
    mWQueryPvpRecords(930554),
    mWQueryPvpRank(930555),
    mWEnd(930556),
    mWPvpPreSearchPlayers(930557),
    mWSyncTerriScore(930559),
    mWBattleChannelChat(930561),
    mWChat(930562),
    mWChatPush(930564),
    mWTranslateChat(930565),
    mWCancelAutoMarch(930566),
    mWAutoMarchSync(930567),
    mWEmoji(930569),
    mWEmojiPush(930570),
    dWPanel(971180),
    dWRank(971181),
    dWBp(971182),
    dWBuffOperate(971183),
    dWTroopSetting(971184),
    dWPve(971185),
    dWTroopDetail(971186),
    dWYesterdayReport(971187),
    dWBattleReport(971188),
    dWStatusReward(971189),
    dWAccumulateReward(971190),
    duelWarBattleReport(971192),
    duelWarBattleMailPvp(971193),
    duelWarFinishGuide(971194),
    duelWarBattleMailPve(971195),
    // AOZ 1.3.885 Batch A+B Missing RPCs
    multipleConsumeBpPanel(89621),
    mWInspire(930504),
    // AOZ 1.3.885 Phase 2: Social 2.0 / FreeShield / WeekCardFree / AutoRally / Contribute / FishingStar / ForceMail
    useFreeShield(10055),
    queryUserFreeShield(10056),
    syncForceMail(10090),
    getWeekCardFreeReward(10091),
    autoJoinRallyOperate(20046),
    autoJoinRallyInfo(20047),
    getAllianceContributes(30073),
    getAllianceContributeUsers(30074),
    getAllianceContributeTypeCounts(30075),
    confirmDeleteMails(50006),
    catchFishStarAchReward(61527),
    catchFishStarReward(61528),
    setParamount(91023),
    allianceBountyPopPanel(892125),
    querySkillItemLog(900005),
    valleyUserBattleItem(910046),
    giftPackMilestoneRewards(971420),
    // AOZ 1.3.885 Phase 3: ExpeditionTrials (971401-971414), Activity_Unity/MultipleConsume (89610-89640, 730214), AnnalsReward (61560), LabaTimes (80032-80033)
    forthAnniversaryAnnalsTakeReward(61560),
    queryLabaTimesRewardView(80032),
    getLabaTimesReward(80033),
    multipleConsumeActivity(89610),
    multipleConsumeMainPanel(89620),
    multipleConsumeBpUseItem(89622),
    multipleConsumeBpTakeReward(89623),
    multipleConsumeBpRank(89624),
    multipleConsumeBpUpdateCrossData(89625),
    multipleConsumeDropPanel(89630),
    multipleConsumeAccumulate(89640),
    takePopPanelSuitReward(730214),
    eTrialsQueryRegions(971401),
    eTrialsQueryRegionLevels(971402),
    eTrialsRegionMilestoneReward(971403),
    eTrialsQueryRank(971404),
    eTrialsQueryBattleReportList(971405),
    eTrialsQueryBattleReport(971406),
    eTrialsSetTroops(971407),
    eTrialsFight(971408),
    eTrialsQuickFight(971409),
    eTrialsQueryShop(971410),
    eTrialsShopBuy(971411),
    eTrialsQueryTroops(971412),
    eTrialsQueryBattleData(971413),
    eTrialsQueryRankTop1(971414),
    // AOZ 1.3.885 Phase 4: Remaining non-SDK / non-Phase5 RPCs (15 actions — 0 missing left)
    collectHeroPackageReward(61559),
    worldBossMilestoneReward(71033),
    gvgRankInfo(72306),
    syncDungeonExplorerLayerData(73033),
    useParamountSkill(91024),
    confirmAgeVerify(100067),
    queryCommonActivityPocketPanel(730202),
    queryHotActivityPocketPanel(730203),
    awQueryRule(800026),
    rewardDiligenceOneKey(840009),
    decorateChrisTreeItemLog(860251),
    thirdAnniversaryShowAnimation(892506),
    groupPurchasingIndividualPopup(920021),
    adWarCrossJoinInternal(971154),
    powerReminderTime(972001),
    // AOZ 1.3.885 Phase 5: Final 2 non-excluded client RPCs (100.0% non-excluded coverage)
    directFinishStageTask(810042),
    removeMoveFigureNew(810065),
    // AOZ 1.3.885 SuperHuman (C3 aligned: 940001~940006)
    superHumanChangeName(940001),
    superHumanActive(940002),
    superHumanAddXp(940003),
    superHumanAdvance(940004),
    superHumanSkillUpgrade(940005),
    superHumanShare(940006),
    ;
    private final int id;

    static {
        IdEnum.check(RPCAction.class);
    }

    RPCAction(int id) {
        this.id = id;
    }

    @Override
    public int id() {
        return id;
    }

    public static RPCAction get(int id) {
        return IdEnum.get(RPCAction.class, id);
    }

    public static RPCAction tryGet(int id) {
        return (RPCAction) IdEnum.tryGet(RPCAction.class, id);
    }
}
