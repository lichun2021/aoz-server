package com.camelgames.doomsdayserver.lua.server.BattleEngine.Path;

import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleGlobal.DWarriorType;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.BattleHelper;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Path.PathUtils.PathLeftTop;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior;

import java.util.ArrayList;
import java.util.List;

public strictfp class PathAgent {
    public final static int MaxWaitCount = 2;
    public final static int MaxProcess = 1000;
    public final static int FrameProcess = MaxProcess / BattleHelper.FPS;

    public PathSimulator manager;
    public Warrior warrior;

    public int distanceX;
    public int distanceY;
    public int width;
    public int height;
    public int attackRange;
    public int speed;
    public double speedScale;
    public double interpolateX;
    public double interpolateY;

    public PathLeftTop leftTop;
    public PathLeftTop nextLeftTop;
    public PathLeftTop targetLeftTop;

    public List<Integer> path;
    public int moveStateIndex;
    public double process;
    public boolean running;
    public PathAgent targetAgent = null;
    public boolean isMoveStraight;

    public Integer extendRange;
    public int targetSlotDistance;
    public boolean dead;
    public boolean locked;
    public Double checkNextMargin;
    public boolean isFly;

    public PathAgent(PathSimulator manager, Warrior warrior) {
        this.manager = manager;
        this.warrior = warrior;

        boolean isAttackSide = warrior.IsAttackSide();
        this.distanceX = 0;
        this.distanceY = isAttackSide ? 1 : -1;

        this.width = BattleHelper.EngineToPath(this.warrior.halfSize) * 2;
        this.height = BattleHelper.EngineToPath(this.warrior.halfSize) * 2;
        this.attackRange = BattleHelper.EngineToPath(this.warrior.attackRange);
        this.speed = BattleHelper.EngineToPath(this.warrior.defaultSpeed);
        this.speedScale = 1;
        
        this.interpolateX = 0;
        this.interpolateY = 0;
        
        this.leftTop = new PathLeftTop();
        this.nextLeftTop = new PathLeftTop();
        this.targetLeftTop = new PathLeftTop();
        path = new ArrayList<>();
        this.moveStateIndex = 0;
        this.isFly = this.warrior.wtype == DWarriorType.WarPlane;
    }

    public void Initiate() {
        int left = BattleHelper.EngineToPath(this.warrior.x) - this.width / 2;
        int top = BattleHelper.EngineToPath(this.warrior.y) - this.height / 2;
        this.leftTop.SetLeftTop(left, top);
        this.process = 0;
        InterpolateLeftTop(this.leftTop.left, this.leftTop.top);
        Paint(true);
    }

    public int GetX() {
        return (this.running ? this.nextLeftTop.left : this.leftTop.left) + this.width / 2;
    }

    public int GetY() {
        return (this.running ? this.nextLeftTop.top : this.leftTop.top) + this.height / 2;
    }
    
    public int GetLeft() {
        return (this.running ? this.nextLeftTop.left : this.leftTop.left);
    }
    
    public int GetRight() {
        return (this.running ? this.nextLeftTop.left : this.leftTop.left) + this.width;
    }
    
    public int GetTop() {
        return (this.running ? this.nextLeftTop.top : this.leftTop.top);
    }
    
    public int GetBottom() {
        return (this.running ? this.nextLeftTop.top : this.leftTop.top) + this.height;
    }

    public boolean Run() {
        if (this.running) {
            return true;
        }
        if (this.targetAgent == null) {
            return true;
        }
        
        if (path.size() > 0) {
            if (this.manager.CanPass(this, this.path.get(0))) { //注意一下这里的坐标是0不是1，Lua下标从1开始
                this.MoveNextStep();
                return true;
            }
            ClearPath();
        }
        
        if (this.isMoveStraight || this.manager.MoveStraightTo(this, this.targetAgent, null)) {
            this.StartNextStep();
            this.isMoveStraight = false;
            return true;
        }

        if (this.manager.GetAvailableSlot(this, this.targetAgent, this.targetLeftTop)) {
            this.path = this.manager.GetPath(this, this.targetLeftTop);
            if (this.path.size() > 0) {
                this.Book(true);
                this.MoveNextStep();
                if (this.extendRange != null) {
                    this.extendRange = this.extendRange - 4;
                    if (this.extendRange <= 4) {
                        this.extendRange = null;
                    }
                }
                if (this.warrior.onlyOneTarget) {
                    this.checkNextMargin = 40d;
                } else {
                    this.checkNextMargin = null;
                }
                
                return true;
            } else {
                if (this.warrior.onlyOneTarget) {
                    if (this.extendRange == null) {
                        this.extendRange = this.targetSlotDistance + 2;
                    } else {
                        this.extendRange = this.extendRange + 4;
                    }
                }
            }
        }
        return false;
    }

    public void CheckCleanPath() {
        if (this.targetAgent != null && this.manager.MoveStraightTo(this, this.targetAgent, 6)) {
            this.isMoveStraight = true;
            this.ClearPath();
        } else if (this.path.size() < 1 || !this.manager.CanPass(this, this.path.get(0))) { //Lua下标从1开始
            this.isMoveStraight = false;
            this.ClearPath();
            if (this.targetAgent != null) {
                if (this.manager.MoveStraightTo(this, this.targetAgent, null)) {
                    this.isMoveStraight = true;
                }
            }
        }
    }

    public boolean HasTarget() {
        return this.targetAgent != null && !this.targetAgent.dead;
    }

    public void MoveNextStep() {
        int nextIndex = this.path.get(0); //Lua下标从1开始
        if (this.path.size() == 1) {
            this.ClearPath();
        } else {
            this.path.remove(0); //Lua下标从1开始
        }
        int[] list = this.manager.GetLeftTop(nextIndex);
        int left = list[0];
        int top = list[1];
        this.SetNextStep(left, top);
        this.StartNextStep();
    }

    public void SetNextStep(int left, int top) {
        this.nextLeftTop.left = left;
        this.nextLeftTop.top = top;
    }

    public void StartNextStep() {
        this.process = 0;
        this.running = true;

        this.Paint(false);
        this.PaintNext(true);
        int disX = this.nextLeftTop.left - this.leftTop.left;
        int disY = this.nextLeftTop.top - this.leftTop.top;

        this.warrior.onDirectionUpdate.Handle(disX, disY);
        this.speedScale = (disX != 0 && disY != 0) ? 0.75 : 1;
    }

    public int[] GetCenterDistance(PathAgent targetAgent) {
        return new int[] { targetAgent.GetX() - this.GetX(), targetAgent.GetY() - this.GetY() };
    }
    
    public int[] GetDistance(PathAgent targetAgent) {
        PathLeftTop targetLeftTop = targetAgent.running ? targetAgent.nextLeftTop : targetAgent.leftTop;

        int distanceX = targetLeftTop.left - this.leftTop.left;
        if (distanceX > 0) {
            distanceX = distanceX - this.width - this.attackRange;
            if (distanceX < 0) {
                distanceX = 0;
            }
        } else if (distanceX < 0) {
            distanceX = distanceX + targetAgent.width + this.attackRange;
            if (distanceX > 0) {
                distanceX = 0;
            }
        }

        int distanceY = targetLeftTop.top - this.leftTop.top;
        if (distanceY > 0) {
            distanceY = distanceY - this.height - this.attackRange;
            if (distanceY < 0) {
                distanceY = 0;
            }
        } else if (distanceY < 0) {
            distanceY = distanceY + targetAgent.height + this.attackRange;
            if (distanceY > 0) {
                distanceY = 0;
            }
        }
        return new int[] { distanceX, distanceY };
    }

    public void Update() {
        if (this.locked) {
            return;
        }

        if (this.running) {
            if (this.process < MaxProcess) {
                this.process = this.process + this.speed * FrameProcess * this.speedScale * this.warrior.buff_speed;
                if (this.process >= MaxProcess) {
                    this.Finish();
                } else {
                    double rate = this.process / MaxProcess;
                    this.InterpolateLeftTop(
                            this.leftTop.left + (this.nextLeftTop.left - this.leftTop.left) * rate,
                            this.leftTop.top + (this.nextLeftTop.top - this.leftTop.top) * rate);
                }
            }
            this.moveStateIndex = this.moveStateIndex + 1;
        } else {
            if (this.targetAgent != null &&  this.targetAgent.dead) {
                this.ChangeTarget(null);
                this.locked = true;
                return;
            }
    
            if (this.targetAgent == null){
                this.nextLeftTop.SetLeftTop(this.leftTop.left + 1, this.leftTop.top);
                this.StartNextStep();
                return;
            }
    
            if (this.path.size() > 0) {
                if (this.manager.CanPass(this, this.path.get(0))) { //Lua下标从1开始
                    this.MoveNextStep();
                } else { 
                    this.locked = true;
                }
            } else {
                if (this.manager.MoveStraightTo(this, this.targetAgent, null)) {
                    this.StartNextStep();
                } else {
                    this.locked = true;
                }
            }
        }
    }
    
    public void Paint(boolean add) {
        if (this.isFly) {
            return;
        }
        this.manager.Paint(this.leftTop, this.width, this.height, add, false);
    }

    public void PaintNext(boolean add) {
        if (this.isFly) {
            return;
        }
        this.manager.Paint(this.nextLeftTop, this.width, this.height, add, false);
    }

    public void Book(boolean add) {
        if (this.isFly) {
            return;
        }
        this.manager.Paint(this.targetLeftTop, this.width, this.height, add, true);
    }

    public void Finish() {
        this.running = false;
        this.process = 0;
        this.leftTop.Set(this.nextLeftTop);
        this.InterpolateLeftTop(this.leftTop.left, this.leftTop.top);
    }

    public void InterpolateLeftTop(double left, double top) {
        this.interpolateX = left + 0.5d * this.width;
        this.interpolateY = top + 0.5d * this.height;
    }

    public void SetTarget(PathAgent toAgent) {
        if (toAgent != null && toAgent.dead) {
            toAgent = null;
        }

        if (this.targetAgent != toAgent) {
            this.ChangeTarget(toAgent);
        }
    }

    public void ChangeTarget(PathAgent targetAgent) {
        this.targetAgent = targetAgent;
        this.isMoveStraight = false;
        this.ClearPath();
    }

    public void Remove() {
        if (this.manager.RemoveAgent(this)) {
            if (this.running) {
                this.PaintNext(false);
            } else {
                this.Paint(false);
            }
            this.ClearPath();
        }
        this.dead = true;
    }

    public void StopMove() {
        if (this.running) {
            this.PaintNext(false);
            this.Paint(true);
        }
        this.process = 0;
        this.ClearPath();
        this.running = false;
        this.locked = true;
    }

    public void ClearPath() {
        if (this.path.size() > 0) {
            this.Book(false);
            this.path = new ArrayList<>();
        }
        this.moveStateIndex = 0;
    }
    
}
