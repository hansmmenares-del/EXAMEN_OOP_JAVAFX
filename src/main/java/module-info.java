module cl.laboratoriodental
{
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.laboratoriodental.controller to javafx.fxml;
    opens cl.laboratoriodental to javafx.fxml;

    exports cl.laboratoriodental;
}