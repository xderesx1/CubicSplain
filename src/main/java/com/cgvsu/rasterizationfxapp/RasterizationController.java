package com.cgvsu.rasterizationfxapp;

import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.geometry.Point2D;
import javafx.scene.input.MouseButton;

import java.util.ArrayList;
import java.util.List;

public class RasterizationController {

    @FXML
    private Canvas canvas;
    private List<Point2D> points = new ArrayList<Point2D>();


    @FXML
    private void initialize() {
        canvas.setOnMouseClicked(event -> {
            Point2D point = new Point2D(event.getX(), event.getY());
            if (event.getButton() == MouseButton.PRIMARY) {
                points.add(point);
                redraw();
            }
        });
    }

    private void redraw(){
        canvas.getGraphicsContext2D()
                .clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        for (Point2D point : points) {
            canvas.getGraphicsContext2D().fillOval(point.getX() - 3, point.getY() - 3, 6, 6);
        }
    }

}