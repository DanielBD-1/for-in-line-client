package client;

import javafx.scene.layout.GridPane;
import javafx.scene.shape.Circle;

public class BoardView {
    private final GridPane grid;
    public BoardView(GridPane grid){ this.grid = grid; }

    public void render(char[][] board){
        grid.getChildren().clear();
        for (int r=0;r<6;r++){
            for (int c=0;c<7;c++){
                Circle cell = new Circle(18);
                char ch = board[r][c];
                cell.setStrokeWidth(2);
                cell.setStyle(
                        ch=='R' ? "-fx-fill:#ef4444; -fx-stroke:#b91c1c;" :
                                ch=='Y' ? "-fx-fill:#f59e0b; -fx-stroke:#b45309;" :
                                        "-fx-fill:#0b1220; -fx-stroke:#0e1a2d;"
                );
                grid.add(cell,c,r);
            }
        }
    }
}
