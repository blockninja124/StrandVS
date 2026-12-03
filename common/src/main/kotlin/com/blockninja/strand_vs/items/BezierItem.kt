package com.blockninja.strand_vs.items

import com.blockninja.strand_vs.bezier.BezierTest
import com.blockninja.strand_vs.util.BezierUtil
import net.minecraft.network.chat.Component
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.Level
import org.joml.Vector3d
import org.valkyrienskies.mod.api.toJOML

class BezierItem(properties: Properties) : Item(properties) {
    var p0: Vector3d? = null
    var r0: Vector3d? = null
    var p1: Vector3d? = null
    var r1: Vector3d? = null
    var p2: Vector3d? = null
    var r2: Vector3d? = null
    var p3: Vector3d? = null
    var r3: Vector3d? = null

    override fun useOn(context: UseOnContext): InteractionResult {
        val position = context.clickedPos.center.toJOML()
        if (context.level.isClientSide) return InteractionResult.SUCCESS
        if (p0 == null) {
            p0 = position
            context.player?.sendSystemMessage(Component.literal("Set p0 to $p0"))
            return InteractionResult.SUCCESS
        }
        if (r0 == null) {
            r0 = position.sub(p0)
            context.player?.sendSystemMessage(Component.literal("Set r0 to $r0"))
            return InteractionResult.SUCCESS
        }
        if (p1 == null) {
            p1 = position
            context.player?.sendSystemMessage(Component.literal("Set p1 to $p1"))
            return InteractionResult.SUCCESS
        }
        if (r1 == null) {
            r1 = position.sub(p1)
            context.player?.sendSystemMessage(Component.literal("Set r1 to $r1"))
            return InteractionResult.SUCCESS
        }
        if (p2 == null) {
            p2 = position
            context.player?.sendSystemMessage(Component.literal("Set p2 to $p2"))
            return InteractionResult.SUCCESS
        }
        if (r2 == null) {
            r2 = position.sub(p2)
            context.player?.sendSystemMessage(Component.literal("Set r2 to $r2"))
            return InteractionResult.SUCCESS
        }
        if (p3 == null) {
            p3 = position
            context.player?.sendSystemMessage(Component.literal("Set p3 to $p3"))
            return InteractionResult.SUCCESS
        }
        if (r3 == null) {
            r3 = position.sub(p3)
            context.player?.sendSystemMessage(Component.literal("Set r3 to $r3"))
            return InteractionResult.SUCCESS
        }

        BezierTest.curve.addCurve(
            BezierUtil.BezierCurve3D(
            BezierUtil.ControlPoint(p0!!, r0!!.normalize()),
            BezierUtil.ControlPoint(p1!!, r1!!.normalize()),
            BezierUtil.ControlPoint(p2!!, r2!!.normalize()),
            BezierUtil.ControlPoint(p3!!, r3!!.normalize()),
        ))
        p2 = null
        r2 = null
        p3 = null
        r3 = null
        return InteractionResult.SUCCESS
    }

    override fun use(level: Level, player: Player, usedHand: InteractionHand): InteractionResultHolder<ItemStack?> {
        if (player.isShiftKeyDown) {
            p0 = null
            r0 = null
            p1 = null
            r1 = null
            p2 = null
            r2 = null
            p3 = null
            r3 = null
            return InteractionResultHolder.success(player.getItemInHand(usedHand))
        }
        return InteractionResultHolder.pass(player.getItemInHand(usedHand))
    }
}