module vsu.cs.oop.task1.galleryoptimizer {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;

    opens vsu.cs.oop.task1.galleryoptimizer to javafx.fxml;
    exports vsu.cs.oop.task1.galleryoptimizer;
}