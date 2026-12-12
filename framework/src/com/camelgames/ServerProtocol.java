package com.camelgames;

public class ServerProtocol {

    // error_code
    public final static int error_unknown = 1;// 未知错误
    public final static int error_password_fail = 2;// 密码错误
    public final static int error_need_login = 3;// 非法请求重新登录
    public final static int error_no_connection = 4;// 连接断掉
    public final static int error_regist_id_exist = 5;// 没有创建角色
    public final static int error_no_user = 6;// 账号不存在
    public final static int error_email_not_available = 7;// 邮箱非法
    public final static int error_name_not_available = 8;// 名称非法
    public final static int error_no_server = 9;// 所选服务器不存在
    public final static int error_no_permission = 10;// 所选服务器不存在

    public final static int exception_dispatch_server = 8000;// 跳转服务器

    // 字符键值
    public static String id = "id";
    public static String reward = "rew";
    public static String sign_stamp = "s_st";
    public final static String success = "success";
    public final static String server_group_url = "s_g_url";
    public final static String key = "key";
    public final static String token = "token";
    public final static String password = "password";
    public final static String old_password = "o_pw";
    public final static String name = "name";
    public final static String email = "email";
    public final static String server_token = "server_token";

    // sso 接口地址
    public final static String sso_rpc_change_password = "/inner_api/ch_p";
    public final static String sso_rpc_get_password = "/inner_api/g_p";
    public final static String sso_rpc_create_character = "/inner_api/c_ssc";
    public final static String sso_rpc_create_user_account = "/inner_api/create/a_u";
    public final static String sso_rpc_com_user_register = "/inner_api/com_ureg";

    // sso 和 gameserver 交互使用的token
    public final static String server_token_value = "asd1234";
    
    public final static String server_id = "s_id";
    public final static String connecter_id = "connector_id";

}
