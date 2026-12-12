ResourceType = 
{
Food = 67174409,
Wood = 67174403,
Stone = 67174405,
Iron = 67174407,

Soul = 67239939,
Mojo = 67174411,
}

BuildingType = 
{
--城内
Castle =  16842755, --城主府
Hospital = 16842757, --医院
Academy = 16842759,  --学院
Barrack = 16842761, -- 兵营
Hell = 16842763, -- 地狱之门
Embassy = 16842765, -- 使馆
Warehouse = 16842767, -- 暗仓
Wall = 16842769, -- 城墙
Souloven = 16842770, -- 灵魂熔炉

-- 城外
Farm = 16908297, -- 农场
WoodField = 16908291, --伐木场
Mining = 16908295, --采矿场
Quarry = 16908293, --采石场
Warriortrain = 16908299, --士兵训练场
TreatCamp = 16908301,--急救营地

-- 营地
Camp1 = 17104901, --营地1
Camp2 = 17104903, --营地2

--联盟
AlliCityHall = 16973827, -- 联盟主殿
AlliFort = 16973829,   --联盟要塞
AlliGod = 16973831,    --联盟战神殿堂
AlliTree = 16973833,   --联盟精灵古树
AlliLibrary = 16973835,--联盟知识之塔
AlliFlag = 16973837,  --联盟旗帜
}


function BuildingType.IsCastle(gid)
	return gid == BuildingType.Castle
end 

function BuildingType.IsWall(gid)
	return gid == BuildingType.Wall
end 

--道具Gid
ItemType = 
{
-- 队列加速道具
Queue_General_Acceler = 67240022,
Queue_Construction_Acceler = 67240036,
Queue_Treatment_Acceler = 67240050,
Queue_Recruitment_Acceler = 67240064,
Queue_Technology_Acceler = 67240078,
--	资源兑换包
Package_Wood = 67240092,
Package_Stone = 67240098,
Package_Iron = 67240104,
Package_Food = 67240110,
}


TechCategory = 
{
	Other = 1,
	Produce = 2,
	Fight = 3,
	Info = 4,
}

function GetTechCategoryName(category)
  if category == TechCategory.Other then
     return MultiLanguage:GetTextById("resource")
  elseif category == TechCategory.Fight then
     return MultiLanguage:GetTextById("military")
  elseif category == TechCategory.Produce then
     return MultiLanguage:GetTextById("develop")
  else
     return MultiLanguage:GetTextById("spy")
  end
end

TotemTech = 
{
	Develop = 1,
	War = 2, 
}

TotemTechUpgrade = 
{
	Upgrade = 1,
	UnUpgrade = 2, 
	MaxLevel = 3,
}

Tech = {
 Spy = 83886229,
 AntiSpy = 83886246
}

MapBuildingType = {
	Unknown = 0, None = 1,

	-- Buildings start
	Castle = 2, 
	AlliCityHall = 3, 	
	AlliFort = 4, 
	AlliGod = 5, 
	AlliTree = 6, 
	AlliLibrary = 7, 
	AlliFlag = 8,

	Camp1 = 9, 
	Camp2 = 10, 
	Empire = 11,
	Military = 12, -- 营寨
	Prison = 13, -- 监牢
	Legends = 14, -- 传说之地

	-- Mines start
	WoodMine = 30, StoneMine = 31, IronMine = 32, FoodMine = 33, MojoMine = 34, WoodMine2 = 35, StoneMine2 = 36, IronMine2 = 37, FoodMine2 = 38, MojoMine2 = 39,
	MineEnd = 49, -- Mines & buildings end

	-- Decorations start. Decorations can be removed.
	Tree = 50,
	DecorEnd = 99, --// Decorations end. 

	-- Obstacles start
	Hill1_11 = 100, Hill1_12 = 101, Hill1_21 = 102, Hill1_22 = 103, Hill2_11 = 104, Hill2_12 = 105, Hill2_21 = 106, Hill2_22 = 107, Hill3_11 = 108, Hill3_12 = 109, Hill3_21 = 110, Hill3_22 = 111, Hill4_11 = 112, Hill4_12 = 113, Hill4_21 = 114, Hill4_22 = 115, --// Obstacles. Cannot be removed.
	ObstacleEnd = 129, -- Obstacles end
}

