package bug_colony;

import bug_colony.application.GameApplication;

public final class Main {
	public static void main(String[] args) {
		GameApplication application = new GameApplication();
		Runtime.getRuntime().addShutdownHook(new Thread(application::stop, "application-shutdown"));
		
		application.start();
	}

}
