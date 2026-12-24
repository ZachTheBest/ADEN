package myfileio;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
* The Class MyFileIO.
*/
public class MyFileIO {
	
	/**
	 * Returns the File descriptor (Handle) for the given path.
	 * If filename is null, return null
	 *
	 * @param filename  the filename, including relative or absolute path
	 * @return  File object which contains information about the file
	 */
	public File getFileHandle (String filename) {
		if (filename == null) return null;
		return (new File(filename));
	}
	
	/**
	 * Creates an empty file, if it is safe to do so
	 * Pre-checks to be performed
	 *  1) check for an empty filename
	 *  2) check if the file exists 
	 *  If these checks occur, the file will not be created.
	 *  Otherwise, returns the result of the File createNewFile() method
	 *  This of course means that you need to get the File handle!
	 *  
	 *  Errors are not expected (given 1 and 2), but it is possible that
	 *  this method will generate an IOException or SecurityException.
	 *  Both should be caught here: the catch should print out a message
	 *  to the console indicating that the error occurred, and then 
	 *  call e.printStackTrace();
	 *
	 * @param filename the filename
	 * @return true, if successful
	 */
	public boolean createEmptyFile(String filename) {
		boolean status = false;
        	// TODO: Implement this method 
		if(filename == "" || filename == null) {
			return status;
		}
		File f = new File(filename);
		try {
			if(!(f.exists()) && f.createNewFile()) {
				System.out.println("File created");
				status = true;
			} else {
				System.out.println("File already exists");
			}
		} catch(IOException e) {
			System.out.println("Cannot create this file");
			e.printStackTrace();
		}
		return status;
	}
	
	/**
	 * Delete file.  Uses the File delete() method to delete a file
	 * Pre-checks:
	 * 1) the filename must not be empty
	 * 2) file must exist
	 * 3) file must actually be a file
	 * If these conditions are not met, the delete() should not be attempted
	 * 
	 *  Errors are not expected, but it is possible that
	 *  this method will generate a SecurityException.
	 *  This should be caught here: the catch should print out a message
	 *  to the console indicating that the error occurred, and then 
	 *  call e.printStackTrace();
	 *
	 * @param filename the filename
	 * @return true, if successful
	 */
	public boolean deleteFile(String filename) {
		boolean status = false;
		// TODO: Implement this method 
		if(filename == null || filename == "") {
			return status;
		}
		File f = new File(filename);
//		try {
			if(f.exists() && f.isFile() && f.delete()) {
				System.out.println("File deleted");
				status = true;
			}else {
				System.out.println("Unable to delete");
			}
//		} catch(IOException e) {
//			System.out.println("Unable to delete file due to error");
//			e.printStackTrace();
//		}
		return status;
	}	

	/**
	 * This method checks information about the file handle 
	 * to determine if it is safe to read or write the file,
	 * based upon the requested access type.
	 * 
	 * If the name of the file is empty, return the appropriate
	 * error code - this does NOT depend upon the value of read
	 * 
	 * Conditions to read the file:
	 *   a) file exists
	 *   b) file is indeed a file
	 *   c) file has data
	 *   d) file has read access
	 *   
	 * Conditions to write the file:
	 *   a) file does not exist 
	 *   b) file exists, is writable, and is a file. Note that in this
	 *      case, you should should return WRITE_EXISTS to indicate
	 *      that the file can be written but does already exist.
	 *      
	 * If the conditions are not met, you should return the correct failure
	 * status. 
	 *
	 * @param file is the File descriptor. 
	 * @param read if true, perform the read checks; if false,
	 *        perform the write checks
	 * @return the results of the status checks. These are the
	 *        constants defined at the top of the file.
	 */
	public FileStatus checkFileStatus(File file, boolean read) {
		// TODO: Implement this method 
		if(file.getName() == null || file.getName() == "") {
			return FileStatus.EMPTY_NAME;
		}
		if(read) {
			if(!file.exists()) {
				return FileStatus.FILE_DOES_NOT_EXIST;
			}
			if(!file.isFile()) {
				return FileStatus.NOT_A_FILE;
			}
			if(!file.canRead()) {
				return FileStatus.NO_READ_ACCESS;
			}
			if(file.length() == 0) {
				return FileStatus.ZERO_LENGTH_FILE;
			}
		} else {
			if(file.exists()) {
				if(!file.isFile()) {
					return FileStatus.NOT_A_FILE;
				}
				else if(!file.canWrite()) {
					return FileStatus.NO_WRITE_ACCESS;
				} else {
					return FileStatus.WRITE_EXISTS;
				}
			}
		}
		return FileStatus.FILE_OK;
	}
	
