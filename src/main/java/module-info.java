module edu.dccc.animalhats {
    requires javafx.controls;
    requires javafx.fxml;

    opens edu.dccc.animalhats to javafx.fxml; // This is the crucial line
    exports edu.dccc.animalhats;
}