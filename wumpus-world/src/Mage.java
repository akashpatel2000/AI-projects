 
public class Mage extends Node {

	public Mage(boolean isAgent) {
		this.isAgent = isAgent;
	}
	
	public String toString() {
		String abriv = null;
		return abriv;
	}
		
	
	public static boolean MagesMove(int currentX, int currentY, int targetX, int targetY) {
		
		int xDiff = targetX - currentX;
		int yDiff = targetY - currentY;
		
		if((xDiff == 0)&&(yDiff ==0)) {
			return false;
		}
		
		return false;
	}
	
}
