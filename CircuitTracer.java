import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.Border;


/**
 * Search for shortest paths between start and end points on a circuit board
 * as read from an input file using either a stack or queue as the underlying
 * search state storage structure and displaying output to the console or to
 * a GUI according to options specified via command-line arguments.
 * 
 * @author mvail
 */
public class CircuitTracer implements ActionListener {

	/** Launch the program. 
	 * 
	 * @param args three required arguments:
	 *  first arg: -s for stack or -q for queue
	 *  second arg: -c for console output or -g for GUI output
	 *  third arg: input file name 
	 */
	public static void main(String[] args) throws FileNotFoundException {
		new CircuitTracer(args); //create this with args
	}

	/** Print instructions for running CircuitTracer from the command line. */
	private void printUsage() {
		System.out.println("usage: java CircuitTracer <-s|-q> <-c|-g> <file>");
		System.out.println("  s|q :: stack or queue operations");
		System.out.println("  c|g :: console or gui interface");
	}
	
	/** 
	 * Set up the CircuitBoard and all other components based on command
	 * line arguments. Search for shortest paths and report results.
	 * 
	 * @param args command line arguments passed through from main()
	 */
	@SuppressWarnings({"UnnecessaryReturnStatement", "UseSpecificCatch"})
	public CircuitTracer(String[] args) throws FileNotFoundException {
		// validate number of arguments
		if (args.length != 3) {
			printUsage();
			return; // exit the constructor immediately
		}

		// validate first argument (stack or queue)
		Storage<TraceState> stateStore;
		switch (args[0]) {
			case "-s" -> { stateStore = Storage.getStackInstance(); }
			case "-q" -> { stateStore = Storage.getQueueInstance(); }
			default -> {
				printUsage();
				return;
			}
		}

		// validate second argument (console or gui)
		boolean guiToggle = false;
		switch (args[1]) {
			case "-c" -> { break; }
			case "-g" -> { guiToggle = true; }
			default -> {
				printUsage();
				return;
			}
		}

		// attempt to read the file, will handle exceptions
		CircuitBoard board;
		try { board = new CircuitBoard(args[2]); }
		catch (Exception e) {
			System.out.println(e);
			return;
		}

		// create list of best paths
		List<TraceState> bestPaths = new ArrayList<>(); // I added the imports for this as suggested by VSCode, I'm not sure if this is right though.

		// create trace states for every possible direction from start
		final int[][] DIRECTIONS = {
			{-1, 0}, // south
			{1, 0}, // north
			{0, -1}, // west
			{0, 1} // east
		};
		Point start = board.getStartingPoint();
		for (int[] direction : DIRECTIONS) {
			int newX = start.x + direction[0];
			int newY = start.y + direction[1];
			if (board.isOpen(newX, newY)) { // no exception handling needed thanks to CircuitBoard class
				stateStore.store(new TraceState(board, newX, newY));
			}
		}

		// search algorithm built from instructions
		while (!stateStore.isEmpty()) {
			TraceState currentState = stateStore.retrieve();
			if (currentState.isSolution()) {
				if (bestPaths.isEmpty() || currentState.pathLength() == bestPaths.get(0).pathLength()) {
					bestPaths.add(currentState);
				} else if (currentState.pathLength() < bestPaths.get(0).pathLength()) {
					bestPaths.clear();
					bestPaths.add(currentState);
				}
			} else {
				for (int[] direction : DIRECTIONS) {
					int newX = currentState.getRow() + direction[0];
					int newY = currentState.getCol() + direction[1];
					if (currentState.isOpen(newX, newY)) {
						stateStore.store(new TraceState(currentState, newX, newY));
					}
				}
			}
		}

		// output results to console or GUI, according to specified choice
		if (guiToggle) {
			// window frame
			JFrame frame = new JFrame("Circuit Tracer v0.1.0");
			frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
			frame.setPreferredSize(new Dimension(800, 600));
			Border padding = BorderFactory.createEmptyBorder(10, 10, 10, 10);

			// menu bar
			JMenuBar menubar = new JMenuBar();
			JMenu fileMenu, helpMenu;
			JMenuItem quitOption, aboutOption;

			fileMenu = new JMenu("File");
			helpMenu = new JMenu("Help");

			quitOption = new JMenuItem("Quit");
			aboutOption = new JMenuItem("About");

			quitOption.addActionListener(event -> System.exit(0)); // lambda functions!
			aboutOption.addActionListener(event -> {
				// about popup
				JFrame aboutFrame = new JFrame("About Circuit Tracer v0.1.0");
				aboutFrame.setMinimumSize(new Dimension(350, 100));

				JPanel aboutPanel = new JPanel();
				aboutPanel.setBorder(padding);

				// hate this syntax, but will work as intended
				JLabel developLabel = new JLabel("<html>Circuit Tracer v0.1.0<br><br>Developed by Amira Freeman<br>(aidenfreeman@u.boisestate.edu)</html>");

				aboutPanel.add(developLabel);
				aboutFrame.add(aboutPanel);

				aboutFrame.pack();
				aboutFrame.setLocationRelativeTo(null);
				aboutFrame.setVisible(true);
			});

			fileMenu.add(quitOption);
			helpMenu.add(aboutOption);

			menubar.add(fileMenu);
			menubar.add(helpMenu);

			// circuit trace panel
			JPanel tracerPanel = new JPanel();
			tracerPanel.setPreferredSize(new Dimension(590, 580));

			// track all solutions and original board in Swing-friendly manner
			// this was a pain in the ass
			List<CircuitBoard> displayBoards = new ArrayList<>();
			DefaultListModel<String> listModel = new DefaultListModel<>();
			JList<String> boardList = new JList<>(listModel);

			displayBoards.add(board);
			listModel.addElement("Original board");
			for (int i = 0; i < bestPaths.size(); i++) {
				displayBoards.add(bestPaths.get(i).getBoard());
				listModel.addElement("Solution " + (i + 1));
			}

			boardList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
			boardList.addListSelectionListener(event -> {
				int index = boardList.getSelectedIndex();
				if (!event.getValueIsAdjusting() && index >= 0) { // not busy and index is valid
					redrawBoard(tracerPanel, displayBoards.get(index));
				}
			});
			boardList.setSelectedIndex(0); // shows original board at start

			// solutions panel
			JScrollPane solutionsPanel = new JScrollPane(boardList);
			solutionsPanel.setPreferredSize(new Dimension(200,580));
			solutionsPanel.setMinimumSize(new Dimension(150,300));

			// main panel
			JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tracerPanel, solutionsPanel);
			splitPane.setBorder(padding);
			splitPane.setResizeWeight(1.0); // all free space is given to the tracer panel

			// render
			frame.setJMenuBar(menubar);
			frame.setContentPane(splitPane);
			frame.pack();
			frame.setLocationRelativeTo(null); // center of screen, for some reason
			frame.setVisible(true);
		} else {
			for (TraceState path : bestPaths) {
				System.out.println(path.toString());
			}
		}
	} // constructor CircuitTracer(args)

	/**
	 * Redraws the circuit tracer panel from the GUI when an option
	 * from the solutions menu is clicked.
	 * 
	 * @param panel Tracer panel to redraw
	 * @param board New board to redraw
	 */
	private void redrawBoard(JPanel panel, CircuitBoard board) {
		panel.removeAll();
		panel.setLayout(new GridLayout(board.numRows(), board.numCols()));

		for (int i = 0; i < board.numRows(); i++) {
			for (int j = 0; j < board.numCols(); j++) {
				char character = board.charAt(i, j);

				JLabel cell = new JLabel(Character.toString(character), SwingConstants.CENTER);
				cell.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 30));
				cell.setOpaque(true);
				cell.setBorder(BorderFactory.createLineBorder(Color.GRAY));
				cell.setForeground(Color.WHITE);

				switch (character) {
					case 'X' -> cell.setBackground(Color.DARK_GRAY);
					case '1', '2' -> {
						cell.setBackground(Color.GREEN);
						cell.setForeground(Color.BLACK);
					}
					case 'T' -> cell.setBackground(Color.RED);
					default -> cell.setBackground(Color.WHITE);
				}
				panel.add(cell);
			}
		}

		panel.revalidate();
		panel.repaint();
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		// this method does not perform anything, as everything is handled from the constructor
	} 
} // class CircuitTracer
