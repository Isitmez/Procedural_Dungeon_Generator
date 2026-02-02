import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DungeonGenerator {
    public static final int TILE_WALL = 0;
    public static final int TILE_FLOOR = 1;

    private int width;
    private int height;
    private int[][] map;
    private Random random;

    public DungeonGenerator(int width, int height) {
        this.width = width;
        this.height = height;
        this.map = new int[width][height];
        this.random = new Random();
    }

    public int[][] getMap() {
        return map;
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }

    public void generate() {
        // Reset map to walls
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                map[x][y] = TILE_WALL;
            }
        }

        Leaf root = new Leaf(0, 0, width, height);
        List<Leaf> leaves = new ArrayList<>();
        leaves.add(root);

        boolean didSplit = true;
        while (didSplit) {
            didSplit = false;
            List<Leaf> newLeaves = new ArrayList<>();
            for (Leaf l : leaves) {
                if (l.leftChild == null && l.rightChild == null) {
                    // Try to split
                    if (l.width > 20 || l.height > 20 || random.nextDouble() > 0.25) {
                        if (l.split()) {
                            newLeaves.add(l.leftChild);
                            newLeaves.add(l.rightChild);
                            didSplit = true;
                        }
                    }
                }
            }
            leaves.addAll(newLeaves);
        }

        root.createRooms(this);
    }

    public void setTile(int x, int y, int type) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            map[x][y] = type;
        }
    }

    private class Leaf {
        int x, y, width, height;
        Leaf leftChild, rightChild;
        Rectangle room;
        private Random rand = new Random();

        public Leaf(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        public boolean split() {
            if (leftChild != null || rightChild != null) return false; // Already split

            boolean splitH = rand.nextBoolean();
            if (width > height && width / height >= 1.25) splitH = false;
            else if (height > width && height / width >= 1.25) splitH = true;

            int max = (splitH ? height : width) - 10; // Min room size roughly
            if (max < 10) return false; 

            int split = 5 + rand.nextInt(max - 5); 

            if (splitH) {
                leftChild = new Leaf(x, y, width, split);
                rightChild = new Leaf(x, y + split, width, height - split);
            } else {
                leftChild = new Leaf(x, y, split, height);
                rightChild = new Leaf(x + split, y, width - split, height);
            }
            return true;
        }

        public void createRooms(DungeonGenerator dungeon) {
            if (leftChild != null || rightChild != null) {
                if (leftChild != null) leftChild.createRooms(dungeon);
                if (rightChild != null) rightChild.createRooms(dungeon);
                if (leftChild != null && rightChild != null) {
                    createHall(leftChild.getRoom(), rightChild.getRoom(), dungeon);
                }
            } else {
                // Ensure the leaf is large enough to hold a room
                if (width <= 5 || height <= 5) return;

                int roomWidth = Math.max(3, 3 + rand.nextInt(width - 5));
                int roomHeight = Math.max(3, 3 + rand.nextInt(height - 5));
                
                int xBound = width - roomWidth - 1;
                int yBound = height - roomHeight - 1;

                if (xBound <= 0 || yBound <= 0) return; // Should not happen if width/height > 5 but safe check

                int roomX = x + 1 + rand.nextInt(xBound);
                int roomY = y + 1 + rand.nextInt(yBound);
                room = new Rectangle(roomX, roomY, roomWidth, roomHeight);
                
                // Carve room
                for (int i = room.x; i < room.x + room.width; i++) {
                    for (int j = room.y; j < room.y + room.height; j++) {
                        dungeon.setTile(i, j, TILE_FLOOR);
                    }
                }
            }
        }

        public Rectangle getRoom() {
            if (room != null) return room;
            if (leftChild != null && rightChild != null) return rand.nextBoolean() ? leftChild.getRoom() : rightChild.getRoom();
            if (leftChild != null) return leftChild.getRoom();
            if (rightChild != null) return rightChild.getRoom();
            return null;
        }

        private void createHall(Rectangle l, Rectangle r, DungeonGenerator dungeon) {
             if (l == null || r == null) return;
             // Simple corridor connecting centers
             // If we used real BSP corridor logic we'd connect sibling leaves, but connecting random rooms from children works for visual demo
             int x1 = l.x + l.width / 2;
             int y1 = l.y + l.height / 2;
             int x2 = r.x + r.width / 2;
             int y2 = r.y + r.height / 2;

             int w = x2 - x1;
             int h = y2 - y1;

             if (w < 0) {
                 if (h < 0) {
                     if (rand.nextBoolean()) {
                         for (int i = x2; i <= x1; i++) dungeon.setTile(i, y2, TILE_FLOOR);
                         for (int i = y2; i <= y1; i++) dungeon.setTile(x1, i, TILE_FLOOR);
                     } else {
                         for (int i = y2; i <= y1; i++) dungeon.setTile(x2, i, TILE_FLOOR);
                         for (int i = x2; i <= x1; i++) dungeon.setTile(i, y1, TILE_FLOOR);
                     }
                 } else if (h > 0) {
                    if (rand.nextBoolean()) {
                        for (int i = x2; i <= x1; i++) dungeon.setTile(i, y2, TILE_FLOOR);
                        for (int i = y1; i <= y2; i++) dungeon.setTile(x1, i, TILE_FLOOR);
                    } else {
                        for (int i = y1; i <= y2; i++) dungeon.setTile(x2, i, TILE_FLOOR);
                        for (int i = x2; i <= x1; i++) dungeon.setTile(i, y1, TILE_FLOOR);
                    }
                 } else { // h == 0
                    for (int i = x2; i <= x1; i++) dungeon.setTile(i, y2, TILE_FLOOR);
                 }
             } else if (w > 0) {
                 if (h < 0) {
                    if (rand.nextBoolean()) {
                        for (int i = x1; i <= x2; i++) dungeon.setTile(i, y2, TILE_FLOOR);
                        for (int i = y2; i <= y1; i++) dungeon.setTile(x1, i, TILE_FLOOR);
                    } else {
                        for (int i = y2; i <= y1; i++) dungeon.setTile(x2, i, TILE_FLOOR);
                        for (int i = x1; i <= x2; i++) dungeon.setTile(i, y1, TILE_FLOOR);
                    }
                 } else if (h > 0) {
                    if (rand.nextBoolean()) {
                        for (int i = x1; i <= x2; i++) dungeon.setTile(i, y1, TILE_FLOOR);
                        for (int i = y1; i <= y2; i++) dungeon.setTile(x2, i, TILE_FLOOR);
                    } else {
                        for (int i = y1; i <= y2; i++) dungeon.setTile(x1, i, TILE_FLOOR);
                        for (int i = x1; i <= x2; i++) dungeon.setTile(i, y2, TILE_FLOOR);
                    }
                 } else { // h == 0
                    for (int i = x1; i <= x2; i++) dungeon.setTile(i, y1, TILE_FLOOR);
                 }
             } else { // w == 0
                if (h < 0) {
                    for (int i = y2; i <= y1; i++) dungeon.setTile(x2, i, TILE_FLOOR);
                } else if (h > 0) {
                    for (int i = y1; i <= y2; i++) dungeon.setTile(x1, i, TILE_FLOOR);
                }
             }
        }
    }

    private class Rectangle {
        int x, y, width, height;
        Rectangle(int x, int y, int w, int h) { this.x=x; this.y=y; this.width=w; this.height=h; }
    }
}
