package roadgraph;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.HashMap;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import geography.GeographicPoint;
import util.GraphLoader;

@TestMethodOrder(OrderAnnotation.class)
class TSPGraphTest {
	static TSPGraph tsp;
	static HashMap<String, GeographicPoint> capitalsMap;
	static HashMap<GeographicPoint,String> reverseMap;
	static ArrayList<GeographicPoint> expectPoints = new ArrayList<GeographicPoint>();
	static ArrayList<GeographicPoint> pointsList;
	static HashMap<String,Double> greedyCap;
	static HashMap<String,Double> optimizedCap;
	
	@BeforeAll
	static void setUpBeforeClass() throws Exception {
		capitalsMap = new HashMap<String, GeographicPoint>();
		tsp = new TSPGraph();
		GraphLoader.loadCapitals("data/testdata/statecapitals.map", tsp, capitalsMap);
		tsp.reverseMap(capitalsMap);
		reverseMap = tsp.getReverseCapMap();	
	}

	@AfterAll
	static void tearDownAfterClass() throws Exception {
	}

	@BeforeEach
	void setUp() throws Exception {
	}

	@AfterEach
	void tearDown() throws Exception {
	}

	void initExpectData(String fileName) {
		File file = new File("data/graders/tsp/"+fileName);
		expectPoints.clear();
		try {
			BufferedReader br = new BufferedReader(new FileReader(file));
			String line = "";
			while ((line =br.readLine())!=null) {
				expectPoints.add(capitalsMap.get(line));
			}
			br.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	void initAllRouteData(String fileName) {
		File file = new File("data/graders/tsp/"+fileName);
		greedyCap = new HashMap<String, Double>();
		optimizedCap = new HashMap<String, Double>();
		try {
			BufferedReader br = new BufferedReader(new FileReader(file));
			String line = "";
			while ((line =br.readLine())!=null) {
				String[] tokens = line.split(",");
				greedyCap.put(tokens[0], Double.parseDouble(tokens[1]));
				optimizedCap.put(tokens[0], Double.parseDouble(tokens[2]));
			}
			br.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	
	@Test
	@Order(1)
	void testBasicGreedy1() {
		initExpectData("basicgreedy1.txt");
		pointsList = new ArrayList<GeographicPoint>();
		System.out.println("\n\nTesting Greedy optimization with subset of capitals");
		String[] capList = { "Phoenix", "Albany", "Columbus", "Cheyenne", "Baton Rouge", "St. Paul", "Jackson",
				"Helena", "Springfield", "Honolulu", "Topeka" };
		for (int i = 0; i < capList.length; i++) {
			pointsList.add(capitalsMap.get(capList[i]));
		}

		System.out.println("Executing GreedySearch 1...");
		ArrayList<GeographicPoint> path = tsp.TSPSearch(pointsList);
		assertEquals(expectPoints.size(),path.size());
		for (int i = 0; i < expectPoints.size(); i++) {
			System.out.printf("   E: %-20s A: %s\n",reverseMap.get(expectPoints.get(i)),reverseMap.get(path.get(i)));
			assertEquals(expectPoints.get(i),path.get(i));
		}
		assertEquals(19218.30,tsp.getGreedyPathLength(),0.005);
		
		System.out.println("\nOptimizing GreedySearch 1 path...");
		initExpectData("optimizedgreedy1.txt");
		path = tsp.optimizeGreedyPath(path);
		assertEquals(expectPoints.size(),path.size());
		for (int i = 0; i < expectPoints.size(); i++) {
			System.out.printf("   E: %-20s A: %s\n",reverseMap.get(expectPoints.get(i)),reverseMap.get(path.get(i)));
			assertEquals(expectPoints.get(i),path.get(i));
		}
		assertEquals(18018.73,tsp.getOptimizedPathLength(),0.005);
	}

	@Test
	@Order(2)
	void testBasicGreedy2() {
		initExpectData("basicgreedy2.txt");
		pointsList = new ArrayList<GeographicPoint>();
		System.out.println("\n\nTesting Greedy optimization with subset of capitals");
		String[] capList = { "Phoenix", "Albany", "Columbus", "Cheyenne", "Baton Rouge", "St. Paul", "Jackson",
				"Helena", "Springfield", "Honolulu", "Topeka" };
		for (int i = 0; i < capList.length; i++) {
			pointsList.add(capitalsMap.get(capList[i]));
		}

		System.out.println("Executing GreedySearch 2...");
		ArrayList<GeographicPoint> path = tsp.TSPSearch(pointsList,capitalsMap.get("St. Paul"));
		assertEquals(expectPoints.size(),path.size());
		for (int i = 0; i < expectPoints.size(); i++) {
			System.out.printf("   E: %-20s A: %s\n",reverseMap.get(expectPoints.get(i)),reverseMap.get(path.get(i)));
			assertEquals(expectPoints.get(i),path.get(i));
		}
		assertEquals(22740.38,tsp.getGreedyPathLength(),0.005);
		
		System.out.println("\nOptimizing GreedySearch 2 path...");
		initExpectData("optimizedgreedy2.txt");
		path = tsp.optimizeGreedyPath(path);
		assertEquals(expectPoints.size(),path.size());
		for (int i = 0; i < expectPoints.size(); i++) {
			System.out.printf("   E: %-20s A: %s\n",reverseMap.get(expectPoints.get(i)),reverseMap.get(path.get(i)));
			assertEquals(expectPoints.get(i),path.get(i));
		}
		assertEquals(18018.73,tsp.getOptimizedPathLength(),0.005);
	}

	@Test
	@Order(3)
	void testFullGreedy() {
		initExpectData("greedyStateCap.txt");
		pointsList = new ArrayList<GeographicPoint>();
		System.out.println("\n\nTesting Greedy optimization with state capitals, starting in Sacramento");
		for (GeographicPoint pt : reverseMap.keySet()) {
			pointsList.add(pt);
		}

		System.out.println("Executing GreedySearch of State Capitals...");
		ArrayList<GeographicPoint> path = tsp.TSPSearch(pointsList,capitalsMap.get("Sacramento"));
		assertEquals(expectPoints.size(),path.size());
		for (int i = 0; i < expectPoints.size(); i++) {
			System.out.printf("   E: %-20s A: %s\n",reverseMap.get(expectPoints.get(i)),reverseMap.get(path.get(i)));
			assertEquals(expectPoints.get(i),path.get(i));
		}
		assertEquals(31522.51,tsp.getGreedyPathLength(),0.05);
		
		System.out.println("\nOptimizing Greedy State Capitals path...");
		initExpectData("optimizedStateCap.txt");
		path = tsp.optimizeGreedyPath(path);
		assertEquals(expectPoints.size(),path.size());
		for (int i = 0; i < expectPoints.size(); i++) {
			System.out.printf("   E: %-20s A: %s\n",reverseMap.get(expectPoints.get(i)),reverseMap.get(path.get(i)));
			assertEquals(expectPoints.get(i),path.get(i));
		}
		assertEquals(27217.71,tsp.getOptimizedPathLength(),0.05);
	}

	@Test
	@Disabled
	@Order(4)
	void testFullGreedyAllPossibleStart() {
		pointsList = new ArrayList<GeographicPoint>();
		initAllRouteData("allStateCapRoutes.txt");
		
		System.out.println("\n\nTesting Greedy optmization - with all capitals, random starting point");
		for (GeographicPoint pt : reverseMap.keySet()) {
			pointsList.add(pt);
		}

		String startCity = "";		
		for (GeographicPoint pt : pointsList) {
			startCity = reverseMap.get(pt);
			ArrayList<GeographicPoint> path = tsp.TSPSearch(pointsList,capitalsMap.get(startCity));
			assertEquals(pointsList.size() + 1,path.size());
			assertEquals(greedyCap.get(startCity),tsp.getGreedyPathLength(),0.05);

			path = tsp.optimizeGreedyPath(path);
			assertEquals(pointsList.size() + 1,path.size());
			assertEquals(optimizedCap.get(startCity),tsp.getOptimizedPathLength(),0.05);
//			System.out.printf("%s,%.2f,%.2f\n",startCity,tsp.getGreedyPathLength(),tsp.getOptimizedPathLength());
		}
	}

}
