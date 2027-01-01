package mrtjp.projectred

import cpw.mods.fml.common.Mod
import cpw.mods.fml.common.event.{
  FMLInitializationEvent,
  FMLPostInitializationEvent,
  FMLPreInitializationEvent
}
import mrtjp.projectred.core.Configurator
import mrtjp.projectred.expansion._
import net.minecraft.creativetab.CreativeTabs
import net.minecraft.item.ItemStack

@Mod(
  modid = "ProjRed|Expansion",
  dependencies = "required-after:ProjRed|Core;" +
    "after:ProjRed|Transmission",
  modLanguage = "scala",
  acceptedMinecraftVersions = "[1.7.10]",
  name = "ProjectRed Expansion",
  version = ProjectRedCore.VERSION
)
object ProjectRedExpansion {

  def isEnabled = Configurator.module_Expansion

  /** Blocks * */
  var machine1: BlockMachine = null // machines
  var machine2: BlockMachine = null // devices

  /** Items * */
  var itemEmptybattery: ItemBatteryEmpty = null
  var itemBattery: ItemBattery = null
  var itemJetpack: ItemJetpack = null
  var itemScrewdriver: ItemElectronicScrewdriver = null
  var itemInfusedEnderPearl: ItemInfusedEnderPearl = null
  var itemPlan: ItemPlan = null

  /** Enchantments * */
  var enchantmentFuelEfficiency: EnchantmentFuelEfficiency = null

  /** Parts * */
  var itemSolar: ItemSolarPanel = null

  val tabExpansion: CreativeTabs =
    if (isEnabled) new CreativeTabs("expansion") {
      override def getIconItemStack = new ItemStack(machine2, 1, 0)
      override def getTabIconItem = getIconItemStack.getItem
    }
    else null

  @Mod.EventHandler
  def preInit(event: FMLPreInitializationEvent) {
    ExpansionProxy.versionCheck()
    ExpansionProxy.preinit()
  }

  @Mod.EventHandler
  def init(event: FMLInitializationEvent) {
    if (isEnabled)
      ExpansionProxy.init()
  }

  @Mod.EventHandler
  def postInit(event: FMLPostInitializationEvent) {
    if (isEnabled)
      ExpansionProxy.postinit()
  }
}
