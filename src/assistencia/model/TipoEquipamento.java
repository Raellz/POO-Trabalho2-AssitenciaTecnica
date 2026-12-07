package assistencia.model;

public enum TipoEquipamento{
    NOTEBOOK("Notebook"),
    DESKTOP("Computador Desktop"),
    SMARTPHONE("Smartphone / Tablet"),
    IMPRESSORA("Impressora"),
    OUTRO("Outros");

    private final String descricao;

    TipoEquipamento(String descricao){
        this.descricao = descricao;
    }

    public String getDescricao(){
        return descricao;
    }
}