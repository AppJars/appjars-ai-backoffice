package com.example.demo.config;

import com.appjars.dynamicmenu.model.MenuItemDto;
import com.appjars.dynamicmenu.service.MenuItemService;
import com.appjars.exception.FreeLimitReachedException;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Fills Dynamic Menu on first start with the whole navigation: the home page and every view of the
 * integrated AppJars. MainLayout declares no entries of its own, so this is the menu. Runs only while
 * the menu table is empty: afterwards edit, reorder or delete the entries freely in Menu Items.
 *
 * <p>Free mode limits the number of entries, but entries pointing at AppJar views do not count
 * toward it (groups do not count either): only the home page does.
 */
@Component
public class DynamicMenuSeed implements VaadinServiceInitListener {

    private static final Logger log = LoggerFactory.getLogger(DynamicMenuSeed.class);

    private final MenuItemService menuItemService;
    private volatile boolean done;

    public DynamicMenuSeed(MenuItemService menuItemService) {
        this.menuItemService = menuItemService;
    }

    @Override
    public void serviceInit(ServiceInitEvent event) {
        // Seeded when the first UI opens, not at startup: Dynamic Menu recognises AppJar views (the
        // entries exempt from the free-mode limit) through Vaadin's route registry, which needs a
        // running Vaadin request and every module's routes registered. Both hold by then.
        event.getSource().addUIInitListener(uiInit -> seedOnce());
    }

    private void seedOnce() {
        if (done) {
            return;
        }
        synchronized (this) {
            if (!done) {
                try {
                    if (menuItemService.countAll() == 0) {
                        seed();
                    }
                } finally {
                    done = true;
                }
            }
        }
    }

    private void seed() {
        try {
            save(internal("Orders", VaadinIcon.CART, "orders", null, true));
            MenuItemDto admin = group("Administration", VaadinIcon.COG);
            admin.setExpandedByDefault(true);
            admin.setPermissions(new com.appjars.dynamicmenu.model.SecurityConstraintDto(null,
                new java.util.HashSet<>(), new java.util.HashSet<>(java.util.Set.of("ADMIN")), new java.util.HashSet<>()));
            admin = save(admin);
            save(internal("Users", VaadinIcon.USER, "um/users", admin, true));
            save(internal("Roles", VaadinIcon.KEY, "um/roles", admin, true));
            save(internal("Menu items", VaadinIcon.LIST, "dm/list", admin, true));
            save(internal("System configuration", VaadinIcon.COG, "cfg/system", admin, true));
            save(internal("Activity log", VaadinIcon.RECORDS, "al/activitylog", admin, true));
            log.info("Dynamic Menu: navigation created; edit it in Menu Items");
        } catch (FreeLimitReachedException e) {
            log.warn("Dynamic Menu: free-mode limit reached while creating the navigation; some entries are missing");
        }
    }

    private MenuItemDto group(String label, VaadinIcon icon) {
        return item(label, icon);
    }

    /**
     * An entry pointing at a route of this application. {@code checkAccess} is false for views that
     * carry no access annotation and leave access to the application (they are shown to everyone
     * who sees the navigation, i.e. to signed-in users).
     */
    private MenuItemDto internal(String label, VaadinIcon icon, String route, MenuItemDto parent, boolean checkAccess) {
        MenuItemDto item = item(label, icon);
        item.setInternalUrl(route);
        // Follow the target view's own access rules, so restricted views hide for other users.
        item.setOnlyRenderIfAllowed(checkAccess);
        item.setParent(parent);
        return item;
    }

    private MenuItemDto item(String label, VaadinIcon icon) {
        MenuItemDto item = new MenuItemDto();
        item.setLabel(label);
        item.setIconType(VaadinIcon.class.getName());
        item.setIcon(icon.name());
        return item;
    }

    /** Saves the entry and returns it reloaded, ready to be used as a parent. */
    private MenuItemDto save(MenuItemDto item) {
        Integer id = menuItemService.save(item);
        return menuItemService.findById(id).orElse(item);
    }
}
