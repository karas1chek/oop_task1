package vsu.cs.oop.task1.galleryoptimizer;

import vsu.cs.oop.task1.galleryoptimizer.PhotoObject.CATEGORIES;
import vsu.cs.oop.task1.galleryoptimizer.PhotoObject.Folder;
import vsu.cs.oop.task1.galleryoptimizer.PhotoObject.Photo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Stream;

public class Obrabotchik {

    public Folder givePath(Path pathToMainFolder) {
        if (pathToMainFolder == null || !Files.isDirectory(pathToMainFolder)) {
            throw new IllegalArgumentException("Указанный путь не является папкой: " + pathToMainFolder);
        }

        Folder mainfolder = new Folder(pathToMainFolder);
        try (Stream<Path> content = Files.list(pathToMainFolder)) {
            content.filter(p -> Files.isRegularFile(p) && isImage(p))
                    .forEach(mainfolder::add);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось прочитать папку: " + pathToMainFolder, e);
        }
        return mainfolder;
    }

    public int distribute(Folder folder, Path destination, boolean copy) throws IOException {
        int count = 0;
        for (Photo photo : folder.getContains()) {
            Path targetDir = destination.resolve(categoryFolder(photo));
            Files.createDirectories(targetDir);

            Path target = targetDir.resolve(photo.getName());
            if (Files.exists(target)) {
                continue;
            }

            if (copy) {
                Files.copy(photo.getPath(), target);
            } else {
                Files.move(photo.getPath(), target);
            }
            count++;
        }
        return count;
    }

    private String categoryFolder(Photo photo) {
        Set<CATEGORIES> categories = photo.getCategories();
        if (categories.contains(CATEGORIES.ANIMAL)) return "Животные";
        if (categories.contains(CATEGORIES.NATURMORT)) return "Натюрморт";
        if (categories.contains(CATEGORIES.PEOPLE)) return "Люди";
        if (categories.contains(CATEGORIES.LOCATION)) return "Локации";
        return "Прочее";
    }

    private boolean isImage(Path path) {
        String name = path.toString().toLowerCase();
        return name.endsWith(".jpg")
                || name.endsWith(".jpeg")
                || name.endsWith(".png")
                || name.endsWith(".gif")
                || name.endsWith(".bmp");
    }
}
