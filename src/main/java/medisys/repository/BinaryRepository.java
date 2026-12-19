package medisys.repository;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

import medisys.model.enums.Identifiable;

public class BinaryRepository<T extends Identifiable> implements Repository<T> {
    private final File file;
    private final List<T> items;

    public BinaryRepository(String filePath) {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("File path is required");
        }
        this.file = new File(filePath);
        File parentDir = this.file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }
        this.items = loadFromFile();
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(items);
    }

    @Override
    public T findById(String id) {
        if (id == null) {
            return null;
        }
        for (T item : items) {
            if (item.getId().equals(id.trim())) {
                return item;
            }
        }
        return null;
    }

    @Override
    public void save(T entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Cannot save null entity");
        }
     
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId().equals(entity.getId())) {
                items.set(i, entity);
                writeToFile();
                return;
            }
        }
        items.add(entity);
        writeToFile();
    }

    @Override
    public boolean deleteById(String id) {
        if (id == null) {
            return false;
        }
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId().equals(id.trim())) {
                items.remove(i);
                writeToFile();
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    private List<T> loadFromFile() {
        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (List<T>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Failed to load " + file.getPath() + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private void writeToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(items);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save data to " + file.getPath(), e);
        }
    }
}