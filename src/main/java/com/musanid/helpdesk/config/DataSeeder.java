package com.musanid.helpdesk.config;

import com.musanid.helpdesk.domain.Category;
import com.musanid.helpdesk.domain.KnowledgeArticle;
import com.musanid.helpdesk.domain.Role;
import com.musanid.helpdesk.domain.User;
import com.musanid.helpdesk.repository.KnowledgeArticleRepository;
import com.musanid.helpdesk.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Inserts demo accounts and knowledge-base articles the first time the app starts.
 * Demo passwords must be changed before real use.
 *
 * Owner: Osama Al-Harbi (database and deployment).
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository users;
    private final KnowledgeArticleRepository articles;
    private final PasswordEncoder encoder;

    public DataSeeder(UserRepository users, KnowledgeArticleRepository articles, PasswordEncoder encoder) {
        this.users = users;
        this.articles = articles;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (users.count() == 0) {
            users.save(new User("Sara Employee", "employee@musanid.local", encoder.encode("Employee123"),
                    Role.EMPLOYEE, "Finance"));
            users.save(new User("Khalid Technician", "tech@musanid.local", encoder.encode("Tech12345"),
                    Role.TECHNICIAN, "IT Support"));
            users.save(new User("Nora Admin", "admin@musanid.local", encoder.encode("Admin12345"),
                    Role.ADMIN, "IT Management"));
            log.info("Demo users created (employee/tech/admin @musanid.local)");
        }
        if (articles.count() == 0) {
            articles.save(new KnowledgeArticle("Reset your password",
                    "Open the self-service portal, choose Forgot password, and enter the code sent to your phone. "
                            + "Accounts unlock automatically 15 minutes after too many wrong passwords.", Category.ACCOUNT));
            articles.save(new KnowledgeArticle("Clear a printer paper jam",
                    "Turn the printer off, open the front tray, gently pull out the stuck paper, close the tray "
                            + "and print again. If the printer shows offline, restart it.", Category.PRINTER));
            articles.save(new KnowledgeArticle("Connect to the office wifi",
                    "Forget the network, reconnect to Musanid-Staff with your work email and password. "
                            + "If the internet is still slow, restart your laptop.", Category.NETWORK));
            articles.save(new KnowledgeArticle("VPN does not connect",
                    "Check your home internet, update the VPN client, and sign in again with your work account.",
                    Category.NETWORK));
            articles.save(new KnowledgeArticle("Outlook is not receiving emails",
                    "Check that Outlook is online, empty the deleted items folder if the mailbox is full, "
                            + "and restart Outlook.", Category.EMAIL));
            articles.save(new KnowledgeArticle("Monitor shows no signal",
                    "Check the cable at both ends, press the input button on the monitor, and restart the computer.",
                    Category.HARDWARE));
            articles.save(new KnowledgeArticle("Application crashes on start",
                    "Restart the computer, install pending Windows updates, then repair the application "
                            + "from Settings > Apps.", Category.SOFTWARE));
            log.info("Knowledge base articles created");
        }
    }
}
