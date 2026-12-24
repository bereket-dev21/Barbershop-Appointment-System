
package com.barbershop.client;

import javafx.scene.Scene;
import java.net.URL;

public final class AppTheme {

    private static final String CSS_FILE = "/barbershop.css";

    private AppTheme() {
    }

    public static Scene apply(Scene scene) {

        if (scene == null) {
            throw new IllegalArgumentException(
                    "Scene cannot be null."
            );
        }

        URL cssUrl = AppTheme.class.getResource(CSS_FILE);

        if (cssUrl == null) {
            throw new IllegalStateException(
                    "barbershop.css was not found in resources."
            );
        }

        String stylesheet = cssUrl.toExternalForm();

        if (!scene.getStylesheets().contains(stylesheet)) {
            scene.getStylesheets().add(stylesheet);
        }

        return scene;
    }
}
