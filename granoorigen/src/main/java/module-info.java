module cl.duoc.granoorigen {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.granoorigen to javafx.fxml;
    exports cl.duoc.granoorigen;

    opens cl.duoc.granoorigen.controller to javafx.fxml;
    exports cl.duoc.granoorigen.controller;

    opens cl.duoc.granoorigen.model to javafx.fxml, javafx.base;
    exports cl.duoc.granoorigen.model;
}
