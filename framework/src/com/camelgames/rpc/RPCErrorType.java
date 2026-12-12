package com.camelgames.rpc;

import com.camelgames.GameEnum;
import com.camelgames.IdEnum;

/**
 * [0,100], [1000, +]中用于下发给客户端 [100,1000)内的下发给客户端时映射为ErrorUnknown
 * 
 * @author camelgames
 * 
 */
public enum RPCErrorType implements GameEnum {
    // 内部错误 < 0
    ErrorHttpConnectionError(-15), //
    ErrorHttpDataParseError(-16), //
    ErrorHttpReturnError(-17), //
    ErrorNoSuchMethod(-18), //

    Success(0),

    ErrorLoginFailed(4), // 登陆出错
    ErrorConfigUpdate(11), // 配置更新
    ErrorDownloadResource(15), // 退出重新载资源
    ErrorNeedLogin(16), // 退出重新连单点
    ErrorCreateUserTimeLimit(17), // 创建新用户失败，一 小时后重新操作

    ErrorCloseServer(214), // tcp能连上，但服务器正在重启或者维护
    ErrorInvalidServer(215), // 特殊状态，临时用于泰奇封测
    ErrorInvokeError(202), // 服务器内部错误
    ErrorTokenInvalid(210), // token 无效,账号在别处登录
    ErrorMustUpgrade(203), // 強製更新
    ErrorBanUser(204), // 屏蔽用户
    ErrorDropRequest(205),
    // 业务逻辑错误 id >= 1000，
    ErrorPayNum(1000), ErrorNoMoreSource(1001), ErrorDataError(1002), // 服务器数据错误，一般处理数据不同步时使用
    ErrorUserNotExist(1003), // 用户不存在
    ErrorChannelUserIsBind(1004), // 用户已绑定
    ErrorChannelUserNotBind(1005), // 账号未绑定
    ErrorTooManyChannelBind(1006), // 同一个服一个channel user绑定太多账号
    ErrorTooManyChannelBindInTargetServer(1007), // 迁服目标服务器一个channel user绑定太多账号
    ErrorOldUserToTransfer(1008), // 建号若干天后不能迁服
    //ErrorOverloadToTransfer(1009), // 超载不能迁服

    ErrorCNBindingPhone(1010), // CN用户在国际服不能绑定手机号

    ErrorChannelPhoneBindError(1011), // 手机绑定验证出错
    ErrorBindNoValidDevice(1012), // 没有合法的设备,需要重新输入验证码
    ErrorChannelPhoneWrongCode(1013), // 验证码错误
    ErrorChannelPhoneCodeNum(1014), // 今日发送验证码次数已达上限（每天最多5次）
    ErrorInvalidUserToken(1015), // 用户没有有效的apple signin登录信息
    
    ErrorIdCardNumberErr(1021), // 身份证号码错误
    ErrorIdCardInUsed(1022), // 身份证号码已被使用
    ErrorIdCardNameNotMatch(1023), // 身份证号码名称不匹配
    ErrorIdCardAgeError(1024), // 身份证号码年龄未满18周岁
    ErrorIdCardDailyLimit(1025), // 每日绑定次数超过上限
    
    ErrorNoMoreStamina(1026),//体力不足
    ErrorLimitedAttack(1027),//战力不足不能攻击类似建筑/旗子
    ErrorLimitedCityLvAttack(1028),//主城等级不足不能攻击联盟建筑/旗子
    
    ErrorVNBanshuName(1030), // 用户名输入错误
    ErrorVNBanshuPassword(1031), // 密码输入错误
    ErrorVNBanshuLogin(1032), // 用户名密码错误
    ErrorVNBanshuDuplicateName(1033), // 用户名重复
    ErrorVNBanshuDuplicateCreate(1034), // 重复注册
    ErrorVNBanshuEmptyAuthKey(1035),
    
    ErrorWelfareUserDeviceChange(1040), // 福利账号登录设备改变
    ErrorTrustDevice1(1041),
    
    ErrorMailDoesNotExists(1100), // 邮件不存在
    ErrorMailNoReward(1101), // 邮件没有奖励
    ErrorMailHasBeenReward(1102), // 邮件奖励已被领取
    ErrorDeleteOthersMail(1103), // 删除其他玩家的邮件

    ErrorMapNodeOverlap(1200), // 地图节点重叠
    ErrorExistTroopInSuperFarm(1201), // 只能有一支部队采集超采点
    ErrorMarchToEnemySuperFarm(1202), // 不能去敌方己占领的超采点采集
    ErrorNotEmptyNormalFarm(1203), // 普通采集点己被占领
    ErrorSuperNodeIsRecovering(1204), // 超采点正在恢复cd中
    ErrorSuperFarmIsFull(1205), // 超采点采集人数满了
    ErrorNotFarmNode(1206), // 不能在非採集點上採集
    ErrorCanNotFoundNode(1207), // 自动找点失败
    ErrorSuperFarmNotInAllianceTerritory(1208), // 超采点不在联盟领土
    ErrorExistMarchingTroopToNormalFarm(1209), // 同一个玩家只能有一支部队向普通采集点行军
    ErrorReinforceSoldierLimit(1210), // 驻防上限到了
    ErrorTroopSoliderLimit(1211), // 队伍最大出征上限
    ErrorRegionNotOpen(1212), //世界区域还没有开放
    ErrorAllianceMove(1213), //联盟迁城失败
    ErrorUnlockHighEnergeOreTroopCount(1214), //解锁高能矿的部队同时只有一只
    ErrorFarmHighEnergeOreTroopCount(1215), //采集高能矿的部队同时只有一只
    ErrorTotalSoldierLimit(1216), // 部队总单位（包含伤兵）已达上限$0

