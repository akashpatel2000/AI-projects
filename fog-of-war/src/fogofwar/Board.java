package fogofwar;


import java.util.Random;


public class Board {
	int row, column;
	
	public Board(){

    }

	public Board(int r,int c){
		this.row = r;
		this.column = c;
		board = new Node[row][column];
	}

	Node[][] board;

	public Node[][] createBoard(Node[][] board){
		int i,j;
		for (i=0; i<row; i++){
			for(j=0;j<column;j++){
				Node node = new Node();
				node.coordinates.x = i;
				node.coordinates.y = j;
				node.isPit = false;
				node.probabilityP = 0;
				node.probabilityW = 0;
				node.probabilityH = 0;
				node.probabilityM = 0;

				board[i][j] = node;
			}
		}
		board = PitGenerator(board);
		board = makePieces(board);

		return board;
	}

	public Node[][] PitGenerator(Node[][] board){
		int i,j,count = 0;
		for(i=1;i<row-1;i++){
			count = 0;
			for(j=0;j<column;j++){

				double p = (column - 1) / 3.0 ;

				Random rnd = new Random();

				while (count < Math.round(p)) {
					int x = rnd.nextInt(column-1);
					if(board[i][x].isPit){
						continue;
					}
					board[i][x].isPit = true;
					count++;
					continue;

				}
				break;
			}
		}
		return board;
	}

	public Node[][] makePieces(Node[][] board){
		int j;
		for(j=0;j<column;j++){
			board[0][j].wumpus = true;
			board[0][j].isAgent = true;
			board[0][j].probabilityW = 1;
			board[0][j].probabilityH = 0;
			board[0][j].probabilityM = 0;
			board[0][j].probabilityP = 0;

			board[row-1][j].wumpus = true;
			board[row-1][j].isAgent = false;
			board[row-1][j].probabilityW = 1;
			board[row-1][j].probabilityH = 0;
			board[row-1][j].probabilityM = 0;
			board[row-1][j].probabilityP = 0;
			j+=2;
		}

		for (j=1;j<column;j++){
			board[0][j].hero = true;
			board[0][j].isAgent = true;
			board[0][j].probabilityW = 0;
			board[0][j].probabilityH = 1;
			board[0][j].probabilityM = 0;
			board[0][j].probabilityP = 0;

			board[row-1][j].hero = true;
			board[row-1][j].isAgent = false;
			board[row-1][j].probabilityW = 0;
			board[row-1][j].probabilityH = 1;
			board[row-1][j].probabilityM = 0;
			board[row-1][j].probabilityP = 0;
			j+=2;
		}

		for (j=2;j<column;j++){
			board[0][j].mage = true;
			board[0][j].isAgent = true;
			board[0][j].probabilityW = 0;
			board[0][j].probabilityH = 0;
			board[0][j].probabilityM = 1;
			board[0][j].probabilityP = 0;

			board[row-1][j].mage = true;
			board[row-1][j].isAgent = false;
			board[row-1][j].probabilityW = 0;
			board[row-1][j].probabilityH = 0;
			board[row-1][j].probabilityM = 1;
			board[row-1][j].probabilityP = 0;            
			j+=2;
		}

		return board;
	}

	public Node getNode(int cx, int cy, Node[][] b){

		int i,j;
		for(i=0;i<row;i++){
			for(j=0;j<column;j++){
				if(i == cx && j == cy){
					return b[i][j];
				}
			}
		}
		return null;
	}
	
	
	public Board(Node[][] input, int x, int y) {
		
		Node[][] board1 = new Node[x][y];

	for (int i=0; i<x; i++){
			for(int j=0;j<y;j++){
				
				board1[i][j] = input[i][j];
			}	
		}
	}
	
	
	
	public Node[][] copyBoard(Node[][] board , int rows , int columns){
		Node[][] board1 = new Node[rows][columns];
		int i,j;
		for (i=0; i<row; i++){
			for(j=0;j<column;j++){
				board1[i][j] = board[i][j];
			}
		}
		return board1;
	}
	
	public void printBoard(Node[][] board) {
		int i, j;
		for (i=0; i<row; i++){
			System.out.print("\n");
			for(j=0;j<column;j++){
				
				if(board[i][j].wumpus == true) {
					System.out.print(" W ");
				}else if(board[i][j].hero == true) {
					System.out.print(" H ");
				}else if(board[i][j].mage == true) {
					System.out.print(" M ");
				}else if(board[i][j].isPit == true) {
					System.out.print(" P ");
				}else {
					System.out.print("   ");
				}
			
			
				}
			}
		}
	}
	
	


