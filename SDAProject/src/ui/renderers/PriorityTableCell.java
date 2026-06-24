package ui.renderers;

import com.trimanagepro.domain.Priority;
import com.trimanagepro.domain.Task;
import javafx.scene.control.TableCell;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Custom TableCell renderer for Priority column
 * Applies color coding based on priority level:
 * - HIGH: Red, Bold
 * - MEDIUM: Orange
 * - LOW: Green
 */
public class PriorityTableCell extends TableCell<Task, Priority> {
    
    @Override
    protected void updateItem(Priority priority, boolean empty) {
        super.updateItem(priority, empty);
        
        if (empty || priority == null) {
            setText(null);
            setStyle("");
            setFont(Font.getDefault());
        } else {
            setText(priority.name());
            
            switch (priority) {
                case HIGH:
                    setTextFill(Color.RED);
                    setFont(Font.font("System", FontWeight.BOLD, 14));
                    setStyle("-fx-text-fill: #D32F2F; -fx-font-weight: bold;");
                    break;
                    
                case MEDIUM:
                    setTextFill(Color.ORANGE);
                    setFont(Font.getDefault());
                    setStyle("-fx-text-fill: #F57C00;");
                    break;
                    
                case LOW:
                    setTextFill(Color.GREEN);
                    setFont(Font.getDefault());
                    setStyle("-fx-text-fill: #388E3C;");
                    break;
                    
                default:
                    setTextFill(Color.BLACK);
                    setStyle("");
                    setFont(Font.getDefault());
                    break;
            }
        }
    }
}
