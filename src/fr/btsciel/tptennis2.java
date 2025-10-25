package fr.btsciel;

import java.util.Scanner;

public class tptennis2 {
    public static void main(String[] args) {

        Scanner clavier = new Scanner(System.in);

        System.out.println("""
                ------------------------------------------------
                 PROGRAMME : CALCUL DU CLASSEMENT AU TENNIS – V2
                ------------------------------------------------
                Cette version ajoute :
                - les défaites et le bonus de victoires supplémentaires
                - la re-saisie tant que l'entrée n'est pas valide

                Points par victoire :
                  +150 (2 échelons au-dessus ou +)
                  +100 (1 au-dessus)
                  +50  (égal)
                  +30  (1 en dessous)
                  +20  (2 en dessous)
                  +15  (3 en dessous)
                  +0   (4 en dessous ou +)

                Bonus = V - E - 2I - 5G
                (E = défaites à échelon égal, I = défaites à -1, G = défaites à -2)

                Victoires comptabilisées :
                  NC, 40, 30/5, 30/4 : 5
                  30/3, 30/2, 30/1, 30, 15/5, 15/4 : 6
                ------------------------------------------------
                """);

        // 1) Saisie du rang du joueur (re-saisie jusqu'à valide)
        String rangJoueur;
        while (true) {
            System.out.print("Entre TON classement (NC, 40, 30/5, 30/4, 30/3, 30/2, 30/1, 30, 15/5, 15/4) : ");
            rangJoueur = clavier.nextLine().trim();
            if (estRangValide(rangJoueur)) break;
            System.out.println("Classement inconnu. Réessaie.");
        }

        int capitalDepart = capitalPour(rangJoueur);
        int maxVictoiresComptables = maxVictoiresPour(rangJoueur);
        int placeJoueur = placeRang(rangJoueur);

        System.out.println();
        System.out.println("Départ : " + rangJoueur
                + "  |  Capital : " + capitalDepart + " pts  |  Victoires max comptées : " + maxVictoiresComptables);

        // 2) Saisie du nombre de victoires et défaites (>= 0)
        int nbVictoires = lireEntierPositif(clavier, "Combien de victoires ? ");
        int nbDefaites  = lireEntierPositif(clavier, "Combien de défaites ? ");

        // 3) Saisie des défaites et comptage E / I / G
        int defaitesEgal = 0;
        int defaitesMoins1 = 0;
        int defaitesMoins2 = 0;

        for (int d = 1; d <= nbDefaites; d++) {
            String rangAdvPerdu;
            int placeAdvPerdu;

            while (true) {
                System.out.print("Classement de l'adversaire PERDU n°" + d + " : ");
                rangAdvPerdu = clavier.nextLine().trim();
                if (!estRangValide(rangAdvPerdu)) {
                    System.out.println("Classement inconnu. Réessaie (NC, 40, 30/5, 30/4, 30/3, 30/2, 30/1, 30, 15/5, 15/4).");
                    continue;
                }
                placeAdvPerdu = placeRang(rangAdvPerdu);
                break;
            }

            int ecart = placeAdvPerdu - placeJoueur;
            if (ecart == 0)  defaitesEgal++;
            if (ecart == -1) defaitesMoins1++;
            if (ecart == -2) defaitesMoins2++;
        }

        // 4) Bonus de victoires supplémentaires
        int bonus = nbVictoires - defaitesEgal - 2 * defaitesMoins1 - 5 * defaitesMoins2;
        int victoiresBonus;
        if (bonus < 0)        victoiresBonus = 0;
        else if (bonus <= 4)  victoiresBonus = 1;
        else if (bonus <= 9)  victoiresBonus = 2;
        else if (bonus <= 14) victoiresBonus = 3;
        else if (bonus <= 19) victoiresBonus = 4;
        else if (bonus <= 24) victoiresBonus = 5;
        else                  victoiresBonus = 6;

        int victoiresACompter = nbVictoires + victoiresBonus;
        if (victoiresACompter > maxVictoiresComptables) victoiresACompter = maxVictoiresComptables;

        System.out.println("Bonus de victoires : +" + victoiresBonus
                + "  |  Victoires comptées : " + victoiresACompter + "/" + maxVictoiresComptables);

        // 5) Saisie des victoires et calcul des points
        int totalPoints = capitalDepart;

        for (int v = 1; v <= victoiresACompter; v++) {
            String rangAdvGagne;
            int placeAdvGagne;

            while (true) {
                System.out.print("Classement de l'adversaire GAGNÉ n°" + v + " : ");
                rangAdvGagne = clavier.nextLine().trim();
                if (!estRangValide(rangAdvGagne)) {
                    System.out.println("Classement inconnu. Réessaie (NC, 40, 30/5, 30/4, 30/3, 30/2, 30/1, 30, 15/5, 15/4).");
                    continue;
                }
                placeAdvGagne = placeRang(rangAdvGagne);
                break;
            }

            int ecart = placeAdvGagne - placeJoueur;
            int pointsVictoire;
            if (ecart >= 2)       pointsVictoire = 150;
            else if (ecart == 1)  pointsVictoire = 100;
            else if (ecart == 0)  pointsVictoire = 50;
            else if (ecart == -1) pointsVictoire = 30;
            else if (ecart == -2) pointsVictoire = 20;
            else if (ecart == -3) pointsVictoire = 15;
            else                  pointsVictoire = 0;

            totalPoints += pointsVictoire;
            System.out.println("Victoire : +" + pointsVictoire + " pts  (total : " + totalPoints + ")");
        }

        // 6) Décision finale : monte / reste / descend
        int seuilMontee = seuilMonteePour(rangJoueur);
        int seuilDescente = seuilDescentePour(rangJoueur);
        int placeFinale = placeJoueur;

        if (totalPoints >= seuilMontee) {
            placeFinale = placeJoueur + 1;
            if (placeFinale > 9) placeFinale = 9;
        } else if (seuilDescente != -1 && totalPoints < seuilDescente) {
            placeFinale = placeJoueur - 1;
            if (placeFinale < 0) placeFinale = 0;
        }

        String rangFinal = nomRang(placeFinale);

        System.out.println();
        System.out.println("---------------------------------------------");
        System.out.println("FIN DE SAISON — Total : " + totalPoints + " pts");
        if (placeFinale > placeJoueur) {
            System.out.println("Résultat : tu montes de " + rangJoueur + " à " + rangFinal);
        } else if (placeFinale < placeJoueur) {
            System.out.println("Résultat : tu descends de " + rangJoueur + " à " + rangFinal);
        } else {
            System.out.println("Résultat : tu restes " + rangJoueur);
        }
        System.out.println("---------------------------------------------");
    }

