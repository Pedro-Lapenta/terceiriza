import controller.SessaoController;
import javax.swing.SwingUtilities;
import repository.RepositorioDadosJSON;
import view.TelaLogin;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RepositorioDadosJSON repositorio = new RepositorioDadosJSON();
            SessaoController sessaoController = new SessaoController(repositorio);
            TelaLogin telaLogin = new TelaLogin(sessaoController, true);
            telaLogin.setVisible(true);
        });
    }
}