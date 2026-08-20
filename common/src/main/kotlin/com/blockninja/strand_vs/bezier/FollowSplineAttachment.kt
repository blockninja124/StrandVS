package com.blockninja.strand_vs.bezier

import com.blockninja.strand_vs.util.SplineUtil
import org.joml.Quaterniond
import org.valkyrienskies.core.api.VsBeta
import org.valkyrienskies.core.api.ships.PhysShip
import org.valkyrienskies.core.api.ships.ShipPhysicsListener
import org.valkyrienskies.core.api.util.PhysTickOnly
import org.valkyrienskies.core.api.world.PhysLevel
import org.valkyrienskies.core.internal.joints.UnavailableInKrunch
import org.valkyrienskies.core.internal.joints.VSD6Joint
import org.valkyrienskies.core.internal.joints.VSJointPose
import org.valkyrienskies.core.internal.world.VsiPhysLevel
import java.util.EnumMap

class FollowSplineAttachment(@Volatile var curve: SplineUtil.Spline = SplineUtil.Spline()): ShipPhysicsListener {
    private var jointId: Int? = null

    @OptIn(PhysTickOnly::class, UnavailableInKrunch::class, VsBeta::class)
    override fun physTick(
        physShip: PhysShip,
        physLevel: PhysLevel
    ) {
        physLevel as VsiPhysLevel

        val point = curve.closestPoint(physShip.transform.positionInWorld)
        val direction = curve.tangent(point.t).normalize()
        val up = curve.interpolateRoll(point.t).normalize()

        val curveRotation = Quaterniond()
            .lookAlong(direction, up)
            .conjugate()

        val motions = EnumMap(mapOf(
            Pair(VSD6Joint.D6Axis.X, VSD6Joint.D6Motion.LOCKED),
            Pair(VSD6Joint.D6Axis.Y, VSD6Joint.D6Motion.LOCKED),
            Pair(VSD6Joint.D6Axis.Z, VSD6Joint.D6Motion.FREE),
            Pair(VSD6Joint.D6Axis.TWIST, VSD6Joint.D6Motion.LOCKED),
            Pair(VSD6Joint.D6Axis.SWING1, VSD6Joint.D6Motion.LOCKED),
            Pair(VSD6Joint.D6Axis.SWING2, VSD6Joint.D6Motion.LOCKED),
        ))

        val joint = VSD6Joint(
            shipId0 = null,
            pose0 = VSJointPose(
                point.position,
                curveRotation
            ),
            shipId1 = physShip.id,
            pose1 = VSJointPose(
                physShip.transform.positionInShip,
                Quaterniond()
            ),
            motions = motions
        )

        if (jointId != null && physLevel.getJointsFromShip(physShip.id).contains(jointId)) {
            physLevel.updateJoint(jointId!!, joint)
        } else {
            jointId = physLevel.addJoint(joint)
        }
    }
}