    ErrorAllianceMaxNum(1300), //
    ErrorAllianceJoinFailed(1301), //

    ErrorSetNameAlreadyExists(1302), // 名称已经存在
    ErrorAllianceNameInValid(1303), // 联盟名判断条件不正确
    ErrorAllianceNameExists(1304), // 联盟名已存在
    ErrorAllianceShortNameInvalid(1305), // 联盟缩写判断条件不正确
    ErrorAllianceShortNameExists(1306), // 联盟缩写已存在
    ErrorShieldOpen(1307), // 开启了和平守护
    ErrorAllianceCityNotExisted(1308), // 建联盟建筑时，需要有联盟主殿,提示"请先建造联盟主殿"
    ErrorAllianceItemSellOut(1309), // 联盟商店物品已经被购买完
    ErrorBattleReportMailExpired(1311), // 战报已过期，无法分享
    ErrorAllianceMemberInBattle(1312), // 联盟成员正在战斗
    ErrorUserAlreadyHasAlliance(1313), // 玩家已经加入其它联盟
    ErrorAllianceTaxRateToHigh(1314), // 联盟税收太高
    ErrorCityLevelNotEnoughToFarmIronMine(1315), // 玩家城主府等级不足,不能去采集铁矿厂
    ErrorCityLevelNotEnoughToFarmStoneMine(1316), // 玩家城主府等级不足,不能去采集石料厂
    ErrorSetNameInvalidChar(1317), // 非法字符
    ErrorAllianceFlagCount(1318), // 联盟旗帜到达上限
    ErrorAlliancePortalTowerNotExist(1319), // 传送门A没有创建
    ErrorAllianceBossNotMyAlliance(1320), // 不是本联盟的boss
    ErrorAllianceBossFlagInBattle(1321), // 当前联盟旗帜正处于战争状态
    ErrorAllianceBossExpired(1322), // 联盟boss战过期
    ErrorAllianceBoss(1324), // 正处于联盟boss战
    ErrorAllianceBossFlagTooLittile(1325), // 没有足够的联盟旗帜
    ErrorAllianceBossUserAttack(1326), // 已经有部队在攻击boss了
    ErrorAllianceBossAnotherAlliance(1327), // 周你已参加过联盟守卫战了， 不能重复参加
    ErrorAllianceJoinTimelimited(1328), // 任命联盟官员，入盟时间<4小时
    ErrorAllianceBuildingIsBurning(1329), //联盟建筑正在燃烧
    ErrorAllianceDailyBossTarget(1330), //挑战联盟日常boss目标错误
    ErrorNoWorldBossActivity(1331), //当前世界boss不存在 - 客户端对应描述：无法使用，只能在活动期间使用
    ErrorAllianceBossNotAllow(1332), //领地守卫战无法开启
    ErrorAlliancePermission(1333), //联盟成员权限不足    
    ErrorAllianceHonourBuildingErrorGid(1334), // 获取错误的荣誉建筑gid
    ErrorAllianceHonourBuildingExist(1335), // 荣誉建筑已存在
    ErrorAllianceBuildingCD(1336), //联盟建筑重建CD
    ErrorCanNotGoToOtherWorld(1337), //该玩家已传送到其他世界
    ErrorAllianceNameLengthLimit(1338), // 查询联盟名称至少三个字符
    ErrorAllianceAgadaNotExsit(1339),//联盟日程不存在
    
    ErrorRallyTroopFull(1400), // 集结人数满了
    ErrorRallySoldierFull(1401), // 集结兵力满了
    ErrorRallyMultiTimesToOneNode(1402), // 不能向统一节点集结多次
    ErrorRedicRallyCount(1403), // 远古遗迹行军次数己用完

    ErrorMonthCardExist(1600), // 己经买过月卡了

    ErrorPackageExist(1601), // 己经买过该礼包了
    ErrorFrequentPay(1603), // 频繁购买
    ErrorPaidTooMuchMojoPack(1604), // 达到钻石包购买上限
    ErrorCustomPackExists(1605), // 己经买过定制礼包
    ErrorPaidTooMuchNewLotteryPack(1606), // 达到新转盘活动的代币购买上限
    ErrorBuyUraniumCardCityLevelLimit(1607), // 城市等级不足，不能购买铀矿月卡
    ErrorSpyLevelLimit(1608), // 城市等级不足，不能侦察此等级的玩家
    
    ErrorCheckCodeInvalid(1500), // 无效的礼包码
    ErrorCheckCodeCount(1501), // 礼包码已经超出使用次数
    ErrorCheckCodeLevel(1502), // 用户级别不到
    ErrorCheckCodeCreateTime(1503), // 用户的创建时间不在领取范围

