package vsu.cs.oop.task1.galleryoptimizer.PhotoObject;

import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

public class Photo {
    private final String name;
    private final Path path;
    private final Set<CATEGORIES> categories;

    public Photo(String name, Path path) {
        this.name = name;
        this.path = path;
        this.categories = new HashSet<>();
    }

    public Path getPath() {
        return path;
    }

    public String getName() {
        return name;
    }

    public Set<CATEGORIES> getCategories() {
        return categories;
    }

    public void addCategory(CATEGORIES category) {
        this.categories.add(category);
    }
}
