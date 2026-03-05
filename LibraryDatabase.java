package cs340a2;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.*;

public class LibraryDatabase {
	// HashMap to store each book and its word frequency map
	private HashMap<String, Book> allBooks = new HashMap<>();
	
	public LibraryDatabase(String folder) {
		Book book;
		File[] files;
		File dir = new File(folder);
		files = dir.listFiles();
		
		for (File file : files) {
			book = new Book(file);
			book.parseBook();
			allBooks.put(book.getTitle(), book);
		
		}
		//System.out.println(allBooks);
		
	}
	/**
	 * Accepts a single word as an argument, 
	 * and prints out the books that word is found in. Prints Descending order
	 */
	public void queryByWord(String word) {  
		System.out.printf("Searching for \"%s\"" + "\n", word);
		
		HashMap<Book, Integer> result = new HashMap<>(); // temp hashmap used for sorting
		
		for(Book book : allBooks.values()) { 
			HashMap<String, Integer> wordMap = book.getWordFreq(); // calling hashmap of books that already has words parsed
			
			if(wordMap.containsKey(word)) {	
				result.put(book, wordMap.get(word)); // if contained, add to temp hashmap
			} 
		}
		 if (result.isEmpty()) { // empty
		        System.out.printf("\"%s\" is not found in the database\n", word);
		        return;
		    }
		 
		 List<Map.Entry<Book, Integer>> sortedBooks = new ArrayList<>(result.entrySet()); // sorting the temp hashmap via collections
		    Collections.sort(sortedBooks, (a, b) -> b.getValue() - a.getValue());

		    for (Map.Entry<Book, Integer> sortedbook : sortedBooks) { // print out final sorted map
		        System.out.println("\t" + sortedbook.getKey().getTitle() + " by " + sortedbook.getKey().getAuthor() + ": " + sortedbook.getValue());
		    }
	}
	
	/**
	 * Accepts an array of words as an argument, and prints out the books 
	 * those word(s) are found in in. Ordered descending 
	 *
	 * @param word
	 */
	public void queryByWords(String[] words) {
		System.out.println("Searching for book that contain all of the following words: " + Arrays.toString(words));
		
		HashMap<Book, Integer> result = new HashMap<>(); // temp hashmap to hold results
			
			for(Book book : allBooks.values()) { // book loop
				
				HashMap<String, Integer> wordMap = book.getWordFreq();
				int total = 0;
				boolean hasAll = true; // var to check if the book contains all the searched words
				
				for(String word : words) {	// check if the words are contained in the map
					if(!wordMap.containsKey(word)) {
						hasAll = false; // word not found
						break;
					} 
				total += wordMap.get(word); // add the frequency of the word to the table
				}
				
				if(hasAll) { // only add the book to results if it contains all searched words
					result.put(book, total);
				}
			}	
		
			if(result.isEmpty()) { // empty
				System.out.println("No book contains all of the following words: " + Arrays.toString(words));
		        return;
		        
				}
			List<Map.Entry<Book, Integer>> sortedBooks = new ArrayList<>(result.entrySet()); // put into list to use collections
			Collections.sort(sortedBooks, (a,b) -> b.getValue() - a.getValue()); // sort by frequency (highest first)
				
			for (Map.Entry<Book, Integer> e : sortedBooks) { // final printing
		        System.out.println("\t" + e.getKey().getTitle() + " by " + e.getKey().getAuthor() + ": " + e.getValue());
		    }
			

	}
	