    ErrorOverPuppetLimitRange(1504), // 城防傀儡数量已经达到最大值
    ErrorInBlackList(1505), // 在对方,或者己方黑名单中
    ErrorNodeBattleFinished(1506), // 节点战斗已经结束
    ErrorItemNotExists(1507), // 道具已用完
    ErrorFindNodeInTutorial(1508), // 新手引导查找节点失败
    ErrorUserTaskAlreadyReward(1509), // 玩家任务已经领取
    ErrorCanNotLevelAllianceInBattle(1510), // 战斗中无法退出联盟
    ErrorUploadCustomIconItemOrMojoNotEnough(1511), // 上传自定义头像时道具或者Mojo不足
    ErrorMaxUserLevelCannotUseXpCard(1512), // 最大等级的玩家不能使用经验卡
    ErrorMaxVipLevelCannotUseVipXpCard(1513), // 最大等级的Vip玩家不能继续使用经验卡
    ErrorBattleRecordExpired(1514), // 战斗录像已过期
    ErrorPositionNotIdleInCity(1515), // 主城内该位置已经有了建筑
    ErrorCanNotCreateAllianceBuildingInBlackland(1516), // 不能在黑土上建联盟建筑
    ErrorBanUserChat(1517), // 用户被禁言
    ErrorSignatureInvalid(1518), // 非法签名
    ErrorTopicNotExists(1519), // 话题不存在
    ErrorTopicCommentNotExists(1520), // 话题评论不存在
    ErrorChatFrequency(1521), // 聊天频度限制
    ErrorInNoviceProtect(1522), // 处于新手保护期内
    ErrorAllianceFamilyMaxNum(1523), // 对方家族数量已经达到上限，无法发送家族申请
    ErrorAllianceFamilySpy(1524), // 家族不可侦查
    ErrorAllianceFamilyAttack(1525), // 家族不可攻击
    ErrorNoKing(1526), // 国王不存在
    ErrorRecallBattleTroop(1527), // 战斗中的部队不能撤退
    ErrorUserJoinKingdomWar(1529), // 玩家当前正在参加了王城战
    ErrorGiveUserKingdomPackageRepeated(1530), // 国王礼包不能奖励同一个玩家多次
    ErrorSetKingdomNameTimeCD(1531), // 设置国王名称CD
    ErrorQuickFightNoBattleReport(1532), // 快速战斗没有录像
    ErrorGiveUserViceCityPackageRepeated(1533), // 王城礼包不能奖励同一个玩家多次

    ErrorMoveCityTerritory1(1535), // 1. 当前没有完全在联盟或同盟领地内，不能迁城
    ErrorMoveCityTerritory2(1536), // 2. 目标位置没有完全在联盟或同盟领地内，不能迁城
    ErrorMoveCityTerritory4(1537), // 4. 自己联盟或同盟领地面积不足时，不能迁城

    ErrorTodayMaxNumTopic(1538), // 达到今日发言条数上限
    ErrorOutfireAllianceBuilding1(1539), // 城堡10级以上才可以修复联盟建筑
    ErrorOutfireAllianceBuilding2(1540), // 黄金-灭火/修旗限制提示
    ErrorGroupChat1(1541), // 一个人的群组无法发起邮件聊天
    ErrorAllianceRelationRequest1(1542), // 对方拒绝了你的申请，24小时后才能重新申请
    ErrorAttackAllianceBuilding1(1543), // 尊敬的领主，你还没有加入联盟，不能对其他联盟的建筑进行侦察或进攻
    ErrorAttackAllianceBuilding2(1544), // 需要主城等级达到10级，才能对其他联盟的建筑进行侦察或进攻
    ErrorDrawPosExists(1545), // 已经抽过该位置了
    ErrorNotInRetreatAbleTime(1546), // 撤兵按钮几秒后生效
    ErrorLessThanMinChatLevel(1547), // 聊天等级不足
    ErrorPaidTransferServerResourceLimit(1548), // 付费用户迁服资源数量超过上线
    ErrorNoPaidTransferServerResourceLimit(1549), // 未付费用户迁服资源数量超过上线
    ErrorBuildingAllianceFlagWithMojoLevelError(1550), // 宝石建造旗帜
    ErrorDonateMojoLevelError(1551), // 需要城堡等级达到$0才可捐献宝石
    ErrorCityLevelLimit(1552), // 需要城市等级达到$0
    ErrorChangeAllianceRelationTimesLimit(1553), // 今日联盟关系变更次数已达上限
    ErrorAllianceScoreNotEnoughToBuildAllianceCity(1554), // 联盟积分不足，无法建造联盟主殿
    ErrorWaittingApprove(1555), // 正在审核中，请审核成功后再上传头像或联盟旗帜
    ErrorAllianceApplyLimit(1556), // 申请该联盟需要战力达到50000
    ErrorAllianceApplyMinUserLevelLimit(1557), // 申请该联盟需要玩家等级达到5级
    ErrorAllianceApplyMinCityLevelLimit(1558), // 申请该联盟需要城堡等级达到5级
    ErrorChallengeNpc4Limit(1559), // 每周只能挑战一次王者之战
    ErrorLessThanMailChatLevel(1560), // 聊天等级不足--邮件
    
    ErrorItemUpperlimit(1562), // 道具使用超上限
    
    ErrorNewServerGroupChatLimit(1563), //CN服，开服7天以内的服务器的联盟成员，1个小时内有连续创建两次【全体邮件】或【多人聊天】群组的行为后，限制该玩家24小时内不能创建群组
    ErrorDailyGroupChatLimit(1564), // CN服，单个联盟每日最多可创建4个【全体邮件】和【多人聊天】（叠加关系）
    ErrorChatFollowLimit(1565),
    ErrorSignatureChangeInCD(1566),
    ErrorLessThanMinActivityChatLevel(1567), // 聊天等级不足
    
