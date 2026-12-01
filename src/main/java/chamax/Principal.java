package chamax;

public class Principal {
    public static void main(String[] args) {
        TelaChamados tela = new TelaChamados();
        tela.setVisible(true);
        tela.carregar();   // busca os chamados depois que a janela aparece
    }
}
