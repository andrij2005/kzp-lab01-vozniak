package ua.lpnu.kzp;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Stores objects and provides immutable snapshots and predicate-based lookup.
 *
 * @param <T> stored object type
 */
public final class Repository<T> {
    private final List<T> items = new ArrayList<>();

    /**
     * Adds a non-null item to the repository.
     *
     * @param item item to store
     */
    public void add(T item) {
        items.add(Objects.requireNonNull(item, "Repository item cannot be null"));
    }

    /**
     * Returns an immutable snapshot of the stored items.
     *
     * @return immutable copy of the repository contents
     */
    public List<T> all() {
        return List.copyOf(items);
    }

    /**
     * Returns all items matching the supplied condition.
     *
     * @param predicate condition to apply
     * @return immutable list of matching items
     */
    public List<T> find(Predicate<? super T> predicate) {
        Objects.requireNonNull(predicate, "Predicate cannot be null");
        return items.stream().filter(predicate).toList();
    }
}