    // 1650-1750活动相关
    ErrorActivityNoExists(1650), // 活动不存在
    ErrorModNoUser(1651), // 没有符合条件的mod
    ErrorModPermissionDenied(1652), // 没有mod权限
    ErrorActivityGotReward(1653), // 不符合领奖条件
    ErrorActExchangeOutLimit(1654), // 兑换活动超出兑换数量
    ErrorActivityNotBuyPass(1655), // 未购买金牌
    ErrorActivityGiveFlowerChat(1656), // 送花聊天CD中

    ErrorActivityGiveFlowerSearch(1657), // 送花查找玩家错误
    ErrorActivityGiveFlowerSendFlower(1660), // 送花查找玩家错误
    ErrorActivityGiveFlowerSendFlowerShowLeftCount(1661), // 送花查找玩家错误,附带剩余信息

    // 跨服战
    ErrorAllianceBattleServerMaintain(1800), // 战斗服务器维护中
    ErrorAllianceBattleChangeTruceTimeLimit(1801), // 一周只能修改一次休战时间
    ErrorAllianceBattlePowerLimit(1802), // 需要联盟总战力达到35,000,000才可以参与跨服联盟战役
    ErrorAllianceBattleAttackSameAlliance(1803), // 每周只能进攻同一联盟1次
    ErrorAllianceBattleDefendTimesLimit(1804), // 该联盟本周防御场次已满，请选择其他对手
    ErrorAllianceBattleAlliCityHallDestory(1805), // 对方联盟主殿损毁，不要继续宣战啦
    ErrorAllianceBattleEnemyPowerLimit(1806), // 对方联盟战力过低，请重新选择对手
    ErrorAllianceBattleAttackTimesLimit(1807), // 每周最多只能发起两场进攻战斗，无法继续宣本周的战斗
    ErrorAllianceBattleLowerRank(1808), // 对方联盟排名较低，请重新选择对手
    ErrorAllianceBattleNoEnemy(1809), // 没有合适的联盟可以宣战，请修改宣战时间试试
    ErrorAllianceBattleJoinTimeLimit(1810), // 加入联盟满1星期后，才可以参战。
    ErrorAllianceBattleJoining(1811), // 正在参加盟战，部队不能离开城堡
    ErrorAllianceBattleTowerInBattle(1812), // 正在发生战斗，不能回城
    ErrorAllianceWarInvalid(1813), // 盟战不在时间期内
    ErrorAllianceWarRedundantOpt(1814), // 由于数据不一致导致用户做了多余操作
    ErrorAllianceWarForwardTimeout(1815), // 战斗服务器转发超时
    ErrorAllianceWarServerError(1816), // 战斗服务器内存发生错误
    ErrorAllianceWarReSync(1817), // 战斗服务器重启,客户端需要重新syncAlliBattle
    ErrorAllianceBattleNoReplay(1818), // 回放已经失效
    ErrorAllianceBattleLeaveAlliance(1819), // 正在发生盟战的玩家，不允许退盟
    ErrorAlliBattleNotStart(1820), // 盟战未开启，不能行军
    ErrorAllianceBattleRankLimit(1821), // 联盟排名差距过大，请重新选择对手
    ErrorAllianceBattleAttackLimit4(1822), // 对战信息中进攻盟战场次已达上限
    ErrorAllianceBattleTimeConflit(1823), // 宣战时间可能有冲突，请重新宣战
    ErrorAllianceBattleSelfAlliCtiyHallDestory(1824), // 联盟主殿损毁，不能继续宣战
    ErrorAllianceBattleCityLevelLimit(1825), // 城堡等级达到$0才能参战
    ErrorAllianceBattleAlreadyEnd(1826), // 战斗已经结束
    ErrorAllianceBattleReportInCD(1827), // 盟战战报处于CD状态
    ErrorAlliancRaidCityLevelLimit(1906), // 城堡等级达到$0才能参战

    // 联盟副本
    ErrorAlliRaidMinTerritoryLimit(1900), // 联盟领地面积在500以上才可开启
    ErrorAlliRaidOpened(1901), // 已有副本在开启状态
    ErrorAlliRaidMaxTimesPerWeek(1902), // 本周挑战次数已达到上限
    ErrorAlliRaidOpenTimeError(1903), // 周二,周四,周六不能开启副本
    ErrorAlliRaidInAllianceBattle(1904), // 您的联盟正处于盟战,请稍后再来
    ErrorAlliRaidJoinAllianceTimeLimit(1905), // 加入联盟时间大于1天限制

    ErrorHasAlliBattleInOneHour(1907), // 与盟战开启/结束间隔大于1小时
    ErrorHasAlliRaidInOneHour(1908), // 与联盟副本开启/结束间隔大于1小时

    ErrorOverAngleLimitRange(2000), // 天使数量已经达到最大值
    ErrorCanNotJoinOrCreateAllianceInBattle(2001), // 战斗中无法加入联盟

    ErrorAlliVsLeader(2010), // 盟主或副盟主才能报名
    ErrorAlliVsPowerRankLimit(2011), // 总战力排名王国前10的联盟才能报名
    ErrorCloseSingleChat(2012), // 跨服聊天关闭

