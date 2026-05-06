package com.example.hideseek.ui;

import com.example.hideseek.controller.GameController;
import com.example.hideseek.ui.config.InputConfiguration;
import com.example.hideseek.ui.config.GameMode;
import com.example.hideseek.ui.config.PlayerRole;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Spinner;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class SetupView extends VBox {
    GameController gameController ;
    Spinner<Integer> nSpinner;
    ToggleGroup roleGroup;
    Label roleLabel;
    HBox roleOptions;
    ToggleGroup modeGroup;
    HBox modeOptions;
    Label modeLabel;
    ToggleGroup displayGroup; // for linear world or 2d world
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

        Label nLabel = new Label("Number (N):");
        nLabel.getStyleClass().add("section-label");

        nSpinner = new Spinner<>(1, 100, 4); // just random values i chose
        nSpinner.setEditable(true);
        VBox nSection = new VBox(6, nLabel, nSpinner);

        roleGroup = new ToggleGroup();
        roleLabel = new Label("Role:");
        roleLabel.getStyleClass().add("section-label");

        RadioButton hider = createRadioCard(
                "Hider",
                "You hide from the seeker",
                PlayerRole.HIDER
        );
        hider.setSelected(true);
        hider.setToggleGroup(roleGroup);

        RadioButton seeker = createRadioCard(
                "Seeker",
                "You search for the hider",
                PlayerRole.SEEKER
        );
        seeker.setToggleGroup(roleGroup);

        roleOptions = new HBox(12, hider, seeker);
        HBox.setHgrow(hider, Priority.ALWAYS);
        HBox.setHgrow(seeker, Priority.ALWAYS);
        VBox roleSection = new VBox(6, roleLabel, roleOptions);

        modeGroup = new ToggleGroup();
        modeLabel = new Label("Mode:");
        modeLabel.getStyleClass().add("section-label");

        RadioButton interactive = createRadioCard(
                "Interactive",
                "Play manually in real time",
                GameMode.INTERACTIVE
        );
        interactive.setSelected(true);
        interactive.setToggleGroup(modeGroup);

        RadioButton simulation = createRadioCard(
                "Simulation",
                "Run automated rounds quickly",
                GameMode.SIMULATION
        );
        simulation.setToggleGroup(modeGroup);

        modeOptions = new HBox(12, interactive, simulation);
        HBox.setHgrow(interactive, Priority.ALWAYS);
        HBox.setHgrow(simulation, Priority.ALWAYS);
        VBox modeSection = new VBox(6, modeLabel, modeOptions);

        generateGame = new Button("Generate Game");
        generateGame.getStyleClass().add("generate-btn");
        HBox.setHgrow(generateGame, Priority.ALWAYS);
        generateGame.setMaxWidth(Double.MAX_VALUE);

        generateGame.setOnMouseClicked(e -> {
            // collect input and move to game view
            RadioButton selectedRoleButton = (RadioButton) roleGroup.getSelectedToggle();
            RadioButton selectedModeButton = (RadioButton) modeGroup.getSelectedToggle();
            int n = nSpinner.getValue();
            InputConfiguration config = new InputConfiguration(n, (PlayerRole) selectedRoleButton.getUserData(), (GameMode) selectedModeButton.getUserData());
            // instruct the scene to load the next view and send the config to the model to handle logic
            // for ease of development decouple both by a controller views talk to controller model talks to controller
            //TODO inject controller somehow
            gameController.handleInputConfig(config);
        });

        // I will use this to centre the button
        HBox buttonWrapper = new HBox(12, generateGame);
        buttonWrapper.setMaxWidth(Double.MAX_VALUE);
        buttonWrapper.setAlignment(Pos.CENTER);

        // TODO move these into action listener method
        roleGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (oldToggle instanceof RadioButton oldOption)
                oldOption.getStyleClass().remove("role-selected");
            if (newToggle instanceof RadioButton newOption)
                newOption.getStyleClass().add("role-selected");
        });

        modeGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (oldToggle instanceof RadioButton oldOption)
                oldOption.getStyleClass().remove("mode-selected");
            if (newToggle instanceof RadioButton newOption)
                newOption.getStyleClass().add("mode-selected");
        });

        hider.getStyleClass().add("role-selected");
        interactive.getStyleClass().add("mode-selected");

        setupCard.getChildren().addAll(nSection, roleSection, modeSection, buttonWrapper);
        getChildren().addAll(titleLabel, subtitleLabel, setupCard);
    }

    // method for creating a simple radio button
    // the button will look like a card
    private RadioButton createRadioCard(String title, String subTitle, Enum userData) {
        Label titleLabel = new Label(title);
        Label subtitileLabel = new Label(subTitle);

        titleLabel.getStyleClass().add("toggle-card-label");
        subtitileLabel.getStyleClass().add("toggle-card-sublabel");

        VBox buttonContent = new VBox(4, titleLabel, subtitileLabel);
        buttonContent.setPadding(new Insets(4, 0, 4, 0));

        RadioButton radioButton = new RadioButton();
        radioButton.setGraphic(buttonContent);
        radioButton.setMaxWidth(Double.MAX_VALUE);
        radioButton.getStyleClass().add("toggle-card");
        radioButton.setUserData(userData);

        return radioButton;
    }
}