-- 目前，npc 只有3个，以后会增加
function MapBuildingType.IsNPC(buildingType)
	return MapBuildingType.Military <= buildingType and buildingType <= MapBuildingType.Legends
end

function MapBuildingType.IsMilitary(buildingType)
	return MapBuildingType.Military == buildingType
end

function MapBuildingType.IsPrison(buildingType)
	return MapBuildingType.Prison == buildingType
end

function MapBuildingType.IsLegends(buildingType)
	return MapBuildingType.Legends == buildingType
end

function MapBuildingType.IsBuilding(buildingType) 
	return MapBuildingType.Castle <= buildingType and buildingType < MapBuildingType.MineEnd
end

function MapBuildingType.IsResource(buildingType)
	return MapBuildingType.WoodMine <= buildingType and buildingType < MapBuildingType.MineEnd
end

function MapBuildingType.IsObstacle(buildingType) 
	return MapBuildingType.Hill1_11 <= buildingType and buildingType < MapBuildingType.ObstacleEnd 
end

function MapBuildingType.IsCastle(buildingType)
	return MapBuildingType.Castle == buildingType 
end 

function MapBuildingType.IsCamp1(buildingType)
	return MapBuildingType.Camp1 == buildingType 
end 

function MapBuildingType.IsCamp2(buildingType)
	return MapBuildingType.Camp2 == buildingType 
end 

function MapBuildingType.IsCamp(buildingType)
	return MapBuildingType.Camp1 == buildingType or MapBuildingType.Camp2 == buildingType 
end

function MapBuildingType.IsAlliCityHall(buildingType)
	return MapBuildingType.AlliCityHall == buildingType
end

function MapBuildingType.IsAlliFlag(buildingType)
	return MapBuildingType.AlliFlag == buildingType
end

function MapBuildingType.IsAlliBuilding(buildingType)
	return MapBuildingType.AlliCityHall == buildingType 
		or MapBuildingType.AlliFort == buildingType 
		or MapBuildingType.AlliGod == buildingType 
		or MapBuildingType.AlliTree == buildingType 
		or MapBuildingType.AlliLibrary == buildingType 
		or MapBuildingType.AlliFlag == buildingType 
end

local btToMbtMap
function BuildingTypeToMapBuildingType(gid)
	if not btToMbtMap then 
		btToMbtMap = { 
			[BuildingType.Camp1] = MapBuildingType.Camp1,
			[BuildingType.Camp2] = MapBuildingType.Camp2,
			
			[BuildingType.AlliCityHall] = MapBuildingType.AlliCityHall,
			[BuildingType.AlliFort] = MapBuildingType.AlliFort,
			[BuildingType.AlliGod] = MapBuildingType.AlliGod,
			[BuildingType.AlliTree] = MapBuildingType.AlliTree,
			[BuildingType.AlliFlag] = MapBuildingType.AlliFlag,
			[BuildingType.AlliLibrary] = MapBuildingType.AlliLibrary,
		}
	end
	
	return btToMbtMap[gid]
end 

local mbtToBtMap
function MapBuildingTypeToBuildingType(gid)
	if not mbtToBtMap then 
		mbtToBtMap = { 
			[MapBuildingType.Camp1] = BuildingType.Camp1,
			[MapBuildingType.Camp2] = BuildingType.Camp2,
			
			[MapBuildingType.AlliCityHall] = BuildingType.AlliCityHall,
			[MapBuildingType.AlliFort] = BuildingType.AlliFort,
			[MapBuildingType.AlliGod] = BuildingType.AlliGod,
			[MapBuildingType.AlliTree] = BuildingType.AlliTree,
			[MapBuildingType.AlliFlag] = BuildingType.AlliFlag,
			[MapBuildingType.AlliLibrary] = BuildingType.AlliLibrary,
		}
	end
	
	return mbtToBtMap[gid]
end 

