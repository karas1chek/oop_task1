module vsu.cs.oop.task1.galleryoptimizer {
    requires javafx.controls;
    requires javafx.fxml;


    requires javafx.graphics;
    requires opencv;
    requires com.google.gson;
    requires com.microsoft.onnxruntime;
    requires java.desktop;

    opens vsu.cs.oop.task1.galleryoptimizer to javafx.fxml;
    exports vsu.cs.oop.task1.galleryoptimizer;
}