package vsu.cs.oop.task1.galleryoptimizer.PhotoObject;

import java.nio.file.Path;
import java.util.ArrayList;

public class Folder {
    MetaData metadata;
    Path path;
    ArrayList<Photo> contains;


    public Folder( Path path){

        this.path = path;
    }
   public Folder(){

        this.path = path;
    }

    public void add(Path path){
       Photo photo = new Photo(String.valueOf(path.getFileName()),path);
        this.contains.add(photo);
    }
public void add(Photo photo){
        this.contains.add(photo);
}
    public void delete(Photo photo){
        this.contains.remove(photo);
    }

}
