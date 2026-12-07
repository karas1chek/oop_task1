package vsu.cs.oop.task1.galleryoptimizer.PhotoObject;

import java.util.List;
import java.util.Set;

public interface PhotoProcessor {
    boolean isAvailable();

    void initialize();

    void classify(Photo photo);

    List<List<Photo>> findSimilarPhotos(List<Photo> photos);

    Set<Category> getCategories();
}
