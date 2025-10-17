package client;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class ClientApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader fxml = new FXMLLoader(ClientApp.class.getResource("client.fxml"));
        Scene scene = new Scene(fxml.load(), 880, 620);
        stage.setTitle("FourInLine — JavaFX Client");
        stage.setScene(scene);
        stage.show();
    }
    public static void main(String[] args) { launch(args); }

    public static class ClientController {

        @FXML
        private TextField apiBaseField, roomField, playerField;
        @FXML private Button createBtn, joinBtn, clearBtn;
        @FXML private Label statusLabel, turnLabel, youLabel, stateLabel;
        @FXML private HBox columnsBox;
        @FXML private GridPane boardGrid;

        private ApiService api;
        private BoardView boardView;

        private ScheduledExecutorService poller;
        private ScheduledFuture<?> pollTask;

        @FXML public void initialize() {
            // ברירות מחדל
            apiBaseField.setText("http://localhost:8080/FourInLine");
            roomField.setText("ROOM1");
            playerField.setText("P-" + UUID.randomUUID().toString().substring(0,6));

            api = new ApiService(apiBaseField.getText().trim());
            boardView = new BoardView(boardGrid);

            buildColumns();

            createBtn.setOnAction(e -> {
                setStatus("creating…");
                api.setBase(apiBaseField.getText().trim());
                api.create(roomField.getText().trim(), playerField.getText().trim())
                        .thenAccept(this::setStatus)
                        .thenRun(this::pullStateSafe);
            });

            joinBtn.setOnAction(e -> {
                setStatus("joining…");
                api.setBase(apiBaseField.getText().trim());
                api.join(roomField.getText().trim(), playerField.getText().trim())
                        .thenAccept(this::setStatus)
                        .thenRun(this::pullStateSafe);
            });

            clearBtn.setOnAction(e -> {
                stopPolling();
                setStatus("cleared");
                boardView.render(new char[6][7]); // ריק
                turnLabel.setText("-"); youLabel.setText("-"); stateLabel.setText("-");
            });

            startPolling(1200);
            pullStateSafe();
        }

        private void buildColumns() {
            columnsBox.getChildren().clear();
            for (int c=0;c<7;c++){
                Button b = new Button("↓ "+c);
                final int col=c;
                b.setOnAction(e -> {
                    setStatus("move "+col+"…");
                    api.setBase(apiBaseField.getText().trim());
                    api.move(roomField.getText().trim(), playerField.getText().trim(), col)
                            .thenAccept(this::setStatus)
                            .thenRun(this::pullStateSafe);
                });
                b.setMinWidth(48);
                columnsBox.getChildren().add(b);
            }
        }

        private void startPolling(long ms){
            if (poller == null)
                poller = Executors.newSingleThreadScheduledExecutor(r -> { Thread t=new Thread(r,"poll"); t.setDaemon(true); return t; });
            if (pollTask == null || pollTask.isCancelled())
                pollTask = poller.scheduleAtFixedRate(this::pullStateSafe, 0, ms, TimeUnit.MILLISECONDS);
        }
        private void stopPolling(){ if (pollTask != null) pollTask.cancel(false); pollTask = null; }

        private void pullStateSafe(){ try { pullState(); } catch (Exception ignored) {} }
        private void pullState(){
            api.setBase(apiBaseField.getText().trim());
            api.state(roomField.getText().trim(), playerField.getText().trim())
                    .thenAccept(text -> {
                        ClientState s = ClientState.fromPlainText(text);
                        Platform.runLater(() -> {
                            stateLabel.setText(s.status);
                            turnLabel.setText(String.valueOf(s.turn));
                            youLabel.setText(s.me);
                            boardView.render(s.board);
                            if (!"-".equals(s.winner)) setStatus("WINNER="+s.winner);
                        });
                    });
        }

        private void setStatus(String msg){ Platform.runLater(() -> statusLabel.setText(msg.trim())); }
    }
}
