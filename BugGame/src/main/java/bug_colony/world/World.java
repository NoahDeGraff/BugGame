package bug_colony.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import bug_colony.entity.Entity;

public class World {
	
	private final Grid grid;
	
	
	public World(Grid grid) {
		this.grid = Objects.requireNonNull(grid);
	}
	
	public Grid getGrid() {
		return grid;
	}
	
	public boolean isPassable(Position position) {
		return grid.isInBounds(position) 
				&& grid.getTile(position).isPassable();
	}
}
