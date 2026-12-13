
import java.util.ArrayList;
import java.util.List;

public class GenericRepository<T> {

    private final List<T> records = new ArrayList<>();

    public void add(T record) {
        if (record == null) {
            throw new IllegalArgumentException(
                    "Record cannot be null"
            );
        }

        records.add(record);
    }

    public List<T> getAll() {
        return new ArrayList<>(records);
    }


    public int size() {
        return records.size();
    }

    public boolean isEmpty() {
        return records.isEmpty();
    }
}
