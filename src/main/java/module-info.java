module edu.dccc.gameselector.animalhatsappryker {
    requires javafx.controls;
    requires javafx.fxml;


    opens edu.dccc.animalhats to javafx.fxml;
    exports edu.dccc.animalhats;
}