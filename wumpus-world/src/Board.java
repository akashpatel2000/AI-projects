import java.util.Random;

public class Board {
    int row, column;

    public Board(){

    }

    Node[][] board;
    public Board(int r,int c){
        this.row = r;
        this.column = c;
        board = new Node[row][column];
    }

    public Node[][] createBoard(Node[][] board){
        int i,j;
        for (i=0; i<row; i++){
            for(j=0;j<column;j++){
                Node node = new Node();
                node.coordinates.x = i;
                node.coordinates.y = j;
                node.isPit = false;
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
          board[row-1][j].wumpus = true;
          board[row-1][j].isMaximizing = true;
          j+=2;
        }

        for (j=1;j<column;j++){
         board[0][j].hero = true;
         board[0][j].isAgent = true;
         board[row-1][j].hero = true;
         board[row-1][j].isMaximizing = true;
         j+=2;
        }

        for (j=2;j<column;j++){
            board[0][j].mage = true;
            board[0][j].isAgent = true;
            board[row-1][j].mage = true;
            board[row-1][j].isMaximizing = true;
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
}

