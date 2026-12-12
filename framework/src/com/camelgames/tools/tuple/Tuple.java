package com.camelgames.tools.tuple;

import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public abstract class Tuple implements Iterable<Object> {

    protected final List<Object> list;
    private int hash;

    protected Tuple(Object... values) {
        this.list = Collections.unmodifiableList(Arrays.asList(values));
    }

    public <T> T value(int idx) {
        return (idx <= list.size() && idx > 0) ? (T) list.get(idx - 1) : null;
    }

    public int size() {
        return this.list == null ? 0 : this.list.size();
    }

    @Override
    public Iterator<Object> iterator() {
        return list.iterator();
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + hash;
        result = prime * result + ((list == null) ? 0 : list.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        Tuple other = (Tuple) obj;
        if (hash != other.hash)
            return false;
        if (list == null) {
            if (other.list != null)
                return false;
        } else if (!list.equals(other.list))
            return false;
        return true;
    }

    @Override
    public String toString() {
        return "Tuple [list=" + list + ", hash=" + hash + "]";
    }

}
