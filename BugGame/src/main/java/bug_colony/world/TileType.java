package bug_colony.world;

public enum TileType {
	AIR(true, false),
	SURFACE(true, true),
	SOIL(false, true),
	ROCK(false, false),
	TUNNEL(true, false),
	CHAMBER(true, false),
	WATER(false, false);
	
	private final boolean passable;
	private final boolean excavatable;
	
	TileType(boolean passable, boolean excavatable){
		this.passable = passable;
		this.excavatable = excavatable;
	}
	
	public boolean isPassable() {
		return passable;
	}
	public boolean isExcavatable() {
		return excavatable;
	}

}
