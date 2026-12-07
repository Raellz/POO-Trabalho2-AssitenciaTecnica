package assistencia.model;

public abstract class Cliente{
    //Atributos
    private  final int id;
    private  final String nome;
    private String email;
    private String telefone;

    //Construtor
    public Cliente( int id, String nome, String email, String telefone) {
        if(id <= 0){
            throw new IllegalArgumentException("ID inválido!");
        }
        if(nome == null || nome.isBlank()){
            throw new IllegalArgumentException("Nome inválido!");
        }
        if(email == null || email.isBlank() || !email.contains("@")){
            throw new IllegalArgumentException("Email invalido");
        }
        if(telefone == null || telefone.isBlank()){
            throw new IllegalArgumentException("Telefone invalido");
        }
        this.email = email;
        this.id = id;
        this.nome = nome;
        this.telefone = telefone;
    }

    //Gets dos Atributos
    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefone() {
        return telefone;
    }

    //Sets dos Atributos não final 
    public void setEmail(String email) {
        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new IllegalArgumentException("Email invalido");
        }
        this.email = email;
    }

    public void setTelefone(String telefone) {
        if (telefone == null || telefone.isBlank()) {
            throw new IllegalArgumentException("Telefone invalido");
        }
        this.telefone = telefone;
    }

    //Para as Subclasses
    public abstract String getTipo();
    public abstract double getDescontoPercentual();

    public double calcularDesconto(double valor) {
        if (valor < 0 || Double.isNaN(valor) || Double.isInfinite(valor)) {
            throw new IllegalArgumentException("Valor para cálculo do desconto inválido!");
        }
        return valor * getDescontoPercentual() / 100.0;
    }

    @Override
    public String toString() {
        return "ID: " + id + 
            " | Nome: " + nome + 
            " | Tipo: " + getTipo() + 
            " | Email: " + email + 
            " | Telefone: " + telefone + 
            " | Desconto: " + getDescontoPercentual() + "%";
    }

}