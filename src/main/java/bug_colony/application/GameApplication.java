package bug_colony.application;

import javax.swing.SwingUtilities;

import bug_colony.entity.factory.AntFactory;
import bug_colony.simulation.Simulation;
import bug_colony.simulation.SystemManager;
import bug_colony.system.AntDecisionSystem;
import bug_colony.system.DiggingSystem;
import bug_colony.system.MovementSystem;
import bug_colony.ui.GameWindow;
import bug_colony.world.Grid;
import bug_colony.world.Position;
import bug_colony.world.TileType;
import bug_colony.world.World;

public final class GameApplication {
	public static final int DEFAULT_WORLD_WIDTH = 40;
	public static final int DEFAULT_WORLD_HEIGHT = 30;
	public static final int INITIAL_WORKER_COUNT = 10;
	public static final double DEFAULT_TICKS_PER_SECOND = 30.0;
	

    private static final int CHAMBER_X = 15;
    private static final int CHAMBER_Y = 12;
    private static final int CHAMBER_WIDTH = 10;
    private static final int CHAMBER_HEIGHT = 7;
	
	private final Simulation simulation;
	private final GameLoop gameLoop;
	private GameWindow gameWindow;
	
	public GameApplication() {
		
		World world = createInitialWorld();
		
		// Add all systems here
		SystemManager systemManager = new SystemManager();
		systemManager.addSystem(new AntDecisionSystem());
		systemManager.addSystem(new MovementSystem());
		systemManager.addSystem(new DiggingSystem());
		
		simulation = new Simulation(world, systemManager);
		AntFactory antFactory = new AntFactory(simulation.getEntityManager());
		antFactory.createWorkers(
				INITIAL_WORKER_COUNT,
				 new Position(CHAMBER_X +1, CHAMBER_Y+1),
				 CHAMBER_WIDTH - 2,
				 CHAMBER_HEIGHT - 2,
				 simulation.getContextRandom()
				);
		simulation.refreshRenderSnapshot();
		
		
		gameLoop = new GameLoop(simulation, DEFAULT_TICKS_PER_SECOND, 5);
	}
	
	private World createInitialWorld() {
		Grid grid = new Grid(
				DEFAULT_WORLD_WIDTH, 
				DEFAULT_WORLD_HEIGHT, 
				TileType.SOIL);
		
		// Simple surface layer
		int surfaceY = 5;
		for(int x = 0; x < grid.getWidth(); x++) {
			grid.getTile(x, surfaceY).setType(TileType.SURFACE);
			for(int y = 0; y < surfaceY; y++) {
				grid.getTile(x,y).setType(TileType.AIR);
			}
		}
		
		for(int y = CHAMBER_Y; y < CHAMBER_Y + CHAMBER_HEIGHT; y++) {
			for(int x = CHAMBER_X; x < CHAMBER_X + CHAMBER_WIDTH; x++) {
				grid.getTile(x,y).setType(TileType.CHAMBER);
			}
		}
		
		return new World(grid);
	}
	
	public void start() {
		SwingUtilities.invokeLater(()->{
			gameWindow = new GameWindow(simulation, gameLoop, this::stop);
			gameWindow.setVisible(true);
			gameLoop.start();
		});
	}
	
	public void stop() {
		gameLoop.stop();
	}
	
    public Simulation getSimulation() { return simulation; }
    public GameLoop getGameLoop() { return gameLoop; }
}
