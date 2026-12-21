package interfaces;

import java.util.List;

public interface Searchable<T> {
    List<T> cari(String keyword);
}
