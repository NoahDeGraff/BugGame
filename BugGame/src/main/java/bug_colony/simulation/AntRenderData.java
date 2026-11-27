package bug_colony.simulation;

import bug_colony.entity.component.AntComponent;
import bug_colony.entity.component.AntComponent.Caste;

public final class AntRenderData {
	public int id;
	public double x;
	public double y;
	public AntComponent.Caste caste;
	
	public AntRenderData(int id, double x, double y, Caste caste) {	
		this.id = id;
		this.x = x;
		this.y = y;
		this.caste = caste;
	}
	
	
}
