package bug_colony.world;

import java.util.Arrays;
import java.util.Objects;

/**
 * Per-tile environmental fields that ants sense
 */
public final class Environment {
	public static final double DEFAULT_MAX_SCENT = 100.0;
	public static final double DEFAULT_SCENT_DECAY_PER_SECOND = 0.10;
	public static final double DEFAULT_SCENT_DIFFUSION_PER_SECOND = 1.5;
	
	public static final double DEFAULT_MOISTURE_DIFFUSION_PER_SECOND = 0.08;
	public static final double DEFAULT_SURFACE_MOISTURE_EVAPORATION_PER_SECOND = 0.003;
	public static final double DEFAULT_SOIL_MOISTURE_EVAPORATION_PER_SECOND = 0.0002;
	public static final double MAX_MOISTURE = 1.0;
	
	
	private static final double MAX_DIFFUSION_STEPS = 0.25;
	private static final double HORIZONTAL_MOISTURE_DIFFUSION = 0.02;
	private static final double VERTICAL_MOISTURE_DIFFUSION = 0.16;
	
	private static final double EPSILON = 1e-4;
	
	private final Grid grid;
	private final int width;
	private final int height;
	private final double maxScent;
	private final double scentDecayPerSecond;
	private final double scentDiffusionPerSecond;
	private final double moistureDiffusionPerSecond;
	private final double surfaceMoistureEvaporationPerSecond;
	private final double soilMoistureEvaporationPerSecond;
	
	
	private double[] scent;
	private double[] scratch;
	private final double[] moistureScratch;
	
	public Environment(Grid grid) {
		this(grid, DEFAULT_MAX_SCENT, DEFAULT_SCENT_DECAY_PER_SECOND, DEFAULT_SCENT_DIFFUSION_PER_SECOND, 
				DEFAULT_MOISTURE_DIFFUSION_PER_SECOND, DEFAULT_SURFACE_MOISTURE_EVAPORATION_PER_SECOND, 
				DEFAULT_SOIL_MOISTURE_EVAPORATION_PER_SECOND);
	}

	public Environment(Grid grid, double maxScent, double scentDecayPerSecond, double scent_diffusion_per_second,
			double moistureDiffusionPerSecond, double surfaceMoistureEvaporationPerSecond, double soilMoistureEvaporationPerSecond) {
		this.grid = Objects.requireNonNull(grid);
		requirePositiveFinite(maxScent, "Max Scent");
		requireNonNegativeFinite(scentDecayPerSecond, "Scent decay rate");
		requireNonNegativeFinite(scent_diffusion_per_second, "Scent diffusion rate");
		requireNonNegativeFinite(moistureDiffusionPerSecond, "Moisture diffusion rate");
		requireNonNegativeFinite(surfaceMoistureEvaporationPerSecond, "Surface moisture evaporation rate");
		requireNonNegativeFinite(soilMoistureEvaporationPerSecond, "Soil moisture evaporation rate;");
		
		
		this.width = grid.getWidth();
		this.height = grid.getHeight();
		this.maxScent = maxScent;
		this.scentDecayPerSecond = scentDecayPerSecond;
		this.scentDiffusionPerSecond = scent_diffusion_per_second;
		this.moistureDiffusionPerSecond = moistureDiffusionPerSecond;
		this.surfaceMoistureEvaporationPerSecond = surfaceMoistureEvaporationPerSecond;
		this.soilMoistureEvaporationPerSecond = soilMoistureEvaporationPerSecond;
		this.scent = new double[width*height];
		this.scratch = new double[width*height];
		this.moistureScratch = new double[width * height];
	}
	
	public void update(double deltaTime) {
		requirePositiveFinite(deltaTime, "Delta time must be a positive finite number");
		updateScent(deltaTime);
		updateMoisture(deltaTime);

	}
	
