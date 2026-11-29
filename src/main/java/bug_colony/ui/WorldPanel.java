package bug_colony.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.InputEvent;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import bug_colony.entity.component.AntComponent;
import bug_colony.interaction.DampenSoilCommand;
import bug_colony.interaction.DepositScentCommand;
import bug_colony.simulation.AntRenderData;
import bug_colony.simulation.Simulation;
import bug_colony.simulation.SimulationSnapshot;
import bug_colony.world.Position;
import bug_colony.world.TileType;

/**
 * Draws the world grid, scent overlay and ants using an immutable simulation
 * snapshot. Also turns mouse input into simulation commands: the panel never
 * touches the world directly, it only queues commands for the simulation thread.
 */
public final class WorldPanel extends JPanel {

    private static final int TILE_SIZE = 20;
    private static final int PADDING = 24;

    /** How much scent one click (or one newly entered tile while dragging) adds. */
    private static final double SCENT_DEPOSIT_AMOUNT = 20.0;
    private static final double WATER_DEPOSIT_AMOUNT = 0.25;

    /** Tiles with less scent than this are not drawn at all. */
    private static final double SCENT_VISIBLE_THRESHOLD = 0.02;
    private static final int SCENT_MAX_ALPHA = 200;
    private static final int MOISTURE_MAX_ALPHA = 155;

    /**
     * Concentration drawn at full opacity. Deliberately well below the
     * environment's hard cap: typical scent levels are a deposit or two, and
     * scaling against the cap would make them nearly invisible.
     */
    private static final double SCENT_FULL_OPACITY_AT = 30.0;

    private static final Color BACKGROUND = new Color(27, 29, 32);
    private static final Color GRID_LINE = new Color(0, 0, 0, 35);
    private static final Color ANT_COLOR = new Color(35, 22, 13);
    private static final Color SOLDIER_COLOR = new Color(150, 35, 28);
    private static final Color QUEEN_COLOR = new Color(232, 190, 70);

    // One precomputed color per alpha value, so painting allocates nothing per tile.
    private static final Color[] SCENT_COLORS = new Color[SCENT_MAX_ALPHA + 1];
    private static final Color[] MOISTURE_COLORS = new Color[MOISTURE_MAX_ALPHA + 1];
    static {
        for (int alpha = 0; alpha <= SCENT_MAX_ALPHA; alpha++) {
            SCENT_COLORS[alpha] = new Color(145, 45, 225, alpha);
        }
        for (int alpha = 0; alpha <= MOISTURE_MAX_ALPHA; alpha++) {
            MOISTURE_COLORS[alpha] = new Color(35, 135, 205, alpha);
        }
    }

    public enum Tool { SCENT, WATER }

    private final Simulation simulation;
    private volatile boolean scentOverlayVisible = true;
    private volatile boolean moistureOverlayVisible = false;
    private volatile Tool activeTool = Tool.SCENT;

    // The tile most recently painted during the current drag, so holding the
    // mouse still on one tile doesn't stack deposits.
    private int lastDepositX = -1;
    private int lastDepositY = -1;

