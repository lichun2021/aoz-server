package com.camelgames.tools.tuple;

public class Tuple3<P, Q, R> extends Tuple {

    private final P p;
    private final Q q;
    private final R r;

    public Tuple3(P p, Q q, R r) {
        super(new Object[] { p, q, r });

        this.p = p;
        this.q = q;
        this.r = r;
    }

    public P getV1() {
        return this.p;
    }

    public Q getV2() {
        return this.q;
    }

    public R getV3() {
        return this.r;
    }

}
