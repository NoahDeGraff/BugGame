package bug_colony.world;

import java.util.Arrays;
import java.util.Objects;

/**
 * Per-tile environmental fields that ants sense
 */
public final class Environment {
	public static final double DEFAULT_MAX_SCENT = 100.0;
	public static final double DEFAULT_DECAY_PER_SECOND = 0.10;
	public static final double DEFAULT_DIFFUSION_PER_SECOND = 1.5;
	
	private static final double MAX_DIFFUSION_STEPS = 0.25;
	
	private static final double EPSILON = 1e-4;
	
	private final Grid grid;
	private final int width;
	private final int height;
	private final double maxScent;
	private final double decay_per_second;
	private final double diffusion_per_second;
	
	private double[] scent;
	private double[] scratch;
	
	public Environment(Grid grid) {
		this(grid, DEFAULT_MAX_SCENT, DEFAULT_DECAY_PER_SECOND, DEFAULT_DIFFUSION_PER_SECOND);
	}

	public Environment(Grid grid, double maxScent, double decay_per_second, double diffusion_per_second) {
		this.grid = Objects.requireNonNull(grid);
		requirePositiveFinite(maxScent, "Max Scent");
		requireNonNegativeFinite(decay_per_second, "Decay rate");
		requireNonNegativeFinite(diffusion_per_second, "Diffusion rate");
		
		this.width = grid.getWidth();
		this.height = grid.getHeight();
		this.maxScent = maxScent;
		this.decay_per_second = decay_per_second;
		this.diffusion_per_second = diffusion_per_second;
		this.scent = new double[width*height];
		this.scratch = new double[width*height];
	}
	
	public void update(double deltaTime) {
		requirePositiveFinite(deltaTime, "Delta time must be a positive finite number");
		
		double mix = Math.min(diffusion_per_second * deltaTime, MAX_DIFFUSION_STEPS);
		double decayFactor = Math.exp(-decay_per_second * deltaTime);
		double snapBelow = decay_per_second > 0.0 ? EPSILON : 0;
		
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
