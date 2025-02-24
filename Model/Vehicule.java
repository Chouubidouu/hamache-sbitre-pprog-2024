package Model;

import java.awt.Rectangle;
import java.awt.geom.Rectangle2D;
import java.awt.geom.AffineTransform;


public class Vehicule {

    private double x;
    private double y;
    private double angle;
    private double angleRouesAvant;
    private final int largeur = 50;
    private final int hauteur = 30;

    // Constructeur
    public Vehicule(double x, double y, double angle) {
        this.x = x;
        this.y = y;
        this.angle = angle;
        this.angleRouesAvant = 0;
    }

    // Getters
    public double getX() { return this.x; }
    public double getY() { return this.y; }
    public double getAngle() { return this.angle; }
    public double getAngleRouesAvant() { return this.angleRouesAvant; }

    // Setters
    public void setX(double x) { this.x = x; }
    public void setY(double y) { this.y = y; }
    public void setAngle(double a) { this.angle = a; }
    public void setAngleRouesAvant(double a) { this.angleRouesAvant = a; }

    public Rectangle2D getBoxVoiture() {
        // Création d'un rectangle standard autour de (x, y) pour pouvoir avoir la position au milieu
        Rectangle2D box = new Rectangle2D.Double(x - largeur / 2.0, y - hauteur / 2.0, largeur, hauteur);

        AffineTransform transform = new AffineTransform();
        transform.rotate(Math.toRadians(angle), x, y);
        return transform.createTransformedShape(box).getBounds2D();
    }

    public boolean detecCollision(Rectangle[] obstacles){
        Rectangle2D boxVoiture = getBoxVoiture();
        for(Rectangle obs : obstacles){
            if (boxVoiture.intersects(obs)){
                return true; // renvoie true si le vehicule touche les obstacles
            }
        }
        return false;
    }

    public boolean estVisible(Rectangle obstacle) {
        double dx = obstacle.getCenterX() - this.x;
        double dy = obstacle.getCenterY() - this.y;
        double angleObstacle = Math.toDegrees(Math.atan2(dy, dx));
    
        double angleMin = this.angle -15;
        double angleMax = this.angle +15;
    
        return angleObstacle >= angleMin && angleObstacle <= angleMax;
    }

    // Déplacements
    public void avancer(double distance, Rectangle[] obstacles) {

        double ancienX = this.x;
        double ancienY = this.y;

        double radianR = Math.toRadians(this.angleRouesAvant);
        double radian = Math.toRadians(this.angle); // Convertir l'angle en radians

        if (radianR != 0) {
            double L = 50; // Distance entre les roues avant et arrière
            double R = L / Math.tan(radianR); // Rayon de braquage
            double dtheta = distance / R; // Variation d'angle

            // Calcul du centre de rotation
            double cx = x - R * Math.sin(radian);
            double cy = y + R * Math.cos(radian);

            // Mise à jour de l'orientation
            double newTheta = radian + dtheta;
            this.angle = (Math.toDegrees(newTheta)) % 360;


            // Mise à jour de la position
            this.x = cx + R * Math.sin(newTheta);
            this.y = cy - R * Math.cos(newTheta);
        } else {
            // Déplacement en ligne droite
            this.x += distance * Math.cos(radian);
            this.y += distance * Math.sin(radian);
        }

        if(detecCollision(obstacles)){
            this.x = ancienX;
            this.y = ancienY;
        }
    }

    public void reculer(double distance, Rectangle[] obstacles) {
        avancer(-distance, obstacles);
    }

    public void tourner(double angle) {
        this.angle = (angle + this.angle) % 360;
    }

    // Nouvelle méthode : faire tourner les roues avant sans bouger la voiture
    public void tournerRouesAvant(double deltaAngle) {
        this.angleRouesAvant = Math.max(-30, Math.min(30, this.angleRouesAvant + deltaAngle));
    }

    // Remise à zéro des roues avant
    public void redresserRoues() {
        this.angleRouesAvant = 0;
    }
}