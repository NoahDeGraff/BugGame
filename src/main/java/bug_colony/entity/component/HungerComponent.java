package bug_colony.entity.component;

public final class HungerComponent implements Component{
	
	private double value;
	private final double maximum;
	
	public HungerComponent(double maximum, double initialValue) {
		if(!Double.isFinite(maximum) || maximum <=0 || !Double.isFinite(initialValue)
				|| initialValue < 0 || initialValue > maximum) {
			throw new IllegalArgumentException("Invalid hunger values");
		}
		this.maximum = maximum;
		this.value = initialValue;
	}
	
	public double getValue() {return value;}
	public double getMaximum() {return maximum;}
	
	public void change(double amount) {
		if (!Double.isFinite(amount)) throw new IllegalArgumentException("Amount must be finite.");
		value = Math.max(0.0, Math.min(maximum, value + amount));
	}
}
