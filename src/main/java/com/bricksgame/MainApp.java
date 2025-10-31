package com.bricksgame;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class MainApp extends Application {

    private static final double WIDTH = 420;
    private static final double HEIGHT = 800;

    private Pane root;
    private List<Brick> bricks = new ArrayList<>();
    private List<Ball> balls = new ArrayList<>();

    // launcher position
    private final double launcherX = WIDTH / 2.0;
    private final double launcherY = HEIGHT - 60;

    private AnimationTimer animator;
    private boolean shooting = false;
    private int returnedBalls = 0;

    // layout params for bricks
    private final int cols = 8;
    private final double brickW = 40;
    private final double brickH = 40;
    private final double spacing = 6;
    private final double startX = 10;
    private final double startY = 30;

    @Override
    public void start(Stage stage) {
        root = new Pane();
        Scene scene = new Scene(root, WIDTH, HEIGHT, Color.web("#0b0410"));
        stage.setScene(scene);
        stage.setTitle("Brick Game - Separate Classes Demo");

        // create initial bricks (rows x cols)
        createInitialBricks(3, cols, brickW, brickH, spacing);

        // create balls (e.g. 7 balls)
        createBalls(68);

        // launcher marker (visual)
        Circle launcher = new Circle(launcherX, launcherY, 6, Color.WHITE);
        root.getChildren().add(launcher);

        // Mouse click to set direction and start shot (ignore while shooting)
        scene.setOnMouseClicked(e -> {
            if (shooting) return;

            double dx = e.getX() - launcherX;
            double dy = launcherY - e.getY(); // invert y
            double angle = Math.toDegrees(Math.atan2(dy, dx));

            // reset and set direction for every ball
            if (shooting) return;

            returnedBalls = 0;
            shooting = true;
            animator.start();

            launchBallsSequentially(angle);
        });

        // AnimationTimer (game loop)
        animator = new AnimationTimer() {
            private long last = 0;
            @Override
            public void handle(long now) {
                // optional frame limiter - simple throttle
                if (last == 0) last = now;
                if (now - last < 10_000_000) return; // ~100 FPS cap
                last = now;

                updateBalls();
                handleCollisions();
                removeDeadBricks();

                // when all balls returned, end turn
                if (shooting && returnedBalls == balls.size()) {
                    shooting = false;
                    animator.stop();
                    // move everything down and add new top row
                    moveAllBricksDown(brickH + spacing);
                    //createNewTopRow(cols, brickW, brickH, spacing);
                    // reset balls to launcher visually
                    for (Ball b : balls) b.resetPosition(launcherX, launcherY);
                }
            }
        };

        stage.show();
    }

    // --- Brick creation methods ---
    private void createInitialBricks(int rows, int cols, double w, double h, double spacing) {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                double x = startX + col * (w + spacing);
                double y = startY + row * (h + spacing);
                int hp = 30 + (int)(Math.random() * 40); // example hp
                Brick brick = new Brick(x, y, w, h, hp);
                bricks.add(brick);
                root.getChildren().add(brick.getNode());
            }
        }
    }

    // Adds a new row at the top (y = startY)
    private void createNewTopRow(int cols, double w, double h, double spacing) {
        double y = startY;
        for (int col = 0; col < cols; col++) {
            double x = startX + col * (w + spacing);
            int hp = 30 + (int)(Math.random() * 40);
            Brick brick = new Brick(x, y, w, h, hp);
            bricks.add(brick);
            root.getChildren().add(brick.getNode());
        }
    }

    // Move all bricks down by distance (existing bricks keep their relative columns)
    private void moveAllBricksDown(double distance) {
        for (Brick b : bricks) {
            b.moveDown(distance);
            // check game over if any brick passes threshold
            if (b.getY() + b.getHeight() >= launcherY - 20) {
                System.out.println("Game Over: a brick reached the danger zone.");
                gameOver();
                return;
            }
        }
    }

    // --- Balls ---
    private void createBalls(int count) {
        for (int i = 0; i < count; i++) {
            Ball b = new Ball(launcherX, launcherY, 10);
            balls.add(b);
            root.getChildren().add(b.getShape());
        }
    }

    private void updateBalls() {
        for (Ball b : balls) {
            if (!b.isActive()) continue;

            b.move();

            // --- Wall collisions (left/right) ---
            if (b.getX() - b.getRadius() <= 0) {
                b.setX(b.getRadius()); // keep inside boundary
                b.bounceHorizontal();
            } else if (b.getX() + b.getRadius() >= WIDTH) {
                b.setX(WIDTH - b.getRadius());
                b.bounceHorizontal();
            }

            // --- Top wall collision ---
            if (b.getY() - b.getRadius() <= 0) {
                b.setY(b.getRadius());
                b.bounceVertical();
            }

            // --- Bottom return detection ---
            if (b.getY() + b.getRadius() >= HEIGHT - 2) {
                if (b.isActive()) {
                    b.setActive(false);
                    returnedBalls++;
                    b.resetPosition(launcherX, launcherY);
                }
            }
        }
    }


    private void launchBallsSequentially(double angle) {
        new Thread(() -> {
            for (int i = 0; i < balls.size(); i++) {
                Ball b = balls.get(i);
                javafx.application.Platform.runLater(() -> {
                    b.resetPosition(launcherX, launcherY);
                    b.setDirection(angle);
                    b.setActive(true);
                });

                try {
                    Thread.sleep(120); // ⏱ delay between balls (120 ms)
                } catch (InterruptedException ignored) {}
            }
        }).start();
    }

