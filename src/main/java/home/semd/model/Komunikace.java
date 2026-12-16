package home.semd.model;

import java.util.Objects;

public record Komunikace(String cislo, TridaKomunikace trida) {
    public Komunikace {
        cislo = Mesto.text(cislo, "Zadejte cislo komunikace.");
        Objects.requireNonNull(trida, "Vyberte tridu komunikace.");
    }
}
