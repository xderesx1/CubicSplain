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
    private int selectedPointIndex = -1;


    @FXML
    private void initialize() {
        canvas.setOnMousePressed(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                selectedPointIndex = findPointIndex(event.getX(), event.getY());
            }
        });

        canvas.setOnMouseDragged(event -> {
            if  (selectedPointIndex < 0 || !event.isPrimaryButtonDown()) {
                return;
            }

            Point2D movedPoint = new Point2D(event.getX(), event.getY());
            points.set(selectedPointIndex, movedPoint);
            redraw();
        });

        canvas.setOnMouseReleased(event -> {
            if (event.getButton() != MouseButton.PRIMARY) {
                return;
            }

            boolean startedOnEmptySpace = selectedPointIndex == -1;
            selectedPointIndex = -1;

            if (startedOnEmptySpace && event.isStillSincePress()) {
                points.add(new Point2D(event.getX(), event.getY()));
                redraw();
            }
        });
    }

    private void redraw(){
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        boolean canDrawCurve = false;

        if (points.size() >= 2) {
            Point2D first = points.getFirst();

            for (int i = 1; i < points.size(); i++) {
                if (!first.equals(points.get(i))) {
                    canDrawCurve = true;
                    break;
                }
            }
        }

        if (canDrawCurve) {
            CubicSpline2D spline = new CubicSpline2D(points);
            double[] knots = spline.getKnots();
            double targetStep = 2.0;
            Point2D startPoint = spline.pointAt(knots[0]);

            for (int i = 0; i < knots.length - 1; i++) {
                double left = knots[i];
                double right = knots[i + 1];
                double length = right - left;
                int segmentCount = Math.max(1, (int) Math.ceil(length / targetStep));

                for (int j = 1; j <= segmentCount; j++) {
                    double parameter = (j == segmentCount) ? right : left + length * j / segmentCount;

                    Point2D currentPoint = spline.pointAt(parameter);
                    graphics.strokeLine(
                            startPoint.getX(), startPoint.getY(),
                            currentPoint.getX(), currentPoint.getY()
                    );
                    startPoint = currentPoint;
                }
            }
        }

        for (Point2D point : points) {
            graphics.fillOval(point.getX() - 3, point.getY() - 3, 6, 6);
        }
    }

    private int findPointIndex(double x, double y) {
        int nearIndex = -1;
        double nearestDistance = 6.0;

        for  (int i = 0; i < points.size(); i++) {
            double distance = points.get(i).distance(x, y);

            if (distance <= nearestDistance) {
                nearestDistance = distance;
                nearIndex = i;
            }
        }

        return nearIndex;
    }
}