local mbtToResMap
function MapBuildingTypeToResourceType(gid)
	if not mbtToResMap then
	    mbtToResMap = {
			[MapBuildingType.WoodMine] = ResourceType.Wood,
			[MapBuildingType.WoodMine2] = ResourceType.Wood,
			[MapBuildingType.StoneMine] = ResourceType.Stone,
			[MapBuildingType.StoneMine2] = ResourceType.Stone,
			[MapBuildingType.IronMine] = ResourceType.Iron,
			[MapBuildingType.IronMine2] = ResourceType.Iron,
			[MapBuildingType.FoodMine] = ResourceType.Food,
			[MapBuildingType.FoodMine2] = ResourceType.Food,
			[MapBuildingType.MojoMine] = ResourceType.Mojo,
			[MapBuildingType.MojoMine2] = ResourceType.Mojo,
        }
	end
	return mbtToResMap[gid]
end

function IsFarmAble(gid)
	local resType = MapBuildingTypeToResourceType(gid)
    if resType == ResourceType.Stone or resType == ResourceType.Iron then
		local castleLevel = DataManager:GetBuildings():GetCastleLevel() + 1
		local globalConf = ConfigsManager:GetGlobal()
		if resType == ResourceType.Stone then
		     return castleLevel >= globalConf.stoneMineUnlockLvl, globalConf.stoneMineUnlockLvl
		else
		     return castleLevel >= globalConf.ironMineUnlockLvl, globalConf.ironMineUnlockLvl
		end
	end
	return true
end

function IsAlliBuildingUpgradeAble(gid)
	return gid == MapBuildingType.AlliGod or gid == MapBuildingType.AlliTree or gid == MapBuildingType.AlliLibrary
end 

--building state
BuildingState = {
	Idle = 1,			--默认
	Burning = 2,			--燃烧
	Recycle = 3		--回收
}


WarriorGid = { 
	Begin = 33619970,
	End = 33620009,
}

BuildingStatus = {
	Idle = 0, --空闲
	Construct = 1, --建造过程
	Producing = 2, --生产
	Harvest = 3, --收获
	Upgrading = 4, --升级
	Burning = 5, --燃烧
	Elp_harvested = 6, --帮助
	Smoking = 7, --冒烟
}

PropertyType = {
  AlliProp = 67240116
}

