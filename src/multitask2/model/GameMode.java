package multitask2.model;

public enum GameMode {
	STANDARD(Integer.MAX_VALUE, false, 10, false),
	CHALLENGE(3, true, 0, false),
	SWITCH(Integer.MAX_VALUE, false, 0, true);
	
	private final int maxGames;
	private final boolean shuffle;
	private final int activationInterval;
	private final boolean singleControl;
	
	private GameMode(int maxGames, boolean shuffle, int activationInterval, boolean singleControl){
		if(maxGames <= 0 || activationInterval < 0) {
			throw new IllegalArgumentException("maxGames <= 0 or activationInterval < 0");
		}
		this.maxGames = maxGames;
		this.activationInterval = activationInterval;
		this.shuffle = shuffle;
		this.singleControl = singleControl;
	}
	
	public int maxGames() {
		return this.maxGames;
	}
	
	public boolean shuffle() {
		return this.shuffle;
	}
	
	public int activationInterval() {
		return this.activationInterval;
	}
	
	public boolean singleControl() {
		return this.singleControl;
	}
}
