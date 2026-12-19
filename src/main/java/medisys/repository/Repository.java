package medisys.repository;

import java.util.List;

import medisys.model.enums.Identifiable;

public interface Repository<T extends Identifiable> {
    List<T> findAll();
    T findById(String id);
    void save(T entity);
    boolean deleteById(String id);
}
