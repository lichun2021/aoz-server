package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCRWUseItem {

    @MessageAction(action = RPCAction.rwUseItem)
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "um")
        public boolean useMojo;
        @MessageField(name = "g")
        public int gid;
        @MessageField(name = "l")
        public int level;
        @MessageField(name = "c")
        public int count;

        /**
         * itemFoodProductionAdd : 没有参数 
         * itemIronProductionAdd : 没有参数
         * itemStoneProductionAdd : 没有参数 
         * itemWoodProductionAdd : 没有参数
         * itemAntiSpy : 没有参数 
         * itemAttackPlus : 没有参数 
         * itemBattleNpcAttAsAttacker : 没有参数 
         * itemBattleNpcHpAsAttacker : 没有参数 
         * itemBuildQueue : 没有参数
         * itemFarmSpeed : 没有参数 
         * itemFoodConsumptionOff : 没有参数 消耗降低(TODO 服务器未做)
         * itemHpPlus : 没有参数 
         * itemShield : 没有参数 
         * itemVipActive : 没有参数
         * itemRandomCityMove : 没有参数 随机迁城 
         * itemCityMove : 坐标 x y 高级迁城
         * itemFlower : long topicId 鲜花 
         * itemMagicCrystal : long topicId 鲜花
         * itemMithrilSword : long topicId 鲜花
         * itemFoodPack : 没有参数 
         * itemIronPack : 没有参数 
         * itemMojoGiftPackage : 没有参数
         * itemStonePack : 没有参数 
         * itemWoodPack : 没有参数
         * 
         * itemBuildingSpeedup : String buildingId(建筑物ID, 不是GID) 
         * itemCureSpeedUp : String buildingId(建筑物ID, 不是GID) 
         * itemRecruitSpeedup : String buildingId(建筑物ID, 不是GID) 
         * itemResearchSpeedup : String buildingId(建筑物ID, 不是GID) 
         * itemitemSpeedUp : String buildingId(建筑物ID, 不是GID)
         * 
         * itemChangeAllianceFlag : String flag 
         * itemChangeBuildingPosition : 未做
         * itemChangeUserAvatar : int icon 更换头像 
         * itemChangeUserName : String name 领主改名 
         * itemDragonHole : 没有参数 
         * itemFightDragonCount : 不应该调用RPCUseItem方法
         * itemMarchSpeepUp : long troopId 行军加速 
         * itemRecall : long troopId 行军召回
         * itemSoliderCard : 没有参数 士兵卡 
         * itemStaminaWater : 没有参数 体力药水
         * itemBurningThenRecoverHp: BuildingFireType.AllianceBuilding type, long buildingId
         * itemStopWallBurning : 比较复杂 
         *              BuildingFireType.AllianceBuilding type, long buildingId 
         *              BuildingFireType.Camp type, long campGid
         *              BuildingFireType.Wall type 
         * itemTotemFragment : 不应该调用RPCUseItem方法
         * itemTotemFragXp : 没有参数 
         * itemTotemSkillXp : 没有参数 
         * itemVipPoint : 未做
         * itemWallHpRecoverCount: 没有参数 
         * itemWithdrawalCard : 不应该调用此方法
         * 
         */
        @MessageField(name = "e")
        public String extData;
        
        @MessageField(name = "e2", client = false, comments = "额外参数2")
        public String extData2;
        
        @MessageField(name = "lwid", client = false, comments = "蛮荒的warId")
        public Long legendWarId;
        
        @MessageField(name = "ewid", client = false, comments = "新远征的warId")
        public Long expeditionWarId;
        
        @MessageField(name = "rwid", client = false, comments = "吃鸡warId")
        public Long royalWarId;
        
        @MessageField(name = "t_uid" ,comments = "道具使用目标,吃鸡特殊道具")
        public Long targetUserId;
    }

    @MessageAction(action = RPCAction.rwUseItem)
    public static class Response extends CrossResponseMessage {
        /**
         * 仅仅是用于客户端显示的字段,不用做其他逻辑
         */
        @MessageField(name = "e")
        public Object extData;
        
        @MessageField(name = "c", client = false)
        public Long legendCoupons;
        @MessageField(name = "ib", client = false)
        public List<Integer> legendItemBuffs;
        @MessageField(name = "inr", client = false)
        public RPCRWUseItem.Request innerReq;
        @MessageField(name = "x", client = false)
        public Integer legendPosX;
        @MessageField(name = "y", client = false)
        public Integer legendPosY;
        @MessageField(name = "un", client = false)
        public String uniqueId;
        @MessageField(name = "ib2", client = false)
        public List<Integer> legendAttackBuffs;
        @MessageField(name = "lcp", client = false)
        public Integer legendCouponsPrice;

        @MessageField(name = "sc", client = false)
        public Long survialCoupons;
        @MessageField(name = "scp", client = false)
        public Integer survialCouponsPrice;
        @MessageField(name = "swsul", client = false)
        public List<Integer> survialWarSpeedUpList;

        @MessageField(name = "rmtaciom", client = false)
        public Boolean recallMarchTroopAndCostItemOrMojo;
        
        @MessageField(name = "rx", client = false)
        public Integer royalPosX;
        @MessageField(name = "ry", client = false)
        public Integer royalPosY;
        @MessageField(name = "b_f",client = false)
        public Integer battleFiled;
        @MessageField(name = "rw_d_p",comments = "黑客攻击对方防守士兵")
        public Long rwDefenderPopulation;
        
    }

}
