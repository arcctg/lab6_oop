package org.arcctg.lab6_oop.lab6;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Lab6Controller {

    private final List<Process> processesObject2 = new ArrayList<>();
    private final List<Process> processesObject3 = new ArrayList<>();
    private Stage primaryStage;

    @FXML private TextArea logArea;

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    @FXML
    private void onExecute() {
        try {
            executeWorkflow();
        } catch (Exception ex) {
            logArea.appendText("Помилка: " + ex.getMessage() + "\n");
            ex.printStackTrace();
        }
    }

    private void executeWorkflow() throws IOException {
        logArea.clear();
        logArea.appendText("Початок виконання...\n");

        cleanup();
        logArea.appendText("Попередні процеси закриті.\n");

        Optional<InputParameters> params = getInputParameters();
        if (params.isEmpty()) {
            return;
        }

        Process processObject2 = launchObject2(params.get());
        if (processObject2 == null) {
            return;
        }

        scheduleObject3Launch(processObject2);
        logArea.appendText("Очікування запуску Object2...\n");
    }

    private Optional<InputParameters> getInputParameters() {
        Optional<InputParameters> result = showInputDialog();
        if (result.isEmpty()) {
            logArea.appendText("Операцію скасовано.\n");
            return Optional.empty();
        }

        InputParameters params = result.get();
        logArea.appendText(String.format("Отримано параметри: n=%s, Min=%s, Max=%s%n",
            params.n(), params.min(), params.max()));
        return result;
    }

    private Process launchObject2(InputParameters params) throws IOException {
        logArea.appendText("Запуск Object2...\n");
        Process processObject2 = startObject2(params.n(), params.min(), params.max());
        if (processObject2 == null) {
            logArea.appendText("Помилка запуску Object2!\n");
            return null;
        }

        processesObject2.add(processObject2);
        startProcessOutputReader(processObject2, "Object2");
        return processObject2;
    }

    private void scheduleObject3Launch(Process processObject2) {
        Thread waitThread = new Thread(() -> {
            try {
                waitForObject2Startup(processObject2);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        waitThread.setDaemon(true);
        waitThread.start();
    }

    private void waitForObject2Startup(Process processObject2) throws InterruptedException {
        Thread.sleep(500);
        if (processObject2.isAlive()) {
            handleObject2Success();
        } else {
            handleObject2Failure(processObject2);
        }
    }

    private void handleObject2Success() throws InterruptedException {
        Platform.runLater(() -> {
            logArea.appendText("Object2 успішно запущено. Вікно має бути видиме.\n");
            logArea.appendText("Очікування заповнення буфера обміну (2 сек)...\n");
        });

        Thread.sleep(2000);
        launchObject3OnUiThread();
    }

    private void launchObject3OnUiThread() {
        Platform.runLater(() -> {
            try {
                logArea.appendText("Запуск Object3...\n");
                Process processObject3 = startObject3();
                if (processObject3 != null) {
                    processesObject3.add(processObject3);
                    startProcessOutputReader(processObject3, "Object3");
                    logArea.appendText("Object3 запущено.\n");
                } else {
                    logArea.appendText("Помилка запуску Object3!\n");
                }
            } catch (IOException e) {
                logArea.appendText("Помилка запуску Object3: " + e.getMessage() + "\n");
            }
        });
    }

    private void handleObject2Failure(Process processObject2) {
        Platform.runLater(() -> {
            logArea.appendText("Помилка: Object2 завершився занадто швидко (код: " +
                processObject2.exitValue() + ")\n");
        });
    }

    private Optional<InputParameters> showInputDialog() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("InputDialog.fxml"));
            javafx.scene.Parent content = loader.load();
            InputDialogController controller = loader.getController();

            Dialog<InputParameters> dialog = new Dialog<>();
            dialog.setTitle("Введення параметрів");
            dialog.setHeaderText("Введіть параметри для генерації вектору");
            dialog.getDialogPane().setContent(content);
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

            dialog.setResultConverter(buttonType -> {
                if (buttonType == ButtonType.OK) {
                    try {
                        return controller.buildResult();
                    } catch (IllegalArgumentException ex) {
                        showError(ex.getMessage());
                        return null;
                    }
                }
                return null;
            });

            return dialog.showAndWait();
        } catch (IOException e) {
            showError("Не вдалося відкрити діалог: " + e.getMessage());
            return Optional.empty();
        }
    }

    private Process startObject2(String n, String min, String max) throws IOException {
        String currentDir = System.getProperty("user.dir");
        Path object2JarPath = Paths.get(currentDir, "target", "object2.jar");

        double xPos = primaryStage.getX() + primaryStage.getWidth() + 20;
        double yPos = primaryStage.getY();

        if (!Files.exists(object2JarPath)) {
            logArea.appendText("Помилка: object2.jar не знайдено!\n");
            return null;
        }

        List<String> command = prepCommands(object2JarPath, n, min, max, String.valueOf(xPos),
            String.valueOf(yPos));

        ProcessBuilder pb = new ProcessBuilder(command);
        pb.directory(new File(currentDir));
        pb.redirectErrorStream(true);
        logArea.appendText("Запуск Object2 з JAR (спрощений)...\n");

        return pb.start();
    }

    private Process startObject3() throws IOException {
        String currentDir = System.getProperty("user.dir");
        Path object3JarPath = Paths.get(currentDir, "target", "object3.jar");

        double xPos = primaryStage.getX();
        double yPos = primaryStage.getY() + primaryStage.getHeight() + 20;

        if (!Files.exists(object3JarPath)) {
            logArea.appendText("Помилка: object3.jar не знайдено!\n");
            return null;
        }

        List<String> command = prepCommands(object3JarPath, String.valueOf(xPos), String.valueOf(yPos));

        ProcessBuilder pb = new ProcessBuilder(command);
        pb.directory(new File(currentDir));
        pb.redirectErrorStream(true);
        logArea.appendText("Запуск Object3 з JAR (спрощений)...\n");

        return pb.start();
    }

    private List<String> prepCommands(Path objectJarPath, String... param1) {
        var commands = new ArrayList<>(
            Arrays.asList(getJavaExecutable(), "-Dstdout.encoding=UTF-8",
                "-Djava.util.logging.config.file", "-jar", objectJarPath.toString())
        );
        commands.addAll(Arrays.asList(param1));

        return commands;
    }

    private String getJavaExecutable() {
        String javaHome = System.getProperty("java.home");
        return javaHome + File.separator + "bin" + File.separator + "java";
    }

    private void startProcessOutputReader(Process process, String processName) {
        Thread readerThread = new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), java.nio.charset.StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    final String logLine = line;
                    Platform.runLater(() -> logArea.appendText("[" + processName + "] " + logLine + "\n"));
                }
            } catch (IOException e) {
                Platform.runLater(() ->
                    logArea.appendText("[" + processName + "] Помилка читання виводу: " + e.getMessage() + "\n"));
            }
        });
        readerThread.setDaemon(true);
        readerThread.start();
    }

    void cleanup() {
        for (Process p : processesObject2) {
            if (p != null && p.isAlive()) p.destroy();
        }
        processesObject2.clear();

        for (Process p : processesObject3) {
            if (p != null && p.isAlive()) p.destroy();
        }
        processesObject3.clear();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Помилка");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}