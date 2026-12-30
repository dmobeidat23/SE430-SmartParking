package com.smartparking;

import com.smartparking.db.Database;
import com.smartparking.service.AccountService;
import com.smartparking.service.AdminService;
import com.smartparking.service.ReservationService;
import com.smartparking.ui.LoginFrame;
import com.smartparking.ui.Services;
import java.time.Clock;
import javax.swing.SwingUtilities;

public final class App {
    private App() { }

    public static void main(String[] args) {
        Database db = new Database(args.length > 0 ? args[0] : "smartparking.db");
        Clock clock = Clock.systemDefaultZone();
        Services services = new Services(new AccountService(db, clock),
                new ReservationService(db, clock), new AdminService(db, clock));
        SwingUtilities.invokeLater(() -> new LoginFrame(services).setVisible(true));
    }
}
