
import java.io.FileNotFoundException;




/**
 * Search for shortest paths between start and end points on a circuit board
 * as read from an input file using either a stack or queue as the underlying
 * search state storage structure and displaying output to the console or to
 * a GUI according to options specified via command-line arguments.
 * 
 * @author mvail
 */
public class CircuitTracer {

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
	@SuppressWarnings("UnnecessaryReturnStatement")
	public CircuitTracer(String[] args) throws FileNotFoundException {
		// validate number of arguments
		if (args.length != 3) {
			printUsage();
			return; // exit the constructor immediately
		}

		// validate first argument (stack or queue)
		Storage storage;
		switch (args[0]) {
			case "-s" -> { storage = Storage.getStackInstance(); }
			case "-q" -> { storage = Storage.getQueueInstance(); }
			default -> {
				printUsage();
				return;
			}
		}

		// validate second argument (console or gui)
		switch (args[1]) {
			case "-c" -> { break; }
			case "-g" -> {
				System.out.println("GUI is currently not available.");
				return;
			}
			default -> {
				printUsage();
				return;
			}
		}

		// Attempt to read the file, throws errors
		try {
		    CircuitBoard board = new CircuitBoard(args[2]);
		} catch (Exception e) {
			System.out.println(e);
			return;
		}

		//TODO: read in the CircuitBoard from the given file
		//TODO: run the search for best paths
		//TODO: output results to console or GUI, according to specified choice
	} // constructor CircuitTracer(args)
} // class CircuitTracer
