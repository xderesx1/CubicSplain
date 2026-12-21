package com.cgvsu.rasterizationfxapp;

import com.cgvsu.spline.CubicSpline2D;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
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
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        boolean canDrawCurve = false;

        if (points.size() >= 2) {
            Point2D first = points.get(0);

            for (int i = 1; i < points.size(); i++) {
                if (!first.equals(points.get(i))) {
                    canDrawCurve = true;
                    break;
                }
            }
        }

        if (canDrawCurve) {
            CubicSpline2D spline = new CubicSpline2D(points);
            double startParameter = 0;
            double endParameter = spline.getEndParameter();

            Point2D startPoint = spline.pointAt(startParameter);

            double targetStep = 2.0;
            int segmentCount = Math.max(1, (int) Math.ceil(endParameter / targetStep));

            for (int i = 1; i <= segmentCount; i++) {
                double parameter = (i == segmentCount) ? endParameter : endParameter * i / segmentCount;

                Point2D currentPoint = spline.pointAt(parameter);
                graphics.strokeLine(
                        startPoint.getX(), startPoint.getY(),
                        currentPoint.getX(), currentPoint.getY()
                );
                startPoint = currentPoint;
            }
        }

        for (Point2D point : points) {
            graphics.fillOval(point.getX() - 3, point.getY() - 3, 6, 6);
        }
    }

}