BuildingEffect = 
{
RecruitLimit = 50462735, --士兵招募上限
TreatTimePlus = 50397207,--医院-治疗伤兵速度加成
WoundedCapacity = 50462733,--伤兵容纳量
WoodProduction = 50462723, -- 木材产量
StoneProduction = 50462725, --石料产量
IronProduction = 50462727, --铁矿产量
FoodProduction = 50462729, --粮食产量
OpenBlock = 50462731, --开启地块
WoodProtection = 	50462737, --木材保护
StoneProtection = 50462739, --石料保护
IronProtection = 50462741, --铁矿保护
FoodProtection = 50462743, --粮食保护
PuppetLimit = 50462745, --城防兵上限
WoodStock = 50462747, --木料存量
StoneStock = 50462749, --石料存量
IronStock = 50462751, --铁矿存量
FoodStock = 50462753, --粮食存量
WallHpLimit = 50462755, --城防值上限
WallHpRecoverSpeed = 50462757, --城防恢复速度
WallHpRecoverCount = 50462759, --城防值回复量
ReinforceSpeedOff = 50397187, --支援速度加成
TransportSpeedOff = 50397189, --运输速度加成
FoodConsumptionOff = 50397191, --粮食消耗加成
RecruitConsumptionOff = 50397193, --士兵招募消耗加成
WoodProductionAdd = 50397195, --木材产量加成
StoneProductionAdd = 50397197, --石料产量加成
IronProductionAdd = 50397199, --铁矿产量加成
FoodProductionAdd = 50397201, --粮食产量加成
ConstructionSpeedAdd = 50397203, --建筑速度加成
RecruitmentSpeedOff = 50397205, --士兵招募速度加成
CureSpeedOff = 50397207, --伤兵治疗速度加成
ResearchSpeedOff = 50397209, --科技研究速度加成
WoundedConsumptionOff = 50397211, --伤兵治疗消耗加成

freeAccelerationTime = 50462760, --免费加速时间
helpNumber = 50462761, --帮助次数
helpTime = 50462762, --帮忙时间
toQueue = 50462763, --出征队列
allianceMemberLimit = 50462765, --增加联盟成员数量上限
strongholdLimit = 50462766, --军团要塞数量
donationCD = 50462767, --联盟科技捐献CD
allianceFlagHp = 50462768, --旗帜耐久
allianceBuildingHpRecoverSpeed = 50462769, --联盟建筑耐久回复
allianceFlagLimit = 50462770, --联盟旗帜数量上限提高
itemStopWallBurning = 50462771, --停止城墙燃烧状态
itemChangeBuildingPosition = 50462772, --改变建筑位置
itemFightDragonCount = 50462773,--	龙穴次数增加
itemShield = 50462774,	--保护罩
itemAntiSpy = 50462775,	--不能被侦察
itemRecall = 50462776, --召回出征部队
itemCommonSpeedup = 50462777, --通用队列加速
itemBuildingSpeedup = 50462778, --建筑队列加速
itemCureSpeedup = 50462779, --		治疗队列加速
itemRecruitSpeedup = 50462780, --士兵招募队列加速
itemResearchSpeedup	= 50462781, --科技研发队列加速
itemVipActive = 50462782, --VIP激活
itemVipPoint = 50462783, --增加VIP成长点
itemTotemXp	= 50462784, --增加图腾经验
itemSkillXp	= 50462785, --重置图腾技能点
itemRandomCityMove = 50462786, --将主城进行随机移动
itemCityMove = 50462787, --将主城迁移到指定坐标
itemChangeUserName = 50462788, --更改玩家名字
itemChangeUserAvatar = 50462790, --	更改用户头像
itemChangeAllianceName = 50462791, --	更改军团名称
}


function IsWarrior(_type)
	return 33610000 <= _type and _type <= 33619999
end 

function IsResourceBuilding(_type)
	return BuildingType.Farm == _type 
			or BuildingType.WoodField == _type 
			or BuildingType.Mining == _type 
			or BuildingType.Quarry == _type 
end 

function IsWarriorBuilding(_type)
	return  BuildingType.Barrack == _type
			or BuildingType.Hell == _type 
			or BuildingType.Wall == _type 
			or BuildingType.Souloven == _type 
end 

function IsAcademyBuilding(_type)
	return BuildingType.Academy == _type
end 

function IsResource(_type)
	return 67170000 <= _type and _type <= 67179999
end 

function IsItems(_type)
	return 67230000 <= _type and _type <= 67249999
end

AllianceRequestStatus = {
SelfAlliance = 0,
CanJoin = 1,
CanRequest = 2,
Requesting = 3,
}

AllianceRequestOperationType = {
Join = 0,
Apply = 1,
RejectApply = 2, 
AllowApply = 3,
RejectAll = 4,
}

WarriorType = {
Footman = 0, Knight = 1, Archer = 2, Mage = 3,

Puppet = 10,			--傀儡
Cannibal = 11,			--食人魔
BlackShadow = 12,		--魔卫
Gaint = 13,			--巨人
Shaman = 14,			--沙曼
RedDragon = 15,		--红龙

RockGaint = 16,		--岩石
Cow = 17,			--牛头
Skeleton = 18,		--骷髅
Flame = 19,			--炎魔
ActMosnter = 50,		--活动怪
WaterMonster = 60,		--水怪
Angel = 70,				--天使
Panda = 500,			--熊猫
Dragon = 510,		--龙
Unicorn = 520,		--独角兽
WorldBoss = 600,
}
 
BattleLocation = {
    KingCastle = 0,        --王城
	Camp = 1, 
	Alli = 2, 
	Resource = 3, 
	Npc = 4
}

TaskStatus = {
	UnActive = 0,
	Active = 1,
	UnRewarded = 2,--完成未领取
	Rewarded = 3,
}


DetectType = {
Resource = 0, User = 1,
}

