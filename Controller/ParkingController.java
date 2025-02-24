package Controller;

import Model.Vehicule;
import View.ParkingView;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.Timer;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ParkingController {
    private ParkingView view;
    private Vehicule vehicule;
    private boolean[] keysPressed = new boolean[256]; // Stocke l'état des touches
    private Timer temps;

    public ParkingController(ParkingView view, Vehicule vehicule) {
        this.view = view;
        this.vehicule = vehicule;
        Listener();
        startTimer();
    }

    private void Listener() {
        view.deplacements(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                keysPressed[e.getKeyCode()] = true;
            }
            @Override
            public void keyReleased(KeyEvent e) {
                keysPressed[e.getKeyCode()] = false;

                if (e.getKeyCode() == KeyEvent.VK_LEFT || e.getKeyCode() == KeyEvent.VK_RIGHT) {
                    vehicule.redresserRoues(); // Remettre les roues droites
                }
            }
        });
    }

    private void majMouv(){
        boolean mouvement = false;

        if(keysPressed[KeyEvent.VK_UP]) {
            vehicule.avancer(5,view.getObstacles());
            mouvement = true;
        }
        if(keysPressed[KeyEvent.VK_DOWN]) {
            vehicule.reculer(5,view.getObstacles());
            mouvement = true;
        }
        if((keysPressed[KeyEvent.VK_LEFT] && keysPressed[KeyEvent.VK_UP]) || ( keysPressed[KeyEvent.VK_LEFT] && keysPressed[KeyEvent.VK_DOWN])) {
            vehicule.tournerRouesAvant(-5);
            mouvement = true;
        }
        if((keysPressed[KeyEvent.VK_RIGHT] && keysPressed[KeyEvent.VK_UP]) || ( keysPressed[KeyEvent.VK_RIGHT] && keysPressed[KeyEvent.VK_DOWN])) {
            vehicule.tournerRouesAvant(5);
            mouvement = true;
        }
        if(mouvement) {
            view.repaint();
        }
    }

    private void startTimer() {
        temps = new Timer(20, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                majMouv();
            }
        });
        temps.start();
    }
}