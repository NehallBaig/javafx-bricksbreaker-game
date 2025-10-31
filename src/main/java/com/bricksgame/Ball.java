package com.bricksgame;

import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class Ball {
    private final Circle shape;
    private double dx;
    private double dy;
    private final double speed;
    private boolean active = false;

    public Ball(double x, double y, double speed) {
        this.shape = new Circle(x, y, 6, Color.LAVENDER);
        this.speed = speed;
    }

    public void setDirection(double angleDegrees) {
        double rad = Math.toRadians(angleDegrees);
        dx = Math.cos(rad) * speed;
        dy = -Math.sin(rad) * speed; // negative because JavaFX y grows downward
    }

    public void move() {
        shape.setCenterX(shape.getCenterX() + dx);
        shape.setCenterY(shape.getCenterY() + dy);
    }

    public void bounceHorizontal() {
        dx = -dx;
    }

    public void bounceVertical() {
        dy = -dy;
    }

    public void resetPosition(double x, double y) {
        shape.setCenterX(x);
        shape.setCenterY(y);
        dx = 0;
        dy = 0;
        active = false;
    }

    public Circle getShape() {
        return shape;
    }

    public double getX() {
        return shape.getCenterX();
    }

    public double getY() {
        return shape.getCenterY();
    }

    public void setX(double x) {
        shape.setCenterX(x);
    }

    public void setY(double y) {
        shape.setCenterY(y);
    }

    public double getRadius() {
        return shape.getRadius();
    }

    public void setActive(boolean a) {
        this.active = a;
    }

    public boolean isActive() {
        return active;
    }
}
