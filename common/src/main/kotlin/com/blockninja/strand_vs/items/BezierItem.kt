package com.blockninja.strand_vs.items

import com.blockninja.strand_vs.bezier.BezierTest
import com.blockninja.strand_vs.block.BezierBlock
import com.blockninja.strand_vs.block.be.BezierBlockEntity
import com.blockninja.strand_vs.storage.SplineStorage
import com.blockninja.strand_vs.util.BezierUtil
import com.blockninja.strand_vs.util.SplineUtil
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import org.joml.Vector3d
import org.valkyrienskies.mod.api.toJOML

class BezierItem(properties: Properties) : Item(properties) {

    // TODO: Persist these in nbt
    var firstPos: BlockPos? = null
    var secondPos: BlockPos? = null

    var editingPos: BlockPos? = null

    override fun useOn(context: UseOnContext): InteractionResult {
        if (editingPos != null) {
            editingPos = null
            return InteractionResult.SUCCESS
        }

        val level = context.level
        val pos = context.clickedPos

        val state = level.getBlockState(pos)
        if (state.block !is BezierBlock) return InteractionResult.PASS
        val be = level.getBlockEntity(pos) as? BezierBlockEntity ?: return InteractionResult.PASS
        if (level !is ServerLevel) return InteractionResult.SUCCESS

        if (firstPos == null) {
            firstPos = pos
            return InteractionResult.SUCCESS
        }

        if (secondPos == null) {
            secondPos = pos

            val firstBe = level.getBlockEntity(firstPos!!) as? BezierBlockEntity ?: return InteractionResult.PASS

            val firstCenter = firstPos!!.center.toJOML()
            val secondCenter = secondPos!!.center.toJOML()

            val p0 = BezierUtil.ControlPoint(firstCenter, Vector3d(0.0, 1.0, 0.0))
            val p3 = BezierUtil.ControlPoint(secondCenter, Vector3d(0.0, 1.0, 0.0))

            val line = secondCenter.sub(firstCenter, Vector3d())
            val midPoint1 = firstCenter.add(line.mul(0.33), Vector3d())
            val midPoint2 = firstCenter.add(line.mul(0.66), Vector3d())

            val p1 = BezierUtil.ControlPoint(midPoint1, Vector3d(0.0, 1.0, 0.0))
            val p2 = BezierUtil.ControlPoint(midPoint2, Vector3d(0.0, 1.0, 0.0))

            val curve = BezierUtil.BezierCurve3D(p0, p1, p2, p3)

            val splines = SplineStorage.get(level).splines
            val id = be.splineId ?: splines.size

            val existingSpline = splines[id] ?: SplineUtil.Spline()
            existingSpline.addCurve(curve)
            splines[id] = existingSpline
            SplineStorage.get(level).updateSplines(splines)

            be.splineId = id
            be.splineIndex = existingSpline.curves.size-1
            be.setCurve(level, curve)

            be.setChanged()
            level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL)

            firstBe.splineId = id
            editingPos = pos

            firstPos = null
            secondPos = null
        }
        return InteractionResult.SUCCESS
    }

    override fun isFoil(stack: ItemStack): Boolean {
        return editingPos != null
    }

    override fun use(level: Level, player: Player, usedHand: InteractionHand): InteractionResultHolder<ItemStack?> {
        if (player.isShiftKeyDown) {
            firstPos = null
            secondPos = null
            return InteractionResultHolder.success(player.getItemInHand(usedHand))
        }
        return InteractionResultHolder.pass(player.getItemInHand(usedHand))
    }
}