    ErrorAlliVsTeamFormationSize(2014), // 每个战斗小组数量不对
    ErrorAlliVsBeted(2015), // 本轮已经投注
    ErrorAlliVsUserNotInAlliance(2016), // 玩家必须加入联盟，才能报名，参加争霸赛
    ErrorAlliVsBetInvalid(2017), // 战斗正在进行中，无法进行下注/撤注操作
    ErrorAlliVsChangeTeamError(2018), // 战斗正在进行中，不可修改队伍信息
    ErrorAlliVsCancel(2019), // 争霸赛取消
    ErrorAlliVsJoinAnother(2020), // 加入其它争霸赛
    ErrorAlliVsBetCityLeveLimit(2021), // 城堡等级大于$0级方可参与押注


    ErrorCrossKingdomWarMoveCtiy(2030), // 参加跨服王战期间不允许使用随机迁城，领地迁城道具
    ErrorCrossKingdomWarTroopLeave(2031), // 跨服王战期间，参与的人部队不能离开黑土地，未参与的人部队不能进黑土地
    ErrorCrossKingdomWarAttackOutOfBlack(2032), // 您正在参与王国远征，无法将城堡移出黑土地
    ErrorCrossKingdomWarNoInvited(2033), // 您无法参与本次远征战斗
    ErrorCrossKingdomWarAllianceLimit(2034), // 不允许参加跨服王战的联盟在战斗开始前8小时到战斗结束前限制
    ErrorCrossKingdomWarPlayerLimit(2035), // 参与跨服王城玩家必须是国王同盟并且城堡等级达到$0级
    ErrorCrossKingdomWarSetKingdomMemberLimit(2036), // 跨服王战战斗开始前5分钟，不能任命官员
    ErrorCrossKingdomWarDeclareLastKingError(2037), // 只有本服最近一次的国王可以宣战
    ErrorCrossKingdomWarAtkProtect(2038), // 进攻方服务器上,不允许进攻参加跨服王战的玩家,不允许参加跨服王战的玩家派兵

    ErrorDimissAllianceWhileHasUnfinishedAlliRaid(2040), // 有未打的联盟秘境的联盟不能解散
    ErrorGiveUserKingdomPackageCityLevelLimit(2041), // 国王礼包不能发给N堡以下的人吧
    ErrorRemKillMarchLimit(2042), // 个人遗迹：同时只能有一只部队在向遗迹行军
    ErrorKingdomMemberReqLimit(2043), // 王国官员职位申请数量上限超过$0个
    ErrorKingdomMemberSet(2045), // 王国官员认命错误
    ErrorPetInUse(2046), // 宠物正在行军或者战斗中,不能更换
    ErrorSTWarTroopLimit1(2047), // 不可参与其他王国的王冠争夺战
    ErrorSTWarTroopLimit2(2048), //
    ErrorSummonMonster1(2049), // 无法使用道具，需要将已召唤的BOSS消灭后才能继续召唤
    ErrorSummonMonster2(2050), // 加入联盟不足7天,暂时无法使用召唤道具,不能进攻怪物
    ErrorSummonMonster3(2051), // 无法使用，请先建造联盟主殿
    ErrorSummonMonster4(2052), // 召唤失败，当前同时存在的BOSS已达上限，请稍后再试！
    ErrorSummonMonster5(2053), // 无法对其他联盟的BOSS怪物发起进攻
    ErrorSTWarNotStart(2054), // 时空之战准备期间不允许飞城
    ErrorSTWarAllianceLimit(2055), // 时空之战战斗开始后联盟限制
    ErrorSTWarTag(2056), // 时空之战设置标签限制
    ErrorMoveCityWithBattleTroopLimit(2057), // 有战斗中的部队无法飞城
    ErrorKingdomOfficerServerDiffenerce(2058), // 不能任命其他服的玩家
    ErrorAlliUserNotInSameServer(2059), // 玩家,联盟必须是同服

    ErrorRedPacakgeExpire(2060), // 红包己过期
    ErrorRedPacakgeNoLeft(2061), // 红包己领完
    ErrorRedPacakgeGot(2062), // 红包己领过

    ErrorPetXpCardLimit(2063), // 神兽经验卡不能使用
    ErrorItemLimitInCrossServerBattle(2064), // 跨服期间禁止使用道具
    ErrorAlliTreasureDailyCountLimit(2066), // 联盟每日召唤藏宝图数量上限
    ErrorAlliTreasureLimit2(2067), //

    ErrorAllianceSkillLimit1(2068), // 联盟盟主，副盟主可以使用
    ErrorAllianceSkillLimit2(2069), // 联盟必须存在主殿,神庙,才能使用技能
    ErrorAllianceSkillLimit3(2070), // 玩家不在联盟领地内,无法使用联盟大炮
    ErrorAllianceSkillLimit4(2071), // 玩家正在战斗,无法对其使用联盟大炮
    ErrorAlliTreasureLimit3(2072), // 加入联盟不足$0天，无法使用藏宝图或采集神秘宝藏
    ErrorChatToomuchError(2073), // 您今日发起话题的数量已达上限，先去参与其他话题的回复讨论吧
    ErrorShopinFreeDailyLimit(2074), // 资源特卖免费道具数量已经超过当日剩余次数
    ErrorPveTroopNumLimit(2075), // 同一个玩家同时只能派一直部队去进攻PVE试炼
    ErrorJoinSpecialWarLimit1(2076), // 参加时空之战，远征的玩家，不能参加秘境，巅峰
    ErrorJoinSpecialWarLimit2(2077), // 参加秘境，巅峰的玩家也不能参加时空之战，远征
    ErrorSTWarTroopLimit3(2078), // 不可进攻其他王国的联盟主殿
    ErrorSuperCarnivalWarNotStart(2079), // 跨服激战准备期间不允许飞城
    ErrorHasTroopInLocalServer(2080), // 原世界有部队
    ErrorSuperCarnivalTruce(2081), // 休战期间不能行军
    ErrorRemKillMarchLimitGid(2082),// 同一时间只能对同一gid的废墟发起一只部队

