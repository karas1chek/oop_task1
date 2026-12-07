package vsu.cs.oop.task1.galleryoptimizer.PhotoObject;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class Folder {
    private final Path path;
    private final List<Photo> contains;
    private SimilarPhotoFinder similarPhotoFinder;

    public Folder(Path path, SimilarPhotoFinder similarPhotoFinder) {
        this.path = path;
        this.contains = new ArrayList<Photo>();
        this.similarPhotoFinder = similarPhotoFinder;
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

    public SimilarPhotoFinder getSimilarPhotoFinder() {
        return similarPhotoFinder;
    }

    public void setSimilarPhotoFinder(SimilarPhotoFinder similarPhotoFinder) {
        this.similarPhotoFinder = similarPhotoFinder;
    }

    public List<List<Photo>> findSimilarPhotos() {
        return similarPhotoFinder.findSimilarPhotos(contains);
    }

    public List<Photo> filterByTags(Set<Category> selectedCategories) {
        if (selectedCategories.isEmpty()) {
            return Collections.unmodifiableList(new ArrayList<Photo>(contains));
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
        return Collections.unmodifiableList(filtered);
    }
}
