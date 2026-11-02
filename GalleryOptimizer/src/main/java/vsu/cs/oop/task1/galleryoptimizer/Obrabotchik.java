package vsu.cs.oop.task1.galleryoptimizer;

import vsu.cs.oop.task1.galleryoptimizer.PhotoObject.Folder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

public class Obrabotchik {

    public Folder givePath(Path pathToMainFolder){
        try {
            Stream<Path> content = Files.list(pathToMainFolder);
            Folder mainfolder = new Folder(pathToMainFolder);
            //другие типв добавить и вщ в класс папка перенести
            //content.filter((Path x) ->x.endsWith("png") ).forEach((x)-> mainfolder.add(x));
            content.filter(p -> Files.isRegularFile(p) &&
                            (p.toString().toLowerCase().endsWith(".jpg") ||
                                    p.toString().toLowerCase().endsWith(".jpeg") ||
                                    p.toString().toLowerCase().endsWith(".png") ||
                                    p.toString().toLowerCase().endsWith(".gif")))
                    .forEach(x -> mainfolder.add(x));
            //Stream.of(content).(Path x) -> mainfolder.add(x);
            return mainfolder;
        } catch (IOException e) {
            //поп-ап мессадже про то что не то чето дали
            throw new RuntimeException(e);
        }
    }
}