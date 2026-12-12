package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAntiIndulged extends MessageBase {

    @MessageField(name = "s") //0:正常登陆 1:弹实名认证板子 2:未成年人睡眠时间板子 3:未成年人在线时间过长
    public Integer status;

    @MessageField(name = "e") //进入游戏剩余时间
    public Integer enterTimeleft;

    @MessageField(name = "p")//保护罩到期时间
    public Integer protectTimeLeft;

    @MessageField(name = "a", comments = "未成年人年龄，只有在status=2和status=3的时候有效")
    public Integer age;

    public static ViewAntiIndulged of(int status) {
        ViewAntiIndulged view = new ViewAntiIndulged();
        view.status = status;
        return view;
    }

    public static ViewAntiIndulged of(int status, int enterTimeLeft, int protectTimeLeft, int age) {
        ViewAntiIndulged view = new ViewAntiIndulged();
        view.status = status;
        view.enterTimeleft = enterTimeLeft;
        view.protectTimeLeft = protectTimeLeft;
        view.age = age;
        return view;
    }

}
