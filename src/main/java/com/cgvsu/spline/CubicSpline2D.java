package com.cgvsu.spline;

import javafx.geometry.Point2D;

import java.util.ArrayList;
import java.util.List;

public class CubicSpline2D {
    private CubicSpline splineX;
    private CubicSpline splineY;
    private final double endParameter;
    private final double[] knots;

    public CubicSpline2D(List<Point2D> points) {
        List<Point2D> distinctNeighbours = removeConsecutiveDuplicates(points);
        int count = distinctNeighbours.size();
        if (count < 2) {
            throw new IllegalArgumentException("A spline requires at least two distinct neighboring points");
        }

        this.knots = new double[count];
        double[] xValues = new double[count];
        double[] yValues = new double[count];

        for (int i = 0; i < count; i++) {
            Point2D point = distinctNeighbours.get(i);
            xValues[i] = point.getX();
            yValues[i] = point.getY();

            if (i > 0) {
                Point2D previous = distinctNeighbours.get(i - 1);
                knots[i] = knots[i - 1] + previous.distance(point);
            }
        }

        splineX = new CubicSpline(knots, xValues);
        splineY = new CubicSpline(knots, yValues);
        endParameter = knots[count - 1];
    }

    private static List<Point2D> removeConsecutiveDuplicates(List<Point2D> points) {
        List<Point2D> distinctNeighbours = new ArrayList<>();
        for (Point2D point : points) {
            int count = distinctNeighbours.size();
            if (count == 0 || !point.equals(distinctNeighbours.get(count - 1))) {
                distinctNeighbours.add(point);
            }
        }
        return distinctNeighbours;
    }

    public Point2D pointAt(double parameter) {
        double valueX = splineX.valueAt(parameter);
        double valueY = splineY.valueAt(parameter);
        return new Point2D(valueX, valueY);
    }

    public double getEndParameter() {
        return endParameter;
    }

    public double[] getKnots() {
        return knots.clone();
    }
}
