package com.camelgames.tools.tuple;

public class Tuple4<P, Q, R, S> extends Tuple {

    private final P p;
    private final Q q;
    private final R r;
    private final S s;

    public Tuple4(P p, Q q, R r, S s) {
        super(new Object[] { p, q, r, s });

        this.p = p;
        this.q = q;
        this.r = r;
        this.s = s;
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

    public S getV4() {
        return this.s;
    }

}
