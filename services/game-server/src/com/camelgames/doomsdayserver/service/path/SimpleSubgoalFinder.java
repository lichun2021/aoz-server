package com.camelgames.doomsdayserver.service.path;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

import com.google.common.collect.Lists;

public class SimpleSubgoalFinder {
    private SubgoalMap subgoalMap;
    private Map<Integer, int[]> addMap;
    Map<Integer, Node> nodeMap = new HashMap<Integer, SimpleSubgoalFinder.Node>();
    PriorityQueue<Node> openQueue = new PriorityQueue<SimpleSubgoalFinder.Node>();

    public SimpleSubgoalFinder(SubgoalMap subgoalMap) {
        this.subgoalMap = subgoalMap;
    }

    public List<Int2> getDirectPath(Int2 startPos, Int2 targetPos) {
        Int2 middlePos = new Int2(-1, -1);
        if (tryDirectPath(startPos, targetPos, middlePos)) {
            List<Int2> result = new ArrayList<Int2>();
            result.add(startPos);
            if (middlePos.x >= 0) {
                result.add(middlePos);
            }
            result.add(targetPos);
            return result;
        } else {
            return null;
        }
    }

    public List<Int2> getPath(Int2 startPos, Int2 targetPos) {
        List<Int2> path = getDirectPath(startPos, targetPos);
        if (path != null) {
            return path;
        }
        List<Integer> abstractPath = findAbstractPath(startPos, targetPos);
        if (abstractPath == null) {
            return null;
        } else {
            return restoreAbstractPath(abstractPath);
        }
    }

    private List<Int2> restoreAbstractPath(List<Integer> abstractPath) {
        List<Int2> r = new ArrayList<Int2>();
        Int2 preNode = null;
        for (int nodeId : abstractPath) {
            Int2 node = new Int2(subgoalMap.toX(nodeId), subgoalMap.toY(nodeId));
            if (preNode == null) {
                r.add(node);
            } else {
                int[] direction = subgoalMap.getDirection(preNode.x, preNode.y, node.x, node.y);
                if (direction.length == 1) {
                    r.add(node);
                } else {
                    int dx = Math.abs(node.x - preNode.x);
                    int dy = Math.abs(node.y - preNode.y);
                    int diagonal = Math.min(dx, dy); //斜线需要走的距离
                    Int2 middlePos = new Int2(0, 0);

                    middlePos.x = preNode.x + diagonal * SubgoalMap.directionX[direction[0]];
                    middlePos.y = preNode.y + diagonal * SubgoalMap.directionY[direction[0]];
                    r.add(middlePos);
                    r.add(node);
                    if (!subgoalMap.checkPath(r)) {
                        System.out.println("????");
                    }
                }
            }
            preNode = node;
        }
        return reduceTurnpointPath(r);
    }

    public List<Int2> reduceTurnpointPath(List<Int2> path) {
        if (path.size() <= 3) {
            return path;
        }

        List<Int2> r = Lists.newArrayList();
        List<Int2> waitPath = Lists.newArrayList();
        List<Integer> waitDirection = Lists.newArrayList();
        waitPath.add(path.get(0));
        waitPath.add(path.get(1));
        waitDirection.add(subgoalMap.getDirection(path.get(0).x, path.get(0).y, path.get(1).x, path.get(1).y)[0]);
        for (int i = 2; i < path.size(); ++i) {
            Int2 lastNode = waitPath.get(waitPath.size() - 1);
            int lastDirection = waitDirection.get(waitDirection.size() - 1);

            Int2 node = path.get(i);
            int direction = subgoalMap.getDirection(lastNode.x, lastNode.y, node.x, node.y)[0];
            if (lastDirection == direction) {
                waitPath.set(waitPath.size() - 1, node);
            } else if (waitDirection.size() == 1) {
                waitPath.add(node);
                waitDirection.add(direction);
            } else {
                if (direction != waitDirection.get(waitDirection.size() - 2)) {
                    List<Int2> shrinkList = shrink(waitPath, waitDirection);
                    r.addAll(shrinkList);
                }

                waitPath.add(node);
                waitDirection.add(direction);
            }
        }

        if (waitDirection.size() > 2) {
            r.addAll(shrink(waitPath, waitDirection));
        }
        r.addAll(waitPath);
        return r;
    }

