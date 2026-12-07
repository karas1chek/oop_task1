package vsu.cs.oop.task1.galleryoptimizer.PhotoObject;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class Folder {
    private final Path path;
    private final List<Photo> contains;
    private PhotoProcessor processor;

    public Folder(Path path, PhotoProcessor processor) {
        this.path = path;
        this.contains = new ArrayList<Photo>();
        this.processor = processor;
    }

    public void add(Path path) {
        Photo photo = new Photo(String.valueOf(path.getFileName()), path);
        contains.add(photo);
    }

    public void add(Photo photo) {
        contains.add(photo);
    }

    public void delete(Photo photo) {
        contains.remove(photo);
    }

    public List<Photo> getContains() {
        return Collections.unmodifiableList(contains);
    }

    public Path getPath() {
        return path;
    }

    public PhotoProcessor getProcessor() {
        return processor;
    }

    public void setProcessor(PhotoProcessor processor) {
        this.processor = processor;
    }

    public List<List<Photo>> findSimilarPhotos() {
        return processor.findSimilarPhotos(contains);
    }

    public List<Photo> filterByTags(Set<Category> selectedCategories) {
        if (selectedCategories.isEmpty()) {
            return new ArrayList<Photo>(contains);
        }

        List<Photo> filtered = new ArrayList<Photo>();
        for (Photo photo : contains) {
            Set<Category> photoCategories = photo.getCategories();
            boolean hasMatch = false;
            for (Category category : selectedCategories) {
                if (photoCategories.contains(category)) {
                    hasMatch = true;
                    break;
                }
            }
            if (hasMatch) {
                filtered.add(photo);
            }
        }
        return filtered;
    }
}
