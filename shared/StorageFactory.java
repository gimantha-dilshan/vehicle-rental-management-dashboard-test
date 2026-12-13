import java.io.File;

// Chooses which DataStorage to use. The rest of the program only sees the interface.
public class StorageFactory {
    public static DataStorage open(String configFile) {
        if (new File(configFile).exists()) {
            return new SqlStorage(configFile);
        }
        return new MemoryStorage(); // demo mode: nothing is saved
    }
}
