package vsu.cs.oop.task1.galleryoptimizer.PhotoObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Stream;

public class Obrabotchik {

    public Folder givePath(Path pathToMainFolder, SimilarPhotoFinder similarPhotoFinder) {
        if (pathToMainFolder == null || !Files.isDirectory(pathToMainFolder)) {
            throw new IllegalArgumentException("Указанный путь не является папкой: " + pathToMainFolder);
        }

        Folder mainfolder = new Folder(pathToMainFolder, similarPhotoFinder);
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
        Set<Category> categories = photo.getCategories();

        for (Category category : Category.DEFAULT_ORDER) {
            if (categories.contains(category)) {
                return category.getName();
            }
        }

        for (Category category : categories) {
            return category.getName();
        }

        return Category.OTHER_FOLDER_NAME;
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
