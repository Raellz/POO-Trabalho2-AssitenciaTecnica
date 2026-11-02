package assistencia.model;

public class Tecnico {
    //Atributos
    private  final int id;
    private  final String nome;
    private Especialidade especialidade;
    private boolean ativo;

    //Construtor
    public Tecnico(int id, String nome, Especialidade especialidade) {
        if(id <= 0){
            throw new IllegalArgumentException("ID inválido!");
        }
        if(nome == null || nome.isBlank()){
            throw new IllegalArgumentException("Nome inválido!");
        }
        if(especialidade == null){
            throw new IllegalArgumentException("Especialidade invalida");
        }

        this.id = id;
        this.nome = nome;
        this.especialidade = especialidade;
        this.ativo = ativo;
    }

    //Metodos
    public void ativar(){
        this.ativo = true;
    }

    public void desativar(){
        this.ativo = false;
    }

    //Gets
    public boolean isAtivo(){ //Para Boolean, é melhor usarmos is... ao invés de get..., melhora a leitura 
        return ativo;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public Especialidade getEspecialidade() {
        return especialidade;
    }

    //Sets
    public void setEspecialidade(Especialidade especialidade) {
        if(especialidade == null){
            throw new IllegalArgumentException("Especialidade invalida");
        }
        this.especialidade = especialidade;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    @Override
    public String toString() {
        return "Técnico [ID=" + id + 
               ", Nome=" + nome + 
               ", Especialidade=" + especialidade.getDescricao() + 
               ", Ativo=" + (ativo ? "Sim" : "Não") + "]";
    }
    
}
