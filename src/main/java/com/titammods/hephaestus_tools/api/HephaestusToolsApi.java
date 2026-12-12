package com.titammods.hephaestus_tools.api;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class HephaestusToolsApi {

    private static final List<ToolsExtension> EXTENSIONS = new CopyOnWriteArrayList<>();

    private HephaestusToolsApi() {}

    public static void register(ToolsExtension extension) {
        EXTENSIONS.add(extension);
    }

    public static List<ToolsExtension> extensions() {
        return EXTENSIONS;
    }
}
