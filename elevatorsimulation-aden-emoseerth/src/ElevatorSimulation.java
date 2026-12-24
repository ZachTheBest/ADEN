import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.stage.Stage;
import passengers.Passengers;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import building.ElStates;
import javafx.animation.*;
import javafx.util.Duration;

import javafx.scene.shape.Rectangle;

// TODO: Auto-generated Javadoc
/**
 * The Class ElevatorSimulation.
 *
 * @author Vihaan Mishra The Class ElevatorSimulation.
 */
//TODO: Auto-generated Javadoc
public class ElevatorSimulation extends Application {

	/** Instantiate the GUI fields. */
	private ElevatorSimController controller;

	/** The num floors. */
	private final int NUM_FLOORS;

	/** The time lbl. */
	private Label timeLbl;

	/** The elev pass lbl. */
	private Label elevPassLbl;

	/** The up call lbl. */
	private Label[] upCallLbl;

	/** The down call lbl. */
	private Label[] downCallLbl;

	/** The move state lbl. */
	private Label moveStateLbl;

	/** The elev count lbl. */
	private Label elevCountLbl;

	/** The elev rect. */
	private Rectangle elevRect;

	/** The timeline. */
	private Timeline timeline;

	/** The Constant FLOOR_HEIGHT. */
	private static final double FLOOR_HEIGHT = 70;

	/** The Constant SHAFT_WIDTH. */
	private static final double SHAFT_WIDTH = 80;

	/** The Constant WINDOW_HEIGHT. */
	private static final double WINDOW_HEIGHT = 650;

	/** The Constant WINDOW_WIDTH. */
	private static final double WINDOW_WIDTH = 800;

	/** The Constant BUILD_PER_ELEV. */
	private static final double BUILD_PERELEV = 140;

	/** The Constant ELEV_HEIGHT_VAL. */
	private static final double ELEV_HEIGHT_VAL = 20;

	/** The Constant ELEV_WIDTH_VAL. */
	private static final double ELEV_WIDTH_VAL = 0.6;

	/** The Constant Y_VAL. */
	private static final double Y_VAL = 18;

	/** The Constant EIGHT. */
	private static final double EIGHT = 8;

	/** The Constant FIVE. */
	private static final double FIVE = 5;

	/** The Constant TWO. */
	private static final double TWO = 2;

	/** The Constant DEFAULT_MILLIS_PER_TICK. */
	private static final int DEFAULT_MILLIS_PER_TICK = 250;

	/** The Constant MIN_FLOORS. */
	private static final int MIN_FLOORS = 1;

	/** The Constant MAX_FLOORS. */
	private static final int MAX_FLOORS = 20;

	/** The Constant THIRTY. */
	private static final int THIRTY = 30;

	/** The Constant FORTY. */
	private static final int FORTY = 40;

	/** The Constant TEN. */
	private static final int TEN = 10;

	/** The Constant FIFTY. */
	private static final int FIFTY = 50;
	/** The curr floor. */
	private int currFloor;

	/** The passengers. */
	private int passengers;

	/** The time. */
	private int time;

	/** you MUST use millisPerTick as the duration for your timeline. */
	private static int millisPerTick = 250;

	/**
	 * Instantiates a new elevator simulation.
	 */
	public ElevatorSimulation() {
		controller = new ElevatorSimController(this);
		NUM_FLOORS = controller.getNumFloors();
		currFloor = 0;
	}

	/**
	 * Start.
	 *
	 * @param primaryStage the primary stage
	 * @throws Exception the exception
	 */
	@Override
	public void start(Stage primaryStage) throws Exception {
		// You need to design the GUI. Note that the test name should
		// appear in the Title of the window!!

		// TODO: Complete your GUI, including adding any helper methods.
		// Meet the 30 line limit...
		BorderPane main = new BorderPane();

		guiTop(main);
		guiCenter(main);
		guiBottom(main);

		primaryStage.setScene(new Scene(main, WINDOW_HEIGHT, WINDOW_WIDTH));
		primaryStage.setTitle("Elevator Simulation - " + controller.getTestName());
		primaryStage.show();

		updateElevatorVisual(0, ElStates.STOP, 0);
	}

	/**
	 * Gui top.
	 *
	 * @param main the main
	 */
	private void guiTop(BorderPane main) {
		// TODO Auto-generated method stub
		timeLbl = new Label("Time: 0");
		timeLbl.setStyle("-fx-font-size: 20px;");
		StackPane top = new StackPane(timeLbl);
		main.setTop(timeLbl);
	}

	/**
	 * Gui center.
	 *
	 * @param main the main
	 */
	private void guiCenter(BorderPane main) {
		HBox center = createCenterBox();
		VBox box = createFloorLabels();
		Pane elevPane = createElevatorPane();
		VBox calls = createCallButtons();

		center.getChildren().addAll(box, elevPane, calls);
		main.setCenter(center);
	}