	/**
	 * Open a FileReader object for this File handle. 
	 * 
	 * Any exceptions should be caught here, but should NOT
	 * terminate - just return a null pointer.
	 *
	 * @param file the file handle
	 * @return FileReader object if successful, otherwise null
	 */
	public FileReader openFileReader(File file) {
		FileReader fr = null;
		//TODO: implement this method
		try {
			fr = new FileReader(file);
		} catch(IOException e) {
			System.out.println("Error opening FileReader");
			e.printStackTrace();
		}
		return fr;
	}
	
	/**
	 * Open FileWriter object for this File handle. 
	 * 
	 * Any exceptions should be caught here, but should NOT
	 * terminate - just return a null pointer.
	 *
	 * @param file the file handle
	 * @return FileWriter object if successful, otherwise null
	 */
	public FileWriter openFileWriter(File file) {
		FileWriter fw = null;
		//TODO: implement this method
		try {
			fw = new FileWriter(file);
		} catch(IOException e) {
			System.out.println("Error opening FileWriter");
			e.printStackTrace();
		}
		return fw;
	}
	
	/**
	 * Open BufferedReader object for this File handle. 
	 *
	 * @param file the file handle
	 * @return BufferedReader object if successful, otherwise null
	 */
	public BufferedReader openBufferedReader(File file) {
		BufferedReader br = null;
		//TODO: implement this method
		FileReader fr = openFileReader(file);
		if(fr == null) return null;
		br = new BufferedReader(fr);
		return br;
	}
	
	/**
	 * Open BufferedWriter object for this File handle. 
	 *
	 * @param file the file handle
	 * @return BufferedWriter object if successful, otherwise null
	 */
	public BufferedWriter openBufferedWriter(File file) {
		BufferedWriter bw = null;
		//TODO: implement this method
		FileWriter fw = openFileWriter(file);
		if(fw == null) return null;
		bw = new BufferedWriter(fw);
		return bw;
	}
	
	/**
	 * Close file. 
	 *  Catches IOException if it occurs - output an error message, then 
	 *  e.printStackTrace
	 *
	 * @param fr the FileReader object
	 */
	public void closeFile(FileReader fr) {
		//TODO: implement this method
		if (fr == null) return;
        try {
            fr.close();
        } catch (IOException e) {
            System.out.println("Error closing FileReader");
            e.printStackTrace();
        }
	}
	
	/**
	 * Flush and Close file. 
	 *  Catches IOException if it occurs - output an error message, then 
	 *  e.printStackTrace
	 *
	 * @param fw the FileWriter object
	 */
	public void closeFile(FileWriter fw) {
		//TODO: implement this method
		if (fw == null) return;
        try {
            fw.close();
        } catch (IOException e) {
            System.out.println("Error closing FileReader");
            e.printStackTrace();
        }
	}

	/**
	 * Close file. 
	 *  Catches IOException if it occurs - output an error message, then 
	 *  e.printStackTrace
	 *
	 * @param br the BufferedReader object
	 */
	public void closeFile(BufferedReader br) {
		//TODO: implement this method
		if (br == null) return;
        try {
            br.close();
        } catch (IOException e) {
            System.out.println("Error closing FileReader");
            e.printStackTrace();
        }
	}

	/**
	 * Flush and Close file. 
	 *  Catches IOException if it occurs - output an error message, then 
	 *  e.printStackTrace
	 *
	 * @param bw the BufferedWriter object
	 */
	public void closeFile(BufferedWriter bw) {
		//TODO: implement this method
		if (bw == null) return;
        try {
            bw.close();
        } catch (IOException e) {
            System.out.println("Error closing FileReader");
            e.printStackTrace();
        }
	}

}