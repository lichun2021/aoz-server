package com.camelgames.doomsdayserver.service.path;

import java.util.ArrayList;
import java.util.List;

public class JPSFinder {
    private BigMap map;
    private Int2 targetPos;
    private boolean found;

    private Node[][] nodes;
    private List<Node> openList;

    // 0 1 2
    // 7 X 3
    // 6 5 4
    private Int2[] neighbors = new Int2[8];
    private int neighborCount;

    public JPSFinder(BigMap map) {
        this.map = map;
        nodes = new Node[map.getMapWidth()][map.getMapHeight()];
        openList = new ArrayList<Node>();
    }

    public List<Int2> getPath(Int2 startPos, Int2 targetPos) {
        found = false;
        openList.clear();
        this.targetPos = targetPos;

        Node node = addNode(startPos, startPos, 0);
        openList.add(node);

        while (openList.size() > 0) {
            node = openList.get(openList.size() - 1);
            if (node.pos.equals(targetPos)) {
                break;
            }

            node.closed = true;
            openList.remove(openList.size() - 1);

            Int2 pos = node.pos;
            GetNeighbors(pos, new Int2(pos.x - node.parent.x, pos.y - node.parent.y));
            for (int i = 0; i < neighborCount; i++) {
                Int2 jumpPos = Jump(pos, new Int2(neighbors[i].x - pos.x, neighbors[i].y - pos.y));
                if (jumpPos != null) {
                    AddOpenNode(jumpPos, pos);
                    if (found) {
                        break;
                    }
                }
            }
        }

        List<Int2> path = new ArrayList<Int2>();
        if (openList.size() > 0) {
            // Found!
            Int2 pathIndex = targetPos;
            while (!pathIndex.equals(startPos)) {
                path.add(pathIndex);
                pathIndex = nodes[pathIndex.getX()][pathIndex.getY()].parent;
            }

            path.add(startPos);
            path = getReversedOptimizeList(path);
        }

        return path;
    }

    private List<Int2> getReversedOptimizeList(List<Int2> path) {
        List<Int2> newPath = new ArrayList<Int2>(path.size());
        newPath.add(path.get(path.size() - 1));
        if (path.size() > 2) {
            int preDirection = getDirectionId(path.get(path.size() - 1), path.get(path.size() - 2));

            for (int i = path.size() - 3; i >= 0; --i) {
                Int2 preNode = path.get(i + 1);
                Int2 currentNode = path.get(i);
                int currentDirection = getDirectionId(preNode, currentNode);
                if (preDirection != currentDirection) {
                    newPath.add(preNode);
                    preDirection = currentDirection;
                }
            }
        }
        newPath.add(path.get(0));
        return newPath;
    }

    private int getDirectionId(Int2 node1, Int2 node2) {
        if (node1.x < node2.x) {
            return node1.y < node2.y ? 1: (node1.y == node2.y ? 2 : 3);
        } else if (node1.x == node2.x) {
            return node1.y < node2.y ? 4: 5;
        } else {
            return node1.y < node2.y ? 6: (node1.y == node2.y ? 7 : 8);            
        }
    }

    private List<Integer> HList = new ArrayList<Integer>();

