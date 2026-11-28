package bug_colony.interaction;

import java.util.Objects;

import bug_colony.simulation.SimulationContext;
import bug_colony.world.Position;

// Increases moisture level of a soil tile
public record DampenSoilCommand(Position position, double amount) implements SimulationCommand {
	
	public DampenSoilCommand {
		Objects.requireNonNull(position);
		if(!Double.isFinite(amount) || amount <=0.0) {
			throw new IllegalArgumentException("Moisture amount must be positive and finite.");
		}
	}
	
	@Override
	public void apply(SimulationContext context) {
		context.getWorld().getEnvironment().addMoisture(position, amount);

	}

}
