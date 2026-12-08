package org.dreeam.leaf.version;

import org.galemc.gale.version.AbstractPaperVersionFetcher;

public class LeafVersionFetcher extends AbstractPaperVersionFetcher {

    public static final String DOWNLOAD_PAGE = "https://github.com/Everia-MC/EveriaLeaf/releases";
    public static final String USER_AGENT = "EveriaLeaf/" + AbstractPaperVersionFetcher.BUILD_INFO.minecraftVersionId() + "-"
        + (AbstractPaperVersionFetcher.BUILD_INFO.buildNumber().isPresent() ? String.valueOf(AbstractPaperVersionFetcher.BUILD_INFO.buildNumber().getAsInt()) : "local")
        + " (https://github.com/Everia-MC/EveriaLeaf)";

    public LeafVersionFetcher() {
        super(
            DOWNLOAD_PAGE,
            "EveriaMC",
            "EveriaLeaf",
            "Everia-MC",
            "EveriaLeaf",
            null,
            USER_AGENT,
            ApiType.GITHUB
        );
    }
}
