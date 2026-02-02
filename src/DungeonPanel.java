import javax.swing.*;
import java.awt.*;

public class DungeonPanel extends JPanel {
    private DungeonGenerator generator;
    private int tileSize = 10;

    public DungeonPanel(DungeonGenerator generator) {
        this.generator = generator;
        this.setPreferredSize(new Dimension(generator.getWidth() * tileSize, generator.getHeight() * tileSize));
    }

    public void setGenerator(DungeonGenerator generator) {
        this.generator = generator;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (generator == null) return;

        int[][] map = generator.getMap();
        int width = generator.getWidth();
        int height = generator.getHeight();

        g.setColor(Color.BLACK);
        g.fillRect(0, 0, getWidth(), getHeight());

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (map[x][y] == DungeonGenerator.TILE_WALL) {
                    g.setColor(Color.DARK_GRAY);
                } else {
                    g.setColor(Color.LIGHT_GRAY);
                }
                g.fillRect(x * tileSize, y * tileSize, tileSize, tileSize);
            }
        }
    }
}
