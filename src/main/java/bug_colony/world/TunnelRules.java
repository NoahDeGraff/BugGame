package bug_colony.world;

import java.util.Objects;

// How allowed tunnel shapes are checked
public final class TunnelRules {
	
	
	public static boolean canExcavateAsSingleWidthTunnel(Grid grid, Position candidate) {
		Objects.requireNonNull(grid, "Grid cannot be null.");
		Objects.requireNonNull(candidate, "Candidate cannot be null.");
		
		if(!grid.isInBounds(candidate)) return false;
		if(!grid.getTile(candidate).getType().isExcavatable()) return false;
		
		// Check a 2x2 area centered top left to see if it would make a 2X2 tunnel
		for (int topY = candidate.y() - 1; topY <= candidate.y(); topY++ ) {
			for (int leftX = candidate.x() - 1; leftX <= candidate.x(); leftX++) {
				if (leftX < 0 || topY < 0
						|| leftX + 1 >= grid.getWidth() 
						|| topY +1 >= grid.getHeight()) {
					continue;
				}
				if (isTunnelOrCandidate(grid, leftX, topY, candidate)
						&& isTunnelOrCandidate(grid, leftX + 1, topY, candidate)
						&& isTunnelOrCandidate(grid, leftX, topY + 1, candidate)
						&& isTunnelOrCandidate(grid, leftX + 1, topY + 1, candidate)) {
					return false;
				}
			}
		}
		return true;
	}
	
	private static boolean isTunnelOrCandidate(Grid grid, int x, int y, Position candidate) {
		if(candidate.x() == x && candidate.y() == y) {
			return true;
		}
		return grid.getTile(x,y).getType() == TileType.TUNNEL;
	}
}
