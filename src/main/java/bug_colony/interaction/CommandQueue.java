package bug_colony.interaction;

import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import bug_colony.simulation.SimulationContext;

// Thread safe handoff from UI to simulation thread
public final class CommandQueue {
	
	private final Queue<SimulationCommand> pending = new ConcurrentLinkedQueue<SimulationCommand>();
	
	// Safe to call from any thread
	public void submit(SimulationCommand command) {
		pending.add(Objects.requireNonNull(command));
	}
	
	// Call only from simulation thread
	// Returns number of commands applied
	public int drain(SimulationContext context) {
		int budget = pending.size();
		int applied = 0;
		
		for(int i = 0; i < budget; i ++) {
			SimulationCommand command = pending.poll();
			if(command == null) break;
			
			try {
				command.apply(context);
				applied ++;
			} catch (RuntimeException exception) {
				// Bad command doesnt blow up simulation
				System.err.println("Command failed: " + command);
				exception.printStackTrace();
			}
		}
		return applied;
	}
	
	public int size() {
		return pending.size();
	}
}