    private List<Int2> shrink(List<Int2> waitPath, List<Integer> waitDirection) {
        if (waitPath.size() < 3) {
            return new ArrayList<Int2>();
        }

        //        List<Int2> oldWaitPath = new ArrayList<Int2>(waitPath);
        List<Int2> r = new ArrayList<Int2>();
        while (waitPath.size() > 3) {
            Int2 head = waitPath.get(0);
            boolean find = false;
            for (int i = waitPath.size() - 1; i >= 3; --i) {
                Int2 tail = waitPath.get(i);
                Int2 middle = new Int2(-1, -1);
                if (tryDirectPath(head, tail, middle)) {
                    for (int j = 0; j < i; ++j) {
                        waitPath.remove(0);
                    }
                    if (middle.x >= 0) {
                        waitPath.add(0, middle);
                    }
                    r.add(head);
                    find = true;
                    break;
                }
            }
            if (!find) {
                r.add(waitPath.remove(0));
            }
        }
        if (waitPath.size() == 3) {
            r.add(waitPath.remove(0));
        }
        int[] directions = subgoalMap.getDirection(waitPath.get(0).x, waitPath.get(0).y, waitPath.get(1).x, waitPath.get(1).y);
        waitDirection.clear();
        waitDirection.add(directions[0]);
        return r;
    }

    private List<Integer> findAbstractPath(Int2 startPos, Int2 targetPos) {
        addMap = new HashMap<Integer, int[]>();
        if (!connectToGraph(targetPos.x, targetPos.y, true) || !connectToGraph(startPos.x, startPos.y, false)) {
            return null;
        }
        
        int targetNodeId = subgoalMap.toId(targetPos.x, targetPos.y);
        int startNodeId = subgoalMap.toId(startPos.x, startPos.y);
        Node startNode = new Node(startNodeId);
        nodeMap.put(startNodeId, startNode);
        openQueue.add(startNode);
        Node targetNode = null;
        while (!openQueue.isEmpty()) {
            Node node = openQueue.poll();
            node.closed = true;
            if (node.id == targetNodeId) {
                targetNode = node;
                break;
            }
            int[] edges = subgoalMap.getEdgeList(node.id);
            if (edges != null && edges.length > 0) {
                expand(node, edges, targetPos);
            }
            if (addMap.containsKey(node.id)) {
                expand(node, addMap.get(node.id), targetPos);
            }
        }
        
        if (targetNode != null) {
            List<Integer> r = new LinkedList<Integer>();
            for (Node n = targetNode; n != null; n = n.parentNode) {
                r.add(0, n.id);
            }
            return r;
        } else {
            return null;            
        }
    }

    private void expand(Node parent, int[] edges, Int2 targetPos) {
        int parentX = subgoalMap.toX(parent.id);
        int parentY = subgoalMap.toY(parent.id);
        for (int id : edges) {
            Node node = nodeMap.get(id);
            if (node != null && node.closed) {
                continue;
            } else if (node == null) {
                node = new Node(id);
                int nodeX = subgoalMap.toX(id);
                int nodeY = subgoalMap.toY(id);
                int h = getHeuristicDistance(nodeX, nodeY, targetPos.x, targetPos.y);
                int g = parent.G + SubgoalMap.getDistance(parentX, parentY, nodeX, nodeY);
                node.Initiate(parent, h, g);
                nodeMap.put(id, node);
                openQueue.add(node);
            } else {
                int nodeX = subgoalMap.toX(id);
                int nodeY = subgoalMap.toY(id);
                int g = parent.G + SubgoalMap.getDistance(parentX, parentY, nodeX, nodeY);
                if (node.G > g) {
                    node.Change(parent, g);
                }

                //openQueue因为涉及到排序问题，所以需要先remove在add
                openQueue.remove(node);
                openQueue.add(node);
            }
        }
    }

