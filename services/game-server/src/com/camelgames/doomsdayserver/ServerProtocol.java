package com.camelgames.doomsdayserver;

public class ServerProtocol {
    public final static String success = "success";
    public final static String error = "error"; // error code
    public final static String error_info = "erinfo";
    public final static String key = "key";
    public final static String sign_stamp = "s_st";
    public final static String trans_proto = "fm";// 返回格式,json则返回json,否则返回protobuf
    // 上次
    public final static String alli_battle_map_index = "ab_mi";
    public final static String alli_battle_report_click = "ab_rcl";
    public final static String alli_battle_report_cd = "ab_rcd";
    public final static String alli_raid_enter = "al_r_en";
    public final static String cross_kingdom_war_id = "c_kdwar_id";
    public final static String cross_kingdomwar_server_id = "c_kdwar_server_id";
    public final static String server_id = "s_id";
    public final static String connecter_id = "connector_id";
}