	private void updateScent(double deltaTime) {
		double mix = Math.min(scentDiffusionPerSecond * deltaTime, MAX_DIFFUSION_STEPS);
		double decayFactor = Math.exp(-scentDecayPerSecond * deltaTime);
		double snapBelow = scentDecayPerSecond > 0.0 ? EPSILON : 0;
		
		for(int y = 0; y < height; y++) {
			for(int x = 0; x < width; x ++) {
				int i = y * width + x;
				
				if (!grid.getTile(x,y).isPassable()) {
					scratch[i] = 0.0;
					continue;
				}
				
				// Flux form
				
				double center = scent[i];
				double flow = 0.0;
				if(x > 0 && isPassableAt(x-1, y)) flow += scent[i-1] - center;
				if(x < width - 1 && isPassableAt(x+1, y)) flow += scent[i+1] - center;
				if(y > 0 && isPassableAt(x, y-1)) flow += scent[i-width] - center;
				if(y < height - 1 && isPassableAt(x, y+1)) flow += scent[i+width] - center;
				
				double next = (center + mix*flow) * decayFactor;
				scratch[i] = next < snapBelow ? 0.0 : next;
			}
		}
		
		double[] swap = scent;
		scent = scratch;
		scratch = swap;
	}
	
	
	private void updateMoisture(double deltaTime) {
		double mix = Math.min(moistureDiffusionPerSecond * deltaTime, MAX_DIFFUSION_STEPS);
		
		double horizontalMix = Math.min(HORIZONTAL_MOISTURE_DIFFUSION * deltaTime, MAX_DIFFUSION_STEPS);
		double verticalMix = Math.min(VERTICAL_MOISTURE_DIFFUSION * deltaTime, MAX_DIFFUSION_STEPS);
		
		double surfaceEvaporation = Math.exp(-surfaceMoistureEvaporationPerSecond * deltaTime);
		double soilEvaporation = Math.exp(-soilMoistureEvaporationPerSecond * deltaTime);
		double[] nextMoisture = moistureScratch;
		
		// Read all old values before writing any new ones so diffusion is independent
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				Tile tile = grid.getTile(x,y);
				int i = y * width + x;
				if(!isSoilTile(tile)) {
					nextMoisture[i] = tile.getMoisture();
					continue;
				}
				
				double center = tile.getMoisture();
				double flow = 0.0;
				if (x > 0 && isSoilTile(grid.getTile(x - 1, y))) flow += horizontalMix * (grid.getTile(x-1, y).getMoisture() - center);
				if (x < width - 1 && isSoilTile(grid.getTile(x + 1, y))) flow += horizontalMix * (grid.getTile(x+1, y).getMoisture() - center);
				
				//Water only diffuses downward, never upward
				if (y > 0 && isSoilTile(grid.getTile(x, y - 1))) {
					double above = grid.getTile(x, y-1).getMoisture();
					flow += verticalMix * Math.max(0.0, above - center);
				} 
				if (y < height - 1 && isSoilTile(grid.getTile(x, y + 1))) {
					double below = grid.getTile(x, y + 1).getMoisture();
					flow -= verticalMix * Math.max(0.0, center - below);
					//flow += grid.getTile(x, y + 1).getMoisture() - center;
				} 
				
				double evaporation = tile.getType() == TileType.SURFACE ? surfaceEvaporation : soilEvaporation;
				
				nextMoisture[i] = Math.max(0.0, Math.min(MAX_MOISTURE, (center + flow) * evaporation ));
			}
		}
		
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				grid.getTile(x, y).setMoisture(nextMoisture[y * width + x]);
			}
		}
	}
	
	private static boolean isSoilTile(Tile tile) {
		return tile.getType() == TileType.SOIL || tile.getType() == TileType.SURFACE;
	}
	
	public boolean addScent(int x, int y, double amount) {
		requireNonNegativeFinite(amount, "Scent amount");
		if(!grid.isInBounds(x,y) || !isPassableAt(x,y)) {
			return false;
		}
		int i = y *width +x;
		scent[i] = Math.min(maxScent, scent[i] + amount);
		return true;
	}
	
	public boolean addScent(Position position, double amount) {
		Objects.requireNonNull(position);
		return addScent(position.x(), position.y(), amount);
	}
	
	public double getScent(int x, int y) {
		return grid.isInBounds(x,y) ? scent[y * width + x] : 0.0;
	}
	
	public double getScent(Position position) {
		Objects.requireNonNull(position);
		return getScent(position.x(), position.y());
	}
	
	public double getTotalScent() {
		double total = 0.0;
		for(double value : scent) {
			total += value;
		}
		return total;
	}
	
	// Copy to pass to renderer safely
	public double[] copyScent() {
		return Arrays.copyOf(scent, scent.length);
	}
	
	// Adds water to a surface or soil tile. moisture is clamped to [0,1].
	// return false if position outside grid or is not soil
	public boolean addMoisture(int x, int y, double amount) {
		requireNonNegativeFinite(amount, "Moisture amount");
		
		if(!grid.isInBounds(x, y)) return false;
		
		Tile tile = grid.getTile(x,y);
		if(!isSoilTile(tile)) return false;
		tile.setMoisture(Math.min(MAX_MOISTURE, tile.getMoisture() + amount));
		return true;		
	}
	public boolean addMoisture(Position position, double amount) {
		Objects.requireNonNull(position);
		return addMoisture(position.x(), position.y(), amount);
	}
	
	public double getMoisture(int x, int y) {
		return grid.isInBounds(x, y) ? grid.getTile(x, y).getMoisture() : 0.0;
	}
	
	public double getMoisture(Position position) {
		Objects.requireNonNull(position);
		return getMoisture(position.x(), position.y());
	}
	
	public double getTotalMoisture() {
		double total = 0.0;
		for (Tile tile : grid.getAllTiles()) {
			if(isSoilTile(tile)) {
				total += tile.getMoisture();
			}
		}
		return total;
	}
	
	// row-major moisture snapshot for rendering
	public double[] copyMoisture() {
		double[] result = new double[width * height];
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				result[y * width + x] = grid.getTile(x, y).getMoisture();
			}
		}
		return result;
	}
	
	
	
	public double getMaxScent() {return maxScent;}
	public int getWidth() {return width;}
	public int getHeight() {return height;}
	
	private boolean isPassableAt(int x, int y) {
		return grid.getTile(x, y).isPassable();
	}
	
	
	private static void requirePositiveFinite(double value, String name) {
		if(!Double.isFinite(value) || value <= 0.0) {
			throw new IllegalArgumentException(name + " must be positive and finite.");
		}
	}
	
	private static void requireNonNegativeFinite(double value, String name) {
		if(!Double.isFinite(value) || value < 0.0) {
			throw new IllegalArgumentException(name + " must be non-negative and finite.");
		}
	}
	
	
	
	
}
