package ui.controllers;

import com.trimanagepro.app.AppContext;
import com.trimanagepro.domain.Task;
import com.trimanagepro.domain.TaskStatus;
import com.trimanagepro.domain.Priority;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.Label;
import ui.Navigation;

import java.time.LocalDate;
import java.util.List;

public class StatisticsController {

    @FXML private Label totalTasksLabel;
    @FXML private Label pendingTasksLabel;
    @FXML private Label completedTasksLabel;

    @FXML private Label highPriorityLabel;
    @FXML private Label mediumPriorityLabel;
    @FXML private Label lowPriorityLabel;

    @FXML private Label overdueLabel;

    @FXML private PieChart statusPieChart;
    @FXML private BarChart<String, Number> priorityBarChart;

    @FXML
    public void initialize() {
        System.out.println("DEBUG: Loading statistics...");

        // Role-based filtering is handled by TaskService.getAllTasks():
        // - Admin/Supervisor: sees ALL tasks
        // - Employee: sees only tasks assigned to them
        List<Task> tasks = AppContext.system().getAllTasks();

        long total = tasks.size();
        long pending = tasks.stream().filter(t -> t.getStatus() == TaskStatus.PENDING).count();
        long completed = tasks.stream().filter(t -> t.getStatus() == TaskStatus.COMPLETED).count();

        long high = tasks.stream().filter(t -> t.getPriority() == Priority.HIGH).count();
        long medium = tasks.stream().filter(t -> t.getPriority() == Priority.MEDIUM).count();
        long low = tasks.stream().filter(t -> t.getPriority() == Priority.LOW).count();

        long overdue = tasks.stream()
                .filter(t -> t.getDeadline() != null)
                .filter(t -> t.getDeadline().isBefore(LocalDate.now()))
                .count();

        // Update labels - just show numbers for clean UI
        totalTasksLabel.setText(String.valueOf(total));
        pendingTasksLabel.setText(String.valueOf(pending));
        completedTasksLabel.setText(String.valueOf(completed));

        highPriorityLabel.setText(high + " tasks");
        mediumPriorityLabel.setText(medium + " tasks");
        lowPriorityLabel.setText(low + " tasks");

        overdueLabel.setText(String.valueOf(overdue));

        // === PIE CHART ===
        statusPieChart.getData().clear();
        statusPieChart.getData().addAll(
                new PieChart.Data("Pending", pending),
                new PieChart.Data("Completed", completed)
        );

        // === BAR CHART ===
        priorityBarChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Priority Levels");

        series.getData().add(new XYChart.Data<>("High", high));
        series.getData().add(new XYChart.Data<>("Medium", medium));
        series.getData().add(new XYChart.Data<>("Low", low));

        priorityBarChart.getData().add(series);
    }

    @FXML
    public void onBack() {
        Navigation.navigate("DashboardView.fxml");
    }
}
