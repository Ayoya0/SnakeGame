package com.example.snake;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class HelloApplication extends Application {

    static int speed = 5;
    static int foodcolor = 0;
    static int width = 20;
    static int height = 20;
    static int foodX = 0;
    static int foodY = 0;
    static int cornersize = 25;
    static List<Corner> snake = new ArrayList<>();
    static Dir direction = Dir.left;
    static boolean gameOver = false;
    static Random rand = new Random();

    public enum Dir {
        left, right, up, down
    }

    public static class Corner {
        int x;
        int y;

        public Corner(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    @Override
    public void start(Stage stage) {

        snake.add(new Corner(width / 2, height / 2));
        snake.add(new Corner(width / 2, height / 2));
        snake.add(new Corner(width / 2, height / 2));

        newFood();

        VBox root = new VBox();
        Canvas canvas = new Canvas(width * cornersize, height * cornersize);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        root.getChildren().add(canvas);

        new AnimationTimer() {
            long lastTick = 0;

            public void handle(long now) {
                if (lastTick == 0) {
                    lastTick = now;
                    tick(gc);
                    return;
                }

                if (now - lastTick > 1000000000 / speed) {
                    lastTick = now;
                    tick(gc);
                }
            }
        }.start();

        Scene scene = new Scene(root, width * cornersize, height * cornersize);


        scene.addEventFilter(KeyEvent.KEY_PRESSED, key -> {

            if (!gameOver) {
                if (key.getCode() == KeyCode.UP) direction = Dir.up;
                if (key.getCode() == KeyCode.DOWN) direction = Dir.down;
                if (key.getCode() == KeyCode.LEFT) direction = Dir.left;
                if (key.getCode() == KeyCode.RIGHT) direction = Dir.right;
            }

            if (gameOver && key.getCode() == KeyCode.ENTER) {
                resetGame();
            }
        });

        stage.setTitle("SNAKE GAME");
        stage.setScene(scene);
        stage.show();
    }

    public static void resetGame() {
        gameOver = false;
        speed = 5;

        snake.clear();
        snake.add(new Corner(width / 2, height / 2));
        snake.add(new Corner(width / 2, height / 2));
        snake.add(new Corner(width / 2, height / 2));

        direction = Dir.left;

        newFood();
    }

    public static void tick(GraphicsContext gc) {

        if (gameOver) {
            gc.setFill(Color.DEEPPINK);
            gc.setFont(new Font("", 50));
            gc.fillText("GAME OVER", 100, 250);

            gc.setFill(Color.WHITE);
            gc.setFont(new Font("", 25));
            gc.fillText("Press ENTER to restart", 110, 290);

            return;
        }


        for (int i = snake.size() - 1; i >= 1; i--) {
            snake.get(i).x = snake.get(i - 1).x;
            snake.get(i).y = snake.get(i - 1).y;
        }

        switch (direction) {
            case up:
                snake.get(0).y--;
                if (snake.get(0).y < 0) gameOver = true;
                break;
            case down:
                snake.get(0).y++;
                if (snake.get(0).y >= height) gameOver = true;
                break;
            case left:
                snake.get(0).x--;
                if (snake.get(0).x < 0) gameOver = true;
                break;
            case right:
                snake.get(0).x++;
                if (snake.get(0).x >= width) gameOver = true;
                break;
        }


        if (foodX == snake.get(0).x && foodY == snake.get(0).y) {

            //if (foodcolor == 4) {
            //gameOver = true;
            //return;
            //}

            if (foodcolor == 5) {
                if (snake.size() > 2) {
                    snake.remove(snake.size() - 1);
                } else {
                    gameOver = true;
                }
                newFood();
                return;
            }


            snake.add(new Corner(-1, -1));
            newFood();
        }



        for (int i = 1; i < snake.size(); i++) {
            if (snake.get(0).x == snake.get(i).x &&
                    snake.get(0).y == snake.get(i).y) {
                gameOver = true;
            }
        }


        gc.setFill(Color.PLUM);
        gc.fillRect(0, 0, width * cornersize, height * cornersize);

        gc.setFill(Color.WHITE);
        gc.setFont(new Font("Times New Roman", 30));
        gc.fillText("Score: " + (speed - 5), 10, 30);
        gc.setFill(Color.WHITE);
        gc.setFont(new Font("Times New Roman", 20));
        gc.fillText("Im just a girl <3" , 370, 20);

        Color c = switch (foodcolor) {
            case 0 -> Color.LAVENDER;
            case 1 -> Color.LIGHTYELLOW;
            case 2 -> Color.IVORY;
            case 3 -> Color.LAVENDERBLUSH;
            case 4 -> Color.VIOLET;
            case 5 -> Color.DARKOLIVEGREEN;
            default -> Color.LIGHTCYAN;
        };

        gc.setFill(c);
        gc.fillOval(foodX * cornersize, foodY * cornersize, cornersize, cornersize);

        for (Corner corner : snake) {
            gc.setFill(Color.LAVENDERBLUSH);
            gc.fillRect(corner.x * cornersize, corner.y * cornersize, cornersize - 1, cornersize - 1);

            gc.setFill(Color.PINK);
            gc.fillRect(corner.x * cornersize + 1, corner.y * cornersize + 1, cornersize - 3, cornersize - 3);
        }
    }

    public static void newFood() {
        foodX = rand.nextInt(width);
        foodY = rand.nextInt(height);

        for (Corner c : snake) {
            if (c.x == foodX && c.y == foodY) {
                newFood();
                return;
            }
        }

        foodcolor = rand.nextInt(7);
        speed++;
    }
}
