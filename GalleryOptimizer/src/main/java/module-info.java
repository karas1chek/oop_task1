module vsu.cs.oop.task1.galleryoptimizer {
    requires javafx.controls;
    requires javafx.fxml;


    requires javafx.graphics;

    opens vsu.cs.oop.task1.galleryoptimizer to javafx.fxml;
    exports vsu.cs.oop.task1.galleryoptimizer;
}