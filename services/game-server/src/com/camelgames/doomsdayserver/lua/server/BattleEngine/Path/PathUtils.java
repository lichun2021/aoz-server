package com.camelgames.doomsdayserver.lua.server.BattleEngine.Path;

import com.camelgames.GameEnum;
import com.camelgames.IdEnum;

public strictfp class PathUtils {
    public static enum PathNodeState implements GameEnum {
        Normal(1),
        Close(2),
        Open(3);

        static {
            IdEnum.check(PathNodeState.class);
        }

        private final int id;

        private PathNodeState(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return this.id;
        }
    }

    public strictfp static class PathNode {
        public int parentIndex;
        public int h;
        public int g;
        public int f;
        public PathNodeState state;

        public PathNode() {
            this.Clear();
        }

        public void Initiate(int parentIndex, int h, int g) {
            this.parentIndex = parentIndex;
            this.h = h;
            this.g = g;
            this.f = this.h + this.g;
        }
        
        public void Change(int parentIndex, int g) {
            this.parentIndex = parentIndex;
            this.g = g;
            this.f = this.g + this.h;
        }
        
        public void Clear() {
            this.state = PathNodeState.Normal;
            this.parentIndex = 0;
            this.f = 0;
            this.h = 0;
            this.g = 0;
        }
    }

    public strictfp static class PathLeftTop {
        public int left;
        public int top;

        public void SetLeftTop(int left, int top) {
            this.left = left;
            this.top = top;
        }

        public void Set(PathLeftTop other) {
            this.left = other.left;
            this.top = other.top;
        }

        public int GetDistance(int left, int top) {
            return Math.abs(this.left - left) + Math.abs(this.top - top);
        }
    }

}
