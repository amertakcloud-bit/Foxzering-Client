package com.foxzeringc.client.modules.tools;

import java.util.List;

/** The tools offered in the Tools category. */
public final class ToolRegistry {
    private static final List<Tool> TOOLS = List.of(
        new ScreenshotManagerTool(),
        new ConfigurationManagerTool(),
        new KeybindManagerTool(),
        new HudEditorTool(),
        new PerformanceMonitorTool(),
        new ServerInformationTool(),
        new ModInformationTool(),
        new ResourcePackManagerTool(),
        new CompatibilityCheckerTool());

    private ToolRegistry() {}

    /** @return all tools in display order. */
    public static List<Tool> all() {
        return TOOLS;
    }
}
