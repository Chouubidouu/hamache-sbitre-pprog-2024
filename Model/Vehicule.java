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
        double radiant = Math.toRadians(this.angle); // Convertir l'angle qui est en degré en radiant
        this.x += distance * Math.cos(radiant);
        this.y += distance * Math.sin(radiant);
    }

    public void reculer(double distance){
        double radiant = Math.toRadians(this.angle);
        this.x -= distance * Math.cos(radiant);
        this.y -= distance * Math.sin(radiant);
    }

    public void tourner(double angle){
        this.angle = (angle  + this.angle)%360;
    }
}