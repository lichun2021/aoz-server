package com.camelgames.iconserver;

import com.camelgames.GameEnum;

/**
 * 头像状态
 */
public enum IconStatus implements GameEnum {

    /**
     * 待审核, 上传成功
     */
    WaittingApprove(1),

    /**
     * 审核成功
     */
    ApproveSuccess(2),

    /**
     * 审核失败
     */
    ApproveFailed(3),

    ;

    private final int id;

    private IconStatus(int id) {
        this.id = id;
    }

    @Override
    public int id() {
        return this.id;
    }

}