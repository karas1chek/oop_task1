package vsu.cs.oop.task1.galleryoptimizer.PhotoObject;

import java.nio.file.Path;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class Photo {
    private final String name;
    private final Path path;
    private final Set<Category> categories;

    public Photo(String name, Path path) {
        this.name = name;
        this.path = path;
        this.categories = new HashSet<Category>();
    }

    public Path getPath() {
        return path;
    }

    public String getName() {
        return name;
    }

    public Set<Category> getCategories() {
        return Collections.unmodifiableSet(categories);
    }

    public void addCategory(Category category) {
        categories.add(category);
    }
}
