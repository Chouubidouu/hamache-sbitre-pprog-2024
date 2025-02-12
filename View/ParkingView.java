package View;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.geom.AffineTransform;
import Model.Vehicule;
import Controller.ParkingController;

public class ParkingView extends JFrame {
    
    private JPanel panel;
    private Vehicule vehicule;
    private Rectangle parking1;
    private Rectangle parking2;
    private Rectangle parking3;
    private Rectangle parkingEpi1;
    private Rectangle parkingEpi2;

    private ParkingController controller;

    public ParkingView() {
       initialisationFrame();
       initialisationComponent();
       this.controller = new ParkingController(this, vehicule);
       add(panel);
       setVisible(true);
    }

    private void initialisationFrame() {
        setTitle("Simulateur Parking");
        setSize(600,600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void initialisationComponent() {
        panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;

                // Dessiner les places de parking en créneau
                g2d.setColor(Color.LIGHT_GRAY);
                g2d.fillRect(parking1.x, parking1.y, parking1.width, parking1.height);
                g2d.fillRect(parking2.x, parking2.y, parking2.width, parking2.height);
                g2d.fillRect(parking3.x, parking3.y, parking3.width, parking3.height);

                // Dessiner les places en épi
                g2d.setColor(Color.LIGHT_GRAY);
                g2d.fillRect(parkingEpi1.x, parkingEpi1.y, parkingEpi1.width, parkingEpi1.height);
                g2d.fillRect(parkingEpi2.x, parkingEpi2.y, parkingEpi2.width, parkingEpi2.height);

                // Dessiner le véhicule
                g2d.setColor(Color.BLACK);
                AffineTransform oldTransform = g2d.getTransform();

                // Positionner et tourner le véhicule
                g2d.translate(vehicule.getX(), vehicule.getY());
                g2d.rotate(Math.toRadians(vehicule.getAngle()));
                g2d.fillRect(-15, -25, 50, 30); // Carrosserie

                // Roues arrière (fixes)
                g2d.setColor(Color.DARK_GRAY);
                g2d.fillRect(-15, -25, 10, 5);
                g2d.fillRect(-15, 0, 10, 5);                

                // Roue avant gauche
                AffineTransform roueGauche = g2d.getTransform();
                g2d.translate(25, -25);
                g2d.rotate(Math.toRadians(vehicule.getAngleRouesAvant()), 5, 2.5);
                g2d.fillRect(0, 0, 10, 5);
                g2d.setTransform(roueGauche);

                // Roue avant droite
                AffineTransform roueDroite = g2d.getTransform();
                g2d.translate(25, 0);
                g2d.rotate(Math.toRadians(vehicule.getAngleRouesAvant()), 5, 2.5);
                g2d.fillRect(0, 0, 10, 5);
                g2d.setTransform(roueDroite);

                // Restaurer la transformation d'origine
                g2d.setTransform(oldTransform);
            }
        };

        vehicule = new Vehicule(170, 250, -90);
        parking1 = new Rectangle(100, 200, 35, 60);
        parking2 = new Rectangle(100, 270, 35, 60);
        parking3 = new Rectangle(100, 340, 35, 60);
        parkingEpi1 = new Rectangle(300, 200, 60, 35);
        parkingEpi2 = new Rectangle(300, 270, 60, 35);
    }
    
    public void deplacements(KeyAdapter adapter) {
        super.addKeyListener(adapter);
    }
}