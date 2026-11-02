package vsu.cs.oop.task1.galleryoptimizer.PhotoObject;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Folder {
    MetaData metadata;
    Path path;
    ArrayList<Photo> contains;

    public Folder(Path path){
        this.path = path;
        this.contains = new ArrayList<>();
    }

    public Folder(){
        this.path = null;
        this.contains = new ArrayList<>();
    }

    public void add(Path path){
        Photo photo = new Photo(String.valueOf(path.getFileName()), path);
        this.contains.add(photo);
    }

    public void add(Photo photo){
        this.contains.add(photo);
    }

    public void delete(Photo photo){
        this.contains.remove(photo);
    }

    public ArrayList<Photo> getContains(){
        return contains;
    }

    public Path getPath() {
        return path;
    }

    public MetaData getMetadata() {
        return metadata;
    }

    public void setMetadata(MetaData metadata) {
        this.metadata = metadata;
    }

    public List<Photo> filterByTags(Set<CATEGORIES> selectedCategories, Set<WEATHER> selectedWeather) {
        List<Photo> filtered = new ArrayList<>();

        for (Photo photo : contains) {
            boolean matchesCategories = selectedCategories.isEmpty() ||
                    photo.getCategories().containsAll(selectedCategories);
            boolean matchesWeather = selectedWeather.isEmpty() ||
                    photo.getWeather().containsAll(selectedWeather);

            if (matchesCategories && matchesWeather) {
                filtered.add(photo);
            }
        }

        return filtered;
    }
}