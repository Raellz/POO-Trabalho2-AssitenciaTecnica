package assistencia.model;

public enum Especialidade {
    NOTEBOOK("Notebook"),
    DESKTOP("Computador Desktop"),
    SMARTPHONE("Smartphone / Tablet"),
    IMPRESSORA("Impressora"),
    OUTRO("Outros");

    private final String descricao;

    Especialidade(String descricao){
        this.descricao = descricao;
    }

    public String getDescricao(){
        return descricao;
    }
}
