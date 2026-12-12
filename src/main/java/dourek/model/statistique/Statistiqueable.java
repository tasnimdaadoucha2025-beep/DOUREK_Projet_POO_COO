package dourek.model.statistique;
import java.util.Map;

public interface Statistiqueable {//Contrat pour toute classe capable de fournir des indicateurs statistiques
    Map<String, Double> genererIndicateurs();//Genere les indicateurs statistiques sous forme de dictionnaire.
// on a utilitsé le type  Map parce que chaque indicateur a un nom et une valeur chiffree et qu'une Map permet à chaque classe d'avoir ca
}