//    private void handleCollisions() {
//        for (Ball b : balls) {
//            if (!b.isActive()) continue;
//
//            for (Brick brick : bricks) {
//                if (!brick.isVisible()) continue;
//
//                if (b.getShape().getBoundsInParent().intersects(brick.getBounds())) {
//                    // very simple collision response: invert vertical velocity
//                    b.bounceVertical();
//
//                    brick.hit();
//
//                    // break to prevent multiple bricks hit by same ball same frame
//                    break;
//                }
//            }
//        }
//    }

    // R&D
    private void handleCollisions() {
        for (Ball b : balls) {
            if (!b.isActive()) continue;

            for (Brick brick : bricks) {
                if (!brick.isVisible()) continue;

                if (b.getShape().getBoundsInParent().intersects(brick.getBounds())) {

                    // Get edges
                    double ballLeft   = b.getX() - b.getRadius();
                    double ballRight  = b.getX() + b.getRadius();
                    double ballTop    = b.getY() - b.getRadius();
                    double ballBottom = b.getY() + b.getRadius();

                    double brickLeft   = brick.getX();
                    double brickRight  = brick.getX() + brick.getWidth();
                    double brickTop    = brick.getY();
                    double brickBottom = brick.getY() + brick.getHeight();

                    // Calculate how deep the overlap is on each side
                    double overlapLeft   = ballRight - brickLeft;
                    double overlapRight  = brickRight - ballLeft;
                    double overlapTop    = ballBottom - brickTop;
                    double overlapBottom = brickBottom - ballTop;

                    // Find the smallest overlap → that's the collision side
                    double minOverlap = Math.min(Math.min(overlapLeft, overlapRight),
                            Math.min(overlapTop, overlapBottom));

                    if (minOverlap == overlapTop) {
                        // Hit from top
                        b.setY(brickTop - b.getRadius());
                        b.bounceVertical();
                    } else if (minOverlap == overlapBottom) {
                        // Hit from bottom
                        b.setY(brickBottom + b.getRadius());
                        b.bounceVertical();
                    } else if (minOverlap == overlapLeft) {
                        // Hit from left
                        b.setX(brickLeft - b.getRadius());
                        b.bounceHorizontal();
                    } else if (minOverlap == overlapRight) {
                        // Hit from right
                        b.setX(brickRight + b.getRadius());
                        b.bounceHorizontal();
                    }

                    // Apply damage once
                    brick.hit();

                    // Prevent multi-hit same frame
                    break;
                }
            }
        }
    }


    private void removeDeadBricks() {
        Iterator<Brick> it = bricks.iterator();
        while (it.hasNext()) {
            Brick br = it.next();
            if (!br.isVisible()) {
                root.getChildren().remove(br.getNode());
                it.remove();
            }
        }
    }

    private void gameOver() {
        shooting = false;     // no further shooting
        animator.stop();      // stop game loop
        System.out.println("Game Over!");

        javafx.application.Platform.runLater(() -> {
            Label over = new Label("GAME OVER");
            over.setTextFill(Color.RED);
            over.setStyle("-fx-font-size: 40px; -fx-font-weight: bold;");
            over.setLayoutX(WIDTH / 2 - 120);
            over.setLayoutY(HEIGHT / 2 - 40);
            root.getChildren().add(over);
        });
    }


    public static void main(String[] args) {
        launch();
    }
}
