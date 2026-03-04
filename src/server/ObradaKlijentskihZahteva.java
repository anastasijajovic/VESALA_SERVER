/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package server;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutput;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.Slovo;
import transfer.KlijentskiZahtev;
import transfer.ServerskiOdgovor;

/**
 *
 * @author Korisnik
 */
public class ObradaKlijentskihZahteva extends Thread{
    private Socket s;
    private String korIme;
    private ObjectOutputStream oos;
    private ObjectInputStream ois;
   

    public ObradaKlijentskihZahteva(Socket s) {
        this.s = s;
        try {
            oos = new ObjectOutputStream(s.getOutputStream());
            oos.flush();
            ois = new ObjectInputStream(s.getInputStream());
            
        } catch (IOException ex) {
            Logger.getLogger(ObradaKlijentskihZahteva.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    @Override
    public void run() {
        while(!s.isClosed()) {
            KlijentskiZahtev kz = primiZahtev();
            if(kz == null) break;
            
            ServerskiOdgovor so = new ServerskiOdgovor();
            
            switch(kz.getOperacije()) {
                case operacije.Operacije.POGADJAJ:
                    Slovo slovo = controller.Controller.getInstance().pogadjanje((Slovo) kz.getParametar());
                    so.setOdgovor(slovo);
                    break;
                default:
                    System.out.println("GRESKA");
                    break;
            }
            posaljiOdgovor(so);
        }
        
        try {
            s.close();
        } catch (IOException ex) {
            Logger.getLogger(ObradaKlijentskihZahteva.class.getName()).log(Level.SEVERE, null, ex);
        }
            
    }
    
    private KlijentskiZahtev primiZahtev() {
        try {
            return (KlijentskiZahtev) ois.readObject();
        } catch (IOException ex) {
            Logger.getLogger(ObradaKlijentskihZahteva.class.getName()).log(Level.SEVERE, null, ex);
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(ObradaKlijentskihZahteva.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }

    private void posaljiOdgovor(ServerskiOdgovor so) {
        try {
            oos.writeObject(so);
            oos.flush();
        } catch (IOException ex) {
            Logger.getLogger(ObradaKlijentskihZahteva.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public void obavestiKlijenta(int operacija) {
       ServerskiOdgovor so = new ServerskiOdgovor();
       so.setOperacija(operacija);
       
       
       posaljiOdgovor(so);
    }

    
    
    
}
