module org.arcctg.lab6_oop {
    requires javafx.controls;
    requires javafx.fxml;

    opens org.arcctg.lab6_oop to javafx.fxml;
    exports org.arcctg.lab6_oop;
}