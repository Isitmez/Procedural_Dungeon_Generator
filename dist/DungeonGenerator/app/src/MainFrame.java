import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainFrame extends JFrame {
    private DungeonGenerator generator;
    private DungeonPanel panel;

    public MainFrame() {
        setTitle("Procedural Dungeon Generator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        generator = new DungeonGenerator(80, 60); // Grid size 80x60
        generator.generate();

        panel = new DungeonPanel(generator);
        add(panel, BorderLayout.CENTER);

        JButton generateBtn = new JButton("Generate New Dungeon");
        generateBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generator.generate();
                panel.repaint();
            }
        });

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(generateBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}
