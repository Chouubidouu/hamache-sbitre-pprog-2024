package Util;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

public class CatmullRoomSpline {
    
    //Interpole entre des points de controle en utilisant la formule de Catmull Room
    public static List<Point2D.Double> interpolation(List<Point2D.Double> points, int nbPoints){
        List<Point2D.Double> result = new ArrayList<>();
        // Pour chaque segment entre deux points
        for(int i = 0; i < points.size() - 1; i++){
            // Definir p0, p1, p1, p3 (Les points de controle)
            Point2D.Double p0;
            if (i == 0){
                p0 = points.get(i);
            }else{ 
                p0 = points.get(i - 1);
            } 
            Point2D.Double p1 = points.get(i);
            Point2D.Double p2 = points.get(i + 1);
            Point2D.Double p3;
            if (i == points.size() - 2){
                p3 = points.get(i+1);
            }else{ 
                p3 = points.get(i+2);
            }
            // interpole entre p1 et p2
            for(int j = 0; j < nbPoints; j++){
                double t = (double) j / nbPoints;
                double t2 = t * t;
                double t3 = t2 * t;
                double x = 0.5 * ((2 * p1.x) + (-p0.x + p2.x) * t + (2 * p0.x - 5 * p1.x + 4 * p2.x - p3.x) * t2 + (-p0.x + 3 * p1.x - 3 * p2.x + p3.x) * t3);
                double y = 0.5 * ((2 * p1.y) + (-p0.y + p2.y) * t + (2 * p0.y - 5 * p1.y + 4 * p2.y - p3.y) * t2 + (-p0.y + 3 * p1.y - 3 * p2.y + p3.y) * t3);
                result.add(new Point2D.Double(x, y));
            }
        }
        // Ajouter le dernier point 
        result.add(points.get(points.size() - 1));
        return result;
    }
}
