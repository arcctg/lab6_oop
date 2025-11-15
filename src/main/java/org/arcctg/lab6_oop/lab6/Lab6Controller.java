package org.arcctg.lab6_oop.lab6;

import java.io.PrintWriter;
import java.net.ConnectException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Lab6Controller {

    private static final int OBJECT2_PORT = 5001;
    private static final int OBJECT3_PORT = 5002;
    private static final String LOCALHOST = "localhost";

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

    private void executeWorkflow() throws IOException, InterruptedException {
        logArea.clear();
        logArea.appendText("Початок виконання...\n");

        Optional<InputParameters> params = getInputParameters();
        if (params.isEmpty()) {
            return;
        }

        boolean object2Running = sendDataToObject2(params.get());

        if (!object2Running) {
            handleObject2NotRunning(params.get());
        } else {
            handleObject2AlreadyRunning();
        }
    }

    private void handleObject2NotRunning(InputParameters params) throws IOException, InterruptedException {
        logArea.appendText("Object2 не знайдено. Запускаємо новий процес...\n");
        Process processObject2 = launchObject2(params);
        if (processObject2 == null) {
            return;
        }

        if (!waitForObject2()) {
            return;
        }

        Thread.sleep(1000);
        handleObject3Workflow(processObject2);
    }

    private boolean waitForObject2() {
        logArea.appendText("Очікування запуску Object2...\n");
        boolean object2Started = waitForObject2ToStart(10, 500);

        if (!object2Started) {
            logArea.appendText("Помилка: Object2 не запустився вчасно.\n");
            return false;
        }

        logArea.appendText("Object2 успішно запущено.\n");
        return true;
    }

    private void handleObject3Workflow(Process processObject2) {
        boolean object3Running = sendRefreshToObject3();
        if (!object3Running) {
            logArea.appendText("Object3 не знайдено. Запускаємо новий процес...\n");
            scheduleObject3Launch(processObject2);
        } else {
            logArea.appendText("Object3 оновлено.\n");
        }
    }

    private void handleObject2AlreadyRunning() throws InterruptedException {
        logArea.appendText("Object2 оновлено. Даємо час на обробку даних...\n");
        Thread.sleep(800);

        logArea.appendText("Надсилаємо команду на оновлення до Object3...\n");
        refreshOrLaunchObject3();
    }

    private void refreshOrLaunchObject3() {
        boolean object3Running = sendRefreshToObject3();
        if (!object3Running) {
            logArea.appendText("Object3 не знайдено. Запускаємо новий процес...\n");
            launchObject3OnUiThread();
        } else {
            logArea.appendText("Object3 оновлено.\n");
        }
    }
    
    private boolean waitForObject2ToStart(int maxAttempts, long delayMs) {
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            if (!sleepAndCheckObject2(attempt, maxAttempts, delayMs)) {
                return false;
            }

            if (isObject2Running()) {
                logObject2Ready(attempt);
                return true;
            } else {
                logObject2NotReady(attempt, maxAttempts);
            }
        }
        return false;
    }

    private boolean sleepAndCheckObject2(int attempt, int maxAttempts, long delayMs) {
        try {
            Thread.sleep(delayMs);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private void logObject2Ready(int attempt) {
        logArea.appendText("Object2 готовий до роботи (спроба #" + attempt + ")\n");
    }

    private void logObject2NotReady(int attempt, int maxAttempts) {
        logArea.appendText("Object2 ще не готовий (спроба #" + attempt + "/" + maxAttempts + ")\n");
    }
    
    private boolean isObject2Running() {
        try (Socket socket = new Socket(LOCALHOST, OBJECT2_PORT)) {
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private boolean sendDataToObject2(InputParameters params) {
        try (Socket socket = new Socket(LOCALHOST, OBJECT2_PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            String data = params.toDataString();
            out.println(data);
            logArea.appendText("Дані надіслано до Object2: " + data + "\n");
            return true;
        } catch (ConnectException e) {
            logArea.appendText("Object2 не запущений (не вдалося з'єднатися на порту " + OBJECT2_PORT + ")\n");
            return false;
        } catch (IOException e) {
            logArea.appendText("Помилка з'єднання з Object2: " + e.getMessage() + "\n");
            return false;
        }
    }

    private boolean sendRefreshToObject3() {
        try (Socket socket = new Socket(LOCALHOST, OBJECT3_PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            out.println("refresh");
            logArea.appendText("Команду 'refresh' надіслано до Object3\n");
            return true;
        } catch (ConnectException e) {
            logArea.appendText("Object3 не запущений (не вдалося з'єднатися на порту " + OBJECT3_PORT + ")\n");
            return false;
        } catch (IOException e) {
            logArea.appendText("Помилка з'єднання з Object3: " + e.getMessage() + "\n");
            return false;
        }
    }

    private Optional<InputParameters> getInputParameters() {
        Optional<InputParameters> result = showInputDialog();
        if (result.isEmpty()) {
            logArea.appendText("Операцію скасовано.\n");
            return Optional.empty();
        }

        logReceivedParams(result.get());
        return result;
    }

    private void logReceivedParams(InputParameters params) {
        logArea.appendText(String.format("Отримано параметри: n=%s, Min=%s, Max=%s%n",
            params.n(), params.min(), params.max()));
    }

    private Process launchObject2(InputParameters params) throws IOException {
        logArea.appendText("Запуск Object2...\n");
        Process processObject2 = startObject2(params.n(), params.min(), params.max());
        if (processObject2 == null) {
            logArea.appendText("Помилка запуску Object2!\n");
            return null;
        }

        registerAndMonitorProcess(processObject2);
        return processObject2;
    }

    private void registerAndMonitorProcess(Process processObject2) {
        processesObject2.add(processObject2);
        startProcessOutputReader(processObject2, "Object2");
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
                executeObject3Launch();
            } catch (IOException e) {
                logObject3LaunchError(e);
            }
        });
    }

    private void executeObject3Launch() throws IOException {
        logArea.appendText("Запуск Object3...\n");
        Process processObject3 = startObject3();

        if (processObject3 != null) {
            registerAndMonitorObject3(processObject3);
        } else {
            logArea.appendText("Помилка запуску Object3!\n");
        }
    }

    private void registerAndMonitorObject3(Process processObject3) {
        processesObject3.add(processObject3);
        startProcessOutputReader(processObject3, "Object3");
        logArea.appendText("Object3 запущено.\n");
    }

    private void logObject3LaunchError(IOException e) {
        logArea.appendText("Помилка запуску Object3: " + e.getMessage() + "\n");
    }

    private void handleObject2Failure(Process processObject2) {
        Platform.runLater(() -> {
            logArea.appendText("Помилка: Object2 завершився занадто швидко (код: " +
                processObject2.exitValue() + ")\n");
        });
    }

    private Optional<InputParameters> showInputDialog() {
        try {
            Dialog<InputParameters> dialog = createInputDialog();
            return dialog.showAndWait();
        } catch (IOException e) {
            showError("Не вдалося відкрити діалог: " + e.getMessage());
            return Optional.empty();
        }
    }

    private Dialog<InputParameters> createInputDialog() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("InputDialog.fxml"));
        javafx.scene.Parent content = loader.load();
        InputDialogController controller = loader.getController();

        Dialog<InputParameters> dialog = new Dialog<>();
        dialog.setTitle("Введення параметрів");
        dialog.setHeaderText("Введіть параметри для генерації вектору");
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> handleDialogResult(buttonType, controller));
        return dialog;
    }

    private InputParameters handleDialogResult(ButtonType buttonType, InputDialogController controller) {
        if (buttonType == ButtonType.OK) {
            try {
                return controller.buildResult();
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
                return null;
            }
        }
        return null;
    }

    private Process startObject2(String n, String min, String max) throws IOException {
        Path object2JarPath = getObject2JarPath();
        if (!validateJarExists(object2JarPath, "object2.jar")) {
            return null;
        }

        double[] position = calculateObject2Position();
        List<String> command = prepCommands(object2JarPath, n, min, max,
            String.valueOf(position[0]), String.valueOf(position[1]));

        return launchProcess(command, "Object2");
    }

    private Process startObject3() throws IOException {
        Path object3JarPath = getObject3JarPath();
        if (!validateJarExists(object3JarPath, "object3.jar")) {
            return null;
        }

        double[] position = calculateObject3Position();
        List<String> command = prepCommands(object3JarPath,
            String.valueOf(position[0]), String.valueOf(position[1]));

        return launchProcess(command, "Object3");
    }

    private Path getObject2JarPath() {
        String currentDir = System.getProperty("user.dir");
        return Paths.get(currentDir, "target", "object2.jar");
    }

    private Path getObject3JarPath() {
        String currentDir = System.getProperty("user.dir");
        return Paths.get(currentDir, "target", "object3.jar");
    }

    private boolean validateJarExists(Path jarPath, String jarName) {
        if (!Files.exists(jarPath)) {
            logArea.appendText("Помилка: " + jarName + " не знайдено!\n");
            return false;
        }
        return true;
    }

    private double[] calculateObject2Position() {
        double xPos = primaryStage.getX() + primaryStage.getWidth() + 20;
        double yPos = primaryStage.getY();
        return new double[]{xPos, yPos};
    }

    private double[] calculateObject3Position() {
        double xPos = primaryStage.getX();
        double yPos = primaryStage.getY() + primaryStage.getHeight() + 20;
        return new double[]{xPos, yPos};
    }

    private Process launchProcess(List<String> command, String processName) throws IOException {
        String currentDir = System.getProperty("user.dir");
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.directory(new File(currentDir));
        pb.redirectErrorStream(true);
        logArea.appendText("Запуск " + processName + " з JAR (спрощений)...\n");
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
        Thread readerThread = createOutputReaderThread(process, processName);
        readerThread.setDaemon(true);
        readerThread.start();
    }

    private Thread createOutputReaderThread(Process process, String processName) {
        return new Thread(() -> readProcessOutput(process, processName));
    }

    private void readProcessOutput(Process process, String processName) {
        try (BufferedReader reader = new BufferedReader(
            new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            processOutputLines(reader, processName);
        } catch (IOException e) {
            logOutputReadError(processName, e);
        }
    }

    private void processOutputLines(BufferedReader reader, String processName) throws IOException {
        String line;
        while ((line = reader.readLine()) != null) {
            final String logLine = line;
            Platform.runLater(() -> logArea.appendText("[" + processName + "] " + logLine + "\n"));
        }
    }

    private void logOutputReadError(String processName, IOException e) {
        Platform.runLater(() ->
            logArea.appendText("[" + processName + "] Помилка читання виводу: " + e.getMessage() + "\n"));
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