    private static boolean estRangValide(String r) {
        return r.equals("NC") || r.equals("40") || r.equals("30/5") || r.equals("30/4")
                || r.equals("30/3") || r.equals("30/2") || r.equals("30/1") || r.equals("30")
                || r.equals("15/5") || r.equals("15/4");
    }

    private static int placeRang(String r) {
        switch (r) {
            case "NC":   return 0;
            case "40":   return 1;
            case "30/5": return 2;
            case "30/4": return 3;
            case "30/3": return 4;
            case "30/2": return 5;
            case "30/1": return 6;
            case "30":   return 7;
            case "15/5": return 8;
            case "15/4": return 9;
        }
        return -1;
    }

    private static String nomRang(int place) {
        switch (place) {
            case 0: return "NC";
            case 1: return "40";
            case 2: return "30/5";
            case 3: return "30/4";
            case 4: return "30/3";
            case 5: return "30/2";
            case 6: return "30/1";
            case 7: return "30";
            case 8: return "15/5";
            case 9: return "15/4";
        }
        return "NC";
    }

    private static int capitalPour(String r) {
        switch (r) {
            case "NC":   return 0;
            case "40":   return 2;
            case "30/5": return 5;
            case "30/4": return 10;
            case "30/3": return 20;
            case "30/2": return 30;
            case "30/1": return 50;
            case "30":   return 80;
            case "15/5": return 120;
            case "15/4": return 160;
        }
        return 0;
    }

    private static int maxVictoiresPour(String r) {
        switch (r) {
            case "NC":
            case "40":
            case "30/5":
            case "30/4": return 5;
            default:     return 6;
        }
    }

    private static int seuilMonteePour(String r) {
        switch (r) {
            case "NC":   return 50;
            case "40":   return 80;
            case "30/5": return 150;
            case "30/4": return 260;
            case "30/3": return 340;
            case "30/2": return 410;
            case "30/1": return 480;
            case "30":   return 510;
            case "15/5": return 580;
            case "15/4": return 660;
        }
        return Integer.MAX_VALUE;
    }

    private static int seuilDescentePour(String r) {
        switch (r) {
            case "NC":   return -1;
            case "40":   return 30;
            case "30/5": return 50;
            case "30/4": return 90;
            case "30/3": return 145;
            case "30/2": return 205;
            case "30/1": return 245;
            case "30":   return 290;
            case "15/5": return 325;
            case "15/4": return 395;
        }
        return -1;
    }

    private static int lireEntierPositif(Scanner clavier, String question) {
        while (true) {
            System.out.print(question);
            if (clavier.hasNextInt()) {
                int valeur = clavier.nextInt();
                clavier.nextLine();
                if (valeur >= 0) return valeur;
                System.out.println("Mets un nombre >= 0.");
            } else {
                System.out.println("Entre un nombre (ex : 3).");
                clavier.nextLine();
            }
        }
    }
}
//