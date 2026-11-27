package bug_colony.entity.component;

import java.util.Objects;

import bug_colony.world.Position;

public final class PositionComponent implements Component{
	private Position position;
	
	public PositionComponent(Position position) {
		this.position = Objects.requireNonNull(position);
	}
	
	public Position getPosition() {return position;}
	
	public void setPosition(Position position) {
		this.position = Objects.requireNonNull(position);
	}
}
