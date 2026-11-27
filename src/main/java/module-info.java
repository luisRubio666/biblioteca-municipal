module cl.duoc.bibliotecamunicipal {
    requires javafx.controls;
    requires javafx.fxml;


    opens cl.duoc.bibliotecamunicipal to javafx.fxml;
    exports cl.duoc.bibliotecamunicipal;
}