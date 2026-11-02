package assistencia.model;

public enum TipoEquipamento{
    NOTEBOOK("Notebook"),
    DESKTOP("Computador Desktop"),
    SMARTPHONE("Smartphone / Tablet"),
    IMPRESSORA("Impressora"),
    OUTRO("Outros");

    private final String tipo;

    TipoEquipamento(String tipo){
        this.tipo = tipo;
    }

    public String getTipo(){
        return tipo;
    }
}