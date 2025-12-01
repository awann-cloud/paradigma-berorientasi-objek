import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class JavaFileMerger {
    
    private static final String SEPARATOR = "\n" + "=".repeat(80) + "\n";
    private static final String DEFAULT_OUTPUT = "merged-java-files.md";
    private static final String BACKTICK = new String(new char[]{96, 96, 96});
    
    public static void main(String[] args) {
        try {
            String sourceDir = args.length > 0 ? args[0] : ".";
            String outputFile = args.length > 1 ? args[1] : DEFAULT_OUTPUT;
            boolean includeMetadata = args.length > 2 && args[2].equals("--metadata");
            
            JavaFileMerger merger = new JavaFileMerger();
            List<Path> javaFiles = merger.collectJavaFiles(sourceDir);
            
            if (javaFiles.isEmpty()) {
                System.out.println("No Java files found in: " + sourceDir);
                return;
            }
            
            javaFiles.sort(Comparator.comparing(Path::toString));
            
            System.out.println("Merging " + javaFiles.size() + " Java files...");
            merger.mergeToMarkdown(javaFiles, outputFile, sourceDir, includeMetadata);
            
            File output = new File(outputFile);
            System.out.println("Successfully merged to: " + outputFile);
            System.out.printf("Output size: %.2f KB%n", output.length() / 1024.0);
            
        } catch (IOException e) {
            System.err.println("Merge failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    public List<Path> collectJavaFiles(String directory) throws IOException {
        Path startPath = Paths.get(directory).toAbsolutePath();
        
        if (!Files.exists(startPath)) {
            throw new IOException("Directory not found: " + directory);
        }
        
        return Files.walk(startPath)
                .filter(Files::isRegularFile)
                .filter(p -> p.toString().endsWith(".java"))
                .filter(p -> !p.toString().contains("target/"))
                .filter(p -> !p.toString().contains("build/"))
                .collect(Collectors.toList());
    }
    
    public void mergeToMarkdown(List<Path> files, String outputPath, 
                                String baseDir, boolean includeMetadata) throws IOException {
        
        Path basePath = Paths.get(baseDir).toAbsolutePath();
        
        try (BufferedWriter writer = Files.newBufferedWriter(
                Paths.get(outputPath), 
                StandardOpenOption.CREATE, 
                StandardOpenOption.TRUNCATE_EXISTING)) {
            
            writer.write("# Merged Java Files\n\n");
            writer.write(String.format("**Total Files:** %d  \n", files.size()));
            writer.write(String.format("**Generated:** %s  \n", 
                java.time.LocalDateTime.now().toString()));
            writer.write(String.format("**Source Directory:** %s\n\n", baseDir));
            
            writer.write("## Table of Contents\n\n");
            for (int i = 0; i < files.size(); i++) {
                String relativePath = basePath.relativize(files.get(i)).toString()
                    .replace("\\", "/");
                writer.write(String.format("%d. [%s](#file-%d)\n", i + 1, relativePath, i + 1));
            }
            writer.write("\n" + SEPARATOR + "\n");
            
            for (int i = 0; i < files.size(); i++) {
                Path file = files.get(i);
                String relativePath = basePath.relativize(file).toString()
                    .replace("\\", "/");
                
                writer.write(String.format("\n## File %d\n", i + 1));
                writer.write(String.format("### %s\n\n", relativePath));
                
                if (includeMetadata) {
                    long fileSize = Files.size(file);
                    long lineCount = Files.lines(file).count();
                    writer.write(String.format("**Size:** %.2f KB | **Lines:** %d\n\n", 
                        fileSize / 1024.0, lineCount));
                }
                
                writer.write(BACKTICK + "java\n");
                
                List<String> lines = Files.readAllLines(file);
                for (String line : lines) {
                    writer.write(line);
                    writer.write("\n");
                }
                
                writer.write(BACKTICK + "\n");
                writer.write(SEPARATOR);
                
                System.out.println("Merged: " + relativePath);
            }
            
            writer.write("\n---\n");
            writer.write("*End of merged files*\n");
        }
    }
}