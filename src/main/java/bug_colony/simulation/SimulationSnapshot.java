package bug_colony.simulation;

import java.util.ArrayList;
import java.util.List;

import bug_colony.entity.Entity;
import bug_colony.entity.component.AntComponent;
import bug_colony.entity.component.AntComponent.Caste;
import bug_colony.entity.component.MovementComponent;
import bug_colony.entity.component.PositionComponent;
import bug_colony.world.Environment;
import bug_colony.world.Grid;
import bug_colony.world.Position;
import bug_colony.world.TileType;

public final class SimulationSnapshot {
	
	private final int width;
	private final int height;
	private final TileType[] tiles;
	private final double[] scent;
	private final double[] moisture;
	private final double maxScent;
	private final List<AntRenderData> ants;
	private final long tick;
	private final double simulationTimeSeconds;
	
	public SimulationSnapshot(int width, int height, TileType[] tiles, double[] scent, double[] moisture, double maxScent ,List<AntRenderData> ants, long tick,
			double simulationTimeSeconds) {
		super();
		this.width = width;
		this.height = height;
		this.tiles = tiles.clone();
		this.scent = scent;
		this.moisture = moisture.clone();
		this.maxScent = maxScent;
		this.ants = List.copyOf(ants);
		this.tick = tick;
		this.simulationTimeSeconds = simulationTimeSeconds;
	}
	
	public static SimulationSnapshot capture(Simulation simulation) {
		Grid grid = simulation.getWorld().getGrid();
		int width = grid.getWidth();
		int height = grid.getHeight();
		TileType[] tileTypes = new TileType[width*height];
		
		for (int y = 0; y < height; y ++) {
			for(int x = 0; x < width; x ++) {
				tileTypes[y*width+x] = grid.getTile(x, y).getType();
			}
		}
		
		Environment environment = simulation.getWorld().getEnvironment();
		
		List<AntRenderData> antData = new ArrayList<>();
		for(Entity entity : simulation.getEntityManager().getEntitiesWith(AntComponent.class, PositionComponent.class)) {
			PositionComponent positionComponent = entity.requireComponent(PositionComponent.class);
			Position position = positionComponent.getPosition();
			double renderX = position.x();
			double renderY = position.y();
			
			 MovementComponent movement = entity.getComponent(MovementComponent.class).orElse(null);
			 
			 if(movement != null && movement.isMoving()) {
				 Position destination = movement.getDestination();
				 double progress = Math.min(1.0, movement.getProgress());
				 renderX += (destination.x() - position.x()) * progress;
				 renderY += (destination.y() - position.y()) * progress;
			 }
			 
			 AntComponent ant = entity.requireComponent(AntComponent.class);
			 antData.add(new AntRenderData(entity.getId(), renderX, renderY, ant.getCaste()));
			 
		}
		
		return new SimulationSnapshot(
				width, 
				height, 
				tileTypes,
				environment.copyScent(),
				environment.copyMoisture(),
				environment.getMaxScent(),
				antData, 
				simulation.getTick(), 
				simulation.getSimulationTimeSeconds()
				);
	}
	
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public TileType getTileType(int x, int y) { return tiles[y * width + x]; }
    public double getScent(int x, int y) { return scent[y * width + x]; }
    public double getMoisture(int x, int y) { return moisture[y * width + x]; }
    public double getMaxScent() { return maxScent; }
    public List<AntRenderData> getAnts() { return ants; }
    public long getTick() { return tick; }
    public double getSimulationTimeSeconds() { return simulationTimeSeconds; }
	

}


