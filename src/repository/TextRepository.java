package repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Base class for every repository.
 *
 * All data lives in a pipe separated text file inside the data folder, one record per line.
 * Each subclass only says how to turn a line into an object and an object back into a line;
 * reading, writing and finding records is written once here.
 */
public abstract class TextRepository<T> {

    private final String fileName;

    protected TextRepository(String fileName) {
        this.fileName = fileName;
        createDataFolder();
    }

    /** Build one object from one line of the file. */
    protected abstract T fromLine(String line);

    /** Turn one object into one line of the file. */
    protected abstract String toLine(T item);

    /** The id of an object, used to find and update it. */
    protected abstract String getIdOf(T item);

    private static Path dataFolder() {
        return Paths.get("data");
    }

    private Path file() {
        return dataFolder().resolve(fileName);
    }

    private static void createDataFolder() {
        try {
            Files.createDirectories(dataFolder());
        } catch (IOException e) {
            throw new IllegalStateException("Could not create the data folder: " + e.getMessage(), e);
        }
    }

    /** Read every record. A missing file simply means there is no data yet. */
    public List<T> loadAll() {
        List<T> items = new ArrayList<>();
        Path path = file();
        if (!Files.exists(path)) {
            return items;
        }
        try {
            for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                try {
                    items.add(fromLine(trimmed));
                } catch (RuntimeException brokenLine) {
                    System.out.println("Skipping a broken line in " + fileName + ": " + trimmed);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + fileName + ": " + e.getMessage(), e);
        }
        return items;
    }

    /** Write every record back to the file. */
    public void saveAll(List<T> items) {
        StringBuilder text = new StringBuilder();
        for (T item : items) {
            text.append(toLine(item)).append(System.lineSeparator());
        }
        try {
            createDataFolder();
            Files.write(file(), text.toString().getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Could not write " + fileName + ": " + e.getMessage(), e);
        }
    }

    public T findById(String id) {
        if (id == null) {
            return null;
        }
        for (T item : loadAll()) {
            if (id.equalsIgnoreCase(getIdOf(item))) {
                return item;
            }
        }
        return null;
    }

    public boolean existsById(String id) {
        return findById(id) != null;
    }

    /** Add one record and save the file straight away. */
    public void insert(T item) {
        List<T> items = loadAll();
        items.add(item);
        saveAll(items);
    }

    /** Replace the record with the same id and save the file straight away. */
    public void update(T item) {
        List<T> items = loadAll();
        for (int i = 0; i < items.size(); i++) {
            if (getIdOf(items.get(i)).equalsIgnoreCase(getIdOf(item))) {
                items.set(i, item);
                saveAll(items);
                return;
            }
        }
        throw new IllegalArgumentException("Record " + getIdOf(item) + " was not found in " + fileName);
    }

    public boolean deleteById(String id) {
        List<T> items = loadAll();
        for (int i = 0; i < items.size(); i++) {
            if (getIdOf(items.get(i)).equalsIgnoreCase(id)) {
                items.remove(i);
                saveAll(items);
                return true;
            }
        }
        return false;
    }

    /** Build the next free id, for example nextId("B", 3) gives B008. */
    public String nextId(String prefix, int digits) {
        int highest = 0;
        for (T item : loadAll()) {
            String id = getIdOf(item);
            if (id == null || !id.toUpperCase().startsWith(prefix.toUpperCase())) {
                continue;
            }
            String number = id.substring(prefix.length()).trim();
            try {
                highest = Math.max(highest, Integer.parseInt(number));
            } catch (NumberFormatException ignored) {
                // ids that are not made of a number after the prefix are ignored
            }
        }
        return prefix + String.format("%0" + digits + "d", highest + 1);
    }

    protected static String[] fields(String line) {
        return line.split("\\|", -1);
    }

    protected static String value(String[] fields, int index) {
        return index < fields.length ? fields[index] : "";
    }

    protected static int number(String[] fields, int index) {
        try {
            return Integer.parseInt(value(fields, index).trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    protected static double money(String[] fields, int index) {
        try {
            return Double.parseDouble(value(fields, index).trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
