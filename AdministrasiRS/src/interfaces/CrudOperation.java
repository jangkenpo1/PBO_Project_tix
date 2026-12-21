package interfaces;

import java.util.List;

public interface CrudOperation<T> {
    boolean tambah(T data);
    boolean ubah(T data);
    boolean hapus(int id);
    List<T> getAll();
}
