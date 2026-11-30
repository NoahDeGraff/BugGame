package bug_colony.world;

public enum TileType {
	AIR(true, false, false),
	SURFACE(true, true, true),
	SOIL(false, true, true),
	ROCK(false, false, true),
	TUNNEL(true, false, false),
	CHAMBER(true, false, false),
	WATER(false, false, false);
	
	private final boolean passable;
	private final boolean excavatable;
	private final boolean solid;
	
	TileType(boolean passable, boolean excavatable, boolean solid){
		this.passable = passable;
		this.excavatable = excavatable;
		this.solid = solid;
	}
	
	public boolean isPassable() {
		return passable;
	}
	public boolean isExcavatable() {
		return excavatable;
	}
	public boolean isSolid() {
		return solid;
	}

}