    private int getHeuristicDistance(int x1, int y1, int x2, int y2) {
        return SubgoalMap.getDistance(x1, y1, x2, y2);
    }

    private boolean connectToGraph(int x, int y, boolean target) {
        int nodeId = subgoalMap.toId(x, y);
        int[] edges = subgoalMap.getEdgeList(nodeId);
        if (edges != null) {
            return edges.length > 0;
        }
        int[] addEdges = subgoalMap.getDirectHReachable(x, y);
        if (addEdges != null && addEdges.length > 0) {
            if (target) {
                for (int oldSubgoal : addEdges) {
                    addMap.put(oldSubgoal, new int[] { nodeId });
                }
            } else {
                addMap.put(nodeId, addEdges);
            }
            return true;
        } else {
            return false;
        }
    }

    private boolean tryDirectPath(Int2 startPos, Int2 targetPos, Int2 middlePos) {
        int[] direction = subgoalMap.getDirection(startPos.x, startPos.y, targetPos.x, targetPos.y);
        if (direction.length == 0) {
            return false;
        } else if (direction.length == 1) { //通过一个方向可以直接到达
            int dx = Math.max(Math.abs(targetPos.x - startPos.x), Math.abs(targetPos.y - startPos.y));
            if (subgoalMap.checkClearance(startPos.x, startPos.y, direction[0], dx)) {
                middlePos.x = middlePos.y = -1;
                return true;
            } else {
                return false;
            }
        } else { //需要经过两个方向组合才能到达
            int dx = Math.abs(targetPos.x - startPos.x);
            int dy = Math.abs(targetPos.y - startPos.y);
            int diagonal = Math.min(dx, dy); //斜线需要走的距离
            int cardinal = Math.max(dx, dy) - diagonal; //直线需要走的距离
            int diagonalDirection = direction[0];
            int cardinalDirection = direction[1];

            boolean find = false;
            if (subgoalMap.getClearance(startPos.x, startPos.y, diagonalDirection) >= diagonal) {
                middlePos.x = startPos.x + SubgoalMap.directionX[diagonalDirection] * diagonal;
                middlePos.y = startPos.y + SubgoalMap.directionY[diagonalDirection] * diagonal;
                find = subgoalMap.getClearance(middlePos.x, middlePos.y, cardinalDirection) >= cardinal;
            }
            if (!find && subgoalMap.getClearance(startPos.x, startPos.y, cardinalDirection) >= cardinal) {
                middlePos.x = startPos.x + SubgoalMap.directionX[cardinalDirection] * cardinal;
                middlePos.y = startPos.y + SubgoalMap.directionY[cardinalDirection] * cardinal;
                find = subgoalMap.getClearance(middlePos.x, middlePos.y, diagonalDirection) >= diagonal;
            }
            return find;
        }
    }

    class Node implements Comparable<Node> {
        public boolean closed;
        public Node parentNode;
        //G应该指的是从start到当前Node的距离
        //h指的是从当前Node到target的估值
        //F=G+h 就是整个节点的评估函数
        public int F, G;

        public int id;

        public Node(int id) {
            this.id = id;
            this.parentNode = null;
            closed = false;
        }

        public void Initiate(Node parent, int h, int g) {
            this.parentNode = parent;
            this.G = g;
            this.F = h + g;
        }

        public void Change(Node parent, int g) {
            int h = F - G;
            Initiate(parent, h, g);
        }

        @Override
        public int compareTo(Node o) {
            if (this.F < o.F) {
                return -1;
            } else if (this.F > o.F) {
                return 1;
            }
            if (this.G > o.G) {
                return -1;
            } else if (this.G < o.G) {
                return 1;
            } else if (this.id < o.id) {
                return -1;
            } else if (this.id > o.id) {
                return 1;
            } else {
                return 0;
            }
        }
    }

}

