package banca;
import java.io.Serializable;

public class Tranzactie implements Serializable {
    public String nrCont, pin, tip;
    public double suma;

    private static final long serialVersionUID = 1L;

    public Tranzactie(String nrCont, String pin, double suma, String tip) {
        this.nrCont = nrCont; this.pin = pin; this.suma = suma; this.tip = tip;
    }
}