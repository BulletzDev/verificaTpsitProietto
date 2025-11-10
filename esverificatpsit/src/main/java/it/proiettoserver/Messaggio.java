package it.proiettoserver;

public class Messaggio {
    private static int staticID=0;
    private int id;
    private String autore;
    private String testo;

    public Messaggio(String autore, String testo) {
        id = staticID++;
        this.autore = autore;
        this.testo = testo;
    }

    public int getId() {
        return id;
    }

    public String getAutore() {
        return autore;
    }

    public void setAutore(String autore) {
        this.autore = autore;
    }

    public String getTesto() {
        return testo;
    }

    public void setTesto(String testo) {
        this.testo = testo;
    }

}