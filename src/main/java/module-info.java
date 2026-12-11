module cl.duoc.granoorigenroasters {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;

    opens cl.duoc.granoorigenroasters to javafx.fxml;
    exports cl.duoc.granoorigenroasters;
}