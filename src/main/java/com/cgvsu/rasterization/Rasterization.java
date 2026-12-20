package com.cgvsu.rasterization;


public class Rasterization {

    public static void drawRectangle(
            final PixelDrawer pd,
            final int x, final int y,
            final int width, final int height,
            final int color)
    {
        for (int row = y; row < y + height; ++row)
            for (int col = x; col < x + width; ++col)
                pd.putPixel(col, row, color);
    }

    public static void drawLineDDA(
            PixelDrawer pd,
            int x1, int y1,
            int x2, int y2,
            int color)
    {
        if (Math.abs(x2 - x1) > Math.abs(y2 - y1)) {
            if (x1 > x2){
                int temp = x1;
                x1 = x2;
                x2 = temp;
                temp = y1;
                y1 = y2;
                y2 = temp;
            }

            int dx = x2 - x1;
            int dy = y2 - y1;

            double stepY = (double) dy / dx;
            double y = y1;

            for (int x = x1; x <= x2; x++) {
                pd.putPixel(x,(int) Math.round(y), color);
                y += stepY;
            }
        } else {
            if (y1 > y2){
                int temp = x1;
                x1 = x2;
                x2 = temp;
                temp = y1;
                y1 = y2;
                y2 = temp;
            }

            int dx = x2 - x1;
            int dy = y2 - y1;

            double stepX = (double) dx / dy;
            double x = x1;

            for (int y = y1; y <= y2; y++) {
                pd.putPixel((int) Math.round(x), y, color);
                x += stepX;
            }
        }
    }

    public static void drawLineBresenham(PixelDrawer pd,
                                         int x1, int y1,
                                         int x2, int y2,
                                         int color) {
        boolean isHorizontal = Math.abs(x2 - x1) > Math.abs(y2 - y1);
        int dx = isHorizontal ? (x2 - x1) : (y2 - y1);
        int dy = isHorizontal ? (y2 - y1) : (x2 - x1);
        int stepX = dx >= 0 ? 1 : -1;
        int stepY = dy >= 0 ? 1 : -1;
        dx = Math.abs(dx);
        dy = Math.abs(dy);
        int d = dx - 2 * dy;

        int x = isHorizontal ? x1 : y1;
        int y = isHorizontal ? y1 : x1;

        for (int i = 0; i <= dx; i++) {
            if (isHorizontal) {
                pd.putPixel(x, y, color);
            } else {
                pd.putPixel(y, x, color);
            }
            x += stepX;
            if (d < 0) {
                y += stepY;
                d += 2 * dx;
            }
            d -= 2 * dy;
        }
    }

    public static void drawTriangle(
                PixelDrawer pd,
                int x1, int y1, int c1,
                int x2, int y2, int c2,
                int x3, int y3, int c3
            ){
        int minX = Math.min(x1, Math.min(x2, x3));
        int maxX = Math.max(x1, Math.max(x2, x3));
        int minY = Math.min(y1, Math.min(y2, y3));
        int maxY = Math.max(y1, Math.max(y2, y3));

        for (int y = minY; y <= maxY; y++){
            for (int x = minX; x <= maxX; x++){
                if (isInsideOfTriangle(x, y, x1, y1, x2, y2, x3, y3)){
                    int color = computeColor(x, y, x1, y1, c1, x2, y2, c2, x3, y3, c3);
                    pd.putPixel(x, y, color);
                }
            }
        }
    }

    private static int computeColor(int x, int y,
                                    int x1, int y1, int c1,
                                    int x2, int y2, int c2,
                                    int x3, int y3, int c3) {
        double q = x3 - x1;
        double p = x - x1;
        double r = x2 - x1;
        double denominator = q * (y1 - y2) + r * (y3 - y1);
        if (denominator == 0) {
            return 0;
        }
        double gamma = (r * (y - y1) + p * (y1 - y2)) / denominator;
        double betta = (p * (y3 - y1) - q * (y - y1)) / denominator;
        double alpha = 1 - betta - gamma;

        int a = averageColor(3, c1, c2, c3, alpha, betta, gamma);
        int red = averageColor(2, c1, c2, c3, alpha, betta, gamma);
        int g = averageColor(1, c1, c2, c3, alpha, betta, gamma);
        int b = averageColor(0, c1, c2, c3, alpha, betta, gamma);
        return  (a << 24) | (red << 16) | (g << 8) | b;
    }

    public static int averageColor(int n, int c1, int c2, int c3,
                                   double alpha, double betta, double gamma){
        double a = extract(c1, n) * alpha;
        double b = extract(c2, n) * betta;
        double c = extract(c3, n) * gamma;
        double result = a + b + c;

        return Math.max(0, Math.min(255, (int) Math.round(result)));
    }

    public static int extract(int color, int n){
        return (color >> (n * 8)) & 0xFF;
    }

    private static double EPS = 1e-6;
    private static boolean isInsideOfTriangle(int x, int y, int x1, int y1, int x2, int y2, int x3, int y3) {
        double s = triangleSquare(x1, y1, x2, y2, x3, y3);
        double s1 = triangleSquare(x, y, x2, y2, x3, y3);
        double s2 = triangleSquare(x1, y1, x, y, x3, y3);
        double s3 = triangleSquare(x1, y1, x2, y2, x, y);

        return Math.abs(s1 + s2 + s3 - s) <= EPS;
    }

    private static double triangleSquare(int x1, int y1, int x2, int y2, int x3, int y3) {
        double a = distanceBetween(x1, y1, x2, y2);
        double b = distanceBetween(x1, y1, x3, y3);
        double c = distanceBetween(x3, y3, x2, y2);
        double p = (a + b + c) / 2;

        return Math.sqrt(p * (p - a) * (p - b) * (p - c));
    }

    private static double distanceBetween(int x1, int y1, int x2, int y2) {
//        return Math.sqrt(Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2));
        return Math.hypot(x1 - x2, y1 - y2);
    }

}
