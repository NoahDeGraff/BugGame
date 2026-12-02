package bug_colony.movement;

import java.util.Objects;

import bug_colony.entity.Entity;
import bug_colony.entity.component.FlyingComponent;
import bug_colony.entity.component.WallClimbingComponent;
import bug_colony.world.Grid;
import bug_colony.world.Position;
import bug_colony.world.Tile;
import bug_colony.world.TileType;
import bug_colony.world.World;

public final class MovementRules {
	
	public static boolean canMove(Entity entity, World world, Position from, Position to) {
		return canMove(entity, world, from, to, false);
	}
	public static boolean canMoveAfterExcavation(Entity entity, World world, Position from, Position to) {
		return canMove(entity, world, from, to, true);
	}
	private static boolean canMove(
			Entity entity, 
			World world, 
			Position from, 
			Position to, 
			boolean allowExcavateableDestination) {
		Objects.requireNonNull(entity);
		Objects.requireNonNull(world);
		Objects.requireNonNull(from);
		Objects.requireNonNull(to);
		
		if(from.manhattanDistanceTo(to) != 1 || !world.getGrid().isInBounds(to)) return false;
		
		Tile destination = world.getGrid().getTile(to);
		TileType destinationType = destination.getType();
		if(!destinationType.isPassable() 
				&& !(allowExcavateableDestination && destinationType.isExcavatable())) {
			return false;
		}
		
		// Bypasses ground and wall support
		if(entity.hasComponent(FlyingComponent.class)) {
			return true;
		}
		
		// CHAMBER tiles allow movement across them
		TileType currentType = world.getGrid().getTile(from).getType();
		if(     true
				//currentType == TileType.CHAMBER
				&& destinationType == TileType.CHAMBER
				//&& from.y() == to.y()
				) 
		{
			return true;
		}
		
		if (hasSolidSupport(world.getGrid(), to)) return true;
		
		return entity.hasComponent(WallClimbingComponent.class) && touchesSolidSurface(world.getGrid(),to);
		
	}
	
	private static boolean hasSolidSupport(Grid grid, Position position) {
		int belowY = position.y() + 1;
		if(belowY >= grid.getHeight()) {
			// Bottom of world is solid
			return true;
		}
		return grid.getTile(position.x(), belowY).getType().isSolid() 
				|| grid.getTile(position.x(), position.y()).getType ()== TileType.CHAMBER;
	}
	
	private static boolean touchesSolidSurface(Grid grid, Position position) {
		for (Tile neighbor : grid.getNeighbors4(position)) {
			if (neighbor.getType().isSolid()) return true;
		}
		return false;
	}
	
}
