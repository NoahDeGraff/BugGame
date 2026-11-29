package bug_colony.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

import bug_colony.application.GameLoop;
import bug_colony.simulation.Simulation;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Locale;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Locale;

/** Main Swing window for the primitive colony visualization. */
public final class GameWindow extends JFrame {

    private final Simulation simulation;
    private final GameLoop gameLoop;
    private final JLabel tickLabel = new JLabel();
    private final JLabel timeLabel = new JLabel();
    private final JLabel antCountLabel = new JLabel();
    private final JLabel simulationStatusLabel = new JLabel();
    private final JButton pauseButton = new JButton("Pause");
    private final WorldPanel worldPanel;
    private final Timer refreshTimer;

    public GameWindow(Simulation simulation, GameLoop gameLoop, Runnable onClose) {
        super("Ant Colony Manager");
        this.simulation = simulation;
        this.gameLoop = gameLoop;

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout(12, 12));
        getContentPane().setBackground(new Color(37, 39, 42));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        worldPanel = new WorldPanel(simulation);
        add(worldPanel, BorderLayout.CENTER);
        add(createSidebar(), BorderLayout.EAST);

        pauseButton.addActionListener(event -> togglePause());
        refreshTimer = new Timer(33, event -> refreshStatus());
        refreshTimer.start();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                refreshTimer.stop();
                onClose.run();
                dispose();
            }
        });

        pack();
        setMinimumSize(new Dimension(900, 650));
        setLocationRelativeTo(null);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout(8, 16));
        sidebar.setPreferredSize(new Dimension(210, 100));
        sidebar.setBackground(new Color(45, 47, 51));
        sidebar.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JLabel title = new JLabel("COLONY STATUS");
        title.setForeground(new Color(235, 235, 230));
        title.setFont(title.getFont().deriveFont(Font.BOLD, 14f));

        JPanel stats = new JPanel(new GridLayout(0, 1, 4, 10));
        stats.setOpaque(false);
        styleStatusLabel(tickLabel);
        styleStatusLabel(timeLabel);
        styleStatusLabel(antCountLabel);
        styleStatusLabel(simulationStatusLabel);
        stats.add(tickLabel);
        stats.add(timeLabel);
        stats.add(antCountLabel);
        stats.add(simulationStatusLabel);

        JPanel controls = new JPanel(new GridLayout(0, 1, 6, 8));
        controls.setOpaque(false);
        JLabel speedLabel = new JLabel("Simulation speed");
        speedLabel.setForeground(new Color(220, 220, 215));
        JComboBox<String> speedBox = new JComboBox<>(new String[]{"0.5x", "1x", "2x", "4x"});
        speedBox.setSelectedItem("1x");
        speedBox.addActionListener(event -> {
            String selected = (String) speedBox.getSelectedItem();
            if (selected != null) {
                gameLoop.setSpeedMultiplier(
                        Double.parseDouble(selected.substring(0, selected.length() - 1))
                );
            }
        });
        controls.add(pauseButton);
        controls.add(speedLabel);
        controls.add(speedBox);

        JCheckBox scentToggle = new JCheckBox("Show scent", true);
        scentToggle.setOpaque(false);
        scentToggle.setForeground(new Color(220, 220, 215));
        scentToggle.addActionListener(
                event -> worldPanel.setScentOverlayVisible(scentToggle.isSelected())
        );
        JLabel scentHint = new JLabel("<html>Click or drag on open<br>tiles to place scent</html>");
        scentHint.setForeground(new Color(170, 170, 165));
        scentHint.setFont(scentHint.getFont().deriveFont(11f));
        controls.add(scentToggle);
        controls.add(scentHint);

        JCheckBox moistureToggle = new JCheckBox("Show soil moisture", false);
        moistureToggle.setOpaque(false);
        moistureToggle.setForeground(new Color(220, 220, 215));
        moistureToggle.addActionListener(
                event -> worldPanel.setMoistureOverlayVisible(moistureToggle.isSelected())
        );
        controls.add(moistureToggle);

        JLabel toolLabel = new JLabel("Brush tool");
        toolLabel.setForeground(new Color(220, 220, 215));
        JComboBox<String> toolBox = new JComboBox<>(new String[]{"Scent", "Water"});
        toolBox.addActionListener(event -> {
            String selected = (String) toolBox.getSelectedItem();
            worldPanel.setActiveTool("Water".equals(selected)
                    ? WorldPanel.Tool.WATER : WorldPanel.Tool.SCENT);
        });
        controls.add(toolLabel);
        controls.add(toolBox);
        JLabel waterHint = new JLabel("<html>Choose Water, then click or drag<br>over soil or the surface</html>");
        waterHint.setForeground(new Color(170, 170, 165));
        waterHint.setFont(waterHint.getFont().deriveFont(11f));
        controls.add(waterHint);

        JLabel legendTitle = new JLabel("TERRAIN");
        legendTitle.setForeground(new Color(235, 235, 230));
        legendTitle.setFont(legendTitle.getFont().deriveFont(Font.BOLD, 12f));
        JPanel legend = new JPanel(new GridLayout(0, 1, 3, 3));
        legend.setOpaque(false);
        addLegendEntry(legend, "Air", new Color(174, 205, 222));
        addLegendEntry(legend, "Surface", new Color(75, 116, 62));
        addLegendEntry(legend, "Soil", new Color(119, 78, 49));
        addLegendEntry(legend, "Chamber", new Color(207, 170, 119));
        addLegendEntry(legend, "Tunnel", new Color(180, 139, 91));
        addLegendEntry(legend, "Rock", new Color(93, 94, 91));
        addLegendEntry(legend, "Water", new Color(54, 112, 166));

        JPanel upper = new JPanel(new BorderLayout(0, 12));
        upper.setOpaque(false);
        upper.add(title, BorderLayout.NORTH);
        upper.add(stats, BorderLayout.CENTER);
        upper.add(controls, BorderLayout.SOUTH);

        JPanel lower = new JPanel(new BorderLayout(0, 8));
        lower.setOpaque(false);
        lower.add(legendTitle, BorderLayout.NORTH);
        lower.add(legend, BorderLayout.CENTER);

        sidebar.add(upper, BorderLayout.NORTH);
        sidebar.add(lower, BorderLayout.CENTER);
        refreshStatus();
        return sidebar;
    }

    private void styleStatusLabel(JLabel label) {
        label.setForeground(new Color(220, 220, 215));
        label.setFont(label.getFont().deriveFont(13f));
    }

    private void addLegendEntry(JPanel panel, String name, Color color) {
        JPanel entry = new JPanel(new BorderLayout(8, 0));
        entry.setOpaque(false);
        JPanel swatch = new JPanel();
        swatch.setBackground(color);
        swatch.setPreferredSize(new Dimension(16, 16));
        JLabel label = new JLabel(name);
        label.setForeground(new Color(220, 220, 215));
        entry.add(swatch, BorderLayout.WEST);
        entry.add(label, BorderLayout.CENTER);
        panel.add(entry);
    }

    private void togglePause() {
        boolean paused = !gameLoop.isPaused();
        gameLoop.setPaused(paused);
        pauseButton.setText(paused ? "Resume" : "Pause");
    }

    private void refreshStatus() {
        var snapshot = simulation.getRenderSnapshot();
        tickLabel.setText("Tick: " + snapshot.getTick());
        timeLabel.setText(String.format(
                Locale.ROOT, "Time: %.1f s", snapshot.getSimulationTimeSeconds()
        ));
        antCountLabel.setText("Workers: " + snapshot.getAnts().size());

        String failure = gameLoop.getFailureMessage();
        if (failure != null) {
            simulationStatusLabel.setForeground(new Color(235, 110, 100));
            simulationStatusLabel.setText("Stopped: " + failure);
            pauseButton.setEnabled(false);
        } else if (gameLoop.isPaused()) {
            simulationStatusLabel.setForeground(new Color(230, 195, 105));
            simulationStatusLabel.setText("Simulation paused");
        } else if (gameLoop.isRunning()) {
            simulationStatusLabel.setForeground(new Color(130, 210, 145));
            simulationStatusLabel.setText("Simulation running");
        } else {
            simulationStatusLabel.setForeground(new Color(220, 220, 215));
            simulationStatusLabel.setText("Simulation stopped");
        }

        worldPanel.repaint();
    }
}