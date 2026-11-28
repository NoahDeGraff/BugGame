package bug_colony.interaction;

import bug_colony.simulation.SimulationContext;

/**
 * A player action that changes the simulation
 * 
 * Created on any thread, usually UI, but only ever
 * applied by the simulation thread at the start of a tick.
 * Should be immutable and validate own input defensively.
 * 
 */
public interface SimulationCommand {
	
	void apply(SimulationContext context);
}
