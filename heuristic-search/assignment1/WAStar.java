package assignment1;

import java.awt.Point;
import java.util.ArrayList;
import structures.FringeComparator;
import structures.Map;
import java.util.PriorityQueue;
import java.util.function.Predicate;

public class WAStar {
    private PriorityQueue<Cell> fringe;
    private Map map;
    private Cell sStart;
    private Cell sGoal;
    private ArrayList<Cell> succ;
    private ArrayList<Cell> path;
    private int nodesExpanded;
    private double weight;

    public WAStar(Map m, double weight) {
        this.map = m;
        this.sStart = m.getStart();
        this.sGoal = m.getGoal();
        this.weight = weight;
        this.nodesExpanded = 0;
        this.path = new ArrayList<>();

        int idCount = 0;
        for (int r = 0; r < 120; r++) {
            for (int c = 0; c < 160; c++) {
                Cell cell = map.getMap()[r][c];
                cell.setG(Double.MAX_VALUE);
                cell.setParent(null);
                cell.setCellID(idCount++);
            }
        }

        sStart.setG(0);
        sStart.setParent(sStart);
        fringe = new PriorityQueue<>(19200, new FringeComparator());
        fringe.add(sStart);
    }

    public int exe() {
        boolean[][] closed = new boolean[120][160];
        while (!fringe.isEmpty()) {
            Cell s = fringe.poll();
            if (closed[s.getX()][s.getY()]) continue;
            closed[s.getX()][s.getY()] = true;
            nodesExpanded++;

            if (s.getX() == sGoal.getX() && s.getY() == sGoal.getY()) {
                buildPath(s);
                return 1;
            }

            setSucc(s);
            for (Cell s1 : succ) {
                if (!closed[s1.getX()][s1.getY()]) {
                    double ng = s.getG() + c(s, s1);
                    if (ng < s1.getG()) {
                        fringe.remove(s1);
                        s1.setG(ng);
                        s1.setH(0.25 * Math.sqrt(Math.pow(s1.getX() - sGoal.getX(), 2) + Math.pow(s1.getY() - sGoal.getY(), 2)));
                        s1.setF(weight * s1.getH());
                        s1.setParent(s);
                        fringe.add(s1);
                    }
                }
            }
        }
        return 0;
    }

    private void buildPath(Cell goal) {
        path.clear();
        Cell current = goal;
        while (current != null) {
            path.add(current);
            if (current.getX() == sStart.getX() && current.getY() == sStart.getY()) break;
            current = current.getParent();
        }
        java.util.Collections.reverse(path);
    }

    public ArrayList<Cell> getPath() { return path; }
    public int getNodesExpanded() { return nodesExpanded; }
    public double getPathCost() { return sGoal.getG(); }

    private void setSucc(Cell s) {
        int x = s.getX();
        int y = s.getY();
        succ = new ArrayList<>(8);
        //top left
       if(map.withinBorder(new Point(x-1,y-1))){
           succ.add(map.getCell(x-1,y-1));
       }
       //top center
       if(map.withinBorder(new Point(x-1,y))){
           succ.add(map.getCell(x-1,y));
       }
       //top right
       if(map.withinBorder(new Point(x-1,y+1))){
           succ.add(map.getCell(x-1,y+1));
       }
       //center left
       if(map.withinBorder(new Point(x,y-1))){
           succ.add(map.getCell(x,y-1));
       }
       //center right
       if(map.withinBorder(new Point(x,y+1))){
           succ.add(map.getCell(x,y+1));
       }
       //bottom left
       if(map.withinBorder(new Point(x+1,y-1))){
           succ.add(map.getCell(x+1,y-1));
       }
       //bottom center
       if(map.withinBorder(new Point(x+1,y))){
           succ.add(map.getCell(x+1,y));
       }
       //bottom right
       if(map.withinBorder(new Point(x+1,y+1))){
           succ.add(map.getCell(x+1,y+1));
       }
      
        succ.removeIf(isBlocked());
    }
    private static Predicate<Cell> isBlocked(){
        return c -> c.getCellType()==0;
    }
    private double c(Cell s, Cell s1){
        int sType = s.getCellType();
        int s1Type = s1.getCellType();
        double cost=0;
        switch (sType) {
            case 1:
                if(dir(s,s1)==1){
                    switch(s1Type){
                        case 1:case 3:
                            cost = 1;
                            break;
                        case 2:case 4:
                            cost = 1.5;
                            break;
                        default:
                            cost = 1;
                            break;
                    }
                }else{
                    switch(s1Type){
                        case 1:case 3:
                            cost = Math.sqrt(2);
                            break;
                        case 2:case 4:
                            cost = (Math.sqrt(2)+Math.sqrt(8))/2;
                            break;
                        default:
                            cost = Math.sqrt(2);
                            break;
                    }
                    
                }   break;
            case 2:
                if(dir(s,s1)==1){
                    switch(s1Type){
                        case 1:case 3:
                            cost = 1.5;
                            break;
                        case 2:case 4:
                            cost = 2;
                            break;
                        default:
                            cost = 1.5;
                            break;
                    }
                }else{
                    switch(s1Type){
                        case 1:case 3:
                            cost = (Math.sqrt(2)+Math.sqrt(8))/2;
                        case 2:case 4:
                            cost = Math.sqrt(8);
                            break;
                        default:
                            cost = (Math.sqrt(2)+Math.sqrt(8))/2;
                            break;
                    }
                    
                }   break;
            case 3:
                if(dir(s,s1)==1){
                    switch(s1Type){
                        case 1:
                            cost = 1;
                            break;
                        case 2:
                            cost = 1.5;
                            break;
                        case 3:
                            cost = 0.25;
                            break;
                        case 4:
                            cost = 0.375;
                            break;
                        default:
                            cost = 1;
                            break;
                    }
                }else{
                    switch(s1Type){
                        case 1:case 3:
                            cost = Math.sqrt(2);
                            break;
                        case 2:case 4:
                            cost = (Math.sqrt(2)+Math.sqrt(8))/2;
                            break;
                        default:
                            cost = Math.sqrt(2);
                            break;
                    }
                    
                }   break;
            case 4:
                if(dir(s,s1)==1){
                    switch(s1Type){
                        case 1:
                            cost = 1.5;
                            break;
                        case 2:
                            cost = 2;
                            break;
                        case 3:
                            cost = 0.375;
                            break;
                        case 4:
                            cost = 0.5;
                            break;
                        default:
                            cost = 1.5;
                            break;
                    }
                }else{
                    switch(s1Type){
                        case 1:case 3:
                            cost = (Math.sqrt(2)+Math.sqrt(8))/2;
                            break;
                        case 2:case 4:
                            cost = Math.sqrt(8);
                            break;
                        default:
                            cost = (Math.sqrt(2)+Math.sqrt(8))/2;
                            break;
                    }
                    
                }   break;
            default:
                break;
        }
       return cost;
    }
    private int dir(Cell s,Cell s1){
        int x = s.getX();
        int y = s.getY();
        int x1 = s1.getX();
        int y1 = s1.getY();
        if(x==x1||y==y1){ 
            return 1;
        }else return 0;   
        
    }
}
