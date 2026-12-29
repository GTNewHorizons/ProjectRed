/*
 * Copyright (c) 2015.
 * Created by MrTJP.
 * All rights reserved.
 */
package mrtjp.projectred.illumination

import java.util

import scala.collection.JavaConverters._

import codechicken.lib.vec.Rotation._
import codechicken.lib.vec.Vector3._
import codechicken.lib.vec.{Cuboid6, Vector3}
import codechicken.microblock.MicroblockGenerator.IGeneratedMaterial
import codechicken.microblock._
import cpw.mods.fml.relauncher.{Side, SideOnly}
import mrtjp.projectred.ProjectRedIllumination
import mrtjp.projectred.core.Configurator
import mrtjp.projectred.core.RenderHalo

class LightMicroMaterial(meta: Int)
    extends BlockMicroMaterial(ProjectRedIllumination.blockLamp, meta)
    with IGeneratedMaterial {
  override def addTraits(
      traits: util.BitSet,
      mcrClass: MicroblockClass,
      client: Boolean
  ) {
    traits.set(LightMicroMaterial.traitID)
  }

  override def getCutterStrength = block.getHarvestLevel(meta % 16)
}

object LightMicroMaterial {
  var traitID: Int = _

  def register() {
    traitID = MicroblockGenerator.registerTrait(
      "mrtjp.projectred.illumination.LightMicroblock"
    )

    for (i <- 16 until 32)
      MicroMaterialRegistry.registerMaterial(
        new LightMicroMaterial(i),
        BlockMicroMaterial.materialKey(ProjectRedIllumination.blockLamp, i)
      )
  }
}

object LightMicroblockLogic {

  @SideOnly(Side.CLIENT)
  def renderHalo(traitPart: AnyRef, pass: Int) {
    if (pass == 0) {
      val part = traitPart.asInstanceOf[Microblock]
      val colour = part.getIMaterial.asInstanceOf[LightMicroMaterial].meta - 16

      part match {
        case h: HollowMicroblock =>
          val size = h.getHollowSize
          val d1 = 0.5 - size / 32d
          val d2 = 0.5 + size / 32d
          val t = (part.shape >> 4) / 8d
          val ex = 0.025

          val tr = sideRotations(part.shape & 0xf).at(center)

          RenderHalo.addLight(
            part.x,
            part.y,
            part.z,
            colour,
            new Cuboid6(-ex, -ex, -ex, 1 + ex, t + ex, 1 + ex).apply(tr),
            new Cuboid6(d1 + ex, -1, d1 + ex, d2 - ex, 2, d2 - ex).apply(tr)
          )
        case _ =>
          val it = part.getCollisionBoxes.iterator()
          while (it.hasNext)
            RenderHalo.addLight(
              part.x,
              part.y,
              part.z,
              colour,
              it.next().copy.expand(0.025)
            )
      }
    }
  }

  // Object forces a runtime cast: the generated trait does not extend Microblock.
  def lightValue(traitPart: AnyRef): Int = {
    val part = traitPart.asInstanceOf[Microblock]
    if (Configurator.dimmLampParts) {
      val totalSize = part.tile
        .jPartList()
        .asScala
        .toVector
        .collect {
          case p if p.isInstanceOf[LightMicroblock] =>
            p.asInstanceOf[Microblock]
        }
        .map(_.getSize / 8.0)
        .sum
      math.min(15, (15 * totalSize).toInt)
    } else if (
      part.tile.jPartList().asScala.exists(_.isInstanceOf[LightMicroblock])
    ) 15
    else 0
  }
}
