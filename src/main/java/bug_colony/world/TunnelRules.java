package bug_colony.world;

import java.util.Collection;
import java.util.Objects;

// How allowed tunnel shapes are checked
public final class TunnelRules {
	
	
	public static boolean canExcavateAsSingleWidthTunnel(Grid grid, Position candidate, Collection<Position> reservedDigTargets) {
		Objects.requireNonNull(grid, "Grid cannot be null.");
		Objects.requireNonNull(candidate, "Candidate cannot be null.");
		Objects.requireNonNull(reservedDigTargets, "Reserved dig targets cannot be null.");
		
		if(!grid.isInBounds(candidate)) return false;
		if(!grid.getTile(candidate).getType().isExcavatable()) return false;
		if (reservedDigTargets.contains(candidate)) return false;
		if(wouldCreateFourWayIntersection(grid, candidate, reservedDigTargets)) return false;

		
		// Check a 2x2 area centered top left to see if it would make a 2X2 tunnel
		for (int topY = candidate.y() - 1; topY <= candidate.y(); topY++ ) {
			for (int leftX = candidate.x() - 1; leftX <= candidate.x(); leftX++) {
				if (leftX < 0 || topY < 0
						|| leftX + 1 >= grid.getWidth() 
						|| topY +1 >= grid.getHeight()) {
					continue;
				}
				if (isTunnelOrCandidate(grid, leftX, topY, candidate, reservedDigTargets)
						&& isTunnelOrCandidate(grid, leftX + 1, topY, candidate, reservedDigTargets)
						&& isTunnelOrCandidate(grid, leftX, topY + 1, candidate, reservedDigTargets)
						&& isTunnelOrCandidate(grid, leftX + 1, topY + 1, candidate, reservedDigTargets)) {
					return false;
				}
				
			}
		}
		return true;
	}
	
	private static boolean isTunnelOrCandidate(Grid grid, int x, int y, Position candidate, Collection<Position> reservedDigTargets) {
		if(candidate.x() == x && candidate.y() == y) {
			return true;
		}
		return grid.getTile(x,y).getType() == TileType.TUNNEL
				||reservedDigTargets.contains(new Position(x, y));
	}
	
	private static boolean wouldCreateFourWayIntersection(Grid grid, Position candidate, Collection<Position> reservedDigTargets) {
		int[][] offsets = {
				{0,-1},
				{1,0},
				{0,1},
				{-1,0}
		};
		
		for (int centerY = candidate.y() - 1; centerY <= candidate.y() + 1; centerY ++) {
			for (int centerX = candidate.x() - 1; centerX <= candidate.x() + 1; centerX++) {
				if (Math.abs(centerX) - candidate.x() + Math.abs(centerY-candidate.y()) > 1
					|| !grid.isInBounds(centerX,centerY)){
					continue;
				}
				if (isTunnelOrCandidate(grid, centerX, centerY, candidate, reservedDigTargets)) {
					continue;
				}
				
				boolean allFourArmsPresent = true;
				for (int[] offset : offsets) {
					int x = centerX + offset[0];
					int y = centerY + offset[1];
					if(!grid.isInBounds(x, y)
							|| ! isTunnelOrCandidate(grid, x, y, candidate, reservedDigTargets)) {
						allFourArmsPresent = false;
						break;
					}
				}
				
				if (allFourArmsPresent) return true;
			}
		}
		return false;
	}
		
}
