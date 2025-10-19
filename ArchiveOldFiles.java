import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.stream.Stream;

public class ArchiveOldFiles {
    public static void main(String[] args) {
        // Check if path is provided and request path
        if (args.length != 1) {
            System.out.println("Bitte gib den Pfad zu dem Ordner an, z.B.:");
            System.out.println("  java ArchiveOldFiles /Users/name/folder");
            return;
        }

        Path sourceFolder = Paths.get(args[0]);                  // target directory
        Path archiveFolder = sourceFolder.resolve("Archiv");     // "Archiv"

        // Check if file exists
        if (!Files.exists(sourceFolder) || !Files.isDirectory(sourceFolder)) {
            System.out.println("Ordner nicht gefunden: " + sourceFolder.toAbsolutePath());
            return;
        }

        // Create file "Archive"
        try {
            if (!Files.exists(archiveFolder)) {
                Files.createDirectory(archiveFolder);
                System.out.println("Archiv-Ordner erstellt: " + archiveFolder.toAbsolutePath());
            }
        } catch (IOException e) {
            System.out.println("Fehler beim Erstellen des Archiv-Ordners:");
            e.printStackTrace();
            return;
        }

        // Determine items which were updated more than 1 year ago
        Instant oneYearAgo = Instant.now().minus(365, ChronoUnit.DAYS);

        System.out.println("\n Dateien, die vor mehr als einem Jahr zuletzt geändert wurden und verschoben werden:");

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
                         System.out.println("Fehler beim Verschieben: " + p);
                     }
                 });
        } catch (IOException e) {
            System.out.println("Fehler beim Durchsuchen des Ordners:");
            e.printStackTrace();
        }

        System.out.println("\n Fertig!");
    }
}
