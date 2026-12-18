package fogofwar;

import java.util.PriorityQueue;
import java.util.Scanner;

public class MiniMax {

    int rows,columns;
    PriorityQueue<Node> NodeQueue = new PriorityQueue<>();


    public int alphaBeta(Node node, int depth, int aplpha, int beta, boolean isMaximizing){
      if(depth == 0 || node.isTerminal){
          return node.heuristic;
      }

      int value;

      if(isMaximizing){
          value = Integer.MIN_VALUE;

      }
      else{
          value = Integer.MAX_VALUE;
      }

      return 0;
    }

    public static void main(String args[]){
     Scanner sc = new Scanner(System.in);
     MiniMax ab = new MiniMax();

     
     
     System.out.print("Enter dimension d: ");
     
     ab.rows = sc.nextInt();
     while((ab.rows % 3)!=0)
     {
    	 System.out.println("Input error. Please input a multiple of 3");
    	 ab.rows = sc.nextInt();
     }
     ab.columns = ab.rows;

     Board obj = new Board(ab.rows, ab.columns);
     obj.board = obj.createBoard(obj.board);
     
     GUI.main(ab.rows,ab.columns, obj.board);
     
     sc.close();

   }
}
