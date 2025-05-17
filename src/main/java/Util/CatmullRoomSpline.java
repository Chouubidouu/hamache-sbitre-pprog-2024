package Util;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

public class CatmullRoomSpline {

    /**
     * Interpolation centripète de Catmull-Rom (α=0.5) entre tous les points.
     * @param pts liste de points de contrôle
     * @param samples nombre de points générés par segment
     */
    public static List<Point2D.Double> interpolationCentripetal(
        List<Point2D.Double> pts, int samples) {

        List<Point2D.Double> result = new ArrayList<>();
        if (pts.size() < 2) return new ArrayList<>(pts);

        result.add(pts.get(0));

        double alpha = 0.5;
        for (int i = 0; i < pts.size() - 1; i++) {
            Point2D.Double p0 = i > 0 ? pts.get(i - 1) : pts.get(i);
            Point2D.Double p1 = pts.get(i);
            Point2D.Double p2 = pts.get(i + 1);
            Point2D.Double p3 = i + 2 < pts.size() ? pts.get(i + 2) : pts.get(i + 1);

            double t0 = 0;
            double t1 = t0 + Math.pow(p0.distance(p1), alpha);
            double t2 = t1 + Math.pow(p1.distance(p2), alpha);
            double t3 = t2 + Math.pow(p2.distance(p3), alpha);

            for (int j = 0; j < samples; j++) {
                double t = t1 + (t2 - t1) * j / samples;

                Point2D.Double A1 = interpolate(p0, p1, t0, t1, t);
                Point2D.Double A2 = interpolate(p1, p2, t1, t2, t);
                Point2D.Double A3 = interpolate(p2, p3, t2, t3, t);

                Point2D.Double B1 = interpolate(A1, A2, t0, t2, t);
                Point2D.Double B2 = interpolate(A2, A3, t1, t3, t);

                Point2D.Double C = interpolate(B1, B2, t1, t2, t);
                result.add(C);
            }
        }

        result.add(pts.get(pts.size() - 1)); 
        return result;
    }

    private static Point2D.Double interpolate(
    Point2D.Double P, Point2D.Double Q,
    double tP, double tQ, double t) {

        if (Math.abs(tQ - tP) < 1e-6) {
            // Cas limite : P et Q sont au même "temps", on retourne P
            return new Point2D.Double(P.x, P.y);
        }

        double f = (t - tP) / (tQ - tP);
        return new Point2D.Double(
            P.x + f * (Q.x - P.x),
            P.y + f * (Q.y - P.y)
        );
    }
}
