package Repository;

import java.util.List;

public interface Repository<T, ID> {

   void add(T item);

   void remove(ID id);

   void clear();

   T findById(ID id);

   List<T> findAll();
}
