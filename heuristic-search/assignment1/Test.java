package assignment1;

import java.io.IOException;

import structures.Map;
import assignment1.AStar;

import java.util.Scanner;

public class Test {

	static AStar path;
	static Map map;
	public static double w;

	public static void main(String[] args) throws IOException {


		map = new Map();
		Cell start = map.getStart();
		Cell end = map.getGoal();


		//    w = 2;



		//	 Scanner myObj = new Scanner(System.in);
		//	 System.out.println("w");
		//	 double w = myObj.nextDouble();



		//    WAStar driver = new WAStar(map, 1);
		//	driver.exe();

		long startTime = System.nanoTime();

		UC driver1 = new UC(map, 0);
		driver1.exe();

		long endTime = System.nanoTime();

		long timeElapsed = endTime - startTime;

	//	System.out.println("Execution time For UC in nanoseconds  : " + timeElapsed);

	//	System.out.println("Execution time in miliseconds : " +
	//			timeElapsed / 1000000);
		
		
		long startTime2 = System.nanoTime();

		WAStar driver = new WAStar(map, 0);
		driver.exe();

		long endTime2 = System.nanoTime();

		long timeElapsed2 = endTime2 - startTime2;

	//	System.out.println("Execution time For WAstar in nanoseconds  : " + timeElapsed2);
//
	//	System.out.println("Execution time in miliseconds : " +
		//		timeElapsed2 / 1000000);

		


		long startTime1 = System.nanoTime();

		AStar driver2 = new AStar(map, 0);
		driver2.exe();


		long endTime1 = System.nanoTime();

		long timeElapsed1 = endTime1 - startTime1;
		
		System.out.println("Execution time For UC in nanoseconds  : " + timeElapsed);

		System.out.println("Execution time in miliseconds : " +
				timeElapsed / 1000000);


		System.out.println("Execution time FOR AStar in nanoseconds  : " + timeElapsed1);

		System.out.println("Execution time in miliseconds : " +
				timeElapsed1 / 1000000);

		
		System.out.println("Execution time For WAStar in nanoseconds  : " + timeElapsed2);

		System.out.println("Execution time in miliseconds : " +
				timeElapsed2 / 1000000);


		//    myObj.close();
		//	System.out.println();
		

		

	}

}
