module cl.duoc.granoorigenroasters {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires java.sql;

    opens cl.duoc.granoorigenroasters to javafx.fxml;
    exports cl.duoc.granoorigenroasters;

    opens cl.duoc.granoorigenroasters.controller to javafx.fxml;
    opens cl.duoc.granoorigenroasters.model to javafx.base;
}