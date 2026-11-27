package bug_colony.entity.component;

import java.util.Objects;

import bug_colony.world.Position;

public final class MovementComponent implements Component {
	private final double tilesPerSecond;
	private Position destination;
	private double progress;
	
	public MovementComponent(double tilesPerSecond) {
		if(!Double.isFinite(tilesPerSecond) || tilesPerSecond <= 0.0) {
			throw new IllegalArgumentException("Movement speed must be positive and finite.");
		}
		this.tilesPerSecond = tilesPerSecond;
	}
	
	public double getTilesPerSecond() {return tilesPerSecond;}
	public Position getDestination() {return destination;}
	public double getProgress() {return progress;}
	public boolean isMoving() {return destination != null;}
	
	public void beginMove(Position destination) {
		if(this.destination != null) {
			throw new IllegalStateException("Entity is already moving.");
		}
		this.destination = Objects.requireNonNull(destination);
		this.progress = 0.0;
	}
	
	public void addProgress(double amount) {
		if (!isMoving() || !Double.isFinite(amount) || amount < 0.0) {
			throw new IllegalArgumentException("Invalid movement progress");
		}
		progress += amount;
	}
	
	public boolean isComplete() {return progress >= 1;}
	
	public void finishMove() {
		if(!isComplete()) throw new IllegalStateException("Movement is not complete.");
		destination = null;
		progress = 0.0;
	}
	
	public void cancelMove() {
		destination = null;
		progress = 0.0;
	}
	
}
