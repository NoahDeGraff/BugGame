package bug_colony.entity.component;

import java.util.Objects;

public final class AntComponent implements Component {
	
	public enum Caste {WORKER, SOLDIER, QUEEN}
	
	private final Caste caste;
	private final int generation;
	
	public AntComponent(Caste caste, int generation) {
		if(generation < 0) throw new IllegalArgumentException("Generation cannot be negative.");
		this.caste = Objects.requireNonNull(caste);
		this.generation = generation;
	}
	
	public Caste getCaste() {return caste;}
	public int getGeneration() {return generation;}
}
