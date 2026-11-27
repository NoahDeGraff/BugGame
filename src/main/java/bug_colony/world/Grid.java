package bug_colony.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Grid {
	
	private final int width;
	private final int height;
	private final Tile[][]tiles;
	
	public Grid(int width, int height, TileType initialType) {
		if(width <= 0 || height <= 0) {
			throw new IllegalArgumentException("Grid witdth and height must be positive.");
		}
		
		Objects.requireNonNull(initialType,"Initial tile type cannot be null.");
		
		this.width = width;
		this.height = height;
		this.tiles = new Tile[height][width];
		
		for(int y = 0; y < height; y++) {
			for(int x = 0; x < width; x++) {
				tiles[y][x] = new Tile(new Position(x,y), initialType);
			}
		}
	}

	public int getWidth() {
		return width;
	}

	public int getHeight() {
		return height;
	}
	
	public boolean isInBounds(Position position) {
		return isInBounds(position.x(),position.y());
	}
	
	public boolean isInBounds(int x, int y) {
		return x >= 0 && x < width && y >=0 && y < height;
	}
	
	public Tile getTile(Position position) {
		Objects.requireNonNull(position);
		return getTile(position.x(), position.y());
	}
	
	public Tile getTile(int x, int y) {
		if(!isInBounds(x,y)) {
			throw new IndexOutOfBoundsException("Position outside grid: (" + x + "," + y +").");
		}
		return tiles[y][x];
	}
	
	public List<Tile> getNeighbors4(Position position){
		Objects.requireNonNull(position);
		
		int[][] offsets = {
				{0,-1},
				{1,0},
				{0,1},
				{-1,0}
				
		};
		
		List<Tile> neighbors = new ArrayList<Tile>(4);
		
		for(int[] offset : offsets) {
			int neighborX = position.x() + offset[0];
			int neighborY = position.y() + offset[1];
			
			if (isInBounds(neighborX, neighborY)) {
				neighbors.add(tiles[neighborY][neighborX]);
			}
		}
		
		return Collections.unmodifiableList(neighbors);
	}
	
	public List<Tile> getAllTiles(){
		List<Tile> result = new ArrayList<Tile>(width*height);
		
		for (int y = 0; y < height; y++) {
			Collections.addAll(result, tiles[y]);
		}
		
		return Collections.unmodifiableList(result);
	}

}
