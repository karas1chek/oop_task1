package vsu.cs.oop.task1.galleryoptimizer;

import vsu.cs.oop.task1.galleryoptimizer.PhotoObject.Folder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.stream.Stream;

public class Obrabotchik {

    public void givePath(Path pathToMainFolder){
        try {
       Stream<Path> content =   Files.list(pathToMainFolder);
            Folder mainfolder = new Folder(pathToMainFolder);
            content.forEach((x)-> mainfolder.add(x));
            //Stream.of(content).(Path x) -> mainfolder.add(x);
        } catch (IOException e) {
           //поп-ап мессадже про то что не то чето дали
            throw new RuntimeException(e);
        }

    }

}