    ErrorLegendWarLimit(2106), // 参与蛮荒期间,不能进行此操作
    ErrorLegendWarRelamLimit(2107), // 不在相同王国联盟或玩家,不能进行此操作
    ErrorLegendWarJoinLimit(2108), // 正在参加秘境,巅峰,远征,时空之战的玩家不能加入蛮荒
    ErrorCrossMineInternalError(2109), //抢矿服务器内部错误

    ErrorBattleTroopLimit(2200), // 有战斗部队在外，无法进行此操作
    ErrorLegendWarSameRelam(2201), // 本国玩家，无法发起进攻
    ErrorMaxWearAchieveNum(2205), // 徽章数量已达上限，无法佩戴
    ErrorPreQueueMaxNum(2206), // 预设队列处于最大值
    ErrorPreQueueExist(2207), // 该建筑预设队列已经存在
    ErrorFrequentOperation(2208), // 操作过于频繁，请稍后再试
    ErrorBaseInBattle(2212), // 我方堡垒正在战斗中，无法进行出兵操作
    ErrorWeekCardExist(2213), // 己经买过周卡了
    ErrorRevenge1(2217), // 你的王国已经被别人复仇了
    ErrorRevenge2(2218), // 你选中的王国被别人先复仇了
    ErrorRevenge3(2219), // 当不在复仇阶段

    ErrorDeclareAlliBattleLimit1(2221), // 巅峰开始时间必须在2小时以后
    ErrorTooMuchAgenda(2222), //日程数量过多
    ErrorLoginSign(2223), //登录签名错误
    ErrorEWMaxPPL(2245), // 新远征本场参加人数达到上限
    ErrorBCWarEnd(2247), // 跨服战场战斗不存在,无法聊天

    ErrorEWThreeTimes(2224), //  同一个玩家可免费参加三场战斗中的任意两场；已参加两场战斗的玩家，无法参与第三场；
    ErrorEWBetSvrLimit(2225), // 参加初赛,决赛的服务器上的玩家不允许下注
    ErrorEWBetWarLimit(2226), // 玩家不允许对同一场战斗下注多次
    ErrorEWInSafeZone1(2227), // 操作失败！安全区内禁止任何操作，请离开后重试
    ErrorAgendaTitleLengthTooLong(2229), // 联盟日程标题过长
    ErrorAgendaContentLengthTooLong(2230), // 联盟日程内容过长
    ErrorOldSafeCodeNotSame(2252), // 问题密码不一致
    ErrorLoginCodeNotSame(2253), // 登陆密码不一致
    ErrorLoginCodeVertifyLimit(2255), // 登陆密码设置次数上限
    ErrorSafeCodeProtectLimit(2256), // 时间大于4小时,无法使用和平守护
    ErrorSetStarNameLimit(2257), // 设置星球名错误
    ErrorActivityEnded(2260), // 活动已经结束，各活动通用

    ErrorInCityWarActivityOverdue(2258), // 城内战活动马上就要过期的错误
    ErrorInCityWarActivityCoreChipLevelFull(2259), // 城内战活动核心芯片满级

    ErrorJumpSlaughterCarnival(2301), //跳服时候检查激战狂欢日的伤兵
    ErrorAuction(2302), //拍卖行竞价失败
    ErrorTDNeedAlliance(2303), //塔防需要联盟
    InviteCountLimitPerDay(2304), //联盟邀请单日上限(玩家)
    ErrorTDDataError(2305), // 塔防数据有误
    
    ErrorCityWarTimeLimit(2400),//时间未到开始下一场城内战斗
    ErrorBattlePassCardExist(2410), // 己经买过本期的battlepass了
    
    ErrorAllianceTreasureOverdue(2501), // 联盟寻宝整体活动已过期
    ErrorAllianceTreasureDailyQuestOverdue(2502), // 联盟寻宝每日活动已过期
    ErrorDismissAllianceDuringActivity(2503), // 联盟寻宝活动期间不能解散联盟
    
    ErrorCustomCommon(3000), // 自定义错误,用来弹error code
    ErrorCustomCommon3001(3001), // 自定义错误,用来对应配置表中的error
    ErrorCustomCommon3002(3002), // 自定义错误,用来对应配置表中的error
    ErrorCustomCommon3003(3003), // 自定义错误,用来对应配置表中的error(STWAR相关)
    ErrorCustomCommon3004(3004), // 自定义错误,用来对应配置表中的error
    ErrorCustomCommon3005(3005), // 自定义错误,用来对应配置表中的error,必须实名认证之后才可充值！
    ErrorCustomCommon3006(3006), // 自定义错误,用来对应配置表中的error,8周岁以上未满16周岁的用户，单笔不可超过50元
    ErrorCustomCommon3007(3007), // 自定义错误,用来对应配置表中的error,16周岁以上未满18周岁的用户，单笔不可超过100元
    ErrorCustomCommon3008(3008), // 自定义错误,用来对应配置表中的error,8周岁以上未满16周岁的用户，每月充值金额累计不得超过200元人民币
    ErrorCustomCommon3009(3009), // 自定义错误,用来对应配置表中的error,16周岁以上未满18周岁的用户，每月充值金额累计不得超过400元人民币
    ErrorCustomCommon3010(3010), // 自定义错误,用来对应配置表中的error,8周岁以下不能充值
    ErrorCustomCommon3011(3011), // 虚拟号段号码无法绑定
    ErrorCustomCommon3012(3012), // 哀悼日关服
    
