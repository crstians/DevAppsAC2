package com.example.cristianac2;

public class Filme {
    private int id;
    private String titulo;
    private String diretor;
    private int anoLancamento;
    private String genero;
    private int nota;
    private boolean vistoNoCinema;

    public Filme() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDiretor() {
        return diretor;
    }

    public void setDiretor(String diretor) {
        this.diretor = diretor;
    }

    public int getAnoLancamento() {
        return anoLancamento;
    }

    public void setAnoLancamento(int anoLancamento) {
        this.anoLancamento = anoLancamento;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public int getNota() {
        return nota;
    }

    public void setNota(int nota) {
        this.nota = nota;
    }

    public boolean isVistoNoCinema() {
        return vistoNoCinema;
    }

    public void setVistoNoCinema(boolean vistoNoCinema) {
        this.vistoNoCinema = vistoNoCinema;
    }

    @Override
    public String toString() {
        return getTitulo() + " (" + getAnoLancamento() + ") - " + getNota() + "*";
    }
}