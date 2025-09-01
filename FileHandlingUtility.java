 import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

public class FileHandlingUtility {
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        while (true) {
            System.out.println("\nFile Handling Utility Menu:");
            System.out.println("1. Read a file");
            System.out.println("2. Write to a file");
            System.out.println("3. Append to a file");
            System.out.println("4. Modify content in a file");
            System.out.println("5. Delete a file");
            System.out.println("6. List files in directory");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");
            
            try {
                int choice = scanner.nextInt();
                scanner.nextLine(); // consume newline
                
                switch (choice) {
                    case 1:
                        readFile(scanner);
                        break;
                    case 2:
                        writeFile(scanner, false);
                        break;
                    case 3:
                        writeFile(scanner, true);
                        break;
                    case 4:
                        modifyFile(scanner);
                        break;
                    case 5:
                        deleteFile(scanner);
                        break;
                    case 6:
                        listFiles(scanner);
                        break;
                    case 7:
                        System.out.println("Exiting program...");
                        scanner.close();
                        return;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Please enter a valid number.");
                scanner.nextLine(); // clear invalid input
            } catch (Exception e) {
                System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }
    
    private static void readFile(Scanner scanner) {
        System.out.print("Enter the file path to read: ");
        String filePath = scanner.nextLine();
        
        try {
            List<String> lines = Files.readAllLines(Paths.get(filePath));
            System.out.println("\nFile content:");
            lines.forEach(System.out::println);
        } catch (NoSuchFileException e) {
            System.out.println("File not found: " + filePath);
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
    }
    
    private static void writeFile(Scanner scanner, boolean append) {
        System.out.print("Enter the file path: ");
        String filePath = scanner.nextLine();
        
        System.out.println("Enter content (type 'END' on a new line to finish):");
        StringBuilder content = new StringBuilder();
        String line;
        
        while (!(line = scanner.nextLine()).equalsIgnoreCase("END")) {
            content.append(line).append("\n");
        }
        
        try {
            StandardOpenOption option = append ? StandardOpenOption.APPEND : StandardOpenOption.TRUNCATE_EXISTING;
            Files.write(Paths.get(filePath), content.toString().getBytes(), 
                       StandardOpenOption.CREATE, StandardOpenOption.WRITE, option);
            System.out.println("File " + (append ? "appended" : "written") + " successfully.");
        } catch (IOException e) {
            System.out.println("Error writing to file: " + e.getMessage());
        }
    }
    
    private static void modifyFile(Scanner scanner) {
        System.out.print("Enter the file path to modify: ");
        String filePath = scanner.nextLine();
        
        try {
            // Read current content
            List<String> lines = Files.readAllLines(Paths.get(filePath));
            
            System.out.println("\nCurrent file content:");
            for (int i = 0; i < lines.size(); i++) {
                System.out.println((i+1) + ": " + lines.get(i));
            }
            
            System.out.println("\nModification options:");
            System.out.println("1. Replace specific line");
            System.out.println("2. Replace all occurrences of text");
            System.out.println("3. Insert new line");
            System.out.print("Enter your choice: ");
            
            int modChoice = scanner.nextInt();
            scanner.nextLine(); // consume newline
            
            switch (modChoice) {
                case 1:
                    System.out.print("Enter line number to replace: ");
                    int lineNum = scanner.nextInt();
                    scanner.nextLine();
                    if (lineNum < 1 || lineNum > lines.size()) {
                        System.out.println("Invalid line number.");
                        return;
                    }
                    System.out.print("Enter new content for line " + lineNum + ": ");
                    lines.set(lineNum - 1, scanner.nextLine());
                    break;
                    
                case 2:
                    System.out.print("Enter text to replace: ");
                    String oldText = scanner.nextLine();
                    System.out.print("Enter new text: ");
                    String newText = scanner.nextLine();
                    
                    lines = lines.stream()
                                .map(line -> line.replace(oldText, newText))
                                .collect(Collectors.toList());
                    break;
                    
                case 3:
                    System.out.print("Enter line number to insert before: ");
                    int insertLine = scanner.nextInt();
                    scanner.nextLine();
                    if (insertLine < 1 || insertLine > lines.size() + 1) {
                        System.out.println("Invalid line number.");
                        return;
                    }
                    System.out.print("Enter new line content: ");
                    lines.add(insertLine - 1, scanner.nextLine());
                    break;
                    
                default:
                    System.out.println("Invalid choice.");
                    return;
            }
            
            // Write modified content back to file
            Files.write(Paths.get(filePath), lines);
            System.out.println("File modified successfully.");
            
        } catch (NoSuchFileException e) {
            System.out.println("File not found: " + filePath);
        } catch (IOException e) {
            System.out.println("Error modifying file: " + e.getMessage());
        }
    }
    
    private static void deleteFile(Scanner scanner) {
        System.out.print("Enter the file path to delete: ");
        String filePath = scanner.nextLine();
        
        try {
            Files.delete(Paths.get(filePath));
            System.out.println("File deleted successfully.");
        } catch (NoSuchFileException e) {
            System.out.println("File not found: " + filePath);
        } catch (IOException e) {
            System.out.println("Error deleting file: " + e.getMessage());
        }
    }
    
    private static void listFiles(Scanner scanner) {
        System.out.print("Enter directory path (leave empty for current directory): ");
        String dirPath = scanner.nextLine();
        
        if (dirPath.isEmpty()) {
            dirPath = ".";
        }
        
        try {
            System.out.println("\nFiles in " + dirPath + ":");
            Files.list(Paths.get(dirPath))
                .sorted()
                .forEach(path -> {
                    System.out.println(path.getFileName() + 
                                     (Files.isDirectory(path) ? " [DIR]" : ""));
                });
        } catch (IOException e) {
            System.out.println("Error listing files: " + e.getMessage());
        }
    }
}