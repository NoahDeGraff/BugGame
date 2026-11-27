package bug_colony.world;

public record Position(	int x, int y) {
	
	public Position translate(int offsetX, int offsetY) {
		return new Position(x + offsetX, y + offsetY);
	}
	
	public int manhattanDistanceTo(Position other) {
		return Math.abs(x - other.x) + Math.abs(y - other.y);
	}
}
