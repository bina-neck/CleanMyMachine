import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.stream.Stream;

public class ArchiveOldFiles {
    public static void main(String[] args) {
        // Check if path is provided and request path
        if (args.length != 1) {
            System.out.println("Insert the path to the folder you want to clean up, like this: java ArchiveOldFiles /Users/name/folder");
            return;
        }

        Path sourceFolder = Paths.get(args[0]);                  // target directory
        Path archiveFolder = sourceFolder.resolve("Archiv");     // "Archiv"

        // Check if file exists
        if (!Files.exists(sourceFolder) || !Files.isDirectory(sourceFolder)) {
            System.out.println("folder not found: " + sourceFolder.toAbsolutePath());
            return;
        }

        // Create file "Archive"
        try {
            if (!Files.exists(archiveFolder)) {
                Files.createDirectory(archiveFolder);
                System.out.println("Created folder "Archive": " + archiveFolder.toAbsolutePath());
            }
        } catch (IOException e) {
            System.out.println("Error when creating folder "Archive":");
            e.printStackTrace();
            return;
        }

        // Determine items which were updated more than 1 year ago
        Instant oneYearAgo = Instant.now().minus(365, ChronoUnit.DAYS);

        System.out.println("\n files which have been updated or moved more than a year ago:");

        // Search files and subfiles
        try (Stream<Path> paths = Files.walk(sourceFolder)) {
            paths.filter(Files::isRegularFile)
                 .filter(p -> {
                     try {
                         return Files.getLastModifiedTime(p).toInstant().isBefore(oneYearAgo);
                     } catch (IOException e) {
                         return false;
                     }
                 })
                 .forEach(p -> {
                     try {
                         Path target = archiveFolder.resolve(p.getFileName());
                         Files.move(p, target, StandardCopyOption.REPLACE_EXISTING);
                         System.out.println(p.toAbsolutePath() + " → " + target.toAbsolutePath());
                     } catch (IOException e) {
                         System.out.println("Error during moving files: " + p);
                     }
                 });
        } catch (IOException e) {
            System.out.println("Error during parsing folder:");
            e.printStackTrace();
        }

        System.out.println("\n Done!");
    }
}
