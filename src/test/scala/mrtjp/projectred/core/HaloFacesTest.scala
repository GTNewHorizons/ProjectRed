package mrtjp.projectred.core

import codechicken.lib.vec.Cuboid6
import codechicken.lib.vec.Rotation.sideRotations
import codechicken.lib.vec.Vector3.center
import org.junit.Assert.{assertEquals, assertTrue}
import org.junit.Test

class HaloFacesTest {

  @Test
  def boxWithoutHoleKeepsItsSixFaces(): Unit = {
    val box = new Cuboid6(0, 0, 0, 1, 0.5, 1)
    assertEquals((0 until 6).map((box, _)), HaloFaces(box, null))
  }

  @Test
  def hollowBoxHasNoFaceInsideItOnAnySlot(): Unit = {
    val outer = 1.05
    val inner = 0.45
    val height = 0.55
    // both ends, then the outside and the inside of the ring
    val area = 2 * (outer * outer - inner * inner) +
      4 * (outer * height + inner * height)

    for (slot <- 0 until 6) {
      val turn = sideRotations(slot).at(center)
      val box =
        new Cuboid6(-0.025, -0.025, -0.025, 1.025, 0.525, 1.025).apply(turn)
      val hole =
        new Cuboid6(0.275, -1, 0.275, 0.725, 2, 0.725).apply(turn)
      val faces = HaloFaces(box, hole)

      for ((piece, side) <- faces) {
        val at = piece.getSide(side)
        assertTrue(
          s"slot $slot, side $side at $at",
          at == box.getSide(side) || at == hole.getSide(side ^ 1)
        )
      }
      assertEquals(s"slot $slot", area, faces.map(areaOf).sum, 1e-9)
    }
  }

  private def areaOf(face: (Cuboid6, Int)): Double = {
    val (box, side) = face
    (0 until 6 by 2)
      .filter(_ != (side & 6))
      .map(s => box.getSide(s | 1) - box.getSide(s))
      .product
  }
}
