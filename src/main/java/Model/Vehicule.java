package Model;

import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;


public class Vehicule {

    private double x;
    private double y;
    private double angle;
    private double angleRouesAvant;
    private double currentSpeed;
    private final int largeur = 50;
    private final int hauteur = 30;

    // Constructeur
    public Vehicule(double x, double y, double angle) {
        this.x = x;
        this.y = y;
        this.angle = angle;
        this.angleRouesAvant = 0;
        this.currentSpeed = 0;
    }

    // Getters
    public double getX(){ return this.x; }
    public double getY(){ return this.y; }
    public int getLongueur(){ return this.largeur; }
    public int getLargeur(){ return this.hauteur; }
    public double getAngle(){ return this.angle; }
    public double getAngleRouesAvant(){ return this.angleRouesAvant; }
    public double getCurrentSpeed(){ return this.currentSpeed; }

    // Setters
    public void setX(double x){ this.x = x; }
    public void setY(double y){ this.y = y; }
    public void setAngle(double a){ this.angle = a; }
    public void setAngleRouesAvant(double a){ this.angleRouesAvant = a; }
    public void setCurrentSpeed(double s){ this.currentSpeed = s; }

    public void setPosition(double x, double y){
        this.x = x;
        this.y = y;
    }

    /**
     * Calcule la zone englobante du véhicule après
     * avoir appliqué une rotation par rapport au centre
     * @return la zone englobante du véhicule
     */
    public Rectangle2D getBoxVoiture() {
        // Création d'un rectangle standard autour de (x, y) pour pouvoir avoir la position au milieu
        Rectangle2D box = new Rectangle2D.Double(x - largeur / 2.0, y - hauteur / 2.0, largeur, hauteur);

        AffineTransform transform = new AffineTransform();
        transform.rotate(Math.toRadians(angle), x, y);
        return transform.createTransformedShape(box).getBounds2D();
    }

    /**
     * Vérifie si le véhicule touche un obstacle
     * @param obstacles Liste des obstacles
     * @return true si le véhicule touche les obstacles sinon false
     */
    public boolean detecCollision(Rectangle[] obstacles) {
        // Récupérer la zone englobante de la voiture
        Rectangle2D boxVoiture = getBoxVoiture();

        // Ajuster les dimensions de la voiture pour inclure une marge de sécurité
        Rectangle2D adjustedBoxVoiture = new Rectangle2D.Double(
            boxVoiture.getX() + 2, // Réduction de 2 pixels sur les bords gauche
            boxVoiture.getY() + 2, // Réduction de 2 pixels sur les bords haut
            boxVoiture.getWidth() - 4, // Réduction de 4 pixels sur la largeur totale
            boxVoiture.getHeight() - 4 // Réduction de 4 pixels sur la hauteur totale
        );

        // Vérifier les collisions avec les obstacles
        for (Rectangle obs : obstacles) {
            // Ajuster les dimensions de l'obstacle pour inclure une marge de sécurité
            Rectangle2D adjustedObstacle = new Rectangle2D.Double(
                obs.getX() + 2, // Réduction de 2 pixels sur les bords gauche
                obs.getY() + 2, // Réduction de 2 pixels sur les bords haut
                obs.getWidth() - 4, // Réduction de 4 pixels sur la largeur totale
                obs.getHeight() - 4 // Réduction de 4 pixels sur la hauteur totale
            );

            // Vérifier si la voiture intersecte l'obstacle ajusté
            if (adjustedBoxVoiture.intersects(adjustedObstacle)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Vérifie si un obstacle est visible par le véhicule
     * @param obstacle Rectangle représentant l'obstacle
     * @return true si l'obstacle est visible sinon false
     */
    public boolean estVisible(Rectangle obstacle) {
        double dx = obstacle.getCenterX() - this.x;
        double dy = obstacle.getCenterY() - this.y;
        double angleObstacle = Math.toDegrees(Math.atan2(dy, dx));
    
        double angleMin = this.angle -15;
        double angleMax = this.angle +15;
    
        return angleObstacle >= angleMin && angleObstacle <= angleMax;
    }

    // Déplacements

    /**
     * Avancer le véhicule
     * @param distance Distance à parcourir
     * @param obstacles Liste des obstacles
     */
    public void avancer(double distance, Rectangle[] obstacles) {
        
        double ancienX = this.x;
        double ancienY = this.y;

        this.currentSpeed = Math.abs(distance);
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

    /**
     * Reculer le véhicule
     * @param distance Distance à parcourir
     * @param obstacles Liste des obstacles
     */
    public void reculer(double distance, Rectangle[] obstacles) {
        avancer(-distance, obstacles);
    }

    /**
     * Tourner le véhicule
     * @param angle Angle de rotation du véhicule
     */
    public void tournerMan(double angle) {
        this.angle = (angle + this.angle) % 360;
    }

    public void tourner(double angle) {
        this.angle = angle % 360;
    }


    /**
     * Tourner les roues avant
     * @param deltaAngle Angle de rotation des roues
     */
    public void tournerRouesAvant(double deltaAngle) {
        this.angleRouesAvant = Math.max(-30, Math.min(30, this.angleRouesAvant + deltaAngle));
    } 

    /**
     * Remettre les roues avant droites (angle = 0)
     */
    public void redresserRoues() {
        this.angleRouesAvant = 0;
    }
}