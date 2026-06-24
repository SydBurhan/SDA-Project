package com.trimanagepro.app;

import com.trimanagepro.persistence.DbConnectionManager;
import com.trimanagepro.repository.JdbcTaskRepository;
import com.trimanagepro.repository.TaskRepository;
import com.trimanagepro.service.TaskService;
import com.trimanagepro.service.TaskServiceImpl;
import com.trimanagepro.service.ValidationServiceImpl;
import javafx.application.Application;
import javafx.stage.Stage;
import ui.Navigation;

public class Main extends Application 
{

    public static SystemController systemController;

    @Override
    public void start(Stage stage) {

        // 1️⃣ Initialize DB connection
        DbConnectionManager.init(
                "jdbc:mysql://localhost:3306/trimanage",
                "root",
                "Burhan"
        );
        
        // 1.5 Initialize Schema (Auto-update)
        com.trimanagepro.persistence.SchemaInitializer.init();

        // 2️⃣ Task repository ONLY
        TaskRepository taskRepo = new JdbcTaskRepository();

        // 3️⃣ Task service – ONLY two parameters now
        TaskService taskService =
                new TaskServiceImpl(taskRepo, new ValidationServiceImpl());

        // 4️⃣ System controller
        systemController = new SystemController(taskService);

        // 5️⃣ Load UI
        Navigation.setStage(stage);
        Navigation.navigate("LoginView.fxml");

        stage.setTitle("TriManage Pro - Login");
        stage.setResizable(false); // Lock size for login
        stage.setWidth(500);
        stage.setHeight(650);
        stage.centerOnScreen(); // Center the login window
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
