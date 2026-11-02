package vsu.cs.oop.task1.galleryoptimizer.PhotoObject;

import javafx.scene.image.Image;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

public class Photo {
    Image img;
    MetaData metadata;
    String name;
    Path path;

    Set<CATEGORIES> categories;
    Set<WEATHER> weather;

    public Photo(String name, Path path){
        this.name = name;
        this.path = path;
        this.img = new Image(path.toUri().toString());
        this.categories = new HashSet<>();
        this.weather = new HashSet<>();
    }

    public Image getImg(){
        return this.img;
    }

    public Path getPath() {
        return path;
    }

    public String getName() {
        return name;
    }

    public MetaData getMetadata() {
        return metadata;
    }

    public void setMetadata(MetaData metadata) {
        this.metadata = metadata;
    }

    public Set<CATEGORIES> getCategories() {
        return categories;
    }

    public Set<WEATHER> getWeather() {
        return weather;
    }

    public void addCategory(CATEGORIES category) {
        this.categories.add(category);
    }

    public void addWeather(WEATHER weatherType) {
        this.weather.add(weatherType);
    }

    public void removeCategory(CATEGORIES category) {
        this.categories.remove(category);
    }

    public void removeWeather(WEATHER weatherType) {
        this.weather.remove(weatherType);
    }

    public void photoWriter(){
    }
}