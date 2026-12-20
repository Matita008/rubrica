package rubrica;

import org.apache.commons.csv.*;

import java.io.*;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicBoolean;

public class CsvManager {
    private static final Path CSV_FILE = resolveBaseDir().resolve("data.csv");
    private static final CSVFormat format = CSVFormat.DEFAULT.builder().setAutoFlush(true).setDelimiter(";").setHeader().get();
    public static final List<ContactRecord> data = new CopyOnWriteArrayList<>();
    public static final AtomicBoolean edited = new AtomicBoolean(false);
    private static final Semaphore saveSignal = new Semaphore(0);

    private static Path resolveBaseDir() {
        String appPath = System.getProperty("jpackage.app-path");
        if (appPath != null && !appPath.isBlank()) {
            return Path.of(appPath).toAbsolutePath().getParent();
        }

        try {
            var codeSource = CsvManager.class.getProtectionDomain().getCodeSource();
            if (codeSource != null) {
                Path location = Path.of(codeSource.getLocation().toURI()).toAbsolutePath();
                return Files.isRegularFile(location) ? location.getParent() : location;
            }
        } catch (URISyntaxException | SecurityException ignored) { }

        return Path.of("").toAbsolutePath();
    }
    public static void load() {
        try {
            var res = CSVParser.parse(Files.newBufferedReader(CSV_FILE, StandardCharsets.UTF_8), format);
            List<ContactRecord> toAdd = new LinkedList<>();
            res.forEach(e -> {
                toAdd.add(new ContactRecord(
                        e.get("azienda"),
                        e.get("indirizzo"),
                        e.get("paese"),
                        e.get("provincia"),
                        e.get("nazione"),
                        e.get("prefisso"),
                        e.get("telefono"),
                        e.get("direttore"),
                        e.get("telefonoDirettore"),
                        e.get("riferimento"),
                        e.get("telefonoRiferimento"),
                        e.get("richiesta"),
                        e.get("materialeAcquistato"),
                        e.get("ultimoAcquisto"),
                        e.get("note")
                ));
            });

            data.addAll(toAdd);

            res.close();
        } catch (IOException e) {
            Main.error("Impossibile caricare dati: " + e.getMessage());
        }
    }

    public static synchronized void save() {
        if (!edited.getAndSet(false)) return;
        try {
            var printer = new CSVPrinter(Files.newBufferedWriter(CSV_FILE, StandardCharsets.UTF_8), format);
            // Header
            printer.printRecord(
                    "azienda",
                    "indirizzo",
                    "paese",
                    "provincia",
                    "nazione",
                    "prefisso",
                    "telefono",
                    "direttore",
                    "telefonoDirettore",
                    "riferimento",
                    "telefonoRiferimento",
                    "richiesta",
                    "materialeAcquistato",
                    "ultimoAcquisto",
                    "note"
            );

            data.forEach(e -> {
                try {
                    printer.printRecord(
                        e.azienda(),
                        e.indirizzo(),
                        e.paese(),
                        e.provincia(),
                        e.nazione(),
                        e.prefisso(),
                        e.telefono(),
                        e.direttore(),
                        e.telefonoDirettore(),
                        e.riferimento(),
                        e.telefonoRiferimento(),
                        e.richiesta(),
                        e.materialeAcquistato(),
                        e.ultimoAcquisto(),
                        e.note()
                    );
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
            });
            printer.flush();
            printer.close(true);
        } catch (IOException e) {
            Main.error("Salvataggio fallito: " + e.getMessage());
        }
    }

    public static void markEdited() {
        if (edited.compareAndSet(false, true)) {
            saveSignal.release();
        }
    }

    private static void checkUpdates() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                saveSignal.acquire();
                save();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                Main.error("[A] Salvataggio fallito: " + e.getMessage());
            }
        }
    }

    static {
        var updateTh = new Thread(CsvManager::checkUpdates, "edit-watcher");
        updateTh.setDaemon(true);
        updateTh.start();

        Runtime.getRuntime().addShutdownHook(new Thread(CsvManager::save, "update-flusher"));
    }
}
