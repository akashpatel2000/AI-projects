 
public class Wumpus extends Node {

	public Wumpus(boolean isAgent) {
		this.isAgent = isAgent;
	}
	
	public String toString() {
		String abriv = null;
		return abriv;
	}
		
	
	public static boolean WumpusessMove(int currentX, int currentY, int targetX, int targetY) {
		
		int xDiff = targetX - currentX;
		int yDiff = targetY - currentY;
		
		if((xDiff == 0)&&(yDiff ==0)) {
			return false;
		}
		
		return false;
	}
	
}
