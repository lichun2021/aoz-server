package com.camelgames.doomsdayserver.configs.teamracing;

/**
 * @ClassName OptionEnum
 * @BelongPackage com.camelgames.doomsdayserver.configs.teamracing
 * @Description: 组队操作类型枚举
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/6/21
 * @Version V1.1.0
 */
public enum OptionEnum {
    NOTHING(0),//消息默认类型

    CREATE_TEAM(1), //"o_t = 1 , 创建队伍 v1=队伍名 v2=队伍语言" +

    APPLY_TEAM(2),//"o_t = 2 , 申请加入队伍 v1=申请用户UID, v2=队伍Id" +

    DEL_APPLY(3),//"o_t = 3 , 申请者删除自己的申请 v1=队伍ID" +

    ALLOW_APPLY(4),//"o_t = 4 , 队长允许加入队伍 v1=申请者UID,v2=队伍ID" +

    DENY_APPLY(5),//"o_t = 5 , 队长拒绝加入队伍 v1=申请者UID,,v2=队伍ID" +

    TRANSFER_LEADER(6),//"o_t = 6 , 转让队长 v1=新队长UID, ,v2=队伍ID" +

    KICK_ONE(7),//"o_t = 7 , 踢出队伍 v1=踢出的UID,,v2=队伍ID" +

    RELEASE_TEAM(8),//"o_t = 8 , 解散队伍" +

    UPDATE_LANG(9),//"o_t = 9 , 更新队伍名字和语言 v1=新名字(空字符串不处理) , v2=新语言(空字符串不处理)" +

    IGNORE_REQ(10),//"o_t = 10 , 队长忽略所有请求,,v2=队伍ID" +

    ONE_LEAVE(11),//"o_t = 11 , 队员离开自己队伍,,v2=队伍ID"

    SET_LIMIT(12),//"o_t = 12 , 队长设置可以申请队伍的申请限制,v1=限制的车辆color,level(正常显示等级二的数组),v2=队伍ID"

    ;

    private final int op;

    OptionEnum(int op) {
        this.op = op;
    }

    public int getOp() {
        return op;
    }

    public static OptionEnum getEnumByV(int v) {
        for (OptionEnum val : values()) {
            if (val.op == v) {
                return val;
            }
        }
        return OptionEnum.NOTHING;
    }
}
