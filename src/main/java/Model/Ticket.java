package Model;

import java.time.LocalDateTime;

    public abstract class Ticket {
        private String numero;
        private LocalDateTime heureArrivee;

        public Ticket(String numero) {
            this.numero = numero;
            this.heureArrivee = LocalDateTime.now();
        }

        public String getNumero() {
            return numero;
        }

        public LocalDateTime getHeureArrivee() {
            return heureArrivee;
        }

        public abstract double calculerPriorite();
    }

