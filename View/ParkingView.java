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
    private ParkingController controller;

    public ParkingView(){
       intilisationFrame();
       initialisationComponent();
       this.controller = new ParkingController(this, vehicule);
       add(panel);
       setVisible(true);
    }

    private void intilisationFrame(){
        setTitle("Simulation Parking");
        setSize(400,400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // fermet et finir le programme
        setLocationRelativeTo(null);
    }

    private void initialisationComponent(){
        panel = new JPanel(){
            @Override
            protected void paintComponent(Graphics g){
                super.paintComponents(g);
                Graphics2D g2d = (Graphics2D) g;

                // Parking
                g2d.setColor(Color.LIGHT_GRAY);
                g2d.fillRect(parking.x, parking.y, parking.width, parking.height);

                // Vehicule
                g2d.setColor(Color.BLACK);
                //g.fillRect((int) vehicule.getX(), (int) vehicule.getY(), 30, 50);

                AffineTransform oldTransform = g2d.getTransform();

                // Rotation du vehicule
                g2d.translate(vehicule.getX(), vehicule.getY());
                g2d.rotate(Math.toRadians(vehicule.getAngle()));
                g2d.fillRect(-15, -25, 50, 30);
                g2d.setTransform(oldTransform);
                //g2d.rotate(Math.toRadians(vehicule.getAngle()));
                //g2d.translate((vehicule.getX() + 15), (vehicule.getY() + 25));
            }
        };
        vehicule = new Vehicule(150, 250, -90);
        parking = new Rectangle(100,200,30,60);
    }
    
    public void deplacements(KeyAdapter adapter) {
        super.addKeyListener(adapter);
    }
    
}
