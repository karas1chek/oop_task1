package vsu.cs.oop.task1.galleryoptimizer;

import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;
import javafx.util.Duration;
import vsu.cs.oop.task1.galleryoptimizer.PhotoObject.AIshka;
import vsu.cs.oop.task1.galleryoptimizer.PhotoObject.Category;
import vsu.cs.oop.task1.galleryoptimizer.PhotoObject.Folder;
import vsu.cs.oop.task1.galleryoptimizer.PhotoObject.Obrabotchik;
import vsu.cs.oop.task1.galleryoptimizer.PhotoObject.Photo;
import vsu.cs.oop.task1.galleryoptimizer.PhotoObject.PhotoClassifier;
import vsu.cs.oop.task1.galleryoptimizer.PhotoObject.SimilarPhotoFinder;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class HelloController {

    private static final double HOVER_SCALE = 1.15;
    private static final double MIN_ZOOM = 1.0;
    private static final double MAX_ZOOM = 5.0;
    private static final String THUMB_STYLE =
            "-fx-border-color: #cccccc; -fx-border-width: 2; -fx-border-radius: 5; -fx-background-color: white;";
    private static final String THUMB_HOVER_STYLE =
            "-fx-border-color: #0078d7; -fx-border-width: 3; -fx-border-radius: 5; -fx-background-color: white; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 15, 0, 0, 0);";
    private static final String DARK_STYLE = "-fx-background-color: #222222;";
    private static final String INFO_STYLE =
            "-fx-text-fill: white; -fx-background-color: #333333; -fx-padding: 10; -fx-font-size: 13px;";
    private static final String ROOT_STYLE = "-fx-background-color: #333333;";

    @FXML private Label welcomeText;
    @FXML private TextField pathTextField;
    @FXML private FlowPane galleryContainer;
    @FXML private FlowPane categoryPane;

    private final PhotoClassifier classifier;
    private final SimilarPhotoFinder similarPhotoFinder;
    private final Obrabotchik obrabotchik = new Obrabotchik();
    private final List<CheckBox> categoryChecks = new ArrayList<CheckBox>();
    private Folder mainfolder;
    private double zoom = 1.0;

    public HelloController() {
        AIshka ai = new AIshka();
        this.classifier = ai;
        this.similarPhotoFinder = ai;
    }

    @FXML
    private void initialize() {
        for (Category category : classifier.getCategories()) {
            addCategoryCheck(category.getName());
        }
        setFilterDisabled(true);
    }

    @FXML
    private void onBrowseButtonClick() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Выберите папку с фотографиями");

        String current = pathTextField.getText();
        if (current != null && !current.isBlank()) {
            File start = new File(current.trim());
            if (start.isDirectory()) {
                chooser.setInitialDirectory(start);
            }
        }

        File chosen = chooser.showDialog(pathTextField.getScene().getWindow());
        if (chosen != null) {
            pathTextField.setText(chosen.getAbsolutePath());
            onLoadButtonClick();
        }
    }

    @FXML
    private void onLoadButtonClick() {
        String rawPath = pathTextField.getText();
        if (rawPath == null || rawPath.trim().isEmpty()) {
            welcomeText.setText("Укажите путь к папке с фотографиями");
            return;
        }

        galleryContainer.getChildren().clear();
        for (CheckBox checkBox : categoryChecks) {
            checkBox.setSelected(false);
        }
        setFilterDisabled(true);
        welcomeText.setText("Чтение файлов...");

        Folder folder;
        try {
            folder = obrabotchik.givePath(Path.of(rawPath.trim()), similarPhotoFinder);
        } catch (Exception e) {
            mainfolder = null;
            welcomeText.setText("Не удалось открыть папку");
            showError("Не удалось загрузить папку",
                    "Проверьте правильность указанного пути:\n" + rawPath);
            setFilterDisabled(true);
            return;
        }

        mainfolder = folder;
        List<Photo> photos = folder.getContains();

        if (photos.isEmpty()) {
            welcomeText.setText("В выбранной папке нет изображений");
            setFilterDisabled(true);
            return;
        }

        addPhotosToGallery(photos);
        welcomeText.setText("Загружено: " + photos.size());

        startAiAnalysis(photos);
    }

    private void startAiAnalysis(List<Photo> photos) {
        if (!classifier.isAvailable()) {
            welcomeText.setText("Загружено: " + photos.size() + " — ИИ не найден");
            setFilterDisabled(true);
            return;
        }

        Thread aiThread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    classifier.initialize();
                    int total = photos.size();
                    boolean classified = false;
                    for (int i = 0; i < total; i++) {
                        Photo photo = photos.get(i);
                        classifier.classify(photo);
                        if (!photo.getCategories().isEmpty()) {
                            classified = true;
                        }
                        final int current = i + 1;
                        Platform.runLater(new Runnable() {
                            @Override
                            public void run() {
                                welcomeText.setText("Анализ: " + current + "/" + total);
                            }
                        });
                    }
                    final boolean hasCategories = classified;
                    Platform.runLater(new Runnable() {
                        @Override
                        public void run() {
                            if (hasCategories) {
                                welcomeText.setText("Готово: " + total);
                                addPhotosToGallery(photos);
                            } else {
                                welcomeText.setText("Загружено: " + total + " — ИИ недоступен");
                            }
                            setFilterDisabled(!hasCategories);
                        }
                    });
                } catch (Exception e) {
                    Platform.runLater(new Runnable() {
                        @Override
                        public void run() {
                            welcomeText.setText("Загружено: " + photos.size() + " — ИИ недоступен");
                            setFilterDisabled(true);
                        }
                    });
                }
            }
        });
        aiThread.setDaemon(true);
        aiThread.start();
    }

    @FXML
    private void onFindDuplicatesClick() {
        if (mainfolder == null || mainfolder.getContains().isEmpty()) {
            welcomeText.setText("Сначала загрузите фотографии!");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("duplicates-view.fxml"));
            Parent root = loader.load();

            DuplicatesController controller = loader.getController();
            controller.setMainFolder(mainfolder);

            Stage stage = new Stage();
            stage.setTitle("Поиск похожих фотографий");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            showError("Ошибка", "Не удалось открыть окно поиска похожих фотографий.");
        }
    }

    @FXML
    private void onDistributeClick() {
        if (mainfolder == null || mainfolder.getContains().isEmpty()) {
            welcomeText.setText("Сначала загрузите фотографии!");
            return;
        }

        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Папка для фотографий по категориям");
        File initialDirectory = mainfolder.getPath().toFile();
        if (initialDirectory.isDirectory()) {
            chooser.setInitialDirectory(initialDirectory);
        }

        File chosen = chooser.showDialog(pathTextField.getScene().getWindow());
        if (chosen == null) return;

        CheckBox copyCheck = new CheckBox("Копировать, не перемещать");
        VBox confirmBox = new VBox(10,
                new Label("Распределить " + mainfolder.getContains().size() + " фотографий по папкам?"),
                copyCheck);

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Распределение");
        confirm.setHeaderText(null);
        confirm.getDialogPane().setContent(confirmBox);
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        boolean copy = copyCheck.isSelected();
        try {
            int count = obrabotchik.distribute(mainfolder, chosen.toPath(), copy);
            onLoadButtonClick();
            welcomeText.setText((copy ? "Скопировано: " : "Перемещено: ") + count);
        } catch (IOException e) {
            showError("Ошибка", "Не удалось распределить фотографии.");
        }
    }

    private void addCategoryCheck(String name) {
        CheckBox checkBox = new CheckBox(name);
        checkBox.setOnAction(event -> onFilterChange());
        categoryChecks.add(checkBox);
        categoryPane.getChildren().add(checkBox);
    }

    private void setFilterDisabled(boolean disabled) {
        for (CheckBox checkBox : categoryChecks) {
            checkBox.setDisable(disabled);
        }
    }

    private void addPhotosToGallery(List<Photo> photos) {
        galleryContainer.getChildren().clear();
        for (Photo photo : photos) {
            addImageToGallery(photo);
        }
    }

    @FXML
    private void onFilterChange() {
        if (mainfolder == null) return;

        Set<Category> selected = new HashSet<Category>();
        for (CheckBox checkBox : categoryChecks) {
            if (checkBox.isSelected()) {
                selected.add(new Category(checkBox.getText()));
            }
        }

        List<Photo> filtered = mainfolder.filterByTags(selected);
        addPhotosToGallery(filtered);
        welcomeText.setText("Показано: " + filtered.size() + " / " + mainfolder.getContains().size());
    }

    private void addImageToGallery(Photo photo) {
        try {
            Image thumbnail = new Image(photo.getPath().toUri().toString(), 150, 150, true, true, true);
            ImageView imageView = new ImageView(thumbnail);
            imageView.setPreserveRatio(true);
            imageView.setFitWidth(150);
            imageView.setFitHeight(150);
            imageView.setSmooth(true);

            StackPane wrapper = new StackPane(imageView);
            wrapper.setStyle(THUMB_STYLE);
            StackPane.setMargin(wrapper, new Insets(8));

            ScaleTransition enter = new ScaleTransition(Duration.millis(200), wrapper);
            enter.setToX(HOVER_SCALE);
            enter.setToY(HOVER_SCALE);

            ScaleTransition exit = new ScaleTransition(Duration.millis(200), wrapper);
            exit.setToX(1.0);
            exit.setToY(1.0);

            wrapper.setOnMouseEntered(event -> {
                wrapper.setStyle(THUMB_HOVER_STYLE);
                enter.playFromStart();
            });
            wrapper.setOnMouseExited(event -> {
                wrapper.setStyle(THUMB_STYLE);
                exit.playFromStart();
            });
            wrapper.setOnMouseClicked(event -> openImageInNewWindow(photo));

            galleryContainer.getChildren().add(wrapper);
        } catch (Exception e) {
            System.err.println("Не удалось показать фото: " + photo.getPath());
        }
    }

    private void openImageInNewWindow(Photo photo) {
        try {
            zoom = 1.0;

            Image fullImage = new Image(photo.getPath().toUri().toString());
            ImageView view = new ImageView(fullImage);
            view.setPreserveRatio(true);
            view.setFitWidth(800);
            view.setFitHeight(600);

            StackPane imagePane = new StackPane(view);
            imagePane.setStyle(DARK_STYLE);
            imagePane.setPrefSize(820, 620);
            imagePane.setOnScroll(event -> {
                double factor = event.getDeltaY() > 0 ? 1.1 : 1 / 1.1;
                zoom = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, zoom * factor));
                view.setScaleX(zoom);
                view.setScaleY(zoom);
                event.consume();
            });

            StringBuilder info = new StringBuilder();
            info.append("Файл: ").append(photo.getName()).append('\n');
            info.append("Путь: ").append(photo.getPath().toAbsolutePath()).append('\n');
            info.append("Размер: ").append((int) fullImage.getWidth()).append(" x ").append((int) fullImage.getHeight());
            if (!photo.getCategories().isEmpty()) {
                info.append("\nКатегории: ");
                for (Category category : photo.getCategories()) {
                    info.append(category.getName()).append(' ');
                }
            }

            Label infoLabel = new Label(info.toString());
            infoLabel.setStyle(INFO_STYLE);
            infoLabel.setMaxWidth(Double.MAX_VALUE);

            VBox root = new VBox(imagePane, infoLabel);
            root.setAlignment(Pos.CENTER);
            root.setStyle(ROOT_STYLE);

            Stage stage = new Stage();
            stage.setTitle(photo.getName());
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            showError("Ошибка", "Не удалось открыть изображение:\n" + photo.getPath());
        }
    }

    private void showError(String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
