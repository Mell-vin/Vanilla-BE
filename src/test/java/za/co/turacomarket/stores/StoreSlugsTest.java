package za.co.turacomarket.stores;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import za.co.turacomarket.shared.SearchText;
import za.co.turacomarket.shared.Slugs;

class StoreSlugsTest {

    @Test
    void storeAddressesCannotTakeThePlatformsPages() {
        assertEquals("karoo-kettle", Slugs.from("  Karoo Kettle! "));
        assertNull(StoreSlugs.problem("karoo-kettle"));
        for (String bad : new String[] {"cart", "seller", "ab", "Has Space", "a".repeat(41), null}) {
            assertNotNull(StoreSlugs.problem(bad), String.valueOf(bad));
        }
    }

    @Test
    void searchTreatsWildcardsAsOrdinaryText() {
        assertEquals("%50!% off!_now!!%", SearchText.containing(" 50% OFF_now! "));
        assertEquals("%%", SearchText.containing(null));
    }
}
