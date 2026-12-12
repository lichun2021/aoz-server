EventType = {

ImageDownloaded = 9,
SceneChanged = 10,
BigMapRefresh = 11,
BigMapUpdate = 12,
ShowCaptcha = 13,

ResourceUpdate = 101,
MojoUpdate = 102,
UserInfoUpdate = 103,
BuildingsChanged = 104,
TroopsChanged = 105,
PowerUpdate = 106,
ArmyChanged = 107,
QueueChanged = 108,
TechRefresh = 109,
WoundedsChanged = 110,
QueueStopByServer = 111,
TechChanged = 112,
ArmyQueueChanged = 114,
buildingDataUpdated = 115,

RecommendTaskChanged = 116,
TasksChanged = 117,
NotTasksInTaskLine = 118,
QuitAlliance = 119,				
RefreshAlliMember = 120,
AllianceChanged = 121,
MessageChanged = 122,
FreeTimeChanged = 123,
AllianceBattleChanged = 124,

OtherArmyChanged = 125,

BuildingQueueChanged = 126,
UserEquipChanged = 127,
UserTechChanged = 128,

ChatChanged = 129,
ActivityStatusChanged = 130,
AllianceMessageChanged = 131,
BBSTopicChanged = 132,
AllianceFlagChanged = 133,

AllianceTechChanged = 135,
SendAlliRequest = 137,

NewHighlightMsg = 138,

Relogin = 139,

PaySuccess = 140,

PayFail = 141,

SkillChanged = 145,

DescendTimeEndChanged = 150,
GuideBuildingEvent = 151, 

AlliWarPlanChanged = 152,

RandomTaskChanged = 153,

CKWarChatChanged = 154,

ActivityRewardsChanged = 155,

PveTaskChanged = 156,

VehicleTechRefresh = 157,
VehicleTechChanged = 158,
RefreshEditArmy = 159,
RefreshFireMsg = 160,

HarvestSoldier = 200,

PropChanged = 201,
CityBuffChanged = 202,
AlliBuildingRemove = 203,
GetTaskRewardfresh = 204,
GetReviewPopType = 205,

AllianceBossWavefresh = 206,

RefreshDraw = 207,

RefreshGrid = 208,
RefreshAlliTask = 209,

RefreshTopicUI = 300,

RelationshipChanged = 301,
ChatChanelChanged = 302,
WallBurningChanged = 303,

BBSReplyRemoved = 305,
BBSFollowRemoved = 306,
BBSFollowAdded = 307,

RefreshBeck = 308,

Translated = 310,

PowerUp = 311,

UserBadgeChanged = 312,

NewRedPacket = 313,

--Battle 
BattleEnd = 1000,
Battle_AddMarchingTroop = 1001,
StartFight = 1002,
Battle_RetreatBattle = 1003,
Battle_DeleteMarchingTroop = 1004,
Battle_ReWatch = 1005,
Battle_QuickResult = 1006,
Battle_WatchBegin = 1007,
UserSkillChanged = 1008,
Tutorial_Finish = 1100,  --强制引导完成
NoticeChanged = 1101,
DailyTaskRwdChanged = 1102,
Battle_SelfRetreated = 1103,

Battle_NodeBegin = 1104,
Battle_NodeEnd = 1105,

UpdateAlliBattle = 1200,
AlliBattleJoin = 1201,
AlliBattleFight = 1202,
AlliBattleConqure = 1203,
UpdateAlliBattleUserData = 1204,
SyncAlliBattleData = 1205,

AlliBattleMessageChanged = 1220,
AlliBattleMailChanged = 1221,
AlliBattleTroopChanged = 1222,
--AlliBattle_QuickResult = 1223,
AlliBattleTimeLeftChanged = 1224,
AlliBattleTroopCountChanged = 1225,

AlliBattleRefreshNode = 1226,
AlliBattleAddMarch = 1227,
AlliBattleRemoveMarch = 1228,
AlliBattleStageUpdate = 1229,

AlliRaidScoreChanged = 1230,

Battle_WatchBattle = 1231,

SpeedChanged = 1232,

WildUserDataChanged = 1233,

--camera flag
HideMainUI = 2000,
ShowMainUI = 2001,
FullUIShow = 2002,

GameLiveShow = 2010,--游戏直播

--UI Effect
ResourceEnlarge = 3000,

--EmpireWar
EmpireWarUpdate = 4000,
 
KingMemberChange = 4001, --王城战 是否是国王
KingRewardChange = 4002,
SetKingChanged = 4003,  --王城战 能否设置国王

PetDataChanged = 4004,
PetSkillChanged = 4005,

--Hero
HeroDataChanged = 5001,
RecruitItemChanged = 5002,
}