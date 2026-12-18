package fr.kuramo.paidquests;

/** Stable numeric IDs persisted in player data and sent to clients. */
public enum TitleCatalog {
    ADVENTURIER(1, "aventurier", QuestCatalog.ACT_ONE_TITLE, 20, "gray"),
    CHERCHEUR(2, "chercheur", QuestCatalog.ACT_TWO_TITLE, QuestCatalog.ACT_TWO_END, "green"),
    MARCHEUR(3, "marcheur", QuestCatalog.ACT_THREE_TITLE, QuestCatalog.ACT_THREE_END, "red"),
    CONQUERANT(4, "conquerant", QuestCatalog.ACT_FOUR_TITLE, QuestCatalog.ACT_FOUR_END, "dark_purple"),
    HERITIER(5, "heritier", QuestCatalog.ACT_FIVE_TITLE, QuestCatalog.ACT_FIVE_END, "gold");

    private final int id;
    private final String commandName;
    private final String displayName;
    private final int requiredQuests;
    private final String colorName;
    TitleCatalog(int id, String commandName, String displayName, int requiredQuests, String colorName) {
        this.id = id;
        this.commandName = commandName;
        this.displayName = displayName;
        this.requiredQuests = requiredQuests;
        this.colorName = colorName;
    }
    public int id() { return id; }
    public String commandName() { return commandName; }
    public String displayName() { return displayName; }
    public String colorName() { return colorName; }
    public boolean unlocked(int completed) { return completed >= requiredQuests; }
    public static TitleCatalog fromId(int id) {
        for (TitleCatalog title : values()) if (title.id == id) return title;
        return null;
    }
    public static TitleCatalog newest(int completed) {
        TitleCatalog newest = null;
        for (TitleCatalog title : values()) if (title.unlocked(completed)) newest = title;
        return newest;
    }
    public static int migrate(int completed, boolean hasNew, int stored, boolean legacyEquipped) {
        TitleCatalog title = fromId(hasNew ? stored : (legacyEquipped ? 1 : 0));
        return title != null && title.unlocked(completed) ? title.id : 0;
    }
}
