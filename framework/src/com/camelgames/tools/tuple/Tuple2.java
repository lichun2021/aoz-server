package com.camelgames.tools.tuple;

public class Tuple2<P, Q> extends Tuple {

    private final P p;
    private final Q q;

    public Tuple2(P p, Q q) {
        super(new Object[] { p, q });
        this.p = p;
        this.q = q;
    }

    public P getV1() {
        return this.p;
    }

    public Q getV2() {
        return this.q;
    }

}
