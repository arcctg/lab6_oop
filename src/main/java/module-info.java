module org.arcctg.lab6_oop {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;

    opens org.arcctg.lab6_oop.lab6 to javafx.fxml;
    opens org.arcctg.lab6_oop.object2 to javafx.fxml;
    opens org.arcctg.lab6_oop.object3 to javafx.fxml;

    exports org.arcctg.lab6_oop.lab6;
    exports org.arcctg.lab6_oop.object2;
    exports org.arcctg.lab6_oop.object3;
}