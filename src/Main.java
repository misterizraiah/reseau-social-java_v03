import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import ui.FenetrePrincipale;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Look and feel par défaut conservé
        }
        SwingUtilities.invokeLater(() -> {
            FenetrePrincipale f = new FenetrePrincipale();
            f.setVisible(true);
            f.seConnecter();
        });
    }
}