    private void GetNeighbors(Int2 pos, Int2 dir) {
        neighborCount = 0;
        HList.clear();

        // The start point
        if (dir.isZero()) {
            for (int row = -1; row <= 1; row++) {
                for (int column = -1; column <= 1; column++) {
                    if (row == 0 && column == 0) {
                        continue;
                    }
                    Int2 pos2 = new Int2(pos.x + column, pos.y + row);
                    TryAddNeighbor(pos2);
                }
            }
        } else {
            if (dir.x != 0) {
                dir.x = dir.x > 0 ? 1 : -1;
            }

            if (dir.y != 0) {
                dir.y = dir.y > 0 ? 1 : -1;
            }

            if (dir.x != 0 && dir.y != 0) {
                TryAddNeighbor(new Int2(pos.x + dir.x, pos.y));
                TryAddNeighbor(new Int2(pos.x, pos.y + dir.y));
                TryAddNeighbor(new Int2(pos.x + dir.x, pos.y + dir.y));

                // Try add force neighbors
                int blockX = pos.x - dir.x;
                int blockY = pos.y;
                int nx = blockX;
                int ny = blockY + dir.y;
                TryAddForceNeighbor(blockX, blockY, nx, ny);

                blockX = pos.x;
                blockY = pos.y - dir.y;
                nx = blockX + dir.x;
                ny = blockY;
                TryAddForceNeighbor(blockX, blockY, nx, ny);
            } else {
                TryAddNeighbor(new Int2(pos.x + dir.x, pos.y + dir.y));

                // Try add force neighbors
                Int2 blockDir = dir.x != 0 ? new Int2(0, 1) : new Int2(1, 0);
                int blockX = pos.x + blockDir.x;
                int blockY = pos.y + blockDir.y;
                int nx = blockX + dir.x;
                int ny = blockY + dir.y;
                TryAddForceNeighbor(blockX, blockY, nx, ny);

                blockX = pos.x - blockDir.x;
                blockY = pos.y - blockDir.y;
                nx = blockX + dir.x;
                ny = blockY + dir.y;
                TryAddForceNeighbor(blockX, blockY, nx, ny);
            }
        }
    }

    private void TryAddNeighbor(Int2 neighborPos) {
        if (map.isEmpty(neighborPos.x, neighborPos.y)) {
            AddNeighbor(neighborPos);
        }
    }

    private void TryAddForceNeighbor(int blockX, int blockY, int nx, int ny) {
        if (map.isForceNeighbor(blockX, blockY, nx, ny)) {
            AddNeighbor(new Int2(nx, ny));
        }
    }

    private void AddNeighbor(Int2 neighborPos) {
        boolean added = false;
        int h = GetH(neighborPos, targetPos);
        for (int i = 0; i < HList.size(); i++) {
            if (h < HList.get(i)) {
                HList.add(i, h);
                //                for (int j = i; j < neighborCount; j++) {
                //                    neighbors[j + 1] = neighbors[j];
                //                }
                for (int j = neighborCount - 1; j >= i; j--) {
                    neighbors[j + 1] = neighbors[j];
                }

                neighbors[i] = neighborPos;
                added = true;
                break;
            }
        }

        if (!added) {
            HList.add(h);
            neighbors[neighborCount] = neighborPos;
        }

        neighborCount++;
    }

    private Int2 Jump(Int2 pos, Int2 dir) {
        Int2 blockDir1, blockDir2;
        boolean orthogonal = dir.x == 0 || dir.y == 0;
        if (orthogonal) {
            blockDir1 = dir.x != 0 ? new Int2(0, 1) : new Int2(1, 0);
            blockDir2 = new Int2(-blockDir1.x, -blockDir1.y);
        } else {
            blockDir1 = new Int2(dir.x, 0);
            blockDir2 = new Int2(0, dir.y);
        }

        Int2 nextPos = new Int2(pos.x, pos.y);

        while (true) {
            nextPos = new Int2(nextPos.x + dir.x, nextPos.y + dir.y);
            if (nextPos.equals(targetPos)) {
                found = true;
                return nextPos;
            }

            if (!map.isEmpty(nextPos.x, nextPos.y)) {
                return null;
            }

            if (orthogonal) {
                int blockX = nextPos.x + blockDir1.x;
                int blockY = nextPos.y + blockDir1.y;
                int nx = blockX + dir.x;
                int ny = blockY + dir.y;
                if (map.isForceNeighbor(blockX, blockY, nx, ny)) {
                    return nextPos;
                }

                blockX = nextPos.x + blockDir2.x;
                blockY = nextPos.y + blockDir2.y;
                nx = blockX + dir.x;
                ny = blockY + dir.y;
                if (map.isForceNeighbor(blockX, blockY, nx, ny)) {
                    return nextPos;
                }
            } else {
                int blockX = nextPos.x - blockDir1.x;
                int blockY = nextPos.y - blockDir1.y;
                int nx = blockX;
                int ny = blockY + dir.y;
                if (map.isForceNeighbor(blockX, blockY, nx, ny)) {
                    return nextPos;
                }

                blockX = nextPos.x - blockDir2.x;
                blockY = nextPos.y - blockDir2.y;
                nx = blockX + dir.x;
                ny = blockY;
                if (map.isForceNeighbor(blockX, blockY, nx, ny)) {
                    return nextPos;
                }

                TryJumpOrthogonal(pos, nextPos, blockDir1);
                TryJumpOrthogonal(pos, nextPos, blockDir2);
            }
        }
    }

