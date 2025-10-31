package com.bricksgame;

import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

public class Brick {
    private final Group node;
    private final Rectangle rect;
    private final Text label;
    private int health;

    public Brick(double x, double y, double w, double h, int health) {
        this.health = health;

        rect = new Rectangle(w, h);
        rect.setX(x);
        rect.setY(y);
        rect.setArcWidth(8);
        rect.setArcHeight(8);
        rect.setFill(Color.DARKRED);
        rect.setStroke(Color.PINK);
//        rect.setFill(Color.web("#ba1f2f", 0.95));
//        rect.setStroke(Color.web("#FFC0CB", 0.25));

        label = new Text(String.valueOf(health));
        label.setFont(Font.font(12));
        label.setFill(Color.WHITE);
        centerLabel();

        node = new Group(rect, label);
    }

    // update label x/y to be centered inside rect
    private void centerLabel() {
        double tx = rect.getX() + rect.getWidth() / 2.0 - label.getLayoutBounds().getWidth() / 2.0;
        double ty = rect.getY() + rect.getHeight() / 2.0 + 4; // vertical centering tweak
        label.setX(tx);
        label.setY(ty);
    }

    public void hit() {
        health--;
        label.setText(String.valueOf(health));
        centerLabel();
        if (health <= 0) {
            node.setVisible(false);
        }
    }

    public void moveDown(double dy) {
        rect.setY(rect.getY() + dy);
        label.setY(label.getY() + dy);
    }

    public double getX() {
        return rect.getX();
    }

    public double getWidth() {
        return rect.getWidth();
    }

    public boolean isVisible() { return node.isVisible(); }

    public Group getNode() { return node; }

    public javafx.geometry.Bounds getBounds() { return rect.getBoundsInParent(); }

    public double getY() { return rect.getY(); }

    public double getHeight() { return rect.getHeight(); }

}
