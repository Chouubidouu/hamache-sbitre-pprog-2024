package Model;

public class Vehicule{

    private double x;
    private double y;
    private double angle;
    private double angleRouesAvant;

    // Constructeur
    public Vehicule(double x, double y, double angle){
        this.x = x;
        this.y = y;
        this.angle = angle;
        this.angleRouesAvant = 0;
        
    }

    // Getters

    public double getX(){
        return this.x;
    }
 
    public double getY(){
        return this.y;
    }

    public double getAngle(){
        return this.angle;
    }

    public double getAngleRouesAvant(){
        return this.angleRouesAvant;
    }

    // Setters

    public void setX(double x){
        this.x = x;
    }

    public void setY(double y){
        this.y = y;
    }

    public void setAngle(double a){
        this.angle = a;
    }

    public void setAngleRouesAvant(double a){
        this.angleRouesAvant = a;
    }

    // Deplacements

    public void avancer(double distance){
        double radianR = Math.toRadians(this.angleRouesAvant);
        double radian = Math.toRadians(this.angle); // Convertir l'angle qui est en degré en radiant
        if(radianR != 0){
            double L = 50; // 50 pixels
            double R = L / Math.tan(radianR); // Rayon de braquage
            double dtheta = distance / R; // Calcul de la variation d'angle
            // Calcul du centre de rotation
            double cx = x - R * Math.sin(radian);
            double cy = y + R * Math.cos(radian);
            // Mise à jour de l'orientation (conversion en degrés)
            double newTheta = radian + dtheta;
            this.angle = (Math.toDegrees(newTheta)) % 360;
            // Mise à jour de la position en suivant l'arc de cercle
            this.x = cx + R * Math.sin(newTheta);
            this.y = cy - R * Math.cos(newTheta);

        }else{
            this.x += distance * Math.cos(radian);
            this.y += distance * Math.sin(radian);
        }
        
    }

    public void reculer(double distance){
       avancer(-distance);
    }

    public void tourner(double angle){
        this.angle = (angle  + this.angle)%360;
    }
}