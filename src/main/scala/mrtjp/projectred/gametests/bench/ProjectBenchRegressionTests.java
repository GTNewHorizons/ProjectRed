package mrtjp.projectred.gametests.bench;

import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.FakePlayer;

import com.gtnewhorizons.horizonqa.api.GameTestHelper;
import com.gtnewhorizons.horizonqa.api.annotation.GameTest;
import com.gtnewhorizons.horizonqa.api.annotation.GameTestHolder;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.ItemCraftedEvent;
import mrtjp.projectred.ProjectRedExpansion;
import mrtjp.projectred.expansion.TileProjectBench;

@GameTestHolder(value = "projectred", requiredMods = { "ProjRed|Expansion" })
public class ProjectBenchRegressionTests {

    private static final int STORAGE = 9;
    private static final int OUTPUT = 28;

    @GameTest(template = "gate", timeoutTicks = 40)
    public static void returnedIngredientGoesBackToItsSlot(GameTestHelper helper) {
        helper.setBlock("gate", ProjectRedExpansion.machine2(), 10);
        TileProjectBench bench = helper.assertTileEntityPresent(TileProjectBench.class, "gate");
        FakePlayer player = helper.spawnFakePlayer("PRBench");
        ReturnFlint handler = new ReturnFlint(player);
        helper.afterTest(() -> FMLCommonHandler.instance().bus().unregister(handler));
        FMLCommonHandler.instance().bus().register(handler);

        bench.setInventorySlotContents(0, new ItemStack(Items.iron_ingot));
        bench.setInventorySlotContents(1, new ItemStack(Items.flint));
        bench.setInventorySlotContents(STORAGE, new ItemStack(Items.flint, 2));
        bench.updateRecipe();
        Container container = bench.createContainer(player);
        container.slotClick(OUTPUT, 0, 0, player);

        ItemStack crafted = player.inventory.getItemStack();
        helper.assertTrue(crafted != null && crafted.getItem() == Items.flint_and_steel, "flint and steel crafted");
        helper.assertNull(bench.getStackInSlot(0), "iron ingot used");
        helper.assertTrue(bench.getStackInSlot(1).getItem() == Items.flint, "flint left in the grid");
        helper.assertEquals(2, bench.getStackInSlot(STORAGE).stackSize, "flint left in storage");
        helper.succeed();
    }

    public static class ReturnFlint {

        private final FakePlayer player;

        ReturnFlint(FakePlayer player) {
            this.player = player;
        }

        @SubscribeEvent
        public void onCrafted(ItemCraftedEvent event) {
            if (event.player != player) return;
            for (int i = 0; i < event.craftMatrix.getSizeInventory(); i++) {
                ItemStack stack = event.craftMatrix.getStackInSlot(i);
                if (stack != null && stack.getItem() == Items.flint) stack.stackSize++;
            }
        }
    }
}