	/**
	 * Creates the center HBox layout for the GUI.
	 *
	 * @return the center HBox
	 */
	private HBox createCenterBox() {
		HBox center = new HBox(ELEV_HEIGHT_VAL);
		center.setAlignment(Pos.CENTER);
		return center;
	}

	/**
	 * Creates the floor labels (numbered from top to bottom).
	 *
	 * @return VBox containing floor labels
	 */
	private VBox createFloorLabels() {
		VBox box = new VBox();
		for (int f = NUM_FLOORS; f >= 1; f--) {
			Label label = new Label(String.valueOf(f));
			label.setPrefHeight(FLOOR_HEIGHT);
			label.setAlignment(Pos.CENTER);
			label.setStyle("-fx-font-size: 16px");
			box.getChildren().add(label);
		}
		return box;
	}

	/**
	 * Creates the elevator pane (shaft, elevator, and movement labels).
	 *
	 * @return Pane containing the elevator components
	 */
	private Pane createElevatorPane() {
		Pane elevPane = new Pane();
		elevPane.setPrefSize(BUILD_PERELEV, FLOOR_HEIGHT * NUM_FLOORS);

		Rectangle shaft = createElevatorShaft();
		elevPane.getChildren().add(shaft);
		
		double lineWidth = FORTY * TEN;
		double paneCenter = BUILD_PERELEV / 2;
		for (int i = 0; i <= NUM_FLOORS; i++) {
		    Rectangle line = new Rectangle(lineWidth, 1);
		    line.setLayoutX(paneCenter - lineWidth / TWO);
		    line.setLayoutY(i * FLOOR_HEIGHT);
		    line.setStyle("-fx-fill: black;");
		    elevPane.getChildren().add(line);
		}

		elevCountLbl = createElevatorCountLabel();
		elevRect = createElevatorRectangle();
		moveStateLbl = createMoveStateLabel();

		elevPane.getChildren().addAll(elevRect, elevCountLbl, moveStateLbl);
		return elevPane;
	}

	/**
	 * Creates the elevator shaft rectangle.
	 *
	 * @return the elevator shaft rectangle
	 */
	private Rectangle createElevatorShaft() {
		Rectangle shaft = new Rectangle(SHAFT_WIDTH, FLOOR_HEIGHT * NUM_FLOORS);
		shaft.setFill(null);
		shaft.setStrokeWidth(TWO);
		shaft.setLayoutX(THIRTY);
		return shaft;
	}

	/**
	 * Creates the elevator count label.
	 *
	 * @return the elevator count label
	 */
	private Label createElevatorCountLabel() {
		Label label = new Label("0");
		label.setStyle("-fx-font-size: 14px;");
		return label;
	}

	/**
	 * Creates the elevator moving rectangle.
	 *
	 * @return the elevator rectangle
	 */
	private Rectangle createElevatorRectangle() {
		Rectangle rectangle = new Rectangle(SHAFT_WIDTH - ELEV_HEIGHT_VAL, FLOOR_HEIGHT * ELEV_WIDTH_VAL);
		rectangle.setLayoutX(FORTY);
		rectangle.setStyle("-fx-fill: lightgray; -fx-stroke:black;");
		return rectangle;
	}

	/**
	 * Creates the label to show elevator movement state.
	 *
	 * @return the move state label
	 */
	private Label createMoveStateLabel() {
		Label label = new Label("");
		label.setLayoutX(FORTY);
		label.setStyle("-fx-font-size:12px;");
		return label;
	}

	/**
	 * Creates the call buttons for each floor (up and down).
	 *
	 * @return VBox containing the call buttons
	 */
	private VBox createCallButtons() {
		VBox calls = new VBox();
		upCallLbl = new Label[NUM_FLOORS + 1];
		downCallLbl = new Label[NUM_FLOORS + 1];

		for (int f = NUM_FLOORS; f >= 1; f--) {
			VBox one = new VBox(2);
			one.setPrefHeight(FLOOR_HEIGHT);
			one.setAlignment(Pos.CENTER); // centering the passenger arrow queues

			upCallLbl[f] = new Label("▲");
			downCallLbl[f] = new Label("▼");

			one.getChildren().addAll(upCallLbl[f], downCallLbl[f]);
			calls.getChildren().add(one);
		}
		return calls;
	}

	/**
	 * Gui bottom.
	 *
	 * @param main the main
	 */
	private void guiBottom(BorderPane main) {
		// TODO Auto-generated method stub
		Button run = new Button("Run");
		Button step = new Button("Step");
		Button stepBy = new Button("Step By:");
		Button log = new Button("Log");
		TextField stepByField = new TextField();
		stepByField.setPrefWidth(FIFTY);
		elevPassLbl = new Label("Passengers: 0");
		run.setOnAction(e -> startTimeline());
		step.setOnAction(e -> controller.stepSim());
		stepBy.setOnAction(e -> {
			try {
				int n = Integer.parseInt(stepByField.getText());
				for (int i = 0; i < n; i++) {
					controller.stepSim();
				}
			} catch (Exception ex) {
			}
		});
		log.setOnAction(e -> controller.enableLogging());

		HBox buttons = new HBox(TEN, run, step, stepBy, stepByField, log, elevPassLbl);
		buttons.setAlignment(Pos.CENTER);
		main.setBottom(buttons);
	}

