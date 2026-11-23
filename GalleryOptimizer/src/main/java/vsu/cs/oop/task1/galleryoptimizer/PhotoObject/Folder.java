package vsu.cs.oop.task1.galleryoptimizer.PhotoObject;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Folder {
    Path path;
    ArrayList<Photo> contains;

    public Folder(Path path) {
        this.path = path;
        this.contains = new ArrayList<>();
    }

    public Folder() {
        this.path = null;
        this.contains = new ArrayList<>();
    }

    public void add(Path path) {
        Photo photo = new Photo(String.valueOf(path.getFileName()), path);
        this.contains.add(photo);
    }

    public void add(Photo photo) {
        this.contains.add(photo);
    }

    public void delete(Photo photo) {
        this.contains.remove(photo);
    }

    public ArrayList<Photo> getContains() {
        return contains;
    }

    public Path getPath() {
        return path;
    }

    public List<List<Photo>> findSimilarPhotos() {
        return ImageComparator.findSimilarPhotos(contains);
    }

    public List<Photo> filterByTags(Set<CATEGORIES> selectedCategories) {
        if (selectedCategories.isEmpty()) {
            return contains;
        }

        List<Photo> filtered = new ArrayList<>();

        for (Photo photo : contains) {
            Set<CATEGORIES> photoCategories = photo.getCategories();

            boolean hasMatch = false;
            for (CATEGORIES category : selectedCategories) {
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
