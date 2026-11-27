package bug_colony.world;

public class Position {
	public int x;
	public int y;
	
	public Position(int x, int y) {
		this.x = x;
		this.y = y;
	}
	
	public Position translate(int offsetX, int offsetY) {
		return new Position(x + offsetX, y + offsetY);
	}
	
	public int manhattanDistanceTo(Position other) {
		return Math.abs(x - other.x) + Math.abs(y - other.y);
	}
}
