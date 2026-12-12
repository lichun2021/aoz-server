package com.camelgames;

public class SharedParam {

    public static final int status_normal = 0;// 完成注册任务
    public static final int status_tutorial_not_start = 1;// 没有开始新手导航
    public static final int status_tutorial_in_process = 2;// 新手导航进行中
    public static final int status_reset = 3;// 用户重置
    public static final int status_invisible = 4;// 用户不可见
    public static final int status_banned = 5;// 账号被禁止
    public static final int status_deactived = 6;// 用户非活跃
    public static final int status_illegal_payment = 7;// 账号非法支付
    public static final int min_password_length = 20;// 密码长度
    public static final String android_client = "android";// android客户端标示
    public static final int status_building_idle = 0;// 空闲
    public static final int status_building_construct = 1;// 建造过程
    public static final int status_building_producing = 2;// 生产
    public static final int status_building_harvest = 3;// 收获
    public static final int status_building_upgrading = 4;// 升级
    public static final int status_building_burning = 5;// 燃烧
    public static final int status_building_help_harvested = 6;// 帮助
    
    public static final  String trans_proto="fm";//返回格式,json则返回json,否则返回protobuf
}