    ErrorBindPhoneDailyLimit(3125), // 每个服务器每天只能绑定一个手机号N次    
    ErrNoticJunior(3126),//普通招募限制次数用尽
    ErrorBindMailLimit(3127), // 绑定邮件超过上限
    HeroRecruitNoItem(3128),//黄金不足，无法招募
    ErrorBindMailFrequent(3129), // 绑定邮件过于频繁
    ErrorBindMailLimitTransferServer(3131), // 绑定邮件超过上限无法迁服    
    ErrorAllianceInviteMailExpired(3119), // 联盟邀请邮件已过期
    ErrorMaxAttackActivityMonsterCount(3120), //进攻活动怪物次数超过限制
    ErrorFunctionForbidden(3121), //功能被屏蔽

    ErrorNotEnoughMagicCrystle(4001), // 魔晶石不足
    ErrorNotEnoughMojo(4002), // 黄金不足
    ErrorNotEnoughAOZCoin(4003),

    ErrorForbidWarChat(4013), // 巅峰,秘境被禁言
    ErrorDungeonExplorerAttendBottom(4014),//地牢探索达到底层了
    ErrorDungeonExplorerHavePicked(4015),//当前可拾取道具已经拾取过了
    ErrorDungeonExplorerFound(4016),//当前地牢活动过期了
    ErrorDungeonExplorerCanNotClearOut(4017),//后端拦截扫荡返回客户端错误

    ErrorOverloadToTransfer(4018), // 超载不能迁服
    ErrorAllianceBossStartNext(5008), // 盟主,副盟主在三秒钟以后开启下一轮联盟领地boss

    ErrorTeamRacingApplyReq(5020), // 您最多只能同时申请5个队伍，若要继续申请，请取消已经申请的队伍，再继续进行申请操作！
    ErrorTeamRacingMatchEnd(5021), // 组队活动组队时间已结束
    ErrorTeamRacingFightEnd(5022), // 组队活动组队赛车阶段已结束
    ErrorMaxPetLvlNotAllowToUseXpCard(5023), // 最大等级的神兽不使用经验卡
    ErrorTeamRacingName(5024), // 请输入3~6位字母或数字
    ErrorTeamRacingTeamFull(5025), // 队伍满员
    ErrorSurvialWarRegisterMax(5026), // 跑马本时段报名达到上限400
    ErrorNotFight(5027),//不是可以赛车的阶段
    ErrorTeamNameExists(5028),//队伍名已存在
    ErrorTeamRacingHasMember(5029),//队长离开还有成员
    ErrorTeamRacingAddedOther(5030),//已经入其他队伍
    ErrorQuickJoinAllianceNotExists(5031), // 能快速加入的联盟不存在
    ErrorTeamRacingLimitChange(5032), // 入队限制发生了变化
    ErrorValleyFrequentOperation(5042), // 道具使用冲突
    
    ErrorRoyalWarInS3(5085), // 荒野战场第三阶段不允许做此操作
    
    ErrorGetChAuthKeyRestartGame(5112), // ErrorGetChAuthKeyRestartGame

    ErrorUnrivaledEnd(5200), // 割草即将结束，不能再打

    ErrorAllianceBountyActivityNotJoin(6001), // 联盟赏金活动，未参加此次活动
    ErrorDismissAllianceDuringAllianceBounty(6002), // 联盟赏金活动期间不能解散联盟
    ErrorAllianceBountyAdvancedPassExist(6003), // 已经购买解锁了进阶奖励
    ErrorDismissAllianceDuringTkWar(6004), // 三角洲战斗期间活动期间不能解散联盟

    ErrorTitanActived(7001), // 泰坦已激活
    ErrorTitanNotInActive(7002), // 泰坦还未开始激活
    ErrorTitanActiveFinishTimeTooShort(7003), // 泰坦激活时间即将结束

    ErrorMatrixID(8001), // 错误的矩阵id
    ErrorMatrixActived(8002), // 矩阵已经激活
    ErrorMatrixActiveCityLevelLimit(8003), // 矩阵激活城市等级不足
    ErrorMatrixActiveDiamondLimit(8004), // 矩阵激活外设数量不足
    ErrorMatrixUpgradeInactive(8005), // 强化未激活的矩阵
    ErrorMatrixUpgradeLevelMax(8006), // 矩阵已达等级上限

    ErrorValleyWarNeedSyncData(9000), // 数据需要同步 
    ErrorValleyWarNotInGroupStage(9001), // 不在小组赛阶段
    ErrorValleyWarNotInFinalStage(9002), // 不在淘汰赛阶段
    ErrorValleyWarNotJoinWar(9003), // 未参与活动
    ErrorValleyWarShopCoinNotEnough(9004), // 商店币不足
    ErrorValleyWarShopItemSaled(9005), // 商店道具售罄
    ErrorValleyWarItemCantComponse(9006), // 道具不能合成
    ErrorValleyWarItemNotEnough(9007), // 道具不足
    valleyMsgError(9008), // 战斗结束,,无法前往分享邮件
    ErrorValleySpyTimes(9009),//侦查次数超过上限
    
