package de.diddiz.LogBlock;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.junit.Assert;
import org.junit.Test;

public class ChangeCauseTest {

    @Test
    public void testActorKeepsIdentity() {
        Actor tnt = new Actor("Tobi", "uuid").withCause(ChangeCause.TNT);
        Assert.assertEquals(new Actor("Tobi", "uuid"), tnt);
        Assert.assertEquals("tnt", tnt.getCause());
        Assert.assertNull(tnt.withCause(null).getCause());
        Assert.assertEquals("myplugin:treefeller", tnt.withCause("myplugin:treefeller").getCause());
        Assert.assertThrows(IllegalArgumentException.class, () -> tnt.withCause("Not Valid"));
    }

    @Test
    public void testShownCause() {
        Assert.assertEquals("ignited creeper", BlockChange.getCauseToShow(new Actor("Tobi").withCause(ChangeCause.CREEPER_IGNITED)));
        Assert.assertEquals("chasing creeper", BlockChange.getCauseToShow(new Actor("Tobi").withCause(ChangeCause.CREEPER_TARGETED)));
        Assert.assertEquals("lava flow", BlockChange.getCauseToShow(new Actor("Tobi").withCause(ChangeCause.LAVA_FLOW)));
        Assert.assertNull(BlockChange.getCauseToShow(new Actor("LavaFlow").withCause(ChangeCause.LAVA_FLOW)));
        Assert.assertNull(BlockChange.getCauseToShow(new Actor("Tobi")));
    }

    @Test
    public void testFindIds() {
        ChangeCause.put(1, "creeper");
        ChangeCause.put(2, "creeper_ignited");
        ChangeCause.put(3, "creeperplugin:x");
        Assert.assertEquals(Set.of(1, 2), new TreeSet<>(ChangeCause.findIds("creeper")));
        Assert.assertEquals(Set.of(2), new TreeSet<>(ChangeCause.findIds("creeper_ignited")));
        Assert.assertTrue(ChangeCause.findIds("nope").isEmpty());
    }

    @Test
    public void testQueryCondition() {
        ChangeCause.put(7, "tnt");
        Assert.assertEquals("`w-cause`.cause IN (7) AND ", QueryParams.getCauseCondition("w", List.of("tnt"), false));
        // changes without a cause have no row in the cause table
        Assert.assertEquals("(`w-cause`.cause IS NULL OR `w-cause`.cause NOT IN (7)) AND ", QueryParams.getCauseCondition("w", List.of("tnt"), true));
        Assert.assertEquals("1 = 0 AND ", QueryParams.getCauseCondition("w", List.of("nope"), false));
    }
}