	/**
	 * Accepts an int for frequency minimum, and prints out words that appear across all books at least that many times.
	 * 
	 * Words should be ordered in descending order by their number of appearances across books, and the books should be ordered in descending order by their number of appearances in each book.
	 * If no words meet that minimum, the following should be printed:
	 * 
	 * @param frequency The minimum number of times a word must appear across all books to be printed.
	 */
	public void queryByFrequency(int frequency) { //?
		System.out.printf("Searching for words that appear %d or more times\n", frequency);
		// outer hashmap maps each word to an inner hashmap
	    // inner hashmap maps each book to the frequency of that word in that book
		HashMap<String, HashMap<Book, Integer>> result = new HashMap<>();
		
		for(Book book : allBooks.values()) { // loop for books in database
			HashMap<String, Integer> wordMap = book.getWordFreq();
			for(String word : wordMap.keySet()) { // loop for every word in current book
				
				if(!result.containsKey(word)) { // if word not in result, add to empty hashmap
				   result.put(word, new HashMap<>());	
				}
				result.get(word).put(book, wordMap.get(word)); // map current book to frequency of the word in the book
			}
		}
			// remove words who total freq is less then the given freq
			result.entrySet().removeIf(entry -> {
		        int total = 0;
		        for (int count : entry.getValue().values()) {
		            total += count;
		        }
		        return total < frequency;
		    });
			
			if(result.isEmpty()) { // empty
				 System.out.printf("No words appear %d or more times across books.\n", frequency);
			     return;
			}
			// convert word keys to a list so we can sort them
			List<String> sortedWords = new ArrayList<>(result.keySet());
			Collections.sort(sortedWords, (a, b) -> { int total1 = 0, total2 = 0;  // sort words by their total frequency across all books, descending
			for (int count : result.get(a).values()) 
				total1 += count;
		    for (int count : result.get(b).values()) 
		    	total2 += count;
		    return total2 - total1;
			});
			
			// loop through each sorted word and print its details
			for (String word : sortedWords) {
				
			    int total = 0; // calculate the total frequency of this word across all books
			    for (int count : result.get(word).values()) total += count;
			    
			    // convert the books for this word to a list so we can sort them
			    List<Map.Entry<Book, Integer>> sortedBooks = new ArrayList<>(result.get(word).entrySet());
			    // sort books by frequency of this word descending
		        Collections.sort(sortedBooks, (a, b) -> b.getValue() - a.getValue());
		        
		        // build the output string of books and their frequencies
		        StringBuilder sb = new StringBuilder();
		        for (int i = 0; i < sortedBooks.size(); i++) {
		            Map.Entry<Book, Integer> e = sortedBooks.get(i);
		            sb.append(e.getKey().getTitle() + " by " + e.getKey().getAuthor() + " (" + e.getValue() + ")");
		            if (i < sortedBooks.size() - 1) sb.append(", ");
		        }
		        // final print
		        System.out.printf("    \"%s\" appears %d times across the following books: %s\n", word, total, sb.toString());
			}
			
	}
	
	
	public static void main(String[] args) {
		LibraryDatabase db = new LibraryDatabase("./shorterBooks");
//		LibraryDatabase db = new LibraryDatabase("./longerBooks");

		db.queryByWord("fish");
		
		System.out.println();
		
		db.queryByWord("the");
		
		System.out.println();
		
		db.queryByWord("hat");
		
		System.out.println();
		
		String[] words = {"fish", "hat"};
		db.queryByWords(words);
		
		System.out.println();
		
		db.queryByFrequency(40); // for ./shorterBooks
//		db.queryByFrequency(2500); // for ./longerBooks		
		
	}
	
}
class Book { 
	private String author;
	private String title;
	private File file;
	private HashMap<String, Integer> wordsFreq = new HashMap<>();
	private File filterFile = new File("wordsToFilter.txt");
		
	public Book(File file) { // picking out author and title
		FileReader f;
		try {
		f = new FileReader(file);	
		Scanner s = new Scanner(f);
		String firstLine = s.nextLine();
		String[] parts = firstLine.split(";");
		author = parts[1];
		title = parts[0];
		s.close();
		
		} catch (FileNotFoundException e) {e.printStackTrace();}
		
		this.file = file;
		
	}
	
	/*
	 * This method will parse the book given,
	 * If a book is given this method, it will open the book at file, individualize each
	 * word, and then count the frequency of each word in the book, and return the
	 * HashMap with the key being the word, and the value being the frequency of 
	 * the word.
	 */
	
	public void parseBook() {
		Stream<String> lines;
		HashSet<String> filters = new HashSet<>();
		try { // these stream lines are to parse the wordsToFilter, gets rid of them
		Files.lines(filterFile.toPath())
			.map(String::toLowerCase)
			.map(String::trim)
			.forEach(filters::add);
		} catch(Exception e) {e.printStackTrace();}
		
		try {
			lines = Files.lines(file.toPath());
		
		lines.skip(2)
		.flatMap((line) -> Stream.of(line.split("[\\s,.?!;]+"))) // flatten words into own elements
		.map(String::toLowerCase) // lower case
		.map((line) -> line.replaceAll("[.,;?!\"]", "")) // replace non needed punctuation
		.filter((line) -> line.length() > 0) // only use words that have length > 0
		.filter((line) -> !filters.contains(line))
		.forEach(line -> {
			if(wordsFreq.containsKey(line)) { // adding words to HashMap, utilizing the word as the key and value as frequency
				wordsFreq.put(line, wordsFreq.get(line) + 1);
			} else {
				wordsFreq.put(line, 1); // if word not in Map yet, add to Map with freq 1
			}
		});
		
	lines.close();
		
		} catch (Exception e) {e.printStackTrace();}
		
	}
	
	public String getTitle() {return title;}
	
	public String getAuthor() {return author;}
	
	public HashMap<String, Integer> getWordFreq() {
		return wordsFreq;
	}
	
	
}
