module franky_torrres.finalp {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens franky_torrres.finalp.model to javafx.base;
    opens franky_torrres.finalp.controller to javafx.fxml;
    exports franky_torrres.finalp;
    exports franky_torrres.finalp.controller;
    exports franky_torrres.finalp.model;
    exports franky_torrres.finalp.view;
}