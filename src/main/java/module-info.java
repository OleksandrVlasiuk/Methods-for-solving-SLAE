module com.example.kursova_gmres {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires org.kordamp.bootstrapfx.core;

    opens com.example.kursova_gmres to javafx.fxml;
    exports com.example.kursova_gmres;
}