    ErrorValleyNodeOccupied(9010), // 已有人防守该节点
    ErrorValleyNodeRetreat(9011), // 只有本人或盟主可以撤回防守
    ErrorValleyHaveSetTroop(9012), // 已经设置队伍了
    ErrorValleyNodeMove(9013), // 只有本人或盟主可以移动节点
    ErrorValleyCityLevelLimit(9014), // 城市等级限制
    ErrorValleyJoinAllianceTimeLimit(9015), // 加入联盟时间限制
    ErrorValleyWithinOneHour(9016), // 在一小时以内
    
    ErrorValleyWarDonateLimit(9017), // 捐献上限
    ErrorValleyWarDonateRewarded(9018), // 捐献阶段奖励已获取
    ErrorValleyWarDonatePointNotEnough(9019), // 贡献度不足
    
    ErrorValleyWarUserScoreRewarded(9020), // 点卷累积奖励已经领取
    ErrorValleyWarUserScoreNotEnough(9021), // 点卷累积进度不足
    ErrorValleyFormationLimit(9022), // 参战人数上限60
    ErrorPaidTooMuchValleyWarPack(9023), // 达到新转盘活动的代币购买上限
    ErrorNotInLayoutStatus(9024), // 不在可布防的阶段
    ErrorValleyNodeBeenAttacked(9025), // 据点状态发生改变 （已被攻克）
    ErrorValleyStatusChanged(9026), // 本轮战斗结束 无法进行操作
    
    ErrorDecorateBuildingOverlap(6100), // 装饰建筑越界
    ErrorDecorateItemNotEnough(6101), // 装饰不足
    ErrorDecorateBuildingLimit(6102), // 装饰达到上限
    
    ErrorGroupPurchasingNotInBindAlliance(2601),
    ErrorGroupPurchasingStageError(2602),
    ErrorGroupPurchasingAlreadyPaid(2603),
    ErrorGroupPurchasingCantRewardLottery(2604),
    ErrorDismissAllianceDuringGroupPurchasing(2605),
    ErrorGroupPurchasingLikeToday(2607),
    
    ErrorTKNotSetDefFormation(9100), // 还未设置防守部队
    ErrorTKDefFormationNotIdle(9101), // 防守部队不是待命状态
    ErrorTKSetDefNodeLimit(9102), // 参战人数上限60
    ErrorTKSetDefNodeIslandLimit(9116), // 每个岛10人限制
    ErrorTKSetDefNodeNotEmpty(9103), // 设置防守阵型位置不为空
    ErrorTKRetreatOther(9104), // 撤回别人的部队
    ErrorTKPermissionDenied(9105), // 没有权限
    ErrorTKNotJoinWar(9106), // 未参与活动
    ErrorTkCannotTurnNode(9107),//不能翻格子
    ErrorTkNodeClosed(9108),//格子未翻开
    ErrorTkNotFrontNode(9109),//必须先翻第一排的格子
    ErrorTKLevelLimit(9110), // 城市等级限制
    ErrorTKJoinAllianceTimeLimit(9111), // 加入联盟时间限制
    ErrorTKSpyTimes(9112),//侦查次数超过上限
    ErrorTKNodeBeenAttacked(9113), // 据点状态发生改变 （已被攻克）
    ErrorTKNodeNotOpen(9114), // 据点还未翻开
    ErrorTKItemUseLimit(9115),// 道具使用次数限制
    
    ErrorCatchFishStealRankEmpty(9200),//暂无可偷对象
    ErrorCatchFishStealOpenTime(9201),//尚未开始
    ErrorBuildActNotEnoughCoin(2608),
    ErrorPaidTooMuchBuildActivityPack(2609),

    ErrorMonopolyDiceNotEnough(9300),

    ErrorRoyalWarCantWatch(9400), // 吃鸡活动不能观战
    ErrorRoyalWarHealProtectTimeEnd(9401),
    ErrorRoyalWarHealLimit(9402),
    ErrorRoyalWarStageWillEnd(9403),
    ErrorRoyalWarStageNotReady(9404),
    ErrorRoyalWarCanNotJoin(9405),

    ErrorETItemNotEnough(9500),
    ErrorETCureItemTooMuch(9501),
    ErrorETCureFinish(9502),
    ErrorETActionPowerNotEnough(9503),
    ErrorETChoosePreference(9504),
    ErrorETPreferenceType(9505),
    ErrorNotEnoughUnrivaledTalent(9600),
    ErrorJoinSwInOtherAlli(9601),//已经在其他联盟参与了地格争夺
    ErrorJoinSwAlliLimit(9602),//地格一个联盟参与人数上限
    ErrorSWNodeItemUseLimit(9603),//地格节点道具使用上限
    ErrorUnrivaledMonthlyEnd(9700), // 割草数据有误
    
    ErrorSSODecryptFailed(9720), // 单点协议解密失败
    ;

    private final int id;

    RPCErrorType(int id) {
        this.id = id;
    }

    @Override
    public int id() {
        return this.id;
    }

    public static RPCErrorType tryGet(int id) {
        return (RPCErrorType) IdEnum.tryGet(RPCErrorType.class, id);
    }

}
