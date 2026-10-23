package vsu.cs.oop.task1.galleryoptimizer.PhotoObject;

import javafx.scene.image.Image;

import java.nio.file.Files;
import java.nio.file.Path;

public class Photo {
    Image img;
    MetaData metadata;
    String name;
    Path path;

    public Photo(String name, Path path){
        this.name = name;
        this.path = path;
        img =new Image(String.valueOf(path));
    }

    public void photoWriter(){

    }


}