    public WorldPanel(Simulation simulation) {
        this.simulation = simulation;
        setBackground(BACKGROUND);
        setPreferredSize(new Dimension(
                simulation.getRenderSnapshot().getWidth() * TILE_SIZE + PADDING * 2,
                simulation.getRenderSnapshot().getHeight() * TILE_SIZE + PADDING * 2
        ));
        setDoubleBuffered(true);

        MouseAdapter terrainPainter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event)) {
                    applyActiveToolAt(event);
                }
            }

            @Override
            public void mouseDragged(MouseEvent event) {
                if ((event.getModifiersEx() & InputEvent.BUTTON1_DOWN_MASK) != 0) {
                    applyActiveToolAt(event);
                }
            }

            @Override
            public void mouseReleased(MouseEvent event) {
                lastDepositX = -1;
                lastDepositY = -1;
            }
        };
        addMouseListener(terrainPainter);
        addMouseMotionListener(terrainPainter);
    }

    public void setScentOverlayVisible(boolean visible) {
        scentOverlayVisible = visible;
        repaint();
    }

    public boolean isScentOverlayVisible() {
        return scentOverlayVisible;
    }

    public void setMoistureOverlayVisible(boolean visible) {
        moistureOverlayVisible = visible;
        repaint();
    }

    public boolean isMoistureOverlayVisible() {
        return moistureOverlayVisible;
    }

    public void setActiveTool(Tool tool) {
        activeTool = java.util.Objects.requireNonNull(tool);
    }

    public Tool getActiveTool() {
        return activeTool;
    }

    // ---------------------------------------------------------------- input

    private void applyActiveToolAt(MouseEvent event) {
        SimulationSnapshot snapshot = simulation.getRenderSnapshot();

        // Exact inverse of the drawing math in paintComponent.
        int tileX = Math.floorDiv(event.getX() - originX(snapshot), TILE_SIZE);
        int tileY = Math.floorDiv(event.getY() - originY(snapshot), TILE_SIZE);

        if (tileX < 0 || tileX >= snapshot.getWidth()
                || tileY < 0 || tileY >= snapshot.getHeight()) {
            return;
        }
        if (tileX == lastDepositX && tileY == lastDepositY) {
            return;
        }
        lastDepositX = tileX;
        lastDepositY = tileY;

        Position position = new Position(tileX, tileY);
        if (activeTool == Tool.WATER) {
            simulation.submitCommand(new DampenSoilCommand(position, WATER_DEPOSIT_AMOUNT));
        } else {
            // The environment ignores scent deposits on impassable tiles.
            simulation.submitCommand(new DepositScentCommand(position, SCENT_DEPOSIT_AMOUNT));
        }
    }

    // ------------------------------------------------------------- painting

    private int originX(SimulationSnapshot snapshot) {
        return (getWidth() - snapshot.getWidth() * TILE_SIZE) / 2;
    }

    private int originY(SimulationSnapshot snapshot) {
        return (getHeight() - snapshot.getHeight() * TILE_SIZE) / 2;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            SimulationSnapshot snapshot = simulation.getRenderSnapshot();
            int worldWidth = snapshot.getWidth() * TILE_SIZE;
            int worldHeight = snapshot.getHeight() * TILE_SIZE;
            int originX = originX(snapshot);
            int originY = originY(snapshot);

            drawTerrain(g, snapshot, originX, originY);
            if (moistureOverlayVisible) {
                drawMoisture(g, snapshot, originX, originY);
            }
            if (scentOverlayVisible) {
                drawScent(g, snapshot, originX, originY);
            }
            drawAnts(g, snapshot, originX, originY);
            drawWorldBorder(g, worldWidth, worldHeight, originX, originY);
        } finally {
            g.dispose();
        }
    }

    private void drawTerrain(
            Graphics2D g,
            SimulationSnapshot snapshot,
            int originX,
            int originY
    ) {
        for (int y = 0; y < snapshot.getHeight(); y++) {
            for (int x = 0; x < snapshot.getWidth(); x++) {
                int drawX = originX + x * TILE_SIZE;
                int drawY = originY + y * TILE_SIZE;
                g.setColor(colorFor(snapshot.getTileType(x, y)));
                g.fillRect(drawX, drawY, TILE_SIZE, TILE_SIZE);
                g.setColor(GRID_LINE);
                g.drawRect(drawX, drawY, TILE_SIZE, TILE_SIZE);
            }
        }
    }

    /**
     * Translucent heatmap of the scent field. Opacity follows the square root of
     * the concentration, so faint trails stay visible while strong deposits
     * still read as stronger.
     */
    private void drawScent(
            Graphics2D g,
            SimulationSnapshot snapshot,
            int originX,
            int originY
    ) {
        for (int y = 0; y < snapshot.getHeight(); y++) {
            for (int x = 0; x < snapshot.getWidth(); x++) {
                double scent = snapshot.getScent(x, y);
                if (scent < SCENT_VISIBLE_THRESHOLD) {
                    continue;
                }
                double intensity = Math.min(1.0, Math.sqrt(scent / SCENT_FULL_OPACITY_AT));
                int alpha = (int) Math.round(SCENT_MAX_ALPHA * intensity);
                g.setColor(SCENT_COLORS[alpha]);
                g.fillRect(
                        originX + x * TILE_SIZE,
                        originY + y * TILE_SIZE,
                        TILE_SIZE,
                        TILE_SIZE
                );
            }
        }
    }


    /** Blue translucent overlay; opacity increases with the tile's moisture. */
    private void drawMoisture(
            Graphics2D g,
            SimulationSnapshot snapshot,
            int originX,
            int originY
    ) {
        for (int y = 0; y < snapshot.getHeight(); y++) {
            for (int x = 0; x < snapshot.getWidth(); x++) {
                TileType type = snapshot.getTileType(x, y);
                if (type != TileType.SOIL && type != TileType.SURFACE) {
                    continue;
                }
                double moisture = snapshot.getMoisture(x, y);
                if (moisture <= 0.001) {
                    continue;
                }
                int alpha = (int) Math.round(MOISTURE_MAX_ALPHA * moisture);
                g.setColor(MOISTURE_COLORS[alpha]);
                g.fillRect(
                        originX + x * TILE_SIZE,
                        originY + y * TILE_SIZE,
                        TILE_SIZE,
                        TILE_SIZE
                );
            }
        }
    }

    private void drawAnts(
            Graphics2D g,
            SimulationSnapshot snapshot,
            int originX,
            int originY
    ) {
        for (AntRenderData ant : snapshot.getAnts()) {
            int centerX = originX + (int) Math.round((ant.x + 0.5) * TILE_SIZE);
            int centerY = originY + (int) Math.round((ant.y + 0.5) * TILE_SIZE);
            int diameter = 11;

            g.setColor(colorFor(ant.caste));
            g.fillOval(
                    centerX - diameter / 2,
                    centerY - diameter / 2,
                    diameter,
                    diameter
            );
            g.setColor(new Color(245, 235, 210));
            g.setStroke(new BasicStroke(1.0f));
            g.drawOval(
                    centerX - diameter / 2,
                    centerY - diameter / 2,
                    diameter,
                    diameter
            );
        }
    }

    private void drawWorldBorder(
            Graphics2D g,
            int worldWidth,
            int worldHeight,
            int originX,
            int originY
    ) {
        g.setColor(new Color(10, 10, 10));
        g.setStroke(new BasicStroke(2.0f));
        g.drawRect(originX, originY, worldWidth, worldHeight);
    }

    private Color colorFor(TileType type) {
        return switch (type) {
            case AIR -> new Color(174, 205, 222);
            case SURFACE -> new Color(75, 116, 62);
            case SOIL -> new Color(119, 78, 49);
            case ROCK -> new Color(93, 94, 91);
            case TUNNEL -> new Color(180, 139, 91);
            case CHAMBER -> new Color(207, 170, 119);
            case WATER -> new Color(54, 112, 166);
        };
    }

    private Color colorFor(AntComponent.Caste caste) {
        return switch (caste) {
            case WORKER -> ANT_COLOR;
            case SOLDIER -> SOLDIER_COLOR;
            case QUEEN -> QUEEN_COLOR;
        };
    }
}
