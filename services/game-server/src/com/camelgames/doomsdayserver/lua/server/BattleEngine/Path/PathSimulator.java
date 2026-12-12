package com.camelgames.doomsdayserver.lua.server.BattleEngine.Path;

import com.camelgames.doomsdayserver.lua.server.BattleEngine.Path.PathUtils.PathLeftTop;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Path.PathUtils.PathNode;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Path.PathUtils.PathNodeState;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.Warrior;
import com.camelgames.doomsdayserver.lua.server.BattleEngine.javautils.BattleEngineIntArrayList;

import java.util.ArrayList;
import java.util.List;

public strictfp class PathSimulator {
    public final static int OccupyWeight = 10000;
    public final static int BookWeight = 5000;

    public int rows;
    public int columns;

    public int[] weightMap;
    public PathNode[] nodes;

    public List<PathAgent> agents;
    public BattleEngineIntArrayList openList = new BattleEngineIntArrayList();

    public PathSimulator(int row, int column) {
        this.rows = row;
        this.columns = column;
        this.weightMap = null;
        this.Clear();
    }

    public void Clear() {
        this.openList.clear();
        this.agents = new ArrayList<>();
        this.weightMap = new int[this.rows * this.columns + 1]; //+1主要是lua和java下标开始值不同，为了不改坐标计算代码，在数组长度上做兼容
        this.nodes = new PathNode[this.rows * this.columns + 1]; //+1主要是lua和java下标开始值不同，为了不改坐标计算代码，在数组长度上做兼容
        for (int i = 1; i <= this.rows * this.columns; ++i) {
            this.weightMap[i] = 0;
            this.nodes[i] = new PathNode();
        }
    }
    
    public void Update() {
        for (PathAgent agent: this.agents) {
            agent.Update();
        }
    }
    
    public PathAgent AddAgent(Warrior warrior) {
        PathAgent agent = new PathAgent(this, warrior);
        this.agents.add(agent);
        return agent;
    }
    
    public boolean RemoveAgent(PathAgent agent) {
        return this.agents.remove(agent);
    }

    public void Paint(PathLeftTop leftTop, int width, int height, boolean add, boolean book) {
        for (int i = 0; i <= height - 1; ++i) {
            int row = i + leftTop.top;
            if (row >= 0 && row < this.rows) {
                for (int j = 0; j <= width - 1; ++j) {
                    int column = j + leftTop.left;
                    if (column >= 0 && column < this.columns) {
                        int index = this.GetIndex(row, column) + 1;
                        int weight = book ? BookWeight : OccupyWeight;
                        if (!add) {
                            weight = -weight;
                        }

                        this.weightMap[index] = this.weightMap[index] + weight;

                        if (this.weightMap[index] > OccupyWeight) {
                            this.weightMap[index] = OccupyWeight;
                        } else if (this.weightMap[index] < 0) {
                            this.weightMap[index] = 0;
                        }
                    }
                }
            }
        }
    }

    public boolean GetAvailableSlot(PathAgent agent, PathAgent target, PathLeftTop leftTop) {
        agent.Paint(false);
        
        int left = target.GetLeft() - (agent.attackRange + agent.width);
        int top = target.GetTop() - (agent.attackRange + agent.height);
        int right = target.GetRight() + agent.attackRange;
        int bottom = target.GetBottom() + agent.attackRange;
    
        int minDistance = 0;
        PathLeftTop startLeftTop = agent.leftTop;
    
        for (int column = left; column <=right - 1; column ++) { 
            if (column >= 0 && column + agent.width < this.columns) {     
                for (int row = top; row <=bottom - 1; row++){ 
                    if (row >= 0 && row + agent.height < this.rows) { 
                        int distance = startLeftTop.GetDistance(column, row);
                        if (distance > 0 && (agent.extendRange == null || distance >= agent.extendRange) && (minDistance == 0 || minDistance > distance)) {
                            double weight = this.GetWeightFull(column, row, agent.width, agent.height);
                            if (weight < BookWeight) { 
                                leftTop.SetLeftTop(column, row);
                                minDistance = distance;
                                agent.targetSlotDistance = minDistance;
                            } 
                        } 
                    } 
    
                }
            } 
        }
    
        agent.Paint(true);
        return minDistance > 0;  
    }

    public boolean MoveStraightTo(PathAgent agent, PathAgent targetAgent, Integer size) {
        agent.Paint(false);
    
        if (size == null) {
            size = 1;
        }

        int nextLeft = agent.leftTop.left;
        int nextTop = agent.leftTop.top;
        int left = agent.leftTop.left;
        int top = agent.leftTop.top;
        int disX, disY;
        {
            int [] xy = agent.GetCenterDistance(targetAgent);
            disX = xy[0];
            disY = xy[1];
        }
    
        int ws = 1;
        int hs = 1;
    
        if (disX == 0 && disY == 0) {
            agent.Paint(true);
            return false;
        } else {
            int absDisX = Math.abs(disX);
            int absDisY = Math.abs(disY);
    
            if (absDisX < absDisY) {
                nextTop = (disY > 0) ? top + 1 : top - 1;
                top = (disY > 0) ? top + size : top - size;
                hs = size;
            } else if (absDisY < absDisX) {
                nextLeft = (disX > 0) ? left + 1 : left - 1;
                left = (disX > 0) ? left + size : left - size;
                ws = size;
            } else {
                nextLeft = (disX > 0) ? left + 1 : left - 1;
                nextTop = (disY > 0) ? top + 1 : top - 1;
    
                left = (disX > 0) ? left + size : left - size;
                top = (disY > 0) ? top + size : top - size;
                ws = size;
                hs = size;
            }
        }

        if (agent.isFly) {
            agent.SetNextStep(nextLeft, nextTop);
            return true;
        }
        int weight = this.GetWeightFull(left, top, ws * agent.width, hs * agent.height);
    
        agent.Paint(true);
    
        if (weight < OccupyWeight) {
            agent.SetNextStep(nextLeft, nextTop);
            //            agent.warrior.battleManager
            //                    .PrintDebugStringToFile(agent.warrior.wtype.id() + " MoveStraightTo " + nextLeft + "," + nextTop + "   weight:" + weight + "  \n");
            return true;
        }
    
        return false;
    }

    public static final int MaxCloseCount = 2000;

    public List<Integer> GetPath(PathAgent agent, PathLeftTop targetLeftTop) {
        List<Integer> result = new ArrayList<>();
        PathLeftTop fromLeftTop = agent.leftTop;
        int fromIndex = this.GetIndex(fromLeftTop.top, fromLeftTop.left);
        int nodeIndex = fromIndex;
    
        if (fromIndex < 0 || fromIndex >= this.nodes.length - 1) { //Lua下标从1开始，nodes数组分配的时候考虑到Java特性特意多分配了1位 
            return result;
        }
        
        int closeCount = 0;
        
        agent.Paint(false);
        
        int width = agent.width;
        int height = agent.height;
        
        this.openList.clear();

        this.openList.add(nodeIndex);
        int targetIndex = this.GetIndex(targetLeftTop.top, targetLeftTop.left);
    
        while (this.openList.size() > 0) { 
            nodeIndex = this.openList.get(0); //Lua下标从1开始
            if (nodeIndex == targetIndex) { 
                break;
            }
            
            this.nodes[nodeIndex + 1].state = PathNodeState.Close;
            this.openList.removeIndex(0); // Lua下标从1开始
            
            closeCount = closeCount + 1;
            
            if (closeCount > MaxCloseCount) { 
                this.openList.clear();
                break;
            }
            
            /*
            -- 0 1 2
            -- 7 X 3
            -- 6 5 4
            */
            this.Process(nodeIndex - this.rows - 1, 
                        width, height, 14, nodeIndex, targetLeftTop);
                        
            this.Process(nodeIndex - 1, 
                        width, height, 10, nodeIndex, targetLeftTop);
                        
            this.Process(nodeIndex + this.rows - 1, 
                        width, height, 14, nodeIndex, targetLeftTop);
                        
            this.Process(nodeIndex + this.rows, 
                        width, height, 10, nodeIndex, targetLeftTop);
                        
            this.Process(nodeIndex + this.rows + 1, 
                        width, height, 14, nodeIndex, targetLeftTop);
                        
            this.Process(nodeIndex + 1, 
                        width, height, 10, nodeIndex, targetLeftTop);
                        
            this.Process(nodeIndex - this.rows + 1, 
                        width, height, 14, nodeIndex, targetLeftTop);
                        
            this.Process(nodeIndex - this.rows, 
                        width, height, 10, nodeIndex, targetLeftTop);
        } 
    
        if (this.openList.size() > 0) {
            int pathIndex = targetIndex;
            while (pathIndex != fromIndex) {
                result.add(0, pathIndex); //Lua下标从1开始
                pathIndex = this.nodes[pathIndex + 1].parentIndex; //TODO: 这里的pathIndex +1 是什么意思？
            }
        }
        
        agent.Paint(true);
        
        for (PathNode node : this.nodes) {
            if (node != null) { //为了和Lua下标计算，nodes多分配了一个下标0的元素，没有初始化
                node.Clear();
            }
        }
        //        if (result.size() > 0) {
        //            agent.warrior.battleManager.PrintPathResult(this, fromIndex, targetIndex, result);
        //        }
        return result;
    }

    public void Process(int nodeIndex, int width, int height, int littleG, int centerNodeIndex, PathLeftTop targetLeftTop) {
        if (nodeIndex < 0 || nodeIndex >= this.nodes.length - 1) { //Lua下标从1开始，所以数组多分配了1 
            return;
        }
        
        PathNode centerNode = this.nodes[centerNodeIndex + 1];
        if (this.nodes[nodeIndex + 1].state != PathNodeState.Close) {
            int left, top;
            {
                int[] leftAndTop = this.GetLeftTop(nodeIndex);
                left = leftAndTop[0];
                top = leftAndTop[1];
            }

            if ((top + height) > this.rows || (left + width) > this.columns) {
                return;
            }
    
            int weight = this.GetWeightFull(left, top, width, height);
            if (weight >= OccupyWeight) {
                return;
            }
            
            int g = centerNode.g + weight + littleG;
            PathNode node = this.nodes[nodeIndex + 1];
            
            boolean add = false;
            if (node.state == PathNodeState.Open) {
                if (node.g > g) {
                    node.Change(centerNodeIndex, g);
                    this.openList.removeElement(nodeIndex); //从openList里面移除nodeIndex这个对象，注意不是下标
                    add = true;
                }
            } else {
//                int h = Math.abs(top - targetLeftTop.top) + 100 * Math.abs(left - targetLeftTop.left);
                int topOff = top - targetLeftTop.top;
                int leftOff = left - targetLeftTop.left;
                int h = topOff * topOff + leftOff * leftOff;
                node.Initiate(centerNodeIndex, h, g);
                add = true;
            }
            
            if (add) {
                node.state = PathNodeState.Open;
                this.nodes[nodeIndex + 1] = node;

                int openListSize = this.openList.size();
                int[] elementData = this.openList.getElementData();
                for (int i = 0; i < openListSize; ++i) {
                    int index = elementData[i] + 1;
                    if (this.nodes[index].f >= node.f) {
                        this.openList.add(i, nodeIndex);
                        add = false;
                        break;
                    }
                }
                
                if (add) {
                    this.openList.add(nodeIndex);
                }
            }
        }
    }
    
    public boolean CanPass(PathAgent agent, int nodeIndex) {
        agent.Paint(false);
        int weight = this.GetWeight(nodeIndex, agent.width, agent.height);
        agent.Paint(true);

        return weight < OccupyWeight;
    }

    public int[] GetLeftTop(int index) {
        int left = index / this.rows;
        int top = index - this.rows * left;
        return new int[] { left, top };
    }

    public int GetIndex(int row, int column) {
        return column * this.rows + row;
    }

    public int GetWeight(int index, int width, int height) {
        int left, top;
        {
            int[] leftAndTop = this.GetLeftTop(index);
            left = leftAndTop[0];
            top = leftAndTop[1];
        }
        return this.GetWeightFull(left, top, width, height);
    }

    public int GetWeightFull(int left, int top, int width, int height) {
        //zhanghua： 在某些边界条件下index可能会有问题，需要上层的某些调用保证正确性
        int maxWeight = this.getWeightMapValue(this.GetIndex(top, left) + 1, OccupyWeight);
        maxWeight = Math.max(maxWeight, getWeightMapValue(this.GetIndex(top + height - 1, left) + 1, OccupyWeight));
        maxWeight = Math.max(maxWeight, getWeightMapValue(this.GetIndex(top + height - 1, left + width - 1) + 1, OccupyWeight));
        maxWeight = Math.max(maxWeight, getWeightMapValue(this.GetIndex(top, left + width - 1) + 1, OccupyWeight));
        return maxWeight;
    }

    /**
     * 这个是java语言新加的，不好实现原来的Lua效果
     * 
     * @param index
     * @param defaultValue
     * @return
     */
    public int getWeightMapValue(int index, int defaultValue) {
        if (index < 1 || index >= this.weightMap.length) {
            return defaultValue;
        }
        return weightMap[index];
    }

}
