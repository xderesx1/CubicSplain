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

        prepareIntervals(values, h, m);

        if (knots.length == 2) {
            b[0] = m[0];
            return;
        }

        double[] nodeC = solveNodeCoefficients(h, m);
        fillSegmentCoefficients(h, m, nodeC);
    }

    private void prepareIntervals(double[] values, double[] h, double[] m) {
        for (int i = 0; i < h.length; i++) {
            this.a[i] = values[i];
            if (t[i] < t[i + 1]) {
                h[i] = t[i + 1] - t[i];
                m[i] = (values[i + 1] - values[i]) / h[i];
            } else {
                throw new IllegalArgumentException("knots must be strictly increasing");
            }
        }
    }

    private static double[] solveNodeCoefficients(double[] h, double[] m) {
        double[] nodeC = new double[h.length + 1];

        int equationCount = h.length - 1;
        double[] lower = new double[equationCount];
        double[] diagonal = new double[equationCount];
        double[] upper = new double[equationCount];
        double[] rhs = new double[equationCount];

        for (int row = 0; row < equationCount; row++) {
            int i = row + 1;

            diagonal[row] = 2 * (h[i - 1] + h[i]);
            rhs[row] = 3 * (m[i] - m[i - 1]);

            if (row > 0) {
                lower[row] = h[i - 1];
            }

            if (row < equationCount - 1) {
                upper[row] = h[i];
            }
        }

        double[] v = new double[equationCount];
        double[] u = new double[equationCount];
        v[0] = -upper[0] / diagonal[0];
        u[0] = rhs[0] / diagonal[0];

        for (int row = 1; row < equationCount; row++) {
            double denominator = diagonal[row] + lower[row] * v[row - 1];

            v[row] = -upper[row] / denominator;
            u[row] = (rhs[row] - lower[row] * u[row - 1]) / denominator;
        }

        for (int row = equationCount - 1; row >= 0; row--) {
            nodeC[row + 1] = u[row] + v[row] * nodeC[row + 2];
        }

        return nodeC;
    }

    private void fillSegmentCoefficients(double[] h, double[] m, double[] nodeC) {
        for (int i = 0; i < h.length; i++) {
            c[i] = nodeC[i];
            b[i] = m[i] - (h[i] * (2 * nodeC[i] + nodeC[i + 1])) / 3;
            d[i] = (nodeC[i + 1] - nodeC[i]) / (3 * h[i]);
        }
    }

    public double valueAt(double parameter) {
        double firstKnot = t[0];
        double lastKnot = t[t.length - 1];

        if (Double.isNaN(parameter) || firstKnot > parameter ||  lastKnot < parameter) {
            throw new IllegalArgumentException("Parameter " + parameter + " must be in ["
                    + firstKnot + ", " + lastKnot + "]");
        }

        int segmentIndex = t.length - 2;
        for (int i = 0; i < t.length - 1; i++) {
            if (t[i] <= parameter && parameter < t[i + 1]) {
                segmentIndex = i;
                break;
            }
        }

        int i = segmentIndex;
        double u = parameter - t[i];
        return a[i] + u * (b[i] + u * (c[i] + u * d[i]));
    }
}
