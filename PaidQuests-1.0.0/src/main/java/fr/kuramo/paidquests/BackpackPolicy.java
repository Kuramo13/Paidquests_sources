package fr.kuramo.paidquests;

import java.util.List;

/** Only the two automatic, integer-valued capacity caches observed in the supplied JAR. */
public final class BackpackPolicy {
    private BackpackPolicy() {}

    public static final List<String> VOLATILE_CAPACITY_COMPONENTS = List.of(
        "sophisticatedcore:number_of_inventory_slots",
        "sophisticatedcore:number_of_upgrade_slots"
    );
}
