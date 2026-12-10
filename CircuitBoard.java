import java.awt.Point;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Represents a 2D circuit board as read from an input file.
 *  
 * @author mvail
 */
public class CircuitBoard {
	/** current contents of the board */
	private char[][] board;
	/** location of row,col for '1' */
	private Point startingPoint;
	/** location of row,col for '2' */
	private Point endingPoint;

	//constants you may find useful
	private final int ROWS; //initialized in constructor
	private final int COLS; //initialized in constructor
	private final char OPEN = 'O';	//capital 'o', an open position
	private final char CLOSED = 'X';//a blocked position
	private final char TRACE = 'T';	//part of the trace connecting 1 to 2
	private final char START = '1';	//the starting component
	private final char END = '2';	//the ending component
	private final String ALLOWED_CHARS = "OXT12"; //useful for validating with indexOf

	/** Construct a CircuitBoard from a given board input file, where the first
	 * line contains the number of rows and columns as ints and each subsequent
	 * line is one row of characters representing the contents of that position.
	 * Valid characters are as follows:
	 *  'O' an open position
	 *  'X' an occupied, unavailable position
	 *  '1' first of two components needing to be connected
	 *  '2' second of two components needing to be connected
	 *  'T' is not expected in input files - represents part of the trace
	 *   connecting components 1 and 2 in the solution
	 * 
	 * @param filename
	 * 		file containing a grid of characters
	 * @throws FileNotFoundException if Scanner cannot open or read the file
	 * @throws InvalidFileFormatException for any file formatting or content issue
	 */
	public CircuitBoard(String filename) throws FileNotFoundException {
		// throw FileNotFoundException if Scanner cannot read the file
		try (Scanner fileScan = new Scanner(new File(filename))) {
			// throw exception for empty file
			if (!fileScan.hasNextLine()) {
				throw new InvalidFileFormatException("File is empty");
			}

			// Instantiate rows and cols variables, enforce format standards for rows/cols header
			try (Scanner header = new Scanner(fileScan.nextLine())) {
				try {
					ROWS = Integer.parseInt(header.next());
					COLS = Integer.parseInt(header.next());
				} catch (NumberFormatException e) { // Parsing fails, suggesting non-integer value
					throw new InvalidFileFormatException("Non-integer values present in header");
				} catch (NoSuchElementException e) { // .next() fails, suggesting lack of value(s)
					throw new InvalidFileFormatException("Insufficient values in header");
				}
				if (header.hasNext()) { // Too many values in header
					throw new InvalidFileFormatException("Excessive values in header");
				}
			} // inner try-with-resources
			if (ROWS < 1 || COLS < 1) {
				throw new InvalidFileFormatException("At least one dimension is less than one in header");
			}
			board = new char[ROWS][COLS];

			// Populate the board array (char[][]), enforce format standards for board
			for (int i = 0; i < ROWS; i++) {
				if (!fileScan.hasNextLine()) {
					throw new InvalidFileFormatException("Insufficient rows");
				}

				try (Scanner lineScan = new Scanner(fileScan.nextLine())) {
					for (int j = 0; j < COLS; j++) {
						if (!lineScan.hasNext()) {
							throw new InvalidFileFormatException("Insufficient columns in at least one row");
						}

						char currentChar = lineScan.next().charAt(0);
						if (ALLOWED_CHARS.indexOf(currentChar) < 0) {
							throw new InvalidFileFormatException("Invalid character '" + currentChar + "'");
						}

						this.board[i][j] = currentChar;

						if (currentChar == START) {
							if (startingPoint != null) {
								throw new InvalidFileFormatException("Multiple starting points");
							}
							startingPoint = new Point(i, j);
						} else if (currentChar == END) {
							if (endingPoint != null) {
								throw new InvalidFileFormatException("Multiple ending points");
							}
							endingPoint = new Point(i, j);
						}
					}// inner loop

					if (lineScan.hasNext()) {
						throw new InvalidFileFormatException("Excessive columns in at least one row");
					}
				} // inner try-with-resources
			} // outer loop

			// Lines present after board
			while (fileScan.hasNextLine()) {
				// Non-empty lines present after board
				if (!fileScan.nextLine().trim().isEmpty()) {
					throw new InvalidFileFormatException("Excessive rows");
				}
			}

			// Starting or ending points never found
			if (startingPoint == null || endingPoint == null) {
				throw new InvalidFileFormatException("Missing starting or ending point");
			}
		} // outer try-with-resources
	} // constructor CircuitBoard(filename)

	/** Copy constructor - duplicates original board
	 * 
	 * @param original board to copy
	 */
	public CircuitBoard(CircuitBoard original) {
		board = original.getBoard();
		startingPoint = new Point(original.startingPoint);
		endingPoint = new Point(original.endingPoint);
		ROWS = original.numRows();
		COLS = original.numCols();
	}

	/** Utility method for copy constructor
	 * @return copy of board array */
	private char[][] getBoard() {
		char[][] copy = new char[board.length][board[0].length];
		for (int row = 0; row < board.length; row++) {
			for (int col = 0; col < board[row].length; col++) {
				copy[row][col] = board[row][col];
			}
		}
		return copy;
	}
	
	/** Return the char at board position x,y
	 * @param row row coordinate
	 * @param col col coordinate
	 * @return char at row, col
	 */
	public char charAt(int row, int col) {
		return board[row][col];
	}
	
	/** Return whether given board position is open
	 * @param row
	 * @param col
	 * @return true if position at (row, col) is open 
	 */
	public boolean isOpen(int row, int col) {
		if (row < 0 || row >= board.length || col < 0 || col >= board[row].length) {
			return false;
		}
		return board[row][col] == OPEN;
	}
	
	/** Set given position to be a 'T'
	 * @param row
	 * @param col
	 * @throws OccupiedPositionException if given position is not open
	 */
	public void makeTrace(int row, int col) {
		if (isOpen(row, col)) {
			board[row][col] = TRACE;
		} else {
			throw new OccupiedPositionException("row " + row + ", col " + col + "contains '" + board[row][col] + "'");
		}
	}
	
	/** @return starting Point(row,col) */
	public Point getStartingPoint() {
		return new Point(startingPoint);
	}
	
	/** @return ending Point(row,col) */
	public Point getEndingPoint() {
		return new Point(endingPoint);
	}
	
	/** @return number of rows in this CircuitBoard */
	public int numRows() {
		return ROWS;
	}
	
	/** @return number of columns in this CircuitBoard */
	public int numCols() {
		return COLS;
	}

	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	public String toString() {
		StringBuilder str = new StringBuilder();
		for (int row = 0; row < board.length; row++) {
			for (int col = 0; col < board[row].length; col++) {
				str.append(board[row][col] + " ");
			}
			str.append("\n");
		}
		return str.toString();
	}
	
}// class CircuitBoard
