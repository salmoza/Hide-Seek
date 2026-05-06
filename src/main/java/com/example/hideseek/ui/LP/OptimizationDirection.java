package com.example.hideseek.ui.LP;

public enum OptimizationDirection {
    MAXIMIZE("Maximize"), MINIMIZE("Minimize");
    final String viewName;

    OptimizationDirection(String viewName) {
        this.viewName = viewName;
    }
}

