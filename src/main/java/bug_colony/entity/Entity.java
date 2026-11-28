package bug_colony.entity;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import bug_colony.entity.component.Component;

public class Entity {
	
	private final int id;
	
	private final Map<Class<? extends Component>, Component> components = new LinkedHashMap<>();
	
	public Entity(int id) {
		if(id <=0) {
			throw new IllegalArgumentException("Entity ID must be positive");
		}
		this.id = id;
	}
	
	public int getId() {
		return id;
	}
	
	public <T extends Component> void addComponent(T component) {
		Objects.requireNonNull(component,"Component cannot be null.");
		
		@SuppressWarnings("unchecked")
		Class<? extends Component> componentType = (Class<? extends Component>) component.getClass();
		
		components.put(componentType, component);
	}
	
	public <T extends Component> Optional<T> getComponent(Class<T> type) {
		Objects.requireNonNull(type, "Component type cannot be null.");
		
		Component component = components.get(type);
		if(component == null) {
			return Optional.empty();
		}
		
		return Optional.of(type.cast(component));
	}
	
	public <T extends Component> T requireComponent(Class<T> type) {
		return getComponent(type).orElseThrow(
				()->new IllegalStateException(
						"Entity " + id + " does not have "
						+ type.getSimpleName())
				);
	}
	
	public boolean hasComponent(Class<?> type) {
		return components.containsKey(type);
	}
	
	public boolean removeComponent(Class<? extends Component> type) {
		return components.remove(type) != null;
	}
	
	public Map<Class<? extends Component>, Component> getComponents() {
		return Collections.unmodifiableMap(components);
	}
}
