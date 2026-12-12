import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

public class MapComparetor {

    private static final int width = 1200;
    private static final int height = 1200;

    public static void main(String[] args) throws IOException {
        String f1 = "mapServer.txt";
        String f2 = "mapServerOld.txt";
        byte[][] m1 = readDataFromFile(f1);
        byte[][] m2 = readDataFromFile(f2);
        boolean r = compare(m1, m2);
        System.out.println(r ? "老地图" + f2 + "的可使用地块在新地图" + f1 + "都可以使用" : "老地图" + f2 + "的部分地块在新地图" + f1 + "无法使用");
    }

    private static boolean compare(byte[][] m1, byte[][] m2) {
        boolean r = true;
        for (int y = 0; y < height; ++y) {
            for (int x = 0; x < width; ++x) {
                if (m1[y][x] > m2[y][x] && m1[y][x] > 1) {
                    System.out.println("坐标 x=" + x + ",y=" + y + " 发生了有影响的变化，由" + toString(m2[y][x]) + " 变成了" + toString(m1[y][x]));
                    r = false;
                }
            }
        }
        return r;
    }

    private static String toString(byte b) {
        switch (b) {
        case 0:
            return "空地";
        case 1:
            return "装饰物";
        case 2:
            return "道路";
        case 3:
            return "障碍物";
        default:
            return "未定义";
        }
    }

    private static byte[][] readDataFromFile(String fileName) throws IOException {
        File file = new File(fileName);
        if (!file.isDirectory() && file.exists()) {
            byte[][] mapData = new byte[height][width];
            BufferedReader br = new BufferedReader(new FileReader(fileName));
            int y = 0;
            for (String line = br.readLine(); line != null; line = br.readLine()) {
                String[] lineDataStr = line.split(",");
                if (lineDataStr.length != width) {
                    System.out.println("文件 " + fileName + "内部格式错误!");
                    System.exit(0);
                }
                for (int x = 0; x < lineDataStr.length; x++) {
                    mapData[y][x] = (byte) Integer.parseInt(lineDataStr[x]);
                }
                y++;
            }
            br.close();
            if (y != height) {
                System.out.println("文件 " + fileName + "内部格式错误!");
                System.exit(0);
            }
            return mapData;
        } else {
            System.out.println("文件 " + fileName + "不存在!");
            System.exit(1);
        }
        return null;
    }

}
