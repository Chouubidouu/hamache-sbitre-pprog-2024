package Util;

import java.awt.geom.Point2D;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class CatmullRoomSplineTest {

    @Test
    void testInterpolationPreservesEndpoints() {
        List<Point2D.Double> points = Arrays.asList(
            new Point2D.Double(0, 0),
            new Point2D.Double(10, 0),
            new Point2D.Double(20, 10)
        );

        List<Point2D.Double> result = CatmullRoomSpline.interpolationCentripetal(points, 5);

        assertNotNull(result);
        assertFalse(result.isEmpty(), "Le résultat ne doit pas être vide");

        // Le premier et le dernier point doivent être identiques à ceux fournis
        assertEquals(points.get(0).x, result.get(0).x, 1e-6);
        assertEquals(points.get(0).y, result.get(0).y, 1e-6);

        Point2D.Double last = result.get(result.size() - 1);
        Point2D.Double expectedLast = points.get(points.size() - 1);
        assertEquals(expectedLast.x, last.x, 1e-6);
        assertEquals(expectedLast.y, last.y, 1e-6);
    }

    @Test
    void testInterpolationWithTwoPoints() {
        List<Point2D.Double> points = Arrays.asList(
            new Point2D.Double(0, 0),
            new Point2D.Double(10, 0)
        );

        List<Point2D.Double> result = CatmullRoomSpline.interpolationCentripetal(points, 3);
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(points.get(0), result.get(0));
        assertEquals(points.get(1), result.get(result.size() - 1));
    }

    @Test
    void testInterpolationEmptyList() {
        List<Point2D.Double> result = CatmullRoomSpline.interpolationCentripetal(Collections.emptyList(), 5);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testInterpolationWithSinglePoint() {
        Point2D.Double pt = new Point2D.Double(5, 5);
        List<Point2D.Double> result = CatmullRoomSpline.interpolationCentripetal(List.of(pt), 5);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(pt, result.get(0));
    }

    @Test
    void testInterpolationOutputSize() {
        List<Point2D.Double> points = Arrays.asList(
            new Point2D.Double(0, 0),
            new Point2D.Double(10, 10),
            new Point2D.Double(20, 0),
            new Point2D.Double(30, 10)
        );

        int samples = 4;
        List<Point2D.Double> result = CatmullRoomSpline.interpolationCentripetal(points, samples);

        int expectedSegments = points.size() - 1;
        int expectedSize = 1 + expectedSegments * samples; // 1 pour le premier point ajouté + samples par segment

        assertEquals(expectedSize + 1, result.size(), // +1 pour le point final ajouté
            "Le nombre de points interpolés est incorrect");
    }

    @Test
    void testInterpolatedPointsStayInRange() {
        List<Point2D.Double> points = Arrays.asList(
            new Point2D.Double(0, 0),
            new Point2D.Double(10, 20),
            new Point2D.Double(20, 0)
        );

        List<Point2D.Double> result = CatmullRoomSpline.interpolationCentripetal(points, 10);

        for (Point2D.Double p : result) {
            assertTrue(p.x >= -1 && p.x <= 21, "x hors des bornes : " + p.x);
            assertTrue(p.y >= -1 && p.y <= 21, "y hors des bornes : " + p.y);
        }
    }
}