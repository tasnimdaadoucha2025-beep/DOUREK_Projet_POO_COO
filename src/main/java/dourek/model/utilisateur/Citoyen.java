package dourek.model.utilisateur;

import java.util.List;
import java.util.ArrayList;

public class Citoyen extends Utilisateur {

    private int age;
    private boolean estHandicape;



    public Citoyen(int id, String nom, String prenom,
                   String email, String motDePasse,
                   int age, boolean estHandicape) {

        super(id, nom, prenom, email, motDePasse);

        this.age = age;
        this.estHandicape = estHandicape;
    }


    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public boolean isHandicape() {
        return estHandicape;
    }

    public void setEstHandicape(boolean estHandicape) {
        this.estHandicape = estHandicape;
    }




}


