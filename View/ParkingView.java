package View;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.geom.AffineTransform;

import Model.Vehicule;
import Controller.ParkingController;

public class ParkingView extends JFrame{
    
    private JPanel panel;
    private Vehicule vehicule;
    private Rectangle parking;
    private Rectangle parking2;
    private Rectangle parking3;
    
    private ParkingController controller;

    public ParkingView(){
       intilisationFrame();
       initialisationComponent();
       this.controller = new ParkingController(this, vehicule);
       add(panel);
       setVisible(true);
    }

    private void intilisationFrame(){
        setTitle("Simulateur Parking");
        setSize(600,600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // fermer et finir le programme
        setLocationRelativeTo(null);
    }

    private void initialisationComponent(){
        panel = new JPanel(){
            @Override
            protected void paintComponent(Graphics g){
                super.paintComponents(g);
                Graphics2D g2d = (Graphics2D) g;

                // stationnement en creneau
                g2d.setColor(Color.LIGHT_GRAY);
                g2d.fillRect(parking.x, parking.y, parking.width, parking.height);
                g2d.fillRect(parking2.x, parking2.y, parking2.width, parking2.height);
                g2d.fillRect(parking3.x, parking3.y, parking3.width, parking3.height);
                
                // Vehicule
                g2d.setColor(Color.BLACK);
                //g.fillRect((int) vehicule.getX(), (int) vehicule.getY(), 30, 50);

                AffineTransform oldTransform = g2d.getTransform();
                // Rotation du vehicule
                g2d.translate(vehicule.getX(), vehicule.getY());
                g2d.rotate(Math.toRadians(vehicule.getAngle()));
                g2d.fillRect(-15, -25, 50, 30);
                g2d.setColor(Color.DARK_GRAY);
                g2d.fillRect(-15, -25, 10, 5);
                g2d.fillRect(-15, 0, 10, 5);                
                
                // Dessiner les roues avant (qui tournent)
                AffineTransform roueTransform = g2d.getTransform();
                g2d.rotate(Math.toRadians(vehicule.getAngleRouesAvant()),5, 5);
                g2d.fillRect(25, -25, 10, 5);
                g2d.setTransform(roueTransform);

                g2d.rotate(Math.toRadians(vehicule.getAngleRouesAvant()),5, 5);
                g2d.fillRect(25, 0, 10, 5);  
                g2d.setTransform(roueTransform);
              
            }
        };
        vehicule = new Vehicule(170, 250, -90);
        parking = new Rectangle(100,200,35,60);
        parking2 = new Rectangle(100, 270, 35, 60);
        parking3 = new Rectangle(100, 340, 35, 60);
    }
    
    public void deplacements(KeyAdapter adapter) {
        super.addKeyListener(adapter);
    }
    
}
