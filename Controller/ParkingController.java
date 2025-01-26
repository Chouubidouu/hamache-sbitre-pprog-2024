package Controller;

import Model.Vehicule;
import View.ParkingView;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class ParkingController {
    private ParkingView view;
    private Vehicule vehicule;

    public ParkingController(ParkingView view, Vehicule vehicule){
        this.view = view;
        this.vehicule = vehicule;
        Listener();
    }

    private void Listener(){
        view.deplacements(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_UP:
                        vehicule.avancer(5);
                        break;
                    case KeyEvent.VK_DOWN:
                        vehicule.reculer(5);
                        break;
                    // case KeyEvent.VK_LEFT:
                    //     vehicule.tourner(-10);
                    //     break;
                    // case KeyEvent.VK_RIGHT:
                    //     vehicule.tourner(10);
                    //     break;
                }
                view.repaint();
            }
        });
    }
    
}