MarchCategory = {
Attack = 0, Defence = 1, Farm = 2, Reinforce = 3, Transport = 4, AutoTransport = 5, Spy = 6,
}

MarchStatus = {
 OntheWay = 1, Processing = 2, Attacking = 3
}

BattleType = {
	Watch = 0, 
	Replay = 1,
	Test = 2
}

MarkType = {
	Like = 0,
	Enemy = 1,
	Friend = 2,
	Camps = 3,
}

MessageGroupBy = {
  type = 1, player = 2, groupid = 3, msgid = 4
}

MessageType = {
SysAnno =100, UpdateAnno = 101,ActivityAnno = 102,Chat = 200, FarmResource =300, FightNPC = 400,
SpyTarget = 701, BeSpy = 700, Fight = 401, AlliInvite = 800
}

AlliMemberRank = {
	Leader = 5, 			--盟主
	DeputeLeader = 4,		--副盟主
	Officer = 3,			--官员
	Elite = 2,				--精英
	Member = 1,				--成员	
}

--alli building to rank  
function CanCreateAlliBuilding(buildingType)
	local alliRank = DataManager:GetAllianceRank()
	if buildingType == MapBuildingType.AlliCityHall then 			-- 主殿
		return alliRank == AlliMemberRank.Leader
		
	elseif buildingType == MapBuildingType.AlliFort 
		or buildingType == MapBuildingType.AlliLibrary 
		or buildingType == MapBuildingType.AlliGod 
		or buildingType == MapBuildingType.AlliTree then  
		return alliRank == AlliMemberRank.Leader or alliRank == AlliMemberRank.DeputeLeader
		
	elseif buildingType == MapBuildingType.AlliFlag then 
		return true
	end
end

function CanRemoveAlliBuilding(buildingType)
	local alliRank = DataManager:GetAllianceRank()
	if buildingType == MapBuildingType.AlliCityHall then 			-- 主殿
		return alliRank == AlliMemberRank.Leader
	else
		return alliRank == AlliMemberRank.Leader or alliRank == AlliMemberRank.DeputeLeader
	end
end

function CanUpgradeAlliBuilding(buildingType)
	local alliRank = DataManager:GetAllianceRank()
	if IsAlliBuildingUpgradeAble(buildingType) then
		return alliRank == AlliMemberRank.Leader or alliRank == AlliMemberRank.DeputeLeader
	end
end

--big map scene 
BigMapMetaDataType = {
	CreateBuilding = 1,
	MoveToSomeWhere = 2,
	Teach = 3,
}

--MainCity scene  
MainCityMetaDataType = {
	Guide = 1,
}

MessageCategory = {
  UpdateAnno = 201326599, SysAnno = 201326600, Fight = 201326601,  FarmResource = 201326602, FightNPC = 201326603, Spy=201326604
}

AllianceLogCategory = {
Battle = 0,
Event = 1,
Word = 2,
}
AllianceLogType = {
BattleAttack = 0, 
BattleDefence = 1, 

EventAllianceJoin = 2,
EventAllianceLeave = 3,
EventAllianceKick = 4,
EventAllianceChiefChange = 5,
EventAllianceRankChange = 6,
EventAllianceBuildingDemolish = 7,
EventAllianceBuildingUpgrade = 8,
EventAllianceBuildingConstruct = 9,
Message = 10,
}

LanguageType = {
  zh_CN = 1, zh_TW = 2, en_US = 3
}


TaskType = {
    Building = 1,        --建筑
	Tech = 2,            --科技
	War = 3,             --战争
	Army = 4,            --战备
	Other = 5            --其他
}

--warrior gid + mo 
WarriorModelType = {
Footman1 = 1,
Footman2 = 2,

Knight1 = 11,
Knight2 = 12,

Archer1 = 21,
Archer2 = 22,

Mage1 = 31,
Mage2 = 32,

Spy = 100,
Transport = 101,
Farm = 102,
Panda = 5000,			--熊猫
Dragon = 5100,		--龙
Unicorn = 5200,		--独角兽
}

function WarriorModelType.IsPet(model)
	return model >= WarriorModelType.Panda and model < 6000
end 
--item 交替颜色