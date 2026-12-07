package com.doaid.spacecleaner.desktop;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.doaid.spacecleaner.SpaceCleaner;

/**
 * Запуск игры на ПК (Windows/Linux/macOS) через LWJGL3.
 * Это тот же код, что и на Android, — платформенный лоачер лишь создаёт окно.
 */
public class DesktopLauncher {

    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Space Cleaner — Спринт 3 (LibGDX)");
        // Вертикальная ориентация (как на телефоне).
        config.setWindowedMode(480, 800);
        config.setResizable(true);
        config.useVsync(true);

        new Lwjgl3Application(new SpaceCleaner(), config);
    }
}
