package Util;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Fournit des méthodes pour effectuer une interpolation centripète de Catmull-Rom.
 * Cette classe permet de générer un chemin lissé à partir d'une liste de points de contrôle,
 * en utilisant l'algorithme d'interpolation centripète (avec α = 0.5). Le résultat est une liste
 * de points interpolés, qui peut être utilisée pour lisser des trajectoires dans une simulation graphique.
 *
 */
public class CatmullRoomSpline {

     /**
     * Effectue une interpolation centripète de Catmull-Rom sur une liste de points de contrôle.
     * Pour chaque segment formé par deux points consécutifs, cette méthode génère un nombre spécifié
     * de points interpolés. Les points de contrôle sont considérés dans leur ordre, et les extrémités
     * du chemin sont préservées.
     *
     * @param pts     la liste des points de contrôle (obligatoirement de taille ≥ 2)
     * @param samples le nombre de points interpolés générés pour chaque segment
     * @return une liste de {@code Point2D.Double} représentant le chemin lissé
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

    /**
     * Effectue une interpolation linéaire entre deux points pour un paramètre donné.
     * Cette méthode calcule un point intermédiaire entre {@code P} et {@code Q} en fonction
     * de la relation temporelle donnée par {@code tP} et {@code tQ} ainsi que la valeur {@code t}.
     *
     * @param P   le premier point
     * @param Q   le second point
     * @param tP  la valeur temporelle associée à {@code P}
     * @param tQ  la valeur temporelle associée à {@code Q}
     * @param t   la valeur temporelle à laquelle interpoler
     * @return un {@code Point2D.Double} représentant le point interpolé
     */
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
