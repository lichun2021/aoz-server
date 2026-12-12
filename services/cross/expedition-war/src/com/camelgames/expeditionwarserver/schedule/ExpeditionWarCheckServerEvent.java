package com.camelgames.expeditionwarserver.schedule;

public class ExpeditionWarCheckServerEvent extends ExpeditionScheduleEvent {

    public ExpeditionWarCheckServerEvent() {
        super(0);
    }

    @Override
    public void exec() {
        // TODO 检查初赛,决赛匹配的服务器列表
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}