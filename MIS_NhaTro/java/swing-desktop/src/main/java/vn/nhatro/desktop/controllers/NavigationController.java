package vn.nhatro.desktop.controllers;

import vn.nhatro.desktop.views.MainFrame;

/**
 * Controller điều hướng màn hình tập trung trong MainFrame của MIS Nhà Trọ.
 */
public class NavigationController {
    private final MainFrame mainFrame;

    public NavigationController(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
    }

    public void navigateTo(String viewKey) {
        mainFrame.showView(viewKey);
    }

    public void refreshCurrent() {
        mainFrame.refreshCurrentView();
    }
}