    private void TryJumpOrthogonal(Int2 parentPos, Int2 nextPos, Int2 dir) {
        Int2 jumpPos = Jump(nextPos, dir);
        if (jumpPos != null) {
            if (nodes[nextPos.x][nextPos.y] == null) {
                int g = GetG(nextPos, parentPos);
                addNode(nextPos, parentPos, g);
            }

            AddOpenNode(jumpPos, nextPos);
        }
    }

    private Node addNode(Int2 pos, Int2 parent, int g) {
        Node node = new Node(pos);
        nodes[pos.getX()][pos.getY()] = node;
        node.Initiate(parent, GetH(pos, targetPos), g);
        return node;
    }

    private void AddOpenNode(Int2 pos, Int2 parent) {
        Node node = nodes[pos.x][pos.y];
        if (node != null && node.closed) {
            return;
        }

        int g = GetG(pos, parent);
        if (node == null || (node.index == -1 && node.G > g)) {
            node = addNode(pos, parent, g);

            InsertOpenList(0, openList.size(), node);
            for (int i = node.index + 1; i < openList.size(); i++) {
                openList.get(i).index = i;
            }
        } else {
            if (node.G > g) {
                node.Change(parent, g);
                openList.remove(node.index);

                int start = node.index;
                InsertOpenList(start, openList.size(), node);
                for (int i = start; i < node.index; i++) {
                    openList.get(i).index = i;
                }
            }
        }
    }

    private void InsertOpenList(int start, int end, Node node) {
        while (start < end) {
            int middle = start + (end - start) / 2;
            Node item = openList.get(middle);
            if (item.F >= node.F) {
                start = middle + 1;
            } else {
                end = middle;
            }
        }

        openList.add(start, node);
        node.index = start;
    }

    private int GetH(Int2 pos0, Int2 pos1) {
        int deltaX = Math.abs(pos0.x - pos1.x);
        int deltaY = Math.abs(pos0.y - pos1.y);
        if (deltaX > deltaY) {
            return 14 * deltaY + 10 * (deltaX - deltaY);
        } else {
            return 14 * deltaX + 10 * (deltaY - deltaX);
        }
    }

    private int GetG(Int2 pos, Int2 parent) {
        Node parentNode = nodes[parent.x][parent.y];
        int g = parentNode.G;
        Int2 v = new Int2(parent.x - pos.x, parent.y - pos.y);
        if (v.x != 0 && v.y != 0) {
            g += 14 * Math.abs(v.x);
        } else {
            g += 10 * Math.max(Math.abs(v.x), Math.abs(v.y));
        }
        g += 1;//1 表示中间点的权重，加这个参数主要用来减少中间点数目
        return g;
    }

}

class Node {
    public boolean closed;
    public Int2 parent;
    //G应该指的是从start到当前Node的距离
    //h指的是从当前Node到target的估值
    //F=G+h 就是整个节点的评估函数
    public int F, G;

    public Int2 pos;
    public int index = -1;

    public Node(Int2 pos) {
        this.pos = pos;
    }

    public void Initiate(Int2 parent, int h, int g) {
        this.parent = new Int2(parent.x, parent.y);
        this.G = g;
        this.F = h + g;
        //        System.out.println(this.toString());
    }

    public void Change(Int2 parentIndex, int g) {
        int h = F - G;
        Initiate(parentIndex, h, g);
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Pos:").append(pos).append("\n");
        sb.append("Parent:").append(parent).append("\n");
        sb.append("F");
        sb.append(F);
        sb.append("\n");
        sb.append("G");
        sb.append(G);
        sb.append("\n");
        sb.append("H");
        sb.append(F - G);
        sb.append("\n");
        return sb.toString();
    }
}