	/**
	 * Update time.
	 *
	 * @param stepCnt the step cnt
	 */
	public void updateTime(int stepCnt) {
		// TODO Auto-generated method stub
		timeLbl.setText("Time: " + stepCnt);
	}

	/**
	 * Update floors.
	 *
	 * @param p the p
	 */
	public void updateFloors(Passengers p) {
		// TODO Auto-generated method stub
		int f = p.getOnFloor() + 1;
		boolean up = p.getDestFloor() > p.getOnFloor();
		if (up) {
			upCallLbl[f].setText("▲ " + p.getNumPass());
		} else {
			downCallLbl[f].setText("▼ " + p.getNumPass());
		}
	}

	/**
	 * Update floor counts.
	 *
	 * @param floor     the floor
	 * @param upCount   the up count
	 * @param downCount the down count
	 */
	public void updateFloorCounts(int floor, int upCount, int downCount) {
		// TODO Auto-generated method stub
		int f = floor + 1;
		upCallLbl[f].setText(upCount > 0 ? "▲ " + upCount : "▲");
		downCallLbl[f].setText(downCount > 0 ? "▼ " + downCount : "▼");
	}

	/**
	 * Update elevator state.
	 *
	 * @param states    the states
	 * @param currFloor the curr floor
	 * @param dir       the dir
	 * @param numPass   the num pass
	 */
	public void updateElevatorState(int states, int currFloor, int dir, int numPass) {
		// TODO Auto-generated method stub
		ElStates state = ElStates.values()[states];
		elevPassLbl.setText("Passengers: " + numPass);
		elevCountLbl.setText(String.valueOf(numPass));
		updateElevatorVisual(currFloor, state, dir);
	}

	/**
	 * Update elevator visual.
	 *
	 * @param floor the floor
	 * @param state the state
	 * @param dir   the dir
	 */
	private void updateElevatorVisual(int floor, ElStates state, int dir) {
		// TODO Auto-generated method stub
		double lower = FIVE;
		double y = (NUM_FLOORS - 1 - floor) * FLOOR_HEIGHT + (FLOOR_HEIGHT - elevRect.getHeight()) / TWO + lower;
		elevRect.setLayoutY(y);
		elevCountLbl.setLayoutX(elevRect.getLayoutX() + elevRect.getWidth() / TWO - FIVE);
		elevCountLbl.setLayoutY(y + elevRect.getHeight() / TWO - EIGHT);
		moveStateLbl.setLayoutY(y - (TEN + FIVE));
		moveStateLbl.setText(stateSymbol(state, dir));
	}

	/**
	 * State symbol.
	 *
	 * @param state the state
	 * @param dir   the dir
	 * @return the string
	 */
	private String stateSymbol(ElStates state, int dir) {
		// TODO Auto-generated method stub
		switch (state) {
		case STOP:
			return "          ■"; // my way of centering it. Easier than making extra methods
		case MVTOFLR:
			return dir > 0 ? "          ▲" : "          ▼";
		case MV1FLR:
			return dir > 0 ? "          △" : "          ▽";
		case OPENDR:
			return "        ◀ ▶";
		case OFFLD:
			return "        --▶";
		case BOARD:
			return "        ◀--";
		case CLOSEDR:
			return "        ▶ ◀";
		default:
			return "          ■";
		}
	}

	/**
	 * End sim.
	 */
	public void endSim() {
		// TODO Auto-generated method stub
		if (timeline != null) {
			timeline.stop();
		}
	}

	/**
	 * Start timeline.
	 */
	private void startTimeline() {
		// TODO Auto-generated method stub
		if (timeline != null) {
			timeline.stop();
		}
		timeline = new Timeline(new KeyFrame(Duration.millis(millisPerTick), e -> controller.stepSim()));
		timeline.setCycleCount(Animation.INDEFINITE);
		timeline.play();
	}

	/**
	 * The main method. Allows command line to modulate the speed of the simulation.
	 *
	 * @param args the arguments
	 */
	public static void main(String[] args) {
		if (args.length > 0) {
			for (int i = 0; i < args.length - 1; i++) {
				if ("-m".equals(args[i])) {
					try {
						ElevatorSimulation.millisPerTick = Integer.parseInt(args[i + 1]);
					} catch (NumberFormatException e) {
						System.out.println("Unable to update millisPerTick to " + args[i + 1]);
					}
				}
			}
		}
		Application.launch(args);
	}
}