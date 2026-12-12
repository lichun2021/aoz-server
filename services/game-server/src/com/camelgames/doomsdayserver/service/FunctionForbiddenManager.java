package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GeoIp;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class FunctionForbiddenManager {

    public static FunctionForbiddenManager instance = new FunctionForbiddenManager();

    private int approveIcon = 0;// 0:关闭非CN 1:打开非CN
    private boolean forbiddenCnServer = false;
    private List<String> channelList = new ArrayList<String>();
    private List<String> countryList = new ArrayList<>();
    private List<String> languageList = new ArrayList<>();
    private List<String> functionList = new ArrayList<>();
    private boolean forbiddenAllFunction = false;

    public static final String ALLIANCE_CHAT = "alliance_chat"; //联盟聊天
    public static final String GROUP_CHAT = "group_chat"; //群组聊天
    public static final String SINGLE_MAIL = "single_mail"; //私聊
    public static final String WORLD_TOPIC = "world_topic"; //世界聊天发帖
    public static final String WORLD_COMMENT = "world_comment"; //世界聊天跟贴
    public static final String USER_NAME = "user_name"; //玩家名字
    public static final String USER_SIGNATURE = "user_signature"; //玩家签名
    public static final String CREATE_ALLIANCE = "create_alliance"; //创建联盟
    public static final String ALLIANCE_NAME = "alliance_name"; //联盟名字修改
    public static final String ALLIANCE_SHORT_NAME = "alliance_short_name"; //联盟缩写修改
    public static final String ALLIANCE_ANNOUNCEMENT = "alliance_announcement"; //联盟宣言修改
    public static final String ALLIANCE_AGENDA = "alliance_agenda"; //联盟日程
    public static final String TITAN_NAME = "titan_name"; //泰坦改名
    public static final String BATTLE_CHAT = "battle_chat";//巅峰、秘境、蛮荒、远征
    public static final String ALLIANCE_RED_PACKAGE = "alliance_red_package"; //联盟红包
    public static final String PRESIDENT_PACKAGE = "president_package"; //总统红包类型，发在世界聊天
    public static final String MARCH_SPEED_PACKAGE = "march_speed_package"; //加速类红包，发在联盟群里面
    public static final String SHARE_POS = "share_pos"; // 联盟内分享坐标
    public static final String WORLD_SHARE_TITAN = "world_share_titan"; // 分享泰坦,皮肤
    public static final String ALLIANCE_SHARE_TITAN = "alliance_share_titan"; // 分享泰坦,皮肤
    public static final String WORLD_SHARE_FIGHTER = "world_share_fighter"; // 飞行单位分享
    public static final String ALLIANCE_SHARE_FIGHTER = "alliance_share_fighter";
    public static final String FIGHTER_NAME = "fighter_name";// 飞行单位改名

    public void onBootstrap() {
        checkParams();

        ScheduleEventManager.instance.submitWithFixedDelay(new ScheduleEvent() {
            @Override
            public void exec() {
                if (Bootstrap.isStarted()) {
                    checkParams();
                }
            }

            @Override
            public String getId() {
                return "FunctionForbiddenManager";
            }
        }, Time.Second * 60, Time.Second * 60);
    }

    private List<String> split(String s) {
        List<String> result = new ArrayList<>();
        if (!StringUtils.isEmpty(s)) {
            String [] parts = s.split(",");
            for (String p:parts) {
                result.add(p.trim());
            }
        }
        return result;
    }

    private void checkParams() {
        int newIconState = 0;
        boolean newForbiddenCnServer = false;
        List<String> newChannelList = new ArrayList<>();
        List<String> newCountryList = new ArrayList<>();
        List<String> newLanguageList = new ArrayList<>();
        List<String> newFunctionList = new ArrayList<>();

        List<Map> rows = GameStorageManager.getInstance().getActivityDBTool()
                .getList("select * from server_function_forbidden where server_id=" + ConstantConfig.server_id
                + " or server_id=-1 order by server_id desc", new Object[] {});
        for (Map row : rows) {
            newIconState = ((Number) row.get("approve_icon")).intValue();
            newForbiddenCnServer = ((Number) row.get("forbidden_cn_server")).intValue() != 0;
            newCountryList = split(row.get("country_list").toString());
            newChannelList = split(row.get("channel_list").toString());
            newLanguageList = split(row.get("language_list").toString());
            newFunctionList = split(row.get("function_list").toString());
            break;
        }
        this.approveIcon = newIconState;
        this.forbiddenCnServer = newForbiddenCnServer;
        this.channelList = newChannelList;
        this.countryList = newCountryList;
        this.languageList = newLanguageList;
        this.functionList = newFunctionList;
        this.forbiddenAllFunction = functionList.contains("all");
        LoggerService.debug(
                "reload function forbidden config!channelList={}, countryList={}, languageList={}, functionList={}, forbiddenCnServer={}, forbiddenAll={}",
                this.channelList, this.countryList, this.languageList, this.functionList, this.forbiddenCnServer, this.forbiddenAllFunction);
    }

    public boolean isApproveIcon() {
        return this.approveIcon > 0;
    }

    public void check(long userId, String functionName) {
        if (!forbiddenAllFunction && !functionList.contains(functionName)) {
            return;
        }

        Assertion.isFalse(this.forbiddenCnServer && GSService.instance.isCNGroup(ConstantConfig.server_id), RPCErrorType.ErrorFunctionForbidden,
                "cn server forbidden!functionName=" + functionName);

        UserInfo user = AccountService.instance.getUserInfo(userId);
        Assertion.isFalse(channelList.contains(user.getLoginChannel()), RPCErrorType.ErrorFunctionForbidden,
                "user login channel forbidden!channel=" + user.getLoginChannel() + ", functionName=" + functionName);

        Assertion.isFalse(languageList.contains(user.getLanguage().name()), RPCErrorType.ErrorFunctionForbidden,
                "user language forbidden!lan=" + user.getLanguage().name() + ", functionName=" + functionName);

        if (!this.countryList.isEmpty()) {
            String ipCountry = GeoIp.instance.getCountry(AccountExtService.instance.getUserIp(userId));
            Assertion.isFalse(countryList.contains(ipCountry), RPCErrorType.ErrorFunctionForbidden,
                    "user ipCountry forbidden!ipCountry=" + ipCountry + ", functionName=" + functionName);
        }
    }

}
