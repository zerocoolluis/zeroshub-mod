package de.zero.zeroshub.tools;

import de.zero.zeroshub.ui.Tool;

import java.util.List;

public final class Tools {
    private static List<Tool> all;

    private Tools() {}

    public static List<Tool> all() {
        if (all == null) {
            all = List.of(new CalcTool(), new ChatTool(), new CoordsTool(), new TimeTool(), new SkyTool(),
                    new TotemTool(), new NotesTool(), new StacksTool(), new MacrosTool(), new PlayersTool(),
                    new HudTool(), new ComfortTool());
        }
        return all;
    }

    public static Tool get(String id) {
        for (Tool t : all()) if (t.id().equals(id)) return t;
        return null;
    }
}
