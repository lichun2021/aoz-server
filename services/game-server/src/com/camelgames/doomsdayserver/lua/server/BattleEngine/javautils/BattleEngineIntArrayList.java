package com.camelgames.doomsdayserver.lua.server.BattleEngine.javautils;

import java.util.Arrays;

public class BattleEngineIntArrayList {
    private static final int DEFAULT_CAPACITY = 1024;
    transient int[] elementData;
    private int size;
    private static final int MAX_ARRAY_SIZE = 50000000;

    public BattleEngineIntArrayList() {
        elementData = new int[DEFAULT_CAPACITY];
        size = 0;
    }

    public boolean add(int v) {
        this.ensureCapacityInternal(this.size + 1);
        this.elementData[this.size++] = v;
        return true;
    }

    private void ensureCapacityInternal(int targetSize) {
        if (targetSize > elementData.length) {
            if (targetSize > MAX_ARRAY_SIZE) {
                throw new RuntimeException("unsupported!");
            }
            int oldSize = this.elementData.length;
            int newSize = oldSize + (oldSize >> 1);
            if (newSize - targetSize < 0) {
                newSize = targetSize;
            }
            this.elementData = Arrays.copyOf(this.elementData, newSize);
        }
    }

    public void add(int index, int v) {
        this.rangeCheckForAdd(index);
        this.ensureCapacityInternal(this.size + 1);
        System.arraycopy(this.elementData, index, this.elementData, index + 1, this.size - index);
        this.elementData[index] = v;
        ++this.size;
    }

    private void rangeCheckForAdd(int arg0) {
        if (arg0 > this.size || arg0 < 0) {
            throw new IndexOutOfBoundsException(new Integer(arg0).toString());
        }
    }

    public int size() {
        return size;
    }

    public int get(int index) {
        return this.elementData[index];
    }

    public int removeIndex(int index) {
        int arg1 = this.elementData[index];
        int arg2 = this.size - index - 1;
        if (arg2 > 0) {
            System.arraycopy(this.elementData, index + 1, this.elementData, index, arg2);
        }

        this.size--;
        return arg1;

    }
    public boolean removeElement(int v) {
        for (int i = 0; i < this.size; ++i) {
            if (v == this.elementData[i]) {
                this.fastRemove(i);
                return true;
            }
        }
        return false;
    }

    private void fastRemove(int index) {
        int arg1 = this.size - index - 1;
        if (arg1 > 0) {
            System.arraycopy(this.elementData, index + 1, this.elementData, index, arg1);
        }
        this.size--;
    }


    public void clear() {
        this.size = 0;
    }

    public int[] getElementData() {
        return elementData;
    }


}
