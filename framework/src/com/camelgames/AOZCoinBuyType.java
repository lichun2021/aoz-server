package com.camelgames;

public enum AOZCoinBuyType implements GameEnum {

    /**
     * 不使用代币购买
     */
    None(0),

    /**
     * 使用付费代币,或者免费代币购买
     */
    CoinOrFreeCoin(1),

    /**
     * 福利代币购买
     */
    GmCoin(2);

    private final int id;

    private AOZCoinBuyType(int id) {
        this.id = id;
    }

    @Override
    public int id() {
        return id;
    }

}
