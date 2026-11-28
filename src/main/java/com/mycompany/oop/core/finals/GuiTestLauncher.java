package com.mycompany.oop.core.finals;

import com.mycompany.oop.core.finals.dao.UserDAO;
import com.mycompany.oop.core.finals.model.User;
import com.mycompany.oop.core.finals.model.UserRole;
import com.mycompany.oop.core.finals.security.UserSession;
import com.mycompany.oop.core.finals.view.MerchInventoryPanel;

import javax.swing.SwingUtilities;

/**
 * Launches MerchInventoryPanel with an active admin UserSession
 * so summary cards, product table, and PromosPanel sync live with Supabase.
 */
public class GuiTestLauncher {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UserDAO userDAO = new UserDAO();
                User admin = userDAO.findByUsername("admin_test");
                if (admin == null) {
                    userDAO.createUser("admin_test", "Admin Tester", "hash", "salt", UserRole.CHAIRPERSON);
                    admin = userDAO.findByUsername("admin_test");
                }

                UserSession session = new UserSession();
                session.startSession(admin);

                MerchInventoryPanel frame = new MerchInventoryPanel(session);
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }
}
