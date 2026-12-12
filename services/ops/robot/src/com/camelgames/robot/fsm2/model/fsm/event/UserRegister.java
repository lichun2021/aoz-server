package com.camelgames.robot.fsm2.model.fsm.event;

import com.camelgames.robot.fsm2.model.fsm.data.user.UserData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UserRegister extends UserCommand {

    public final Logger log = LoggerFactory.getLogger(UserRegister.class);

    private UserData data;

    public UserData getData() {
        return data;
    }

    public void setData(UserData data) {
        this.data = data;
    }

    @Override
    public void exec() {

    }

    @Override
    public String id() {
        return null;
    }

    @Override
    public void exec(UserData data) {
        log.info("user " + data.getId() + "UserRegister exec ... wait copy data:" + data.toString());
        data.copy(this.data);
        // try {
        //     for (int i = 0; i < 5; i++) {
        //         Thread.sleep(1000l);
        //         log.info("玩家" + data.getId() + "注册耗时-" + i + "s");
        //     }
        // } catch (InterruptedException e) {
        //     throw new RuntimeException(e);
        // }
    }
}
