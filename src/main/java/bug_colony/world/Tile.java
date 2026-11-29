package bug_colony.world;

import java.util.Objects;

public class Tile {
	
	private final Position position;
	private TileType type;
	
	private double moisture;
	private double temperature;
	
	
	public Tile(Position position, TileType type) {
		this.position = Objects.requireNonNull(position);
		this.type = Objects.requireNonNull(type);
		this.moisture = 0.01;
		this.temperature = 22.0;
	}

	public Position getPosition() {
		return position;
	}

	public TileType getType() {
		return type;
	}
	
	public void setType(TileType type) {
		this.type = Objects.requireNonNull(type);
	}

	public double getMoisture() {
		return moisture;
	}
	
	public void setMoisture(double moisture) {
		if(!Double.isFinite(moisture) || moisture < 0.0 || moisture > 1.0) {
			throw new IllegalArgumentException("Moisture must be between 0.0 and 1.0.");
		}
		this.moisture = moisture;
	}

	public double getTemperature() {
		return temperature;
	}
	
	public void setTemperature(double temperature) {
		if (!Double.isFinite(temperature)) {
			throw new IllegalArgumentException("Temperature must be finite.");
		}
		this.temperature = temperature;
	}
	
	public boolean isPassable() {
		return type.isPassable();
	}
	
	
}
