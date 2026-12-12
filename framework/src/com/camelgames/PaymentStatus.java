package com.camelgames;

public enum PaymentStatus implements GameEnum {
    success(1), // 支付成功
    failed(0), // 第三方支付提示支付失败
    already_exist(2), // 订单已存在
    sadbox(3), // 沙盒支付订单
    alread_exist_and_not_the_same_user(4), // 订单已存在，且非存在订单用户id，可能是欺诈订单
    call_game_server_add_mojo_failed_status(9), // 支付失败
    retry_call_game_server_add_to_tasks_array_status(10);// 重试的支付订单提交至处理进程

    int id;

    PaymentStatus(int id) {
        this.id = id;
    }

    @Override
    public int id() {
        return id;
    }
}
