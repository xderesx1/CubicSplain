package com.cgvsu.spline;

public class CubicSpline {
    private final double[] t;
    private final double[] a;
    private final double[] b;
    private final double[] c;
    private final double[] d;

    public CubicSpline(double[] knots, double[] values) {
        if (knots.length != values.length) {
            throw new IllegalArgumentException("knots and values must have the same length");
        }

        if (knots.length < 2) {
            throw new IllegalArgumentException("A cubic spline requires at least two knots");
        }
        this.t = knots.clone();
        this.a = new double[knots.length - 1];
        this.b = new double[knots.length - 1];
        this.c = new double[knots.length - 1];
        this.d = new double[knots.length - 1];

        double[] h = new double[knots.length - 1];
        double[] m = new double[knots.length - 1];

        for (int i = 0; i < knots.length - 1; i++) {
            this.a[i] = values[i];
            if (knots[i] < knots[i + 1]) {
                h[i] = knots[i + 1] - knots[i];
                m[i] = (values[i + 1] - values[i]) / h[i];
            } else {
                throw new IllegalArgumentException("knots must be strictly increasing");
            }
        }

        if (knots.length == 2) {
            b[0] = m[0];
            return;
        }
    }
}
