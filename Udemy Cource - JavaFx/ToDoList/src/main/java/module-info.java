module todolist.todolist {
    requires javafx.controls;
    requires javafx.fxml;


    opens todolist.todolist to javafx.fxml;
    exports todolist.todolist;
}