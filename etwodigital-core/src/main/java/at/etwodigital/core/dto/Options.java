package at.etwodigital.core.dto;

public class Options {
    public enum CustomerStatus { Interessent, Aktiv, Inaktiv, Archiviert }
    public enum Stage { Neu, Kontaktiert, Erstgespräch, Angebot, Verhandlung, Gewonnen, Verloren }
    public enum Cycle {
        Einmalig(0), Monatlich(1), Quartalsweise(3), Halbjährlich(6), Jährlich(12);
        public final int months;
        Cycle(int months) { this.months = months; }
    }
    public enum Mode { Gleichmäßig, Prozentual, Direkt }
}
