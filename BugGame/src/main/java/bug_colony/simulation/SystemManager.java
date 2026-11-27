package bug_colony.simulation;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class SystemManager {
	
	private final List<GameSystem> systems = new ArrayList<GameSystem>();
	
	public void addSystem(GameSystem system) {
		systems.add(Objects.requireNonNull(system));
	}
	
	public boolean removeSystem(GameSystem system) {
		return systems.remove(system);
	}
	
	public void update(SimulationContext context, double deltaTime) {
		// Copy so registration during update cant cause concurrent modifications.
		List<GameSystem> updateOrder = List.copyOf(systems);
		
		for (GameSystem system : updateOrder) {
			system.update(context, deltaTime);
		}
	}
	
	public int getSystemCount() {
		return systems.size();
	}

}
