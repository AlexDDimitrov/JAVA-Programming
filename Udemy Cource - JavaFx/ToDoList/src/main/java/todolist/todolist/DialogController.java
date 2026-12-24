package todolist.todolist;

import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import todolist.todolist.datamodel.ToDoData;
import todolist.todolist.datamodel.ToDoItem;

import java.time.LocalDate;
import java.util.Locale;

public class DialogController {

    @FXML
    public TextField shortDescription;

    @FXML
    public TextArea detailsArea;

    @FXML
    public DatePicker deadlinePicker;

    public void processResults() {
        String shortDesc = shortDescription.getText().trim();
        String details = detailsArea.getText().trim();
        LocalDate deadline = deadlinePicker.getValue();

        ToDoData.getInstance().addTodoItem(new ToDoItem(shortDesc, details, deadline));
    }
}
