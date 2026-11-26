package com.workWizard.backend.config;

import com.workWizard.backend.domain.AccessLevel;
import com.workWizard.backend.domain.ComponentAccess;
import com.workWizard.backend.domain.ComponentStatus;
import com.workWizard.backend.domain.Defect;
import com.workWizard.backend.domain.DefectHistory;
import com.workWizard.backend.domain.DefectStatus;
import com.workWizard.backend.domain.Priority;
import com.workWizard.backend.domain.Role;
import com.workWizard.backend.domain.User;
import com.workWizard.backend.repo.ComponentAccessRepository;
import com.workWizard.backend.repo.ComponentRepository;
import com.workWizard.backend.repo.DefectHistoryRepository;
import com.workWizard.backend.repo.DefectRepository;
import com.workWizard.backend.repo.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

// Seeds admin + demo data on first startup. Skips entirely if any ADMIN already exists.
@Component
public class DataSeeder implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository users;
    private final ComponentRepository components;
    private final ComponentAccessRepository access;
    private final DefectRepository defects;
    private final DefectHistoryRepository history;
    private final PasswordEncoder encoder;
    private final String adminUser, adminPass, adminEmail;

    public DataSeeder(UserRepository users, ComponentRepository components,
                      ComponentAccessRepository access, DefectRepository defects,
                      DefectHistoryRepository history, PasswordEncoder encoder,
                      @Value("${app.seed.admin-username}") String adminUser,
                      @Value("${app.seed.admin-password}") String adminPass,
                      @Value("${app.seed.admin-email}") String adminEmail) {
        this.users = users; this.components = components; this.access = access;
        this.defects = defects; this.history = history; this.encoder = encoder;
        this.adminUser = adminUser; this.adminPass = adminPass; this.adminEmail = adminEmail;
    }

    @Override
    public void run(String... args) {
        if (users.existsByRole(Role.ADMIN) || users.existsByEmail(adminEmail)) return;

        // --- Users ---
        User admin   = user(adminUser,  adminEmail,              adminPass, Role.ADMIN);
        User pm      = user("priya",    "priya@dts.local",       "pass123", Role.COMPONENT_ADMIN);
        User dev1    = user("arjun",    "arjun@dts.local",       "pass123", Role.DEVELOPER);
        User dev2    = user("krishna",  "krishna@dts.local",     "pass123", Role.DEVELOPER);
        User dev3    = user("sara",     "sara@dts.local",        "pass123", Role.DEVELOPER);
        users.saveAll(List.of(admin, pm, dev1, dev2, dev3));

        // --- Components ---
        com.workWizard.backend.domain.Component portal  = component("Customer Portal",   "Public-facing web portal",          pm.getId());
        com.workWizard.backend.domain.Component api     = component("Payment API",       "Payment processing microservice",    pm.getId());
        com.workWizard.backend.domain.Component mobile  = component("Mobile App",        "iOS/Android React Native app",       admin.getId());
        com.workWizard.backend.domain.Component legacy  = component("Legacy Reports",    "Old reporting module — being sunset", admin.getId());
        legacy.setStatus(ComponentStatus.CLOSED);
        components.saveAll(List.of(portal, api, mobile, legacy));

        // --- Access grants ---
        grant(pm.getId(),    portal.getId());
        grant(pm.getId(),    api.getId());
        grant(pm.getId(),    mobile.getId());
        grant(dev1.getId(),  portal.getId());
        grant(dev1.getId(),  api.getId());
        grant(dev2.getId(),  portal.getId());
        grant(dev2.getId(),  mobile.getId());
        grant(dev3.getId(),  api.getId());
        grant(dev3.getId(),  mobile.getId());

        // --- Defects ---
        defect("DEF-1001", "Login button unresponsive on Safari",        Priority.HIGH,     DefectStatus.OPEN,     portal.getId(), pm.getId(),   dev1.getId(),  daysAgo(10));
        defect("DEF-1002", "Payment timeout not handled gracefully",     Priority.CRITICAL, DefectStatus.ASSIGNED, api.getId(),    pm.getId(),   dev3.getId(),  daysAgo(8));
        defect("DEF-1003", "Profile picture upload fails > 2MB",        Priority.MEDIUM,   DefectStatus.FIXED,    portal.getId(), dev1.getId(), dev2.getId(),  daysAgo(7));
        defect("DEF-1004", "Push notification not received on Android",  Priority.HIGH,     DefectStatus.NEW,      mobile.getId(), dev2.getId(), null,          daysAgo(5));
        defect("DEF-1005", "Duplicate transaction on retry",             Priority.CRITICAL, DefectStatus.OPEN,     api.getId(),    pm.getId(),   dev3.getId(),  daysAgo(4));
        defect("DEF-1006", "Dashboard chart renders blank in Firefox",   Priority.LOW,      DefectStatus.VERIFIED, portal.getId(), dev1.getId(), dev1.getId(),  daysAgo(6));
        defect("DEF-1007", "Session expires too quickly on mobile",      Priority.MEDIUM,   DefectStatus.CLOSED,   mobile.getId(), dev2.getId(), dev2.getId(),  daysAgo(12));
        defect("DEF-1008", "CSV export includes deleted records",        Priority.MEDIUM,   DefectStatus.NEW,      portal.getId(), dev2.getId(), null,          daysAgo(2));
        defect("DEF-1009", "API rate limit returns 500 instead of 429",  Priority.HIGH,     DefectStatus.ASSIGNED, api.getId(),    pm.getId(),   dev1.getId(),  daysAgo(3));
        defect("DEF-1010", "Dark mode flickers on initial load",         Priority.LOW,      DefectStatus.OPEN,     mobile.getId(), dev3.getId(), dev2.getId(),  daysAgo(1));

        // --- A bit of history ---
        addHistory(defectByNumber("DEF-1003"), dev1.getId(), "status", "NEW",      "ASSIGNED",  daysAgo(7));
        addHistory(defectByNumber("DEF-1003"), dev2.getId(), "status", "ASSIGNED", "OPEN",      daysAgo(6));
        addHistory(defectByNumber("DEF-1003"), dev2.getId(), "status", "OPEN",     "FIXED",     daysAgo(5));
        addHistory(defectByNumber("DEF-1006"), dev1.getId(), "status", "OPEN",     "FIXED",     daysAgo(4));
        addHistory(defectByNumber("DEF-1006"), pm.getId(),   "status", "FIXED",    "VERIFIED",  daysAgo(3));
        addHistory(defectByNumber("DEF-1007"), dev2.getId(), "status", "VERIFIED", "CLOSED",    daysAgo(2));
        addHistory(defectByNumber("DEF-1001"), dev1.getId(), "priority","MEDIUM",  "HIGH",      daysAgo(9));

        log.info("Seeded demo data: 5 users, 4 components, 10 defects");
    }

    private User user(String username, String email, String pass, Role role) {
        User u = new User();
        u.setUsername(username); u.setEmail(email);
        u.setPasswordHash(encoder.encode(pass)); u.setRole(role); u.setActive(true);
        return u;
    }

    private com.workWizard.backend.domain.Component component(String name, String desc, Long createdBy) {
        com.workWizard.backend.domain.Component c = new com.workWizard.backend.domain.Component();
        c.setName(name); c.setDescription(desc);
        c.setStatus(ComponentStatus.ACTIVE); c.setCreatedBy(createdBy);
        return c;
    }

    private void grant(Long userId, Long componentId) {
        ComponentAccess ca = new ComponentAccess();
        ca.setUserId(userId); ca.setComponentId(componentId);
        ca.setAccessLevel(AccessLevel.WRITE);
        access.save(ca);
    }

    private void defect(String number, String title, Priority priority, DefectStatus status,
                        Long componentId, Long originatorId, Long assigneeId, Instant created) {
        Defect d = new Defect();
        d.setDefectNumber(number); d.setTitle(title); d.setPriority(priority);
        d.setStatus(status); d.setComponentId(componentId);
        d.setOriginatorId(originatorId); d.setAssigneeId(assigneeId);
        d.setDateCreated(created);
        defects.save(d);
    }

    private void addHistory(Defect d, Long changedBy, String field, String oldVal, String newVal, Instant at) {
        DefectHistory h = new DefectHistory();
        h.setDefectId(d.getId()); h.setChangedBy(changedBy);
        h.setField(field); h.setOldValue(oldVal); h.setNewValue(newVal); h.setChangedAt(at);
        history.save(h);
    }

    private Defect defectByNumber(String number) {
        return defects.findAll().stream().filter(d -> number.equals(d.getDefectNumber())).findFirst().orElseThrow();
    }

    private static Instant daysAgo(int days) { return Instant.now().minus(days, ChronoUnit.DAYS); }
}
