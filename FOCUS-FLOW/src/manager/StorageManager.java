package manager;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import model.AppData;

/** Loads and saves AppData using Java Serialization (focusflow-data.ser). */
public class StorageManager {
    public static final String FILE_NAME = "focusflow-data.ser";
    private final File file;
    private AppData data;

    public StorageManager() { this(new File(System.getProperty("user.dir"), FILE_NAME)); }

    public StorageManager(File file) {
        this.file = file;
        load();
    }

    public AppData data() { return data; }
    public File getFile() { return file; }

    private void load() {
        if (!file.exists()) {
            data = new AppData();
            save();
            return;
        }
        try (ObjectInputStream in = new ObjectInputStream(new BufferedInputStream(new FileInputStream(file)))) {
            Object o = in.readObject();
            if (!(o instanceof AppData)) throw new IOException("Unexpected file content");
            data = (AppData) o;
            data.repair();
        } catch (Exception ex) {
            // Corrupted file: keep a backup copy and start fresh.
            System.err.println("Could not read " + file + " (" + ex + "). Starting with fresh data.");
            File backup = new File(file.getPath() + ".corrupt-" + System.currentTimeMillis());
            if (!file.renameTo(backup)) file.delete();
            data = new AppData();
            save();
        }
    }

    public synchronized void save() {
        File tmp = new File(file.getPath() + ".tmp");
        try (ObjectOutputStream out = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(tmp)))) {
            out.writeObject(data);
        } catch (IOException ex) {
            System.err.println("Save failed: " + ex.getMessage());
            return;
        }
        try {
            Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            System.err.println("Save failed: " + ex.getMessage());
        }
    }
}
