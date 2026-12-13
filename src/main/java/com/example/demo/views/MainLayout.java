package com.example.demo.views;

import com.appjars.dynamicmenu.flow.service.DynamicMenuItemProvider;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Footer;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.HasDynamicTitle;
import com.vaadin.flow.router.Layout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.PermitAll;

/**
 * The application shell: a drawer with the navigation and a header showing the current view title.
 * AppJar views render inside this layout because each {@code config/*Config} class points the
 * module's {@code RouteConfigurer} at it.
 */
@SuppressWarnings("serial")
// @Layout makes this the automatic parent of every route that does not opt out (LoginView does).
@Layout
// A parent layout needs its own access annotation. Without it, navigating to any view hosted in it
// fails at runtime with a parent-layout access error, even before any security rule is evaluated.
@PermitAll
public class MainLayout extends AppLayout implements AfterNavigationObserver {

    private static final String APP_NAME = "Operations";

    private final AuthenticationContext authenticationContext;
    private final H2 viewTitle = new H2();

    public MainLayout(AuthenticationContext authenticationContext) {
        this.authenticationContext = authenticationContext;
        setPrimarySection(Section.DRAWER);
        addDrawerContent();
        addHeaderContent();
    }

    private void addHeaderContent() {
        DrawerToggle toggle = new DrawerToggle();
        toggle.setAriaLabel("Menu toggle");
        viewTitle.addClassName("view-title");
        addToNavbar(true, toggle, viewTitle);
    }

    private void addDrawerContent() {
        Span appName = new Span(APP_NAME);
        appName.addClassName("app-name");
        addToDrawer(new Header(appName), new Scroller(createNavigation()), createFooter());
    }

    private SideNav createNavigation() {
        SideNav nav = new SideNav();
        // --- Dynamic Menu ---------------------------------------------------------------------
        // The whole navigation comes from Dynamic Menu: nothing is declared here. Entries are edited
        // at runtime in Menu Items (dm/list); DynamicMenuSeed fills the menu on first start with
        // every view of the integrated AppJars.
        for (SideNavItem item : DynamicMenuItemProvider.getInstance().getMenuItems()) {
            nav.addItem(item);
        }
        return nav;
    }

    private Footer createFooter() {
        Footer footer = new Footer();
        footer.addClassName("drawer-footer");
        authenticationContext.getPrincipalName().ifPresentOrElse(name -> {
            Button signOut = new Button("Sign out", event -> authenticationContext.logout());
            signOut.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
            footer.add(new Avatar(name), new Span(name), signOut);
        }, () -> footer.add(new Span("Not signed in")));
        return footer;
    }

    @Override
    public void afterNavigation(AfterNavigationEvent event) {
        viewTitle.setText(currentPageTitle());
    }

    private String currentPageTitle() {
        if (getContent() instanceof HasDynamicTitle dynamic) {
            return dynamic.getPageTitle();
        }
        PageTitle title = getContent().getClass().getAnnotation(PageTitle.class);
        return title == null ? APP_NAME : title.value();
    }
}
