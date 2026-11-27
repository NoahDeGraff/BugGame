package bug_colony.ui;

import javax.swing.JPanel;

import bug_colony.entity.component.AntComponent;
import bug_colony.simulation.AntRenderData;
import bug_colony.simulation.Simulation;
import bug_colony.simulation.SimulationSnapshot;
import bug_colony.world.TileType;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Draws the world grid and ants using an immutable simulation snapshot. */
public final class WorldPanel extends JPanel {

    private static final int TILE_SIZE = 20;
    private static final int PADDING = 24;

    private static final Color BACKGROUND = new Color(27, 29, 32);
    private static final Color GRID_LINE = new Color(0, 0, 0, 35);
    private static final Color ANT_COLOR = new Color(35, 22, 13);
    private static final Color SOLDIER_COLOR = new Color(150, 35, 28);
    private static final Color QUEEN_COLOR = new Color(232, 190, 70);

    private final Simulation simulation;

    public WorldPanel(Simulation simulation) {
        this.simulation = simulation;
        setBackground(BACKGROUND);
        setPreferredSize(new Dimension(
                simulation.getRenderSnapshot().getWidth() * TILE_SIZE + PADDING * 2,
                simulation.getRenderSnapshot().getHeight() * TILE_SIZE + PADDING * 2
        ));
        setDoubleBuffered(true);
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
            int originX = (getWidth() - worldWidth) / 2;
            int originY = (getHeight() - worldHeight) / 2;

            drawTerrain(g, snapshot, originX, originY);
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
