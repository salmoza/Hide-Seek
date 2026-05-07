package com.example.hideseek.ui;

import com.example.hideseek.controller.GameController;
import com.example.hideseek.ui.config.GameMode;
import com.example.hideseek.ui.config.InputConfiguration;
import com.example.hideseek.ui.config.PlayerRole;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class SetupView extends VBox {

    GameController gameController;
    Spinner<Integer> nSpinner;
    ToggleGroup roleGroup;
    ToggleGroup modeGroup;
    CheckBox proximityCheckBox;
    CheckBox twoDCheckBox;
    Button generateGame;

    public SetupView() {
        gameController = new GameController();
        getStyleClass().add("root");
        setSpacing(20);
        setPadding(new Insets(24));

        Label titleLabel = new Label("Game Setup");
        titleLabel.getStyleClass().add("title-label");

        Label subtitleLabel = new Label("Configure your hide and seek world");
        subtitleLabel.getStyleClass().add("subtitle-label");

        VBox setupCard = new VBox(14);
        setupCard.getStyleClass().add("setup-card");

        // ── N spinner ─────────────────────────────────────────────────────
        Label nLabel = new Label("Number (N):");
        nLabel.getStyleClass().add("section-label");

        Label nHint = new Label("1D: N cells in a line.  2D: N×N grid (e.g. N=4 → 4×4 = 16 cells)");
        nHint.getStyleClass().add("subtitle-label");
        nHint.setWrapText(true);

        nSpinner = new Spinner<>(1, 20, 4);
        nSpinner.setEditable(true);
        VBox nSection = new VBox(4, nLabel, nHint, nSpinner);

        // ── Role ──────────────────────────────────────────────────────────
        roleGroup = new ToggleGroup();
        Label roleLabel = new Label("Role:");
        roleLabel.getStyleClass().add("section-label");

        RadioButton hider  = createRadioCard("Hider",  "You hide from the seeker", PlayerRole.HIDER);
        RadioButton seeker = createRadioCard("Seeker", "You search for the hider", PlayerRole.SEEKER);
        hider.setSelected(true);
        hider.setToggleGroup(roleGroup);
        seeker.setToggleGroup(roleGroup);

        HBox roleOptions = new HBox(12, hider, seeker);
        HBox.setHgrow(hider,  Priority.ALWAYS);
        HBox.setHgrow(seeker, Priority.ALWAYS);
        VBox roleSection = new VBox(6, roleLabel, roleOptions);

        // ── Mode ──────────────────────────────────────────────────────────
        modeGroup = new ToggleGroup();
        Label modeLabel = new Label("Mode:");
        modeLabel.getStyleClass().add("section-label");

        RadioButton interactive = createRadioCard("Interactive", "Play manually in real time",      GameMode.INTERACTIVE);
        RadioButton simulation  = createRadioCard("Simulation",  "Run automated rounds quickly",    GameMode.SIMULATION);
        interactive.setSelected(true);
        interactive.setToggleGroup(modeGroup);
        simulation.setToggleGroup(modeGroup);

        HBox modeOptions = new HBox(12, interactive, simulation);
        HBox.setHgrow(interactive, Priority.ALWAYS);
        HBox.setHgrow(simulation,  Priority.ALWAYS);
        VBox modeSection = new VBox(6, modeLabel, modeOptions);

        // ── Bonus Features ────────────────────────────────────────────────
        Label bonusLabel = new Label("Bonus Features:");
        bonusLabel.getStyleClass().add("section-label");

        // Proximity Score
        proximityCheckBox = new CheckBox("Enable Proximity Score");
        proximityCheckBox.getStyleClass().add("toggle-card");
        proximityCheckBox.setMaxWidth(Double.MAX_VALUE);

        Label proximityDesc = new Label(
            "Hider's escape score is reduced when the seeker is nearby:\n" +
            "  • 1 cell away  →  score × 0.5\n" +
            "  • 2 cells away →  score × 0.75\n" +
            "  • 3+ cells away →  score × 1.0 (no penalty)"
        );
        proximityDesc.getStyleClass().add("subtitle-label");
        proximityDesc.setWrapText(true);

        // 2D World
        twoDCheckBox = new CheckBox("Enable 2D World");
        twoDCheckBox.getStyleClass().add("toggle-card");
        twoDCheckBox.setMaxWidth(Double.MAX_VALUE);

        Label twoDDesc = new Label(
            "Arranges the world as an N×N grid instead of a line.\n" +
            "Distance is measured using Manhattan distance.\n" +
            "Works together with Proximity Score."
        );
        twoDDesc.getStyleClass().add("subtitle-label");
        twoDDesc.setWrapText(true);

        VBox bonusSection = new VBox(8,
            bonusLabel,
            proximityCheckBox, proximityDesc,
            twoDCheckBox,      twoDDesc
        );

        // ── Generate button ───────────────────────────────────────────────
        generateGame = new Button("Generate Game");
        generateGame.getStyleClass().add("generate-btn");
        generateGame.setMaxWidth(Double.MAX_VALUE);

        generateGame.setOnMouseClicked(e -> {
            RadioButton selectedRole = (RadioButton) roleGroup.getSelectedToggle();
            RadioButton selectedMode = (RadioButton) modeGroup.getSelectedToggle();
            int     n         = nSpinner.getValue();
            boolean proximity = proximityCheckBox.isSelected();
            boolean twoD      = twoDCheckBox.isSelected();

            InputConfiguration config = new InputConfiguration(
                    n,
                    (PlayerRole) selectedRole.getUserData(),
                    (GameMode)   selectedMode.getUserData(),
                    proximity,
                    twoD
            );
            gameController.handleInputConfig(config);
        });

        HBox buttonWrapper = new HBox(generateGame);
        buttonWrapper.setMaxWidth(Double.MAX_VALUE);
        buttonWrapper.setAlignment(Pos.CENTER);

        // ── Highlight listeners ───────────────────────────────────────────
        roleGroup.selectedToggleProperty().addListener((obs, o, nw) -> {
            if (o  instanceof RadioButton rb) rb.getStyleClass().remove("role-selected");
            if (nw instanceof RadioButton rb) rb.getStyleClass().add("role-selected");
        });
        modeGroup.selectedToggleProperty().addListener((obs, o, nw) -> {
            if (o  instanceof RadioButton rb) rb.getStyleClass().remove("mode-selected");
            if (nw instanceof RadioButton rb) rb.getStyleClass().add("mode-selected");
        });
        hider.getStyleClass().add("role-selected");
        interactive.getStyleClass().add("mode-selected");

        setupCard.getChildren().addAll(
            nSection, roleSection, modeSection, bonusSection, buttonWrapper
        );
        getChildren().addAll(titleLabel, subtitleLabel, setupCard);
    }

    private RadioButton createRadioCard(String title, String subTitle, Enum<?> userData) {
        Label tl = new Label(title);
        Label sl = new Label(subTitle);
        tl.getStyleClass().add("toggle-card-label");
        sl.getStyleClass().add("toggle-card-sublabel");

        VBox content = new VBox(4, tl, sl);
        content.setPadding(new Insets(4, 0, 4, 0));

        RadioButton rb = new RadioButton();
        rb.setGraphic(content);
        rb.setMaxWidth(Double.MAX_VALUE);
        rb.getStyleClass().add("toggle-card");
        rb.setUserData(userData);
        return rb;
    }
}
